package io.mayasoft.renpy.lexer

import com.intellij.lexer.FlexAdapter
import com.intellij.lexer.LexerBase
import com.intellij.psi.TokenType
import com.intellij.psi.tree.IElementType
import io.mayasoft.renpy.lexer.model.RenPyToken
import io.mayasoft.renpy.psi.RenPyPsiTypes

/**
 * Two-phase hybrid lexer adapter bridging JFlex tokenization with indentation processing.
 *
 * Ren'Py, like Python, is an indentation-sensitive language where indentation level shifts
 * (`INDENT` and `DEDENT`) define syntactic blocks. Standard lexer generators (such as JFlex)
 * operate on regular expressions and cannot maintain an arbitrary indentation stack without state explosion.
 *
 * ### Lexing Pipeline:
 * 1. **Phase 1 (Lexical Scan):** [RenPyFlexLexer] tokenizes raw text into basic lexical tokens
 *    (keywords, identifiers, strings, symbols, operators).
 * 2. **Phase 2 (Logical Line Analysis):** [RenPyLogicalLineScanner] segments physical lines into
 *    logical lines, handling explicit line continuations (`\`) and bracket-delimited expressions
 *    (`()`, `[]`, `{}`) that span multiple physical lines.
 * 3. **Phase 3 (Indentation Stack):** [RenPyIndentationProcessor] evaluates column indentation levels
 *    across logical lines and emits synthetic `INDENT` and `DEDENT` events.
 * 4. **Phase 4 (Token Merging):** [RenPyTokenMerger] weaves the lexical tokens and indentation events
 *    into a single sequential token stream matching the expectations of the Grammar-Kit parser ([RenPyPsiTypes]).
 *
 * This pipeline ensures that Grammar-Kit rules in `RenPy.bnf` can write declarative block rules
 * (e.g. `INDENT statement* DEDENT`) cleanly without embedded indentation logic.
 */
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
