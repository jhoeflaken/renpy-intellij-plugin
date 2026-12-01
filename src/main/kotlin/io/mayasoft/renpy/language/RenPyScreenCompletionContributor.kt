package io.mayasoft.renpy.language

import com.intellij.codeInsight.completion.*
import com.intellij.codeInsight.lookup.LookupElementBuilder
import com.intellij.icons.AllIcons
import com.intellij.patterns.PlatformPatterns
import com.intellij.psi.search.GlobalSearchScope
import com.intellij.psi.util.PsiTreeUtil
import com.intellij.util.ProcessingContext
import com.intellij.util.indexing.FileBasedIndex
import io.mayasoft.renpy.lexer.RenPyScreenIndex
import io.mayasoft.renpy.psi.RenPyScreenReference

class RenPyScreenCompletionContributor : CompletionContributor() {

    init {
        extend(
            CompletionType.BASIC,
            PlatformPatterns.psiElement(),
            object : CompletionProvider<CompletionParameters>() {
                override fun addCompletions(
                    parameters: CompletionParameters,
                    context: ProcessingContext,
                    result: CompletionResultSet
                ) {
                    val element = parameters.position
                    val file = parameters.originalFile as? RenPyFile ?: return
                    val isScreenRef = PsiTreeUtil.getParentOfType(element, RenPyScreenReference::class.java) != null
                    val lineText = element.containingFile.text.substring(0, element.textOffset).substringAfterLast('\n')

                    val isPrecededByScreenKeyword = lineText.matches(Regex(""".*\b(call|show|hide)\s+screen\s+[a-zA-Z0-9_]*$""")) ||
                            lineText.matches(Regex(""".*\buse\s+[a-zA-Z0-9_]*$"""))

                    if (!isScreenRef && !isPrecededByScreenKeyword) return

                    val project = file.project
                    val seen = mutableSetOf<String>()

                    for (decl in screensIn(file).items) {
                        val name = decl.text.trim()
                        if (name.isNotEmpty() && seen.add(name)) {
                            result.addElement(
                                LookupElementBuilder.create(name)
                                    .withIcon(AllIcons.Nodes.Artifact)
                                    .withTypeText("screen")
                            )
                        }
                    }

                    val index = FileBasedIndex.getInstance()
                    val keys = index.getAllKeys(RenPyScreenIndex.NAME, project)
                    for (key in keys) {
                        if (seen.add(key)) {
                            result.addElement(
                                LookupElementBuilder.create(key)
                                    .withIcon(AllIcons.Nodes.Artifact)
                                    .withTypeText("screen")
                            )
                        }
                    }
                }
            }
        )
    }
}
