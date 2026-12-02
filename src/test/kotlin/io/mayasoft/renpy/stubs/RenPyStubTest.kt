package io.mayasoft.renpy.stubs

import com.intellij.testFramework.fixtures.BasePlatformTestCase

class RenPyStubTest : BasePlatformTestCase() {

    fun testStubGeneratorContainsCoreClassesAndFunctions() {
        val renpyPyi = RenPyStubGenerator.generateRenPyPyi()
        assertNotNull(renpyPyi)
        assertTrue(renpyPyi.contains("class Character:"))
        assertTrue(renpyPyi.contains(":param name: The name of the character to display in dialogue."))
        assertTrue(renpyPyi.contains(":see: https://www.renpy.org/doc/html/dialogue.html#Character"))
        assertTrue(renpyPyi.contains("class DynamicCharacter(Character):"))
        assertTrue(renpyPyi.contains("class Dissolve:"))
        assertTrue(renpyPyi.contains(":see: https://www.renpy.org/doc/html/transitions.html#Dissolve"))
        assertTrue(renpyPyi.contains("class Fade:"))
        assertTrue(renpyPyi.contains("def pause("))
        assertTrue(renpyPyi.contains(":see: https://www.renpy.org/doc/html/other.html#renpy.pause"))
        assertTrue(renpyPyi.contains("def jump("))
        assertTrue(renpyPyi.contains("def call("))
        assertTrue(renpyPyi.contains("def notify("))
        assertTrue(renpyPyi.contains("music: _MusicModule"))
        assertTrue(renpyPyi.contains(":see: https://www.renpy.org/doc/html/audio.html#renpy.music.play"))
        assertTrue(renpyPyi.contains("config: _Config"))
        assertTrue(renpyPyi.contains("gui: _Gui"))
        assertTrue(renpyPyi.contains("preferences: _Preferences"))
        assertTrue(renpyPyi.contains("persistent: _Persistent"))

        val storePyi = RenPyStubGenerator.generateStorePyi()
        assertNotNull(storePyi)
        assertTrue(storePyi.contains("import renpy"))
        assertTrue(storePyi.contains("from renpy import Character"))
    }

    fun testStubRootsProviderReturnsLibrary() {
        val provider = RenPyStubRootsProvider()
        val libraries = provider.getAdditionalProjectLibraries(myFixture.project)
        assertNotNull(libraries)
        assertFalse("Synthetic stub library should not be empty", libraries.isEmpty())
        val lib = libraries.first()
        val sourceRoots = lib.sourceRoots
        assertFalse("Source roots should contain stub directory", sourceRoots.isEmpty())
        val root = sourceRoots.first()
        val renpyDir = root.findChild("renpy")
        assertNotNull("Should contain renpy stub directory", renpyDir)
        val initPyi = renpyDir?.findChild("__init__.pyi")
        assertNotNull("Should contain __init__.pyi", initPyi)
    }
}
