package io.mayasoft.renpy.inspections

import com.intellij.codeInspection.LocalInspectionTool
import com.intellij.codeInspection.ProblemsHolder
import com.intellij.openapi.util.TextRange
import com.intellij.psi.PsiElement
import com.intellij.psi.PsiElementVisitor
import io.mayasoft.renpy.assets.RenPyAssetUtil
import io.mayasoft.renpy.i18n.MessageBundle
import io.mayasoft.renpy.psi.RenPyImageStatement
import io.mayasoft.renpy.psi.RenPyPlayStatement
import io.mayasoft.renpy.psi.RenPyQueueStatement
import io.mayasoft.renpy.psi.RenPyVoiceStatement

private val STRING_LITERAL_REGEX = Regex(""""([^"]+)"|'([^']+)'""")

class RenPyUnresolvedAssetInspection : LocalInspectionTool() {

    override fun buildVisitor(holder: ProblemsHolder, isOnTheFly: Boolean): PsiElementVisitor {
        return object : PsiElementVisitor() {
            override fun visitElement(element: PsiElement) {
                when (element) {
                    is RenPyPlayStatement, is RenPyQueueStatement, is RenPyVoiceStatement -> {
                        val text = element.text
                        val stringMatches = STRING_LITERAL_REGEX.findAll(text)
                        for (match in stringMatches) {
                            val path = match.groupValues[1].ifEmpty { match.groupValues[2] }
                            if (path.contains('.') || path.contains('/')) {
                                val resolved = RenPyAssetUtil.resolveAudio(element.project, path)
                                if (resolved == null) {
                                    val range = TextRange(match.range.first, match.range.last + 1)
                                    holder.registerProblem(
                                        element,
                                        range,
                                        MessageBundle.message("inspection.renpy.unresolved.asset.problem", "audio", path)
                                    )
                                }
                            }
                        }
                    }
                    is RenPyImageStatement -> {
                        val text = element.text
                        val stringMatches = STRING_LITERAL_REGEX.findAll(text)
                        for (match in stringMatches) {
                            val path = match.groupValues[1].ifEmpty { match.groupValues[2] }
                            if (path.contains('.') || path.contains('/')) {
                                val resolved = RenPyAssetUtil.resolveImage(element.project, path)
                                if (resolved == null) {
                                    val range = TextRange(match.range.first, match.range.last + 1)
                                    holder.registerProblem(
                                        element,
                                        range,
                                        MessageBundle.message("inspection.renpy.unresolved.asset.problem", "image", path)
                                    )
                                }
                            }
                        }
                    }
                }
                super.visitElement(element)
            }
        }
    }
}
