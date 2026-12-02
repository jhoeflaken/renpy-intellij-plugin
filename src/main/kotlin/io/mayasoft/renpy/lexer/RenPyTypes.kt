package io.mayasoft.renpy.lexer

import com.intellij.psi.tree.IElementType
import io.mayasoft.renpy.language.RenPyLanguage

/**
 * Defines the token types used by the Ren'Py lexer and parser.
 *
 * Every token produced by the lexer must use one of these types
 * or another explicitly defined IElementType.
 *
 * Grammar-Kit will reference these token types in the BNF grammar.
 */
@Suppress("unused")
object RenPyTypes {

    // --------------------------------------------------
    // Structural tokens
    // --------------------------------------------------

    /**
     * Marks the beginning of an indented block.
     *
     * This is a virtual token and does not represent source characters.
     */
    @JvmField
    val INDENT = token("INDENT")

    /**
     * Marks the end of an indented block.
     *
     * This is a virtual token and does not represent source characters.
     */
    @JvmField
    val DEDENT = token("DEDENT")

    /**
     * Marks the end of a logical statement.
     */
    @JvmField
    val NEWLINE = token("NEWLINE")

    // --------------------------------------------------
    // General lexical tokens
    // --------------------------------------------------

    @JvmField
    val IDENTIFIER = token("IDENTIFIER")

    @JvmField
    val STRING = token("STRING")

    @JvmField
    val NUMBER = token("NUMBER")

    @JvmField
    val COMMENT = token("COMMENT")

    @JvmField
    val WHITE_SPACE = token("WHITE_SPACE")

    @JvmField
    val BAD_CHARACTER = token("BAD_CHARACTER")

    // --------------------------------------------------
    // Ren'Py statement keywords
    // --------------------------------------------------

    @JvmField
    val LABEL = token("LABEL")

    @JvmField
    val IF = token("IF")

    @JvmField
    val ELIF = token("ELIF")

    @JvmField
    val ELSE = token("ELSE")

    @JvmField
    val MENU = token("MENU")

    @JvmField
    val RETURN = token("RETURN")

    @JvmField
    val JUMP = token("JUMP")

    @JvmField
    val CALL = token("CALL")

    @JvmField
    val EXPRESSION = token("EXPRESSION")

    @JvmField
    val FROM = token("FROM")

    @JvmField
    val PASS = token("PASS")

    @JvmField
    val WHILE = token("WHILE")

    @JvmField
    val FOR = token("FOR")

    @JvmField
    val INIT = token("INIT")

    @JvmField
    val PYTHON = token("PYTHON")

    @JvmField
    val DOLLAR = token("DOLLAR")

    @JvmField
    val SCREEN = token("SCREEN")

    @JvmField
    val TRANSFORM = token("TRANSFORM")

    @JvmField
    val DEFINE = token("DEFINE")

    @JvmField
    val DEFAULT = token("DEFAULT")

    @JvmField
    val SCENE = token("SCENE")

    @JvmField
    val SHOW = token("SHOW")

    @JvmField
    val HIDE = token("HIDE")

    @JvmField
    val WITH = token("WITH")

    @JvmField
    val IMAGE = token("IMAGE")

    @JvmField
    val PLAY = token("PLAY")

    @JvmField
    val STOP = token("STOP")

    @JvmField
    val QUEUE = token("QUEUE")

    @JvmField
    val VOICE = token("VOICE")

    @JvmField
    val AT = token("AT")

    @JvmField
    val TRANSLATE = token("TRANSLATE")

    @JvmField
    val STRINGS = token("STRINGS")

    @JvmField
    val STYLE = token("STYLE")

    @JvmField
    val OLD = token("OLD")

    @JvmField
    val NEW = token("NEW")

    // --------------------------------------------------
    // Operators
    // --------------------------------------------------

    @JvmField
    val ASSIGN = token("ASSIGN")

    @JvmField
    val EQUALS = token("EQUALS")

    @JvmField
    val NOT_EQUALS = token("NOT_EQUALS")

    @JvmField
    val LESS_THAN = token("LESS_THAN")

    @JvmField
    val GREATER_THAN = token("GREATER_THAN")

    @JvmField
    val PLUS = token("PLUS")

    @JvmField
    val MINUS = token("MINUS")

    @JvmField
    val MULTIPLY = token("MULTIPLY")

    @JvmField
    val DIVIDE = token("DIVIDE")

    // --------------------------------------------------
    // Delimiters and punctuation
    // --------------------------------------------------

    @JvmField
    val COLON = token("COLON")

    @JvmField
    val DOT = token("DOT")

    @JvmField
    val COMMA = token("COMMA")

    @JvmField
    val LPAREN = token("LPAREN")

    @JvmField
    val RPAREN = token("RPAREN")

    @JvmField
    val LBRACKET = token("LBRACKET")

    @JvmField
    val RBRACKET = token("RBRACKET")

    @JvmField
    val LBRACE = token("LBRACE")

    @JvmField
    val RBRACE = token("RBRACE")

    /**
     * Creates a token type associated with the Ren'Py language.
     */
    private fun token(name: String): IElementType =
        IElementType(name, RenPyLanguage)
}