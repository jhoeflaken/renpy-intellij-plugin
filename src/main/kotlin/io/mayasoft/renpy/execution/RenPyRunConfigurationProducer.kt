package io.mayasoft.renpy.execution

import com.intellij.execution.actions.ConfigurationContext
import com.intellij.execution.actions.LazyRunConfigurationProducer
import com.intellij.execution.configurations.ConfigurationFactory
import com.intellij.openapi.util.Ref
import com.intellij.openapi.vfs.VirtualFile
import com.intellij.psi.PsiElement
import io.mayasoft.renpy.language.RenPyFile

class RenPyRunConfigurationProducer : LazyRunConfigurationProducer<RenPyRunConfiguration>() {

    override fun getConfigurationFactory(): ConfigurationFactory {
        return RenPyRunConfigurationType.getInstance().runGameFactory
    }

    override fun setupConfigurationFromContext(
        configuration: RenPyRunConfiguration,
        context: ConfigurationContext,
        sourceElement: Ref<PsiElement>
    ): Boolean {
        val location = context.location ?: return false
        val psiElement = location.psiElement
        val file = psiElement.containingFile

        val targetDir = findGameProjectDir(psiElement.containingFile?.virtualFile ?: location.virtualFile)
            ?: return false

        configuration.name = "Run Game (${targetDir.name})"
        configuration.gameDirectory = targetDir.path
        configuration.command = "run"
        return true
    }

    override fun isConfigurationFromContext(
        configuration: RenPyRunConfiguration,
        context: ConfigurationContext
    ): Boolean {
        val targetDir = findGameProjectDir(context.psiLocation?.containingFile?.virtualFile ?: context.location?.virtualFile)
            ?: return false

        val configDir = configuration.gameDirectory ?: return false
        return configDir == targetDir.path && configuration.command == "run"
    }

    private fun findGameProjectDir(vFile: VirtualFile?): VirtualFile? {
        if (vFile == null) return null
        var current: VirtualFile? = if (vFile.isDirectory) vFile else vFile.parent
        while (current != null) {
            if (current.findChild("game") != null && current.findChild("game")!!.isDirectory) {
                return current
            }
            if (current.name == "game" && current.parent != null) {
                return current.parent
            }
            current = current.parent
        }
        return null
    }
}
