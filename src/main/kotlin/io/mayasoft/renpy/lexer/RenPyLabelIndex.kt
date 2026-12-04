package io.mayasoft.renpy.lexer

import com.intellij.lexer.FlexAdapter
import com.intellij.openapi.progress.ProgressManager
import com.intellij.psi.tree.IElementType
import com.intellij.util.indexing.DataIndexer
import com.intellij.util.indexing.DefaultFileTypeSpecificInputFilter
import com.intellij.util.indexing.FileContent
import com.intellij.util.indexing.ID
import com.intellij.util.indexing.ScalarIndexExtension
import com.intellij.util.io.EnumeratorStringDescriptor
import com.intellij.util.io.KeyDescriptor
import io.mayasoft.renpy.language.RenpyFileType

private val DECLARATION_STARTS = setOf(RenPyTypes.LABEL, RenPyTypes.MENU, RenPyTypes.FROM)
private val NAME_TOKENS = setOf(
    RenPyTypes.IDENTIFIER, RenPyTypes.EXPRESSION, RenPyTypes.MENU,
    RenPyTypes.JUMP, RenPyTypes.CALL, RenPyTypes.SCREEN, RenPyTypes.FROM,
    RenPyTypes.INIT, RenPyTypes.PYTHON, RenPyTypes.ELIF, RenPyTypes.WHILE,
    RenPyTypes.SCENE, RenPyTypes.SHOW, RenPyTypes.HIDE, RenPyTypes.WITH,
    RenPyTypes.IMAGE, RenPyTypes.PLAY, RenPyTypes.STOP, RenPyTypes.QUEUE, RenPyTypes.VOICE,
    RenPyTypes.TRANSFORM, RenPyTypes.TRANSLATE, RenPyTypes.STRINGS, RenPyTypes.STYLE,
    RenPyTypes.OLD, RenPyTypes.NEW, RenPyTypes.AT
)

private fun isName(type: IElementType?) = type in NAME_TOKENS

@Suppress("CompanionObjectInExtension", "DuplicatedCode")
class RenPyLabelIndex : ScalarIndexExtension<String>() {
    override fun getName(): ID<String, Void> = NAME
    override fun getVersion(): Int = 5
    override fun dependsOnFileContent(): Boolean = true
    override fun getKeyDescriptor(): KeyDescriptor<String> = EnumeratorStringDescriptor.INSTANCE
    override fun getInputFilter() = DefaultFileTypeSpecificInputFilter(RenpyFileType)

    override fun getIndexer(): DataIndexer<String, Void, FileContent> = DataIndexer { input ->
        val lexer = FlexAdapter(RenPyFlexLexer(null))
        val keys = mutableMapOf<String, Void?>()
        lexer.start(input.contentAsText)

        fun skipTrivia() {
            while (lexer.tokenType == RenPyTypes.WHITE_SPACE || lexer.tokenType == RenPyTypes.COMMENT) lexer.advance()
        }

        fun addName(): Boolean {
            if (!isName(lexer.tokenType)) return false
            keys[lexer.tokenText] = null
            lexer.advance()
            return true
        }

        while (lexer.tokenType != null) {
            ProgressManager.checkCanceled()
            if (lexer.tokenType in DECLARATION_STARTS) {
                val position = lexer.currentPosition
                // Index both components; PSI later verifies scope and whether this is a declaration.
                lexer.advance()
                skipTrivia()
                if (lexer.tokenType == RenPyTypes.DOT) lexer.advance()
                skipTrivia()
                if (addName()) {
                    skipTrivia()
                    if (lexer.tokenType == RenPyTypes.DOT) {
                        lexer.advance()
                        skipTrivia()
                        addName()
                    }
                }
                lexer.restore(position)
            }
            lexer.advance()
        }
        keys
    }

    companion object {
        @JvmField
        val NAME: ID<String, Void> = ID.create("io.mayasoft.renpy.labelIndex")
    }
}
