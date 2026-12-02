package io.mayasoft.renpy.project.wizard

import com.intellij.ide.util.projectWizard.SettingsStep
import com.intellij.openapi.ui.ValidationInfo
import com.intellij.platform.ProjectGeneratorPeer
import com.intellij.platform.WebProjectGenerator
import java.awt.BorderLayout
import javax.swing.JComponent
import javax.swing.JPanel

@Suppress("DEPRECATION", "OVERRIDE_DEPRECATION")
class RenPyProjectGeneratorPeer(
    private val settings: RenPyProjectSettings = RenPyProjectSettings()
) : ProjectGeneratorPeer<RenPyProjectSettings> {

    private val settingsPanel = RenPyProjectSettingsPanel()
    private val mainComponent: JComponent

    init {
        val panel = JPanel(BorderLayout())
        settingsPanel.loadFrom(settings)
        panel.add(settingsPanel.panel, BorderLayout.NORTH)
        mainComponent = panel
    }

    @Deprecated("Deprecated in ProjectGeneratorPeer")
    override fun getComponent(): JComponent = mainComponent

    override fun getSettings(): RenPyProjectSettings {
        settingsPanel.applyTo(settings)
        return settings
    }

    override fun validate(): ValidationInfo? {
        val currentSettings = settings
        if (currentSettings.sdkPath.isNotBlank() && !io.mayasoft.renpy.project.sdk.RenPySdkUtil.isValidRenPySdk(currentSettings.sdkPath)) {
            return ValidationInfo("The specified directory does not contain a valid Ren'Py SDK (renpy.exe, renpy.sh, or renpy.py).")
        }
        return null
    }

    override fun buildUI(settingsStep: SettingsStep) {
        settingsStep.addSettingsComponent(component)
    }

    override fun isBackgroundJobRunning(): Boolean = false

    @Deprecated("Deprecated in ProjectGeneratorPeer")
    override fun addSettingsStateListener(listener: WebProjectGenerator.SettingsStateListener) {
    }
}
