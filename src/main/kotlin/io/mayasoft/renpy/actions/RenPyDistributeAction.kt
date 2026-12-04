package io.mayasoft.renpy.actions

import com.intellij.execution.ProgramRunnerUtil
import com.intellij.execution.RunManager
import com.intellij.execution.executors.DefaultRunExecutor
import com.intellij.openapi.actionSystem.AnAction
import com.intellij.openapi.actionSystem.AnActionEvent
import io.mayasoft.renpy.execution.RenPyRunConfiguration
import io.mayasoft.renpy.execution.findRenPyRunConfigurationType
import io.mayasoft.renpy.i18n.MessageBundle

class RenPyDistributeAction : AnAction() {

    override fun actionPerformed(e: AnActionEvent) {
        val project = e.project ?: return
        val runManager = RunManager.getInstance(project)
        val type = findRenPyRunConfigurationType()

        val configName = MessageBundle.message("runconfig.renpy.distribute.name")
        var settings = runManager.findConfigurationByTypeAndName(type, configName)
        if (settings == null) {
            settings = runManager.createConfiguration(configName, type.distributeProjectFactory)
            val config = settings.configuration as RenPyRunConfiguration
            config.command = "distribute"
            config.gameDirectory = project.basePath
            runManager.addConfiguration(settings)
        }

        runManager.selectedConfiguration = settings
        ProgramRunnerUtil.executeConfiguration(settings, DefaultRunExecutor.getRunExecutorInstance())
    }
}
