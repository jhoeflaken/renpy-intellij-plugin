package io.mayasoft.renpy.diagnostics

import com.intellij.testFramework.fixtures.BasePlatformTestCase

class RenPyRuntimeErrorParserTest : BasePlatformTestCase() {

    fun testParseErrorsTxt() {
        val sampleErrors = """
            I'm sorry, but errors were detected in your script. Please correct the
            errors listed below, and try again.


            File "game/script.rpy", line 42: expected statement.
                jump non_existent_label
                                        ^

            File "game/options.rpy", line 15: invalid syntax
                gui.accent_color = 

            Ren'Py Version: Ren'Py 8.2.0.24012702
            Wed Dec 2 21:59:00 2026
        """.trimIndent()

        val diagnostics = RenPyRuntimeErrorParser.parseErrorsTxt(sampleErrors)
        assertEquals(2, diagnostics.size)

        val d1 = diagnostics[0]
        assertEquals("game/script.rpy", d1.filePath)
        assertEquals(42, d1.lineNumber)
        assertEquals("expected statement.", d1.message)
        assertFalse(d1.isCrash)
        assertNotNull(d1.details)
        assertTrue(d1.details!!.contains("jump non_existent_label"))

        val d2 = diagnostics[1]
        assertEquals("game/options.rpy", d2.filePath)
        assertEquals(15, d2.lineNumber)
        assertEquals("invalid syntax", d2.message)
    }

    fun testParseTracebackTxt() {
        val sampleTraceback = """
            I'm sorry, but an uncaught exception occurred.

            While running game code:
              File "game/script.rpy", line 55, in script
                $ player_health -= 100
              File "game/script.rpy", line 55, in <module>
                $ player_health -= 100
            NameError: name 'player_health' is not defined

            -- Full Traceback ------------------------------------------------------------

            Full traceback:
              File "game/script.rpy", line 55, in script
                $ player_health -= 100
              File "C:\renpy\renpy\ast.py", line 928, in execute
                renpy.python.py_exec_bytecode(self.code.bytecode, self.hide, store=self.store)
            NameError: name 'player_health' is not defined

            Ren'Py 8.2.0.24012702
            Wed Dec 2 22:00:00 2026
        """.trimIndent()

        val diagnostics = RenPyRuntimeErrorParser.parseTracebackTxt(sampleTraceback)
        assertEquals(1, diagnostics.size)

        val d1 = diagnostics[0]
        assertEquals("game/script.rpy", d1.filePath)
        assertEquals(55, d1.lineNumber)
        assertTrue(d1.message.contains("NameError: name 'player_health' is not defined"))
        assertTrue(d1.isCrash)
        assertNotNull(d1.details)
    }

    fun testRuntimeErrorAnnotatorHighlightsErrorLine() {
        // Create errors.txt in the project root
        myFixture.addFileToProject(
            "errors.txt",
            """
            File "game/script.rpy", line 2: expected statement.
                bad_statement
            """.trimIndent()
        )

        val file = myFixture.addFileToProject(
            "game/script.rpy",
            """
            label start:
                bad_statement
                return
            """.trimIndent()
        )

        myFixture.openFileInEditor(file.virtualFile)
        val highlights = myFixture.doHighlighting()

        // Should find error annotation on line 2
        val errorHighlights = highlights.filter { it.description?.contains("expected statement.") == true }
        assertEquals("Expected exactly 1 error highlight for the line", 1, errorHighlights.size)
    }

    fun testDeduplicateDuplicateErrorsOnSameLineInFile() {
        // Create errors.txt in both root and game/ with identical error repeated
        myFixture.addFileToProject(
            "errors.txt",
            """
            File "game/script.rpy", line 2: expected statement.
                bad_statement
            File "game/script.rpy", line 2: expected statement.
                bad_statement
            """.trimIndent()
        )
        myFixture.addFileToProject(
            "game/errors.txt",
            """
            File "game/script.rpy", line 2: expected statement.
                bad_statement
            """.trimIndent()
        )

        val file = myFixture.addFileToProject(
            "game/script.rpy",
            """
            label start:
                bad_statement
                return
            """.trimIndent()
        )

        myFixture.openFileInEditor(file.virtualFile)
        val highlights = myFixture.doHighlighting()

        val matchingHighlights = highlights.filter { it.description?.contains("expected statement.") == true }
        assertEquals("Duplicate errors on same line must be filtered to appear exactly once", 1, matchingHighlights.size)
    }
}
