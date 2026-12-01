package io.mayasoft.renpy.refactoring

import com.intellij.lang.refactoring.RefactoringSupportProvider
import com.intellij.psi.PsiElement
import io.mayasoft.renpy.psi.RenPyLabelDeclaration
import io.mayasoft.renpy.psi.RenPyScreenDeclaration
import io.mayasoft.renpy.psi.RenPyStoreDeclaration
import io.mayasoft.renpy.psi.RenPyTransformDeclaration

class RenPyRefactoringSupportProvider : RefactoringSupportProvider() {
    override fun isMemberInplaceRenameAvailable(element: PsiElement, context: PsiElement?): Boolean {
        return element is RenPyLabelDeclaration ||
                element is RenPyStoreDeclaration ||
                element is RenPyScreenDeclaration ||
                element is RenPyTransformDeclaration
    }

    override fun isInplaceRenameAvailable(element: PsiElement, context: PsiElement?): Boolean {
        return isMemberInplaceRenameAvailable(element, context)
    }
}
