package io.mayasoft.renpy.project.sdk

import com.intellij.ide.projectView.ProjectView
import com.intellij.notification.NotificationGroupManager
import com.intellij.notification.NotificationType
import com.intellij.openapi.fileChooser.FileChooserDescriptorFactory
import com.intellij.openapi.options.SearchableConfigurable
import com.intellij.openapi.project.Project
import com.intellij.openapi.project.guessProjectDir
import com.intellij.openapi.ui.ComboBox
import com.intellij.openapi.ui.Messages
import com.intellij.openapi.ui.TextFieldWithBrowseButton
import com.intellij.openapi.vfs.VfsUtil
import com.intellij.ui.ColorChooserService
import com.intellij.ui.components.JBCheckBox
import com.intellij.ui.components.JBLabel
import com.intellij.ui.components.JBPanel
import com.intellij.ui.components.JBTextField
import com.intellij.util.ui.FormBuilder
import com.intellij.util.ui.JBUI
import com.intellij.util.ui.UIUtil
import io.mayasoft.renpy.i18n.MessageBundle
import io.mayasoft.renpy.project.theme.RenPyColorScheme
import io.mayasoft.renpy.project.theme.RenPyColorThemeUtil
import io.mayasoft.renpy.project.wizard.RenPyProjectScaffolder
import com.intellij.ui.JBColor
import java.awt.BorderLayout
import java.awt.Color
import java.awt.Dimension
import java.awt.Graphics
import java.awt.event.ItemEvent
import javax.swing.DefaultComboBoxModel
import javax.swing.JButton
import javax.swing.JComponent
import javax.swing.JPanel
import javax.swing.event.DocumentEvent
import javax.swing.event.DocumentListener

@Suppress("UseJBColor", "UseHtmlChunkToolTip")
class RenPySdkConfigurable(private val project: Project) : SearchableConfigurable {

    private val sdkPathField = TextFieldWithBrowseButton()
    private val statusLabel = JBLabel()
    private val hideCompiledFilesCheckBox = JBCheckBox(MessageBundle.message("settings.renpy.hide.compiled"), true)
    private val hideRuntimeLogsCheckBox = JBCheckBox(MessageBundle.message("settings.renpy.hide.logs"), true)
    private val hideCacheAndSavesCheckBox = JBCheckBox(MessageBundle.message("settings.renpy.hide.caches"), true)
    private val settings = RenPyProjectSdkSettings.getInstance(project)

    // GUI Color Scheme controls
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

    private val applyColorButton = JButton(MessageBundle.message("settings.renpy.color.apply.btn")).apply {
        addActionListener {
            applyColorSchemeToProject()
        }
    }

    override fun getId(): String = "io.mayasoft.renpy.settings.RenPySdkConfigurable"

    override fun getDisplayName(): String = MessageBundle.message("renpy.settings.display.name")

