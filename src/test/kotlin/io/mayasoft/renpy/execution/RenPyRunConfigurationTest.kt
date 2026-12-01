package io.mayasoft.renpy.execution

import com.intellij.execution.RunManager
import com.intellij.execution.configurations.RuntimeConfigurationException
import com.intellij.execution.executors.DefaultRunExecutor
import com.intellij.execution.runners.ExecutionEnvironmentBuilder
import com.intellij.testFramework.fixtures.BasePlatformTestCase
import io.mayasoft.renpy.project.sdk.RenPyProjectSdkSettings
import java.io.File

class RenPyRunConfigurationTest : BasePlatformTestCase() {

    fun testConfigurationTypeAndFactories() {
        val type = RenPyRunConfigurationType.getInstance()
        assertEquals("Ren'Py", type.displayName)
        assertEquals(3, type.configurationFactories.size)

        val runGame = type.runGameFactory.createTemplateConfiguration(project) as RenPyRunConfiguration
        assertEquals("Run Game", runGame.name)
        assertEquals("run", runGame.command)

        val lintProject = type.lintProjectFactory.createTemplateConfiguration(project) as RenPyRunConfiguration
        assertEquals("Lint Project", lintProject.name)
        assertEquals("lint", lintProject.command)

        val distributeProject = type.distributeProjectFactory.createTemplateConfiguration(project) as RenPyRunConfiguration
        assertEquals("Build Distribution", distributeProject.name)
        assertEquals("distribute", distributeProject.command)
    }

    fun testOptionsPersistence() {
        val type = RenPyRunConfigurationType.getInstance()
        val config = RenPyRunConfiguration(project, type.runGameFactory, "My Game Run")
        config.gameDirectory = "/path/to/game"
        config.command = "lint"
        config.sdkPath = "/path/to/sdk"
        config.additionalArguments = "--warp 42 --safe-mode"

        assertEquals("/path/to/game", config.gameDirectory)
        assertEquals("lint", config.command)
        assertEquals("/path/to/sdk", config.sdkPath)
        assertEquals("--warp 42 --safe-mode", config.additionalArguments)
    }

    fun testCheckConfigurationValidation() {
        val type = RenPyRunConfigurationType.getInstance()
        val config = RenPyRunConfiguration(project, type.runGameFactory, "Test Run")
        config.gameDirectory = project.basePath

        // No SDK configured -> should throw RuntimeConfigurationException
        RenPyProjectSdkSettings.getInstance(project).sdkPath = null
        config.sdkPath = null

        assertThrows(RuntimeConfigurationException::class.java) {
            config.checkConfiguration()
        }
    }

    fun testCommandLineGeneration() {
        val tempSdkDir = com.intellij.openapi.util.io.FileUtil.createTempDirectory("fake_renpy_sdk", null)
        val fakeExe = File(tempSdkDir, "renpy.exe").apply { createNewFile() }

        val type = RenPyRunConfigurationType.getInstance()
        val config = RenPyRunConfiguration(project, type.runGameFactory, "Test Run")
        config.gameDirectory = project.basePath
        config.sdkPath = tempSdkDir.absolutePath
        config.command = "run"
        config.additionalArguments = "--warp 10"

        val executor = DefaultRunExecutor.getRunExecutorInstance()
        val runnerAndConfigurationSettings = RunManager.getInstance(project).createConfiguration(config, type.runGameFactory)
        val environment = ExecutionEnvironmentBuilder.create(project, executor, runnerAndConfigurationSettings.configuration).build()

        val state = config.getState(executor, environment) as RenPyRunProfileState
        val commandLine = state.createCommandLine()

        assertEquals(fakeExe.absolutePath, commandLine.exePath)
        assertTrue(commandLine.parametersList.parameters.contains("run"))
        assertTrue(commandLine.parametersList.parameters.contains("--warp"))
        assertTrue(commandLine.parametersList.parameters.contains("10"))
    }
}
