package io.mayasoft.renpy.language

import com.intellij.lang.injection.InjectedLanguageManager
import com.intellij.openapi.command.WriteCommandAction
import com.intellij.psi.PsiDocumentManager
import com.intellij.psi.ElementManipulators
import com.intellij.psi.PsiErrorElement
import com.intellij.psi.PsiFile
import com.intellij.psi.PsiElement
import com.intellij.psi.impl.DebugUtil
import com.intellij.psi.util.PsiTreeUtil
import com.intellij.testFramework.fixtures.BasePlatformTestCase
import com.intellij.util.IncorrectOperationException
import io.mayasoft.renpy.psi.RenPyLabelStatement
import io.mayasoft.renpy.psi.RenPyIfCondition
import io.mayasoft.renpy.psi.RenPyCallExpression
import io.mayasoft.renpy.psi.RenPyJumpExpression
import io.mayasoft.renpy.psi.RenPyPythonLine
import io.mayasoft.renpy.psi.RenPyPythonStatement
import io.mayasoft.renpy.psi.RenPyReturnValue
import io.mayasoft.renpy.psi.RenPyPythonArgumentList
import io.mayasoft.renpy.psi.RenPyStoreValue

class RenPyPythonInjectionTest : BasePlatformTestCase() {
    fun testOneLinePythonIsInjectedWithoutRenPyPrefix() {
        val source = "label start:\n    \$ points = max(1, 2)\n    \"Hello\"\n"
        val file = myFixture.configureByText("script.rpy", source)
        val host = PsiTreeUtil.findChildOfType(file, RenPyPythonLine::class.java)!!
        val injected = injected(host)
        assertEquals("Python", injected.language.id)
        assertEquals("points = max(1, 2)\n", injected.text)
        assertEmpty(PsiTreeUtil.findChildrenOfType(injected, PsiErrorElement::class.java))
        val manager = InjectedLanguageManager.getInstance(project)
        assertEquals(source.indexOf("points"), manager.injectedToHost(injected, 0))
        assertNull(manager.findInjectedElementAt(file, source.indexOf("Hello")))
    }

    fun testNestedPythonBlockPreservesOffsetsAndFollowingLabel() {
        val source = """
            label start:
                python:
                    value = 1
                    if value:
                        result = value + 1
                    print(result)
            label end:
                return
        """.trimIndent()
        val file = myFixture.configureByText("script.rpy", source)
        assertTrue(DebugUtil.psiToString(file, false), PsiTreeUtil.findChildrenOfType(file, PsiErrorElement::class.java).isEmpty())
        val host = PsiTreeUtil.findChildOfType(file, RenPyPythonStatement::class.java)!!
        val injected = injected(host)
        assertEquals("value = 1\nif value:\n    result = value + 1\nprint(result)\n", injected.text)
        assertEmpty(PsiTreeUtil.findChildrenOfType(injected, PsiErrorElement::class.java))
        val manager = InjectedLanguageManager.getInstance(project)
        assertEquals(source.indexOf("result ="), manager.injectedToHost(injected, injected.text.indexOf("result =")))
        assertEquals(2, PsiTreeUtil.findChildrenOfType(file, RenPyLabelStatement::class.java).size)
    }

    fun testMultilineStringKeepsContinuationIndentation() {
        val source = "label start:\n    python:\n        text = \"\"\"first\n  second \" quote\n        third\"\"\"\n        value = 2\n    return\n"
        val file = myFixture.configureByText("script.rpy", source)
        val host = PsiTreeUtil.findChildOfType(file, RenPyPythonStatement::class.java)!!
        val injected = injected(host)
        assertEquals("text = \"\"\"first\n  second \" quote\n        third\"\"\"\nvalue = 2\n", injected.text)
        assertEmpty(PsiTreeUtil.findChildrenOfType(injected, PsiErrorElement::class.java))
        assertTrue(DebugUtil.psiToString(file, false), PsiTreeUtil.findChildrenOfType(file, PsiErrorElement::class.java).isEmpty())
    }

    fun testInjectionUpdatesAfterEditing() {
        val file = myFixture.configureByText("script.rpy", "label start:\n    \$ value = 1\n")
        val document = myFixture.editor.document
        WriteCommandAction.runWriteCommandAction(project) {
            val offset = document.text.indexOf("value")
            document.replaceString(offset, offset + 5, "score")
            PsiDocumentManager.getInstance(project).commitDocument(document)
        }
        val host = PsiTreeUtil.findChildOfType(file, RenPyPythonLine::class.java)!!
        assertEquals("score = 1\n", injected(host).text)
    }

