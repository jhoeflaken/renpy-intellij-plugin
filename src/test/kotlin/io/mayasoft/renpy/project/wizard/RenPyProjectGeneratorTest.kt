package io.mayasoft.renpy.project.wizard

import com.intellij.openapi.vfs.VfsUtil
import com.intellij.platform.DirectoryProjectGenerator
import com.intellij.testFramework.fixtures.BasePlatformTestCase
import io.mayasoft.renpy.RenPyIcons

class RenPyProjectGeneratorTest : BasePlatformTestCase() {

    fun testGeneratorIsRegistered() {
        val extensionArea = com.intellij.openapi.application.ApplicationManager.getApplication().extensionArea
        val ep = extensionArea.getExtensionPointIfRegistered<DirectoryProjectGenerator<*>>("com.intellij.directoryProjectGenerator")
        val renpyGenerator = ep?.extensions?.filterIsInstance<RenPyProjectGenerator>()?.firstOrNull()

        assertNotNull("RenPyProjectGenerator should be registered as directoryProjectGenerator", renpyGenerator)
        assertEquals("Ren'Py Visual Novel", renpyGenerator?.name)
        assertEquals(RenPyIcons.PROJECT, renpyGenerator?.logo)
        assertNotNull(renpyGenerator?.createPeer())
    }

    fun testGenerateStandardVisualNovelProject() {
        val rootDir = myFixture.tempDirFixture.findOrCreateDir("standard_vn_project")
        val settings = RenPyProjectSettings(
            gameTitle = "Echoes of Destiny",
            author = "Storyteller Studios",
            template = RenPyProjectTemplate.STANDARD_VN
        )

        RenPyProjectScaffolder.generateProjectStructure(rootDir, settings)

        // Check root files
        val readme = rootDir.findChild("README.md")
        assertNotNull("README.md should be created", readme)
        val readmeText = VfsUtil.loadText(readme!!)
        assertTrue(readmeText.contains("Echoes of Destiny"))
        assertTrue(readmeText.contains("Author: Storyteller Studios"))

        val gitignore = rootDir.findChild(".gitignore")
        assertNotNull(".gitignore should be created", gitignore)
        val gitignoreText = VfsUtil.loadText(gitignore!!)
        assertTrue(gitignoreText.contains("game/saves/"))
        assertTrue(gitignoreText.contains("*.rpyc"))

        // Check game directory
        val gameDir = rootDir.findChild("game")
        assertNotNull("game directory should be created", gameDir)

        // Check standard subfolders
        assertNotNull("images folder should exist", gameDir?.findChild("images"))
        assertNotNull("audio folder should exist", gameDir?.findChild("audio"))
        assertNotNull("gui folder should exist", gameDir?.findChild("gui"))
        assertNotNull("tl folder should exist", gameDir?.findChild("tl"))

        // Check standard scripts
        val scriptRpy = gameDir?.findChild("script.rpy")
        assertNotNull("script.rpy should exist", scriptRpy)
        val scriptText = VfsUtil.loadText(scriptRpy!!)
        assertTrue(scriptText.contains("label start:"))
        assertTrue(scriptText.contains("Echoes of Destiny"))

        val optionsRpy = gameDir.findChild("options.rpy")
        assertNotNull("options.rpy should exist", optionsRpy)
        val optionsText = VfsUtil.loadText(optionsRpy!!)
        assertTrue(optionsText.contains("define config.name = _(\"Echoes of Destiny\")"))
        assertTrue(optionsText.contains("define build.name = \"echoes_of_destiny\""))

        val screensRpy = gameDir.findChild("screens.rpy")
        assertNotNull("screens.rpy should exist", screensRpy)
        val screensText = VfsUtil.loadText(screensRpy!!)
        assertTrue(screensText.contains("screen say(who, what):"))

        val guiRpy = gameDir.findChild("gui.rpy")
        assertNotNull("gui.rpy should exist", guiRpy)
        val guiText = VfsUtil.loadText(guiRpy!!)
        assertTrue(guiText.contains("gui.init("))
        assertTrue(guiText.contains("gui.accent_color"))

        // Check GUI image assets
        val guiDir = gameDir.findChild("gui")
        assertNotNull("gui directory should exist", guiDir)
        assertNotNull("main_menu.png should exist in gui/", guiDir?.findChild("main_menu.png"))
        assertNotNull("window_icon.png should exist in gui/", guiDir?.findChild("window_icon.png"))
        assertNotNull("button/ choice_hover_background.png should exist", guiDir?.findChild("button")?.findChild("choice_hover_background.png"))

        // Verify PSI parsing and indexing
        val psiFile = com.intellij.psi.PsiManager.getInstance(project).findFile(scriptRpy)
        assertTrue("Generated script should parse as RenPyFile", psiFile is io.mayasoft.renpy.language.RenPyFile)
        assertTrue("Script text should contain start label", scriptText.contains("label start:"))
    }

    fun testGenerateMinimalGameProject() {
        val rootDir = myFixture.tempDirFixture.findOrCreateDir("minimal_project")
        val settings = RenPyProjectSettings(
            gameTitle = "Quick Short Story",
            author = "Solo Dev",
            template = RenPyProjectTemplate.MINIMAL_GAME
        )

        RenPyProjectScaffolder.generateProjectStructure(rootDir, settings)

        val gameDir = rootDir.findChild("game")
        assertNotNull(gameDir)

        assertNotNull(gameDir?.findChild("images"))
        assertNotNull(gameDir?.findChild("audio"))
        assertNull("Minimal template should not create gui folder", gameDir?.findChild("gui"))
        assertNull("Minimal template should not create tl folder", gameDir?.findChild("tl"))

        assertNotNull(gameDir?.findChild("script.rpy"))
        assertNotNull(gameDir?.findChild("options.rpy"))
        assertNull("Minimal template should not create screens.rpy", gameDir?.findChild("screens.rpy"))
        assertNull("Minimal template should not create gui.rpy", gameDir?.findChild("gui.rpy"))
    }

    fun testConfigureProjectSdkAndRunConfigs() {
        val rootDir = myFixture.tempDirFixture.findOrCreateDir("configured_project")
        val settings = RenPyProjectSettings(
            gameTitle = "Configured Game",
            author = "Dev",
            sdkPath = ""
        )

        val runManager = com.intellij.execution.RunManager.getInstance(project)
        val initialCount = runManager.allConfigurationsList.size

        RenPyProjectScaffolder.configureProjectSdkAndRunConfigs(project, rootDir, settings)

        val configs = runManager.allConfigurationsList
        assertTrue("Run configurations should be added", configs.size >= initialCount + 2)

        val runConfig = configs.find { it.name == "Run Game" } as? io.mayasoft.renpy.execution.RenPyRunConfiguration
        assertNotNull(runConfig)
        assertEquals("run", runConfig?.command)
        assertEquals(rootDir.path, runConfig?.gameDirectory)

        val lintConfig = configs.find { it.name == "Lint Project" } as? io.mayasoft.renpy.execution.RenPyRunConfiguration
        assertNotNull(lintConfig)
        assertEquals("lint", lintConfig?.command)
        assertEquals(rootDir.path, lintConfig?.gameDirectory)
    }
}
