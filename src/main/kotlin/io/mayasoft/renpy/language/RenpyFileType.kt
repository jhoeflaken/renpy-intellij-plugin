package io.mayasoft.renpy.language

import com.intellij.openapi.fileTypes.LanguageFileType
import io.mayasoft.renpy.RenPyIcons
import javax.swing.Icon

object RenpyFileType : LanguageFileType(RenPyLanguage) {
    override fun getName(): String = "RenPy File"

    override fun getDescription(): String = "Ren'Py script"

    override fun getDefaultExtension(): String = "rpy"

    override fun getIcon(): Icon = RenPyIcons.FILE
}
