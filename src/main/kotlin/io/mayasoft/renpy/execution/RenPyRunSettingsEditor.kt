package io.mayasoft.renpy.execution

import com.intellij.openapi.fileChooser.FileChooserDescriptorFactory
import com.intellij.openapi.options.SettingsEditor
import com.intellij.openapi.project.Project
import com.intellij.openapi.ui.ComboBox
import com.intellij.openapi.ui.TextFieldWithBrowseButton
import com.intellij.ui.components.JBTextField
import com.intellij.util.ui.FormBuilder
import javax.swing.JComponent
import javax.swing.JPanel

class RenPyRunSettingsEditor(private val project: Project) : SettingsEditor<RenPyRunConfiguration>() {

    private val gameDirectoryField = TextFieldWithBrowseButton()
    private val commandComboBox = ComboBox(arrayOf("run", "lint", "compile"))
    private val sdkPathField = TextFieldWithBrowseButton()
    private val additionalArgsField = JBTextField()
    private val panel: JPanel

    init {
        gameDirectoryField.addBrowseFolderListener(
            project,
            FileChooserDescriptorFactory.createSingleFolderDescriptor()
                .withTitle("Select Game Project Directory")
                .withDescription("Choose the root folder of the Ren'Py project (containing game/ folder)")
        )

        sdkPathField.addBrowseFolderListener(
            project,
            FileChooserDescriptorFactory.createSingleFolderDescriptor()
                .withTitle("Select Ren'Py SDK Directory (Optional)")
                .withDescription("Leave blank to use project SDK setting")
        )

        panel = FormBuilder.createFormBuilder()
            .addLabeledComponent("Game directory:", gameDirectoryField)
            .addLabeledComponent("Command:", commandComboBox)
            .addLabeledComponent("SDK path override (optional):", sdkPathField)
            .addLabeledComponent("Additional arguments:", additionalArgsField)
            .panel
    }

    override fun createEditor(): JComponent = panel

    override fun resetEditorFrom(configuration: RenPyRunConfiguration) {
        gameDirectoryField.text = configuration.gameDirectory ?: project.basePath ?: ""
        commandComboBox.selectedItem = configuration.command ?: "run"
        sdkPathField.text = configuration.sdkPath ?: ""
        additionalArgsField.text = configuration.additionalArguments ?: ""
    }

    override fun applyEditorTo(configuration: RenPyRunConfiguration) {
        configuration.gameDirectory = gameDirectoryField.text.trim().ifEmpty { null }
        configuration.command = (commandComboBox.selectedItem as? String) ?: "run"
        configuration.sdkPath = sdkPathField.text.trim().ifEmpty { null }
        configuration.additionalArguments = additionalArgsField.text.trim().ifEmpty { null }
    }
}