    fun testEditingInjectedDocumentUpdatesHost() {
        val source = "label start:\n    python:\n        value = 1\n        result = value + 1\n    return\n"
        val file = myFixture.configureByText("script.rpy", source)
        val host = PsiTreeUtil.findChildOfType(file, RenPyPythonStatement::class.java)!!
        val injected = injected(host)
        val document = PsiDocumentManager.getInstance(project).getDocument(injected)!!
        WriteCommandAction.runWriteCommandAction(project) {
            val start = document.text.indexOf("result")
            document.replaceString(start, start + 6, "score")
            PsiDocumentManager.getInstance(project).commitAllDocuments()
        }
        assertEquals(source.replace("result = ", "score = "), myFixture.editor.document.text)
        val newHost = PsiTreeUtil.findChildOfType(file, RenPyPythonStatement::class.java)!!
        assertEquals("value = 1\nscore = value + 1\n", injected(newHost).text)
    }

    fun testPythonCompletionWithinBlock() {
        myFixture.configureByText(
            "script.rpy",
            "label start:\n    python:\n        player_score = 1\n        player_status = 2\n        player_s<caret>\n"
        )
        myFixture.completeBasic()
        assertContainsElements(myFixture.lookupElementStrings!!, "player_score", "player_status")
    }

    fun testPythonModifiersAndComments() {
        val source = "label start:\n    python hide in mystore:\n        # comment\n        value = 1  # trailing\n    return\n"
        val file = myFixture.configureByText("script.rpy", source)
        val host = PsiTreeUtil.findChildOfType(file, RenPyPythonStatement::class.java)!!
        val injected = injected(host)
        assertEquals("# comment\nvalue = 1  # trailing\n", injected.text)
        assertEmpty(PsiTreeUtil.findChildrenOfType(injected, PsiErrorElement::class.java))
    }

    fun testEmptyAndIncompleteStatementsKeepFollowingLabels() {
        for (statement in listOf("\$", "\$ ", "python:", "python:\n        value =", "init python:", "init -1 python:\n        value =")) {
            val source = "label start:\n    $statement\nlabel end:\n    return\n"
            val file = myFixture.configureByText("script.rpy", source)
            assertEquals(source, file.text)
            assertEquals(statement, 2, PsiTreeUtil.findChildrenOfType(file, RenPyLabelStatement::class.java).size)
        }
    }

    fun testBlankLinesAndMultipleDedents() {
        val source = "label start:\n    if ready:\n        python:\n            value = 1\n\n            if value:\n                pass\nlabel end:\n    return"
        val file = myFixture.configureByText("script.rpy", source)
        val host = PsiTreeUtil.findChildOfType(file, RenPyPythonStatement::class.java)!!
        assertEquals("value = 1\n\nif value:\n    pass\n", injected(host).text)
        assertEquals(2, PsiTreeUtil.findChildrenOfType(file, RenPyLabelStatement::class.java).size)
    }

    fun testNoInjectionInDialogueCommentsOrOtherInitStatements() {
        val source = "label start:\n    \"python: \$ value\"\n    # \$ not_python\ninit offset = 1\ninit custom python:\n    value = 1\nlabel end:\n    return\n"
        val file = myFixture.configureByText("script.rpy", source)
        val manager = InjectedLanguageManager.getInstance(project)
        for (text in listOf("python: \$ value", "\$ not_python", "value = 1")) {
            assertNull(text, manager.findInjectedElementAt(file, source.indexOf(text)))
        }
        assertEmpty(PsiTreeUtil.findChildrenOfType(file, RenPyPythonStatement::class.java))
    }

    fun testInitPythonVariantsInjectBodyAndPreserveOffsets() {
        for (header in listOf("init python:", "init 1 python:", "init -100 python hide:", "init +2 python in mystore:", "init python early:")) {
            val source = "$header\n    def calculate(value):\n        return value + 1\n    result = calculate(2)\nlabel end:\n    return\n"
            val file = myFixture.configureByText("script.rpy", source)
            assertTrue(header + "\n" + DebugUtil.psiToString(file, false), PsiTreeUtil.findChildrenOfType(file, PsiErrorElement::class.java).isEmpty())
            val host = PsiTreeUtil.findChildOfType(file, RenPyPythonStatement::class.java)!!
            val python = injected(host)
            assertEquals(header, "def calculate(value):\n    return value + 1\nresult = calculate(2)\n", python.text)
            assertEmpty(PsiTreeUtil.findChildrenOfType(python, PsiErrorElement::class.java))
            val manager = InjectedLanguageManager.getInstance(project)
            assertEquals(source.indexOf("result =") + 1, manager.injectedToHost(python, python.text.indexOf("result =") + 1))
            assertEquals(1, PsiTreeUtil.findChildrenOfType(file, RenPyLabelStatement::class.java).size)
        }
    }

