package io.mayasoft.renpy.flow

import com.intellij.openapi.fileChooser.FileChooserFactory
import com.intellij.openapi.fileChooser.FileSaverDescriptor
import com.intellij.openapi.ide.CopyPasteManager
import com.intellij.openapi.project.Project
import com.intellij.openapi.project.guessProjectDir
import com.intellij.openapi.ui.ComboBox
import com.intellij.openapi.ui.DialogWrapper
import com.intellij.openapi.ui.Messages
import com.intellij.ui.components.JBScrollPane
import com.intellij.ui.components.JBTabbedPane
import io.mayasoft.renpy.i18n.MessageBundle
import java.awt.BorderLayout
import java.awt.Dimension
import java.awt.FlowLayout
import java.awt.datatransfer.StringSelection
import javax.swing.Action
import javax.swing.JButton
import javax.swing.JComponent
import javax.swing.JLabel
import javax.swing.JPanel
import javax.swing.JTextArea

class RenPyStoryFlowDialog(
    private val project: Project,
    private val graph: StoryFlowGraph
) : DialogWrapper(project, true) {

    private val textArea = JTextArea().apply {
        isEditable = false
        font = font.deriveFont(12f)
    }

    private val formatSelector = ComboBox(arrayOf("Mermaid Flowchart (.md / .mmd)", "Graphviz DOT (.dot)", "Text Outline (.txt)"))

    init {
        title = MessageBundle.message("storyflow.renpy.title")
        init()
        updateContent()
    }

    private fun updateContent() {
        val selected = formatSelector.selectedIndex
        textArea.text = when (selected) {
            0 -> graph.toMermaid()
            1 -> graph.toDot()
            else -> graph.toOutline()
        }
        textArea.caretPosition = 0
    }

    override fun createCenterPanel(): JComponent {
        val rootPanel = JPanel(BorderLayout(10, 10))
        rootPanel.preferredSize = Dimension(860, 600)

        val tabbedPane = JBTabbedPane()

        // Tab 1: Rendered Visual Diagram
        val visualPanel = createVisualDiagramPanel()
        tabbedPane.addTab(MessageBundle.message("storyflow.renpy.tab.visual"), visualPanel)

        // Tab 2: Source Code & Export
        val sourcePanel = createSourceAndExportPanel()
        tabbedPane.addTab(MessageBundle.message("storyflow.renpy.tab.source"), sourcePanel)

        rootPanel.add(tabbedPane, BorderLayout.CENTER)

        val bottomStatus = JLabel(MessageBundle.message("storyflow.renpy.status.label", graph.nodes.size, graph.edges.size))
        rootPanel.add(bottomStatus, BorderLayout.SOUTH)

        return rootPanel
    }

    private fun createVisualDiagramPanel(): JComponent {
        val panel = JPanel(BorderLayout())
        val canvas = RenPyStoryFlowCanvas(graph)
        val scrollPane = JBScrollPane(canvas).apply {
            verticalScrollBar.unitIncrement = 16
            horizontalScrollBar.unitIncrement = 16
        }
        panel.add(scrollPane, BorderLayout.CENTER)
        return panel
    }

    private fun createSourceAndExportPanel(): JComponent {
        val panel = JPanel(BorderLayout(8, 8))

        val topPanel = JPanel(FlowLayout(FlowLayout.LEFT, 8, 4))
        topPanel.add(JLabel(MessageBundle.message("storyflow.renpy.format.label")))
        topPanel.add(formatSelector)

        val copyButton = JButton(MessageBundle.message("storyflow.renpy.copy.btn"))
        copyButton.addActionListener {
            CopyPasteManager.getInstance().setContents(StringSelection(textArea.text))
            Messages.showInfoMessage(
                project,
                MessageBundle.message("storyflow.renpy.copied.msg"),
                MessageBundle.message("storyflow.renpy.copied.title")
            )
        }
        topPanel.add(copyButton)

        val exportButton = JButton(MessageBundle.message("storyflow.renpy.export.btn"))
        exportButton.addActionListener {
            exportToFile()
        }
        topPanel.add(exportButton)

        formatSelector.addActionListener {
            updateContent()
        }

        panel.add(topPanel, BorderLayout.NORTH)
        panel.add(JBScrollPane(textArea), BorderLayout.CENTER)

        return panel
    }

    private fun exportToFile() {
        val selected = formatSelector.selectedIndex
        val (extension, desc) = when (selected) {
            0 -> Pair("md", "Mermaid Markdown (*.md)")
            1 -> Pair("dot", "Graphviz DOT (*.dot)")
            else -> Pair("txt", "Text Outline (*.txt)")
        }

        val descriptor = FileSaverDescriptor(MessageBundle.message("storyflow.renpy.export.title"), desc, extension)
        val fileSaver = FileChooserFactory.getInstance().createSaveFileDialog(descriptor, project)
        val target = fileSaver.save(project.guessProjectDir(), "story_flow.$extension") ?: return

        try {
            val file = target.file
            file.writeText(textArea.text)
            Messages.showInfoMessage(
                project,
                MessageBundle.message("storyflow.renpy.export.success.msg", file.absolutePath),
                MessageBundle.message("storyflow.renpy.export.success.title")
            )
        } catch (ex: Exception) {
            Messages.showErrorDialog(
                project,
                MessageBundle.message("storyflow.renpy.export.error.msg", ex.message ?: ""),
                MessageBundle.message("storyflow.renpy.export.error.title")
            )
        }
    }

    override fun createActions(): Array<Action> {
        return arrayOf(okAction)
    }
}
