package io.mayasoft.renpy.lexer

import io.mayasoft.renpy.lexer.model.IndentationEvent
import io.mayasoft.renpy.lexer.model.IndentationTokenType
import io.mayasoft.renpy.lexer.model.RenPyToken

/**
 * Combines lexical tokens with structural indentation events.
 *
 * Lexical tokens will eventually be produced by the JFlex lexer.
 * Structural events are produced by RenPyIndentationProcessor.
 *
 * The resulting token stream is ordered by source position and
 * can be consumed by the IntelliJ lexer adapter.
 *
 * Important:
 *
 * - Lexical tokens must cover the complete source buffer.
 * - Lexical tokens must be ordered and non-overlapping.
 * - Newline characters must initially be part of WHITE_SPACE tokens.
 * - Structural INDENT and DEDENT tokens are virtual (zero-length).
 * - NEWLINE tokens consume the actual source line-ending characters,
 *   if present.
 */
class RenPyTokenMerger {

    /**
     * Combines lexical tokens and indentation events.
     *
     * @param source Original Ren'Py source code.
     * @param lexicalTokens Tokens produced by lexical analysis.
     * @param indentationEvents Events produced by the indentation processor.
     *
     * @return Complete, source-ordered token stream.
     */
    fun merge(
        source: CharSequence,
        lexicalTokens: List<RenPyToken>,
        indentationEvents: List<IndentationEvent>
    ): List<RenPyToken> {
        validateLexicalTokens(source, lexicalTokens)
        validateIndentationEvents(source, indentationEvents)

        val newlineRanges = indentationEvents
            .filter { it.type == IndentationTokenType.NEWLINE }
            .map { event ->
                NewlineRange(
                    startOffset = event.offset,
                    endOffset = findNewlineEnd(source, event.offset)
                )
            }

        // Every physical newline consumed by a structural NEWLINE event
        // must originally belong to a WHITE_SPACE lexical token.
        newlineRanges
            .filter { it.endOffset > it.startOffset }
            .forEach { range ->
                val whitespaceToken = lexicalTokens.singleOrNull { token ->
                    token.type == RenPyTypes.WHITE_SPACE &&
                            token.startOffset <= range.startOffset &&
                            token.endOffset >= range.endOffset
                }

                require(whitespaceToken != null) {
                    "Structural NEWLINE at ${range.startOffset} " +
                            "is not covered by a WHITE_SPACE token"
                }
            }

        /*
         * Each item remembers its original ordering information.
         *
         * Structural tokens have priority over lexical tokens when
         * both start at the same offset.
         *
         * This is important for INDENT and DEDENT, which must appear
         * before the first lexical token of the corresponding statement.
         */
        val orderedTokens = mutableListOf<OrderedToken>()

        var order = 0

        /*
         * First, convert lexical tokens.
         *
         * Actual line-ending characters belonging to structural
         * NEWLINE events are removed from WHITE_SPACE tokens.
         */
        lexicalTokens.forEach { lexicalToken ->

            val splitTokens = splitWhitespaceToken(
                token = lexicalToken,
                newlineRanges = newlineRanges
            )

            splitTokens.forEach { token ->
                orderedTokens += OrderedToken(
                    token = token,
                    priority = 1,
                    order = order++
                )
            }
        }

        /*
         * Convert indentation events into IntelliJ token types.
         *
         * INDENT and DEDENT are virtual tokens.
         * NEWLINE covers the actual line-ending characters.
         */
        indentationEvents.forEach { event ->
            val token = when (event.type) {

                IndentationTokenType.INDENT ->
                    RenPyToken(
                        type = RenPyTypes.INDENT,
                        startOffset = event.offset,
                        endOffset = event.offset
                    )

                IndentationTokenType.DEDENT ->
                    RenPyToken(
                        type = RenPyTypes.DEDENT,
                        startOffset = event.offset,
                        endOffset = event.offset
                    )

                IndentationTokenType.NEWLINE -> {
                    val newlineEnd = findNewlineEnd(
                        source,
                        event.offset
                    )

                    RenPyToken(
                        type = RenPyTypes.NEWLINE,
                        startOffset = event.offset,
                        endOffset = newlineEnd
                    )
                }
            }

            orderedTokens += OrderedToken(
                token = token,
                priority = 0,
                order = order++
            )
        }

        /*
         * Sort tokens by their source position.
         *
         * When tokens start at the same position:
         * 1. Structural tokens come first.
         * 2. Original event order is preserved.
         */
        return orderedTokens
            .sortedWith(
                compareBy<OrderedToken> { it.token.startOffset }
                    .thenBy { it.priority }
                    .thenBy { it.order }
            )
            .map { it.token }
    }

