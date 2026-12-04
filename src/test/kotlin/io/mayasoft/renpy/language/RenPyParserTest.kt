package io.mayasoft.renpy.language

import com.intellij.psi.PsiErrorElement
import com.intellij.psi.util.PsiTreeUtil
import com.intellij.psi.impl.DebugUtil
import com.intellij.lang.PsiBuilderFactory
import com.intellij.openapi.command.WriteCommandAction
import com.intellij.psi.PsiDocumentManager
import io.mayasoft.renpy.parser.RenPyParser
import io.mayasoft.renpy.psi.RenPyPsiTypes
import com.intellij.testFramework.fixtures.BasePlatformTestCase
import io.mayasoft.renpy.psi.RenPyIfStatement
import io.mayasoft.renpy.psi.RenPyLabelStatement
import io.mayasoft.renpy.psi.RenPyReturnStatement
import io.mayasoft.renpy.psi.RenPySayStatement
import io.mayasoft.renpy.psi.RenPyMenuStatement
import io.mayasoft.renpy.psi.RenPyMenuChoice
import io.mayasoft.renpy.psi.RenPyJumpStatement
import io.mayasoft.renpy.psi.RenPyCallStatement
import io.mayasoft.renpy.psi.RenPyLabelReference
import io.mayasoft.renpy.psi.RenPyLabelDeclaration
import io.mayasoft.renpy.lexer.RenPyParserLexer

class RenPyParserTest : BasePlatformTestCase() {
    fun testParserLexerContainsIndent() {
        val source = "label start:\n    if ready:\n        return\n"
        val lexer = RenPyParserLexer()
        lexer.start(source)
        val tokens = mutableListOf<String>()
        while (lexer.tokenType != null) {
            tokens += "${lexer.tokenType}@${lexer.tokenStart}:${lexer.tokenEnd}"
            lexer.advance()
        }
        assertTrue(tokens.toString(), tokens.any { it.startsWith("INDENT@") })
        val definition = RenPyParserDefinition()
        val builder = PsiBuilderFactory.getInstance().createBuilder(definition, RenPyParserLexer(), source)
        val tree = RenPyParser().parse(definition.fileNodeType, builder)
        assertEquals(1, tree.getChildren(null).count { it.elementType == RenPyPsiTypes.LABEL_STATEMENT })
    }
    fun testNestedStatementsAndMultipleDedents() {
        val source = "label start:\n    if ready:\n        if again:\n            alex \"Hello\"\nlabel end:\n    return"
        val file = myFixture.configureByText("script.rpy", source)

        assertInstanceOf(file, RenPyFile::class.java)
        assertEquals(source, file.text)
        assertTrue(DebugUtil.psiToString(file, false), PsiTreeUtil.findChildrenOfType(file, PsiErrorElement::class.java).isEmpty())
        val labels = PsiTreeUtil.findChildrenOfType(file, RenPyLabelStatement::class.java)
        assertSize(2, labels)
        assertEquals(2, PsiTreeUtil.findChildrenOfType(file, RenPyIfStatement::class.java).size)
        assertEquals(1, PsiTreeUtil.findChildrenOfType(file, RenPySayStatement::class.java).size)
        assertEquals(1, PsiTreeUtil.findChildrenOfType(file, RenPyReturnStatement::class.java).size)
        assertEquals(source.indexOf("label end:"), labels.last().textRange.startOffset)
    }

    fun testIncompleteStatementPreservesFollowingLabel() {
        val source = "label start:\n    if :\n        \"Hello\"\nlabel end:\n    return\n"
        val file = myFixture.configureByText("script.rpy", source)

        assertEquals(source, file.text)
        assertNotEmpty(PsiTreeUtil.findChildrenOfType(file, PsiErrorElement::class.java))
        val labels = PsiTreeUtil.findChildrenOfType(file, RenPyLabelStatement::class.java)
        assertSize(2, labels)
        assertEquals(source.indexOf("label end:"), labels.last().textRange.startOffset)
    }

