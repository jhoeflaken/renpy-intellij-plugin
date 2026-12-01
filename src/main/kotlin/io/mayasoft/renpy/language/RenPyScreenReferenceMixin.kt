package io.mayasoft.renpy.language

import com.intellij.extapi.psi.ASTWrapperPsiElement
import com.intellij.lang.ASTNode
import com.intellij.openapi.progress.ProgressManager
import com.intellij.openapi.project.DumbService
import com.intellij.openapi.util.TextRange
import com.intellij.psi.PsiElement
import com.intellij.psi.PsiElementResolveResult
import com.intellij.psi.PsiManager
import com.intellij.psi.PsiPolyVariantReferenceBase
import com.intellij.psi.PsiReference
import com.intellij.psi.ResolveResult
import com.intellij.psi.search.GlobalSearchScope
import com.intellij.psi.util.CachedValueProvider
import com.intellij.psi.util.CachedValuesManager
import com.intellij.psi.util.PsiTreeUtil
import com.intellij.util.indexing.FileBasedIndex
import io.mayasoft.renpy.lexer.RenPyScreenIndex
import io.mayasoft.renpy.psi.RenPyCallStatement
import io.mayasoft.renpy.psi.RenPyScreenDeclaration
import io.mayasoft.renpy.psi.RenPyScreenReference
import io.mayasoft.renpy.psi.RenPyScreenStatement

abstract class RenPyScreenReferenceMixin(node: ASTNode) : ASTWrapperPsiElement(node), RenPyScreenReference {
    override fun getReference(): PsiReference = RenPyScreenPsiReference(this)
    override fun getReferences(): Array<PsiReference> = arrayOf(reference)
}

private class RenPyScreenPsiReference(element: RenPyScreenReference) :
    PsiPolyVariantReferenceBase<RenPyScreenReference>(element, TextRange(0, element.textLength), true) {

    override fun multiResolve(incompleteCode: Boolean): Array<ResolveResult> {
        val project = element.project
        if (DumbService.isDumb(project)) return ResolveResult.EMPTY_ARRAY
        val file = element.containingFile as? RenPyFile ?: return ResolveResult.EMPTY_ARRAY
        val name = element.text.filterNot(Char::isWhitespace)
        val psiManager = PsiManager.getInstance(project)
        val files = FileBasedIndex.getInstance().getContainingFiles(
            RenPyScreenIndex.NAME, name, GlobalSearchScope.projectScope(project)
        )
        val candidates = mutableListOf<PsiElement>()
        candidates += screensIn(file).declarations[name].orEmpty()
        for (virtualFile in files) {
            ProgressManager.checkCanceled()
            if (virtualFile == file.virtualFile) continue
            val other = psiManager.findFile(virtualFile) as? RenPyFile ?: continue
            candidates += screensIn(other).declarations[name].orEmpty()
        }
        return candidates.map { PsiElementResolveResult(it) }.toTypedArray()
    }

    override fun handleElementRename(newElementName: String): PsiElement {
        val newFile = RenPyElementFactory.createFile(element.project, "call screen $newElementName\n")
        val callStmt = PsiTreeUtil.findChildOfType(newFile, RenPyCallStatement::class.java)
        val newRef = PsiTreeUtil.findChildOfType(callStmt, RenPyScreenReference::class.java)
        if (newRef != null) {
            return element.replace(newRef)
        }
        return element
    }
}

internal data class FileScreens(
    val declarations: Map<String, List<PsiElement>>,
    val items: List<RenPyScreenDeclaration>
)

internal fun screensIn(file: RenPyFile): FileScreens =
    CachedValuesManager.getCachedValue(file) {
        val declarations = mutableMapOf<String, MutableList<PsiElement>>()
        val items = mutableListOf<RenPyScreenDeclaration>()

        fun collectScreens(parent: PsiElement) {
            for (child in parent.children) {
                ProgressManager.checkCanceled()
                if (child is RenPyScreenStatement) {
                    val decl = child.screenDeclaration
                    if (decl != null) {
                        val name = decl.text.filterNot(Char::isWhitespace)
                        declarations.getOrPut(name) { mutableListOf() }.add(decl)
                        items.add(decl)
                    }
                }
                if (child.children.isNotEmpty()) {
                    collectScreens(child)
                }
            }
        }

        collectScreens(file)
        CachedValueProvider.Result.create(FileScreens(declarations, items), file)
    }
