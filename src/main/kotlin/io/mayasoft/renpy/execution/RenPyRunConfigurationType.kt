package io.mayasoft.renpy.execution

import com.intellij.execution.configurations.ConfigurationFactory
import com.intellij.execution.configurations.ConfigurationType
import com.intellij.execution.configurations.ConfigurationTypeBase
import com.intellij.execution.configurations.ConfigurationTypeUtil
import com.intellij.execution.configurations.RunConfiguration
import com.intellij.openapi.project.Project
import io.mayasoft.renpy.RenPyIcons
import javax.swing.Icon

class RenPyRunConfigurationType : ConfigurationTypeBase(
    ID,
    "Ren'Py",
    "Run, lint, or build/distribute a Ren'Py game project",
    RenPyIcons.FILE
) {

    val runGameFactory = object : ConfigurationFactory(this) {
        override fun getId(): String = "RenPyRunGame"
        override fun getName(): String = "Run Game"
        override fun createTemplateConfiguration(project: Project): RunConfiguration {
            val config = RenPyRunConfiguration(project, this, "Run Game")
            config.command = "run"
            return config
        }
        override fun getOptionsClass(): Class<out RenPyRunConfigurationOptions> =
            RenPyRunConfigurationOptions::class.java
    }

    val lintProjectFactory = object : ConfigurationFactory(this) {
        override fun getId(): String = "RenPyLintProject"
        override fun getName(): String = "Lint Project"
        override fun createTemplateConfiguration(project: Project): RunConfiguration {
            val config = RenPyRunConfiguration(project, this, "Lint Project")
            config.command = "lint"
            return config
        }
        override fun getOptionsClass(): Class<out RenPyRunConfigurationOptions> =
            RenPyRunConfigurationOptions::class.java
    }

    val distributeProjectFactory = object : ConfigurationFactory(this) {
        override fun getId(): String = "RenPyDistributeProject"
        override fun getName(): String = "Build Distribution"
        override fun createTemplateConfiguration(project: Project): RunConfiguration {
            val config = RenPyRunConfiguration(project, this, "Build Distribution")
            config.command = "distribute"
            return config
        }
        override fun getOptionsClass(): Class<out RenPyRunConfigurationOptions> =
            RenPyRunConfigurationOptions::class.java
    }

    init {
        addFactory(runGameFactory)
        addFactory(lintProjectFactory)
        addFactory(distributeProjectFactory)
    }

    companion object {
        const val ID = "RenPyRunConfiguration"

        fun getInstance(): RenPyRunConfigurationType =
            ConfigurationTypeUtil.findConfigurationType(RenPyRunConfigurationType::class.java)
    }
}
