package io.mayasoft.renpy.project.wizard

import com.intellij.execution.RunManager
import com.intellij.facet.ui.ValidationResult
import com.intellij.openapi.module.Module
import com.intellij.openapi.project.Project
import com.intellij.openapi.vfs.VfsUtil
import com.intellij.openapi.vfs.VirtualFile
import com.intellij.platform.DirectoryProjectGenerator
import com.intellij.platform.ProjectGeneratorPeer
import io.mayasoft.renpy.RenPyIcons
import io.mayasoft.renpy.execution.RenPyRunConfiguration
import io.mayasoft.renpy.execution.RenPyRunConfigurationType
import io.mayasoft.renpy.project.sdk.RenPyProjectSdkSettings
import io.mayasoft.renpy.project.sdk.RenPySdkUtil
import javax.swing.Icon

class RenPyProjectGenerator : DirectoryProjectGenerator<RenPyProjectSettings> {

    override fun getName(): String = "Ren'Py Visual Novel"

    override fun getLogo(): Icon = RenPyIcons.PROJECT

    override fun createPeer(): ProjectGeneratorPeer<RenPyProjectSettings> = RenPyProjectGeneratorPeer()

    override fun validate(baseDirPath: String): ValidationResult = ValidationResult.OK

    override fun generateProject(project: Project, baseDir: VirtualFile, settings: RenPyProjectSettings, module: Module) {
        generateProjectStructure(baseDir, settings)
        configureProjectSdkAndRunConfigs(project, baseDir, settings)
    }

    companion object {
        fun configureProjectSdkAndRunConfigs(project: Project, baseDir: VirtualFile, settings: RenPyProjectSettings) {
            if (settings.sdkPath.isNotBlank() && RenPySdkUtil.isValidRenPySdk(settings.sdkPath)) {
                RenPyProjectSdkSettings.getInstance(project).sdkPath = settings.sdkPath
            }

            val runManager = RunManager.getInstance(project)
            val type = RenPyRunConfigurationType.getInstance()

            val runSettings = runManager.createConfiguration("Run Game", type.runGameFactory)
            val runConfig = runSettings.configuration as RenPyRunConfiguration
            runConfig.gameDirectory = baseDir.path
            runConfig.command = "run"
            if (settings.sdkPath.isNotBlank()) {
                runConfig.sdkPath = settings.sdkPath
            }
            runManager.addConfiguration(runSettings)
            runManager.selectedConfiguration = runSettings

            val lintSettings = runManager.createConfiguration("Lint Project", type.lintProjectFactory)
            val lintConfig = lintSettings.configuration as RenPyRunConfiguration
            lintConfig.gameDirectory = baseDir.path
            lintConfig.command = "lint"
            if (settings.sdkPath.isNotBlank()) {
                lintConfig.sdkPath = settings.sdkPath
            }
            runManager.addConfiguration(lintSettings)
        }
        fun generateProjectStructure(baseDir: VirtualFile, settings: RenPyProjectSettings) {
            com.intellij.openapi.application.WriteAction.run<Throwable> {
                val gameDir = VfsUtil.createDirectoryIfMissing(baseDir, "game") ?: return@run

                // Asset folders
                VfsUtil.createDirectoryIfMissing(gameDir, "images")
                VfsUtil.createDirectoryIfMissing(gameDir, "audio")
                if (settings.template == RenPyProjectTemplate.STANDARD_VN) {
                    VfsUtil.createDirectoryIfMissing(gameDir, "gui")
                    VfsUtil.createDirectoryIfMissing(gameDir, "tl")
                }

                // script.rpy
                val scriptFile = gameDir.findOrCreateChildData(this, "script.rpy")
                val scriptContent = """
# Ren'Py main script for ${settings.gameTitle}
# Author: ${settings.author}

define e = Character("Eileen", color="#c8ffc8")

label start:
    scene bg room
    show eileen happy

    e "Welcome to ${settings.gameTitle}!"
    e "Created with Ren'Py."

    return
""".trimIndent()
                VfsUtil.saveText(scriptFile, scriptContent)

                // options.rpy
                val optionsFile = gameDir.findOrCreateChildData(this, "options.rpy")
                val buildName = settings.gameTitle.lowercase().replace(" ", "_").replace(Regex("[^a-z0-9_]"), "").ifEmpty { "my_game" }
                val optionsContent = """
# Configuration options for ${settings.gameTitle}

define config.name = _("${settings.gameTitle}")
define gui.show_name = True
define config.version = "1.0"
define build.name = "$buildName"
define config.has_sound = True
define config.has_music = True
define config.has_voice = True
""".trimIndent()
                VfsUtil.saveText(optionsFile, optionsContent)

                if (settings.template == RenPyProjectTemplate.STANDARD_VN) {
                    // screens.rpy
                    val screensFile = gameDir.findOrCreateChildData(this, "screens.rpy")
                    val screensContent = """
# Screen definitions for ${settings.gameTitle}

screen say(who, what):
    style_prefix "say"
    window:
        id "window"
        if who is not None:
            window:
                id "namebox"
                style "namebox"
                text who id "who"
        text what id "what"
""".trimIndent()
                    VfsUtil.saveText(screensFile, screensContent)

                    // gui.rpy
                    val guiFile = gameDir.findOrCreateChildData(this, "gui.rpy")
                    val guiContent = """
# GUI initialization for ${settings.gameTitle}

init -2:
    define gui.init = True
    define gui.accent_color = '#0099cc'
    define gui.idle_color = '#888888'
    define gui.hover_color = '#ffffff'
    define gui.selected_color = '#ffffff'
    define gui.text_color = '#ffffff'
""".trimIndent()
                    VfsUtil.saveText(guiFile, guiContent)
                }

                // README.md
                val readmeFile = baseDir.findOrCreateChildData(this, "README.md")
                val readmeContent = """
# ${settings.gameTitle}

Author: ${settings.author}

## About
This is a Visual Novel developed with Ren'Py.

## Getting Started
1. Open the project in your Ren'Py Launcher or IDE.
2. Run the game from `game/script.rpy`.
""".trimIndent()
                VfsUtil.saveText(readmeFile, readmeContent)

                // .gitignore
                val gitignoreFile = baseDir.findOrCreateChildData(this, ".gitignore")
                val gitignoreContent = """
# Ren'Py generated bytecode and cache
game/cache/
game/saves/
*.rpyc
*.rpyb
*.rpymc
errors.txt
log.txt
traceback.txt

# IDE files
.idea/
*.iml
""".trimIndent()
                VfsUtil.saveText(gitignoreFile, gitignoreContent)
            }
        }
    }
}
