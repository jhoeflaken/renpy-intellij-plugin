package io.mayasoft.renpy.catalog

import com.intellij.testFramework.fixtures.BasePlatformTestCase

class RenPyBuiltInCatalogTest : BasePlatformTestCase() {

    fun testCatalogFindEntries() {
        val character = RenPyBuiltInCatalog.find("Character")
        assertNotNull(character)
        assertEquals("Built-in Class", character!!.category)
        assertTrue(character.parameters.any { it.name == "name" })
        assertTrue(character.parameters.any { it.name == "color" })
        assertTrue(character.parameters.any { it.name == "what_prefix" })

        val pause = RenPyBuiltInCatalog.find("renpy.pause")
        assertNotNull(pause)
        assertEquals("API Function", pause!!.category)

        val musicPlay = RenPyBuiltInCatalog.find("renpy.music.play")
        assertNotNull(musicPlay)
        assertTrue(musicPlay!!.parameters.any { it.name == "channel" })

        val configName = RenPyBuiltInCatalog.find("config.name")
        assertNotNull(configName)
        assertEquals("Config Variable", configName!!.category)

        val boldTag = RenPyBuiltInCatalog.find("{b}")
        assertNotNull(boldTag)
        assertEquals("Text Tag", boldTag!!.category)
    }

    fun testCharacterParameterCompletion() {
        myFixture.configureByText(
            "script.rpy",
            "define e = Character(\"Eileen\", <caret>)\n"
        )

        val elements = myFixture.completeBasic()
        val lookupStrings = myFixture.lookupElementStrings ?: elements?.map { it.lookupString } ?: emptyList()

        assertTrue(lookupStrings.contains("color=") || lookupStrings.contains("color"))
        assertTrue(lookupStrings.contains("image=") || lookupStrings.contains("image"))
        assertTrue(lookupStrings.contains("what_prefix=") || lookupStrings.contains("what_prefix"))
        assertTrue(lookupStrings.contains("what_suffix=") || lookupStrings.contains("what_suffix"))
        assertTrue(lookupStrings.contains("who_color=") || lookupStrings.contains("who_color"))
    }

    fun testRenPyFunctionsCompletion() {
        myFixture.configureByText(
            "script.rpy",
            "\$ renpy.<caret>\n"
        )

        val elements = myFixture.completeBasic()
        val lookupStrings = myFixture.lookupElementStrings ?: elements?.map { it.lookupString } ?: emptyList()

        assertTrue(lookupStrings.contains("pause") || lookupStrings.contains("renpy.pause"))
        assertTrue(lookupStrings.contains("jump") || lookupStrings.contains("renpy.jump"))
        assertTrue(lookupStrings.contains("notify") || lookupStrings.contains("renpy.notify"))
    }

    fun testTextTagCompletion() {
        myFixture.configureByText(
            "script.rpy",
            "\"Hello {<caret>world\"\n"
        )

        myFixture.completeBasic()
        val lookupStrings = myFixture.lookupElementStrings ?: emptyList()

        assertTrue(lookupStrings.contains("{b}") || lookupStrings.contains("b"))
        assertTrue(lookupStrings.contains("{i}") || lookupStrings.contains("i"))
        assertTrue(lookupStrings.contains("{color}") || lookupStrings.contains("color"))
    }
}
