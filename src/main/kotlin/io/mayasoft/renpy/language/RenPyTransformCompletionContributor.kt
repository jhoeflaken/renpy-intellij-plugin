package io.mayasoft.renpy.language

import com.intellij.codeInsight.completion.*
import com.intellij.codeInsight.lookup.LookupElementBuilder
import com.intellij.icons.AllIcons
import com.intellij.patterns.PlatformPatterns
import com.intellij.psi.util.PsiTreeUtil
import com.intellij.util.ProcessingContext
import com.intellij.util.indexing.FileBasedIndex
import io.mayasoft.renpy.lexer.RenPyTransformIndex
import io.mayasoft.renpy.psi.RenPyAtClause
import io.mayasoft.renpy.psi.RenPyTransformReference

class RenPyTransformCompletionContributor : CompletionContributor() {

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
                    val isTransformRef = PsiTreeUtil.getParentOfType(element, RenPyTransformReference::class.java) != null ||
                            PsiTreeUtil.getParentOfType(element, RenPyAtClause::class.java) != null
                    val lineText = element.containingFile.text.substring(0, element.textOffset).substringAfterLast('\n')

                    val isPrecededByAt = lineText.matches(Regex(""".*\bat\s+[a-zA-Z0-9_, ]*$"""))

                    if (!isTransformRef && !isPrecededByAt) return

                    val project = file.project
                    val seen = mutableSetOf<String>()

                    // Built-in standard Ren'Py transforms
                    val standardTransforms = listOf(
                        "left", "right", "center", "truecenter", "top", "topleft", "topright",
                        "offscreenleft", "offscreenright", "default", "reset"
                    )
                    for (st in standardTransforms) {
                        if (seen.add(st)) {
                            result.addElement(
                                LookupElementBuilder.create(st)
                                    .withIcon(AllIcons.Nodes.Function)
                                    .withTypeText("builtin transform")
                            )
                        }
                    }

                    for (decl in transformsIn(file).items) {
                        val name = decl.text.trim()
                        if (name.isNotEmpty() && seen.add(name)) {
                            result.addElement(
                                LookupElementBuilder.create(name)
                                    .withIcon(AllIcons.Nodes.Function)
                                    .withTypeText("transform")
                            )
                        }
                    }

                    val index = FileBasedIndex.getInstance()
                    val keys = index.getAllKeys(RenPyTransformIndex.NAME, project)
                    for (key in keys) {
                        if (seen.add(key)) {
                            result.addElement(
                                LookupElementBuilder.create(key)
                                    .withIcon(AllIcons.Nodes.Function)
                                    .withTypeText("transform")
                            )
                        }
                    }
                }
            }
        )
    }
}
