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
}
