package io.mayasoft.renpy.actions

import com.intellij.notification.NotificationGroupManager
import com.intellij.notification.NotificationType
import com.intellij.openapi.actionSystem.ActionUpdateThread
import com.intellij.openapi.actionSystem.AnAction
import com.intellij.openapi.actionSystem.AnActionEvent
import io.mayasoft.renpy.diagnostics.RenPyDiagnosticsUtil
import io.mayasoft.renpy.i18n.MessageBundle

/**
 * Action to clear Ren'Py diagnostic and crash dump files (`errors.txt` and `traceback.txt`),
 * immediately purging stale error markers from open script files.
 */
class RenPyClearDiagnosticsAction : AnAction() {

    override fun getActionUpdateThread(): ActionUpdateThread = ActionUpdateThread.BGT

    override fun update(e: AnActionEvent) {
        e.presentation.isEnabledAndVisible = e.project != null
    }

    override fun actionPerformed(e: AnActionEvent) {
        val project = e.project ?: return
        val clearedCount = RenPyDiagnosticsUtil.clearDiagnosticFiles(project)

        val message = if (clearedCount > 0) {
            MessageBundle.message("notification.renpy.diagnostics.cleared", clearedCount)
        } else {
            MessageBundle.message("notification.renpy.diagnostics.cleared.none")
        }

        NotificationGroupManager.getInstance()
            .getNotificationGroup("RenPy.Notifications")
            .createNotification(
                MessageBundle.message("action.RenPy.ClearDiagnostics.text"),
                message,
                NotificationType.INFORMATION
            )
            .notify(project)
    }
}
