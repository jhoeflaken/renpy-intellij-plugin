package io.mayasoft.renpy.inspections

import com.intellij.testFramework.fixtures.BasePlatformTestCase

class RenPyInspectionsTest : BasePlatformTestCase() {

    override fun setUp() {
        super.setUp()
        myFixture.enableInspections(
            RenPyUnresolvedLabelInspection::class.java,
            RenPyDuplicateLabelInspection::class.java
        )
    }

    fun testUnresolvedLabelInspection() {
        myFixture.configureByText(
            "script.rpy",
            """
                label start:
                    jump <warning descr="Unresolved label 'non_existent_label'">non_existent_label</warning>
            """.trimIndent()
        )
        myFixture.checkHighlighting(true, false, false)
    }

    fun testResolvedLabelInspectionHasNoWarning() {
        myFixture.configureByText(
            "script.rpy",
            """
                label start:
                    jump existing_label

                label existing_label:
                    return
            """.trimIndent()
        )
        myFixture.checkHighlighting(true, false, false)
    }

    fun testDuplicateLabelInspection() {
        val file = myFixture.configureByText(
            "script.rpy",
            """
                label <warning descr="Duplicate label 'duplicate_label'">duplicate_label</warning>:
                    pass

                label <warning descr="Duplicate label 'duplicate_label'">duplicate_label</warning>:
                    return
            """.trimIndent()
        )
        try {
            myFixture.checkHighlighting()
        } catch (e: org.junit.ComparisonFailure) {
            println("EXPECTED:\n" + e.expected)
            println("ACTUAL:\n" + e.actual)
            throw e
        }
    }

    fun testCreateLabelQuickFix() {
        myFixture.configureByText(
            "script.rpy",
            """
                label start:
                    jump missing_target<caret>
            """.trimIndent()
        )
        val intention = myFixture.findSingleIntention("Create label 'missing_target'")
        assertNotNull(intention)
        myFixture.launchAction(intention)
        val text = myFixture.file.text
        assertTrue(text.contains("label missing_target:"))
    }
}
