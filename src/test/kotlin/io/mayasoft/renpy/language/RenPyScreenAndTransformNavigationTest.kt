package io.mayasoft.renpy.language

import com.intellij.psi.PsiPolyVariantReference
import com.intellij.testFramework.fixtures.BasePlatformTestCase
import io.mayasoft.renpy.psi.RenPyScreenDeclaration
import io.mayasoft.renpy.psi.RenPyTransformDeclaration

class RenPyScreenAndTransformNavigationTest : BasePlatformTestCase() {

    fun testGoToScreenDeclarationFromCallScreen() {
        myFixture.addFileToProject(
            "screens.rpy",
            """
            screen inventory():
                frame:
                    text "Inventory"
            
            screen preferences():
                frame:
                    text "Preferences"
            """.trimIndent()
        )

        val file = myFixture.configureByText(
            "script.rpy",
            """
            label start:
                call screen inventory
                show screen preferences
                return
            """.trimIndent()
        )

        val invRef = file.findReferenceAt(file.text.indexOf("inventory")) as PsiPolyVariantReference
        val invTarget = invRef.resolve()
        assertNotNull("Screen inventory should resolve", invTarget)
        assertTrue(invTarget is RenPyScreenDeclaration)
        assertEquals("inventory", invTarget?.text)

        val prefRef = file.findReferenceAt(file.text.indexOf("preferences")) as PsiPolyVariantReference
        val prefTarget = prefRef.resolve()
        assertNotNull("Screen preferences should resolve", prefTarget)
        assertTrue(prefTarget is RenPyScreenDeclaration)
        assertEquals("preferences", prefTarget?.text)
    }

    fun testGoToTransformDeclarationFromAtClause() {
        myFixture.addFileToProject(
            "transforms.rpy",
            """
            transform bounce:
                yoffset 0
                linear 0.2 yoffset -20
                linear 0.2 yoffset 0
            
            transform custom_fade:
                alpha 0.0
                linear 1.0 alpha 1.0
            """.trimIndent()
        )

        val file = myFixture.configureByText(
            "script.rpy",
            """
            label start:
                show eileen happy at bounce
                show eileen happy at custom_fade
                return
            """.trimIndent()
        )

        val bounceRef = file.findReferenceAt(file.text.indexOf("bounce")) as PsiPolyVariantReference
        val bounceTarget = bounceRef.resolve()
        assertNotNull("Transform bounce should resolve", bounceTarget)
        assertTrue(bounceTarget is RenPyTransformDeclaration)
        assertEquals("bounce", bounceTarget?.text)

        val fadeRef = file.findReferenceAt(file.text.indexOf("custom_fade")) as PsiPolyVariantReference
        val fadeTarget = fadeRef.resolve()
        assertNotNull("Transform custom_fade should resolve", fadeTarget)
        assertTrue(fadeTarget is RenPyTransformDeclaration)
        assertEquals("custom_fade", fadeTarget?.text)
    }

    fun testScreenCompletion() {
        myFixture.addFileToProject(
            "screens.rpy",
            """
            screen load_game():
                pass
            screen save_game():
                pass
            """.trimIndent()
        )

        myFixture.configureByText(
            "script.rpy",
            """
            label start:
                call screen <caret>
            """.trimIndent()
        )

        val lookupStrings = myFixture.completeBasic().map { it.lookupString }
        assertTrue(lookupStrings.contains("load_game"))
        assertTrue(lookupStrings.contains("save_game"))
    }

    fun testTransformCompletion() {
        myFixture.addFileToProject(
            "transforms.rpy",
            """
            transform custom_spin:
                rotate 0
                linear 2.0 rotate 360
            """.trimIndent()
        )

        myFixture.configureByText(
            "script.rpy",
            """
            label start:
                show eileen at <caret>
            """.trimIndent()
        )

        val lookupStrings = myFixture.completeBasic().map { it.lookupString }
        assertTrue("Custom transform should be in completion", lookupStrings.contains("custom_spin"))
        assertTrue("Builtin transform 'left' should be in completion", lookupStrings.contains("left"))
        assertTrue("Builtin transform 'right' should be in completion", lookupStrings.contains("right"))
        assertTrue("Builtin transform 'center' should be in completion", lookupStrings.contains("center"))
    }
}
