package io.mayasoft.renpy.language

import com.intellij.testFramework.fixtures.BasePlatformTestCase

class RenPyStoreCompletionTest : BasePlatformTestCase() {

    fun testSaySpeakerCompletionIncludesCharactersAndVariables() {
        myFixture.configureByText(
            "script.rpy",
            """
                define eileen = Character("Eileen")
                default points = 10
                label start:
                    <caret>"Hello"
            """.trimIndent()
        )

        myFixture.completeBasic()
        val lookupStrings = myFixture.lookupElementStrings!!
        assertContainsElements(lookupStrings, "eileen", "points")
    }

    fun testCompletionAcrossMultipleFiles() {
        myFixture.addFileToProject("characters.rpy", "define alice = Character(\"Alice\")\ndefault alina = 100\n")
        myFixture.configureByText(
            "script.rpy",
            """
                label start:
                    al<caret>"Hello"
            """.trimIndent()
        )

        myFixture.completeBasic()
        val lookupStrings = myFixture.lookupElementStrings!!
        assertContainsElements(lookupStrings, "alice", "alina")
    }
}