    fun testMultilineDialogueAndComments() {
        val source = "label start:\n    # comment\n    `first\n# second`\n    return\n"
        val file = myFixture.configureByText("script.rpy", source)

        assertEquals(source, file.text)
        assertEmpty(PsiTreeUtil.findChildrenOfType(file, PsiErrorElement::class.java))
        assertEquals(1, PsiTreeUtil.findChildrenOfType(file, RenPySayStatement::class.java).size)
    }

    fun testElifAndWhileKeywordsAsSpeakersStillParse() {
        val file = myFixture.configureByText("script.rpy", "label start:\n    elif \"Hello\"\n    while \"Hello\"\n    return\n")
        assertEmpty(PsiTreeUtil.findChildrenOfType(file, PsiErrorElement::class.java))
        assertEquals(2, PsiTreeUtil.findChildrenOfType(file, RenPySayStatement::class.java).size)
    }

    fun testTripleQuotedStringsDoNotConsumeFollowingStatements() {
        val source = "label start:\n    \"\"\"first \\\" quote\nsecond\"\"\"\n    '''third\nfourth'''\n    `ordinary dialogue`\n    return\nlabel end:\n    return\n"
        val file = myFixture.configureByText("script.rpy", source)
        assertEquals(source, file.text)
        assertTrue(DebugUtil.psiToString(file, false), PsiTreeUtil.findChildrenOfType(file, PsiErrorElement::class.java).isEmpty())
        assertEquals(3, PsiTreeUtil.findChildrenOfType(file, RenPySayStatement::class.java).size)
        assertEquals(2, PsiTreeUtil.findChildrenOfType(file, RenPyLabelStatement::class.java).size)
    }

    fun testMenuChoicesAndControlFlow() {
        val source = """
            label start:
                menu routes(screen="choice"):
                    "Where?"
                    "Left" if unlocked:
                        jump .left
                    "Right" (2, cost=price):
                        menu:
                            "Continue":
                                call chapter.right(42) from after_right
                call expression target pass (1)
                call screen inventory(item=1)
                jump expression next_label
            label end:
                return
        """.trimIndent()
        val file = myFixture.configureByText("script.rpy", source)
        assertEquals(source, file.text)
        assertTrue(DebugUtil.psiToString(file, false), PsiTreeUtil.findChildrenOfType(file, PsiErrorElement::class.java).isEmpty())
        assertEquals(2, PsiTreeUtil.findChildrenOfType(file, RenPyMenuStatement::class.java).size)
        assertEquals(3, PsiTreeUtil.findChildrenOfType(file, RenPyMenuChoice::class.java).size)
        assertEquals(2, PsiTreeUtil.findChildrenOfType(file, RenPyJumpStatement::class.java).size)
        assertEquals(3, PsiTreeUtil.findChildrenOfType(file, RenPyCallStatement::class.java).size)
        assertEquals(listOf(".left", "chapter.right"), PsiTreeUtil.findChildrenOfType(file, RenPyLabelReference::class.java).map { it.text })
        assertEquals(2, PsiTreeUtil.findChildrenOfType(file, RenPyLabelStatement::class.java).size)
    }

    fun testIncompleteControlFlowPreservesFollowingStatements() {
        val source = """
            label start:
                jump
                call
                jump expression
                call expression
                menu:
                    "Broken" if :
                        return
                    "Next":
                        jump ending
                return
            label ending:
                return
        """.trimIndent()
        val file = myFixture.configureByText("script.rpy", source)
        assertEquals(source, file.text)
        assertNotEmpty(PsiTreeUtil.findChildrenOfType(file, PsiErrorElement::class.java))
        assertEquals(2, PsiTreeUtil.findChildrenOfType(file, RenPyLabelStatement::class.java).size)
        assertEquals(1, PsiTreeUtil.findChildrenOfType(file, RenPyMenuStatement::class.java).size)
        assertTrue(DebugUtil.psiToString(file, false), PsiTreeUtil.findChildrenOfType(file, RenPyMenuChoice::class.java).any { it.text.startsWith("\"Next\"") })
        assertTrue(DebugUtil.psiToString(file, false), PsiTreeUtil.findChildrenOfType(file, RenPyJumpStatement::class.java).any { it.text.startsWith("jump ending") })
    }

