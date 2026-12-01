package io.mayasoft.renpy.proof

import com.intellij.lexer.FlexAdapter
import com.intellij.lexer.LexerBase
import com.intellij.psi.TokenType
import com.intellij.psi.tree.IElementType
import io.mayasoft.renpy.lexer.RenPyIndentationProcessor
import io.mayasoft.renpy.lexer.RenPyLogicalLineScanner
import io.mayasoft.renpy.lexer.RenPyTokenMerger
import io.mayasoft.renpy.lexer.RenPyTypes
import io.mayasoft.renpy.lexer.model.RenPyToken
import io.mayasoft.renpy.proof.psi.ProofTypes

class ProofParserLexer : LexerBase() {
    private var buffer: CharSequence = ""
    private var tokens = emptyList<RenPyToken>()
    private var index = 0

    override fun start(buffer: CharSequence, startOffset: Int, endOffset: Int, initialState: Int) {
        require(startOffset == 0 && endOffset == buffer.length && initialState == 0) {
            "The proof parser lexer supports complete files only"
        }
        this.buffer = buffer
        val lexer = FlexAdapter(ProofFlexLexer(null))
        lexer.start(buffer)
        val lexicalTokens = mutableListOf<RenPyToken>()
        while (lexer.tokenType != null) {
            lexicalTokens += RenPyToken(lexer.tokenType!!, lexer.tokenStart, lexer.tokenEnd)
            lexer.advance()
        }
        val lines = RenPyLogicalLineScanner().scan(buffer).logicalLines
        val events = RenPyIndentationProcessor().process(lines, buffer.length).events
        tokens = RenPyTokenMerger().merge(buffer, lexicalTokens, events)
        index = 0
    }

    override fun getState(): Int = 0

    override fun getTokenType(): IElementType? = tokens.getOrNull(index)?.type?.let {
        when (it) {
            RenPyTypes.WHITE_SPACE -> TokenType.WHITE_SPACE
            RenPyTypes.BAD_CHARACTER -> TokenType.BAD_CHARACTER
            RenPyTypes.IDENTIFIER -> ProofTypes.IDENTIFIER
            RenPyTypes.LABEL -> ProofTypes.LABEL
            RenPyTypes.IF -> ProofTypes.IF
            RenPyTypes.RETURN -> ProofTypes.RETURN
            RenPyTypes.PASS -> ProofTypes.PASS
            RenPyTypes.COLON -> ProofTypes.COLON
            RenPyTypes.NEWLINE -> ProofTypes.NEWLINE
            RenPyTypes.INDENT -> ProofTypes.INDENT
            RenPyTypes.DEDENT -> ProofTypes.DEDENT
            else -> error("Unexpected proof token: $it")
        }
    }

    override fun getTokenStart(): Int = tokens.getOrNull(index)?.startOffset ?: buffer.length
    override fun getTokenEnd(): Int = tokens.getOrNull(index)?.endOffset ?: buffer.length
    override fun advance() { index++ }
    override fun getBufferSequence(): CharSequence = buffer
    override fun getBufferEnd(): Int = buffer.length
}
