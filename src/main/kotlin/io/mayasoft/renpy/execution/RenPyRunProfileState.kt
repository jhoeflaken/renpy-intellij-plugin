package io.mayasoft.renpy.execution

import com.intellij.execution.ExecutionException
import com.intellij.execution.configurations.CommandLineState
import com.intellij.execution.configurations.GeneralCommandLine
import com.intellij.execution.process.KillableColoredProcessHandler
import com.intellij.execution.process.ProcessHandler
import com.intellij.execution.process.ProcessTerminatedListener
import com.intellij.execution.runners.ExecutionEnvironment
import com.intellij.openapi.util.io.FileUtil
import com.intellij.util.execution.ParametersListUtil
import io.mayasoft.renpy.diagnostics.RenPyDiagnosticsUtil
import io.mayasoft.renpy.project.sdk.RenPyProjectSdkSettings
import io.mayasoft.renpy.project.sdk.RenPySdkUtil
import java.io.File

class RenPyRunProfileState(
    environment: ExecutionEnvironment,
    private val configuration: RenPyRunConfiguration
) : CommandLineState(environment) {

    init {
        addConsoleFilters(RenPyLintConsoleFilter(environment.project))
    }

    override fun startProcess(): ProcessHandler {
        val gameDir = configuration.gameDirectory?.takeIf { it.isNotBlank() }
            ?: environment.project.basePath
        RenPyDiagnosticsUtil.clearDiagnosticFiles(environment.project, gameDir)

        val commandLine = createCommandLine()
        val handler = KillableColoredProcessHandler(commandLine)
        ProcessTerminatedListener.attach(handler)
        return handler
    }

    fun createCommandLine(): GeneralCommandLine {
        val project = environment.project
        val sdkPath = configuration.sdkPath?.takeIf { it.isNotBlank() }
            ?: RenPyProjectSdkSettings.getInstance(project).getEffectiveSdkPath()

        if (sdkPath.isNullOrBlank() || !RenPySdkUtil.isValidRenPySdk(sdkPath)) {
            throw ExecutionException("Ren'Py SDK is not properly configured. Please set the SDK path in project settings or in the run configuration.")
        }

        val executable = RenPySdkUtil.findExecutable(sdkPath)
            ?: throw ExecutionException("No valid Ren'Py executable (renpy.exe, renpy.py, or renpy.sh) found in SDK path: $sdkPath")

        val gameDir = configuration.gameDirectory?.takeIf { it.isNotBlank() }
            ?: project.basePath
            ?: throw ExecutionException("Game project directory is not specified.")

        val commandLine = GeneralCommandLine()
        commandLine.exePath = executable.absolutePath
        commandLine.workDirectory = File(gameDir)

        commandLine.addParameter(FileUtil.toSystemDependentName(gameDir))

        val cmd = configuration.command?.trim()
        if (!cmd.isNullOrEmpty()) {
            commandLine.addParameter(cmd)
        }

        val extraArgs = configuration.additionalArguments?.trim()
        if (!extraArgs.isNullOrEmpty()) {
            val params = ParametersListUtil.parse(extraArgs)
            commandLine.addParameters(params)
        }

        return commandLine
    }
}
