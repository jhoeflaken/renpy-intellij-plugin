package io.mayasoft.renpy.language

import com.intellij.lang.Language

/**
 * Main IntelliJ language definition for Ren'Py.
 *
 * IntelliJ uses this object to associate token types, PSI elements,
 * parsers and language-specific editor functionality with Ren'Py.
 */
object RenPyLanguage : Language("RenPy") {
    private fun readResolve(): Any = RenPyLanguage
}