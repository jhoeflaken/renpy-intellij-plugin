package io.mayasoft.renpy.execution

import com.intellij.execution.Executor
import com.intellij.execution.configurations.ConfigurationFactory
import com.intellij.execution.configurations.LocatableConfigurationBase
import com.intellij.execution.configurations.RunConfiguration
import com.intellij.execution.configurations.RunProfileState
import com.intellij.execution.configurations.RuntimeConfigurationException
import com.intellij.execution.runners.ExecutionEnvironment
import com.intellij.openapi.options.SettingsEditor
import com.intellij.openapi.project.Project
import io.mayasoft.renpy.project.sdk.RenPyProjectSdkSettings
import io.mayasoft.renpy.project.sdk.RenPySdkUtil
import java.io.File

class RenPyRunConfiguration(
    project: Project,
    factory: ConfigurationFactory,
    name: String
) : LocatableConfigurationBase<RenPyRunConfigurationOptions>(project, factory, name) {

    override fun getOptions(): RenPyRunConfigurationOptions {
        return super.getOptions() as RenPyRunConfigurationOptions
    }

    var gameDirectory: String?
        get() = options.gameDirectory
        set(value) {
            options.gameDirectory = value
        }

    var command: String?
        get() = options.command
        set(value) {
            options.command = value
        }

    var sdkPath: String?
        get() = options.sdkPath
        set(value) {
            options.sdkPath = value
        }

    var additionalArguments: String?
        get() = options.additionalArguments
        set(value) {
            options.additionalArguments = value
        }

    override fun getConfigurationEditor(): SettingsEditor<out RunConfiguration> {
        return RenPyRunSettingsEditor(project)
    }

    override fun checkConfiguration() {
        val effectiveSdk = sdkPath?.takeIf { it.isNotBlank() }
            ?: RenPyProjectSdkSettings.getInstance(project).getEffectiveSdkPath()

        if (effectiveSdk.isNullOrBlank()) {
            throw RuntimeConfigurationException("Ren'Py SDK path is not configured. Please specify it in project settings or configuration.")
        }
        if (!RenPySdkUtil.isValidRenPySdk(effectiveSdk)) {
            throw RuntimeConfigurationException("Ren'Py SDK path is invalid: $effectiveSdk")
        }
        val targetDir = gameDirectory?.takeIf { it.isNotBlank() } ?: project.basePath
        if (targetDir.isNullOrBlank() || !File(targetDir).exists()) {
            throw RuntimeConfigurationException("Game directory does not exist: $targetDir")
        }
    }

    override fun getState(executor: Executor, environment: ExecutionEnvironment): RunProfileState {
        return RenPyRunProfileState(environment, this)
    }
}
