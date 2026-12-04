package io.mayasoft.renpy.assets

import com.intellij.codeInsight.daemon.LineMarkerInfo
import com.intellij.codeInsight.daemon.LineMarkerProvider
import com.intellij.codeInsight.navigation.NavigationGutterIconBuilder
import com.intellij.icons.AllIcons
import com.intellij.openapi.editor.markup.GutterIconRenderer
import com.intellij.psi.PsiElement
import io.mayasoft.renpy.psi.RenPyImageStatement
import io.mayasoft.renpy.psi.RenPySceneStatement
import io.mayasoft.renpy.psi.RenPyShowStatement

class RenPyAssetLineMarkerProvider : LineMarkerProvider {

    override fun getLineMarkerInfo(element: PsiElement): LineMarkerInfo<*>? {
        if (element.firstChild != null) return null

        // 1. Direct string literals referencing image or audio assets (e.g., "gui/game_menu.png", "images/bg.png")
        val text = element.text.trim('"', '\'', ' ', '\t')
        if (text.isNotEmpty() && text.length >= 3) {
            val ext = text.substringAfterLast('.', "").lowercase()
            if (ext in RenPyAssetUtil.IMAGE_EXTENSIONS || text.contains("/images/") || text.startsWith("gui/") || text.startsWith("images/")) {
                val target = RenPyAssetUtil.resolveImage(element.project, text)
                if (target != null) {
                    return NavigationGutterIconBuilder.create(AllIcons.FileTypes.Image)
                        .setTarget(target)
                        .setTooltipText("Ren'Py Image: $text")
                        .setAlignment(GutterIconRenderer.Alignment.LEFT)
                        .createLineMarkerInfo(element)
                }
            } else if (ext in RenPyAssetUtil.AUDIO_EXTENSIONS || text.startsWith("audio/")) {
                val target = RenPyAssetUtil.resolveAudio(element.project, text)
                if (target != null) {
                    return NavigationGutterIconBuilder.create(AllIcons.Actions.Play_forward)
                        .setTarget(target)
                        .setTooltipText("Ren'Py Audio: $text")
                        .setAlignment(GutterIconRenderer.Alignment.LEFT)
                        .createLineMarkerInfo(element)
                }
            }
        }

        // 2. Statement-level anchors (image, scene, show)
        val parent = element.parent ?: return null
        when (parent) {
            is RenPyImageStatement -> {
                val decl = parent.imageDeclaration ?: return null
                if (element != getLeafAnchor(decl)) return null
                val target = RenPyAssetUtil.resolveImage(element.project, decl.text) ?: return null
                return NavigationGutterIconBuilder.create(AllIcons.FileTypes.Image)
                    .setTarget(target)
                    .setTooltipText("Ren'Py Image: ${decl.text.trim()}")
                    .setAlignment(GutterIconRenderer.Alignment.LEFT)
                    .createLineMarkerInfo(element)
            }
            is RenPySceneStatement -> {
                if (element != getLeafAnchor(parent)) return null
                val sceneText = parent.text.removePrefix("scene").trim().substringBefore(':').trim()
                val target = RenPyAssetUtil.resolveImage(element.project, sceneText) ?: return null
                return NavigationGutterIconBuilder.create(AllIcons.FileTypes.Image)
                    .setTarget(target)
                    .setTooltipText("Ren'Py Scene Image: $sceneText")
                    .setAlignment(GutterIconRenderer.Alignment.LEFT)
                    .createLineMarkerInfo(element)
            }
            is RenPyShowStatement -> {
                if (element != getLeafAnchor(parent)) return null
                val raw = parent.text.removePrefix("show").trim().substringBefore(':').trim()
                if (raw.startsWith("screen ")) return null
                val imageName = raw.substringBefore(" at ").substringBefore(" with ").substringBefore(" as ").substringBefore(" zorder ").trim()
                val target = RenPyAssetUtil.resolveImage(element.project, imageName) ?: return null
                return NavigationGutterIconBuilder.create(AllIcons.FileTypes.Image)
                    .setTarget(target)
                    .setTooltipText("Ren'Py Show Image: $imageName")
                    .setAlignment(GutterIconRenderer.Alignment.LEFT)
                    .createLineMarkerInfo(element)
            }
            else -> return null
        }
    }

    private fun getLeafAnchor(element: PsiElement): PsiElement {
        var curr = element
        while (curr.firstChild != null) {
            curr = curr.firstChild
        }
        return curr
    }
}
