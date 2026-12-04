package io.mayasoft.renpy.actions

import com.intellij.ide.actions.CreateFileFromTemplateAction
import com.intellij.ide.actions.CreateFileFromTemplateDialog
import com.intellij.openapi.project.DumbAware
import com.intellij.openapi.project.Project
import com.intellij.psi.PsiDirectory
import com.intellij.psi.PsiFile
import io.mayasoft.renpy.RenPyIcons
import io.mayasoft.renpy.i18n.MessageBundle

class RenPyCreateFileAction : CreateFileFromTemplateAction(
    MessageBundle.lazyMessage("action.RenPy.NewRenPyFile.text"),
    MessageBundle.lazyMessage("action.RenPy.NewRenPyFile.description"),
    RenPyIcons.FILE
), DumbAware {

    override fun buildDialog(project: Project, directory: PsiDirectory, builder: CreateFileFromTemplateDialog.Builder) {
        builder
            .setTitle(MessageBundle.message("dialog.renpy.create.file.title"))
            .addKind(MessageBundle.message("dialog.renpy.template.script"), RenPyIcons.FILE, "RenPy Script")
            .addKind(MessageBundle.message("dialog.renpy.template.screen"), RenPyIcons.FILE, "RenPy Screen")
            .addKind(MessageBundle.message("dialog.renpy.template.module"), RenPyIcons.FILE, "RenPy Module")
            .addKind(MessageBundle.message("dialog.renpy.template.python"), RenPyIcons.FILE, "RenPy Python Script")
            .addKind(MessageBundle.message("dialog.renpy.template.outline"), RenPyIcons.FILE, "RenPy Story Outline")
            .addKind(MessageBundle.message("dialog.renpy.template.charactersheet"), RenPyIcons.FILE, "RenPy Character Sheet")
    }

    override fun getActionName(directory: PsiDirectory?, newName: String, templateName: String?): String {
        return MessageBundle.message("dialog.renpy.create.file.action.name", newName)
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
