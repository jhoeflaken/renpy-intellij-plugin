package io.mayasoft.renpy.language

import com.intellij.codeInsight.lookup.Lookup
import com.intellij.openapi.command.WriteCommandAction
import com.intellij.psi.PsiDocumentManager
import com.intellij.testFramework.fixtures.BasePlatformTestCase

class RenPyLabelCompletionTest : BasePlatformTestCase() {
    fun testGlobalAndLocalCompletionForIncompleteJump() {
        myFixture.addFileToProject("labels.rpy", "label elsewhere:\n    return\nlabel other.secret:\n    return\n")
        val source = "label start:\n    jump <caret>\nlabel .near:\n    return\nlabel .next:\n    return\n"
        myFixture.configureByText("script.rpy", source)
        myFixture.completeBasic()
        val items = myFixture.lookupElementStrings!!
        assertContainsElements(items, "start", "elsewhere", ".near", ".next")
        assertFalse(items.toString(), items.contains(".secret"))
    }

    fun testLocalCompletionInsertsOneDot() {
        myFixture.configureByText(
            "script.rpy",
            "label start:\n    call .ne<caret>\nlabel .near:\n    return\nlabel .next:\n    return\n"
        )
        select(".near")
        myFixture.checkResult("label start:\n    call .near\nlabel .near:\n    return\nlabel .next:\n    return\n")
    }

    fun testLocalCompletionWithoutDotAddsDot() {
        myFixture.configureByText(
            "script.rpy",
            "label start:\n    jump ne<caret>\nlabel .near:\n    return\nlabel .next:\n    return\n"
        )
        select(".near")
        myFixture.checkResult("label start:\n    jump .near\nlabel .near:\n    return\nlabel .next:\n    return\n")
    }

    fun testQualifiedCompletionAcrossFiles() {
        myFixture.addFileToProject(
            "labels.rpy",
            "label chapter:\nlabel .ending:\n    return\nlabel .entry:\n    return\nlabel other.entry:\n    return\n"
        )
        myFixture.configureByText("script.rpy", "label start:\n    call chapter.en<caret>\n")
        myFixture.completeBasic()
        assertContainsElements(myFixture.lookupElementStrings!!, "chapter.ending", "chapter.entry")
        selectFromCurrentLookup("chapter.ending")
        myFixture.checkResult("label start:\n    call chapter.ending\n")
    }

    fun testQualifiedCompletionWithWhitespace() {
        myFixture.addFileToProject("labels.rpy", "label chapter.ending:\n    return\nlabel chapter.entry:\n    return\n")
        myFixture.configureByText("script.rpy", "label start:\n    jump chapter .en<caret>\n")
        select("chapter.ending")
        myFixture.checkResult("label start:\n    jump chapter.ending\n")
    }

    fun testNoLabelCompletionInDynamicAndNonScriptContexts() {
        myFixture.addFileToProject("labels.rpy", "label destination:\n    return\nlabel distinct:\n    return\n")
        for (line in listOf(
            "    jump expression dest<caret>",
            "    call expression dest<caret>",
            "    call screen dest<caret>",
            "    call other from dest<caret>",
            "    # jump dest<caret>",
            "    \"jump dest<caret>\"",
            "    python:\n        jump dest<caret>"
        )) {
            myFixture.configureByText("script.rpy", "label start:\n$line\n")
            myFixture.completeBasic()
            val items = myFixture.lookupElementStrings.orEmpty()
            assertFalse("$line: $items", items.contains("destination"))
            assertFalse("$line: $items", items.contains("distinct"))
            assertFalse(line, myFixture.editor.document.text.contains("destination"))
            assertFalse(line, myFixture.editor.document.text.contains("distinct"))
        }
    }

    fun testNamedMenuScopeAndLocalPrefixes() {
        myFixture.addFileToProject(
            "labels.rpy",
            "label start.never:\n    return\nlabel named.near:\n    return\nlabel named.next:\n    return\n"
        )
        val source = "label start:\n    menu named:\n        \"Go\":\n            jump .ne<caret>\n"
        myFixture.configureByText("script.rpy", source)
        myFixture.completeBasic()
        val items = myFixture.lookupElementStrings!!
        assertContainsElements(items, ".near", ".next")
        assertFalse(items.toString(), items.contains(".never"))
    }

    fun testNoRelativeLabelsWithoutGlobalScope() {
        myFixture.addFileToProject("labels.rpy", "label chapter.near:\n    return\nlabel chapter.next:\n    return\n")
        myFixture.configureByText("script.rpy", "jump .ne<caret>\n")
        myFixture.completeBasic()
        val items = myFixture.lookupElementStrings.orEmpty()
        assertFalse(items.toString(), items.contains(".near"))
        assertFalse(items.toString(), items.contains(".next"))
    }

    fun testDuplicateDeclarationsProduceOneSuggestion() {
        myFixture.addFileToProject("one.rpy", "label destination:\n    return\n")
        myFixture.addFileToProject("two.rpy", "label destination:\n    return\nlabel destiny:\n    return\n")
        myFixture.configureByText("script.rpy", "label start:\n    jump dest<caret>\n")
        myFixture.completeBasic()
        val items = myFixture.lookupElementStrings!!
        assertContainsElements(items, "destination", "destiny")
        assertEquals(1, items.count { it == "destination" })
    }

    fun testCallDoesNotSuggestSpecialKeywordsAsGlobalTargets() {
        myFixture.addFileToProject(
            "labels.rpy",
            "label screen:\n    return\nlabel expression:\n    return\nlabel second:\n    return\n"
        )
        myFixture.configureByText("script.rpy", "label start:\n    call <caret>\n")
        myFixture.completeBasic()
        val items = myFixture.lookupElementStrings!!
        assertContainsElements(items, "second")
        assertFalse(items.toString(), items.contains("screen"))
        assertFalse(items.toString(), items.contains("expression"))
    }

    fun testReplacingExistingSuffix() {
        myFixture.addFileToProject("labels.rpy", "label destination:\n    return\nlabel destiny:\n    return\n")
        myFixture.configureByText("script.rpy", "label start:\n    jump dest<caret>wrong\n")
        myFixture.completeBasic()
        val lookup = myFixture.lookup!!
        lookup.currentItem = lookup.items.first { it.lookupString == "destination" }
        myFixture.finishLookup(Lookup.REPLACE_SELECT_CHAR)
        myFixture.checkResult("label start:\n    jump destination\n")
    }

    fun testCompletionReflectsUnsavedChanges() {
        val target = myFixture.addFileToProject("labels.rpy", "label destination:\n    return\nlabel delight:\n    return\n")
        val document = PsiDocumentManager.getInstance(project).getDocument(target)!!
        WriteCommandAction.runWriteCommandAction(project) {
            val offset = document.text.indexOf("destination")
            document.replaceString(offset, offset + "destination".length, "detour")
            PsiDocumentManager.getInstance(project).commitDocument(document)
        }
        myFixture.configureByText("script.rpy", "label start:\n    jump de<caret>\n")
        myFixture.completeBasic()
        val items = myFixture.lookupElementStrings!!
        assertContainsElements(items, "detour", "delight")
        assertFalse(items.toString(), items.contains("destination"))
    }

    private fun select(name: String) {
        myFixture.completeBasic()
        selectFromCurrentLookup(name)
    }

    private fun selectFromCurrentLookup(name: String) {
        val lookup = myFixture.lookup!!
        lookup.currentItem = lookup.items.first { it.lookupString == name }
        myFixture.finishLookup(Lookup.NORMAL_SELECT_CHAR)
    }
}
