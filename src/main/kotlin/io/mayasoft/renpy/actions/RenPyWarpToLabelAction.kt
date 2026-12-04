package io.mayasoft.renpy.actions

import com.intellij.execution.ProgramRunnerUtil
import com.intellij.execution.RunManager
import com.intellij.execution.executors.DefaultRunExecutor
import com.intellij.openapi.actionSystem.ActionUpdateThread
import com.intellij.openapi.actionSystem.AnAction
import com.intellij.openapi.actionSystem.AnActionEvent
import com.intellij.openapi.actionSystem.CommonDataKeys
import com.intellij.openapi.project.guessProjectDir
import com.intellij.psi.PsiElement
import com.intellij.psi.util.PsiTreeUtil
import io.mayasoft.renpy.execution.RenPyRunConfiguration
import io.mayasoft.renpy.execution.findRenPyRunConfigurationType
import io.mayasoft.renpy.i18n.MessageBundle
import io.mayasoft.renpy.language.RenPyFile
import io.mayasoft.renpy.psi.RenPyLabelDeclaration
import io.mayasoft.renpy.psi.RenPyLabelStatement

class RenPyWarpToLabelAction : AnAction() {

    override fun getActionUpdateThread(): ActionUpdateThread = ActionUpdateThread.BGT

    override fun update(e: AnActionEvent) {
        val project = e.project
        val editor = e.getData(CommonDataKeys.EDITOR)
        val psiFile = e.getData(CommonDataKeys.PSI_FILE)
            ?: (if (project != null && editor != null) com.intellij.psi.PsiDocumentManager.getInstance(project).getPsiFile(editor.document) else null)

        if (project == null || psiFile == null || editor == null) {
            e.presentation.isEnabledAndVisible = false
            return
        }

        val labelName = findTargetLabel(psiFile, editor.caretModel.offset)
        if (!labelName.isNullOrBlank()) {
            e.presentation.isEnabledAndVisible = true
            val text = MessageBundle.message("action.RenPy.WarpToLabel.named.text", labelName)
            e.presentation.setText(text, false)
        } else {
            e.presentation.isEnabledAndVisible = false
        }
    }

    override fun actionPerformed(e: AnActionEvent) {
        val project = e.project ?: return
        val editor = e.getData(CommonDataKeys.EDITOR) ?: return
        val psiFile = e.getData(CommonDataKeys.PSI_FILE)
            ?: com.intellij.psi.PsiDocumentManager.getInstance(project).getPsiFile(editor.document)
            ?: return

        val labelName = findTargetLabel(psiFile, editor.caretModel.offset) ?: return
        val baseDir = project.guessProjectDir() ?: return

        val runManager = RunManager.getInstance(project)
        val type = findRenPyRunConfigurationType()
        val configName = "Run Game (Warp: $labelName)"

        var settings = runManager.findConfigurationByTypeAndName(type, configName)
        if (settings == null) {
            settings = runManager.createConfiguration(configName, type.runGameFactory)
            val config = settings.configuration as RenPyRunConfiguration
            config.command = "run"
            config.gameDirectory = baseDir.path
            config.additionalArguments = "--warp $labelName"
            runManager.addConfiguration(settings)
        } else {
            val config = settings.configuration as RenPyRunConfiguration
            config.additionalArguments = "--warp $labelName"
        }

        runManager.selectedConfiguration = settings
        ProgramRunnerUtil.executeConfiguration(settings, DefaultRunExecutor.getRunExecutorInstance())
    }

    private fun findTargetLabel(file: com.intellij.psi.PsiFile, offset: Int): String? {
        val safeOffset = offset.coerceIn(0, (file.textLength - 1).coerceAtLeast(0))
        val element = file.findElementAt(safeOffset)
        if (element != null) {
            val labelDecl = PsiTreeUtil.getParentOfType(element, RenPyLabelDeclaration::class.java)
            if (labelDecl != null) {
                return labelDecl.text.trim()
            }
            val labelStmt = PsiTreeUtil.getParentOfType(element, RenPyLabelStatement::class.java)
            if (labelStmt != null) {
                return labelStmt.labelDeclaration.text.trim()
            }
            var curr: PsiElement? = element
            while (curr != null) {
                if (curr is RenPyLabelStatement) {
                    return curr.labelDeclaration.text.trim()
                }
                if (curr is RenPyLabelDeclaration) {
                    return curr.text.trim()
                }
                curr = curr.parent
            }
        }
        val allLabels = PsiTreeUtil.findChildrenOfType(file, RenPyLabelStatement::class.java)
        for (stmt in allLabels) {
            if (stmt.textRange.contains(offset)) {
                return stmt.labelDeclaration.text.trim()
            }
        }
        return allLabels.firstOrNull()?.labelDeclaration?.text?.trim()
    }
}
