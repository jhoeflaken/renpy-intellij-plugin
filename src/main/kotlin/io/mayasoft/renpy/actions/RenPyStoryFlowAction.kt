package io.mayasoft.renpy.actions

import com.intellij.openapi.actionSystem.AnAction
import com.intellij.openapi.actionSystem.AnActionEvent
import com.intellij.openapi.actionSystem.CommonDataKeys
import io.mayasoft.renpy.RenPyIcons
import io.mayasoft.renpy.flow.RenPyStoryFlowBuilder
import io.mayasoft.renpy.flow.RenPyStoryFlowDialog
import io.mayasoft.renpy.language.RenPyFile

@Suppress("ActionPresentationInstantiatedInCtor")
class RenPyStoryFlowAction : AnAction(
    "Visualize Story Flow (Graph & Outline)...",
    "Generate and visualize the narrative flow graph of labels, jumps, calls, and menus",
    RenPyIcons.FILE
) {

    override fun actionPerformed(e: AnActionEvent) {
        val project = e.project ?: return
        val currentFile = e.getData(CommonDataKeys.PSI_FILE) as? RenPyFile

        val graph = if (currentFile != null) {
            RenPyStoryFlowBuilder.buildFromFile(currentFile)
        } else {
            RenPyStoryFlowBuilder.buildFromProject(project)
        }

        RenPyStoryFlowDialog(project, graph).show()
    }
}
