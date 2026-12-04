package io.mayasoft.renpy.inspections

import com.intellij.codeInspection.LocalInspectionTool
import com.intellij.codeInspection.ProblemsHolder
import com.intellij.psi.PsiElement
import com.intellij.psi.PsiElementVisitor
import com.intellij.psi.PsiPolyVariantReference
import io.mayasoft.renpy.i18n.MessageBundle
import io.mayasoft.renpy.psi.RenPySayStatement
import io.mayasoft.renpy.psi.RenPyStoreReference
import io.mayasoft.renpy.quickfixes.RenPyDefineCharacterQuickFix
import io.mayasoft.renpy.quickfixes.RenPyDefineVariableQuickFix

/**
 * Inspection that flags unresolved speaker identifiers in dialogue statements (`sayStatement`).
 *
 * In Ren'Py, dialogue statements such as `e "Hello world!"` require the speaker `e` to be declared
 * via `define e = Character(...)`, `default e = ...`, or `$ e = ...`.
 *
 * Standard Ren'Py built-in special speakers (`narrator`, `extend`, `centered`, `vcentered`,
 * `name_only`, `adv`, `nvl`, `alt`) are automatically whitelisted.
 */
class RenPyUnresolvedSpeakerInspection : LocalInspectionTool() {

    override fun buildVisitor(holder: ProblemsHolder, isOnTheFly: Boolean): PsiElementVisitor {
        return object : PsiElementVisitor() {
            override fun visitElement(element: PsiElement) {
                if (element is RenPyStoreReference && element.parent is RenPySayStatement) {
                    val speakerName = element.text.filterNot(Char::isWhitespace)
                    if (speakerName.isNotEmpty() && !BUILTIN_SPEAKERS.contains(speakerName)) {
                        val ref = element.reference
                        val resolves = if (ref is PsiPolyVariantReference) {
                            ref.multiResolve(false).isNotEmpty()
                        } else {
                            ref?.resolve() != null
                        }

                        if (!resolves) {
                            holder.registerProblem(
                                element,
                                MessageBundle.message("inspection.renpy.unresolved.speaker.problem", speakerName),
                                RenPyDefineCharacterQuickFix(speakerName),
                                RenPyDefineVariableQuickFix(speakerName)
                            )
                        }
                    }
                }
                super.visitElement(element)
            }
        }
    }
}

val BUILTIN_SPEAKERS = setOf(
    "narrator",
    "extend",
    "centered",
    "vcentered",
    "name_only",
    "adv",
    "nvl",
    "alt"
)