    fun testInitPythonCompletion() {
        myFixture.configureByText(
            "script.rpy",
            "init -1 python:\n    player_score = 1\n    player_status = 2\n    player_s<caret>\nlabel end:\n    return\n"
        )
        myFixture.completeBasic()
        assertContainsElements(myFixture.lookupElementStrings!!, "player_score", "player_status")
    }

    fun testInitPythonEditing() {
        val file = myFixture.configureByText(
            "script.rpy",
            "init -1 python:\n    player_score = 1\n    player_status = 2\nlabel end:\n    return\n"
        )
        val host = PsiTreeUtil.findChildOfType(file, RenPyPythonStatement::class.java)!!
        WriteCommandAction.runWriteCommandAction(project) {
            val start = host.text.indexOf("player_score")
            ElementManipulators.handleContentChange(host, com.intellij.openapi.util.TextRange(start, start + 12), "new_score")
        }
        assertTrue(file.text.contains("    new_score = 1\n"))
        assertTrue(file.text.endsWith("label end:\n    return\n"))
    }

    fun testInitPythonAtEndOfFile() {
        val file = myFixture.configureByText("script.rpy", "init python:\n    value = 42")
        val host = PsiTreeUtil.findChildOfType(file, RenPyPythonStatement::class.java)!!
        assertEquals("value = 42", injected(host).text)
    }

    fun testIfConditionInjectionAndOffsets() {
        val source = "label start:\n    if score > 2 and inventory['key']:\n        \"Found it\"\n    return\n"
        val file = myFixture.configureByText("script.rpy", source)
        val condition = PsiTreeUtil.findChildOfType(file, RenPyIfCondition::class.java)!!
        val python = injected(condition)
        assertEquals("score > 2 and inventory['key']", python.text)
        assertEmpty(PsiTreeUtil.findChildrenOfType(python, PsiErrorElement::class.java))
        val manager = InjectedLanguageManager.getInstance(project)
        assertEquals(source.indexOf("inventory"), manager.injectedToHost(python, python.text.indexOf("inventory")))
        assertNull(manager.findInjectedElementAt(file, source.indexOf("Found it")))
        assertTrue(DebugUtil.psiToString(file, false), PsiTreeUtil.findChildrenOfType(file, PsiErrorElement::class.java).isEmpty())
    }

    fun testIfConditionWithColonsAndMultilineExpression() {
        for (expression in listOf(
            "{'key': 1}['key'] == 1",
            "(lambda value: value + 1)(score)",
            "(\n        {'x': score}['x']\n        > 1\n    )"
        )) {
            val source = "label start:\n    if $expression:\n        return\nlabel end:\n    return\n"
            val file = myFixture.configureByText("script.rpy", source)
            val condition = PsiTreeUtil.findChildOfType(file, RenPyIfCondition::class.java)!!
            assertEquals(expression, injected(condition).text)
            assertEmpty(PsiTreeUtil.findChildrenOfType(injected(condition), PsiErrorElement::class.java))
            assertTrue(DebugUtil.psiToString(file, false), PsiTreeUtil.findChildrenOfType(file, PsiErrorElement::class.java).isEmpty())
            assertEquals(2, PsiTreeUtil.findChildrenOfType(file, RenPyLabelStatement::class.java).size)
        }
    }

    fun testIfConditionManipulatorAndInjectedDocument() {
        val source = "label start:\n    if score > 2:\n        return\nlabel end:\n    return\n"
        val file = myFixture.configureByText("script.rpy", source)
        val condition = PsiTreeUtil.findChildOfType(file, RenPyIfCondition::class.java)!!
        WriteCommandAction.runWriteCommandAction(project) {
            ElementManipulators.handleContentChange(condition, com.intellij.openapi.util.TextRange(0, 5), "points")
        }
        assertEquals(source.replace("score", "points"), file.text)
        val updated = PsiTreeUtil.findChildOfType(file, RenPyIfCondition::class.java)!!
        val document = PsiDocumentManager.getInstance(project).getDocument(injected(updated))!!
        WriteCommandAction.runWriteCommandAction(project) {
            document.replaceString(0, 6, "total")
            PsiDocumentManager.getInstance(project).commitAllDocuments()
        }
        assertEquals(source.replace("score", "total"), file.text)
    }

