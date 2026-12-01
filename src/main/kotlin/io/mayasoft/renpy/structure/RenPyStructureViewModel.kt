package io.mayasoft.renpy.structure

import com.intellij.ide.structureView.StructureViewModel
import com.intellij.ide.structureView.StructureViewModelBase
import com.intellij.ide.structureView.StructureViewTreeElement
import com.intellij.openapi.editor.Editor
import io.mayasoft.renpy.language.RenPyFile
import io.mayasoft.renpy.psi.*

class RenPyStructureViewModel(psiFile: RenPyFile, editor: Editor?) :
    StructureViewModelBase(psiFile, editor, RenPyStructureViewElement(psiFile)),
    StructureViewModel.ElementInfoProvider {

    override fun isAlwaysShowsPlus(element: StructureViewTreeElement?): Boolean = false

    override fun isAlwaysLeaf(element: StructureViewTreeElement?): Boolean {
        val value = element?.value
        return value !is RenPyFile
    }

    override fun getSuitableClasses(): Array<Class<*>> {
        return arrayOf(
            RenPyLabelStatement::class.java,
            RenPyScreenStatement::class.java,
            RenPyTransformStatement::class.java,
            RenPyImageStatement::class.java,
            RenPyDefineStatement::class.java,
            RenPyDefaultStatement::class.java,
            RenPyTranslateStatement::class.java
        )
    }
}