    override fun createComponent(): JComponent {
        sdkPathField.addBrowseFolderListener(
            project,
            FileChooserDescriptorFactory.createSingleFolderDescriptor()
                .withTitle(MessageBundle.message("settings.renpy.sdk.choose.title"))
                .withDescription(MessageBundle.message("settings.renpy.sdk.choose.desc"))
        )

        sdkPathField.textField.document.addDocumentListener(object : DocumentListener {
            override fun insertUpdate(e: DocumentEvent?) = updateStatus()
            override fun removeUpdate(e: DocumentEvent?) = updateStatus()
            override fun changedUpdate(e: DocumentEvent?) = updateStatus()
        })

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
            override fun textChanged(e: DocumentEvent) {
                colorPreviewButton.repaint()
            }
        })

        val colorRow = JPanel(BorderLayout(JBUI.scale(6), 0)).apply {
            add(accentColorField, BorderLayout.CENTER)
            add(colorPreviewButton, BorderLayout.EAST)
        }

        val form = FormBuilder.createFormBuilder()
            .addLabeledComponent(MessageBundle.message("wizard.renpy.sdk.label"), sdkPathField)
            .addComponent(statusLabel)
            .addSeparator()
            .addComponent(hideCompiledFilesCheckBox)
            .addComponent(hideRuntimeLogsCheckBox)
            .addComponent(hideCacheAndSavesCheckBox)
            .addSeparator()
            .addLabeledComponent(JBLabel(MessageBundle.message("settings.renpy.color.preset")), colorSchemeComboBox, 1, false)
            .addLabeledComponent(JBLabel(MessageBundle.message("settings.renpy.color.theme")), themeModeComboBox, 1, false)
            .addLabeledComponent(JBLabel(MessageBundle.message("settings.renpy.color.accent")), colorRow, 1, false)
            .addComponent(applyColorButton)
            .addComponentFillVertically(JBPanel<JBPanel<*>>(), 0)
            .panel

        val wrapper = JBPanel<JBPanel<*>>(BorderLayout())
        wrapper.add(form, BorderLayout.NORTH)
        return wrapper
    }

    private fun applyColorSchemeToProject() {
        val baseDir = project.guessProjectDir()
        val gameDir = baseDir?.findChild("game")
        if (gameDir == null || !gameDir.isDirectory) {
            Messages.showWarningDialog(project, "No Ren'Py 'game/' directory found in current project.", "Project Not Found")
            return
        }

        val accentHex = RenPyColorThemeUtil.normalizeHex(accentColorField.text)
        val isLight = themeModeComboBox.selectedIndex == 1

        try {
            com.intellij.openapi.application.WriteAction.run<Throwable> {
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

    private fun updateStatus() {
        val path = sdkPathField.text.trim()
        val detected = RenPySdkUtil.detectInstalledSdk()

        if (path.isEmpty()) {
            if (detected != null) {
                statusLabel.text = MessageBundle.message("settings.renpy.sdk.no.custom.auto")
                statusLabel.foreground = UIUtil.getLabelForeground()
            } else {
                statusLabel.text = MessageBundle.message("settings.renpy.sdk.no.custom.none")
                statusLabel.foreground = UIUtil.getErrorForeground()
            }
        } else if (RenPySdkUtil.isValidRenPySdk(path)) {
            val exe = RenPySdkUtil.findExecutable(path)
            if (settings.sdkPath == null || path == detected) {
                statusLabel.text = MessageBundle.message("settings.renpy.sdk.no.custom.auto")
                statusLabel.foreground = UIUtil.getLabelForeground()
            } else {
                statusLabel.text = MessageBundle.message("settings.renpy.sdk.found", exe?.name ?: "executable found")
                statusLabel.foreground = UIUtil.getLabelForeground()
            }
        } else {
            statusLabel.text = MessageBundle.message("settings.renpy.sdk.invalid")
            statusLabel.foreground = UIUtil.getErrorForeground()
        }
    }

    override fun isModified(): Boolean {
        val currentExpectedSdkText = settings.sdkPath ?: RenPySdkUtil.detectInstalledSdk() ?: ""
        val sdkModified = sdkPathField.text.trim() != currentExpectedSdkText
        val hideModified = hideCompiledFilesCheckBox.isSelected != settings.hideCompiledFiles
        val logsModified = hideRuntimeLogsCheckBox.isSelected != settings.hideRuntimeLogs
        val cacheModified = hideCacheAndSavesCheckBox.isSelected != settings.hideCacheAndSaves
        return sdkModified || hideModified || logsModified || cacheModified
    }

    override fun apply() {
        val entered = sdkPathField.text.trim()
        val detected = RenPySdkUtil.detectInstalledSdk()
        if (entered.isEmpty() || entered == (detected ?: "")) {
            settings.sdkPath = null
        } else {
            settings.sdkPath = entered
        }

        val oldHide = settings.hideCompiledFiles
        val newHide = hideCompiledFilesCheckBox.isSelected
        val oldLogs = settings.hideRuntimeLogs
        val newLogs = hideRuntimeLogsCheckBox.isSelected
        val oldCache = settings.hideCacheAndSaves
        val newCache = hideCacheAndSavesCheckBox.isSelected

        settings.hideCompiledFiles = newHide
        settings.hideRuntimeLogs = newLogs
        settings.hideCacheAndSaves = newCache

        if (oldHide != newHide || oldLogs != newLogs || oldCache != newCache) {
            ProjectView.getInstance(project)?.refresh()
        }
    }

    override fun reset() {
        val detected = RenPySdkUtil.detectInstalledSdk()
        sdkPathField.text = settings.sdkPath ?: detected ?: ""
        hideCompiledFilesCheckBox.isSelected = settings.hideCompiledFiles
        hideRuntimeLogsCheckBox.isSelected = settings.hideRuntimeLogs
        hideCacheAndSavesCheckBox.isSelected = settings.hideCacheAndSaves
        updateStatus()
    }
}
