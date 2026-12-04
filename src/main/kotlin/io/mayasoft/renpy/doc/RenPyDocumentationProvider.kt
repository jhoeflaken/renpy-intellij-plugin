package io.mayasoft.renpy.doc

import com.intellij.lang.documentation.AbstractDocumentationProvider
import com.intellij.openapi.editor.Editor
import com.intellij.psi.PsiElement
import com.intellij.psi.PsiFile
import io.mayasoft.renpy.assets.RenPyAssetUtil
import io.mayasoft.renpy.psi.*

class RenPyDocumentationProvider : AbstractDocumentationProvider() {

    override fun getCustomDocumentationElement(
        editor: Editor,
        file: PsiFile,
        contextElement: PsiElement?,
        targetOffset: Int
    ): PsiElement? {
        if (contextElement != null) return contextElement
        return file.findElementAt(targetOffset)
    }

    override fun generateDoc(element: PsiElement?, originalElement: PsiElement?): String? {
        if (element == null && originalElement == null) return null
        val target = element ?: originalElement ?: return null

        // 1. Asset & Media Documentation
        when (target) {
            is RenPyImageDeclaration -> {
                val resolved = RenPyAssetUtil.resolveImage(target.project, target.text)
                return buildImageDoc(target.text.trim(), resolved as? PsiFile)
            }
            is RenPyImageStatement -> {
                val name = target.imageDeclaration?.text?.trim() ?: "image"
                val resolved = RenPyAssetUtil.resolveImage(target.project, name)
                return buildImageDoc(name, resolved as? PsiFile)
            }
            is RenPyScreenDeclaration -> {
                return buildDocCard("Screen", target.text.trim(), "Defines a user interface screen in Ren'Py Screen Language.", "https://www.renpy.org/doc/html/screens.html")
            }
            is RenPyScreenStatement -> {
                val name = target.screenDeclaration?.text?.trim() ?: "screen"
                return buildDocCard("Screen", name, "Defines a user interface screen in Ren'Py Screen Language.", "https://www.renpy.org/doc/html/screens.html")
            }
            is RenPyTransformDeclaration -> {
                return buildDocCard("Transform", target.text.trim(), "Defines an Animation and Transformation Language (ATL) transform.", "https://www.renpy.org/doc/html/atl.html")
            }
            is RenPyTransformStatement -> {
                val name = target.transformDeclaration?.text?.trim() ?: "transform"
                return buildDocCard("Transform", name, "Defines an Animation and Transformation Language (ATL) transform.", "https://www.renpy.org/doc/html/atl.html")
            }
            is RenPyLabelDeclaration -> {
                return buildDocCard("Label", target.text.trim(), "Marks a point in script that can be jumped or called to.", "https://www.renpy.org/doc/html/label.html")
            }
            is RenPyLabelStatement -> {
                val name = target.labelDeclaration.text.trim()
                return buildDocCard("Label", name, "Marks a point in script that can be jumped or called to.", "https://www.renpy.org/doc/html/label.html")
            }
            is RenPyStoreDeclaration -> {
                return buildDocCard("Store Variable", target.text.trim(), "Defined variable or character constant in the Ren'Py store.", "https://www.renpy.org/doc/html/python.html#defining-and-defaulting-variables")
            }
            is PsiFile -> {
                val ext = target.virtualFile?.extension?.lowercase()
                if (ext in RenPyAssetUtil.IMAGE_EXTENSIONS) {
                    return buildImageDoc(target.name, target)
                } else if (ext in RenPyAssetUtil.AUDIO_EXTENSIONS) {
                    return buildAudioDoc(target.name, target)
                }
            }
        }

        // 2. Direct media asset resolution for string literals or paths
        val tokenText = (originalElement?.text ?: target.text).trim().trim('"', '\'')
        val ext = tokenText.substringAfterLast('.', "").lowercase()
        if (ext in RenPyAssetUtil.IMAGE_EXTENSIONS || tokenText.contains('/') || ext in RenPyAssetUtil.AUDIO_EXTENSIONS) {
            val resolvedDirectImage = RenPyAssetUtil.resolveImage(target.project, tokenText)
            if (resolvedDirectImage is PsiFile) return buildImageDoc(tokenText, resolvedDirectImage)

            val resolvedDirectAudio = RenPyAssetUtil.resolveAudio(target.project, tokenText)
            if (resolvedDirectAudio != null) return buildAudioDoc(tokenText, resolvedDirectAudio)
        }

        // 3. Keyword, Statement & Built-in documentation from text token
        val doc = getBuiltInDoc(tokenText)
        if (doc != null) return doc

        val cleanToken = tokenText.substringBefore('=').substringBefore('(').trim().trim('"', '\'')
        if (cleanToken.isNotEmpty() && cleanToken != tokenText) {
            val cleanDoc = getBuiltInDoc(cleanToken)
            if (cleanDoc != null) return cleanDoc
        }

        // Check dotted identifier around caret position
        val containingFile = (originalElement ?: target).containingFile
        val textOffset = (originalElement ?: target).textOffset
        if (containingFile != null && textOffset >= 0 && textOffset < containingFile.textLength) {
            val fileText = containingFile.text
            var start = textOffset
            while (start > 0 && (fileText[start - 1].isLetterOrDigit() || fileText[start - 1] == '_' || fileText[start - 1] == '.')) {
                start--
            }
            var end = textOffset
            while (end < fileText.length && (fileText[end].isLetterOrDigit() || fileText[end] == '_' || fileText[end] == '.')) {
                end++
            }
            if (start < end) {
                val candidate = fileText.substring(start, end).trim('.')
                val candidateDoc = getBuiltInDoc(candidate)
                if (candidateDoc != null) return candidateDoc
            }
        }

        val parent = originalElement?.parent ?: target.parent
        val parentText = parent?.text?.trim()?.trim('"', '\'')
        if (parentText != null) {
            val parentDoc = getBuiltInDoc(parentText)
            if (parentDoc != null) return parentDoc

            val cleanParent = parentText.substringBefore('=').substringBefore('(').trim().trim('"', '\'')
            if (cleanParent.isNotEmpty() && cleanParent != parentText) {
                val cleanParentDoc = getBuiltInDoc(cleanParent)
                if (cleanParentDoc != null) return cleanParentDoc
            }
        }

        when (parent) {
            is RenPySceneStatement, is RenPyShowStatement -> {
                val resolved = RenPyAssetUtil.resolveImage(target.project, tokenText)
                if (resolved is PsiFile) return buildImageDoc(tokenText, resolved)
            }
            is RenPyPlayStatement, is RenPyVoiceStatement, is RenPyQueueStatement -> {
                val resolved = RenPyAssetUtil.resolveAudio(target.project, tokenText)
                if (resolved != null) return buildAudioDoc(tokenText, resolved)
            }
        }

        return null
    }

