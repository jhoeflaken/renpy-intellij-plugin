package io.mayasoft.renpy.doc

import com.intellij.lang.documentation.AbstractDocumentationProvider
import com.intellij.psi.PsiElement
import com.intellij.psi.PsiFile
import io.mayasoft.renpy.assets.RenPyAssetUtil
import io.mayasoft.renpy.psi.RenPyCallStatement
import io.mayasoft.renpy.psi.RenPyDefaultStatement
import io.mayasoft.renpy.psi.RenPyDefineStatement
import io.mayasoft.renpy.psi.RenPyHideStatement
import io.mayasoft.renpy.psi.RenPyImageDeclaration
import io.mayasoft.renpy.psi.RenPyImageStatement
import io.mayasoft.renpy.psi.RenPyJumpStatement
import io.mayasoft.renpy.psi.RenPyLabelDeclaration
import io.mayasoft.renpy.psi.RenPyLabelStatement
import io.mayasoft.renpy.psi.RenPyMenuStatement
import io.mayasoft.renpy.psi.RenPyPlayStatement
import io.mayasoft.renpy.psi.RenPyQueueStatement
import io.mayasoft.renpy.psi.RenPySceneStatement
import io.mayasoft.renpy.psi.RenPyScreenDeclaration
import io.mayasoft.renpy.psi.RenPyScreenStatement
import io.mayasoft.renpy.psi.RenPyShowStatement
import io.mayasoft.renpy.psi.RenPyStopStatement
import io.mayasoft.renpy.psi.RenPyStoreDeclaration
import io.mayasoft.renpy.psi.RenPyTransformDeclaration
import io.mayasoft.renpy.psi.RenPyTransformStatement
import io.mayasoft.renpy.psi.RenPyTranslateStatement
import io.mayasoft.renpy.psi.RenPyVoiceStatement
import io.mayasoft.renpy.psi.RenPyWithStatement

class RenPyDocumentationProvider : AbstractDocumentationProvider() {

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
                val name = target.labelDeclaration?.text?.trim() ?: "label"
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

        // 2. Keyword, Statement & Built-in documentation from text token
        val tokenText = (originalElement?.text ?: target.text).trim().trim('"', '\'')
        val doc = getBuiltInDoc(tokenText)
        if (doc != null) return doc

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
        val entry = DOCS[key] ?: DOCS[key.lowercase()] ?: return null
        return buildDocCard(entry.category, entry.title, entry.description, entry.link, entry.example)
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
        val fileUrl = vFile?.url

        val imgTag = if (fileUrl != null) "<p><img src='$fileUrl' width='160'/></p>" else ""
        return """
            <html>
            <body>
            <small style='color: #888;'>Ren'Py Asset</small>
            <h3>$name</h3>
            <p><b>Type:</b> Image File</p>
            <p><b>Path:</b> $path</p>
            <p><b>File size:</b> $size</p>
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

    private data class DocEntry(
        val category: String,
        val title: String,
        val description: String,
        val link: String? = null,
        val example: String? = null
    )

    companion object {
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
    }
}
