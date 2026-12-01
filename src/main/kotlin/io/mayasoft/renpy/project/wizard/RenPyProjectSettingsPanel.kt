package io.mayasoft.renpy.project.wizard

import com.intellij.openapi.fileChooser.FileChooserDescriptorFactory
import com.intellij.openapi.ui.ComboBox
import com.intellij.openapi.ui.TextFieldWithBrowseButton
import com.intellij.ui.components.JBLabel
import com.intellij.ui.components.JBTextField
import com.intellij.util.ui.FormBuilder
import javax.swing.DefaultComboBoxModel
import javax.swing.JPanel

@Suppress("DEPRECATION")
class RenPyProjectSettingsPanel {
    private val titleField = JBTextField("My Ren'Py Game")
    private val authorField = JBTextField("Author")
    private val templateComboBox = ComboBox(DefaultComboBoxModel(RenPyProjectTemplate.values()))
    private val sdkPathField = TextFieldWithBrowseButton().apply {
        addBrowseFolderListener(
            "Select Ren'Py SDK Directory",
            "Choose the directory containing renpy.exe, renpy.sh, or renpy.py",
            null,
            FileChooserDescriptorFactory.createSingleFolderDescriptor()
        )
    }

    val panel: JPanel

    init {
        val detectedSdk = io.mayasoft.renpy.project.sdk.RenPySdkUtil.detectInstalledSdk()
        if (!detectedSdk.isNullOrBlank()) {
            sdkPathField.text = detectedSdk
        }

        panel = FormBuilder.createFormBuilder()
            .addLabeledComponent(JBLabel("Game Title:"), titleField, 1, false)
            .addLabeledComponent(JBLabel("Author:"), authorField, 1, false)
            .addLabeledComponent(JBLabel("Project Template:"), templateComboBox, 1, false)
            .addLabeledComponent(JBLabel("Ren'Py SDK Path (optional):"), sdkPathField, 1, false)
            .panel
    }

    fun applyTo(settings: RenPyProjectSettings) {
        settings.gameTitle = titleField.text.trim().ifEmpty { "My Ren'Py Game" }
        settings.author = authorField.text.trim().ifEmpty { "Author" }
        settings.template = templateComboBox.selectedItem as? RenPyProjectTemplate ?: RenPyProjectTemplate.STANDARD_VN
        settings.sdkPath = sdkPathField.text.trim()
    }

    fun loadFrom(settings: RenPyProjectSettings) {
        titleField.text = settings.gameTitle
        authorField.text = settings.author
        templateComboBox.selectedItem = settings.template
        sdkPathField.text = settings.sdkPath
    }
}
