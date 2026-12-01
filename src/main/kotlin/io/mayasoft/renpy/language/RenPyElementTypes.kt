package io.mayasoft.renpy.language

import com.intellij.psi.tree.IElementType

class RenPyElementType(name: String) : IElementType(name, RenPyLanguage)

class RenPyTokenType(name: String) : IElementType(name, RenPyLanguage)
