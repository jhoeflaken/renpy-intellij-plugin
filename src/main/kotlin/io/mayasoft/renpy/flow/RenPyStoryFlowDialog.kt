package io.mayasoft.renpy.flow

import com.intellij.openapi.fileChooser.FileChooserFactory
import com.intellij.openapi.fileChooser.FileSaverDescriptor
import com.intellij.openapi.ide.CopyPasteManager
import com.intellij.openapi.project.Project
import com.intellij.openapi.ui.DialogWrapper
import com.intellij.openapi.ui.Messages
import com.intellij.ui.components.JBScrollPane
import java.awt.BorderLayout
import java.awt.Dimension
import java.awt.FlowLayout
import java.awt.datatransfer.StringSelection
import java.io.File
import javax.swing.Action
import javax.swing.JButton
import javax.swing.JComboBox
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

    private val formatSelector = JComboBox(arrayOf("Mermaid Flowchart (.md / .mmd)", "Graphviz DOT (.dot)", "Text Outline (.txt)"))

    init {
        title = "Ren'Py Story & Label Flow Graph"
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
        val panel = JPanel(BorderLayout(10, 10))
        panel.preferredSize = Dimension(800, 550)

        val topPanel = JPanel(FlowLayout(FlowLayout.LEFT, 8, 4))
        topPanel.add(JLabel("Format:"))
        topPanel.add(formatSelector)

        val copyButton = JButton("Copy to Clipboard")
        copyButton.addActionListener {
            CopyPasteManager.getInstance().setContents(StringSelection(textArea.text))
            Messages.showInfoMessage(project, "Flow graph copied to clipboard!", "Copied")
        }
        topPanel.add(copyButton)

        val exportButton = JButton("Export to File...")
        exportButton.addActionListener {
            exportToFile()
        }
        topPanel.add(exportButton)

        formatSelector.addActionListener {
            updateContent()
        }

        panel.add(topPanel, BorderLayout.NORTH)
        panel.add(JBScrollPane(textArea), BorderLayout.CENTER)

        val bottomStatus = JLabel("Total Nodes: ${graph.nodes.size} | Total Transitions/Branches: ${graph.edges.size}")
        panel.add(bottomStatus, BorderLayout.SOUTH)

        return panel
    }

    private fun exportToFile() {
        val selected = formatSelector.selectedIndex
        val (extension, desc) = when (selected) {
            0 -> Pair("md", "Mermaid Markdown (*.md)")
            1 -> Pair("dot", "Graphviz DOT (*.dot)")
            else -> Pair("txt", "Text Outline (*.txt)")
        }

        val descriptor = FileSaverDescriptor("Export Story Flow Graph", desc, extension)
        val fileSaver = FileChooserFactory.getInstance().createSaveFileDialog(descriptor, project)
        val target = fileSaver.save(project.baseDir, "story_flow.$extension") ?: return

        try {
            val file = target.getFile() ?: File(target.getVirtualFile(true)?.path ?: return)
            file.writeText(textArea.text)
            Messages.showInfoMessage(project, "Story flow graph successfully exported to:\n${file.absolutePath}", "Export Complete")
        } catch (ex: Exception) {
            Messages.showErrorDialog(project, "Failed to export story flow graph: ${ex.message}", "Export Error")
        }
    }

    override fun createActions(): Array<Action> {
        return arrayOf(okAction)
    }
}