    private fun getBuiltInDoc(key: String): String? {
        val catalogEntry = io.mayasoft.renpy.catalog.RenPyBuiltInCatalog.find(key)
        if (catalogEntry != null) {
            // For statements that also share names with screen actions (like jump, show, hide, return), prefer DOCS
            if (catalogEntry.category == "Screen Action" && DOCS.containsKey(key.lowercase())) {
                val docEntry = DOCS[key.lowercase()]!!
                return buildDocCard(docEntry.category, docEntry.title, docEntry.description, docEntry.link, docEntry.example)
            }
            return buildCatalogDoc(catalogEntry)
        }
        val charParam = io.mayasoft.renpy.catalog.RenPyBuiltInCatalog.CHARACTER_PARAMS.firstOrNull { it.name.equals(key, ignoreCase = true) }
        if (charParam != null) {
            val typeInfo = if (charParam.type != null) " (Type: <code>${charParam.type}</code>)" else ""
            return buildDocCard(
                "Character Parameter",
                charParam.name,
                "${charParam.description ?: "Parameter for Character creation."}$typeInfo",
                "https://www.renpy.org/doc/html/dialogue.html#Character"
            )
        }
        val docEntry = DOCS[key] ?: DOCS[key.lowercase()] ?: return null
        return buildDocCard(docEntry.category, docEntry.title, docEntry.description, docEntry.link, docEntry.example)
    }

