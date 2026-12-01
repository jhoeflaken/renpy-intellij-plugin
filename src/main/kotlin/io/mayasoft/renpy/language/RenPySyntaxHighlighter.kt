package io.mayasoft.renpy.language

import com.intellij.lexer.FlexAdapter
import com.intellij.lexer.Lexer
import com.intellij.openapi.editor.DefaultLanguageHighlighterColors
import com.intellij.openapi.editor.colors.TextAttributesKey
import com.intellij.openapi.fileTypes.SyntaxHighlighterBase
import com.intellij.openapi.fileTypes.SyntaxHighlighterFactory
import com.intellij.openapi.project.Project
import com.intellij.openapi.vfs.VirtualFile
import com.intellij.psi.tree.IElementType
import io.mayasoft.renpy.lexer.RenPyHighlightingLexer
import io.mayasoft.renpy.lexer.RenPyTypes

class RenPySyntaxHighlighter : SyntaxHighlighterBase() {
    override fun getHighlightingLexer(): Lexer = FlexAdapter(RenPyHighlightingLexer(null))

    override fun getTokenHighlights(tokenType: IElementType): Array<TextAttributesKey> = when (tokenType) {
        RenPyTypes.LABEL, RenPyTypes.IF, RenPyTypes.ELIF, RenPyTypes.WHILE, RenPyTypes.RETURN,
        RenPyTypes.MENU, RenPyTypes.JUMP, RenPyTypes.CALL, RenPyTypes.INIT, RenPyTypes.PYTHON,
        RenPyTypes.DEFINE, RenPyTypes.DEFAULT, RenPyTypes.PASS,
        RenPyTypes.SCENE, RenPyTypes.SHOW, RenPyTypes.HIDE, RenPyTypes.WITH,
        RenPyTypes.IMAGE, RenPyTypes.PLAY, RenPyTypes.STOP, RenPyTypes.QUEUE, RenPyTypes.VOICE, RenPyTypes.AT,
        RenPyTypes.SCREEN, RenPyTypes.TRANSFORM, RenPyTypes.TRANSLATE, RenPyTypes.STRINGS, RenPyTypes.STYLE,
        RenPyTypes.OLD, RenPyTypes.NEW -> pack(KEYWORD)
        RenPyTypes.STRING -> pack(STRING)
        RenPyTypes.COMMENT -> pack(COMMENT)
        RenPyTypes.COLON -> pack(COLON)
        else -> TextAttributesKey.EMPTY_ARRAY
    }

    companion object {
        @JvmField val KEYWORD = TextAttributesKey.createTextAttributesKey("RENPY_KEYWORD", DefaultLanguageHighlighterColors.KEYWORD)
        @JvmField val STRING = TextAttributesKey.createTextAttributesKey("RENPY_STRING", DefaultLanguageHighlighterColors.STRING)
        @JvmField val COMMENT = TextAttributesKey.createTextAttributesKey("RENPY_COMMENT", DefaultLanguageHighlighterColors.LINE_COMMENT)
        @JvmField val COLON = TextAttributesKey.createTextAttributesKey("RENPY_COLON", DefaultLanguageHighlighterColors.SEMICOLON)
    }
}

class RenPySyntaxHighlighterFactory : SyntaxHighlighterFactory() {
    override fun getSyntaxHighlighter(project: Project?, virtualFile: VirtualFile?) = RenPySyntaxHighlighter()
}