    fun testIfConditionCompletion() {
        myFixture.configureByText("script.rpy", "label start:\n    if (lambda player_score, player_status: player_s<caret>):\n        return\n")
        myFixture.completeBasic()
        assertContainsElements(myFixture.lookupElementStrings!!, "player_score", "player_status")
    }

    fun testIfConditionExcludesColonAndComment() {
        val source = "label start:\n    if score > 0: # explanation\n        return\n"
        val file = myFixture.configureByText("script.rpy", source)
        val condition = PsiTreeUtil.findChildOfType(file, RenPyIfCondition::class.java)!!
        assertEquals("score > 0", injected(condition).text)
        val manager = InjectedLanguageManager.getInstance(project)
        assertNull(manager.findInjectedElementAt(file, source.indexOf("# explanation")))
    }

    fun testIncompleteIfExpressionHasPythonError() {
        val file = myFixture.configureByText("script.rpy", "label start:\n    if score >:\n        return\n")
        val condition = PsiTreeUtil.findChildOfType(file, RenPyIfCondition::class.java)!!
        assertNotEmpty(PsiTreeUtil.findChildrenOfType(injected(condition), PsiErrorElement::class.java))
    }

    fun testElifAndMenuConditionsAreInjected() {
        val source = """
            label start:
                if ready:
                    return
                elif score > 1:
                    return
                menu:
                    "Choose:"
                    "Unlocked" if {'key': score}['key'] > 0: # menu condition
                        jump end
                    "Always":
                        return
            label end:
                return
        """.trimIndent()
        val file = myFixture.configureByText("script.rpy", source)
        val conditions = PsiTreeUtil.findChildrenOfType(file, RenPyIfCondition::class.java).toList()
        assertEquals(listOf("ready", "score > 1", "{'key': score}['key'] > 0"), conditions.map { injected(it).text })
        assertTrue(DebugUtil.psiToString(file, false), PsiTreeUtil.findChildrenOfType(file, PsiErrorElement::class.java).isEmpty())
        val manager = InjectedLanguageManager.getInstance(project)
        conditions.forEach { condition ->
            val python = injected(condition)
            assertEmpty(PsiTreeUtil.findChildrenOfType(python, PsiErrorElement::class.java))
            assertEquals(source.indexOf(condition.text), manager.injectedToHost(python, 0))
        }
        for (text in listOf("Choose:", "Unlocked", "Always", "# menu condition", "jump end")) {
            assertNull(text, manager.findInjectedElementAt(file, source.indexOf(text)))
        }
    }

    fun testElifAndMenuConditionCompletion() {
        for (header in listOf("elif", "\"Choice\" if")) {
            val source = if (header == "elif") {
                "label start:\n    elif (lambda player_score, player_status: player_s<caret>):\n        return\n"
            } else {
                "label start:\n    menu:\n        \"Choice\" if (lambda player_score, player_status: player_s<caret>):\n            return\n"
            }
            myFixture.configureByText("script.rpy", source)
            myFixture.completeBasic()
            assertContainsElements(myFixture.lookupElementStrings!!, "player_score", "player_status")
        }
    }

    fun testElifAndMenuConditionEditing() {
        for (statement in listOf(
            "    elif score > 1:\n        return\n",
            "    menu:\n        \"Choice\" if score > 1:\n            return\n"
        )) {
            val source = "label start:\n$statement" + "label end:\n    return\n"
            val file = myFixture.configureByText("script.rpy", source)
            val condition = PsiTreeUtil.findChildOfType(file, RenPyIfCondition::class.java)!!
            WriteCommandAction.runWriteCommandAction(project) {
                ElementManipulators.handleContentChange(condition, com.intellij.openapi.util.TextRange(0, 5), "points")
            }
            assertEquals(source.replace("score", "points"), file.text)
            val updated = PsiTreeUtil.findChildOfType(file, RenPyIfCondition::class.java)!!
            val document = PsiDocumentManager.getInstance(project).getDocument(injected(updated))!!
            WriteCommandAction.runWriteCommandAction(project) {
                document.replaceString(0, 6, "total")
                PsiDocumentManager.getInstance(project).commitAllDocuments()
            }
            assertEquals(source.replace("score", "total"), file.text)
        }
    }