    private fun buildCatalogDoc(entry: io.mayasoft.renpy.catalog.BuiltInEntry): String {
        val linkHtml = if (entry.docUrl != null) "<p><a href='${entry.docUrl}'>Ren'Py Official Documentation &raquo;</a></p>" else ""
        val exampleHtml = if (entry.example != null) "<p><b>Example:</b></p><pre><code>${entry.example}</code></pre>" else ""
        val returnHtml = if (entry.returnType != null) "<p><b>Returns:</b> <code>${entry.returnType}</code></p>" else ""

        val paramsHtml = if (entry.parameters.isNotEmpty()) {
            val rows = entry.parameters.joinToString("") { param ->
                val typeStr = if (param.type != null) " <i>(${param.type})</i>" else ""
                val defStr = if (param.defaultValue != null) " [default: <code>${param.defaultValue}</code>]" else ""
                val descStr = if (param.description != null) " - ${param.description}" else ""
                "<li><b>${param.name}</b>$typeStr$defStr$descStr</li>"
            }
            "<p><b>Parameters:</b></p><ul>$rows</ul>"
        } else ""

        return """
            <html>
            <body>
            <small style='color: #888;'>Ren'Py ${entry.category}</small>
            <h3>${entry.name}</h3>
            <p><code>${entry.signature}</code></p>
            <p>${entry.description}</p>
            $paramsHtml
            $returnHtml
            $exampleHtml
            $linkHtml
            </body>
            </html>
        """.trimIndent()
    }

