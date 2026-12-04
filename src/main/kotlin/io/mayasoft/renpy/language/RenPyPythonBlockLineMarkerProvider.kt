package io.mayasoft.renpy.language

import com.intellij.codeInsight.daemon.LineMarkerInfo
import com.intellij.codeInsight.daemon.LineMarkerProvider
import com.intellij.openapi.editor.markup.GutterIconRenderer
import com.intellij.psi.PsiElement
import io.mayasoft.renpy.RenPyIcons
import io.mayasoft.renpy.lexer.RenPyTypes
import io.mayasoft.renpy.psi.RenPyPythonStatement

/**
 * Renders a Python badge in the gutter for Ren'Py `python:` / `init python:` blocks
 * without altering editor background colors.
 */
class RenPyPythonBlockLineMarkerProvider : LineMarkerProvider {

    override fun getLineMarkerInfo(element: PsiElement): LineMarkerInfo<*>? {
        if (element.firstChild != null) return null
        if (element.text != "python") return null
        val stmt = element.parent as? RenPyPythonStatement
            ?: element.parent?.parent as? RenPyPythonStatement
            ?: return null

        // Only place marker on the python keyword itself
        val firstLeaf = getFirstLeaf(stmt)
        if (element != firstLeaf && element.node.elementType.toString() != "PYTHON" && element.text != "python") return null

        return LineMarkerInfo(
            element,
            element.textRange,
            RenPyIcons.PYTHON,
            { "Ren'Py Python Block" },
            null,
            GutterIconRenderer.Alignment.LEFT,
            { "Ren'Py Python Block" }
        )
    }

    private fun getFirstLeaf(element: PsiElement): PsiElement {
        var curr = element
        while (curr.firstChild != null) {
            curr = curr.firstChild
        }
        return curr
    }
}
