package io.mayasoft.renpy.language

import com.intellij.lexer.Lexer
import com.intellij.openapi.command.WriteCommandAction
import com.intellij.openapi.editor.ex.EditorEx
import com.intellij.psi.tree.IElementType
import com.intellij.testFramework.fixtures.BasePlatformTestCase
import io.mayasoft.renpy.lexer.RenPyTypes

class RenPySyntaxHighlighterTest : BasePlatformTestCase() {
    fun testStringFormsAndHighlightColors() {
        val highlighter = RenPySyntaxHighlighter()
        for (quote in listOf("\"", "'", "`", "\"\"\"", "'''", "```")) {
            val source = "label labeler:\n    r${quote}text # not a comment\ncontinued${quote} # comment\n    return"
            val tokens = lex(highlighter.highlightingLexer, source)
            fun typeAt(text: String): IElementType {
                val offset = source.indexOf(text)
                return tokens.first { it.start <= offset && offset < it.end }.type
            }
            assertSame(RenPyTypes.LABEL, typeAt("label "))
            assertSame(RenPyTypes.IDENTIFIER, typeAt("labeler"))
            assertSame(RenPyTypes.STRING, typeAt("# not"))
            assertSame(RenPyTypes.COMMENT, typeAt("# comment"))
            assertSame(RenPyTypes.RETURN, typeAt("return"))
        }
        assertEquals(listOf(RenPySyntaxHighlighter.KEYWORD), highlighter.getTokenHighlights(RenPyTypes.LABEL).toList())
        assertEquals(listOf(RenPySyntaxHighlighter.STRING), highlighter.getTokenHighlights(RenPyTypes.STRING).toList())
        assertEquals(listOf(RenPySyntaxHighlighter.COMMENT), highlighter.getTokenHighlights(RenPyTypes.COMMENT).toList())
        for (type in listOf(RenPyTypes.MENU, RenPyTypes.JUMP, RenPyTypes.CALL,
            RenPyTypes.SCENE, RenPyTypes.SHOW, RenPyTypes.HIDE, RenPyTypes.WITH,
            RenPyTypes.IMAGE, RenPyTypes.PLAY, RenPyTypes.STOP, RenPyTypes.QUEUE, RenPyTypes.VOICE,
            RenPyTypes.SCREEN, RenPyTypes.TRANSFORM,
            RenPyTypes.TRANSLATE, RenPyTypes.STRINGS, RenPyTypes.STYLE, RenPyTypes.OLD, RenPyTypes.NEW)) {
            assertEquals(listOf(RenPySyntaxHighlighter.KEYWORD), highlighter.getTokenHighlights(type).toList())
        }
        val controlFlow = lex(highlighter.highlightingLexer, "menu jump call menu_item scene show hide with image play stop queue voice screen transform translate strings style old new")
            .filter { it.type != RenPyTypes.WHITE_SPACE }
        assertEquals(
            listOf(
                RenPyTypes.MENU, RenPyTypes.JUMP, RenPyTypes.CALL, RenPyTypes.IDENTIFIER,
                RenPyTypes.SCENE, RenPyTypes.SHOW, RenPyTypes.HIDE, RenPyTypes.WITH,
                RenPyTypes.IMAGE, RenPyTypes.PLAY, RenPyTypes.STOP, RenPyTypes.QUEUE, RenPyTypes.VOICE,
                RenPyTypes.SCREEN, RenPyTypes.TRANSFORM,
                RenPyTypes.TRANSLATE, RenPyTypes.STRINGS, RenPyTypes.STYLE, RenPyTypes.OLD, RenPyTypes.NEW
            ),
            controlFlow.map { it.type }
        )
        assertEmpty(highlighter.getTokenHighlights(RenPyTypes.BAD_CHARACTER).toList())
    }

