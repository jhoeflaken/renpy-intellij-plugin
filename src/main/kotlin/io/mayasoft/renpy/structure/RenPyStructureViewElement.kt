package io.mayasoft.renpy.structure

import com.intellij.icons.AllIcons
import com.intellij.ide.projectView.PresentationData
import com.intellij.ide.structureView.StructureViewTreeElement
import com.intellij.ide.util.treeView.smartTree.TreeElement
import com.intellij.navigation.ItemPresentation
import com.intellij.psi.NavigatablePsiElement
import io.mayasoft.renpy.RenPyIcons
import io.mayasoft.renpy.language.RenPyFile
import io.mayasoft.renpy.psi.*

class RenPyStructureViewElement(private val element: NavigatablePsiElement) : StructureViewTreeElement {

    override fun getValue(): Any = element

    override fun navigate(requestFocus: Boolean) {
        element.navigate(requestFocus)
    }

    override fun canNavigate(): Boolean = element.canNavigate()

    override fun canNavigateToSource(): Boolean = element.canNavigateToSource()

    override fun getPresentation(): ItemPresentation {
        return when (element) {
            is RenPyFile -> PresentationData(element.name, null, RenPyIcons.FILE, null)
            is RenPyLabelStatement -> {
                val name = element.labelDeclaration?.text ?: "label"
                PresentationData(name, "label", AllIcons.Nodes.Method, null)
            }
            is RenPyScreenStatement -> {
                val name = element.screenDeclaration?.text ?: "screen"
                PresentationData(name, "screen", AllIcons.Nodes.Artifact, null)
            }
            is RenPyTransformStatement -> {
                val name = element.transformDeclaration?.text ?: "transform"
                PresentationData(name, "transform", AllIcons.Nodes.Function, null)
            }
            is RenPyImageStatement -> {
                val name = element.imageDeclaration?.text ?: "image"
                PresentationData(name, "image", AllIcons.Nodes.Artifact, null)
            }
            is RenPyDefineStatement -> {
                val name = element.storeDeclaration?.text ?: "define"
                val isChar = element.storeValue?.text?.contains("Character") == true
                val type = if (isChar) "character" else "define"
                val icon = if (isChar) AllIcons.Nodes.Class else AllIcons.Nodes.Variable
                PresentationData(name, type, icon, null)
            }
            is RenPyDefaultStatement -> {
                val name = element.storeDeclaration?.text ?: "default"
                PresentationData(name, "default", AllIcons.Nodes.Variable, null)
            }
            is RenPyTranslateStatement -> {
                val lang = element.translateLanguage?.text ?: "translate"
                val target = element.translateTarget?.text ?: ""
                PresentationData("$lang $target".trim(), "translate", AllIcons.Nodes.Tag, null)
            }
            else -> PresentationData(element.text.take(30), null, null, null)
        }
    }

    override fun getChildren(): Array<TreeElement> {
        if (element !is RenPyFile) return TreeElement.EMPTY_ARRAY

        val children = mutableListOf<TreeElement>()
        for (child in element.children) {
            if (child is RenPyLabelStatement ||
                child is RenPyScreenStatement ||
                child is RenPyTransformStatement ||
                child is RenPyImageStatement ||
                child is RenPyDefineStatement ||
                child is RenPyDefaultStatement ||
                child is RenPyTranslateStatement
            ) {
                if (child is NavigatablePsiElement) {
                    children.add(RenPyStructureViewElement(child))
                }
            }
        }
        return children.toTypedArray()
    }
}
