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
import io.mayasoft.renpy.lexer.RenPyTransformIndex
import io.mayasoft.renpy.psi.RenPyShowStatement
import io.mayasoft.renpy.psi.RenPyTransformDeclaration
import io.mayasoft.renpy.psi.RenPyTransformReference
import io.mayasoft.renpy.psi.RenPyTransformStatement

abstract class RenPyTransformReferenceMixin(node: ASTNode) : ASTWrapperPsiElement(node), RenPyTransformReference {
    override fun getReference(): PsiReference = RenPyTransformPsiReference(this)
    override fun getReferences(): Array<PsiReference> = arrayOf(reference)
}

private class RenPyTransformPsiReference(element: RenPyTransformReference) :
    PsiPolyVariantReferenceBase<RenPyTransformReference>(element, TextRange(0, element.textLength), true) {

    override fun multiResolve(incompleteCode: Boolean): Array<ResolveResult> {
        val project = element.project
        if (DumbService.isDumb(project)) return ResolveResult.EMPTY_ARRAY
        val file = element.containingFile as? RenPyFile ?: return ResolveResult.EMPTY_ARRAY
        val name = element.text.filterNot(Char::isWhitespace)
        val psiManager = PsiManager.getInstance(project)
        val files = FileBasedIndex.getInstance().getContainingFiles(
            RenPyTransformIndex.NAME, name, GlobalSearchScope.projectScope(project)
        )
        val candidates = mutableListOf<PsiElement>()
        candidates += transformsIn(file).declarations[name].orEmpty()
        for (virtualFile in files) {
            ProgressManager.checkCanceled()
            if (virtualFile == file.virtualFile) continue
            val other = psiManager.findFile(virtualFile) as? RenPyFile ?: continue
            candidates += transformsIn(other).declarations[name].orEmpty()
        }
        return candidates.map { PsiElementResolveResult(it) }.toTypedArray()
    }

    override fun handleElementRename(newElementName: String): PsiElement {
        val newFile = RenPyElementFactory.createFile(element.project, "show eileen at $newElementName\n")
        val showStmt = PsiTreeUtil.findChildOfType(newFile, RenPyShowStatement::class.java)
        val newRef = PsiTreeUtil.findChildOfType(showStmt, RenPyTransformReference::class.java)
        if (newRef != null) {
            return element.replace(newRef)
        }
        return element
    }
}

internal data class FileTransforms(
    val declarations: Map<String, List<PsiElement>>,
    val items: List<RenPyTransformDeclaration>
)

internal fun transformsIn(file: RenPyFile): FileTransforms =
    CachedValuesManager.getCachedValue(file) {
        val declarations = mutableMapOf<String, MutableList<PsiElement>>()
        val items = mutableListOf<RenPyTransformDeclaration>()

        fun collectTransforms(parent: PsiElement) {
            for (child in parent.children) {
                ProgressManager.checkCanceled()
                if (child is RenPyTransformStatement) {
                    val decl = child.transformDeclaration
                    if (decl != null) {
                        val name = decl.text.filterNot(Char::isWhitespace)
                        declarations.getOrPut(name) { mutableListOf() }.add(decl)
                        items.add(decl)
                    }
                }
                if (child.children.isNotEmpty()) {
                    collectTransforms(child)
                }
            }
        }

        collectTransforms(file)
        CachedValueProvider.Result.create(FileTransforms(declarations, items), file)
    }
