package io.mayasoft.renpy.actions

import com.intellij.openapi.actionSystem.ActionManager
import com.intellij.testFramework.fixtures.BasePlatformTestCase
import io.mayasoft.renpy.language.RenPyFile

class RenPyWarpToLabelActionTest : BasePlatformTestCase() {

    fun testActionIsRegistered() {
        val action = ActionManager.getInstance().getAction("RenPy.WarpToLabel")
        assertNotNull("RenPy.WarpToLabel action should be registered in plugin.xml", action)
        assertTrue(action is RenPyWarpToLabelAction)
    }

    fun testWarpActionPresentationOnLabel() {
        val file = myFixture.configureByText(
            "script.rpy",
            """
            label chapter_one:
                e "Hello world"
                return
            """.trimIndent()
        )

        val targetOffset = file.text.indexOf("chapter_one")
        myFixture.editor.caretModel.moveToOffset(targetOffset)

        val action = RenPyWarpToLabelAction()
        val dataContext = com.intellij.openapi.actionSystem.impl.SimpleDataContext.builder()
            .add(com.intellij.openapi.actionSystem.CommonDataKeys.PROJECT, project)
            .add(com.intellij.openapi.actionSystem.CommonDataKeys.PSI_FILE, file)
            .add(com.intellij.openapi.actionSystem.CommonDataKeys.EDITOR, myFixture.editor)
            .build()
        val event = com.intellij.testFramework.TestActionEvent.createTestEvent(action, dataContext)
        action.update(event)

        assertTrue(event.presentation.isEnabledAndVisible)
        assertEquals("Run Game from Here (Warp to chapter_one)", event.presentation.text)
    }
}
