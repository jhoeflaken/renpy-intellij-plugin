package io.mayasoft.renpy.actions

import com.intellij.notification.NotificationGroupManager
import com.intellij.notification.NotificationType
import com.intellij.openapi.actionSystem.ActionUpdateThread
import com.intellij.openapi.actionSystem.AnAction
import com.intellij.openapi.actionSystem.AnActionEvent
import com.intellij.openapi.project.guessProjectDir
import com.intellij.openapi.ui.ComboBox
import com.intellij.openapi.ui.DialogWrapper
import com.intellij.openapi.ui.Messages
import com.intellij.openapi.vfs.VfsUtil
import com.intellij.ui.ColorChooserService
import com.intellij.ui.components.JBLabel
import com.intellij.ui.components.JBTextField
import com.intellij.util.ui.FormBuilder
import com.intellij.util.ui.JBUI
import io.mayasoft.renpy.i18n.MessageBundle
import io.mayasoft.renpy.project.theme.RenPyColorScheme
import io.mayasoft.renpy.project.theme.RenPyColorThemeUtil
import io.mayasoft.renpy.project.wizard.RenPyProjectScaffolder
import java.awt.BorderLayout
import java.awt.Color
import java.awt.Dimension
import java.awt.Graphics
import java.awt.event.ItemEvent
import javax.swing.DefaultComboBoxModel
import javax.swing.JButton
import javax.swing.JComponent
import javax.swing.JPanel

import com.intellij.ui.JBColor

class RenPyChangeGuiColorAction : AnAction() {

    override fun getActionUpdateThread(): ActionUpdateThread = ActionUpdateThread.BGT

    override fun update(e: AnActionEvent) {
        val project = e.project
        val baseDir = project?.guessProjectDir()
        val hasGameDir = baseDir?.findChild("game")?.isDirectory == true
        e.presentation.isEnabledAndVisible = project != null && hasGameDir
    }

    override fun actionPerformed(e: AnActionEvent) {
        val project = e.project ?: return
        val dialog = RenPyChangeGuiColorDialog(project)
        if (dialog.showAndGet()) {
            val accentHex = dialog.accentHex
            val isLight = dialog.isLight

            try {
                com.intellij.openapi.application.WriteAction.run<Throwable> {
                    val baseDir = project.guessProjectDir() ?: return@run
                    val gameDir = baseDir.findChild("game") ?: return@run
                    val guiFile = gameDir.findChild("gui.rpy")

                    val computed = RenPyColorThemeUtil.computeColors(accentHex, isLight)

                    if (guiFile != null && guiFile.isValid) {
                        val currentText = VfsUtil.loadText(guiFile)
                        val updatedText = RenPyColorThemeUtil.updateGuiRpyColors(currentText, computed)
                        VfsUtil.saveText(guiFile, updatedText)
                    }

                    val guiDir = gameDir.findChild("gui") ?: VfsUtil.createDirectoryIfMissing(gameDir, "gui")
                    if (guiDir != null) {
                        RenPyProjectScaffolder.copyAndTintGuiAssets(guiDir, accentHex, isLight)
                    }
                }

                val themeName = if (isLight) MessageBundle.message("wizard.renpy.theme.light") else MessageBundle.message("wizard.renpy.theme.dark")
                val msg = MessageBundle.message("settings.renpy.color.applied.msg", accentHex, themeName)
                val title = MessageBundle.message("settings.renpy.color.applied.title")
                try {
                    NotificationGroupManager.getInstance()
                        .getNotificationGroup("RenPy.Notifications")
                        .createNotification(title, msg, NotificationType.INFORMATION)
                        .notify(project)
                } catch (_: Exception) {
                    Messages.showInfoMessage(project, msg, title)
                }
            } catch (ex: Exception) {
                Messages.showErrorDialog(
                    project,
                    MessageBundle.message("settings.renpy.color.error.msg", ex.message ?: ""),
                    MessageBundle.message("settings.renpy.color.error.title")
                )
            }
        }
    }
}

@Suppress("UseJBColor", "UseHtmlChunkToolTip")
class RenPyChangeGuiColorDialog(project: com.intellij.openapi.project.Project) : DialogWrapper(project) {

    private val colorSchemeComboBox = ComboBox(DefaultComboBoxModel(RenPyColorThemeUtil.PRESETS.toTypedArray()))
    private val themeModeComboBox = ComboBox(arrayOf(MessageBundle.message("wizard.renpy.theme.dark"), MessageBundle.message("wizard.renpy.theme.light")))
    private val accentColorField = JBTextField("#0099cc")
    private val colorPreviewButton = object : JButton() {
        override fun paintComponent(g: Graphics) {
            super.paintComponent(g)
            try {
                val hex = RenPyColorThemeUtil.normalizeHex(accentColorField.text)
                val c = Color(hex.removePrefix("#").toInt(16))
                g.color = c
                g.fillRect(4, 4, width - 8, height - 8)
                g.color = JBColor.DARK_GRAY
                g.drawRect(4, 4, width - 8, height - 8)
            } catch (_: Exception) {}
        }
    }.apply {
        preferredSize = Dimension(JBUI.scale(40), JBUI.scale(24))
        toolTipText = MessageBundle.message("wizard.renpy.accent.choose.tooltip")
        addActionListener {
            val currentHex = RenPyColorThemeUtil.normalizeHex(accentColorField.text)
            val initialColor = try {
                Color(currentHex.removePrefix("#").toInt(16))
            } catch (_: Exception) {
                Color(0, 153, 204)
            }
            val chosen: Color? = ColorChooserService.getInstance().showDialog(this, MessageBundle.message("wizard.renpy.accent.choose.title"), initialColor)
            if (chosen != null) {
                accentColorField.text = String.format("#%02x%02x%02x", chosen.red, chosen.green, chosen.blue)
                colorSchemeComboBox.selectedItem = RenPyColorThemeUtil.PRESETS.last()
                repaint()
            }
        }
    }

    val accentHex: String
        get() = RenPyColorThemeUtil.normalizeHex(accentColorField.text)

    val isLight: Boolean
        get() = themeModeComboBox.selectedIndex == 1

    init {
        title = MessageBundle.message("action.RenPy.ChangeGuiColor.text").removeSuffix("...")

        colorSchemeComboBox.addItemListener { e ->
            if (e.stateChange == ItemEvent.SELECTED) {
                val preset = e.item as? RenPyColorScheme ?: return@addItemListener
                if (preset.name != "Custom...") {
                    accentColorField.text = preset.accentHex
                    themeModeComboBox.selectedIndex = if (preset.isLight) 1 else 0
                    colorPreviewButton.repaint()
                }
            }
        }

        accentColorField.document.addDocumentListener(object : com.intellij.ui.DocumentAdapter() {
            override fun textChanged(e: javax.swing.event.DocumentEvent) {
                colorPreviewButton.repaint()
            }
        })

        init()
    }

    override fun createCenterPanel(): JComponent {
        val colorRow = JPanel(BorderLayout(JBUI.scale(6), 0)).apply {
            add(accentColorField, BorderLayout.CENTER)
            add(colorPreviewButton, BorderLayout.EAST)
        }

        return FormBuilder.createFormBuilder()
            .addLabeledComponent(JBLabel(MessageBundle.message("settings.renpy.color.preset")), colorSchemeComboBox, 1, false)
            .addLabeledComponent(JBLabel(MessageBundle.message("settings.renpy.color.theme")), themeModeComboBox, 1, false)
            .addLabeledComponent(JBLabel(MessageBundle.message("settings.renpy.color.accent")), colorRow, 1, false)
            .panel
    }
}