    fun testIncompleteElifAndMenuConditionsPreserveFollowingCode() {
        val source = "label start:\n    elif :\n        return\n    menu:\n        \"Broken\" if :\n            return\n        \"Next\":\n            jump end\nlabel end:\n    return\n"
        val file = myFixture.configureByText("script.rpy", source)
        assertNotEmpty(PsiTreeUtil.findChildrenOfType(file, PsiErrorElement::class.java))
        assertEquals(2, PsiTreeUtil.findChildrenOfType(file, RenPyLabelStatement::class.java).size)
        assertNotNull(file.findReferenceAt(source.indexOf("jump end") + 5)!!.resolve())
    }

    fun testWhileConditionInjectionAndOffsets() {
        val source = "label start:\n    while (\n        {'x': score}['x'] > 0\n    ): # loop\n        \$ score -= 1\n    return\n"
        val file = myFixture.configureByText("script.rpy", source)
        val condition = PsiTreeUtil.findChildOfType(file, RenPyIfCondition::class.java)!!
        val python = injected(condition)
        assertEquals("(\n        {'x': score}['x'] > 0\n    )", python.text)
        assertEmpty(PsiTreeUtil.findChildrenOfType(python, PsiErrorElement::class.java))
        assertTrue(DebugUtil.psiToString(file, false), PsiTreeUtil.findChildrenOfType(file, PsiErrorElement::class.java).isEmpty())
        val manager = InjectedLanguageManager.getInstance(project)
        assertEquals(source.indexOf("score"), manager.injectedToHost(python, python.text.indexOf("score")))
        assertNull(manager.findInjectedElementAt(file, source.indexOf("# loop")))
        assertNotNull(manager.findInjectedElementAt(file, source.lastIndexOf("score")))
    }

    fun testWhileConditionCompletion() {
        myFixture.configureByText("script.rpy", "label start:\n    while (lambda player_score, player_status: player_s<caret>):\n        return\n")
        myFixture.completeBasic()
        assertContainsElements(myFixture.lookupElementStrings!!, "player_score", "player_status")
    }

    fun testWhileConditionEditingAndIncompleteRecovery() {
        val source = "label start:\n    while score > 0:\n        return\nlabel end:\n    return\n"
        val file = myFixture.configureByText("script.rpy", source)
        val condition = PsiTreeUtil.findChildOfType(file, RenPyIfCondition::class.java)!!
        WriteCommandAction.runWriteCommandAction(project) {
            ElementManipulators.handleContentChange(condition, com.intellij.openapi.util.TextRange(0, 5), "points")
        }
        val updated = PsiTreeUtil.findChildOfType(file, RenPyIfCondition::class.java)!!
        val document = PsiDocumentManager.getInstance(project).getDocument(injected(updated))!!
        WriteCommandAction.runWriteCommandAction(project) {
            document.replaceString(0, 6, "total")
            PsiDocumentManager.getInstance(project).commitAllDocuments()
        }
        assertEquals(source.replace("score", "total"), file.text)
        val incomplete = myFixture.configureByText("script.rpy", "label start:\n    while :\n        return\nlabel end:\n    return\n")
        assertNotEmpty(PsiTreeUtil.findChildrenOfType(incomplete, PsiErrorElement::class.java))
        assertEquals(2, PsiTreeUtil.findChildrenOfType(incomplete, RenPyLabelStatement::class.java).size)
    }

    fun testReturnValueInjectionAndOffsets() {
        val source = "label start:\n    return (\n        {'score': points, 'next': points + 1}\n    ) # comment\nlabel end:\n    return\n"
        val file = myFixture.configureByText("script.rpy", source)
        val values = PsiTreeUtil.findChildrenOfType(file, RenPyReturnValue::class.java)
        assertSize(1, values)
        val python = injected(values.first())
        assertEquals("(\n        {'score': points, 'next': points + 1}\n    )", python.text)
        assertEmpty(PsiTreeUtil.findChildrenOfType(python, PsiErrorElement::class.java))
        assertTrue(DebugUtil.psiToString(file, false), PsiTreeUtil.findChildrenOfType(file, PsiErrorElement::class.java).isEmpty())
        val manager = InjectedLanguageManager.getInstance(project)
        assertEquals(source.indexOf("points"), manager.injectedToHost(python, python.text.indexOf("points")))
        assertNull(manager.findInjectedElementAt(file, source.indexOf("# comment")))
        assertNull(manager.findInjectedElementAt(file, source.lastIndexOf("return")))
        assertEquals(2, PsiTreeUtil.findChildrenOfType(file, RenPyLabelStatement::class.java).size)
    }

