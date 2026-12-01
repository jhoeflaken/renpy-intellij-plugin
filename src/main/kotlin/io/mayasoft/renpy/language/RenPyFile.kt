package io.mayasoft.renpy.language

import com.intellij.extapi.psi.PsiFileBase
import com.intellij.psi.FileViewProvider

class RenPyFile(viewProvider: FileViewProvider) : PsiFileBase(viewProvider, RenPyLanguage) {
    override fun getFileType() = RenpyFileType
}
