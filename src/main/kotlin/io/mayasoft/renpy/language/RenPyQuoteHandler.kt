package io.mayasoft.renpy.language

import com.intellij.codeInsight.editorActions.SimpleTokenSetQuoteHandler
import io.mayasoft.renpy.lexer.RenPyTypes

class RenPyQuoteHandler : SimpleTokenSetQuoteHandler(RenPyTypes.STRING)
