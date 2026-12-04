package io.mayasoft.renpy

import com.intellij.openapi.util.IconLoader
import javax.swing.Icon

object RenPyIcons {
    @JvmField
    val FILE: Icon = IconLoader.getIcon("/icons/renpy.svg", RenPyIcons::class.java)

    @JvmField
    val PROJECT: Icon = IconLoader.getIcon("/icons/renpy.svg", RenPyIcons::class.java)

    @JvmField
    val PYTHON: Icon = IconLoader.getIcon("/icons/python.svg", RenPyIcons::class.java)
}
