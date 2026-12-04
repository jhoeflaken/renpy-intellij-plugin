package io.mayasoft.renpy.language

import com.intellij.extapi.psi.ASTWrapperPsiElement
import com.intellij.lang.ASTNode
import com.intellij.openapi.util.TextRange
import com.intellij.psi.AbstractElementManipulator
import com.intellij.psi.LiteralTextEscaper
import com.intellij.psi.PsiFileFactory
import com.intellij.psi.PsiLanguageInjectionHost
import com.intellij.psi.util.PsiTreeUtil
import com.intellij.util.IncorrectOperationException
import com.intellij.psi.impl.source.tree.injected.InjectionBackgroundSuppressor
import io.mayasoft.renpy.psi.RenPyIfCondition
import io.mayasoft.renpy.psi.RenPyCallExpression
import io.mayasoft.renpy.psi.RenPyJumpExpression
import io.mayasoft.renpy.psi.RenPyReturnValue
import io.mayasoft.renpy.psi.RenPyPythonArgumentList
import io.mayasoft.renpy.psi.RenPyLabelStatement
import io.mayasoft.renpy.psi.RenPyMenuStatement
import io.mayasoft.renpy.psi.RenPyMenuChoice
import io.mayasoft.renpy.psi.RenPyStoreValue

abstract class RenPyPythonHostMixin(node: ASTNode) : ASTWrapperPsiElement(node), PsiLanguageInjectionHost, InjectionBackgroundSuppressor {
    override fun isValidHost(): Boolean = isValid

    override fun createLiteralTextEscaper(): LiteralTextEscaper<out PsiLanguageInjectionHost> =
        LiteralTextEscaper.createSimple(this, false)

    override fun updateText(text: String): PsiLanguageInjectionHost {
        val source = when (this) {
            is RenPyIfCondition -> "if $text:\n    pass\n"
            is RenPyReturnValue -> "return $text\n"
            is RenPyJumpExpression -> "jump expression $text\n"
            is RenPyCallExpression -> "call expression $text\n"
            is RenPyPythonArgumentList -> argumentListSource(text)
            is RenPyStoreValue -> "value = $text\n"
            else -> text
        }

        val file = PsiFileFactory.getInstance(project).createFileFromText("python-host.rpy", RenpyFileType, source)
        val replacement = PsiTreeUtil.findChildOfType(file, PsiLanguageInjectionHost::class.java)
            ?: throw IncorrectOperationException("The updated Python fragment is not a valid Ren'Py Python host")
        if (replacement.javaClass != javaClass || replacement.text != text) {
            throw IncorrectOperationException("The updated Python fragment cannot be represented by one Ren'Py Python host")
        }
        return replace(replacement) as PsiLanguageInjectionHost
    }
}

private fun RenPyPythonArgumentList.argumentListSource(text: String): String =
    when (parent) {
        is RenPyLabelStatement -> "label target$text:\n    return\n"
        is RenPyMenuStatement -> "menu target$text:\n    \"Choice\":\n        return\n"
        is RenPyMenuChoice -> "\"Choice\"$text:\n    return\n"
        else -> "target = $text\n"
    }

class RenPyPythonHostManipulator : AbstractElementManipulator<RenPyPythonHostMixin>() {
    override fun handleContentChange(
        element: RenPyPythonHostMixin,
        range: TextRange,
        newContent: String
    ): RenPyPythonHostMixin = element.updateText(range.replace(element.text, newContent)) as RenPyPythonHostMixin
}
