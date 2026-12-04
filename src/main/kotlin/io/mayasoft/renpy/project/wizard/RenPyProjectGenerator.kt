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
import io.mayasoft.renpy.project.theme.RenPyColorThemeUtil
import java.awt.Color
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

        private val GUI_RESOURCE_FILES = listOf(
            "bar/bottom.png", "bar/left.png", "bar/right.png", "bar/top.png",
            "bubble.png", "frame.png", "game_menu.png", "main_menu.png",
            "namebox.png", "notify.png", "nvl.png", "textbox.png",
            "thoughtbubble.png", "window_icon.png",
            "button/check_foreground.png", "button/check_selected_foreground.png",
            "button/choice_hover_background.png", "button/choice_idle_background.png",
            "button/hover_background.png", "button/idle_background.png",
            "button/quick_hover_background.png", "button/quick_idle_background.png",
            "button/radio_foreground.png", "button/radio_selected_foreground.png",
            "button/slot_hover_background.png", "button/slot_idle_background.png",
            "overlay/confirm.png", "overlay/game_menu.png", "overlay/main_menu.png",
            "scrollbar/horizontal_hover_bar.png", "scrollbar/horizontal_hover_thumb.png",
            "scrollbar/horizontal_idle_bar.png", "scrollbar/horizontal_idle_thumb.png",
            "scrollbar/vertical_hover_bar.png", "scrollbar/vertical_hover_thumb.png",
            "scrollbar/vertical_idle_bar.png", "scrollbar/vertical_idle_thumb.png",
            "slider/horizontal_hover_bar.png", "slider/horizontal_hover_thumb.png",
            "slider/horizontal_idle_bar.png", "slider/horizontal_idle_thumb.png",
            "slider/vertical_hover_bar.png", "slider/vertical_hover_thumb.png",
            "slider/vertical_idle_bar.png", "slider/vertical_idle_thumb.png",
            "phone/bar/bottom.png", "phone/bar/left.png", "phone/bar/right.png", "phone/bar/top.png",
            "phone/button/check_foreground.png", "phone/button/check_selected_foreground.png",
            "phone/button/choice_hover_background.png", "phone/button/choice_idle_background.png",
            "phone/button/hover_background.png", "phone/button/idle_background.png",
            "phone/button/radio_foreground.png", "phone/button/radio_selected_foreground.png",
            "phone/button/slot_hover_background.png", "phone/button/slot_idle_background.png",
            "phone/nvl.png", "phone/textbox.png",
            "phone/overlay/game_menu.png", "phone/overlay/main_menu.png",
            "phone/scrollbar/horizontal_hover_bar.png", "phone/scrollbar/horizontal_hover_thumb.png",
            "phone/scrollbar/horizontal_idle_bar.png", "phone/scrollbar/horizontal_idle_thumb.png",
            "phone/scrollbar/vertical_hover_bar.png", "phone/scrollbar/vertical_hover_thumb.png",
            "phone/scrollbar/vertical_idle_bar.png", "phone/scrollbar/vertical_idle_thumb.png",
            "phone/slider/horizontal_hover_bar.png", "phone/slider/horizontal_hover_thumb.png",
            "phone/slider/horizontal_idle_bar.png", "phone/slider/horizontal_idle_thumb.png",
            "phone/slider/vertical_hover_bar.png", "phone/slider/vertical_hover_thumb.png",
            "phone/slider/vertical_idle_bar.png", "phone/slider/vertical_idle_thumb.png"
        )

        private val TINT_TARGETS = setOf(
            "bar/left.png", "bar/top.png",
            "button/hover_background.png", "button/choice_hover_background.png", "button/slot_hover_background.png",
            "slider/horizontal_hover_bar.png", "slider/vertical_hover_bar.png", "slider/horizontal_hover_thumb.png", "slider/vertical_hover_thumb.png",
            "scrollbar/horizontal_hover_bar.png", "scrollbar/vertical_hover_bar.png", "scrollbar/horizontal_hover_thumb.png", "scrollbar/vertical_hover_thumb.png",
            "overlay/main_menu.png", "overlay/game_menu.png", "overlay/confirm.png",
            "phone/bar/left.png", "phone/bar/top.png",
            "phone/button/hover_background.png", "phone/button/choice_hover_background.png", "phone/button/slot_hover_background.png",
            "phone/slider/horizontal_hover_bar.png", "phone/slider/vertical_hover_bar.png", "phone/slider/horizontal_hover_thumb.png", "phone/slider/vertical_hover_thumb.png",
            "phone/scrollbar/horizontal_hover_bar.png", "phone/scrollbar/vertical_hover_bar.png", "phone/scrollbar/horizontal_hover_thumb.png", "phone/scrollbar/vertical_hover_thumb.png",
            "phone/overlay/main_menu.png", "phone/overlay/game_menu.png"
        )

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
                    val guiDir = VfsUtil.createDirectoryIfMissing(gameDir, "gui")
                    VfsUtil.createDirectoryIfMissing(gameDir, "tl")

                    // Copy and tint GUI image assets
                    if (guiDir != null) {
                        copyAndTintGuiAssets(guiDir, settings.accentHex, settings.isLight)
                    }
                }

                // script.rpy
                val scriptFile = gameDir.findOrCreateChildData(this, "script.rpy")
                val rawScriptTemplate = loadResourceTemplate("script.rpy.template")
                val scriptContent = if (rawScriptTemplate != null) {
                    rawScriptTemplate
                        .replace("You've created a new Ren'Py game.", "Welcome to ${settings.gameTitle}!")
                } else {
                    """
# The script of the game goes in this file.

# Declare characters used by this game.
define e = Character("Eileen", color="#c8ffc8")

# The game starts here.
label start:

    # Show a background.
    scene bg room

    # This shows a character sprite.
    show eileen happy

    # These display lines of dialogue.
    e "Welcome to ${settings.gameTitle}!"
    e "Once you add a story, pictures, and music, you can release it to the world!"

    return
""".trimIndent()
                }
                VfsUtil.saveText(scriptFile, scriptContent)

                // options.rpy
                val optionsFile = gameDir.findOrCreateChildData(this, "options.rpy")
                val buildName = settings.gameTitle.lowercase().replace(" ", "_").replace(Regex("[^a-z0-9_]"), "").ifEmpty { "my_game" }
                val optionsTemplate = loadResourceTemplate("options.rpy.template")
                val optionsContent = if (optionsTemplate != null) {
                    optionsTemplate
                        .replace("define config.name = _(\"demo\")", "define config.name = _(\"${settings.gameTitle}\")")
                        .replace("define build.name = \"demo\"", "define build.name = \"$buildName\"")
                } else {
                    """
# Configuration options for ${settings.gameTitle}

define config.name = _("${settings.gameTitle}")
define gui.show_name = True
define config.version = "1.0"
define build.name = "$buildName"
define config.has_sound = True
define config.has_music = True
define config.has_voice = True
""".trimIndent()
                }
                VfsUtil.saveText(optionsFile, optionsContent)

                if (settings.template == RenPyProjectTemplate.STANDARD_VN) {
                    // screens.rpy
                    val screensFile = gameDir.findOrCreateChildData(this, "screens.rpy")
                    val screensContent = loadResourceTemplate("screens.rpy.template") ?: """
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

                    // gui.rpy with chosen resolution and colors
                    val guiFile = gameDir.findOrCreateChildData(this, "gui.rpy")
                    val computed = RenPyColorThemeUtil.computeColors(settings.accentHex, settings.isLight)
                    val rawGuiTemplate = loadResourceTemplate("gui.rpy.template")
                    val guiContent = if (rawGuiTemplate != null) {
                        var templated = rawGuiTemplate
                            .replace(Regex("""gui\.init\(\s*\d+\s*,\s*\d+\s*\)"""), "gui.init(${settings.resolutionWidth}, ${settings.resolutionHeight})")
                        RenPyColorThemeUtil.updateGuiRpyColors(templated, computed)
                    } else {
                        """
# GUI initialization for ${settings.gameTitle}

init -2:
    init python:
        gui.init(${settings.resolutionWidth}, ${settings.resolutionHeight})

    define gui.accent_color = '${computed.accentColor}'
    define gui.idle_color = '${computed.idleColor}'
    define gui.idle_small_color = '${computed.idleSmallColor}'
    define gui.hover_color = '${computed.hoverColor}'
    define gui.selected_color = '${computed.selectedColor}'
    define gui.insensitive_color = '${computed.insensitiveColor}'
    define gui.muted_color = '${computed.mutedColor}'
    define gui.hover_muted_color = '${computed.hoverMutedColor}'
    define gui.text_color = '${computed.textColor}'
    define gui.interface_text_color = '${computed.interfaceTextColor}'
""".trimIndent()
                    }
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

        fun copyAndTintGuiAssets(guiDir: VirtualFile, accentHex: String, isLight: Boolean) {
            val cleanHex = RenPyColorThemeUtil.normalizeHex(accentHex)
            val accentColor = try {
                Color(cleanHex.removePrefix("#").toInt(16))
            } catch (_: Exception) {
                Color(0, 153, 204)
            }

            for (relPath in GUI_RESOURCE_FILES) {
                val resPath = "templates/project/standard/gui/$relPath"
                val stream = RenPyProjectGenerator::class.java.classLoader.getResourceAsStream(resPath) ?: continue
                val bytes = stream.use { it.readBytes() }

                val finalBytes = if (relPath in TINT_TARGETS) {
                    RenPyColorThemeUtil.tintImage(bytes, accentColor, isLight)
                } else {
                    bytes
                }

                val segments = relPath.split('/')
                var currentDir = guiDir
                for (i in 0 until segments.size - 1) {
                    currentDir = VfsUtil.createDirectoryIfMissing(currentDir, segments[i]) ?: currentDir
                }
                val file = currentDir.findOrCreateChildData(this, segments.last())
                file.setBinaryContent(finalBytes)
            }
        }

        private fun loadResourceTemplate(name: String): String? {
            val stream = RenPyProjectGenerator::class.java.classLoader.getResourceAsStream("templates/project/standard/$name")
                ?: return null
            return stream.use { it.bufferedReader(Charsets.UTF_8).readText() }
        }
    }
}