    private fun buildDocCard(
        category: String,
        title: String,
        description: String,
        link: String? = null,
        example: String? = null
    ): String {
        val linkHtml = if (link != null) "<p><a href='$link'>Ren'Py Official Documentation &raquo;</a></p>" else ""
        val exampleHtml = if (example != null) "<pre><code>$example</code></pre>" else ""
        return """
            <html>
            <body>
            <small style='color: #888;'>Ren'Py $category</small>
            <h3>$title</h3>
            <p>$description</p>
            $exampleHtml
            $linkHtml
            </body>
            </html>
        """.trimIndent()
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
            <small style='color: #888;'>Ren'Py Image</small>
            <h3>$name</h3>
            <p><b>Type:</b> Image File</p>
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
            <small style='color: #888;'>Ren'Py Asset</small>
            <h3>$name</h3>
            <p><b>Type:</b> Audio Track ($ext)</p>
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

private data class DocEntry(
    val category: String,
    val title: String,
    val description: String,
    val link: String? = null,
    val example: String? = null
)

private val DOCS = mapOf(
            "label" to DocEntry(
                "Statement",
                "label &lt;name&gt;:",
                "Defines an entry point and target for <code>jump</code> and <code>call</code> statements.",
                "https://www.renpy.org/doc/html/label.html",
                "label start:\n    \"Welcome to Ren'Py!\"\n    return"
            ),
            "jump" to DocEntry(
                "Statement",
                "jump &lt;target&gt;",
                "Transfers control unconditionally to the target label without saving a return address.",
                "https://www.renpy.org/doc/html/label.html#jump-statement",
                "jump chapter_two"
            ),
            "call" to DocEntry(
                "Statement",
                "call &lt;target&gt; [pass (...)] [from &lt;name&gt;]",
                "Calls a target label as a subroutine and returns when a <code>return</code> statement is reached.",
                "https://www.renpy.org/doc/html/label.html#call-statement",
                "call show_intro from _intro"
            ),
            "scene" to DocEntry(
                "Statement",
                "scene [image] [with transition]",
                "Clears all images from the current layer and optionally displays a background image.",
                "https://www.renpy.org/doc/html/displaying_images.html#scene-statement",
                "scene bg meadow with fade"
            ),
            "show" to DocEntry(
                "Statement",
                "show &lt;image&gt; [at transform] [as tag] [with transition]",
                "Displays an image on a layer with optional ATL transforms and transitions.",
                "https://www.renpy.org/doc/html/displaying_images.html#show-statement",
                "show eileen happy at right with dissolve"
            ),
            "hide" to DocEntry(
                "Statement",
                "hide &lt;image&gt; [with transition]",
                "Hides an image with the given tag from the display layer.",
                "https://www.renpy.org/doc/html/displaying_images.html#hide-statement",
                "hide eileen with dissolve"
            ),
            "with" to DocEntry(
                "Statement",
                "with &lt;transition&gt;",
                "Applies a visual transition (such as <code>dissolve</code>, <code>fade</code>, <code>pixellate</code>) to the scene.",
                "https://www.renpy.org/doc/html/transitions.html",
                "with dissolve"
            ),
            "image" to DocEntry(
                "Statement",
                "image &lt;name&gt; = &lt;displayable&gt;",
                "Binds an image name to an image file, composite or animated displayable.",
                "https://www.renpy.org/doc/html/displaying_images.html#image-statement",
                "image eileen happy = \"eileen_happy.png\""
            ),
            "play" to DocEntry(
                "Statement",
                "play &lt;channel&gt; &lt;file&gt; [fadein t] [fadeout t] [loop|noloop] [volume v]",
                "Plays audio on the specified channel (such as <code>music</code>, <code>sound</code>, or <code>voice</code>).",
                "https://www.renpy.org/doc/html/audio.html#play-statement",
                "play music \"theme.ogg\" fadein 1.0 loop"
            ),
            "stop" to DocEntry(
                "Statement",
                "stop &lt;channel&gt; [fadeout t]",
                "Stops audio playback on the specified channel with an optional fadeout duration.",
                "https://www.renpy.org/doc/html/audio.html#stop-statement",
                "stop music fadeout 1.5"
            ),
            "queue" to DocEntry(
                "Statement",
                "queue &lt;channel&gt; &lt;file&gt;",
                "Queues an audio file to play after the current track on the channel finishes.",
                "https://www.renpy.org/doc/html/audio.html#queue-statement",
                "queue music \"track2.ogg\""
            ),
            "voice" to DocEntry(
                "Statement",
                "voice &lt;file&gt;",
                "Plays a voice audio file synchronized with the subsequent dialogue line.",
                "https://www.renpy.org/doc/html/voice.html",
                "voice \"e_001.ogg\"\ne \"Hello, nice to meet you!\""
            ),
            "define" to DocEntry(
                "Statement",
                "define &lt;name&gt; = &lt;value&gt;",
                "Declares a constant or Character object at initialization time.",
                "https://www.renpy.org/doc/html/python.html#defining-and-defaulting-variables",
                "define e = Character(\"Eileen\", color=\"#c8ffc8\")"
            ),
            "default" to DocEntry(
                "Statement",
                "default &lt;name&gt; = &lt;value&gt;",
                "Declares a variable with an initial value that participates in save games.",
                "https://www.renpy.org/doc/html/python.html#defining-and-defaulting-variables",
                "default points = 0"
            ),
            "init" to DocEntry(
                "Statement",
                "init [priority] python:",
                "Executes a block of code at Ren'Py initialization time, ordered by optional priority.",
                "https://www.renpy.org/doc/html/python.html#init-python-statement",
                "init python:\n    def calculate_score(val):\n        return val * 10"
            ),
            "python" to DocEntry(
                "Statement",
                "python [early|hide]:",
                "Executes an indented block of Python code during script flow.",
                "https://www.renpy.org/doc/html/python.html#python-statement",
                "python:\n    points += 10\n    renpy.notify(\"Gained 10 points!\")"
            ),
            "screen" to DocEntry(
                "Statement",
                "screen &lt;name&gt;([params]):",
                "Defines a reusable user interface screen using Screen Language statements.",
                "https://www.renpy.org/doc/html/screens.html#screen-statement",
                "screen stats():\n    frame:\n        text \"Points: [points]\""
            ),
            "transform" to DocEntry(
                "Statement",
                "transform &lt;name&gt;([params]):",
                "Defines an Animation & Transformation Language (ATL) transform.",
                "https://www.renpy.org/doc/html/atl.html#transform-statement",
                "transform slide_in:\n    xalign -1.0\n    linear 0.5 xalign 0.5"
            ),
            "translate" to DocEntry(
                "Statement",
                "translate &lt;language&gt; &lt;label|strings|style&gt;:",
                "Defines dialogue, string, or styling translations for multilingual visual novels.",
                "https://www.renpy.org/doc/html/translation.html",
                "translate dutch start:\n    e \"Hallo wereld!\""
            ),
            "menu" to DocEntry(
                "Statement",
                "menu [name]:",
                "Presents an interactive choice menu to the player.",
                "https://www.renpy.org/doc/html/menus.html",
                "menu:\n    \"Take the left path\":\n        jump left_path\n    \"Take the right path\":\n        jump right_path"
            ),
            "return" to DocEntry(
                "Statement",
                "return [expression]",
                "Returns from the current <code>call</code>, or ends the game/returns to main menu if at top level.",
                "https://www.renpy.org/doc/html/label.html#return-statement",
                "return"
            ),
            "pass" to DocEntry(
                "Statement",
                "pass",
                "A no-op placeholder statement when a statement is syntactically required.",
                "https://www.renpy.org/doc/html/other.html#pass-statement",
                "pass"
            ),
            "Character" to DocEntry(
                "Built-in",
                "Character(name, ...)",
                "Creates a speaking Character object with custom display name, dialogue styling and avatar portraits.",
                "https://www.renpy.org/doc/html/dialogue.html#defining-character-objects",
                "define e = Character(\"Eileen\", color=\"#4bc\")"
            ),
            "config.name" to DocEntry(
                "Configuration",
                "config.name = \"Title\"",
                "Sets the human-readable title of the visual novel.",
                "https://www.renpy.org/doc/html/config.html#var-config.name",
                "define config.name = _(\"My Visual Novel\")"
            ),
            "config.version" to DocEntry(
                "Configuration",
                "config.version = \"1.0\"",
                "Sets the version number string of the game.",
                "https://www.renpy.org/doc/html/config.html#var-config.version",
                "define config.version = \"1.0.0\""
            ),
            "config.save_directory" to DocEntry(
                "Configuration",
                "config.save_directory = \"mygame-12345\"",
                "The name of the directory where save files and persistent data are stored.",
                "https://www.renpy.org/doc/html/config.html#var-config.save_directory"
            ),
            "config.window_title" to DocEntry(
                "Configuration",
                "config.window_title = \"Title\"",
                "The title of the operating system game window.",
                "https://www.renpy.org/doc/html/config.html#var-config.window_title"
            ),
            "renpy.pause" to DocEntry(
                "Function",
                "renpy.pause(delay=None, hard=False)",
                "Pauses execution for <code>delay</code> seconds, or until the user clicks.",
                "https://www.renpy.org/doc/html/other.html#renpy.pause",
                "$ renpy.pause(2.0)"
            ),
            "renpy.jump" to DocEntry(
                "Function",
                "renpy.jump(label)",
                "Causes the current statement to end, and jumps to the given label name.",
                "https://www.renpy.org/doc/html/statement_equivalents.html#renpy.jump"
            ),
            "renpy.call" to DocEntry(
                "Function",
                "renpy.call(label, *args, **kwargs)",
                "Calls the given label as a subroutine.",
                "https://www.renpy.org/doc/html/statement_equivalents.html#renpy.call"
            ),
            "renpy.notify" to DocEntry(
                "Function",
                "renpy.notify(message)",
                "Displays a transient notification popup message on screen.",
                "https://www.renpy.org/doc/html/other.html#renpy.notify",
                "$ renpy.notify(\"Achievement Unlocked!\")"
            ),
            "xalign" to DocEntry(
                "ATL Property",
                "xalign &lt;float&gt;",
                "Sets both <code>xpos</code> and <code>xanchor</code> to the same float value (0.0=left, 0.5=center, 1.0=right).",
                "https://www.renpy.org/doc/html/atl.html#warpers-and-properties"
            ),
            "yalign" to DocEntry(
                "ATL Property",
                "yalign &lt;float&gt;",
                "Sets both <code>ypos</code> and <code>yanchor</code> to the same float value (0.0=top, 0.5=center, 1.0=bottom).",
                "https://www.renpy.org/doc/html/atl.html#warpers-and-properties"
            ),
            "linear" to DocEntry(
                "ATL Warper",
                "linear &lt;duration&gt; ...",
                "Interpolates transform properties smoothly in a linear time progression.",
                "https://www.renpy.org/doc/html/atl.html#warpers-and-properties",
                "linear 1.0 alpha 1.0 xalign 0.5"
            ),
            "ease" to DocEntry(
                "ATL Warper",
                "ease &lt;duration&gt; ...",
                "Interpolates transform properties with smooth ease-in and ease-out acceleration curve.",
                "https://www.renpy.org/doc/html/atl.html#warpers-and-properties",
                "ease 0.5 xpos 300"
            )
        )
