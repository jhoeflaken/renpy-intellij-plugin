package io.mayasoft.renpy.language

import com.intellij.lang.BracePair
import com.intellij.lang.PairedBraceMatcher
import com.intellij.psi.PsiFile
import com.intellij.psi.tree.IElementType
import io.mayasoft.renpy.lexer.RenPyTypes

class RenPyBraceMatcher : PairedBraceMatcher {
    override fun getPairs(): Array<BracePair> = PAIRS

    override fun isPairedBracesAllowedBeforeType(lbraceType: IElementType, contextType: IElementType?): Boolean = true

    override fun getCodeConstructStart(file: PsiFile?, openingBraceOffset: Int): Int = openingBraceOffset

    companion object {
        private val PAIRS = arrayOf(
            BracePair(RenPyTypes.LPAREN, RenPyTypes.RPAREN, false),
            BracePair(RenPyTypes.LBRACKET, RenPyTypes.RBRACKET, false),
            BracePair(RenPyTypes.LBRACE, RenPyTypes.RBRACE, false)
        )
    }
}
