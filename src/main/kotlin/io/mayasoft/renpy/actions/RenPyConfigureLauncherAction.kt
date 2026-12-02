package io.mayasoft.renpy.actions

import com.intellij.notification.NotificationGroupManager
import com.intellij.notification.NotificationType
import com.intellij.openapi.actionSystem.AnAction
import com.intellij.openapi.actionSystem.AnActionEvent
import com.intellij.openapi.ui.Messages
import io.mayasoft.renpy.RenPyIcons
import io.mayasoft.renpy.launcher.RenPyEditPyGenerator
import io.mayasoft.renpy.project.sdk.RenPyProjectSdkSettings
import java.io.File

@Suppress("ActionPresentationInstantiatedInCtor")
class RenPyConfigureLauncherAction : AnAction(
    "Configure ren'py launcher integration (.edit.py)",
    "Generate .edit.py to enable seamless opening of scripts and errors from the official Ren'Py Launcher",
    RenPyIcons.FILE
) {

    override fun actionPerformed(e: AnActionEvent) {
        val project = e.project ?: return
        val sdkSettings = RenPyProjectSdkSettings.getInstance(project)
        val sdkPath = sdkSettings.getEffectiveSdkPath()

        val targetDir = if (!sdkPath.isNullOrBlank() && File(sdkPath).exists()) {
            File(sdkPath)
        } else {
            val base = project.basePath?.let { File(it) }
            if (base == null || !base.exists()) {
                Messages.showErrorDialog(project, "Cannot determine Ren'Py SDK or project directory.", "Ren'Py Launcher Integration")
                return
            }
            base
        }

        try {
            val file = RenPyEditPyGenerator.writeEditPy(targetDir)
            val message = "Generated .edit.py integration file at:\n${file.absolutePath}\n\nRen'Py Launcher will now open scripts and errors directly in your JetBrains IDE."
            try {
                NotificationGroupManager.getInstance()
                    .getNotificationGroup("RenPy.Notifications")
                    .createNotification("Ren'Py Launcher Integration", message, NotificationType.INFORMATION)
                    .notify(project)
            } catch (_: Exception) {
                Messages.showInfoMessage(project, message, "Ren'Py Launcher Integration")
            }
        } catch (ex: Exception) {
            Messages.showErrorDialog(project, "Failed to write .edit.py: ${ex.message}", "Ren'Py Launcher Integration")
        }
    }
}
