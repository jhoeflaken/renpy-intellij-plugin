package io.mayasoft.renpy.language

import com.intellij.extapi.psi.ASTWrapperPsiElement
import com.intellij.lang.ASTNode
import com.intellij.psi.PsiElement
import com.intellij.psi.PsiNameIdentifierOwner

abstract class RenPyNamedElementMixin(node: ASTNode) : ASTWrapperPsiElement(node), PsiNameIdentifierOwner {
    override fun getName(): String? = text?.filterNot(Char::isWhitespace)

    override fun setName(name: String): PsiElement {
        val newElement = RenPyElementFactory.createIdentifier(project, name)
        val firstChildNode = node.firstChildNode
        if (firstChildNode != null) {
            node.replaceChild(firstChildNode, newElement.node)
        }
        return this
    }

    override fun getNameIdentifier(): PsiElement? = firstChild ?: this

    override fun getTextOffset(): Int = nameIdentifier?.textOffset ?: super.getTextOffset()
}
