package io.mayasoft.renpy.actions

import com.intellij.ide.actions.CreateFileFromTemplateAction
import com.intellij.ide.actions.CreateFileFromTemplateDialog
import com.intellij.openapi.project.DumbAware
import com.intellij.openapi.project.Project
import com.intellij.psi.PsiDirectory
import com.intellij.psi.PsiFile
import io.mayasoft.renpy.RenPyIcons

@Suppress("DialogTitleCapitalization")
class RenPyCreateFileAction : CreateFileFromTemplateAction(
    "Ren'Py File",
    "Creates a new Ren'Py script, screen, module, or story document",
    RenPyIcons.FILE
), DumbAware {

    override fun buildDialog(project: Project, directory: PsiDirectory, builder: CreateFileFromTemplateDialog.Builder) {
        builder
            .setTitle("New Ren'Py File")
            .addKind("Ren'Py Script (.rpy)", RenPyIcons.FILE, "RenPy Script")
            .addKind("Ren'Py Screen (.rpy)", RenPyIcons.FILE, "RenPy Screen")
            .addKind("Ren'Py Module (.rpym)", RenPyIcons.FILE, "RenPy Module")
            .addKind("Ren'Py Python Script (_ren.py)", RenPyIcons.FILE, "RenPy Python Script")
            .addKind("Story Outline (.md)", RenPyIcons.FILE, "RenPy Story Outline")
            .addKind("Character Sheet (.md)", RenPyIcons.FILE, "RenPy Character Sheet")
    }

    override fun getActionName(directory: PsiDirectory?, newName: String, templateName: String?): String {
        return "Create Ren'Py File: $newName"
    }

    override fun createFile(name: String?, templateName: String?, dir: PsiDirectory?): PsiFile? {
        if (name == null || templateName == null || dir == null) return null
        var fileName = name.trim()
        if (templateName == "RenPy Python Script" && !fileName.endsWith("_ren.py") && !fileName.endsWith(".py")) {
            fileName = "${fileName}_ren.py"
        }
        return super.createFile(fileName, templateName, dir)
    }
}
