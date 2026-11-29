package io.mayasoft.renpy.lexer

import kotlin.test.Test
import kotlin.test.assertEquals

class PhysicalLineReaderTest {

    @Test
    fun `reads a single line`() {
        val result = PhysicalLineReader.read("Hello")

        assertEquals(1, result.size)
        assertEquals("Hello", result[0].content)
        assertEquals(0, result[0].startOffset)
        assertEquals(5, result[0].contentEndOffset)
        assertEquals(5, result[0].endOffset)
    }

    @Test
    fun `handles windows line endings`() {
        val result = PhysicalLineReader.read("Hello\r\nWorld")

        assertEquals(2, result.size)

        assertEquals("Hello", result[0].content)
        assertEquals(0, result[0].startOffset)
        assertEquals(5, result[0].contentEndOffset)
        assertEquals(7, result[0].endOffset)

        assertEquals("World", result[1].content)
        assertEquals(7, result[1].startOffset)
        assertEquals(12, result[1].contentEndOffset)
        assertEquals(12, result[1].endOffset)
    }

    @Test
    fun `handles mixed line endings`() {
        val result = PhysicalLineReader.read("A\r\nB\nC")

        assertEquals(3, result.size)

        assertEquals("A", result[0].content)
        assertEquals(0, result[0].startOffset)
        assertEquals(1, result[0].contentEndOffset)
        assertEquals(3, result[0].endOffset)

        assertEquals("B", result[1].content)
        assertEquals(3, result[1].startOffset)
        assertEquals(4, result[1].contentEndOffset)
        assertEquals(5, result[1].endOffset)

        assertEquals("C", result[2].content)
        assertEquals(5, result[2].startOffset)
        assertEquals(6, result[2].contentEndOffset)
        assertEquals(6, result[2].endOffset)
    }

    @Test
    fun `handles consecutive empty lines`() {
        val result = PhysicalLineReader.read("\n\nA")

        assertEquals(3, result.size)

        assertEquals("", result[0].content)
        assertEquals("", result[1].content)
        assertEquals("A", result[2].content)

        assertEquals(1, result[0].lineNumber)
        assertEquals(2, result[1].lineNumber)
        assertEquals(3, result[2].lineNumber)
    }

    @Test
    fun `does not create an additional line after trailing newline`() {
        val result = PhysicalLineReader.read("Hello\n")

        assertEquals(1, result.size)
        assertEquals("Hello", result[0].content)
        assertEquals(6, result[0].endOffset)
    }

    @Test
    fun `handles empty input`() {
        val result = PhysicalLineReader.read("")

        assertEquals(0, result.size)
    }
}