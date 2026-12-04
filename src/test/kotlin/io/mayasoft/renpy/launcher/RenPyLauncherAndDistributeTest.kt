package io.mayasoft.renpy.launcher

import com.intellij.execution.RunManager
import com.intellij.openapi.actionSystem.AnActionEvent
import com.intellij.openapi.actionSystem.Presentation
import com.intellij.testFramework.fixtures.BasePlatformTestCase
import io.mayasoft.renpy.actions.RenPyConfigureLauncherAction
import io.mayasoft.renpy.actions.RenPyDistributeAction
import io.mayasoft.renpy.execution.RenPyRunConfiguration
import io.mayasoft.renpy.execution.RenPyRunConfigurationType
import java.io.File

import io.mayasoft.renpy.execution.findRenPyRunConfigurationType

class RenPyLauncherAndDistributeTest : BasePlatformTestCase() {

    fun testGenerateEditPyContent() {
        val content = RenPyEditPyGenerator.generateEditPyContent()
        assertNotNull(content)
        assertTrue(content.contains("JetBrainsEditor"))
        assertTrue(content.contains("renpy.editor.Editor"))
        assertTrue(content.contains("idea64.exe"))
        assertTrue(content.contains("pycharm64.exe"))
        assertTrue(content.contains("--line"))

        val customContent = RenPyEditPyGenerator.generateEditPyContent("my_custom_ide")
        assertTrue(customContent.contains("my_custom_ide"))
    }

    fun testWriteEditPy() {
        val tempDir = com.intellij.openapi.util.io.FileUtil.createTempDirectory("mock_sdk", null)

        val file = RenPyEditPyGenerator.writeEditPy(tempDir)
        assertTrue(file.exists())
        assertEquals(".edit.py", file.name)
        assertTrue(file.readText().contains("JetBrainsEditor"))
    }

    fun testDistributeRunConfigurationFactory() {
        val type = findRenPyRunConfigurationType()
        val factory = type.distributeProjectFactory
        assertNotNull(factory)
        assertEquals("Build Distribution", factory.name)

        val runManager = RunManager.getInstance(project)
        val settings = runManager.createConfiguration("Build Standalone Packages", factory)
        val config = settings.configuration as RenPyRunConfiguration
        assertEquals("distribute", config.command)
    }
}
