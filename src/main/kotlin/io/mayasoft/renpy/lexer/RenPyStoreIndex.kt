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

private val STORE_NAME_TOKENS = setOf(
    RenPyTypes.IDENTIFIER, RenPyTypes.EXPRESSION, RenPyTypes.MENU,
    RenPyTypes.JUMP, RenPyTypes.CALL, RenPyTypes.SCREEN, RenPyTypes.FROM,
    RenPyTypes.INIT, RenPyTypes.PYTHON, RenPyTypes.ELIF, RenPyTypes.WHILE,
    RenPyTypes.SCENE, RenPyTypes.SHOW, RenPyTypes.HIDE, RenPyTypes.WITH,
    RenPyTypes.IMAGE, RenPyTypes.PLAY, RenPyTypes.STOP, RenPyTypes.QUEUE, RenPyTypes.VOICE,
    RenPyTypes.TRANSFORM, RenPyTypes.TRANSLATE, RenPyTypes.STRINGS, RenPyTypes.STYLE,
    RenPyTypes.OLD, RenPyTypes.NEW, RenPyTypes.AT
)

private fun isStoreName(type: IElementType?) = type in STORE_NAME_TOKENS

@Suppress("CompanionObjectInExtension", "DuplicatedCode")
class RenPyStoreIndex : ScalarIndexExtension<String>() {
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

        fun collectName(): String? {
            if (!isStoreName(lexer.tokenType)) return null
            val sb = StringBuilder(lexer.tokenText)
            lexer.advance()
            while (lexer.tokenType == RenPyTypes.DOT) {
                sb.append('.')
                lexer.advance()
                if (isStoreName(lexer.tokenType)) {
                    sb.append(lexer.tokenText)
                    lexer.advance()
                }
            }
            val fullName = sb.toString()
            keys[fullName] = null
            if ('.' in fullName) {
                keys[fullName.substringAfterLast('.')] = null
                keys[fullName.substringBefore('.')] = null
            }
            return fullName
        }

        while (lexer.tokenType != null) {
            ProgressManager.checkCanceled()
            val type = lexer.tokenType
            if (type == RenPyTypes.DEFINE || type == RenPyTypes.DEFAULT) {
                val pos = lexer.currentPosition
                lexer.advance()
                skipTrivia()
                if (lexer.tokenType == RenPyTypes.DOT) lexer.advance()
                skipTrivia()
                collectName()
                lexer.restore(pos)
            } else if (type == RenPyTypes.DOLLAR) {
                val pos = lexer.currentPosition
                lexer.advance()
                skipTrivia()
                collectName()
                lexer.restore(pos)
            }
            lexer.advance()
        }
        keys
    }

    companion object {
        @JvmField
        val NAME: ID<String, Void> = ID.create("io.mayasoft.renpy.storeIndex")
    }
}
