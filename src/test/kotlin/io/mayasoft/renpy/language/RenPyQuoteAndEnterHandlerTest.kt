package io.mayasoft.renpy.language

import com.intellij.testFramework.fixtures.BasePlatformTestCase

class RenPyQuoteAndEnterHandlerTest : BasePlatformTestCase() {

    fun testQuoteHandlerTyping() {
        myFixture.configureByText("test.rpy", "<caret>")
        myFixture.type("\"")
        assertEquals("\"\"", myFixture.editor.document.text)

        myFixture.configureByText("test2.rpy", "<caret>")
        myFixture.type("'")
        assertEquals("''", myFixture.editor.document.text)
    }

    fun testEnterHandlerIndentAfterColon() {
        myFixture.configureByText(
            "test_indent.rpy",
            "label start:<caret>"
        )
        myFixture.type("\n")
        assertEquals("label start:\n    ", myFixture.editor.document.text)
    }

    fun testEnterHandlerNestedIndent() {
        myFixture.configureByText(
            "test_nested.rpy",
            """
            label start:
                if flag:<caret>
            """.trimIndent()
        )
        myFixture.type("\n")
        assertEquals("label start:\n    if flag:\n        ", myFixture.editor.document.text)
    }

    fun testEnterHandlerPreservesExistingIndent() {
        myFixture.configureByText(
            "test_preserve.rpy",
            """
            label start:
                "Hello world"<caret>
            """.trimIndent()
        )
        myFixture.type("\n")
        assertEquals("label start:\n    \"Hello world\"\n    ", myFixture.editor.document.text)
    }
}
