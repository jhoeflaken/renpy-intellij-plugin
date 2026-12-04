package io.mayasoft.renpy.language

import com.intellij.codeInsight.completion.CompletionContributor
import com.intellij.codeInsight.completion.CompletionParameters
import com.intellij.codeInsight.completion.CompletionProvider
import com.intellij.codeInsight.completion.CompletionResultSet
import com.intellij.codeInsight.completion.CompletionType
import com.intellij.codeInsight.lookup.LookupElementBuilder
import com.intellij.openapi.progress.ProgressManager
import com.intellij.openapi.project.DumbService
import com.intellij.openapi.vfs.VirtualFile
import com.intellij.patterns.PlatformPatterns
import com.intellij.psi.PsiComment
import com.intellij.psi.PsiManager
import com.intellij.psi.search.GlobalSearchScope
import com.intellij.psi.util.PsiTreeUtil
import com.intellij.util.ProcessingContext
import com.intellij.util.indexing.FileBasedIndex
import io.mayasoft.renpy.RenPyIcons
import io.mayasoft.renpy.inspections.BUILTIN_SPEAKERS
import io.mayasoft.renpy.lexer.RenPyStoreIndex
import io.mayasoft.renpy.lexer.RenPyTypes
import io.mayasoft.renpy.psi.RenPyLabelReference
import io.mayasoft.renpy.psi.RenPyScreenReference
import io.mayasoft.renpy.psi.RenPyTransformReference

/**
 * Provides autocompletion for Ren'Py store definitions (characters, `define`, `default`, and `$` variables)
 * and built-in dialogue speakers at statement level, dialogue positions, and expressions.
 */
class RenPyStoreCompletionContributor : CompletionContributor() {
    init {
        extend(CompletionType.BASIC, PlatformPatterns.psiElement(), object : CompletionProvider<CompletionParameters>() {
            override fun addCompletions(
                parameters: CompletionParameters,
                context: ProcessingContext,
                result: CompletionResultSet
            ) {
                val position = parameters.position
                val file = position.containingFile as? RenPyFile ?: return
                val project = file.project
                if (DumbService.isDumb(project)) return

                // Do not trigger inside comments, string literals, or dedicated label/screen/transform references
                if (PsiTreeUtil.getParentOfType(position, PsiComment::class.java, false) != null) return
                if (PsiTreeUtil.getParentOfType(position, RenPyLabelReference::class.java, false) != null) return
                if (PsiTreeUtil.getParentOfType(position, RenPyScreenReference::class.java, false) != null) return
                if (PsiTreeUtil.getParentOfType(position, RenPyTransformReference::class.java, false) != null) return
                if (position.node.elementType == RenPyTypes.STRING) return

                val current = storesIn(file)
                val index = FileBasedIndex.getInstance()
                val scope = GlobalSearchScope.projectScope(project)
                val matchingKeys = mutableListOf<String>()
                index.processAllKeys(RenPyStoreIndex.NAME, { key ->
                    ProgressManager.checkCanceled()
                    if (result.prefixMatcher.prefixMatches(key)) matchingKeys += key
                    true
                }, project)

                val virtualFiles = linkedSetOf<VirtualFile>()
                for (key in matchingKeys) {
                    ProgressManager.checkCanceled()
                    virtualFiles.addAll(index.getContainingFiles(RenPyStoreIndex.NAME, key, scope))
                }

                val seen = mutableSetOf<String>()
                fun collect(stores: FileStores) {
                    for (item in stores.items) {
                        if (seen.add(item.name)) {
                            val baseLookup = LookupElementBuilder.create(item.name)
                                .withIcon(RenPyIcons.FILE)
                            var lookup = when (item.kind) {
                                RenPyStoreKind.CHARACTER -> {
                                    baseLookup.withTypeText("Character", true)
                                        .withBoldness(true)
                                }
                                RenPyStoreKind.DEFINE -> {
                                    baseLookup.withTypeText("define", true)
                                }
                                RenPyStoreKind.DEFAULT -> {
                                    baseLookup.withTypeText("default", true)
                                }
                                RenPyStoreKind.VARIABLE -> {
                                    baseLookup.withTypeText("variable", true)
                                }
                            }
                            if (item.valueText != null) {
                                lookup = lookup.withTailText(" = ${item.valueText.take(30)}", true)
                            }
                            result.addElement(lookup)
                        }
                    }
                }

                collect(current)
                val manager = PsiManager.getInstance(project)
                for (virtualFile in virtualFiles) {
                    ProgressManager.checkCanceled()
                    if (virtualFile == file.originalFile.virtualFile) continue
                    val other = manager.findFile(virtualFile) as? RenPyFile ?: continue
                    collect(storesIn(other))
                }

                for (builtin in BUILTIN_SPEAKERS) {
                    if (seen.add(builtin) && result.prefixMatcher.prefixMatches(builtin)) {
                        result.addElement(
                            LookupElementBuilder.create(builtin)
                                .withIcon(RenPyIcons.FILE)
                                .withTypeText("Built-in speaker", true)
                                .withBoldness(true)
                        )
                    }
                }
            }
        })
    }
}
