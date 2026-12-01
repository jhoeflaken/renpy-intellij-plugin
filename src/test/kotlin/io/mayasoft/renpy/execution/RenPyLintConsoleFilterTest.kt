package io.mayasoft.renpy.execution

import com.intellij.execution.filters.OpenFileHyperlinkInfo
import com.intellij.testFramework.fixtures.BasePlatformTestCase

class RenPyLintConsoleFilterTest : BasePlatformTestCase() {

    fun testFilterMatchesRelativePath() {
        val file = myFixture.addFileToProject("game/script.rpy", "label start:\n    return\n")
        val filter = RenPyLintConsoleFilter(project)

        val line = "game/script.rpy:48: Line is never reached."
        val result = filter.applyFilter(line, line.length)

        assertNotNull("Expected filter result for line with error", result)
        val info = result!!.firstHyperlinkInfo as? OpenFileHyperlinkInfo
        assertNotNull("Expected OpenFileHyperlinkInfo", info)
        assertEquals(file.virtualFile, info!!.virtualFile)
        assertEquals(47, info.descriptor?.line)
    }

    fun testFilterMatchesPythonTracebackFormat() {
        val file = myFixture.addFileToProject("game/options.rpy", "# options\n")
        val filter = RenPyLintConsoleFilter(project)

        val line = "  File \"game/options.rpy\", line 12, in <module>"
        val result = filter.applyFilter(line, line.length)

        assertNotNull("Expected filter result for python traceback style", result)
        val info = result!!.firstHyperlinkInfo as? OpenFileHyperlinkInfo
        assertNotNull(info)
        assertEquals(file.virtualFile, info!!.virtualFile)
        assertEquals(11, info.descriptor?.line)
    }

    fun testNoMatchForUnrelatedText() {
        val filter = RenPyLintConsoleFilter(project)
        val line = "Ren'Py 8.6.2 lint started successfully."
        val result = filter.applyFilter(line, line.length)
        assertNull(result)
    }
}
