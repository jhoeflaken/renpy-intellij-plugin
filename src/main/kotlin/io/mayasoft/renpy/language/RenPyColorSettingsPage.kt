package io.mayasoft.renpy.language

import com.intellij.openapi.editor.colors.TextAttributesKey
import com.intellij.openapi.fileTypes.SyntaxHighlighter
import com.intellij.openapi.options.colors.AttributesDescriptor
import com.intellij.openapi.options.colors.ColorDescriptor
import com.intellij.openapi.options.colors.ColorSettingsPage
import io.mayasoft.renpy.i18n.MessageBundle
import javax.swing.Icon

class RenPyColorSettingsPage : ColorSettingsPage {
    override fun getIcon(): Icon = RenpyFileType.icon
    override fun getHighlighter(): SyntaxHighlighter = RenPySyntaxHighlighter()
    override fun getDemoText(): String = """
        # A short Ren'Py scene
        label start:
            if ready:
                narrator "Hello!"
            return
    """.trimIndent()
    override fun getAdditionalHighlightingTagToDescriptorMap(): Map<String, TextAttributesKey>? = null
    override fun getAttributeDescriptors(): Array<AttributesDescriptor> = arrayOf(
        AttributesDescriptor(MessageBundle.message("color.keyword"), RenPySyntaxHighlighter.KEYWORD),
        AttributesDescriptor(MessageBundle.message("color.string"), RenPySyntaxHighlighter.STRING),
        AttributesDescriptor(MessageBundle.message("color.comment"), RenPySyntaxHighlighter.COMMENT),
        AttributesDescriptor(MessageBundle.message("color.colon"), RenPySyntaxHighlighter.COLON),
    )
    override fun getColorDescriptors(): Array<ColorDescriptor> = ColorDescriptor.EMPTY_ARRAY
    override fun getDisplayName(): String = MessageBundle.message("renpy.settings.display.name")
}