    /**
     * Splits WHITE_SPACE tokens around statement-ending newlines.
     *
     * Example:
     *
     * Source: "    return\n"
     *
     * Original lexical tokens:
     * WHITE_SPACE [0, 4)
     * RETURN      [4, 10)
     * WHITE_SPACE [10, 11)
     *
     * Structural event:
     * NEWLINE at 10
     *
     * Resulting lexical portions:
     * WHITE_SPACE [0, 4)
     * RETURN      [4, 10)
     *
     * The NEWLINE token itself is added separately by merge().
     *
     * Newlines without a corresponding structural event remain
     * part of WHITE_SPACE. This is important for blank lines.
     */
    private fun splitWhitespaceToken(
        token: RenPyToken,
        newlineRanges: List<NewlineRange>
    ): List<RenPyToken> {

        if (token.type != RenPyTypes.WHITE_SPACE) {
            return listOf(token)
        }

        val relevantRanges = newlineRanges
            .filter { range ->
                range.startOffset >= token.startOffset &&
                        range.endOffset <= token.endOffset &&
                        range.endOffset > range.startOffset
            }
            .sortedBy { it.startOffset }

        if (relevantRanges.isEmpty()) {
            return listOf(token)
        }

        val result = mutableListOf<RenPyToken>()
        var cursor = token.startOffset

        relevantRanges.forEach { range ->

            require(range.startOffset >= cursor) {
                "Overlapping structural NEWLINE ranges at offset ${range.startOffset}"
            }

            // Preserve whitespace before the newline.
            if (cursor < range.startOffset) {
                result += RenPyToken(
                    type = token.type,
                    startOffset = cursor,
                    endOffset = range.startOffset
                )
            }

            // Skip the newline characters.
            // They will be represented by a NEWLINE token.
            cursor = range.endOffset
        }

        // Preserve whitespace after the last structural newline.
        if (cursor < token.endOffset) {
            result += RenPyToken(
                type = token.type,
                startOffset = cursor,
                endOffset = token.endOffset
            )
        }

        return result
    }

    /**
     * Determines the end offset of a physical line ending.
     *
     * Supports:
     * - LF   (\n)
     * - CRLF (\r\n)
     * - CR   (\r)
     *
     * If the source ends without a line terminator, the result
     * is the same as startOffset, producing a virtual NEWLINE.
     */
    private fun findNewlineEnd(
        source: CharSequence,
        startOffset: Int
    ): Int {

        require(startOffset in 0..source.length) {
            "NEWLINE offset $startOffset is outside the source buffer"
        }

        if (startOffset == source.length) {
            return startOffset
        }

        return when (source[startOffset]) {

            '\r' -> {
                if (
                    startOffset + 1 < source.length &&
                    source[startOffset + 1] == '\n'
                ) {
                    startOffset + 2
                } else {
                    startOffset + 1
                }
            }

            '\n' -> startOffset + 1

            else -> {
                error(
                    "Expected line ending at offset $startOffset, " +
                            "but found '${source[startOffset]}'"
                )
            }
        }
    }

    /**
     * Checks that lexical tokens cover the entire source buffer.
     *
     * Lexical tokens must be:
     * - Ordered.
     * - Non-overlapping.
     * - Non-empty.
     * - Within the source buffer.
     *
     * This guarantees that no source characters are silently lost.
     */
    private fun validateLexicalTokens(
        source: CharSequence,
        tokens: List<RenPyToken>
    ) {

        var expectedStart = 0

        tokens.forEach { token ->

            require(token.startOffset == expectedStart) {
                "Unexpected lexical token range " +
                        "[${token.startOffset}, ${token.endOffset}). " +
                        "Expected token to start at $expectedStart."
            }

            require(token.endOffset > token.startOffset) {
                "Lexical tokens cannot have zero length: $token"
            }

            require(token.endOffset <= source.length) {
                "Lexical token exceeds source length: $token"
            }

            require(token.type != RenPyTypes.NEWLINE) {
                "Lexical tokens must not contain structural NEWLINE tokens"
            }

            require(
                token.type != RenPyTypes.INDENT &&
                        token.type != RenPyTypes.DEDENT
            ) {
                "Lexical tokens must not contain structural indentation tokens"
            }

            expectedStart = token.endOffset
        }

        require(expectedStart == source.length) {
            "Lexical tokens cover $expectedStart characters, " +
                    "but source length is ${source.length}"
        }
    }

    /**
     * Validates structural event offsets and ordering.
     */
    private fun validateIndentationEvents(
        source: CharSequence,
        events: List<IndentationEvent>
    ) {

        var previousOffset = -1

        events.forEach { event ->

            require(event.offset in 0..source.length) {
                "Indentation event offset ${event.offset} is outside source"
            }

            require(event.offset >= previousOffset) {
                "Indentation events are not ordered by source position"
            }

            previousOffset = event.offset
        }
    }

    private data class NewlineRange(
        val startOffset: Int,
        val endOffset: Int
    )

    private data class OrderedToken(
        val token: RenPyToken,
        val priority: Int,
        val order: Int
    )
}