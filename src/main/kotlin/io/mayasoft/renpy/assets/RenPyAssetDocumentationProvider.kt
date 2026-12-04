package io.mayasoft.renpy.assets

import com.intellij.lang.documentation.AbstractDocumentationProvider
import com.intellij.psi.PsiElement
import com.intellij.psi.PsiFile
import io.mayasoft.renpy.psi.RenPyImageDeclaration
import io.mayasoft.renpy.psi.RenPyImageStatement
import io.mayasoft.renpy.psi.RenPyPlayStatement
import io.mayasoft.renpy.psi.RenPySceneStatement
import io.mayasoft.renpy.psi.RenPyScreenDeclaration
import io.mayasoft.renpy.psi.RenPyScreenStatement
import io.mayasoft.renpy.psi.RenPyShowStatement
import io.mayasoft.renpy.psi.RenPyTransformDeclaration
import io.mayasoft.renpy.psi.RenPyTransformStatement
import io.mayasoft.renpy.psi.RenPyVoiceStatement

class RenPyAssetDocumentationProvider : AbstractDocumentationProvider() {

    override fun generateDoc(element: PsiElement?, originalElement: PsiElement?): String? {
        if (element == null) return null

        when (element) {
            is RenPyImageDeclaration -> {
                val target = RenPyAssetUtil.resolveImage(element.project, element.text)
                return buildImageDoc(element.text.trim(), target as? PsiFile)
            }
            is RenPyImageStatement -> {
                val name = element.imageDeclaration?.text?.trim() ?: "image"
                val target = RenPyAssetUtil.resolveImage(element.project, name)
                return buildImageDoc(name, target as? PsiFile)
            }
            is RenPyScreenDeclaration -> {
                return "<html><body><h3>Ren'Py Screen</h3><p><b>${element.text.trim()}</b></p></body></html>"
            }
            is RenPyScreenStatement -> {
                val name = element.screenDeclaration?.text?.trim() ?: "screen"
                return "<html><body><h3>Ren'Py Screen</h3><p><b>$name</b></p></body></html>"
            }
            is RenPyTransformDeclaration -> {
                return "<html><body><h3>Ren'Py Transform</h3><p><b>${element.text.trim()}</b></p></body></html>"
            }
            is RenPyTransformStatement -> {
                val name = element.transformDeclaration?.text?.trim() ?: "transform"
                return "<html><body><h3>Ren'Py Transform</h3><p><b>$name</b></p></body></html>"
            }
            is PsiFile -> {
                val ext = element.virtualFile?.extension?.lowercase()
                if (ext in RenPyAssetUtil.IMAGE_EXTENSIONS) {
                    return buildImageDoc(element.name, element)
                } else if (ext in RenPyAssetUtil.AUDIO_EXTENSIONS) {
                    return buildAudioDoc(element.name, element)
                }
            }
        }

        val parent = originalElement?.parent
        if (parent is RenPySceneStatement || parent is RenPyShowStatement) {
            val text = originalElement.text.trim('"', '\'')
            val target = RenPyAssetUtil.resolveImage(originalElement.project, text)
            if (target is PsiFile) {
                return buildImageDoc(text, target)
            }
        } else if (parent is RenPyPlayStatement || parent is RenPyVoiceStatement) {
            val text = originalElement.text.trim('"', '\'')
            val target = RenPyAssetUtil.resolveAudio(originalElement.project, text)
            if (target != null) {
                return buildAudioDoc(text, target)
            }
        }

        return null
    }

    private fun buildImageDoc(name: String, file: PsiFile?): String {
        val vFile = file?.virtualFile
        val path = vFile?.path ?: "Declared in script"
        val size = vFile?.length?.let { formatBytes(it) } ?: "N/A"
        var dimensions = ""
        val bytes = try { vFile?.contentsToByteArray() } catch (_: Exception) { null }
        val base64 = if (bytes != null && bytes.isNotEmpty()) {
            try {
                val img = javax.imageio.ImageIO.read(java.io.ByteArrayInputStream(bytes))
                if (img != null) {
                    dimensions = "<p><b>Dimensions:</b> ${img.width} &times; ${img.height} px</p>"
                }
            } catch (_: Exception) {}
            java.util.Base64.getEncoder().encodeToString(bytes)
        } else null

        val mimeType = when (vFile?.extension?.lowercase()) {
            "jpg", "jpeg" -> "image/jpeg"
            "webp" -> "image/webp"
            "svg" -> "image/svg+xml"
            "gif" -> "image/gif"
            else -> "image/png"
        }

        val fileUrl = vFile?.url
        val imgTag = if (base64 != null) {
            "<p style='margin-top: 8px;'><img src='data:$mimeType;base64,$base64' width='220'/></p>"
        } else if (fileUrl != null) {
            "<p style='margin-top: 8px;'><img src='$fileUrl' width='220'/></p>"
        } else ""

        return """
            <html>
            <body>
            <h3>Ren'Py Image</h3>
            <p><b>Name:</b> $name</p>
            <p><b>Path:</b> $path</p>
            <p><b>File size:</b> $size</p>
            $dimensions
            $imgTag
            </body>
            </html>
        """.trimIndent()
    }

    private fun buildAudioDoc(name: String, file: PsiFile): String {
        val vFile = file.virtualFile
        val path = vFile?.path ?: file.name
        val size = vFile?.length?.let { formatBytes(it) } ?: "N/A"
        val ext = vFile?.extension?.uppercase() ?: "AUDIO"

        return """
            <html>
            <body>
            <h3>Ren'Py Audio ($ext)</h3>
            <p><b>Track:</b> $name</p>
            <p><b>Path:</b> $path</p>
            <p><b>File size:</b> $size</p>
            </body>
            </html>
        """.trimIndent()
    }

    private fun formatBytes(bytes: Long): String = when {
        bytes < 1024 -> "$bytes B"
        bytes < 1024 * 1024 -> String.format("%.1f KB", bytes / 1024.0)
        else -> String.format("%.2f MB", bytes / (1024.0 * 1024.0))
    }
}
