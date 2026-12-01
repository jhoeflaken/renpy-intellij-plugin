package io.mayasoft.renpy.language

import com.intellij.openapi.actionSystem.IdeActions
import com.intellij.testFramework.fixtures.BasePlatformTestCase

class RenPyCommenterTest : BasePlatformTestCase() {

    fun testCommenterProperties() {
        val commenter = RenPyCommenter()
        assertEquals("#", commenter.lineCommentPrefix)
        assertNull(commenter.blockCommentPrefix)
        assertNull(commenter.blockCommentSuffix)
        assertNull(commenter.commentedBlockCommentPrefix)
        assertNull(commenter.commentedBlockCommentSuffix)
    }

    fun testLineCommentAction() {
        myFixture.configureByText("script.rpy", "label start:\n    alex \"Hel<caret>lo\"")
        myFixture.performEditorAction(IdeActions.ACTION_COMMENT_LINE)
        myFixture.checkResult("label start:\n#    alex \"Hello\"")
    }

    fun testUncommentAction() {
        myFixture.configureByText("script.rpy", "label start:\n#    alex \"Hel<caret>lo\"")
        myFixture.performEditorAction(IdeActions.ACTION_COMMENT_LINE)
        myFixture.checkResult("label start:\n    alex \"Hello\"")
    }

    fun testMultiLineCommentAction() {
        val original = """
            label start:
                alex "Line 1"
                alex "Line 2"
        """.trimIndent()

        myFixture.configureByText("script.rpy", original)
        myFixture.editor.selectionModel.setSelection(
            original.indexOf("alex \"Line 1\""),
            original.indexOf("alex \"Line 2\"") + "alex \"Line 2\"".length
        )
        myFixture.performEditorAction(IdeActions.ACTION_COMMENT_LINE)

        val expected = """
            label start:
            #    alex "Line 1"
            #    alex "Line 2"
        """.trimIndent()
        myFixture.checkResult(expected)
    }
}
