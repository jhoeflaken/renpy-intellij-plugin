package io.mayasoft.renpy.inspections

import com.intellij.codeInspection.LocalInspectionTool
import com.intellij.codeInspection.ProblemsHolder
import com.intellij.openapi.project.DumbService
import com.intellij.psi.PsiElement
import com.intellij.psi.PsiElementVisitor
import com.intellij.psi.PsiManager
import com.intellij.psi.search.GlobalSearchScope
import com.intellij.util.indexing.FileBasedIndex
import io.mayasoft.renpy.i18n.MessageBundle
import io.mayasoft.renpy.language.RenPyFile
import io.mayasoft.renpy.language.labelsIn
import io.mayasoft.renpy.lexer.RenPyLabelIndex
import io.mayasoft.renpy.psi.RenPyLabelDeclaration

class RenPyDuplicateLabelInspection : LocalInspectionTool() {

    override fun buildVisitor(holder: ProblemsHolder, isOnTheFly: Boolean): PsiElementVisitor {
        return object : PsiElementVisitor() {
            override fun visitElement(element: PsiElement) {
                if (element is RenPyLabelDeclaration) {
                    val project = element.project
                    if (DumbService.isDumb(project)) return
                    val file = element.containingFile as? RenPyFile ?: return
                    val fileLabels = labelsIn(file)
                    val entry = fileLabels.declarations.entries.find { it.value.contains(element) } ?: return
                    val qName = entry.key
                    var count = entry.value.size

                    val leafName = qName.substringAfterLast('.')
                    val matchingFiles = FileBasedIndex.getInstance().getContainingFiles(
                        RenPyLabelIndex.NAME,
                        leafName,
                        GlobalSearchScope.projectScope(project)
                    )
                    val psiManager = PsiManager.getInstance(project)
                    for (vf in matchingFiles) {
                        if (vf == file.virtualFile) continue
                        val otherFile = psiManager.findFile(vf) as? RenPyFile ?: continue
                        count += labelsIn(otherFile).declarations[qName]?.size ?: 0
                    }

                    if (count > 1) {
                        holder.registerProblem(element, MessageBundle.message("inspection.renpy.duplicate.label.problem", qName))
                    }
                }
                super.visitElement(element)
            }
        }
    }
}