    fun testReturnValueCompletion() {
        myFixture.configureByText("script.rpy", "label start:\n    return (lambda player_score, player_status: player_s<caret>)\n")
        myFixture.completeBasic()
        assertContainsElements(myFixture.lookupElementStrings!!, "player_score", "player_status")
    }

    fun testReturnValueEditing() {
        val source = "label start:\n    return score + 1\nlabel end:\n    return\n"
        val file = myFixture.configureByText("script.rpy", source)
        val value = PsiTreeUtil.findChildOfType(file, RenPyReturnValue::class.java)!!
        WriteCommandAction.runWriteCommandAction(project) {
            ElementManipulators.handleContentChange(value, com.intellij.openapi.util.TextRange(0, 5), "points")
        }
        val updated = PsiTreeUtil.findChildOfType(file, RenPyReturnValue::class.java)!!
        val document = PsiDocumentManager.getInstance(project).getDocument(injected(updated))!!
        WriteCommandAction.runWriteCommandAction(project) {
            document.replaceString(0, 6, "total")
            PsiDocumentManager.getInstance(project).commitAllDocuments()
        }
        assertEquals(source.replace("score", "total"), file.text)
        val newValue = PsiTreeUtil.findChildOfType(file, RenPyReturnValue::class.java)!!
        WriteCommandAction.runWriteCommandAction(project) {
            assertThrows(IncorrectOperationException::class.java) {
                ElementManipulators.handleContentChange(newValue, "total\nlabel other:\n    return")
            }
        }
        assertEquals(source.replace("score", "total"), file.text)
    }

    fun testIncompleteReturnValueAndEof() {
        val source = "label start:\n    return score +\nlabel end:\n    return result"
        val file = myFixture.configureByText("script.rpy", source)
        val values = PsiTreeUtil.findChildrenOfType(file, RenPyReturnValue::class.java).toList()
        assertEquals(listOf("score +", "result"), values.map { injected(it).text })
        assertNotEmpty(PsiTreeUtil.findChildrenOfType(injected(values.first()), PsiErrorElement::class.java))
        assertEquals(2, PsiTreeUtil.findChildrenOfType(file, RenPyLabelStatement::class.java).size)
    }

    fun testJumpExpressionInjectionAndOffsets() {
        val source = "label start:\n    jump expression ('chapter_' + chapter)\nlabel end:\n    return\n"
        val file = myFixture.configureByText("script.rpy", source)
        val host = PsiTreeUtil.findChildOfType(file, RenPyJumpExpression::class.java)!!
        val python = injected(host)
        assertEquals("('chapter_' + chapter)", python.text)
        assertEmpty(PsiTreeUtil.findChildrenOfType(python, PsiErrorElement::class.java))
        val manager = InjectedLanguageManager.getInstance(project)
        assertEquals(source.indexOf("chapter", source.indexOf("jump")), manager.injectedToHost(python, python.text.indexOf("chapter")))
        assertNull(manager.findInjectedElementAt(file, source.indexOf("label end")))
    }

    fun testJumpExpressionMultilineInjectionAndCommentBoundary() {
        val source = "label start:\n    jump expression (\n        {'chapter': chapter}[\"chapter\"] + suffix\n    ) # dynamic target\nlabel end:\n    return\n"
        val file = myFixture.configureByText("script.rpy", source)
        val host = PsiTreeUtil.findChildOfType(file, RenPyJumpExpression::class.java)!!
        val python = injected(host)
        assertEquals("(\n        {'chapter': chapter}[\"chapter\"] + suffix\n    )", python.text)
        assertEmpty(PsiTreeUtil.findChildrenOfType(python, PsiErrorElement::class.java))
        val manager = InjectedLanguageManager.getInstance(project)
        assertNull(manager.findInjectedElementAt(file, source.indexOf("# dynamic target")))
        assertEquals(source.indexOf("suffix"), manager.injectedToHost(python, python.text.indexOf("suffix")))
    }

    fun testJumpExpressionCompletionAndEditing() {
        myFixture.configureByText("script.rpy", "label start:\n    jump expression (lambda player_score, player_status: player_s<caret>)\n")
        myFixture.completeBasic()
        assertContainsElements(myFixture.lookupElementStrings!!, "player_score", "player_status")
    }

