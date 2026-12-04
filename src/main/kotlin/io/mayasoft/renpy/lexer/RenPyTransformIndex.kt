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

private val TRANSFORM_NAME_TOKENS = setOf(
    RenPyTypes.IDENTIFIER, RenPyTypes.EXPRESSION, RenPyTypes.MENU,
    RenPyTypes.JUMP, RenPyTypes.CALL, RenPyTypes.SCREEN, RenPyTypes.FROM,
    RenPyTypes.INIT, RenPyTypes.PYTHON, RenPyTypes.ELIF, RenPyTypes.WHILE,
    RenPyTypes.SCENE, RenPyTypes.SHOW, RenPyTypes.HIDE, RenPyTypes.WITH,
    RenPyTypes.IMAGE, RenPyTypes.PLAY, RenPyTypes.STOP, RenPyTypes.QUEUE, RenPyTypes.VOICE,
    RenPyTypes.TRANSFORM, RenPyTypes.TRANSLATE, RenPyTypes.STRINGS, RenPyTypes.STYLE,
    RenPyTypes.OLD, RenPyTypes.NEW, RenPyTypes.AT
)

private fun isTransformName(type: IElementType?) = type in TRANSFORM_NAME_TOKENS

@Suppress("CompanionObjectInExtension", "DuplicatedCode")
class RenPyTransformIndex : ScalarIndexExtension<String>() {
    override fun getName(): ID<String, Void> = NAME
    override fun getVersion(): Int = 1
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

        while (lexer.tokenType != null) {
            ProgressManager.checkCanceled()
            if (lexer.tokenType == RenPyTypes.TRANSFORM) {
                val pos = lexer.currentPosition
                lexer.advance()
                skipTrivia()
                if (isTransformName(lexer.tokenType)) {
                    keys[lexer.tokenText] = null
                }
                lexer.restore(pos)
            }
            lexer.advance()
        }
        keys
    }

    companion object {
        @JvmField
        val NAME: ID<String, Void> = ID.create("io.mayasoft.renpy.transformIndex")
    }
}
