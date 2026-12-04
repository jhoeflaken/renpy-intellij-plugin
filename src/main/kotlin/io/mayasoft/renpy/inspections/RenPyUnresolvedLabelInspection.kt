package io.mayasoft.renpy.inspections

import com.intellij.codeInspection.LocalInspectionTool
import com.intellij.codeInspection.LocalQuickFix
import com.intellij.codeInspection.ProblemDescriptor
import com.intellij.codeInspection.ProblemsHolder
import com.intellij.openapi.project.Project
import com.intellij.psi.PsiElement
import com.intellij.psi.PsiElementVisitor
import io.mayasoft.renpy.i18n.MessageBundle
import io.mayasoft.renpy.language.RenPyElementFactory
import io.mayasoft.renpy.language.RenPyFile
import io.mayasoft.renpy.psi.RenPyCallStatement
import io.mayasoft.renpy.psi.RenPyFromClause
import io.mayasoft.renpy.psi.RenPyJumpStatement
import io.mayasoft.renpy.psi.RenPyLabelReference

class RenPyUnresolvedLabelInspection : LocalInspectionTool() {

    override fun buildVisitor(holder: ProblemsHolder, isOnTheFly: Boolean): PsiElementVisitor {
        return object : PsiElementVisitor() {
            override fun visitElement(element: PsiElement) {
                if (element is RenPyLabelReference) {
                    val parent = element.parent
                    if (parent is RenPyJumpStatement || parent is RenPyCallStatement || parent is RenPyFromClause) {
                        val ref = element.reference
                        if (ref != null && ref.resolve() == null) {
                            val labelName = element.text.filterNot(Char::isWhitespace)
                            if (labelName.isNotEmpty()) {
                                holder.registerProblem(
                                    element,
                                    MessageBundle.message("inspection.renpy.unresolved.label.problem", labelName),
                                    CreateLabelQuickFix(labelName)
                                )
                            }
                        }
                    }
                }
                super.visitElement(element)
            }
        }
    }
}

class CreateLabelQuickFix(private val labelName: String) : LocalQuickFix {
    override fun getName(): String = MessageBundle.message("quickfix.renpy.create.label.name", labelName)

    override fun getFamilyName(): String = MessageBundle.message("quickfix.renpy.create.label.family")

    override fun applyFix(project: Project, descriptor: ProblemDescriptor) {
        val file = descriptor.psiElement.containingFile as? RenPyFile ?: return
        val newLabel = RenPyElementFactory.createFile(project, "\nlabel $labelName:\n    pass\n")
        file.add(newLabel.firstChild)
        for (child in newLabel.children) {
            file.add(child)
        }
    }
}
