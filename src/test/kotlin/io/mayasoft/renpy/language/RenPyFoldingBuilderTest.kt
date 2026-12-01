package io.mayasoft.renpy.language

import com.intellij.openapi.editor.Document
import com.intellij.psi.PsiDocumentManager
import com.intellij.psi.PsiFile
import com.intellij.testFramework.fixtures.BasePlatformTestCase

class RenPyFoldingBuilderTest : BasePlatformTestCase() {

    fun testLabelAndControlFlowFolding() {
        val code = """
            # Header line 1
            # Header line 2
            label start:
                "Hello world"
                if is_ready:
                    "Ready"
                menu:
                    "Choice A":
                        jump route_a
                    "Choice B":
                        jump route_b
            python:
                x = 10
                y = 20
        """.trimIndent()

        val file = myFixture.configureByText("script.rpy", code)
        val document = myFixture.editor.document
        val foldingBuilder = RenPyFoldingBuilder()
        val regions = foldingBuilder.buildFoldRegions(file, document, false)

        assertNotEmpty(regions.toList())

        // Check that multi-line comment region is created
        val commentRegion = regions.firstOrNull { foldingBuilder.getPlaceholderText(it.element) == "# ..." }
        assertNotNull("Expected comment folding region", commentRegion)
        val commentText = document.getText(commentRegion!!.range)
        assertTrue(commentText.contains("Header line 1"))
        assertTrue(commentText.contains("Header line 2"))

        // Check that label statement folding region is created
        val labelRegion = regions.firstOrNull {
            it.element.psi is io.mayasoft.renpy.psi.RenPyLabelStatement
        }
        assertNotNull("Expected label folding region", labelRegion)
        assertEquals("...", foldingBuilder.getPlaceholderText(labelRegion!!.element))

        // Check that menu statement folding region is created
        val menuRegion = regions.firstOrNull {
            it.element.psi is io.mayasoft.renpy.psi.RenPyMenuStatement
        }
        assertNotNull("Expected menu folding region", menuRegion)

        // Check that python statement folding region is created
        val pythonRegion = regions.firstOrNull {
            it.element.psi is io.mayasoft.renpy.psi.RenPyPythonStatement
        }
        assertNotNull("Expected python folding region", pythonRegion)
    }

    fun testDisplayAndAtlBlockFolding() {
        val code = """
            image eileen animated:
                "eileen_blink1.png"
                pause 0.2
                "eileen_blink2.png"
            label start:
                scene bg space:
                    zoom 2.0
                    linear 5.0 zoom 1.0
                show eileen happy:
                    alpha 0.0
                    easein 1.0 alpha 1.0
                return
        """.trimIndent()

        val file = myFixture.configureByText("script.rpy", code)
        val document = myFixture.editor.document
        val foldingBuilder = RenPyFoldingBuilder()
        val regions = foldingBuilder.buildFoldRegions(file, document, false)

        val imageRegion = regions.firstOrNull { it.element.psi is io.mayasoft.renpy.psi.RenPyImageStatement }
        assertNotNull("Expected image folding region", imageRegion)

        val sceneRegion = regions.firstOrNull { it.element.psi is io.mayasoft.renpy.psi.RenPySceneStatement }
        assertNotNull("Expected scene folding region", sceneRegion)

        val showRegion = regions.firstOrNull { it.element.psi is io.mayasoft.renpy.psi.RenPyShowStatement }
        assertNotNull("Expected show folding region", showRegion)
    }

    fun testScreenAndTransformFolding() {
        val code = """
            screen main_menu():
                frame:
                    vbox:
                        textbutton "Start" action Start()
                        textbutton "Quit" action Quit()
            transform custom_move(start_x, end_x=1.0):
                xpos start_x
                linear 2.0 xpos end_x
                repeat
        """.trimIndent()

        val file = myFixture.configureByText("screens.rpy", code)
        val document = myFixture.editor.document
        val foldingBuilder = RenPyFoldingBuilder()
        val regions = foldingBuilder.buildFoldRegions(file, document, false)

        val screenRegion = regions.firstOrNull { it.element.psi is io.mayasoft.renpy.psi.RenPyScreenStatement }
        assertNotNull("Expected screen folding region", screenRegion)

        val transformRegion = regions.firstOrNull { it.element.psi is io.mayasoft.renpy.psi.RenPyTransformStatement }
        assertNotNull("Expected transform folding region", transformRegion)
    }

    fun testTranslationBlockFolding() {
        val code = """
            translate spanish start_a123b456:
                # e "Hello!"
                e "¡Hola!"
                jump next_scene

            translate spanish strings:
                old "Start Game"
                new "Comenzar Juego"
                old "Quit"
                new "Salir"
        """.trimIndent()

        val file = myFixture.configureByText("script.rpy", code)
        val document = myFixture.editor.document
        val foldingBuilder = RenPyFoldingBuilder()
        val regions = foldingBuilder.buildFoldRegions(file, document, false)

        val translateRegions = regions.filter { it.element.psi is io.mayasoft.renpy.psi.RenPyTranslateStatement }
        assertEquals("Expected 2 translation folding regions", 2, translateRegions.size)
    }

    fun testSingleLineStatementsAreNotFolded() {
        val code = "label start: return\n"
        val file = myFixture.configureByText("script.rpy", code)
        val document = myFixture.editor.document
        val foldingBuilder = RenPyFoldingBuilder()
        val regions = foldingBuilder.buildFoldRegions(file, document, false)

        assertEmpty(regions.toList())
    }
}
