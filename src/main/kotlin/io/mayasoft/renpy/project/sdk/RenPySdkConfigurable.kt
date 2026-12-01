package io.mayasoft.renpy.project.sdk

import com.intellij.openapi.fileChooser.FileChooserDescriptorFactory
import com.intellij.openapi.options.SearchableConfigurable
import com.intellij.openapi.project.Project
import com.intellij.openapi.ui.TextFieldWithBrowseButton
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
    private val settings = RenPyProjectSdkSettings.getInstance(project)

    override fun getId(): String = "io.mayasoft.renpy.settings.RenPySdkConfigurable"

    override fun getDisplayName(): String = "Ren'Py SDK"

    override fun createComponent(): JComponent {
        sdkPathField.addBrowseFolderListener(
            "Select Ren'Py SDK Directory",
            "Choose the folder containing renpy.exe, renpy.py, or renpy.sh",
            project,
            FileChooserDescriptorFactory.createSingleFolderDescriptor()
        )

        sdkPathField.textField.document.addDocumentListener(object : DocumentListener {
            override fun insertUpdate(e: DocumentEvent?) = updateStatus()
            override fun removeUpdate(e: DocumentEvent?) = updateStatus()
            override fun changedUpdate(e: DocumentEvent?) = updateStatus()
        })

        val form = FormBuilder.createFormBuilder()
            .addLabeledComponent("Ren'Py SDK Path:", sdkPathField)
            .addComponent(statusLabel)
            .addComponentFillVertically(JBPanel<JBPanel<*>>(), 0)
            .panel

        val wrapper = JBPanel<JBPanel<*>>(BorderLayout())
        wrapper.add(form, BorderLayout.NORTH)
        return wrapper
    }

    private fun updateStatus() {
        val path = sdkPathField.text.trim()
        if (path.isEmpty()) {
            val detected = RenPySdkUtil.detectInstalledSdk()
            if (detected != null) {
                statusLabel.text = "No custom path set (using auto-detected: $detected)"
                statusLabel.foreground = UIUtil.getLabelForeground()
            } else {
                statusLabel.text = "No Ren'Py SDK detected automatically. Please configure the SDK directory path."
                statusLabel.foreground = UIUtil.getErrorForeground()
            }
        } else if (RenPySdkUtil.isValidRenPySdk(path)) {
            val exe = RenPySdkUtil.findExecutable(path)
            statusLabel.text = "Valid SDK located: ${exe?.name ?: "executable found"}"
            statusLabel.foreground = UIUtil.getLabelForeground()
        } else {
            statusLabel.text = "Invalid SDK path. The folder must contain renpy.exe, renpy.py, renpy.sh, or a lib/ folder."
            statusLabel.foreground = UIUtil.getErrorForeground()
        }
    }

    override fun isModified(): Boolean {
        return sdkPathField.text.trim() != (settings.sdkPath ?: "")
    }

    override fun apply() {
        settings.sdkPath = sdkPathField.text.trim().ifEmpty { null }
    }

    override fun reset() {
        sdkPathField.text = settings.sdkPath ?: ""
        updateStatus()
    }
}
