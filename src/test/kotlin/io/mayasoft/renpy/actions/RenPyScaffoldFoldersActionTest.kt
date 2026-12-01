package io.mayasoft.renpy.actions

import com.intellij.openapi.actionSystem.ActionManager
import com.intellij.testFramework.fixtures.BasePlatformTestCase

class RenPyScaffoldFoldersActionTest : BasePlatformTestCase() {

    fun testActionIsRegistered() {
        val action = ActionManager.getInstance().getAction("RenPy.ScaffoldFolders")
        assertNotNull("RenPy.ScaffoldFolders action should be registered in plugin.xml", action)
        assertTrue(action is RenPyScaffoldFoldersAction)
    }

    fun testScaffoldFoldersFromProjectRoot() {
        val rootDir = myFixture.tempDirFixture.findOrCreateDir("unstructured_project")
        val created = RenPyScaffoldFoldersAction.scaffoldFolders(rootDir)

        assertTrue(created.isNotEmpty())
        val gameDir = rootDir.findChild("game")
        assertNotNull("game directory must be created", gameDir)
        assertNotNull("images must be created", gameDir?.findChild("images"))
        assertNotNull("audio must be created", gameDir?.findChild("audio"))
        assertNotNull("gui must be created", gameDir?.findChild("gui"))
        assertNotNull("tl must be created", gameDir?.findChild("tl"))
    }

    fun testScaffoldFoldersInsideGameDirectory() {
        val gameDir = myFixture.tempDirFixture.findOrCreateDir("existing_project/game")

        val created = RenPyScaffoldFoldersAction.scaffoldFolders(gameDir)
        assertTrue(created.isNotEmpty())
        assertNotNull("images must be created", gameDir.findChild("images"))
        assertNotNull("audio must be created", gameDir.findChild("audio"))
        assertNotNull("gui must be created", gameDir.findChild("gui"))
        assertNotNull("tl must be created", gameDir.findChild("tl"))
    }
}
