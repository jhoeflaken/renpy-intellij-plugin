package io.mayasoft.renpy.lexer.model

import com.intellij.psi.tree.IElementType

/**
 * Represents one token in the Ren'Py source code.
 *
 * Offsets refer directly to the original source buffer.
 *
 * The end offset is exclusive:
 *
 *     source.substring(startOffset, endOffset)
 *
 * returns the source text represented by this token.
 *
 * Structural tokens such as INDENT and DEDENT can have
 * zero-length ranges because they are virtual tokens.
 */
data class RenPyToken(
    val type: IElementType,
    val startOffset: Int,
    val endOffset: Int
) {

    init {
        require(startOffset >= 0) {
            "Token start offset cannot be negative"
        }

        require(endOffset >= startOffset) {
            "Token end offset cannot be before start offset"
        }
    }

    /**
     * Returns the length of the source range represented by this token.
     */
    val length: Int
        get() = endOffset - startOffset

    /**
     * Indicates whether this token represents actual source characters.
     */
    val isVirtual: Boolean
        get() = startOffset == endOffset
}