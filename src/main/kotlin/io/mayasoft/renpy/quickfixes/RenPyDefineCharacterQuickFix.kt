package io.mayasoft.renpy.quickfixes

import com.intellij.codeInspection.LocalQuickFix
import com.intellij.codeInspection.ProblemDescriptor
import com.intellij.openapi.project.Project
import com.intellij.psi.PsiDocumentManager
import com.intellij.psi.util.PsiTreeUtil
import io.mayasoft.renpy.i18n.MessageBundle
import io.mayasoft.renpy.language.RenPyFile
import io.mayasoft.renpy.psi.RenPyDefaultStatement
import io.mayasoft.renpy.psi.RenPyDefineStatement
import io.mayasoft.renpy.psi.RenPyLabelStatement

/**
 * Quick fix that inserts a `define <name> = Character("<Name>")` character declaration.
 */
class RenPyDefineCharacterQuickFix(private val name: String) : LocalQuickFix {

    private val displayName: String = name.replaceFirstChar { if (it.isLowerCase()) it.titlecase() else it.toString() }

    override fun getName(): String =
        MessageBundle.message("quickfix.renpy.define.character.name", name, displayName)

    override fun getFamilyName(): String =
        MessageBundle.message("quickfix.renpy.define.character.family")

    override fun applyFix(project: Project, descriptor: ProblemDescriptor) {
        val file = descriptor.psiElement.containingFile as? RenPyFile ?: return
        val document = PsiDocumentManager.getInstance(project).getDocument(file) ?: return

        val definitionText = "define $name = Character(\"$displayName\")\n"
        insertDefinition(file, document, definitionText)
        PsiDocumentManager.getInstance(project).commitDocument(document)
    }

    companion object {
        fun insertDefinition(file: RenPyFile, document: com.intellij.openapi.editor.Document, definitionText: String) {
            val defines = PsiTreeUtil.findChildrenOfType(file, RenPyDefineStatement::class.java)
            val defaults = PsiTreeUtil.findChildrenOfType(file, RenPyDefaultStatement::class.java)
            val allStoreStatements = (defines + defaults).sortedBy { it.textRange.endOffset }

            if (allStoreStatements.isNotEmpty()) {
                val lastStore = allStoreStatements.last()
                val offset = lastStore.textRange.endOffset
                val prefix = if (offset < document.textLength && document.charsSequence[offset] == '\n') "" else "\n"
                document.insertString(offset, "$prefix$definitionText")
            } else {
                val firstLabel = PsiTreeUtil.findChildOfType(file, RenPyLabelStatement::class.java)
                if (firstLabel != null) {
                    val offset = firstLabel.textRange.startOffset
                    document.insertString(offset, "$definitionText\n")
                } else {
                    document.insertString(0, definitionText)
                }
            }
        }
    }
}

/**
 * Quick fix that inserts a `default <name> = False` variable declaration.
 */
class RenPyDefineVariableQuickFix(private val name: String) : LocalQuickFix {

    override fun getName(): String =
        MessageBundle.message("quickfix.renpy.define.variable.name", name)

    override fun getFamilyName(): String =
        MessageBundle.message("quickfix.renpy.define.variable.family")

    override fun applyFix(project: Project, descriptor: ProblemDescriptor) {
        val file = descriptor.psiElement.containingFile as? RenPyFile ?: return
        val document = PsiDocumentManager.getInstance(project).getDocument(file) ?: return

        val definitionText = "default $name = False\n"
        RenPyDefineCharacterQuickFix.insertDefinition(file, document, definitionText)
        PsiDocumentManager.getInstance(project).commitDocument(document)
    }
}
