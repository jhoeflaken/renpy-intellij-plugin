package io.mayasoft.renpy.lexer

import io.mayasoft.renpy.lexer.model.DiagnosticCode
import kotlin.test.assertEquals
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class RenPyLogicalLineScannerTest {

    private val scanner = RenPyLogicalLineScanner()

    /**
     * LogicalScanResult is constructed with:
     * LogicalScanResult(lines, diagnostics, sourceLength).
     *
     * component1() retrieves the logical lines.
     * component2() retrieves diagnostics.
     */
    private fun scan(source: String) = scanner.scan(source)

    @Test
    fun `empty source produces no logical lines`() {
        val result = scan("")

        assertTrue(result.component1().isEmpty())
        assertTrue(result.component2().isEmpty())
    }

    @Test
    fun `single statement produces one logical line`() {
        val result = scan("label start:")

        val lines = result.component1()

        assertEquals(1, lines.size)
        assertEquals("label start:", lines[0].content)
        assertEquals(0, lines[0].indent)
        assertEquals(1, lines[0].startLineNumber)
    }

    @Test
    fun `multiple statements produce separate logical lines`() {
        val result = scan(
            """
            label start:
                scene bg room
                return
            """.trimIndent()
        )

        val lines = result.component1()

        assertEquals(3, lines.size)

        assertEquals("label start:", lines[0].content)
        assertEquals("scene bg room", lines[1].content)
        assertEquals("return", lines[2].content)

        assertEquals(listOf(0, 4, 4), lines.map { it.indent })
    }

    @Test
    fun `blank lines are ignored`() {
        val result = scan(
            """
            label start:

                "Hello"

                return
            """.trimIndent()
        )

        val lines = result.component1()

        assertEquals(3, lines.size)

        assertEquals(
            listOf("label start:", "\"Hello\"", "return"),
            lines.map { it.content }
        )
    }

    @Test
    fun `comment-only lines are ignored`() {
        val result = scan(
            """
            # Header comment
            label start:
                # Another comment
                return
            """.trimIndent()
        )

        val lines = result.component1()

        assertEquals(2, lines.size)
        assertEquals("label start:", lines[0].content)
        assertEquals("return", lines[1].content)
    }

    @Test
    fun `inline comments are excluded from logical text`() {
        val result = scan("label start: # comment")

        val lines = result.component1()

        assertEquals(1, lines.size)
        assertEquals("label start: ", lines[0].content)
    }

    @Test
    fun `hash inside string is not treated as comment`() {
        val result = scan("""$ say = "Hello # world" """)

        val lines = result.component1()

        assertEquals(1, lines.size)
        assertTrue(lines[0].content.contains("# world"))
        assertTrue(result.component2().isEmpty())
    }

    @Test
    fun `bracket expression spanning physical lines produces one logical line`() {
        val result = scan(
            """
            $ result = calculate(
                first_value,
                second_value
            )
            return
            """.trimIndent()
        )

        val lines = result.component1()

        assertEquals(2, lines.size)

        assertTrue(lines[0].content.contains("calculate("))
        assertTrue(lines[0].content.contains("first_value"))
        assertTrue(lines[0].content.contains("second_value"))

        assertEquals("return", lines[1].content)

        // Continuation lines do not establish indentation levels.
        assertEquals(0, lines[0].indent)
        assertEquals(0, lines[1].indent)
    }

    @Test
    fun `triple quoted string spanning lines produces one logical line`() {
        val result = scan(
            "$ message = \"\"\"\n" +
                    "This is a multiline\n" +
                    "string.\n" +
                    "\"\"\"\n" +
                    "return"
        )

        val lines = result.component1()

        assertEquals(2, lines.size)
        assertTrue(lines[0].content.contains("This is a multiline"))
        assertTrue(lines[0].content.contains("string."))
        assertEquals("return", lines[1].content)

        assertTrue(result.component2().isEmpty())
    }

    @Test
    fun `explicit backslash continuation joins physical lines`() {
        val result = scan(
            """
            $ result = first_value + \
                second_value
            return
            """.trimIndent()
        )

        val lines = result.component1()

        assertEquals(2, lines.size)
        assertTrue(lines[0].content.contains("first_value"))
        assertTrue(lines[0].content.contains("second_value"))
        assertFalse(lines[0].content.contains("\\"))
        assertEquals("return", lines[1].content)
    }

    @Test
    fun `unclosed bracket produces diagnostic`() {
        val result = scan("$ result = calculate(first_value")

        assertTrue(
            result.component2().any {
                it.code == DiagnosticCode.UNCLOSED_DELIMITER
            }
        )
    }

    @Test
    fun `unmatched closing bracket produces diagnostic`() {
        val result = scan("$ result = first_value)")

        assertTrue(
            result.component2().any {
                it.code == DiagnosticCode.UNMATCHED_CLOSING_DELIMITER
            }
        )
    }

    @Test
    fun `unclosed string produces diagnostic`() {
        val result = scan("""$ message = "Hello""")

        assertTrue(
            result.component2().any {
                it.code == DiagnosticCode.UNCLOSED_STRING
            }
        )
    }

    @Test
    fun `tab indentation produces diagnostic`() {
        val result = scan("label start:\n\treturn")

        assertTrue(
            result.component2().any {
                it.code == DiagnosticCode.TAB_INDENTATION
            }
        )

        // Tab advances to the next 8-column boundary.
        assertEquals(8, result.component1()[1].indent)
    }

    @Test
    fun `source length is preserved`() {
        val source = "label start:\n    return"

        val result = scan(source)

        assertEquals(source.length, result.component3())
    }

    @Test
    fun `multiline string remains one logical line`() {
        val source =
            "$ message = \"\"\"\n" +
                    "This is a multiline\n" +
                    "string.\n" +
                    "\"\"\"\n" +
                    "return"

        val result = scanner.scan(source)

        val lines = result.logicalLines

        assertEquals(2, lines.size)

        assertEquals(1, lines[0].startLineNumber)
        assertEquals(4, lines[0].endLineNumber)

        assertEquals(5, lines[1].startLineNumber)
        assertEquals(5, lines[1].endLineNumber)

        assertEquals(0, lines[0].indent)
        assertEquals(0, lines[1].indent)
    }

    @Test
    fun `ordinary quoted strings span physical lines and preserve offsets`() {
        val source = "    'first\r\n# still text ( )\r\nlast'\r\nreturn"
        val result = scan(source)

        assertTrue(result.diagnostics.isEmpty())
        assertEquals(2, result.logicalLines.size)
        assertEquals(4, result.logicalLines[0].indent)
        assertEquals(4, result.logicalLines[0].startOffset)
        assertEquals(source.indexOf("\r\nreturn"), result.logicalLines[0].endOffset)
        assertEquals(3, result.logicalLines[0].endLineNumber)
        assertEquals(4, result.logicalLines[1].startLineNumber)
        assertTrue(result.logicalLines[0].content.contains("# still text ( )"))
    }

    @Test
    fun `comments and quoted delimiters do not end a bracket continuation`() {
        val source = "\$ values = [\n    \"(]#\", # comment\n    2,\n]\nreturn"
        val result = scan(source)

        assertTrue(result.diagnostics.isEmpty())
        assertEquals(2, result.logicalLines.size)
        assertEquals(4, result.logicalLines[0].endLineNumber)
        assertEquals("return", result.logicalLines[1].content)
    }

    @Test
    fun `backtick quoted strings can contain comment and bracket characters`() {
        val result = scan("`text # ([\ncontinued`\nreturn")

        assertTrue(result.diagnostics.isEmpty())
        assertEquals(2, result.logicalLines.size)
        assertEquals(2, result.logicalLines[0].endLineNumber)
        assertEquals("return", result.logicalLines[1].content)
    }

    @Test
    fun `leading BOM is excluded from the first logical line`() {
        val result = scan("\uFEFFlabel start:\n    return")

        assertEquals("label start:", result.logicalLines.first().content)
        assertEquals(1, result.logicalLines.first().startOffset)
    }

    @Test
    fun `whitespace after a continuation backslash is invalid`() {
        val result = scan("\$ value = 1 + \\ \n    2")

        assertTrue(result.diagnostics.any { it.code == DiagnosticCode.INVALID_LINE_CONTINUATION })
    }

    @Test
    fun `escaped newline does not escape the next line's closing quote`() {
        val result = scan("\"first\\\n\"\nreturn")

        assertTrue(result.diagnostics.isEmpty())
        assertEquals(2, result.logicalLines.size)
        assertEquals("return", result.logicalLines.last().content)
    }

    @Test
    fun `comment after a continuation backslash is invalid`() {
        val result = scan("\$ value = 1 + \\# comment\n    2")

        assertTrue(result.diagnostics.any { it.code == DiagnosticCode.INVALID_LINE_CONTINUATION })
    }
}
