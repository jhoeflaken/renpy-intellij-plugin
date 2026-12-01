package io.mayasoft.renpy.language

import com.intellij.extapi.psi.ASTWrapperPsiElement
import com.intellij.lang.ASTNode
import com.intellij.openapi.progress.ProgressManager
import com.intellij.openapi.project.DumbService
import com.intellij.openapi.util.TextRange
import com.intellij.psi.*
import com.intellij.psi.search.GlobalSearchScope
import com.intellij.psi.util.CachedValueProvider
import com.intellij.psi.util.CachedValuesManager
import com.intellij.psi.util.PsiTreeUtil
import com.intellij.util.indexing.FileBasedIndex
import io.mayasoft.renpy.lexer.RenPyStoreIndex
import io.mayasoft.renpy.psi.*

/**
 * Mixin providing reference resolution and rename refactoring capabilities for Ren'Py store references.
 *
 * In Ren'Py, variables, constants, and speaking characters are defined in the store via:
 * - `define <name> = Character(...)` or `define <name> = <value>`
 * - `default <name> = <value>`
 * - `$ <name> = <value>`
 *
 * Store references occur prominently as speakers in dialogue (e.g. `e "Hello world!"` referencing `define e = Character(...)`),
 * as well as inside Python expressions and store assignments.
 */
abstract class RenPyStoreReferenceMixin(node: ASTNode) : ASTWrapperPsiElement(node), RenPyStoreReference {
    override fun getReference(): PsiReference = RenPyStorePsiReference(this)
    override fun getReferences(): Array<PsiReference> = arrayOf(reference)
}

/**
 * PSI poly-variant reference implementation for Ren'Py store and character references.
 */
private class RenPyStorePsiReference(element: RenPyStoreReference) :
    PsiPolyVariantReferenceBase<RenPyStoreReference>(element, TextRange(0, element.textLength), true) {

    override fun multiResolve(incompleteCode: Boolean): Array<ResolveResult> {
        val project = element.project
        if (DumbService.isDumb(project)) return ResolveResult.EMPTY_ARRAY
        val file = element.containingFile as? RenPyFile ?: return ResolveResult.EMPTY_ARRAY
        val name = element.text.filterNot(Char::isWhitespace)
        val psiManager = PsiManager.getInstance(project)
        val files = FileBasedIndex.getInstance().getContainingFiles(
            RenPyStoreIndex.NAME, name.substringAfterLast('.'), GlobalSearchScope.projectScope(project)
        )
        val candidates = mutableListOf<PsiElement>()
        candidates += storesIn(file).declarations[name].orEmpty()
        for (virtualFile in files) {
            ProgressManager.checkCanceled()
            if (virtualFile == file.virtualFile) continue
            val other = psiManager.findFile(virtualFile) as? RenPyFile ?: continue
            candidates += storesIn(other).declarations[name].orEmpty()
        }
        return candidates.map { PsiElementResolveResult(it) }.toTypedArray()
    }

    override fun handleElementRename(newElementName: String): PsiElement {
        val newFile = RenPyElementFactory.createFile(element.project, "$newElementName \"dialogue\"\n")
        val sayStmt = PsiTreeUtil.findChildOfType(newFile, RenPySayStatement::class.java)
        val newRef = sayStmt?.storeReference
        if (newRef != null) {
            return element.replace(newRef)
        }
        return element
    }
}

/**
 * Classifies store items into semantic categories for icon and completion rendering.
 */
enum class RenPyStoreKind {
    CHARACTER,
    DEFINE,
    DEFAULT,
    VARIABLE
}

/**
 * Data representation of an indexed store declaration item.
 */
data class RenPyStoreItem(
    val name: String,
    val element: PsiElement,
    val kind: RenPyStoreKind,
    val valueText: String? = null
)

/**
 * Caches all store declarations within a single [RenPyFile].
 */
internal data class FileStores(
    val declarations: Map<String, List<PsiElement>>,
    val items: List<RenPyStoreItem>
)

/**
 * Scans and caches all `define`, `default`, and inline `$ var = val` store declarations in a [RenPyFile].
 */
internal fun storesIn(file: RenPyFile): FileStores =
    CachedValuesManager.getCachedValue(file) {
        val declarations = mutableMapOf<String, MutableList<PsiElement>>()
        val items = mutableListOf<RenPyStoreItem>()

        fun addDeclaration(name: String, element: PsiElement, kind: RenPyStoreKind, valueText: String? = null) {
            declarations.getOrPut(name) { mutableListOf() }.add(element)
            items.add(RenPyStoreItem(name, element, kind, valueText))
        }

        fun collectDeclarations(parent: PsiElement) {
            for (child in parent.children) {
                ProgressManager.checkCanceled()
                when (child) {
                    is RenPyDefineStatement -> {
                        val decl = child.storeDeclaration
                        if (decl != null) {
                            val name = decl.text.filterNot(Char::isWhitespace)
                            val value = child.storeValue?.text?.trim()
                            val kind = if (value?.contains("Character") == true) RenPyStoreKind.CHARACTER else RenPyStoreKind.DEFINE
                            addDeclaration(name, decl, kind, value)
                        }
                    }
                    is RenPyDefaultStatement -> {
                        val decl = child.storeDeclaration
                        if (decl != null) {
                            val name = decl.text.filterNot(Char::isWhitespace)
                            val value = child.storeValue?.text?.trim()
                            addDeclaration(name, decl, RenPyStoreKind.DEFAULT, value)
                        }
                    }
                    is RenPyPythonLine -> {
                        val text = child.text.removePrefix("$").trim()
                        if ('=' in text) {
                            val left = text.substringBefore('=').trim()
                            val right = text.substringAfter('=').trim()
                            if (left.matches(Regex("""[a-zA-Z_][a-zA-Z0-9_]*(\.[a-zA-Z_][a-zA-Z0-9_]*)*"""))) {
                                val kind = if (right.contains("Character")) RenPyStoreKind.CHARACTER else RenPyStoreKind.VARIABLE
                                addDeclaration(left, child, kind, right)
                            }
                        }
                    }
                    else -> {
                        if (child.children.isNotEmpty()) {
                            collectDeclarations(child)
                        }
                    }
                }
            }
        }

        collectDeclarations(file)
        CachedValueProvider.Result.create(FileStores(declarations, items), file)
    }
