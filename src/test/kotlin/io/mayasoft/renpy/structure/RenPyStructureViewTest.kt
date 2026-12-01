package io.mayasoft.renpy.structure

import com.intellij.testFramework.fixtures.BasePlatformTestCase
import io.mayasoft.renpy.language.RenPyFile

class RenPyStructureViewTest : BasePlatformTestCase() {

    fun testStructureViewElements() {
        val code = """
            define e = Character("Eileen")
            default points = 10
            image bg room = "room.png"

            label start:
                e "Hello!"
                jump scene_two

            screen main_menu():
                frame:
                    text "Title"

            transform bounce:
                yoffset 0
                linear 0.5 yoffset -20

            translate spanish start_a123:
                e "¡Hola!"
        """.trimIndent()

        val file = myFixture.configureByText("script.rpy", code) as RenPyFile
        val model = RenPyStructureViewModel(file, myFixture.editor)
        val root = model.root as RenPyStructureViewElement
        val children = root.children.map { (it as RenPyStructureViewElement).presentation.presentableText }
        assertTrue(children.contains("e"))
        assertTrue(children.contains("points"))
        assertTrue(children.contains("bg room"))
        assertTrue(children.contains("start"))
        assertTrue(children.contains("main_menu"))
        assertTrue(children.contains("bounce"))
        assertTrue(children.any { it?.contains("spanish") == true })
    }
}
