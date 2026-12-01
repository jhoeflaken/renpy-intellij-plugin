package io.mayasoft.renpy.inspections

import com.intellij.testFramework.fixtures.BasePlatformTestCase

class RenPyUnreachableLabelInspectionTest : BasePlatformTestCase() {

    override fun setUp() {
        super.setUp()
        myFixture.enableInspections(RenPyUnreachableLabelInspection::class.java)
    }

    fun testUnreachableLabelWarning() {
        myFixture.configureByText(
            "script.rpy",
            """
            label start:
                "Welcome to the game"
                jump reachable_label
                
            label reachable_label:
                "I am reachable"
                return
                
            label <warning descr="Label 'lonely_orphan' is never jumped to or called (unreachable/unused)">lonely_orphan</warning>:
                "Nobody calls me"
                return
            """.trimIndent()
        )
        myFixture.checkHighlighting(true, false, false)
    }

    fun testStandardEntryPointsAreNotWarned() {
        myFixture.configureByText(
            "lifecycle.rpy",
            """
            label start:
                return
                
            label splashscreen:
                return
                
            label main_menu:
                return
                
            label after_load:
                return
            """.trimIndent()
        )
        myFixture.checkHighlighting(true, false, false)
    }

    fun testSafeDeleteUnusedLabelQuickFix() {
        myFixture.configureByText(
            "test_delete.rpy",
            """
            label start:
                "Start game"
                
            label dead_label:
                "Dead code"
            """.trimIndent()
        )

        val quickFixes = myFixture.getAllQuickFixes()
        val deleteFix = quickFixes.firstOrNull { it.familyName == "Delete unused label" }
        assertNotNull("Should provide 'Safe delete label' quick fix", deleteFix)

        myFixture.launchAction(deleteFix!!)
        assertFalse(myFixture.editor.document.text.contains("label dead_label:"))
    }
}