    fun testJumpExpressionEditing() {
        val file = myFixture.configureByText("script.rpy", "label start:\n    jump expression score + 1\nlabel end:\n    return\n")
        val host = PsiTreeUtil.findChildOfType(file, RenPyJumpExpression::class.java)
        assertNotNull(host)
        WriteCommandAction.runWriteCommandAction(project) {
            ElementManipulators.handleContentChange(host!!, com.intellij.openapi.util.TextRange(0, 5), "points")
        }
        assertEquals("label start:\n    jump expression points + 1\nlabel end:\n    return\n", file.text)
        val updated = PsiTreeUtil.findChildOfType(file, RenPyJumpExpression::class.java)!!
        val document = PsiDocumentManager.getInstance(project).getDocument(injected(updated))!!
        WriteCommandAction.runWriteCommandAction(project) {
            document.replaceString(0, 6, "total")
            PsiDocumentManager.getInstance(project).commitAllDocuments()
        }
        assertEquals("label start:\n    jump expression total + 1\nlabel end:\n    return\n", file.text)
    }

    fun testPythonArgumentListsAreInjectedAndMapped() {
        val source = """
            label start(value=1, suffix='end'):
                menu routes(choice=(1, 2)):
                    "Continue" (cost=points + 1) if unlocked:
                        call expression routes[suffix]
                return
        """.trimIndent()
        val file = myFixture.configureByText("script.rpy", source)
        val hosts = PsiTreeUtil.findChildrenOfType(file, RenPyPythonArgumentList::class.java).toList()
        assertSize(3, hosts)
        assertEquals(listOf("(value=1, suffix='end')", "(choice=(1, 2))", "(cost=points + 1)"), hosts.map { it.text })
        val manager = InjectedLanguageManager.getInstance(project)
        hosts.forEach { host ->
            val python = injected(host)
            assertEmpty(PsiTreeUtil.findChildrenOfType(python, PsiErrorElement::class.java))
        }
        assertEquals(source.indexOf("suffix"), manager.injectedToHost(injected(hosts[0]), injected(hosts[0]).text.indexOf("suffix")))
        assertEquals(source.indexOf("choice"), manager.injectedToHost(injected(hosts[1]), injected(hosts[1]).text.indexOf("choice")))
        assertEquals(source.indexOf("points"), manager.injectedToHost(injected(hosts[2]), injected(hosts[2]).text.indexOf("points")))
    }

    fun testPythonArgumentListEditing() {
        val file = myFixture.configureByText("script.rpy", "label start(value=score):\n    return\n")
        val host = PsiTreeUtil.findChildOfType(file, RenPyPythonArgumentList::class.java)
        assertNotNull(host)
        WriteCommandAction.runWriteCommandAction(project) {
            ElementManipulators.handleContentChange(host!!, com.intellij.openapi.util.TextRange(7, 12), "points")
        }
        assertEquals("label start(value=points):\n    return\n", file.text)
    }

    fun testDefineAndDefaultStoreValuesAreInjected() {
        val source = """
            define narrator = Character("Alex")
            define persistent.chapter = "start"
            default visits = 0
        """.trimIndent()
        val file = myFixture.configureByText("script.rpy", source)
        val values = PsiTreeUtil.findChildrenOfType(file, RenPyStoreValue::class.java).toList()
        assertEquals(listOf("Character(\"Alex\")", "\"start\"", "0"), values.map { it.text })
        values.forEach { value ->
            val python = injected(value)
            assertEquals(value.text, python.text)
            assertEmpty(PsiTreeUtil.findChildrenOfType(python, PsiErrorElement::class.java))
        }
    }

    fun testCallExpressionInjectionPassFromAndOffsets() {
        val source = "label start:\n    call expression ('chapter_' + chapter) pass (1, cost=2) from .dynamic_return\nlabel .dynamic_return:\n    return\n"
        val file = myFixture.configureByText("script.rpy", source)
        val host = PsiTreeUtil.findChildOfType(file, RenPyCallExpression::class.java)!!
        val python = injected(host)
        assertEquals("('chapter_' + chapter)", python.text)
        assertEmpty(PsiTreeUtil.findChildrenOfType(python, PsiErrorElement::class.java))
        val manager = InjectedLanguageManager.getInstance(project)
        assertEquals(source.indexOf("chapter", source.indexOf("call")), manager.injectedToHost(python, python.text.indexOf("chapter")))
        assertNull(manager.findInjectedElementAt(file, source.indexOf("cost")))
        assertNull(manager.findInjectedElementAt(file, source.indexOf(".dynamic_return")))
    }

