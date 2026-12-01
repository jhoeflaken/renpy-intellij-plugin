package io.mayasoft.renpy.lexer

import com.intellij.lexer.FlexAdapter
import com.intellij.lexer.LexerBase
import com.intellij.psi.TokenType
import com.intellij.psi.tree.IElementType
import io.mayasoft.renpy.lexer.model.RenPyToken
import io.mayasoft.renpy.psi.RenPyPsiTypes

class RenPyParserLexer : LexerBase() {
    private var buffer: CharSequence = ""
    private var endOffset = 0
    private var tokens = emptyList<RenPyToken>()
    private var index = 0

    override fun start(buffer: CharSequence, startOffset: Int, endOffset: Int, initialState: Int) {
        require(startOffset == 0 && initialState == 0) { "Parser lexer requires a complete input" }
        this.buffer = buffer
        this.endOffset = endOffset
        val source = buffer.subSequence(0, endOffset)
        val lexer = FlexAdapter(RenPyFlexLexer(null))
        lexer.start(source)
        val lexicalTokens = mutableListOf<RenPyToken>()
        while (lexer.tokenType != null) {
            lexicalTokens += RenPyToken(lexer.tokenType!!, lexer.tokenStart, lexer.tokenEnd)
            lexer.advance()
        }
        val lines = RenPyLogicalLineScanner().scan(source).logicalLines
        val events = RenPyIndentationProcessor().process(lines, source.length).events
        tokens = RenPyTokenMerger().merge(source, lexicalTokens, events)
        index = 0
    }

    override fun getState() = 0

    override fun getTokenType(): IElementType? = tokens.getOrNull(index)?.type?.let {
        when (it) {
            RenPyTypes.WHITE_SPACE -> TokenType.WHITE_SPACE
            RenPyTypes.IDENTIFIER -> RenPyPsiTypes.IDENTIFIER
            RenPyTypes.LABEL -> RenPyPsiTypes.LABEL
            RenPyTypes.IF -> RenPyPsiTypes.IF
            RenPyTypes.ELIF -> RenPyPsiTypes.ELIF
            RenPyTypes.WHILE -> RenPyPsiTypes.WHILE
            RenPyTypes.RETURN -> RenPyPsiTypes.RETURN
            RenPyTypes.MENU -> RenPyPsiTypes.MENU
            RenPyTypes.JUMP -> RenPyPsiTypes.JUMP
            RenPyTypes.CALL -> RenPyPsiTypes.CALL
            RenPyTypes.SCREEN -> RenPyPsiTypes.SCREEN
            RenPyTypes.TRANSFORM -> RenPyPsiTypes.TRANSFORM
            RenPyTypes.TRANSLATE -> RenPyPsiTypes.TRANSLATE
            RenPyTypes.STRINGS -> RenPyPsiTypes.STRINGS
            RenPyTypes.STYLE -> RenPyPsiTypes.STYLE
            RenPyTypes.OLD -> RenPyPsiTypes.OLD
            RenPyTypes.NEW -> RenPyPsiTypes.NEW
            RenPyTypes.FROM -> RenPyPsiTypes.FROM
            RenPyTypes.PASS -> RenPyPsiTypes.PASS
            RenPyTypes.INIT -> RenPyPsiTypes.INIT
            RenPyTypes.PYTHON -> RenPyPsiTypes.PYTHON
            RenPyTypes.DEFINE -> RenPyPsiTypes.DEFINE
            RenPyTypes.DEFAULT -> RenPyPsiTypes.DEFAULT
            RenPyTypes.SCENE -> RenPyPsiTypes.SCENE
            RenPyTypes.SHOW -> RenPyPsiTypes.SHOW
            RenPyTypes.HIDE -> RenPyPsiTypes.HIDE
            RenPyTypes.WITH -> RenPyPsiTypes.WITH
            RenPyTypes.IMAGE -> RenPyPsiTypes.IMAGE
            RenPyTypes.PLAY -> RenPyPsiTypes.PLAY
            RenPyTypes.STOP -> RenPyPsiTypes.STOP
            RenPyTypes.QUEUE -> RenPyPsiTypes.QUEUE
            RenPyTypes.VOICE -> RenPyPsiTypes.VOICE
            RenPyTypes.AT -> RenPyPsiTypes.AT
            RenPyTypes.EQUALS -> RenPyPsiTypes.EQUALS
            RenPyTypes.NUMBER -> RenPyPsiTypes.NUMBER
            RenPyTypes.DOLLAR -> RenPyPsiTypes.DOLLAR
            RenPyTypes.EXPRESSION -> RenPyPsiTypes.EXPRESSION
            RenPyTypes.COLON -> RenPyPsiTypes.COLON
            RenPyTypes.DOT -> RenPyPsiTypes.DOT
            RenPyTypes.LPAREN -> RenPyPsiTypes.LPAREN
            RenPyTypes.RPAREN -> RenPyPsiTypes.RPAREN
            RenPyTypes.STRING -> RenPyPsiTypes.STRING
            RenPyTypes.NEWLINE -> RenPyPsiTypes.NEWLINE
            RenPyTypes.INDENT -> RenPyPsiTypes.INDENT
            RenPyTypes.DEDENT -> RenPyPsiTypes.DEDENT
            RenPyTypes.COMMENT -> RenPyTypes.COMMENT
            RenPyTypes.BAD_CHARACTER -> RenPyPsiTypes.OTHER
            else -> error("Unexpected token: $it")
        }
    }

    override fun getTokenStart() = tokens.getOrNull(index)?.startOffset ?: endOffset
    override fun getTokenEnd() = tokens.getOrNull(index)?.endOffset ?: endOffset
    override fun advance() { index++ }
    override fun getBufferSequence() = buffer
    override fun getBufferEnd() = endOffset
}
