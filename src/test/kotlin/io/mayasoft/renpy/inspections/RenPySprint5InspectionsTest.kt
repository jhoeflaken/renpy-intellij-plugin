package io.mayasoft.renpy.inspections

import com.intellij.testFramework.fixtures.BasePlatformTestCase

class RenPySprint5InspectionsTest : BasePlatformTestCase() {

    override fun setUp() {
        super.setUp()
        myFixture.enableInspections(
            RenPyUnresolvedScreenInspection::class.java,
            RenPyUnresolvedAssetInspection::class.java
        )
    }

    fun testUnresolvedScreenInspection() {
        myFixture.configureByText(
            "script.rpy",
            """
            label start:
                call screen <warning descr="Unresolved screen 'missing_screen'">missing_screen</warning>
                return
            """.trimIndent()
        )
        myFixture.checkHighlighting(true, false, false)
    }

    fun testCreateScreenQuickFix() {
        myFixture.configureByText(
            "script.rpy",
            """
            label start:
                call screen missing_screen<caret>
                return
            """.trimIndent()
        )
        val intention = myFixture.findSingleIntention("Create screen 'missing_screen'")
        assertNotNull(intention)
        myFixture.launchAction(intention)

        val text = myFixture.file.text
        assertTrue("File should now contain screen missing_screen():", text.contains("screen missing_screen():"))
    }

    fun testUnresolvedAssetInspection() {
        myFixture.addFileToProject("game/audio/existing.ogg", "audio")
        myFixture.addFileToProject("game/images/existing.png", "image")

        myFixture.configureByText(
            "script.rpy",
            """
            image good = "images/existing.png"
            image bad = <warning descr="Unresolved Ren'Py image asset 'images/missing_bg.png'">"images/missing_bg.png"</warning>
            
            label start:
                play music "audio/existing.ogg"
                play sound <warning descr="Unresolved Ren'Py audio asset 'audio/missing_sfx.mp3'">"audio/missing_sfx.mp3"</warning>
                return
            """.trimIndent()
        )
        myFixture.checkHighlighting(true, false, false)
    }
}
