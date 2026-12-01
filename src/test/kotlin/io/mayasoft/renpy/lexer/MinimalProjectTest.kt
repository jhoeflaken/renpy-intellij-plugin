package io.mayasoft.renpy.lexer

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class MinimalProjectTest {
    @Test
    fun `minimal project scripts scan without diagnostics`() {
        val scanner = RenPyLogicalLineScanner()

        for (name in listOf("script.rpy", "introduction.rpy")) {
            val source = checkNotNull(javaClass.getResource("/projects/minimal/game/$name"))
                .readText()
            val result = scanner.scan(source)

            assertTrue(result.diagnostics.isEmpty(), "$name: ${result.diagnostics}")
            assertTrue(result.logicalLines.any { it.content.startsWith("label ") }, name)
            assertEquals(source.length, result.sourceLength, name)
        }
    }
}