    fun testCallExpressionCompletionEditingAndIncompleteRecovery() {
        myFixture.configureByText("script.rpy", "label start:\n    call expression (lambda player_score, player_status: player_s<caret>)\n")
        myFixture.completeBasic()
        assertContainsElements(myFixture.lookupElementStrings!!, "player_score", "player_status")

        val file = myFixture.configureByText("script.rpy", "label start:\n    call expression score + 1 pass (1) from .next\nlabel .next:\n    return\n")
        val host = PsiTreeUtil.findChildOfType(file, RenPyCallExpression::class.java)
        assertNotNull(host)
        WriteCommandAction.runWriteCommandAction(project) {
            ElementManipulators.handleContentChange(host!!, com.intellij.openapi.util.TextRange(0, 5), "points")
        }
        assertEquals("label start:\n    call expression points + 1 pass (1) from .next\nlabel .next:\n    return\n", file.text)

        val incomplete = myFixture.configureByText("script.rpy", "label start:\n    call expression\n    return\nlabel end:\n    return\n")
        assertNotEmpty(PsiTreeUtil.findChildrenOfType(incomplete, PsiErrorElement::class.java))
        assertEquals(2, PsiTreeUtil.findChildrenOfType(incomplete, RenPyLabelStatement::class.java).size)
    }

    fun testIfConditionManipulatorRejectsMultipleStatements() {
        val source = "label start:\n    if score:\n        return\nlabel end:\n    return\n"
        val file = myFixture.configureByText("script.rpy", source)
        val condition = PsiTreeUtil.findChildOfType(file, RenPyIfCondition::class.java)!!
        WriteCommandAction.runWriteCommandAction(project) {
            assertThrows(IncorrectOperationException::class.java) {
                ElementManipulators.handleContentChange(condition, "score:\nlabel other:\n    return")
            }
        }
        assertEquals(source, file.text)
    }

    fun testIncompleteIfConditionKeepsFollowingLabel() {
        for (condition in listOf("", "score >")) {
            val source = "label start:\n    if $condition:\n        return\nlabel end:\n    return\n"
            val file = myFixture.configureByText("script.rpy", source)
            assertEquals(source, file.text)
            assertEquals(condition, 2, PsiTreeUtil.findChildrenOfType(file, RenPyLabelStatement::class.java).size)
        }
    }

    fun testManipulatorUpdatesPythonLine() {
        val file = myFixture.configureByText("script.rpy", "label start:\n    \$ value = 1\n    return\n")
        val host = PsiTreeUtil.findChildOfType(file, RenPyPythonLine::class.java)!!
        WriteCommandAction.runWriteCommandAction(project) {
            val start = host.text.indexOf("value")
            ElementManipulators.handleContentChange(host, com.intellij.openapi.util.TextRange(start, start + 5), "score")
        }
        assertEquals("label start:\n    \$ score = 1\n    return\n", file.text)
        assertEquals("score = 1\n", injected(PsiTreeUtil.findChildOfType(file, RenPyPythonLine::class.java)!!).text)
    }

    fun testManipulatorUpdatesPythonBlock() {
        val file = myFixture.configureByText("script.rpy", "label start:\n    python:\n        value = 1\n    return\n")
        val host = PsiTreeUtil.findChildOfType(file, RenPyPythonStatement::class.java)!!
        WriteCommandAction.runWriteCommandAction(project) {
            val start = host.text.indexOf("value")
            ElementManipulators.handleContentChange(host, com.intellij.openapi.util.TextRange(start, start + 5), "score")
        }
        assertEquals("label start:\n    python:\n        score = 1\n    return\n", file.text)
        assertEquals("score = 1\n", injected(PsiTreeUtil.findChildOfType(file, RenPyPythonStatement::class.java)!!).text)
    }

    fun testManipulatorRejectsReplacementThatWouldLoseText() {
        val source = "label start:\n    \$ value = 1\n    return\n"
        val file = myFixture.configureByText("script.rpy", source)
        val host = PsiTreeUtil.findChildOfType(file, RenPyPythonLine::class.java)!!
        WriteCommandAction.runWriteCommandAction(project) {
            assertThrows(IncorrectOperationException::class.java) {
                ElementManipulators.handleContentChange(host, "\$ value = 1\nlabel other:\n    return\n")
            }
        }
        assertEquals(source, file.text)
    }

    private fun injected(host: PsiElement): PsiFile {
        val files = InjectedLanguageManager.getInstance(project).getInjectedPsiFiles(host)
        assertNotNull(DebugUtil.psiToString(host, false), files)
        return files!!.first().first as PsiFile
    }
}
