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
import io.mayasoft.renpy.RenPyIcons
import io.mayasoft.renpy.project.theme.RenPyColorScheme
import io.mayasoft.renpy.project.theme.RenPyColorThemeUtil
import io.mayasoft.renpy.project.wizard.RenPyProjectGenerator
import java.awt.BorderLayout
import java.awt.Color
import java.awt.Dimension
import java.awt.Graphics
import java.awt.event.ItemEvent
import javax.swing.DefaultComboBoxModel
import javax.swing.JButton
import javax.swing.JComponent
import javax.swing.JPanel

class RenPyChangeGuiColorAction : AnAction(
    "Change Ren'Py GUI Colors...",
    "Update the GUI color scheme and theme assets for the current Ren'Py project",
    RenPyIcons.FILE
) {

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
                        RenPyProjectGenerator.copyAndTintGuiAssets(guiDir, accentHex, isLight)
                    }
                }

                val msg = "GUI color scheme successfully updated to $accentHex (${if (isLight) "Light" else "Dark"} Theme)!"
                try {
                    NotificationGroupManager.getInstance()
                        .getNotificationGroup("RenPy.Notifications")
                        .createNotification("Ren'Py GUI Colors", msg, NotificationType.INFORMATION)
                        .notify(project)
                } catch (_: Exception) {
                    Messages.showInfoMessage(project, msg, "Ren'Py GUI Colors")
                }
            } catch (ex: Exception) {
                Messages.showErrorDialog(project, "Failed to update GUI colors: ${ex.message}", "Error Updating Colors")
            }
        }
    }
}

class RenPyChangeGuiColorDialog(project: com.intellij.openapi.project.Project) : DialogWrapper(project) {

    private val colorSchemeComboBox = ComboBox(DefaultComboBoxModel(RenPyColorThemeUtil.PRESETS.toTypedArray()))
    private val themeModeComboBox = ComboBox(arrayOf("Dark Theme", "Light Theme"))
    private val accentColorField = JBTextField("#0099cc")
    private val colorPreviewButton = object : JButton() {
        override fun paintComponent(g: Graphics) {
            super.paintComponent(g)
            try {
                val hex = RenPyColorThemeUtil.normalizeHex(accentColorField.text)
                val c = Color(hex.removePrefix("#").toInt(16))
                g.color = c
                g.fillRect(4, 4, width - 8, height - 8)
                g.color = Color.DARK_GRAY
                g.drawRect(4, 4, width - 8, height - 8)
            } catch (_: Exception) {}
        }
    }.apply {
        preferredSize = Dimension(JBUI.scale(40), JBUI.scale(24))
        toolTipText = "Choose accent color"
        addActionListener {
            val currentHex = RenPyColorThemeUtil.normalizeHex(accentColorField.text)
            val initialColor = try {
                Color(currentHex.removePrefix("#").toInt(16))
            } catch (_: Exception) {
                Color(0, 153, 204)
            }
            val chosen: Color? = ColorChooserService.getInstance().showDialog(this, "Select GUI Accent Color", initialColor)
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
        title = "Change Ren'Py GUI Color Scheme"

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
            .addLabeledComponent(JBLabel("Preset Color Scheme:"), colorSchemeComboBox, 1, false)
            .addLabeledComponent(JBLabel("Theme Background:"), themeModeComboBox, 1, false)
            .addLabeledComponent(JBLabel("Accent Color:"), colorRow, 1, false)
            .panel
    }
}
