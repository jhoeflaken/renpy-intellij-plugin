package io.mayasoft.renpy.project.wizard

import com.intellij.openapi.fileChooser.FileChooserDescriptorFactory
import com.intellij.openapi.ui.ComboBox
import com.intellij.openapi.ui.TextFieldWithBrowseButton
import com.intellij.ui.ColorChooserService
import com.intellij.ui.components.JBLabel
import com.intellij.ui.components.JBTextField
import com.intellij.util.ui.FormBuilder
import com.intellij.util.ui.JBUI
import io.mayasoft.renpy.i18n.MessageBundle
import io.mayasoft.renpy.project.theme.RenPyColorScheme
import io.mayasoft.renpy.project.theme.RenPyColorThemeUtil
import com.intellij.ui.JBColor
import java.awt.BorderLayout
import java.awt.Color
import java.awt.Dimension
import java.awt.Graphics
import java.awt.event.ItemEvent
import javax.swing.DefaultComboBoxModel
import javax.swing.JButton
import javax.swing.JPanel
import javax.swing.event.DocumentEvent

data class RenPyResolution(val width: Int, val height: Int, val label: String) {
    override fun toString(): String = label
}

@Suppress("UseJBColor", "UseHtmlChunkToolTip")
class RenPyProjectSettingsPanel {
    private val titleField = JBTextField("My Ren'Py Game")
    private val authorField = JBTextField("Author")

    private val resolutions = listOf(
        RenPyResolution(1920, 1080, "1920x1080 (16:9 Full HD, Recommended)"),
        RenPyResolution(1280, 720, "1280x720 (16:9 HD)"),
        RenPyResolution(2560, 1440, "2560x1440 (16:9 2K QHD)"),
        RenPyResolution(3840, 2160, "3840x2160 (16:9 4K UHD)")
    )
    private val resolutionComboBox = ComboBox(DefaultComboBoxModel(resolutions.toTypedArray()))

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

    private val templateComboBox = ComboBox(DefaultComboBoxModel(RenPyProjectTemplate.entries.toTypedArray()))
    private val sdkPathField = TextFieldWithBrowseButton().apply {
        addBrowseFolderListener(
            null,
            FileChooserDescriptorFactory.createSingleFolderDescriptor()
                .withTitle(MessageBundle.message("wizard.renpy.sdk.choose.title"))
                .withDescription(MessageBundle.message("wizard.renpy.sdk.choose.desc"))
        )
    }

    val panel: JPanel

    init {
        val detectedSdk = io.mayasoft.renpy.project.sdk.RenPySdkUtil.detectInstalledSdk()
        if (!detectedSdk.isNullOrBlank()) {
            sdkPathField.text = detectedSdk
        }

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

        panel = FormBuilder.createFormBuilder()
            .addLabeledComponent(JBLabel(MessageBundle.message("wizard.renpy.title.label")), titleField, 1, false)
            .addLabeledComponent(JBLabel(MessageBundle.message("wizard.renpy.author.label")), authorField, 1, false)
            .addLabeledComponent(JBLabel(MessageBundle.message("wizard.renpy.resolution.label")), resolutionComboBox, 1, false)
            .addSeparator()
            .addLabeledComponent(JBLabel(MessageBundle.message("wizard.renpy.colorscheme.label")), colorSchemeComboBox, 1, false)
            .addLabeledComponent(JBLabel(MessageBundle.message("wizard.renpy.thememode.label")), themeModeComboBox, 1, false)
            .addLabeledComponent(JBLabel(MessageBundle.message("wizard.renpy.accentcolor.label")), colorRow, 1, false)
            .addSeparator()
            .addLabeledComponent(JBLabel(MessageBundle.message("wizard.renpy.template.label")), templateComboBox, 1, false)
            .addLabeledComponent(JBLabel(MessageBundle.message("wizard.renpy.sdk.label")), sdkPathField, 1, false)
            .panel
    }

    fun applyTo(settings: RenPyProjectSettings) {
        settings.gameTitle = titleField.text.trim().ifEmpty { "My Ren'Py Game" }
        settings.author = authorField.text.trim().ifEmpty { "Author" }

        val res = resolutionComboBox.selectedItem as? RenPyResolution ?: resolutions[0]
        settings.resolutionWidth = res.width
        settings.resolutionHeight = res.height

        val scheme = colorSchemeComboBox.selectedItem as? RenPyColorScheme ?: RenPyColorThemeUtil.PRESETS[0]
        settings.colorSchemeName = scheme.name
        settings.accentHex = RenPyColorThemeUtil.normalizeHex(accentColorField.text)
        settings.isLight = themeModeComboBox.selectedIndex == 1

        settings.template = templateComboBox.selectedItem as? RenPyProjectTemplate ?: RenPyProjectTemplate.STANDARD_VN
        settings.sdkPath = sdkPathField.text.trim()
    }

    fun loadFrom(settings: RenPyProjectSettings) {
        titleField.text = settings.gameTitle
        authorField.text = settings.author
        val matchingRes = resolutions.find { it.width == settings.resolutionWidth && it.height == settings.resolutionHeight }
        if (matchingRes != null) {
            resolutionComboBox.selectedItem = matchingRes
        }
        val matchingScheme = RenPyColorThemeUtil.PRESETS.find { it.name == settings.colorSchemeName }
        if (matchingScheme != null) {
            colorSchemeComboBox.selectedItem = matchingScheme
        }
        accentColorField.text = settings.accentHex
        themeModeComboBox.selectedIndex = if (settings.isLight) 1 else 0
        templateComboBox.selectedItem = settings.template
        sdkPathField.text = settings.sdkPath
        colorPreviewButton.repaint()
    }
}
