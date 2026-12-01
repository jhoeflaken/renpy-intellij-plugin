package io.mayasoft.renpy.language

import com.intellij.codeInsight.completion.*
import com.intellij.codeInsight.lookup.LookupElementBuilder
import com.intellij.icons.AllIcons
import com.intellij.patterns.PlatformPatterns
import com.intellij.psi.util.PsiTreeUtil
import com.intellij.util.ProcessingContext
import io.mayasoft.renpy.assets.RenPyAssetUtil
import io.mayasoft.renpy.psi.*

class RenPyAssetCompletionContributor : CompletionContributor() {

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
                    val project = file.project

                    val sceneStmt = PsiTreeUtil.getParentOfType(element, RenPySceneStatement::class.java)
                    val showStmt = PsiTreeUtil.getParentOfType(element, RenPyShowStatement::class.java)
                    val hideStmt = PsiTreeUtil.getParentOfType(element, RenPyHideStatement::class.java)
                    val playStmt = PsiTreeUtil.getParentOfType(element, RenPyPlayStatement::class.java)
                    val queueStmt = PsiTreeUtil.getParentOfType(element, RenPyQueueStatement::class.java)
                    val voiceStmt = PsiTreeUtil.getParentOfType(element, RenPyVoiceStatement::class.java)

                    val lineText = element.containingFile.text.substring(0, element.textOffset).substringAfterLast('\n')

                    val isImageContext = sceneStmt != null || showStmt != null || hideStmt != null ||
                            lineText.matches(Regex(""".*\b(scene|show|hide)\s+([a-zA-Z0-9_ ]*)$"""))
                    val isAudioContext = playStmt != null || queueStmt != null || voiceStmt != null ||
                            lineText.matches(Regex(""".*\b(play\s+(music|sound|voice)|queue\s+(music|sound)|voice)\s+([a-zA-Z0-9_\"'/.]*)$"""))

                    if (isImageContext && !lineText.contains(" at ") && !lineText.contains(" screen ")) {
                        for (imageName in RenPyAssetUtil.getAllImageNames(project)) {
                            result.addElement(
                                LookupElementBuilder.create(imageName)
                                    .withIcon(AllIcons.FileTypes.Image)
                                    .withTypeText("image asset")
                            )
                        }
                    }

                    if (isAudioContext) {
                        for (audioPath in RenPyAssetUtil.getAllAudioPaths(project)) {
                            result.addElement(
                                LookupElementBuilder.create("\"$audioPath\"")
                                    .withPresentableText(audioPath)
                                    .withIcon(AllIcons.FileTypes.Custom)
                                    .withTypeText("audio asset")
                            )
                            result.addElement(
                                LookupElementBuilder.create(audioPath)
                                    .withIcon(AllIcons.FileTypes.Custom)
                                    .withTypeText("audio track")
                            )
                        }
                    }
                }
            }
        )
    }
}
