package io.mayasoft.renpy.language

import com.intellij.openapi.actionSystem.IdeActions
import com.intellij.openapi.command.WriteCommandAction
import com.intellij.openapi.fileEditor.FileDocumentManager
import com.intellij.openapi.fileEditor.FileEditorManager
import com.intellij.psi.PsiDocumentManager
import com.intellij.psi.PsiPolyVariantReference
import com.intellij.testFramework.fixtures.BasePlatformTestCase
import io.mayasoft.renpy.psi.RenPyStoreDeclaration

class RenPyStoreNavigationTest : BasePlatformTestCase() {

    fun testGoToCharacterDeclarationInSayStatement() {
        myFixture.addFileToProject("characters.rpy", "define e = Character(\"Eileen\")\n")
        val file = myFixture.configureByText("script.rpy", "label start:\n    e<caret> \"Hello, world!\"\n")

        myFixture.performEditorAction(IdeActions.ACTION_GOTO_DECLARATION)
        val selected = FileEditorManager.getInstance(project).selectedTextEditor
        assertNotNull(selected)
        assertEquals("characters.rpy", FileDocumentManager.getInstance().getFile(selected!!.document)?.name)
        assertEquals("define ".length, selected.caretModel.offset)
    }

    fun testResolveAcrossFiles() {
        myFixture.addFileToProject("definitions.rpy", "define e = Character(\"Eileen\")\ndefault score = 0\n")
        val file = myFixture.configureByText("script.rpy", "label start:\n    e \"Hi\"\n    score \"Note\"\n")

        val eRef = file.findReferenceAt(file.text.indexOf("e \"Hi\""))!!
        val eResolved = eRef.resolve()
        assertNotNull("Expected 'e' to resolve", eResolved)
        assertInstanceOf(eResolved, RenPyStoreDeclaration::class.java)
        assertEquals("e", eResolved!!.text)
        assertEquals("definitions.rpy", eResolved.containingFile.name)

        val scoreRef = file.findReferenceAt(file.text.indexOf("score \"Note\""))!!
        val scoreResolved = scoreRef.resolve()
        assertNotNull("Expected 'score' to resolve", scoreResolved)
        assertInstanceOf(scoreResolved, RenPyStoreDeclaration::class.java)
        assertEquals("score", scoreResolved!!.text)
    }

    fun testResolvePythonVariable() {
        val file = myFixture.configureByText("script.rpy", "$ hero = Character(\"Hero\")\nlabel start:\n    hero \"Ready!\"\n")
        val ref = file.findReferenceAt(file.text.indexOf("hero \"Ready!\""))!!
        val resolved = ref.resolve()
        assertNotNull("Expected 'hero' to resolve to python line", resolved)
        assertTrue(resolved!!.text.contains("hero = Character"))
    }

    fun testQualifiedStoreDeclarations() {
        myFixture.addFileToProject("gui.rpy", "define gui.accent_color = \"#ff0000\"\n")
        val file = myFixture.configureByText("script.rpy", "label start:\n    gui.accent_color \"Test\"\n")
        val ref = file.findReferenceAt(file.text.indexOf("gui.accent_color"))!!
        val resolved = ref.resolve()
        assertNotNull("Expected 'gui.accent_color' to resolve", resolved)
        assertEquals("gui.accent_color", resolved!!.text)
    }

    fun testResolutionUpdatesAfterUnsavedEdit() {
        val defFile = myFixture.addFileToProject("characters.rpy", "define old_char = Character(\"Old\")\n")
        val document = PsiDocumentManager.getInstance(project).getDocument(defFile)!!
        val file = myFixture.configureByText("script.rpy", "label start:\n    old_char \"Hello\"\n    new_char \"Hello\"\n")

        fun resolve(name: String) = file.findReferenceAt(file.text.indexOf(name))?.resolve()

        assertNotNull(resolve("old_char"))
        assertNull(resolve("new_char"))

        WriteCommandAction.runWriteCommandAction(project) {
            val offset = document.text.indexOf("old_char")
            document.replaceString(offset, offset + 8, "new_char")
            PsiDocumentManager.getInstance(project).commitDocument(document)
        }

        assertTrue(FileDocumentManager.getInstance().isDocumentUnsaved(document))
        assertNull(resolve("old_char"))
        assertEquals("new_char", resolve("new_char")!!.text)
    }

    fun testDuplicateDeclarations() {
        myFixture.addFileToProject("a.rpy", "define dup = Character(\"A\")\n")
        myFixture.addFileToProject("b.rpy", "define dup = Character(\"B\")\n")
        val file = myFixture.configureByText("script.rpy", "label start:\n    dup \"Hello\"\n")
        val ref = file.findReferenceAt(file.text.indexOf("dup")) as PsiPolyVariantReference
        assertEquals(2, ref.multiResolve(false).size)
    }
}
