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
import com.intellij.psi.PsiManager
import com.intellij.psi.search.GlobalSearchScope
import com.intellij.psi.util.PsiTreeUtil
import com.intellij.util.ProcessingContext
import com.intellij.util.indexing.FileBasedIndex
import io.mayasoft.renpy.RenPyIcons
import io.mayasoft.renpy.lexer.RenPyStoreIndex
import io.mayasoft.renpy.psi.RenPySayStatement
import io.mayasoft.renpy.psi.RenPyStoreReference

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

                val inSay = PsiTreeUtil.getParentOfType(position, RenPySayStatement::class.java, false) != null ||
                        PsiTreeUtil.getParentOfType(position, RenPyStoreReference::class.java, false) != null

                if (!inSay) return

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
                            var lookup = LookupElementBuilder.create(item.name)
                                .withIcon(RenPyIcons.FILE)
                            when (item.kind) {
                                RenPyStoreKind.CHARACTER -> {
                                    lookup = lookup.withTypeText("Character", true)
                                        .withBoldness(true)
                                }
                                RenPyStoreKind.DEFINE -> {
                                    lookup = lookup.withTypeText("define", true)
                                }
                                RenPyStoreKind.DEFAULT -> {
                                    lookup = lookup.withTypeText("default", true)
                                }
                                RenPyStoreKind.VARIABLE -> {
                                    lookup = lookup.withTypeText("variable", true)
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
            }
        })
    }
}
