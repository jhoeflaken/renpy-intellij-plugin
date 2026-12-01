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
                val text = parent.text.removePrefix("scene").trim().substringBefore(':').trim()
                val target = RenPyAssetUtil.resolveImage(element.project, text) ?: return null
                return NavigationGutterIconBuilder.create(AllIcons.FileTypes.Image)
                    .setTarget(target)
                    .setTooltipText("Ren'Py Scene Image: $text")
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