    fun testIncompleteDynamicTargetsReportErrors() {
        for (statement in listOf("jump expression", "call expression", "call screen")) {
            val source = "label start:\n    $statement\n    return\nlabel end:\n    return\n"
            val file = myFixture.configureByText("script.rpy", source)
            assertTrue(statement, PsiTreeUtil.findChildrenOfType(file, PsiErrorElement::class.java).isNotEmpty())
            assertEquals(statement, 2, PsiTreeUtil.findChildrenOfType(file, RenPyLabelStatement::class.java).size)
        }
    }

    fun testLocalLabelsAndKeywordNamesRemainValid() {
        val source = """
            label expression:
                jump .menu
            label .menu:
                call jump
            label jump:
            label chapter.call:
                call expression target
                return
        """.trimIndent()
        val file = myFixture.configureByText("script.rpy", source)
        assertTrue(DebugUtil.psiToString(file, false), PsiTreeUtil.findChildrenOfType(file, PsiErrorElement::class.java).isEmpty())
        assertEquals(
            listOf("expression", ".menu", "jump", "chapter.call"),
            PsiTreeUtil.findChildrenOfType(file, RenPyLabelDeclaration::class.java).map { it.text }
        )
        assertEquals(listOf(".menu", "jump"), PsiTreeUtil.findChildrenOfType(file, RenPyLabelReference::class.java).map { it.text })
    }

    fun testMenuReparsesAfterEditingChoiceAndTarget() {
        val source = "label start:\n    menu:\n        \"Option\":\n            jump ending\nlabel ending:\n    return\n"
        val file = myFixture.configureByText("script.rpy", source)
        val document = myFixture.editor.document
        WriteCommandAction.runWriteCommandAction(project) {
            val start = document.text.indexOf("jump ending")
            document.replaceString(start, start + "jump ending".length, "call ending(1)")
            PsiDocumentManager.getInstance(project).commitDocument(document)
        }
        assertEmpty(PsiTreeUtil.findChildrenOfType(file, PsiErrorElement::class.java))
        assertEquals(1, PsiTreeUtil.findChildrenOfType(file, RenPyMenuChoice::class.java).size)
        assertEquals(1, PsiTreeUtil.findChildrenOfType(file, RenPyCallStatement::class.java).size)
        assertEquals(listOf("ending"), PsiTreeUtil.findChildrenOfType(file, RenPyLabelReference::class.java).map { it.text })
        assertEmpty(PsiTreeUtil.findChildrenOfType(file, RenPyJumpStatement::class.java))
    }

    fun testInvalidIndentationAndContinuationAreHighlighted() {
        myFixture.configureByText("script.rpy", "label start:\n\t\$ value = 1 + \\ \n    2\n    return\n")

        val messages = myFixture.doHighlighting().mapNotNull { it.description }
        assertTrue(messages.toString(), messages.any { it.contains("Tab in indentation") })
        assertTrue(messages.toString(), messages.any { it.contains("Unexpected character after line continuation") })
    }

    fun testUnterminatedStringIsHighlighted() {
        myFixture.configureByText("script.rpy", "label start:\n    \"unfinished")

        val messages = myFixture.doHighlighting().mapNotNull { it.description }
        assertTrue(messages.toString(), messages.any { it.contains("Unterminated string") })
    }

