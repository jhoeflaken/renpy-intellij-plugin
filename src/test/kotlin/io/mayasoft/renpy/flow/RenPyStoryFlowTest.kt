package io.mayasoft.renpy.flow

import com.intellij.testFramework.fixtures.BasePlatformTestCase
import io.mayasoft.renpy.language.RenPyFile

class RenPyStoryFlowTest : BasePlatformTestCase() {

    fun testBuildStoryFlowGraph() {
        val file = myFixture.configureByText(
            "script.rpy",
            """
            label start:
                "Welcome to the story!"
                jump chapter_1
                
            label chapter_1:
                "Choose your destiny:"
                menu:
                    "Fight the dragon":
                        jump battle_dragon
                    "Run away safely":
                        jump flee_scene
                        
            label battle_dragon:
                call calculate_damage
                "You won!"
                return
                
            label flee_scene:
                "You survived."
                return
                
            label calculate_damage:
                "Calculating..."
                return
            """.trimIndent()
        ) as RenPyFile

        val graph = RenPyStoryFlowBuilder.buildFromFile(file)
        assertNotNull(graph)
        assertTrue(graph.nodes.size >= 5)

        val nodeIds = graph.nodes.map { it.id }
        assertTrue(nodeIds.contains("label_start"))
        assertTrue(nodeIds.contains("label_chapter_1"))
        assertTrue(nodeIds.contains("label_battle_dragon"))
        assertTrue(nodeIds.contains("label_flee_scene"))
        assertTrue(nodeIds.contains("label_calculate_damage"))

        val mermaid = graph.toMermaid()
        assertTrue(mermaid.contains("graph TD"))
        assertTrue(mermaid.contains("label_start"))
        assertTrue(mermaid.contains("label_chapter_1"))
        assertTrue(mermaid.contains("Fight the dragon"))

        val dot = graph.toDot()
        assertTrue(dot.contains("digraph StoryFlow"))
        assertTrue(dot.contains("label_start"))
        assertTrue(dot.contains("label_chapter_1"))

        val outline = graph.toOutline()
        assertTrue(outline.contains("Ren'Py Story Flow Outline"))
        assertTrue(outline.contains("label start"))
        assertTrue(outline.contains("JUMP"))
    }

    fun testBuildStoryFlowFromMultipleFiles() {
        myFixture.addFileToProject(
            "game/chapter2.rpy",
            """
            label chapter_2:
                "Chapter 2 begins"
                jump ending
                
            label ending:
                "The End"
                return
            """.trimIndent()
        )

        myFixture.addFileToProject(
            "game/script.rpy",
            """
            label start:
                jump chapter_2
            """.trimIndent()
        )

        val graph = RenPyStoryFlowBuilder.buildFromProject(project)
        assertNotNull(graph)
        val nodeIds = graph.nodes.map { it.id }
        assertTrue(nodeIds.contains("label_start"))
        assertTrue(nodeIds.contains("label_chapter_2"))
        assertTrue(nodeIds.contains("label_ending"))
    }

    fun testScreenLabelDisplayablesAreExcludedFromStoryFlow() {
        val file = myFixture.configureByText(
            "screens.rpy",
            """
            screen game_menu(title, scroll=None):
                vbox:
                    label title
                    label "[config.name!t]"
                    label _("Enter")
                    label _("Left Click")
                    label "Static Title"
                    
            label start:
                "Game starts here."
                jump chapter_1
                
            label chapter_1:
                "Chapter 1."
                return
            """.trimIndent()
        ) as RenPyFile

        val graph = RenPyStoryFlowBuilder.buildFromFile(file)
        assertNotNull(graph)
        val nodeIds = graph.nodes.map { it.id }
        assertTrue(nodeIds.contains("label_start"))
        assertTrue(nodeIds.contains("label_chapter_1"))
        assertFalse("Should not include in-screen translation label _", nodeIds.contains("label__"))
        assertFalse("Should not include title label displayable", nodeIds.contains("label_title"))
        assertEquals(2, graph.nodes.size)
    }
}
