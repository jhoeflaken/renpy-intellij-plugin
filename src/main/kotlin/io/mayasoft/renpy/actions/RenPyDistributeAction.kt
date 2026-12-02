package io.mayasoft.renpy.actions

import com.intellij.execution.ProgramRunnerUtil
import com.intellij.execution.RunManager
import com.intellij.execution.executors.DefaultRunExecutor
import com.intellij.openapi.actionSystem.AnAction
import com.intellij.openapi.actionSystem.AnActionEvent
import io.mayasoft.renpy.RenPyIcons
import io.mayasoft.renpy.execution.RenPyRunConfiguration
import io.mayasoft.renpy.execution.RenPyRunConfigurationType

@Suppress("ActionPresentationInstantiatedInCtor")
class RenPyDistributeAction : AnAction(
    "Build Ren'Py Distribution...",
    "Build standalone distribution packages (PC, Mac, Linux) for the current Ren'Py project",
    RenPyIcons.FILE
) {

    override fun actionPerformed(e: AnActionEvent) {
        val project = e.project ?: return
        val runManager = RunManager.getInstance(project)
        val type = RenPyRunConfigurationType.getInstance()

        var settings = runManager.findConfigurationByTypeAndName(type, "Build Distribution")
        if (settings == null) {
            settings = runManager.createConfiguration("Build Distribution", type.distributeProjectFactory)
            val config = settings.configuration as RenPyRunConfiguration
            config.command = "distribute"
            config.gameDirectory = project.basePath
            runManager.addConfiguration(settings)
        }

        runManager.selectedConfiguration = settings
        ProgramRunnerUtil.executeConfiguration(settings, DefaultRunExecutor.getRunExecutorInstance())
    }
}
