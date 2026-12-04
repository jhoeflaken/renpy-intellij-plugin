package io.mayasoft.renpy.inspections

import com.intellij.codeInspection.LocalInspectionTool
import com.intellij.codeInspection.LocalQuickFix
import com.intellij.codeInspection.ProblemDescriptor
import com.intellij.codeInspection.ProblemsHolder
import com.intellij.openapi.project.Project
import com.intellij.psi.PsiElement
import com.intellij.psi.PsiElementVisitor
import io.mayasoft.renpy.i18n.MessageBundle
import io.mayasoft.renpy.language.RenPyFile
import io.mayasoft.renpy.psi.RenPyScreenReference

class RenPyUnresolvedScreenInspection : LocalInspectionTool() {

    override fun buildVisitor(holder: ProblemsHolder, isOnTheFly: Boolean): PsiElementVisitor {
        return object : PsiElementVisitor() {
            override fun visitElement(element: PsiElement) {
                if (element is RenPyScreenReference) {
                    val ref = element.reference
                    if (ref != null && ref.resolve() == null) {
                        val screenName = element.text.filterNot(Char::isWhitespace)
                        if (screenName.isNotEmpty()) {
                            holder.registerProblem(
                                element,
                                MessageBundle.message("inspection.renpy.unresolved.screen.problem", screenName),
                                CreateScreenQuickFix(screenName)
                            )
                        }
                    }
                }
                super.visitElement(element)
            }
        }
    }
}

class CreateScreenQuickFix(private val screenName: String) : LocalQuickFix {
    override fun getName(): String = MessageBundle.message("quickfix.renpy.create.screen.name", screenName)

    override fun getFamilyName(): String = MessageBundle.message("quickfix.renpy.create.screen.family")

    override fun applyFix(project: Project, descriptor: ProblemDescriptor) {
        val file = descriptor.psiElement.containingFile as? RenPyFile ?: return
        val document = com.intellij.psi.PsiDocumentManager.getInstance(project).getDocument(file)
        if (document != null) {
            document.insertString(document.textLength, "\n\nscreen $screenName():\n    pass\n")
            com.intellij.psi.PsiDocumentManager.getInstance(project).commitDocument(document)
        }
    }
}