    fun testRestartAtEveryTokenBoundary() {
        val source = "\uFEFFlabel start:\r\n    # comment\r\n    r\"\"\"first \"quote\"\n# still string\"\"\"\n" +
            "    'escaped \\' quote'\n    `unfinished\\"
        val lexer = RenPySyntaxHighlighter().highlightingLexer
        val tokens = lex(lexer, source)
        assertEquals(source.length, tokens.last().end)
        assertEquals(0, tokens.first().start)
        assertTrue(tokens.zipWithNext().all { (left, right) -> left.end == right.start })
        assertSame(RenPyTypes.COMMENT, tokens.first { it.start == source.indexOf("# comment") }.type)
        assertSame(RenPyTypes.STRING, tokens.first { it.start <= source.indexOf("# still") && it.end > source.indexOf("# still") }.type)
        for ((index, token) in tokens.withIndex()) {
            lexer.start(source, token.start, source.length, token.state)
            assertEquals(tokens.drop(index), remaining(lexer))
        }
    }

    fun testEditorHighlightingAfterMultilineStringEdits() {
        myFixture.configureByText("script.rpy", "label start:\n    \"\"\"first\n# inside\"\"\"\n    return\n")
        val editor = myFixture.editor as EditorEx
        fun replace(old: String, replacement: String) {
            WriteCommandAction.runWriteCommandAction(project) {
                val start = editor.document.text.indexOf(old)
                assertTrue(start >= 0)
                editor.document.replaceString(start, start + old.length, replacement)
            }
            checkEditorTokens(editor)
        }
        checkEditorTokens(editor)
        replace("# inside", "# inside \"quoted\"")
        replace("inside \"quoted\"\"\"\"", "inside \"quoted\"")
        replace("return", "return\"\"\"")
        replace("\"\"\"first", "`first")
    }

    fun testEditorHighlightingAfterEditsAtEveryOffset() {
        val source = "label start:\n    \"\"\"a\\\"b\n# text\"\"\"\n    return\n"
        myFixture.configureByText("script.rpy", source)
        val editor = myFixture.editor as EditorEx
        for (offset in 0..source.length) {
            for (insertion in listOf("\"", "\\", "#", "\n")) {
                WriteCommandAction.runWriteCommandAction(project) {
                    editor.document.insertString(offset, insertion)
                }
                checkEditorTokens(editor)
                WriteCommandAction.runWriteCommandAction(project) {
                    editor.document.deleteString(offset, offset + insertion.length)
                }
                checkEditorTokens(editor)
            }
            if (offset < source.length) {
                WriteCommandAction.runWriteCommandAction(project) {
                    editor.document.deleteString(offset, offset + 1)
                }
                checkEditorTokens(editor)
                WriteCommandAction.runWriteCommandAction(project) {
                    editor.document.insertString(offset, source.substring(offset, offset + 1))
                }
                checkEditorTokens(editor)
            }
        }
    }

    private fun checkEditorTokens(editor: EditorEx) {
        val expected = lex(RenPySyntaxHighlighter().highlightingLexer, editor.document.text)
        val iterator = editor.highlighter.createIterator(0)
        val actual = mutableListOf<Triple<Int, Int, IElementType>>()
        while (!iterator.atEnd()) {
            actual += Triple(iterator.start, iterator.end, iterator.tokenType)
            iterator.advance()
        }
        assertEquals(expected.map { Triple(it.start, it.end, it.type) }, actual)
    }

    private fun lex(lexer: Lexer, source: String): List<LexedToken> {
        lexer.start(source)
        return remaining(lexer)
    }

    private fun remaining(lexer: Lexer): List<LexedToken> {
        val result = mutableListOf<LexedToken>()
        while (lexer.tokenType != null) {
            result += LexedToken(lexer.tokenStart, lexer.tokenEnd, lexer.state, lexer.tokenType!!)
            lexer.advance()
        }
        return result
    }

    private data class LexedToken(val start: Int, val end: Int, val state: Int, val type: IElementType)
}
