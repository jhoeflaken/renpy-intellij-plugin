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
import io.mayasoft.renpy.lexer.RenPyLabelIndex
import io.mayasoft.renpy.psi.RenPyCallStatement
import io.mayasoft.renpy.psi.RenPyLabelReference

class RenPyLabelCompletionContributor : CompletionContributor() {
    init {
        extend(CompletionType.BASIC, PlatformPatterns.psiElement(), object : CompletionProvider<CompletionParameters>() {
            override fun addCompletions(
                parameters: CompletionParameters,
                context: ProcessingContext,
                result: CompletionResultSet
            ) {
                val reference = PsiTreeUtil.getParentOfType(parameters.position, RenPyLabelReference::class.java, false) ?: return
                val file = reference.containingFile as? RenPyFile ?: return
                val project = file.project
                if (DumbService.isDumb(project)) return

                val current = labelsIn(file)
                if (!current.referenceScopes.containsKey(reference.textOffset)) return
                val global = current.referenceScopes[reference.textOffset]
                val prefixLength = parameters.offset - reference.textOffset
                if (prefixLength !in 0..reference.textLength) return
                val typed = reference.text.substring(0, prefixLength).filterNot(Char::isWhitespace)
                if (typed.count { it == '.' } > 1) return
                val qualifier = typed.substringBeforeLast('.', missingDelimiterValue = "")
                val hasDot = '.' in typed
                val localScope = if (typed.startsWith('.')) global else qualifier
                if (hasDot && localScope.isNullOrEmpty()) return

                val index = FileBasedIndex.getInstance()
                val scope = GlobalSearchScope.projectScope(project)
                val keyMatcher = result.prefixMatcher.cloneWithPrefix(result.prefixMatcher.prefix.substringAfterLast('.'))
                val matchingKeys = mutableListOf<String>()
                index.processAllKeys(RenPyLabelIndex.NAME, { key ->
                    ProgressManager.checkCanceled()
                    if (keyMatcher.prefixMatches(key)) matchingKeys += key
                    true
                }, project)
                val virtualFiles = linkedSetOf<VirtualFile>()
                for (key in matchingKeys) {
                    ProgressManager.checkCanceled()
                    virtualFiles.addAll(index.getContainingFiles(RenPyLabelIndex.NAME, key, scope))
                }

                val names = linkedSetOf<String>()
                fun collect(labels: FileLabels) {
                    for (name in labels.declarations.keys) {
                        val dot = name.indexOf('.')
                        if (hasDot) {
                            if (dot >= 0 && name.substring(0, dot) == localScope) {
                                names += if (typed.startsWith('.')) ".${name.substring(dot + 1)}" else name
                            }
                        } else if (dot < 0) {
                            if (name != "expression" && !(name == "screen" && reference.parent is RenPyCallStatement)) {
                                names += name
                            }
                        } else if (global != null && name.substring(0, dot) == global) {
                            names += ".${name.substring(dot + 1)}"
                        }
                    }
                }
                collect(current)
                val manager = PsiManager.getInstance(project)
                for (virtualFile in virtualFiles) {
                    ProgressManager.checkCanceled()
                    if (virtualFile == file.originalFile.virtualFile) continue
                    val other = manager.findFile(virtualFile) as? RenPyFile ?: continue
                    collect(labelsIn(other))
                }
                for (name in names) {
                    val lookup = LookupElementBuilder.create(name)
                    result.addElement(if (name.startsWith('.')) lookup.withLookupString(name.substring(1)) else lookup)
                }
            }
        })
    }
}
