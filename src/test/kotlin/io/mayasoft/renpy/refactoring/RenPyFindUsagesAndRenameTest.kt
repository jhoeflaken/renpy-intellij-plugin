package io.mayasoft.renpy.refactoring

import com.intellij.testFramework.fixtures.BasePlatformTestCase
import io.mayasoft.renpy.psi.RenPyLabelDeclaration
import io.mayasoft.renpy.psi.RenPyStoreDeclaration

class RenPyFindUsagesAndRenameTest : BasePlatformTestCase() {

    fun testRenameLabelUpdatesJumpAndCall() {
        val file1 = myFixture.addFileToProject(
            "game/script.rpy",
            """
                label start:
                    jump target_label
                    call target_label from target_label_call
            """.trimIndent()
        )
        val file2 = myFixture.addFileToProject(
            "game/chapter1.rpy",
            """
                label target_label:
                    "At chapter 1"
                    return
            """.trimIndent()
        )

        myFixture.configureFromExistingVirtualFile(file2.virtualFile)
        myFixture.editor.caretModel.moveToOffset(file2.text.indexOf("target_label"))
        myFixture.renameElementAtCaret("new_chapter_label")

        myFixture.checkResult(
            """
                label new_chapter_label:
                    "At chapter 1"
                    return
            """.trimIndent()
        )

        val updatedFile1 = myFixture.psiManager.findFile(file1.virtualFile)
        assertEquals(
            """
                label start:
                    jump new_chapter_label
                    call new_chapter_label from target_label_call
            """.trimIndent(),
            updatedFile1?.text
        )
    }

    fun testRenameStoreDeclarationUpdatesSayStatements() {
        val file1 = myFixture.addFileToProject(
            "game/script.rpy",
            """
                label start:
                    hero "Hello world!"
            """.trimIndent()
        )
        val file2 = myFixture.addFileToProject(
            "game/characters.rpy",
            """
                define hero = Character("Hero")
            """.trimIndent()
        )

        myFixture.configureFromExistingVirtualFile(file2.virtualFile)
        myFixture.editor.caretModel.moveToOffset(file2.text.indexOf("hero"))
        myFixture.renameElementAtCaret("protagonist")

        myFixture.checkResult(
            """
                define protagonist = Character("Hero")
            """.trimIndent()
        )

        val updatedFile1 = myFixture.psiManager.findFile(file1.virtualFile)
        assertEquals(
            """
                label start:
                    protagonist "Hello world!"
            """.trimIndent(),
            updatedFile1?.text
        )
    }

    fun testFindUsagesForLabel() {
        myFixture.addFileToProject(
            "game/chapter1.rpy",
            """
                label target_label:
                    "At chapter 1"
                    return
            """.trimIndent()
        )
        val file = myFixture.configureByText(
            "script.rpy",
            """
                label start:
                    jump target_label
                    call target_label
            """.trimIndent()
        )

        val usages = myFixture.findUsages(file)
        assertNotNull(usages)
    }
}
