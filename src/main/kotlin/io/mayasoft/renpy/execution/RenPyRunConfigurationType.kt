package io.mayasoft.renpy.execution

import com.intellij.execution.configurations.ConfigurationFactory
import com.intellij.execution.configurations.ConfigurationTypeBase
import com.intellij.execution.configurations.ConfigurationTypeUtil
import com.intellij.execution.configurations.RunConfiguration
import com.intellij.openapi.project.Project
import io.mayasoft.renpy.RenPyIcons
import io.mayasoft.renpy.i18n.MessageBundle

class RenPyRunConfigurationType : ConfigurationTypeBase(
    ID,
    MessageBundle.message("runconfig.renpy.type.name"),
    MessageBundle.message("runconfig.renpy.type.description"),
    RenPyIcons.FILE
) {

    val runGameFactory = object : ConfigurationFactory(this) {
        override fun getId(): String = "RenPyRunGame"
        override fun getName(): String = MessageBundle.message("runconfig.renpy.rungame.name")
        override fun createTemplateConfiguration(project: Project): RunConfiguration {
            val config = RenPyRunConfiguration(project, this, MessageBundle.message("runconfig.renpy.rungame.name"))
            config.command = "run"
            return config
        }
        override fun getOptionsClass(): Class<out RenPyRunConfigurationOptions> =
            RenPyRunConfigurationOptions::class.java
    }

    val lintProjectFactory = object : ConfigurationFactory(this) {
        override fun getId(): String = "RenPyLintProject"
        override fun getName(): String = MessageBundle.message("runconfig.renpy.lint.name")
        override fun createTemplateConfiguration(project: Project): RunConfiguration {
            val config = RenPyRunConfiguration(project, this, MessageBundle.message("runconfig.renpy.lint.name"))
            config.command = "lint"
            return config
        }
        override fun getOptionsClass(): Class<out RenPyRunConfigurationOptions> =
            RenPyRunConfigurationOptions::class.java
    }

    val distributeProjectFactory = object : ConfigurationFactory(this) {
        override fun getId(): String = "RenPyDistributeProject"
        override fun getName(): String = MessageBundle.message("runconfig.renpy.distribute.name")
        override fun createTemplateConfiguration(project: Project): RunConfiguration {
            val config = RenPyRunConfiguration(project, this, MessageBundle.message("runconfig.renpy.distribute.name"))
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
    }
}

fun findRenPyRunConfigurationType(): RenPyRunConfigurationType =
    ConfigurationTypeUtil.findConfigurationType(RenPyRunConfigurationType::class.java)
