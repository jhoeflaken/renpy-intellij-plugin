package io.mayasoft.renpy.lexer

import io.mayasoft.renpy.lexer.model.IndentationEvent
import io.mayasoft.renpy.lexer.model.IndentationTokenType
import io.mayasoft.renpy.lexer.model.RenPyToken
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

class RenPyTokenMergerTest {

    private val merger = RenPyTokenMerger()

    @Test
    fun `indent is inserted before first lexical token of block`() {
        val source = "    return\n"

        val lexicalTokens = listOf(
            RenPyToken(RenPyTypes.WHITE_SPACE, 0, 4),
            RenPyToken(RenPyTypes.RETURN, 4, 10),
            RenPyToken(RenPyTypes.WHITE_SPACE, 10, 11)
        )

        val events = listOf(
            event(IndentationTokenType.INDENT, 4, 4),
            event(IndentationTokenType.NEWLINE, 10, 4),
            event(IndentationTokenType.DEDENT, 11, 0)
        )

        val result = merger.merge(source, lexicalTokens, events)

        assertEquals(
            listOf(
                RenPyTypes.WHITE_SPACE,
                RenPyTypes.INDENT,
                RenPyTypes.RETURN,
                RenPyTypes.NEWLINE,
                RenPyTypes.DEDENT
            ),
            result.map { it.type }
        )

        assertEquals(
            listOf(
                0 to 4,
                4 to 4,
                4 to 10,
                10 to 11,
                11 to 11
            ),
            result.map { it.startOffset to it.endOffset }
        )
    }

    @Test
    fun `newline is extracted from whitespace token`() {
        val source = "return\n"

        val lexicalTokens = listOf(
            RenPyToken(RenPyTypes.RETURN, 0, 6),
            RenPyToken(RenPyTypes.WHITE_SPACE, 6, 7)
        )

        val events = listOf(
            event(IndentationTokenType.NEWLINE, 6, 0)
        )

        val result = merger.merge(source, lexicalTokens, events)

        assertEquals(
            listOf(
                RenPyTypes.RETURN,
                RenPyTypes.NEWLINE
            ),
            result.map { it.type }
        )

        assertEquals(6, result.last().startOffset)
        assertEquals(7, result.last().endOffset)
    }

    @Test
    fun `CRLF is represented by one newline token`() {
        val source = "return\r\n"

        val lexicalTokens = listOf(
            RenPyToken(RenPyTypes.RETURN, 0, 6),
            RenPyToken(RenPyTypes.WHITE_SPACE, 6, 8)
        )

        val events = listOf(
            event(IndentationTokenType.NEWLINE, 6, 0)
        )

        val result = merger.merge(source, lexicalTokens, events)

        assertEquals(1, result.count {
            it.type == RenPyTypes.NEWLINE
        })

        val newline = result.last()

        assertEquals(6, newline.startOffset)
        assertEquals(8, newline.endOffset)
    }

    @Test
    fun `unmarked blank line remains whitespace`() {
        val source = "return\n\n"

        val lexicalTokens = listOf(
            RenPyToken(RenPyTypes.RETURN, 0, 6),
            RenPyToken(RenPyTypes.WHITE_SPACE, 6, 8)
        )

        // Only the first newline terminates a logical statement.
        val events = listOf(
            event(IndentationTokenType.NEWLINE, 6, 0)
        )

        val result = merger.merge(source, lexicalTokens, events)

        assertEquals(
            listOf(
                RenPyTypes.RETURN,
                RenPyTypes.NEWLINE,
                RenPyTypes.WHITE_SPACE
            ),
            result.map { it.type }
        )

        assertEquals(7, result.last().startOffset)
        assertEquals(8, result.last().endOffset)
    }

    @Test
    fun `final logical line without line ending produces virtual newline`() {
        val source = "return"

        val lexicalTokens = listOf(
            RenPyToken(RenPyTypes.RETURN, 0, 6)
        )

        val events = listOf(
            event(IndentationTokenType.NEWLINE, 6, 0)
        )

        val result = merger.merge(source, lexicalTokens, events)

        val newline = result.last()

        assertEquals(RenPyTypes.NEWLINE, newline.type)
        assertEquals(6, newline.startOffset)
        assertEquals(6, newline.endOffset)
        assertEquals(true, newline.isVirtual)
    }

    @Test
    fun `empty source produces empty token stream`() {
        val result = merger.merge(
            source = "",
            lexicalTokens = emptyList(),
            indentationEvents = emptyList()
        )

        assertEquals(emptyList(), result)
    }

    @Test
    fun `throws when structural newline is not covered by whitespace token`() {
        val source = "return\n"

        val lexicalTokens = listOf(
            RenPyToken(RenPyTypes.RETURN, 0, 6),
            RenPyToken(RenPyTypes.BAD_CHARACTER, 6, 7)
        )

        val events = listOf(
            event(IndentationTokenType.NEWLINE, 6, 0)
        )

        val exception = assertFailsWith<IllegalArgumentException> {
            merger.merge(source, lexicalTokens, events)
        }

        assertTrue(
            exception.message!!.contains(
                "is not covered by a WHITE_SPACE token"
            )
        )
    }

    @Test
    fun `throws when CRLF newline is only partially covered by whitespace`() {
        val source = "return\r\n"

        val lexicalTokens = listOf(
            RenPyToken(RenPyTypes.RETURN, 0, 6),
            RenPyToken(RenPyTypes.WHITE_SPACE, 6, 7),
            RenPyToken(RenPyTypes.BAD_CHARACTER, 7, 8)
        )

        val events = listOf(
            event(IndentationTokenType.NEWLINE, 6, 0)
        )

        val exception = assertFailsWith<IllegalArgumentException> {
            merger.merge(source, lexicalTokens, events)
        }

        assertTrue(
            exception.message!!.contains(
                "is not covered by a WHITE_SPACE token"
            )
        )
    }

    private fun event(
        type: IndentationTokenType,
        offset: Int,
        indentation: Int
    ) = IndentationEvent(
        type = type,
        offset = offset,
        line = 1,
        indentation = indentation
    )
}