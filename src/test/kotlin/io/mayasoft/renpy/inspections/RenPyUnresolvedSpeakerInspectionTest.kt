package io.mayasoft.renpy.inspections

import com.intellij.testFramework.fixtures.BasePlatformTestCase

class RenPyUnresolvedSpeakerInspectionTest : BasePlatformTestCase() {

    override fun setUp() {
        super.setUp()
        myFixture.enableInspections(RenPyUnresolvedSpeakerInspection::class.java)
    }

    fun testUnresolvedSpeakerWarning() {
        myFixture.configureByText(
            "script.rpy",
            """
            label start:
                <warning descr="Undefined dialogue speaker 'unknown_char'">unknown_char</warning> "Hello world!"
                return
            """.trimIndent()
        )
        myFixture.checkHighlighting(true, false, false)
    }

    fun testDefinedSpeakerInSameFileProducesNoWarning() {
        myFixture.configureByText(
            "script.rpy",
            """
            define e = Character("Eileen")
            default m = Character("Mark")
            $ p = Character("Player")

            label start:
                e "Hello Eileen"
                m "Hello Mark"
                p "Hello Player"
                return
            """.trimIndent()
        )
        myFixture.checkHighlighting(true, false, false)
    }

    fun testDefinedSpeakerAcrossFilesProducesNoWarning() {
        myFixture.addFileToProject(
            "characters.rpy",
            """
            define alice = Character("Alice")
            """.trimIndent()
        )

        myFixture.configureByText(
            "script.rpy",
            """
            label start:
                alice "Hi there from another file!"
                return
            """.trimIndent()
        )
        myFixture.checkHighlighting(true, false, false)
    }

    fun testWhitelistedBuiltInSpeakersProduceNoWarning() {
        myFixture.configureByText(
            "script.rpy",
            """
            label start:
                narrator "Once upon a time..."
                extend " it continued."
                centered "The Middle"
                vcentered "Vertical Middle"
                adv "Adventure mode"
                nvl "NVL mode dialogue"
                alt "TTS Alternate text"
                name_only "Name text"
                return
            """.trimIndent()
        )
        myFixture.checkHighlighting(true, false, false)
    }

    fun testDefineCharacterQuickFix() {
        myFixture.configureByText(
            "script.rpy",
            """
            label start:
                hero<caret> "I am ready!"
                return
            """.trimIndent()
        )
        val intention = myFixture.findSingleIntention("Define character 'define hero = Character(\"Hero\")'")
        assertNotNull(intention)
        myFixture.launchAction(intention)

        val text = myFixture.file.text
        assertTrue("File should now contain character definition:", text.contains("define hero = Character(\"Hero\")"))
        myFixture.checkHighlighting(true, false, false)
    }

    fun testDefineVariableQuickFix() {
        myFixture.configureByText(
            "script.rpy",
            """
            label start:
                flag<caret> "Dialogue from variable"
                return
            """.trimIndent()
        )
        val intention = myFixture.findSingleIntention("Define variable 'default flag = False'")
        assertNotNull(intention)
        myFixture.launchAction(intention)

        val text = myFixture.file.text
        assertTrue("File should now contain variable definition:", text.contains("default flag = False"))
        myFixture.checkHighlighting(true, false, false)
    }
}
