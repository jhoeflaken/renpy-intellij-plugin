package io.mayasoft.renpy.inspections

import com.intellij.codeInspection.LocalInspectionTool
import com.intellij.codeInspection.LocalQuickFix
import com.intellij.codeInspection.ProblemDescriptor
import com.intellij.codeInspection.ProblemsHolder
import com.intellij.openapi.project.Project
import com.intellij.psi.PsiElementVisitor
import com.intellij.psi.search.GlobalSearchScope
import com.intellij.psi.search.searches.ReferencesSearch
import io.mayasoft.renpy.psi.RenPyLabelDeclaration
import io.mayasoft.renpy.psi.RenPyLabelStatement

class RenPyUnreachableLabelInspection : LocalInspectionTool() {

    override fun buildVisitor(holder: ProblemsHolder, isOnTheFly: Boolean): PsiElementVisitor {
        return object : PsiElementVisitor() {
            override fun visitElement(element: com.intellij.psi.PsiElement) {
                if (element is RenPyLabelDeclaration) {
                    val labelName = element.name ?: return
                    // Skip local labels (starting with '.') and standard Ren'Py lifecycle / engine entry points
                    if (labelName.startsWith(".") || labelName.startsWith("_") || labelName in KNOWN_ENTRY_POINTS) {
                        return
                    }

                    val query = ReferencesSearch.search(element, GlobalSearchScope.projectScope(element.project))
                    val hasReferences = query.findFirst() != null

                    if (!hasReferences) {
                        holder.registerProblem(
                            element,
                            "Label '$labelName' is never jumped to or called (unreachable/unused)",
                            DeleteUnusedLabelQuickFix(labelName)
                        )
                    }
                }
                super.visitElement(element)
            }
        }
    }

    companion object {
        val KNOWN_ENTRY_POINTS = setOf(
            "start",
            "splashscreen",
            "after_load",
            "main_menu",
            "before_main_menu",
            "quit",
            "after_warp",
            "hide_windows",
            "lint",
            "save_overworld",
            "load_overworld"
        )
    }
}

class DeleteUnusedLabelQuickFix(private val labelName: String) : LocalQuickFix {
    override fun getName(): String = "Safe delete label '$labelName'"

    override fun getFamilyName(): String = "Delete unused label"

    override fun applyFix(project: Project, descriptor: ProblemDescriptor) {
        val element = descriptor.psiElement
        val statement = element.parent as? RenPyLabelStatement ?: return
        statement.delete()
    }
}
