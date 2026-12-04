package io.mayasoft.renpy.actions

import com.intellij.openapi.actionSystem.ActionManager
import com.intellij.openapi.actionSystem.CommonDataKeys
import com.intellij.openapi.actionSystem.ex.ActionUtil
import com.intellij.openapi.actionSystem.impl.SimpleDataContext
import com.intellij.testFramework.TestActionEvent
import com.intellij.testFramework.fixtures.BasePlatformTestCase

class RenPyClearDiagnosticsActionTest : BasePlatformTestCase() {

    fun testActionRegistration() {
        val action = ActionManager.getInstance().getAction("RenPy.ClearDiagnostics")
        assertNotNull("RenPy.ClearDiagnostics action must be registered in plugin.xml", action)
        assertTrue(action is RenPyClearDiagnosticsAction)
    }

    fun testActionExecutionClearsFiles() {
        val tracebackFile = myFixture.addFileToProject("traceback.txt", "Sample traceback")
        val errorsFile = myFixture.addFileToProject("errors.txt", "Sample error")

        assertTrue(tracebackFile.virtualFile.isValid)
        assertTrue(errorsFile.virtualFile.isValid)

        val action = ActionManager.getInstance().getAction("RenPy.ClearDiagnostics")
        assertNotNull(action)
        val dataContext = SimpleDataContext.builder()
            .add(CommonDataKeys.PROJECT, project)
            .build()
        val event = TestActionEvent.createTestEvent(action, dataContext)

        ActionUtil.performAction(action, event)

        assertFalse(tracebackFile.virtualFile.isValid && tracebackFile.virtualFile.length > 0)
        assertFalse(errorsFile.virtualFile.isValid && errorsFile.virtualFile.length > 0)
    }
}
