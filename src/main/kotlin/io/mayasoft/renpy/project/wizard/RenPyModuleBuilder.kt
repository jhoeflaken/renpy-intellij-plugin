package io.mayasoft.renpy.project.wizard

import com.intellij.ide.util.projectWizard.ModuleBuilder
import com.intellij.openapi.module.ModuleType
import com.intellij.openapi.roots.ModifiableRootModel
import io.mayasoft.renpy.RenPyIcons
import javax.swing.Icon

class RenPyModuleBuilder : ModuleBuilder() {
    val settings = RenPyProjectSettings()

    override fun getModuleType(): ModuleType<*> = ModuleType.EMPTY

    override fun getNodeIcon(): Icon = RenPyIcons.PROJECT

    override fun getPresentableName(): String = "Ren'Py Visual Novel"

    override fun getDescription(): String = "Create a new Ren'Py Visual Novel project with standard directory structure and boilerplate scripts."

    override fun setupRootModel(modifiableRootModel: ModifiableRootModel) {
        val contentEntry = doAddContentEntry(modifiableRootModel) ?: return
        val rootPath = contentEntry.file ?: return
        RenPyProjectScaffolder.generateProjectStructure(rootPath, settings)
    }
}
