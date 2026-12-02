package io.mayasoft.renpy.colors

import com.intellij.openapi.command.WriteCommandAction
import com.intellij.openapi.editor.ElementColorProvider
import com.intellij.psi.PsiElement
import io.mayasoft.renpy.language.RenPyElementFactory
import io.mayasoft.renpy.language.RenPyLanguage
import java.awt.Color

/**
 * Provides in-editor color badges and integrates with JetBrains native Color Picker dialog
 * for Ren'Py script color literals (e.g. `color="#c8ffc8"`, `gui.accent_color = "#4bc"`).
 */
class RenPyColorLineMarkerProvider : ElementColorProvider {

    override fun getColorFrom(element: PsiElement): Color? {
        if (!element.isValid) {
            return null
        }
        // Only handle Ren'Py language elements and leaf tokens to prevent duplicate gutter icons
        // from parent composite AST nodes or injected Python fragments.
        if (element.language != RenPyLanguage || element.firstChild != null) {
            return null
        }
        val text = element.text
        if (text.length < 5 || (!text.startsWith("\"#") && !text.startsWith("'#"))) {
            return null
        }
        return RenPyColorUtil.parseColor(text)
    }

    override fun setColorTo(element: PsiElement, color: Color) {
        if (!element.isValid) {
            return
        }
        val newText = RenPyColorUtil.formatColorHex(color, element.text)
        val project = element.project
        val document = try {
            if (element.isValid) element.containingFile?.viewProvider?.document else null
        } catch (_: Exception) {
            null
        }

        WriteCommandAction.runWriteCommandAction(project, "Change Ren'Py Color", null, {
            if (!element.isValid) {
                return@runWriteCommandAction
            }
            if (document != null) {
                val range = element.textRange
                document.replaceString(range.startOffset, range.endOffset, newText)
            } else {
                val newElement = RenPyElementFactory.createStringLiteral(project, newText)
                element.replace(newElement)
            }
        })
    }
}