    fun testPsiReparsesAfterEditing() {
        val file = myFixture.configureByText("script.rpy", "label start:\n    return\n")
        val document = myFixture.editor.document
        WriteCommandAction.runWriteCommandAction(project) {
            val start = document.text.indexOf("return")
            document.replaceString(start, start + "return".length, "\"Hello\"")
            PsiDocumentManager.getInstance(project).commitDocument(document)
        }

        assertEquals(1, PsiTreeUtil.findChildrenOfType(file, RenPySayStatement::class.java).size)
        assertEmpty(PsiTreeUtil.findChildrenOfType(file, PsiErrorElement::class.java))
    }

    fun testMinimalProjectDoesNotReportUnsupportedStatementsAsErrors() {
        for (name in listOf("script.rpy", "introduction.rpy")) {
            val source = checkNotNull(javaClass.getResource("/projects/minimal/game/$name")).readText()
            val file = myFixture.configureByText(name, source)
            assertTrue(
                DebugUtil.psiToString(file, false),
                PsiTreeUtil.findChildrenOfType(file, PsiErrorElement::class.java).isEmpty()
            )
        }

    }

    fun testParserLexerRecognizesLabelAfterBom() {
        val lexer = RenPyParserLexer()
        lexer.start("\uFEFFlabel start:\n    return")
        lexer.advance()

        assertEquals(1, lexer.tokenStart)
        assertSame(RenPyPsiTypes.LABEL, lexer.tokenType)
    }

    fun testStyleStatementAndProperties() {
        val source = """
            style default:
                properties gui.text_properties()
            style my_button is default:
                color "#ffffff"
                xalign 0.5
        """.trimIndent()
        val file = myFixture.configureByText("screens.rpy", source)
        assertEmpty(PsiTreeUtil.findChildrenOfType(file, PsiErrorElement::class.java))
    }

    fun testScreenWithStyleProperties() {
        val source = """
            screen say(who, what):
                window:
                    id "window"
                    if who is not None:
                        window:
                            id "namebox"
                            style "namebox"
                            text who id "who"
                    text what id "what"
        """.trimIndent()
        val file = myFixture.configureByText("screens.rpy", source)
        val errors = PsiTreeUtil.findChildrenOfType(file, PsiErrorElement::class.java)
        if (errors.isNotEmpty()) {
            println("Errors: " + errors.map { "${it.errorDescription} at '${it.text}' (offset ${it.textOffset})" })
            println("PSI:\n" + DebugUtil.psiToString(file, true))
        }
        assertEmpty(errors)
    }

    fun testScreenWithLabelDisplayables() {
        val source = """
            screen game_menu(title, scroll=None):
                vbox:
                    label title
                    label "[config.name!t]"
                    label _("Enter")
                    label _("Left Click")
                    label "Static Title"
        """.trimIndent()
        val file = myFixture.configureByText("screens.rpy", source)
        val errors = PsiTreeUtil.findChildrenOfType(file, PsiErrorElement::class.java)
        if (errors.isNotEmpty()) {
            println("Errors: " + errors.map { "${it.errorDescription} at '${it.text}' (offset ${it.textOffset})" })
            println("PSI:\n" + DebugUtil.psiToString(file, true))
        }
        assertEmpty(errors)
    }

    fun testCompleteScreensFileParsesWithoutErrors() {
        val screensFile = java.io.File("demo/game/screens.rpy")
        if (screensFile.exists()) {
            val source = screensFile.readText()
            val file = myFixture.configureByText("screens.rpy", source)
            val errors = PsiTreeUtil.findChildrenOfType(file, PsiErrorElement::class.java)
            if (errors.isNotEmpty()) {
                println("Found ${errors.size} errors in demo/game/screens.rpy:")
                errors.take(10).forEach {
                    println("  - ${it.errorDescription} at '${it.text}' (line ${myFixture.editor.document.getLineNumber(it.textOffset) + 1})")
                }
            }
            assertEmpty(errors)
        }
    }
}
