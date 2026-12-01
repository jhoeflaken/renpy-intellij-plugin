package io.mayasoft.renpy.language

import com.intellij.extapi.psi.ASTWrapperPsiElement
import com.intellij.lang.ASTNode
import com.intellij.openapi.project.DumbService
import com.intellij.openapi.progress.ProgressManager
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
import com.intellij.util.indexing.FileBasedIndex
import io.mayasoft.renpy.lexer.RenPyLabelIndex
import io.mayasoft.renpy.psi.RenPyLabelDeclaration
import io.mayasoft.renpy.psi.RenPyLabelReference
import io.mayasoft.renpy.psi.RenPyLabelStatement
import io.mayasoft.renpy.psi.RenPyMenuStatement
import io.mayasoft.renpy.psi.RenPyOtherStatement
import io.mayasoft.renpy.psi.RenPyPsiTypes
import com.intellij.psi.util.PsiTreeUtil
import io.mayasoft.renpy.psi.RenPyJumpStatement

/**
 * Mixin providing reference resolution and rename refactoring capabilities for Ren'Py label references.
 *
 * In Ren'Py scripts, labels can be referenced via `jump <target>` or `call <target>` statements.
 * References support two scopes:
 * 1. **Global Labels:** e.g. `label chapter_one:` referenced as `jump chapter_one`.
 * 2. **Local Labels:** e.g. `label .choice_a:` declared inside `label chapter_one:`. When jumped to
 *    from within the same global label scope (`jump .choice_a`), it automatically qualifies to
 *    `chapter_one.choice_a`. When jumped to from outside, it is referenced as `jump chapter_one.choice_a`.
 *
 * ### Reference Resolution Flow:
 * - [RenPyLabelPsiReference.multiResolve] uses [labelsIn] (cached via [CachedValuesManager]) to resolve
 *   local contextual references within the current file and queries [RenPyLabelIndex] for candidate files
 *   across the entire project for cross-file declarations.
 */
abstract class RenPyLabelReferenceMixin(node: ASTNode) : ASTWrapperPsiElement(node), RenPyLabelReference {
    override fun getReference(): PsiReference = RenPyLabelPsiReference(this)
    override fun getReferences(): Array<PsiReference> = arrayOf(reference)
}

/**
 * PSI poly-variant reference implementation for Ren'Py label references.
 */
private class RenPyLabelPsiReference(element: RenPyLabelReference) :
    PsiPolyVariantReferenceBase<RenPyLabelReference>(element, TextRange(0, element.textLength), true) {

    override fun multiResolve(incompleteCode: Boolean): Array<ResolveResult> {
        val project = element.project
        if (DumbService.isDumb(project)) return ResolveResult.EMPTY_ARRAY
        val file = element.containingFile as? RenPyFile ?: return ResolveResult.EMPTY_ARRAY
        val name = labelsIn(file).references[element.textOffset] ?: return ResolveResult.EMPTY_ARRAY
        val psiManager = PsiManager.getInstance(project)
        val files = FileBasedIndex.getInstance().getContainingFiles(
            RenPyLabelIndex.NAME, name.substringAfterLast('.'), GlobalSearchScope.projectScope(project)
        )
        val candidates = mutableListOf<PsiElement>()
        candidates += labelsIn(file).declarations[name].orEmpty()
        for (virtualFile in files) {
            ProgressManager.checkCanceled()
            if (virtualFile == file.virtualFile) continue
            val other = psiManager.findFile(virtualFile) as? RenPyFile ?: continue
            candidates += labelsIn(other).declarations[name].orEmpty()
        }
        return candidates.map { PsiElementResolveResult(it) }.toTypedArray()
    }

    override fun handleElementRename(newElementName: String): PsiElement {
        val currentText = element.text
        val newText = if (currentText.startsWith('.')) {
            if (newElementName.startsWith('.')) newElementName else ".$newElementName"
        } else {
            newElementName
        }
        val newFile = RenPyElementFactory.createFile(element.project, "jump $newText\n")
        val jumpStmt = PsiTreeUtil.findChildOfType(newFile, RenPyJumpStatement::class.java)
        val newRef = jumpStmt?.labelReference
        if (newRef != null) {
            return element.replace(newRef)
        }
        return element
    }
}

/**
 * Data container storing declaration maps and resolved reference names for a single [RenPyFile].
 */
internal data class FileLabels(
    val declarations: Map<String, List<RenPyLabelDeclaration>>,
    val references: Map<Int, String>,
    val referenceScopes: Map<Int, String?>
)

/**
 * Scans and caches all label declarations and references within a [RenPyFile], correctly tracking
 * the enclosing global label scope to qualify local `.sub_label` references.
 */
internal fun labelsIn(file: RenPyFile): FileLabels =
    CachedValuesManager.getCachedValue(file) {
        val declarations = mutableMapOf<String, MutableList<RenPyLabelDeclaration>>()
        val references = mutableMapOf<Int, String>()
        val referenceScopes = mutableMapOf<Int, String?>()

        fun qualifiedName(element: PsiElement, global: String?): String? {
            val name = element.text.filterNot(Char::isWhitespace)
            if (name.count { it == '.' } > 1 || name.endsWith('.')) return null
            return if (name.startsWith('.')) global?.plus(name) else name
        }

        fun visit(parent: PsiElement, inheritedGlobal: String?) {
            var global = inheritedGlobal
            for (child in parent.children) {
                ProgressManager.checkCanceled()
                if (child is RenPyOtherStatement) {
                    val firstWord = child.firstChild?.text
                    if (firstWord != "else" &&
                        !(firstWord == "init" && child.text.substringBefore('\n').substringBefore('\r').trim()
                            .matches(Regex("""init\s*(?:[+-]?\d+)?\s*:""")))
                    ) continue
                }
                val declaration = when (child) {
                    is RenPyLabelStatement -> child.labelDeclaration
                    is RenPyMenuStatement -> child.labelDeclaration
                    else -> null
                }
                if ((child is RenPyLabelStatement || child is RenPyMenuStatement) &&
                    child.node.findChildByType(RenPyPsiTypes.COLON) == null
                ) continue
                if (declaration != null && child.node.findChildByType(RenPyPsiTypes.COLON) != null) {
                    val name = declaration.text.filterNot(Char::isWhitespace)
                    if (!name.startsWith('.') && qualifiedName(declaration, global) != null) {
                        global = name.substringBefore('.')
                    }
                }
                when (child) {
                    is RenPyLabelDeclaration -> {
                        val name = qualifiedName(child, global)
                        if (name != null) declarations.getOrPut(name) { mutableListOf() }.add(child)
                    }
                    is RenPyLabelReference -> {
                        referenceScopes[child.textOffset] = global
                        val name = qualifiedName(child, global)
                        if (name != null) references[child.textOffset] = name
                    }
                }
                visit(child, global)
            }
        }

        visit(file, null)
        CachedValueProvider.Result.create(FileLabels(declarations, references, referenceScopes), file)
    }
