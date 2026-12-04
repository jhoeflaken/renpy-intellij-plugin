package io.mayasoft.renpy.refactoring

import com.intellij.lang.cacheBuilder.DefaultWordsScanner
import com.intellij.lang.cacheBuilder.WordsScanner
import com.intellij.lang.findUsages.FindUsagesProvider
import com.intellij.psi.PsiElement
import com.intellij.psi.PsiNamedElement
import com.intellij.psi.tree.TokenSet
import io.mayasoft.renpy.i18n.MessageBundle
import io.mayasoft.renpy.lexer.RenPyParserLexer
import io.mayasoft.renpy.lexer.RenPyTypes
import io.mayasoft.renpy.psi.*

class RenPyFindUsagesProvider : FindUsagesProvider {
    override fun getWordsScanner(): WordsScanner {
        return DefaultWordsScanner(
            RenPyParserLexer(),
            TokenSet.create(RenPyTypes.IDENTIFIER),
            TokenSet.create(RenPyTypes.COMMENT),
            TokenSet.create(RenPyTypes.STRING)
        )
    }

    override fun canFindUsagesFor(psiElement: PsiElement): Boolean {
        return psiElement is RenPyLabelDeclaration ||
                psiElement is RenPyLabelStatement ||
                psiElement is RenPyStoreDeclaration ||
                psiElement is RenPyScreenDeclaration ||
                psiElement is RenPyScreenStatement ||
                psiElement is RenPyTransformDeclaration ||
                psiElement is RenPyTransformStatement
    }

    override fun getHelpId(psiElement: PsiElement): String? = null

    override fun getType(element: PsiElement): String {
        return when (element) {
            is RenPyLabelDeclaration, is RenPyLabelStatement -> MessageBundle.message("findusages.renpy.type.label")
            is RenPyStoreDeclaration -> MessageBundle.message("findusages.renpy.type.store")
            is RenPyScreenDeclaration, is RenPyScreenStatement -> MessageBundle.message("findusages.renpy.type.screen")
            is RenPyTransformDeclaration, is RenPyTransformStatement -> MessageBundle.message("findusages.renpy.type.transform")
            else -> ""
        }
    }

    override fun getDescriptiveName(element: PsiElement): String {
        return (element as? PsiNamedElement)?.name ?: element.text
    }

    override fun getNodeText(element: PsiElement, useFullName: Boolean): String {
        return (element as? PsiNamedElement)?.name ?: element.text
    }
}
