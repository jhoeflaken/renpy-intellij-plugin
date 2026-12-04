package io.mayasoft.renpy.actions

import com.intellij.notification.NotificationGroupManager
import com.intellij.notification.NotificationType
import com.intellij.openapi.actionSystem.AnAction
import com.intellij.openapi.actionSystem.AnActionEvent
import com.intellij.openapi.ui.Messages
import io.mayasoft.renpy.i18n.MessageBundle
import io.mayasoft.renpy.launcher.RenPyEditPyGenerator
import io.mayasoft.renpy.project.sdk.RenPyProjectSdkSettings
import java.io.File

@Suppress("DialogTitleCapitalization")
class RenPyConfigureLauncherAction : AnAction() {

    override fun actionPerformed(e: AnActionEvent) {
        val project = e.project ?: return
        val sdkSettings = RenPyProjectSdkSettings.getInstance(project)
        val sdkPath = sdkSettings.getEffectiveSdkPath()

        val targetDir = if (!sdkPath.isNullOrBlank() && File(sdkPath).exists()) {
            File(sdkPath)
        } else {
            val base = project.basePath?.let { File(it) }
            if (base == null || !base.exists()) {
                Messages.showErrorDialog(
                    project,
                    MessageBundle.message("launcher.renpy.cannot.find.dir"),
                    MessageBundle.message("launcher.renpy.dialog.title")
                )
                return
            }
            base
        }

        try {
            val file = RenPyEditPyGenerator.writeEditPy(targetDir)
            val message = MessageBundle.message("launcher.renpy.generated.msg", file.absolutePath)
            val title = MessageBundle.message("launcher.renpy.dialog.title")
            try {
                NotificationGroupManager.getInstance()
                    .getNotificationGroup("RenPy.Notifications")
                    .createNotification(title, message, NotificationType.INFORMATION)
                    .notify(project)
            } catch (_: Exception) {
                Messages.showInfoMessage(project, message, title)
            }
        } catch (ex: Exception) {
            Messages.showErrorDialog(
                project,
                MessageBundle.message("launcher.renpy.error.msg", ex.message ?: ""),
                MessageBundle.message("launcher.renpy.dialog.title")
            )
        }
    }
}
