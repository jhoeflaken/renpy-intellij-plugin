package io.mayasoft.renpy.diagnostics

import com.intellij.testFramework.fixtures.BasePlatformTestCase

class RenPyDiagnosticsUtilTest : BasePlatformTestCase() {

    fun testClearDiagnosticFilesRemovesRootAndGameFiles() {
        val rootErrors = myFixture.addFileToProject("errors.txt", "Syntax error line 10\n")
        val rootTraceback = myFixture.addFileToProject("traceback.txt", "Traceback dump\n")
        val gameErrors = myFixture.addFileToProject("game/errors.txt", "Game syntax error\n")
        val gameTraceback = myFixture.addFileToProject("game/traceback.txt", "Game traceback\n")

        assertTrue(rootErrors.virtualFile.isValid)
        assertTrue(rootTraceback.virtualFile.isValid)
        assertTrue(gameErrors.virtualFile.isValid)
        assertTrue(gameTraceback.virtualFile.isValid)

        val count = RenPyDiagnosticsUtil.clearDiagnosticFiles(project)
        assertEquals(4, count)

        assertFalse(rootErrors.virtualFile.isValid && rootErrors.virtualFile.length > 0)
        assertFalse(rootTraceback.virtualFile.isValid && rootTraceback.virtualFile.length > 0)
        assertFalse(gameErrors.virtualFile.isValid && gameErrors.virtualFile.length > 0)
        assertFalse(gameTraceback.virtualFile.isValid && gameTraceback.virtualFile.length > 0)
    }

    fun testClearDiagnosticFilesWhenAlreadyCleanReturnsZero() {
        val count = RenPyDiagnosticsUtil.clearDiagnosticFiles(project)
        assertEquals(0, count)
    }
}
