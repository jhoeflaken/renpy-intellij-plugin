package io.mayasoft.renpy.project.sdk

import com.intellij.ide.projectView.ProjectView
import com.intellij.openapi.fileChooser.FileChooserDescriptorFactory
import com.intellij.openapi.options.SearchableConfigurable
import com.intellij.openapi.project.Project
import com.intellij.openapi.ui.TextFieldWithBrowseButton
import com.intellij.ui.components.JBCheckBox
import com.intellij.ui.components.JBLabel
import com.intellij.ui.components.JBPanel
import com.intellij.util.ui.FormBuilder
import com.intellij.util.ui.UIUtil
import java.awt.BorderLayout
import javax.swing.JComponent
import javax.swing.event.DocumentEvent
import javax.swing.event.DocumentListener

class RenPySdkConfigurable(private val project: Project) : SearchableConfigurable {

    private val sdkPathField = TextFieldWithBrowseButton()
    private val statusLabel = JBLabel()
    private val hideCompiledFilesCheckBox = JBCheckBox("Hide compiled Ren'Py files (*.rpyc, *.rpymc, *.rpyb) in Project View", true)
    private val hideRuntimeLogsCheckBox = JBCheckBox("Hide runtime log & crash files (log.txt, traceback.txt, errors.txt)", true)
    private val hideCacheAndSavesCheckBox = JBCheckBox("Hide cache and save directories (cache/, saves/, *.save, persistent)", true)
    private val settings = RenPyProjectSdkSettings.getInstance(project)

    override fun getId(): String = "io.mayasoft.renpy.settings.RenPySdkConfigurable"

    override fun getDisplayName(): String = "Ren'Py"

    override fun createComponent(): JComponent {
        sdkPathField.addBrowseFolderListener(
            project,
            FileChooserDescriptorFactory.createSingleFolderDescriptor()
                .withTitle("Select Ren'Py SDK Directory")
                .withDescription("Choose the folder containing renpy.exe, renpy.py, or renpy.sh")
        )

        sdkPathField.textField.document.addDocumentListener(object : DocumentListener {
            override fun insertUpdate(e: DocumentEvent?) = updateStatus()
            override fun removeUpdate(e: DocumentEvent?) = updateStatus()
            override fun changedUpdate(e: DocumentEvent?) = updateStatus()
        })

        val form = FormBuilder.createFormBuilder()
            .addLabeledComponent("Ren'Py SDK path:", sdkPathField)
            .addComponent(statusLabel)
            .addSeparator()
            .addComponent(hideCompiledFilesCheckBox)
            .addComponent(hideRuntimeLogsCheckBox)
            .addComponent(hideCacheAndSavesCheckBox)
            .addComponentFillVertically(JBPanel<JBPanel<*>>(), 0)
            .panel

        val wrapper = JBPanel<JBPanel<*>>(BorderLayout())
        wrapper.add(form, BorderLayout.NORTH)
        return wrapper
    }

    private fun updateStatus() {
        val path = sdkPathField.text.trim()
        val detected = RenPySdkUtil.detectInstalledSdk()

        if (path.isEmpty()) {
            if (detected != null) {
                statusLabel.text = "No custom path set. Using auto-detected path."
                statusLabel.foreground = UIUtil.getLabelForeground()
            } else {
                statusLabel.text = "No custom path set. No Ren'Py SDK detected automatically. Please configure the SDK directory path."
                statusLabel.foreground = UIUtil.getErrorForeground()
            }
        } else if (RenPySdkUtil.isValidRenPySdk(path)) {
            val exe = RenPySdkUtil.findExecutable(path)
            if (settings.sdkPath == null || path == detected) {
                statusLabel.text = "No custom path set. Using auto-detected path."
                statusLabel.foreground = UIUtil.getLabelForeground()
            } else {
                statusLabel.text = "Valid SDK located: ${exe?.name ?: "executable found"}"
                statusLabel.foreground = UIUtil.getLabelForeground()
            }
        } else {
            statusLabel.text = "Invalid SDK path. The folder must contain renpy.exe, renpy.py, renpy.sh, or a lib/ folder."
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
