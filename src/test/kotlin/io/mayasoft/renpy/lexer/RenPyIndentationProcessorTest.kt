package io.mayasoft.renpy.lexer

import io.mayasoft.renpy.lexer.model.IndentationTokenType
import io.mayasoft.renpy.lexer.model.IndentationDiagnosticCode
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class RenPyIndentationProcessorTest {

    private val scanner = RenPyLogicalLineScanner()
    private val processor = RenPyIndentationProcessor()

    /**
     * Runs the logical scanner and indentation processor together.
     */
    private fun process(source: String) =
        processor.process(
            lines = scanner.scan(source).component1(),
            sourceLength = source.length
        )

    /**
     * Returns only structural events, excluding NEWLINE.
     */
    private fun structuralEvents(source: String) =
        process(source).events
            .filter { it.type != IndentationTokenType.NEWLINE }
            .map { it.type to it.indentation }

    @Test
    fun `empty source produces no events`() {
        val result = process("")

        assertTrue(result.events.isEmpty())
        assertTrue(result.diagnostics.isEmpty())
    }

    @Test
    fun `top level statements do not produce indentation events`() {
        val result = process(
            """
            label start:
            return
            """.trimIndent()
        )

        assertEquals(
            listOf(
                IndentationTokenType.NEWLINE,
                IndentationTokenType.NEWLINE
            ),
            result.events.map { it.type }
        )

        assertTrue(result.diagnostics.isEmpty())
    }

    @Test
    fun `indentation increase produces INDENT`() {
        val result = structuralEvents(
            """
            label start:
                return
            """.trimIndent()
        )

        assertEquals(
            listOf(
                IndentationTokenType.INDENT to 4,
                IndentationTokenType.DEDENT to 0
            ),
            result
        )
    }

    @Test
    fun `indentation decrease produces DEDENT`() {
        val result = structuralEvents(
            """
            label start:
                "Hello"
            return
            """.trimIndent()
        )

        assertEquals(
            listOf(
                IndentationTokenType.INDENT to 4,
                IndentationTokenType.DEDENT to 0
            ),
            result
        )
    }

    @Test
    fun `nested indentation produces multiple INDENT events`() {
        val result = structuralEvents(
            """
            label start:
                if condition:
                    "Hello"
            """.trimIndent()
        )

        assertEquals(
            listOf(
                IndentationTokenType.INDENT to 4,
                IndentationTokenType.INDENT to 8,
                IndentationTokenType.DEDENT to 4,
                IndentationTokenType.DEDENT to 0
            ),
            result
        )
    }

    @Test
    fun `multiple indentation levels can be closed at once`() {
        val result = structuralEvents(
            """
            label start:
                if condition:
                    if another_condition:
                        "Hello"
            return
            """.trimIndent()
        )

        assertEquals(
            listOf(
                IndentationTokenType.INDENT to 4,
                IndentationTokenType.INDENT to 8,
                IndentationTokenType.INDENT to 12,
                IndentationTokenType.DEDENT to 8,
                IndentationTokenType.DEDENT to 4,
                IndentationTokenType.DEDENT to 0
            ),
            result
        )
    }

    @Test
    fun `indentation increase and decrease are correctly balanced`() {
        val result = process(
            """
            label start:
                if condition:
                    "Hello"
                return
            """.trimIndent()
        )

        val indents = result.events.count {
            it.type == IndentationTokenType.INDENT
        }

        val dedents = result.events.count {
            it.type == IndentationTokenType.DEDENT
        }

        assertEquals(indents, dedents)
        assertTrue(result.diagnostics.isEmpty())
    }

    @Test
    fun `inconsistent indentation produces diagnostic`() {
        val result = process(
            """
                     label start:
                         "Hello"
                             "World"
                           "Another line"    
                     """.trimIndent()
        )

        assertTrue(
            result.diagnostics.any {
                it.message.contains("Unindent does not match")
            }
        )
    }

    @Test
    fun `inconsistent indentation recovers and continues processing`() {
        val result = process(
            """
                     label start:
                         "Hello"
                             "World"
                           "Another line"  
                     return
                     """.trimIndent()
        )

        assertEquals(
            listOf(
                IndentationTokenType.NEWLINE,

                IndentationTokenType.INDENT,
                IndentationTokenType.NEWLINE,

                IndentationTokenType.INDENT,
                IndentationTokenType.NEWLINE,

                IndentationTokenType.DEDENT,
                IndentationTokenType.INDENT,
                IndentationTokenType.NEWLINE,

                IndentationTokenType.DEDENT,
                IndentationTokenType.DEDENT,
                IndentationTokenType.NEWLINE
            ),
            result.events.map { it.type }
        )

        assertEquals(1, result.diagnostics.size)

        // The processor continues after the inconsistent indentation.
        assertEquals(
            IndentationTokenType.NEWLINE,
            result.events.last().type
        )
    }

    @Test
    fun `file ending inside indented block produces EOF DEDENT`() {
        val source =
            """
            label start:
                "Hello"
            """.trimIndent()

        val result = process(source)

        val lastEvent = result.events.last()

        assertEquals(IndentationTokenType.DEDENT, lastEvent.type)
        assertEquals(source.length, lastEvent.offset)
        assertEquals(0, lastEvent.indentation)
    }

    @Test
    fun `every logical line produces NEWLINE`() {
        val result = process(
            """
            label start:
                "Hello"
                return
            """.trimIndent()
        )

        val logicalLineCount = scanner.scan(
            """
            label start:
                "Hello"
                return
            """.trimIndent()
        ).component1().size

        assertEquals(
            logicalLineCount,
            result.events.count {
                it.type == IndentationTokenType.NEWLINE
            }
        )
    }

    @Test
    fun `event offsets refer to original source`() {
        val source =
            "label start:\n    return"

        val result = process(source)

        val indent = result.events.first {
            it.type == IndentationTokenType.INDENT
        }

        assertEquals(source.indexOf("return"), indent.offset)
    }

    @Test
    fun `EOF dedents close all remaining indentation levels`() {
        val source =
            """
            label start:
                if condition:
                    "Hello"
            """.trimIndent()

        val result = process(source)

        val eofDedents = result.events.filter {
            it.type == IndentationTokenType.DEDENT &&
                    it.offset == source.length
        }

        assertEquals(2, eofDedents.size)
    }

    @Test
    fun `comments and continuation indentation do not change blocks`() {
        val source = "label start:\n    \$ values = [\n0,\n    ]\n# comment\n    return\nreturn"
        val result = process(source)

        assertTrue(result.diagnostics.isEmpty())
        assertEquals(
            listOf(
                IndentationTokenType.INDENT to 4,
                IndentationTokenType.DEDENT to 0
            ),
            structuralEvents(source)
        )
    }

    @Test
    fun `first logical line cannot be indented`() {
        val result = process("    label start:\n        return")

        assertTrue(result.diagnostics.any { it.code == IndentationDiagnosticCode.UNEXPECTED_INDENTATION })
    }
}
