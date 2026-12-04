package io.mayasoft.renpy.catalog

/**
 * Parameter definition for built-in functions, classes, and transitions.
 */
data class BuiltInParam(
    val name: String,
    val defaultValue: String? = null,
    val type: String? = null,
    val description: String? = null
)

/**
 * Catalog entry representing a Ren'Py built-in function, class, transition, variable, or text tag.
 */
data class BuiltInEntry(
    val name: String,
    val category: String, // "Class", "Function", "Config Variable", "GUI Variable", "Preference", "Transition", "Text Tag"
    val signature: String,
    val description: String,
    val parameters: List<BuiltInParam> = emptyList(),
    val returnType: String? = null,
    val example: String? = null,
    val docUrl: String? = null
)

/**
 * Centralized catalog of Ren'Py built-in classes, API functions, config/gui variables, and text tags.
 */
object RenPyBuiltInCatalog {

    val CHARACTER_PARAMS: List<BuiltInParam> = listOf(
        BuiltInParam("name", null, "String", "The name of the character to display in dialogue."),
        BuiltInParam("kind", null, "Character", "A character to inherit properties from."),
        BuiltInParam("image", null, "String", "The image tag associated with this character (for character sprites/expressions)."),
        BuiltInParam("voice_tag", null, "String", "The voice tag used for voice statements matching this character."),
        BuiltInParam("color", null, "String / Color", "The color of the character's name in dialogue."),
        BuiltInParam("what_prefix", null, "String", "Prefix text prepended to what is said (e.g. '“')."),
        BuiltInParam("what_suffix", null, "String", "Suffix text appended to what is said (e.g. '”')."),
        BuiltInParam("who_prefix", null, "String", "Prefix text prepended to the character's name."),
        BuiltInParam("who_suffix", null, "String", "Suffix text appended to the character's name."),
        BuiltInParam("what_color", null, "String / Color", "The color of the dialogue text."),
        BuiltInParam("who_color", null, "String / Color", "The color of the character's name (alias for color)."),
        BuiltInParam("what_size", null, "Int", "The font size of the dialogue text."),
        BuiltInParam("who_size", null, "Int", "The font size of the character's name."),
        BuiltInParam("what_bold", null, "Boolean", "Whether dialogue text is rendered in bold."),
        BuiltInParam("who_bold", null, "Boolean", "Whether the character's name is rendered in bold."),
        BuiltInParam("what_italic", null, "Boolean", "Whether dialogue text is rendered in italic."),
        BuiltInParam("who_italic", null, "Boolean", "Whether the character's name is rendered in italic."),
        BuiltInParam("what_underline", null, "Boolean", "Whether dialogue text is underlined."),
        BuiltInParam("who_underline", null, "Boolean", "Whether the character's name is underlined."),
        BuiltInParam("what_outlines", null, "List", "Outlines or dropshadows for the dialogue text."),
        BuiltInParam("who_outlines", null, "List", "Outlines or dropshadows for the character's name."),
        BuiltInParam("window_background", null, "Displayable", "The background displayable of the dialogue window."),
        BuiltInParam("ctc", null, "Displayable", "Click-to-continue indicator displayable."),
        BuiltInParam("ctc_position", "\"nestled\"", "String", "Position of the CTC indicator: 'nestled', 'fixed', or 'right'."),
        BuiltInParam("ctc_pause", null, "Displayable", "CTC indicator shown during pause statements."),
        BuiltInParam("ctc_timedpause", null, "Displayable", "CTC indicator shown during timed pauses."),
        BuiltInParam("callback", null, "Callable", "Callback function invoked when dialogue is displayed."),
        BuiltInParam("dynamic", "False", "Boolean", "If True, name is evaluated dynamically as a Python expression."),
        BuiltInParam("screen", "\"say\"", "String", "The name of the screen used to display dialogue."),
        BuiltInParam("show_two_window", "False", "Boolean", "Legacy option to place the speaker's name in a separate window."),
        BuiltInParam("slow_cps", null, "Int", "Characters per second text speed for this character."),
        BuiltInParam("slow_abortable", "True", "Boolean", "Whether the player can click to skip text typing animation."),
        BuiltInParam("show_function", null, "Callable", "Custom function used to display the dialogue."),
        BuiltInParam("predict_function", null, "Callable", "Function returning displayables to predict."),
        BuiltInParam("multiple", null, "Int", "Enables multiple character dialogue when non-zero.")
    )

    val ENTRIES: Map<String, BuiltInEntry> = createCatalog()

    private fun createCatalog(): Map<String, BuiltInEntry> {
        val map = mutableMapOf<String, BuiltInEntry>()

        fun add(entry: BuiltInEntry) {
            map[entry.name] = entry
            map[entry.name.lowercase()] = entry
        }

        // ==========================================
        // 1. Built-in Classes & Displayables
        // ==========================================
        add(BuiltInEntry(
            name = "Character",
            category = "Built-in Class",
            signature = "Character(name, kind=None, **kwargs)",
            description = "Creates and returns a Character object representing a speaking character in the visual novel.",
            parameters = CHARACTER_PARAMS,
            returnType = "Character",
            example = "define e = Character(\"Eileen\", color=\"#c8ffc8\", image=\"eileen\")",
            docUrl = "https://www.renpy.org/doc/html/dialogue.html#Character"
        ))

        add(BuiltInEntry(
            name = "DynamicCharacter",
            category = "Built-in Class",
            signature = "DynamicCharacter(name_expr, **kwargs)",
            description = "Creates a Character whose name is dynamically evaluated from a store variable string.",
            parameters = CHARACTER_PARAMS,
            returnType = "Character",
            example = "define p = DynamicCharacter(\"player_name\", color=\"#4bc\")",
            docUrl = "https://www.renpy.org/doc/html/dialogue.html#DynamicCharacter"
        ))

        add(BuiltInEntry(
            name = "Dissolve",
            category = "Transition",
            signature = "Dissolve(time, alpha=False, time_warp=None)",
            description = "Returns a transition that dissolves from the old scene to the new scene over `time` seconds.",
            parameters = listOf(
                BuiltInParam("time", null, "Float", "Duration in seconds of the dissolve transition."),
                BuiltInParam("alpha", "False", "Boolean", "If True, dissolves the alpha channel as well."),
                BuiltInParam("time_warp", "None", "Callable", "Time warping function.")
            ),
            returnType = "Transition",
            example = "scene bg meadow with Dissolve(1.0)",
            docUrl = "https://www.renpy.org/doc/html/transitions.html#Dissolve"
        ))

        add(BuiltInEntry(
            name = "Fade",
            category = "Transition",
            signature = "Fade(out_time, hold_time, in_time, color=\"#000\")",
            description = "Returns a transition that fades out to a solid color, holds, and fades in to the new scene.",
            parameters = listOf(
                BuiltInParam("out_time", null, "Float", "Seconds to fade out to color."),
                BuiltInParam("hold_time", null, "Float", "Seconds to hold the solid color."),
                BuiltInParam("in_time", null, "Float", "Seconds to fade in from color to the new scene."),
                BuiltInParam("color", "\"#000\"", "Color", "Solid color to fade through.")
            ),
            returnType = "Transition",
            example = "scene bg room with Fade(0.5, 1.0, 0.5)",
            docUrl = "https://www.renpy.org/doc/html/transitions.html#Fade"
        ))

        add(BuiltInEntry(
            name = "ImageDissolve",
            category = "Transition",
            signature = "ImageDissolve(image, time, ramplen=8, reverse=False, alpha=True, time_warp=None)",
            description = "Transitions scenes using an image mask to control the dissolve order.",
            parameters = listOf(
                BuiltInParam("image", null, "String", "Image mask file used for the dissolve pattern."),
                BuiltInParam("time", null, "Float", "Duration of transition in seconds."),
                BuiltInParam("ramplen", "8", "Int", "Length of the dissolve ramp."),
                BuiltInParam("reverse", "False", "Boolean", "Reverses transition direction."),
                BuiltInParam("alpha", "True", "Boolean", "Controls alpha channel dissolution.")
            ),
            returnType = "Transition",
            example = "with ImageDissolve(\"circle_wipe.png\", 1.0)",
            docUrl = "https://www.renpy.org/doc/html/transitions.html#ImageDissolve"
        ))

        add(BuiltInEntry(
            name = "Pixellate",
            category = "Transition",
            signature = "Pixellate(time, steps)",
            description = "Transitions by pixelating the old scene and un-pixelating into the new scene.",
            parameters = listOf(
                BuiltInParam("time", null, "Float", "Duration of transition in seconds."),
                BuiltInParam("steps", null, "Int", "Number of pixelation steps.")
            ),
            returnType = "Transition",
            example = "with Pixellate(1.0, 5)",
            docUrl = "https://www.renpy.org/doc/html/transitions.html#Pixellate"
        ))

        add(BuiltInEntry(
            name = "MoveTransition",
            category = "Transition",
            signature = "MoveTransition(delay, old=False, layers=['master'], time_warp=None, enter=None, leave=None)",
            description = "Interpolates the position of displayables that change position between scenes.",
            parameters = listOf(
                BuiltInParam("delay", null, "Float", "Duration of movement in seconds."),
                BuiltInParam("old", "False", "Boolean", "Whether old displayables are moved."),
                BuiltInParam("layers", "['master']", "List", "List of layer names to move.")
            ),
            returnType = "Transition",
            example = "with MoveTransition(0.5)",
            docUrl = "https://www.renpy.org/doc/html/transitions.html#MoveTransition"
        ))

        add(BuiltInEntry(
            name = "LiveComposite",
            category = "Built-in Class",
            signature = "LiveComposite(size, *args)",
            description = "Composites multiple displayables together onto a single surface of fixed size.",
            parameters = listOf(
                BuiltInParam("size", null, "Tuple[Int, Int]", "The (width, height) tuple size of the composite."),
                BuiltInParam("args", null, "VarArgs", "Pairs of (pos_tuple, displayable) to composite.")
            ),
            returnType = "Displayable",
            example = "image girl = LiveComposite((300, 600), (0, 0), \"body.png\", (0, 0), \"eyes_happy.png\")",
            docUrl = "https://www.renpy.org/doc/html/displayables.html#LiveComposite"
        ))

        add(BuiltInEntry(
            name = "ConditionSwitch",
            category = "Built-in Class",
            signature = "ConditionSwitch(*args, predict_all=None)",
            description = "Switches between displayables depending on Python conditions evaluated in real-time.",
            parameters = listOf(
                BuiltInParam("args", null, "VarArgs", "Pairs of (python_condition_string, displayable)."),
                BuiltInParam("predict_all", "None", "Boolean", "Whether to preload all branch displayables.")
            ),
            returnType = "Displayable",
            example = "image bg = ConditionSwitch(\"time_of_day == 'night'\", \"bg_night.png\", \"True\", \"bg_day.png\")",
            docUrl = "https://www.renpy.org/doc/html/displayables.html#ConditionSwitch"
        ))

        add(BuiltInEntry(
            name = "Transform",
            category = "Built-in Class",
            signature = "Transform(child=None, function=None, **kwargs)",
            description = "Applies 2D/3D affine transformations, positioning, zooming, rotation, and alpha blending to a displayable.",
            parameters = listOf(
                BuiltInParam("child", null, "Displayable", "The displayable to transform."),
                BuiltInParam("xpos", null, "Float / Int", "Horizontal position anchor coordinate."),
                BuiltInParam("ypos", null, "Float / Int", "Vertical position anchor coordinate."),
                BuiltInParam("xalign", null, "Float", "Combined xpos and xanchor alignment."),
                BuiltInParam("yalign", null, "Float", "Combined ypos and yanchor alignment."),
                BuiltInParam("zoom", "1.0", "Float", "Scaling factor applied to the child."),
                BuiltInParam("alpha", "1.0", "Float", "Opacity factor (0.0 transparent to 1.0 opaque)."),
                BuiltInParam("rotate", "0.0", "Float", "Rotation angle in degrees."),
                BuiltInParam("matrixcolor", null, "Matrix", "Color transformation matrix.")
            ),
            returnType = "Transform",
            example = "show eileen at Transform(zoom=1.2, yalign=1.0)",
            docUrl = "https://www.renpy.org/doc/html/trans_atl.html#Transform"
        ))

        // ==========================================
        // 2. Core renpy.* API Functions
        // ==========================================
        add(BuiltInEntry(
            name = "renpy.pause",
            category = "API Function",
            signature = "renpy.pause(delay=None, music=None, hard=False, checkpoint=None)",
            description = "Pauses execution for `delay` seconds, or indefinitely until the player clicks.",
            parameters = listOf(
                BuiltInParam("delay", "None", "Float", "Duration of pause in seconds."),
                BuiltInParam("hard", "False", "Boolean", "If True, disables player skipping during the pause.")
            ),
            returnType = "None / Boolean",
            example = "$ renpy.pause(1.5, hard=True)",
            docUrl = "https://www.renpy.org/doc/html/other.html#renpy.pause"
        ))

        add(BuiltInEntry(
            name = "renpy.jump",
            category = "API Function",
            signature = "renpy.jump(label)",
            description = "Jumps unconditionally to the target label, clearing the current call stack context.",
            parameters = listOf(
                BuiltInParam("label", null, "String", "The name of the label to jump to.")
            ),
            returnType = "None",
            example = "$ renpy.jump(\"chapter_2\")",
            docUrl = "https://www.renpy.org/doc/html/statement_equivalents.html#renpy.jump"
        ))

        add(BuiltInEntry(
            name = "renpy.call",
            category = "API Function",
            signature = "renpy.call(label, *args, **kwargs)",
            description = "Calls a target label as a subroutine, pushing the current return site onto the call stack.",
            parameters = listOf(
                BuiltInParam("label", null, "String", "The name of the label to call."),
                BuiltInParam("from_current", "False", "Boolean", "Determines return behavior.")
            ),
            returnType = "Any",
            example = "$ renpy.call(\"mini_game\", score=42)",
            docUrl = "https://www.renpy.org/doc/html/statement_equivalents.html#renpy.call"
        ))

        add(BuiltInEntry(
            name = "renpy.return_statement",
            category = "API Function",
            signature = "renpy.return_statement(value=None)",
            description = "Returns from the current call subroutine, popping the call stack.",
            parameters = listOf(
                BuiltInParam("value", "None", "Any", "The return value.")
            ),
            returnType = "None",
            example = "$ renpy.return_statement(True)",
            docUrl = "https://www.renpy.org/doc/html/statement_equivalents.html#renpy.return_statement"
        ))

        add(BuiltInEntry(
            name = "renpy.notify",
            category = "API Function",
            signature = "renpy.notify(message)",
            description = "Displays a temporary notification message popup using the notify screen.",
            parameters = listOf(
                BuiltInParam("message", null, "String", "Text message to display in the notification.")
            ),
            returnType = "None",
            example = "$ renpy.notify(\"Achievement Unlocked!\")",
            docUrl = "https://www.renpy.org/doc/html/screen_actions.html#renpy.notify"
        ))

        add(BuiltInEntry(
            name = "renpy.restart_interaction",
            category = "API Function",
            signature = "renpy.restart_interaction()",
            description = "Restarts the current interaction immediately, refreshing screens and updating UI displays.",
            returnType = "None",
            example = "$ renpy.restart_interaction()",
            docUrl = "https://www.renpy.org/doc/html/other.html#renpy.restart_interaction"
        ))

        add(BuiltInEntry(
            name = "renpy.full_restart",
            category = "API Function",
            signature = "renpy.full_restart(transition=False, label=\"_invoke_main_menu\", target=\"_main_menu\")",
            description = "Restarts Ren'Py completely and returns to the main menu.",
            returnType = "None",
            example = "$ renpy.full_restart()",
            docUrl = "https://www.renpy.org/doc/html/other.html#renpy.full_restart"
        ))

        add(BuiltInEntry(
            name = "renpy.quit",
            category = "API Function",
            signature = "renpy.quit(relaunch=False, status=0, save=False)",
            description = "Terminates the Ren'Py application cleanly.",
            parameters = listOf(
                BuiltInParam("relaunch", "False", "Boolean", "If True, relaunches the game."),
                BuiltInParam("status", "0", "Int", "Exit status code.")
            ),
            returnType = "None",
            example = "$ renpy.quit()",
            docUrl = "https://www.renpy.org/doc/html/other.html#renpy.quit"
        ))

        add(BuiltInEntry(
            name = "renpy.movie_cutscene",
            category = "API Function",
            signature = "renpy.movie_cutscene(filename, delay=None, stop_music=True)",
            description = "Plays a full-screen movie cutscene file until completion or player click.",
            parameters = listOf(
                BuiltInParam("filename", null, "String", "Path to movie file (e.g. 'intro.webm')."),
                BuiltInParam("delay", "None", "Float", "Max duration in seconds."),
                BuiltInParam("stop_music", "True", "Boolean", "Whether to pause music during cutscene.")
            ),
            returnType = "None",
            example = "$ renpy.movie_cutscene(\"movies/intro.webm\")",
            docUrl = "https://www.renpy.org/doc/html/movie.html#renpy.movie_cutscene"
        ))

        // Music & Audio API
        add(BuiltInEntry(
            name = "renpy.music.play",
            category = "API Function",
            signature = "renpy.music.play(filenames, channel=\"music\", loop=None, fadeout=None, synchro_start=False, fadein=0, tight=None, if_changed=False)",
            description = "Plays one or more audio files on the specified channel.",
            parameters = listOf(
                BuiltInParam("filenames", null, "String / List[String]", "Audio file path or list of tracks."),
                BuiltInParam("channel", "\"music\"", "String", "Channel name to play on ('music', 'sound', 'voice')."),
                BuiltInParam("loop", "True", "Boolean", "Whether to loop the audio."),
                BuiltInParam("fadein", "0", "Float", "Fade-in duration in seconds."),
                BuiltInParam("fadeout", "None", "Float", "Fade-out duration for previous track.")
            ),
            returnType = "None",
            example = "$ renpy.music.play(\"audio/theme.ogg\", loop=True, fadein=1.0)",
            docUrl = "https://www.renpy.org/doc/html/audio.html#renpy.music.play"
        ))

        add(BuiltInEntry(
            name = "renpy.music.stop",
            category = "API Function",
            signature = "renpy.music.stop(channel=\"music\", fadeout=None)",
            description = "Stops playback on the specified audio channel.",
            parameters = listOf(
                BuiltInParam("channel", "\"music\"", "String", "The channel to stop."),
                BuiltInParam("fadeout", "None", "Float", "Fade-out duration in seconds.")
            ),
            returnType = "None",
            example = "$ renpy.music.stop(fadeout=1.0)",
            docUrl = "https://www.renpy.org/doc/html/audio.html#renpy.music.stop"
        ))

        add(BuiltInEntry(
            name = "renpy.music.queue",
            category = "API Function",
            signature = "renpy.music.queue(filenames, channel=\"music\", loop=None, clear_queue=True, fadein=0, tight=None)",
            description = "Queues audio files to play after the current track completes.",
            parameters = listOf(
                BuiltInParam("filenames", null, "String / List[String]", "Audio track to queue."),
                BuiltInParam("channel", "\"music\"", "String", "Audio channel name.")
            ),
            returnType = "None",
            example = "$ renpy.music.queue(\"audio/ambient.ogg\")",
            docUrl = "https://www.renpy.org/doc/html/audio.html#renpy.music.queue"
        ))

        add(BuiltInEntry(
            name = "renpy.music.set_volume",
            category = "API Function",
            signature = "renpy.music.set_volume(volume, delay=0, channel=\"music\")",
            description = "Sets the channel volume multiplier (0.0 to 1.0).",
            parameters = listOf(
                BuiltInParam("volume", null, "Float", "Volume level between 0.0 and 1.0."),
                BuiltInParam("delay", "0", "Float", "Duration in seconds to interpolate volume change."),
                BuiltInParam("channel", "\"music\"", "String", "Target channel.")
            ),
            returnType = "None",
            example = "$ renpy.music.set_volume(0.5, delay=1.0)",
            docUrl = "https://www.renpy.org/doc/html/audio.html#renpy.music.set_volume"
        ))

        add(BuiltInEntry(
            name = "renpy.music.is_playing",
            category = "API Function",
            signature = "renpy.music.is_playing(channel=\"music\")",
            description = "Returns True if the channel is currently playing audio.",
            returnType = "Boolean",
            example = "if renpy.music.is_playing(\"music\"):\n    $ renpy.notify(\"Music is active\")",
            docUrl = "https://www.renpy.org/doc/html/audio.html#renpy.music.is_playing"
        ))

        // Screen API
        add(BuiltInEntry(
            name = "renpy.show_screen",
            category = "API Function",
            signature = "renpy.show_screen(_screen_name, *args, _layer=None, _tag=None, _widget_properties={}, _transient=False, **kwargs)",
            description = "Shows the named screen, passing positional and keyword arguments to it.",
            parameters = listOf(
                BuiltInParam("_screen_name", null, "String", "The name of the screen."),
                BuiltInParam("_layer", "None", "String", "Layer to display the screen on."),
                BuiltInParam("_tag", "None", "String", "Screen tag for mutual exclusion.")
            ),
            returnType = "None",
            example = "$ renpy.show_screen(\"inventory\", items=player_items)",
            docUrl = "https://www.renpy.org/doc/html/screen_python.html#renpy.show_screen"
        ))

        add(BuiltInEntry(
            name = "renpy.hide_screen",
            category = "API Function",
            signature = "renpy.hide_screen(tag, layer=None)",
            description = "Hides the screen corresponding to the given tag or name.",
            parameters = listOf(
                BuiltInParam("tag", null, "String", "Screen name or tag to hide."),
                BuiltInParam("layer", "None", "String", "Layer name.")
            ),
            returnType = "None",
            example = "$ renpy.hide_screen(\"inventory\")",
            docUrl = "https://www.renpy.org/doc/html/screen_python.html#renpy.hide_screen"
        ))

        add(BuiltInEntry(
            name = "renpy.call_screen",
            category = "API Function",
            signature = "renpy.call_screen(_screen_name, *args, **kwargs)",
            description = "Calls the named screen as an interaction, pausing until the screen returns a value.",
            parameters = listOf(
                BuiltInParam("_screen_name", null, "String", "Screen name.")
            ),
            returnType = "Any",
            example = "$ choice = renpy.call_screen(\"custom_menu\")",
            docUrl = "https://www.renpy.org/doc/html/screen_python.html#renpy.call_screen"
        ))

        add(BuiltInEntry(
            name = "renpy.get_screen",
            category = "API Function",
            signature = "renpy.get_screen(tag, layer=None)",
            description = "Returns the ScreenDisplayable for the screen with the given tag or name, or None.",
            returnType = "ScreenDisplayable / None",
            example = "$ screen_obj = renpy.get_screen(\"say\")",
            docUrl = "https://www.renpy.org/doc/html/screen_python.html#renpy.get_screen"
        ))

        // Random API
        add(BuiltInEntry(
            name = "renpy.random.randint",
            category = "API Function",
            signature = "renpy.random.randint(a, b)",
            description = "Returns a rollback-safe random integer N such that a <= N <= b.",
            parameters = listOf(
                BuiltInParam("a", null, "Int", "Lower bound (inclusive)."),
                BuiltInParam("b", null, "Int", "Upper bound (inclusive).")
            ),
            returnType = "Int",
            example = "$ roll = renpy.random.randint(1, 6)",
            docUrl = "https://www.renpy.org/doc/html/other.html#renpy.random.randint"
        ))

        add(BuiltInEntry(
            name = "renpy.random.choice",
            category = "API Function",
            signature = "renpy.random.choice(seq)",
            description = "Returns a rollback-safe random element from the non-empty sequence `seq`.",
            parameters = listOf(
                BuiltInParam("seq", null, "Sequence", "Sequence of choices.")
            ),
            returnType = "Any",
            example = "$ gift = renpy.random.choice([\"flower\", \"book\", \"chocolate\"])",
            docUrl = "https://www.renpy.org/doc/html/other.html#renpy.random.choice"
        ))

        add(BuiltInEntry(
            name = "renpy.random.random",
            category = "API Function",
            signature = "renpy.random.random()",
            description = "Returns a rollback-safe random float in the range [0.0, 1.0).",
            returnType = "Float",
            example = "$ chance = renpy.random.random()",
            docUrl = "https://www.renpy.org/doc/html/other.html#renpy.random.random"
        ))

        // Save & Load API
        add(BuiltInEntry(
            name = "renpy.save",
            category = "API Function",
            signature = "renpy.save(filename, extra_info=\"\")",
            description = "Saves the current game state to the save slot `filename`.",
            parameters = listOf(
                BuiltInParam("filename", null, "String", "Save slot filename (e.g. '1-1')."),
                BuiltInParam("extra_info", "\"\"", "String", "Optional save note.")
            ),
            returnType = "None",
            example = "$ renpy.save(\"quick-1\", \"Before the battle\")",
            docUrl = "https://www.renpy.org/doc/html/save_load_rollback.html#renpy.save"
        ))

        add(BuiltInEntry(
            name = "renpy.load",
            category = "API Function",
            signature = "renpy.load(filename)",
            description = "Loads game state from save slot `filename`.",
            parameters = listOf(
                BuiltInParam("filename", null, "String", "Save slot filename.")
            ),
            returnType = "None",
            example = "$ renpy.load(\"1-1\")",
            docUrl = "https://www.renpy.org/doc/html/save_load_rollback.html#renpy.load"
        ))

        add(BuiltInEntry(
            name = "renpy.can_load",
            category = "API Function",
            signature = "renpy.can_load(filename)",
            description = "Returns True if the specified save slot exists and can be loaded.",
            returnType = "Boolean",
            example = "if renpy.can_load(\"auto-1\"):\n    $ renpy.load(\"auto-1\")",
            docUrl = "https://www.renpy.org/doc/html/save_load_rollback.html#renpy.can_load"
        ))

        add(BuiltInEntry(
            name = "renpy.take_screenshot",
            category = "API Function",
            signature = "renpy.take_screenshot(scale=None, background=False)",
            description = "Takes a screenshot of the current game frame to be used for save thumbnails.",
            returnType = "None",
            example = "$ renpy.take_screenshot()",
            docUrl = "https://www.renpy.org/doc/html/save_load_rollback.html#renpy.take_screenshot"
        ))

        // System & Utility API
        add(BuiltInEntry(
            name = "renpy.version",
            category = "API Function",
            signature = "renpy.version()",
            description = "Returns a human-readable string containing the Ren'Py version (e.g. 'Ren'Py 8.3.0').",
            returnType = "String",
            example = "$ v = renpy.version()",
            docUrl = "https://www.renpy.org/doc/html/other.html#renpy.version"
        ))

        add(BuiltInEntry(
            name = "renpy.version_tuple",
            category = "API Function",
            signature = "renpy.version_tuple",
            description = "Tuple of integers representing the (major, minor, micro, build) version.",
            returnType = "Tuple[Int, Int, Int, Int]",
            example = "if renpy.version_tuple >= (8, 0, 0):\n    pass",
            docUrl = "https://www.renpy.org/doc/html/other.html#renpy.version_tuple"
        ))

        add(BuiltInEntry(
            name = "renpy.say",
            category = "API Function",
            signature = "renpy.say(who, what, *args, **kwargs)",
            description = "Low-level Python equivalent of dialogue display.",
            parameters = listOf(
                BuiltInParam("who", null, "Character / String / None", "The speaker."),
                BuiltInParam("what", null, "String", "The dialogue string.")
            ),
            returnType = "None",
            example = "$ renpy.say(e, \"Hello world!\")",
            docUrl = "https://www.renpy.org/doc/html/statement_equivalents.html#renpy.say"
        ))

        add(BuiltInEntry(
            name = "renpy.input",
            category = "API Function",
            signature = "renpy.input(prompt, default=\"\", allow=None, exclude='{}', length=None, pixel_width=None)",
            description = "Displays a text input dialog and returns the text entered by the player.",
            parameters = listOf(
                BuiltInParam("prompt", null, "String", "Prompt message."),
                BuiltInParam("default", "\"\"", "String", "Default initial text."),
                BuiltInParam("length", "None", "Int", "Maximum character limit.")
            ),
            returnType = "String",
            example = "$ player_name = renpy.input(\"What is your name?\", default=\"Hero\")",
            docUrl = "https://www.renpy.org/doc/html/input.html#renpy.input"
        ))

        add(BuiltInEntry(
            name = "renpy.get_mouse_pos",
            category = "API Function",
            signature = "renpy.get_mouse_pos()",
            description = "Returns an (x, y) tuple representing the current coordinates of the mouse cursor.",
            returnType = "Tuple[Int, Int]",
            example = "$ mx, my = renpy.get_mouse_pos()",
            docUrl = "https://www.renpy.org/doc/html/other.html#renpy.get_mouse_pos"
        ))

        // ==========================================
        // 3. Configurations: config.*
        // ==========================================
        add(BuiltInEntry(
            name = "config.name",
            category = "Config Variable",
            signature = "define config.name = \"My Game\"",
            description = "The human-readable title of the visual novel.",
            docUrl = "https://www.renpy.org/doc/html/config.html#var-config.name"
        ))

        add(BuiltInEntry(
            name = "config.version",
            category = "Config Variable",
            signature = "define config.version = \"1.0\"",
            description = "The version string of the game.",
            docUrl = "https://www.renpy.org/doc/html/config.html#var-config.version"
        ))

        add(BuiltInEntry(
            name = "config.window_title",
            category = "Config Variable",
            signature = "define config.window_title = \"My Game\"",
            description = "The window title displayed in the operating system's title bar.",
            docUrl = "https://www.renpy.org/doc/html/config.html#var-config.window_title"
        ))

        add(BuiltInEntry(
            name = "config.save_directory",
            category = "Config Variable",
            signature = "define config.save_directory = \"MyGame-12345678\"",
            description = "The directory name used for persistent game saves across OS user accounts.",
            docUrl = "https://www.renpy.org/doc/html/config.html#var-config.save_directory"
        ))

        add(BuiltInEntry(
            name = "config.screen_width",
            category = "Config Variable",
            signature = "define config.screen_width = 1920",
            description = "The native rendering resolution width of the visual novel in pixels.",
            docUrl = "https://www.renpy.org/doc/html/config.html#var-config.screen_width"
        ))

        add(BuiltInEntry(
            name = "config.screen_height",
            category = "Config Variable",
            signature = "define config.screen_height = 1080",
            description = "The native rendering resolution height of the visual novel in pixels.",
            docUrl = "https://www.renpy.org/doc/html/config.html#var-config.screen_height"
        ))

        add(BuiltInEntry(
            name = "config.main_menu_music",
            category = "Config Variable",
            signature = "define config.main_menu_music = \"audio/main_theme.ogg\"",
            description = "Audio file automatically played while on the main menu.",
            docUrl = "https://www.renpy.org/doc/html/config.html#var-config.main_menu_music"
        ))

        add(BuiltInEntry(
            name = "config.developer",
            category = "Config Variable",
            signature = "define config.developer = \"auto\"",
            description = "Enables developer mode (Shift+D developer menu, Shift+R reload, console).",
            docUrl = "https://www.renpy.org/doc/html/config.html#var-config.developer"
        ))

        add(BuiltInEntry(
            name = "config.enter_transition",
            category = "Config Variable",
            signature = "define config.enter_transition = Dissolve(0.2)",
            description = "Transition used when entering game menu screens.",
            docUrl = "https://www.renpy.org/doc/html/config.html#var-config.enter_transition"
        ))

        add(BuiltInEntry(
            name = "config.exit_transition",
            category = "Config Variable",
            signature = "define config.exit_transition = Dissolve(0.2)",
            description = "Transition used when exiting game menu screens back to the game.",
            docUrl = "https://www.renpy.org/doc/html/config.html#var-config.exit_transition"
        ))

        // ==========================================
        // 4. GUI Variables: gui.*
        // ==========================================
        add(BuiltInEntry(
            name = "gui.accent_color",
            category = "GUI Variable",
            signature = "define gui.accent_color = '#0099cc'",
            description = "Accent color used throughout the interface for titles and highlights.",
            docUrl = "https://www.renpy.org/doc/html/gui.html#gui-variables"
        ))

        add(BuiltInEntry(
            name = "gui.idle_color",
            category = "GUI Variable",
            signature = "define gui.idle_color = '#888888'",
            description = "Color of unselected, non-hovered buttons and text.",
            docUrl = "https://www.renpy.org/doc/html/gui.html#gui-variables"
        ))

        add(BuiltInEntry(
            name = "gui.hover_color",
            category = "GUI Variable",
            signature = "define gui.hover_color = '#0066cc'",
            description = "Color of buttons and interactive elements when hovered by mouse.",
            docUrl = "https://www.renpy.org/doc/html/gui.html#gui-variables"
        ))

        add(BuiltInEntry(
            name = "gui.selected_color",
            category = "GUI Variable",
            signature = "define gui.selected_color = '#ffffff'",
            description = "Color of currently selected buttons and menu items.",
            docUrl = "https://www.renpy.org/doc/html/gui.html#gui-variables"
        ))

        add(BuiltInEntry(
            name = "gui.text_color",
            category = "GUI Variable",
            signature = "define gui.text_color = '#404040'",
            description = "Default color of dialogue and narrative text.",
            docUrl = "https://www.renpy.org/doc/html/gui.html#gui-variables"
        ))

        add(BuiltInEntry(
            name = "gui.text_font",
            category = "GUI Variable",
            signature = "define gui.text_font = \"DejaVuSans.ttf\"",
            description = "Default font file used for in-game dialogue text.",
            docUrl = "https://www.renpy.org/doc/html/gui.html#gui-variables"
        ))

        add(BuiltInEntry(
            name = "gui.text_size",
            category = "GUI Variable",
            signature = "define gui.text_size = 30",
            description = "Default font size in pixels for dialogue text.",
            docUrl = "https://www.renpy.org/doc/html/gui.html#gui-variables"
        ))

        // ==========================================
        // 5. Dialogue Text Tags: {b}, {color=...}, etc.
        // ==========================================
        val textTags = listOf(
            Triple("b", "{b}...{/b}", "Renders enclosed dialogue text in bold."),
            Triple("i", "{i}...{/i}", "Renders enclosed dialogue text in italics."),
            Triple("u", "{u}...{/u}", "Underlines enclosed dialogue text."),
            Triple("s", "{s}...{/s}", "Strikethroughs enclosed dialogue text."),
            Triple("color", "{color=#hex}...{/color}", "Changes the color of the enclosed dialogue text (e.g. {color=#f00}Red{/color})."),
            Triple("size", "{size=N}...{/size}", "Changes font size of enclosed text (absolute or relative e.g. {size=+4})."),
            Triple("font", "{font=path}...{/font}", "Renders enclosed text with a specific TrueType/OpenType font."),
            Triple("w", "{w=seconds}", "Pauses text display until a click or until N seconds elapse."),
            Triple("p", "{p=seconds}", "Pauses text and starts a new paragraph."),
            Triple("fast", "{fast}", "Displays preceding text instantly without typewriter animation."),
            Triple("nw", "{nw}", "No-wait: automatically advances to the next dialogue line when text finishes typing."),
            Triple("alpha", "{alpha=0.5}...{/alpha}", "Adjusts text opacity from 0.0 (transparent) to 1.0 (opaque)."),
            Triple("space", "{space=pixels}", "Inserts horizontal space in pixels."),
            Triple("vspace", "{vspace=pixels}", "Inserts vertical space in pixels."),
            Triple("cps", "{cps=N}...{/cps}", "Changes text typing speed (characters per second) for enclosed text."),
            Triple("k", "{k=kerning}...{/k}", "Adjusts kerning / letter spacing between characters.")
        )

        for (tag in textTags) {
            add(BuiltInEntry(
                name = "{${tag.first}}",
                category = "Text Tag",
                signature = tag.second,
                description = tag.third,
                docUrl = "https://www.renpy.org/doc/html/text.html#text-tags"
            ))
        }

        // ==========================================
        // 6. Screen Language UI Elements
        // ==========================================
        val screenUiElements = listOf(
            Triple("vbox", "vbox:", "Lays out child displayables vertically."),
            Triple("hbox", "hbox:", "Lays out child displayables horizontally."),
            Triple("frame", "frame:", "Draws a background window/frame around contained displayables."),
            Triple("window", "window:", "Draws the standard dialogue window around contained displayables."),
            Triple("grid", "grid cols rows:", "Lays out child displayables in a regular 2D grid."),
            Triple("fixed", "fixed:", "Allows child displayables to be positioned freely using pos/anchor/align properties."),
            Triple("button", "button action Action:", "Creates an interactive clickable button container."),
            Triple("textbutton", "textbutton \"Label\" action Action", "Creates a clickable button containing text."),
            Triple("imagebutton", "imagebutton idle \"img.png\" hover \"img_h.png\" action Action", "Creates a clickable button displaying an image."),
            Triple("bar", "bar value Value", "Displays an interactive or display bar (horizontal by default)."),
            Triple("vbar", "vbar value Value", "Displays a vertical bar."),
            Triple("viewport", "viewport:", "Creates a scrollable viewport container for large contents."),
            Triple("vpgrid", "vpgrid cols N rows M:", "Optimized grid viewport supporting large numbers of children."),
            Triple("draggroup", "draggroup:", "Groups draggable displayables together."),
            Triple("drag", "drag:", "Creates a draggable displayable within a draggroup or screen."),
            Triple("imagemap", "imagemap:", "Defines an interactive image with clickable hotspots."),
            Triple("hotspot", "hotspot (x, y, w, h) action Action", "Defines a clickable region inside an imagemap."),
            Triple("hotbar", "hotbar (x, y, w, h) value Value", "Defines an adjustable bar region inside an imagemap."),
            Triple("add", "add \"image_name\"", "Adds an image, animation, or displayable to the screen."),
            Triple("text", "text \"Dialogue or UI text\"", "Displays formatted text inside the screen."),
            Triple("input", "input default \"default_text\"", "Allows the player to type and enter text interactively."),
            Triple("key", "key \"key_name\" action Action", "Binds a keyboard key press to a screen action."),
            Triple("timer", "timer seconds action Action repeat False", "Runs a screen action after a specified timeout."),
            Triple("mousearea", "mousearea:", "Detects when the mouse enters or leaves a screen region."),
            Triple("side", "side \"c r b\":", "Positions displayables around the corners/sides of a center area."),
            Triple("dismiss", "dismiss action Action", "Catches clicks outside modal dialogs/screens to close them.")
        )

        for (el in screenUiElements) {
            add(BuiltInEntry(
                name = el.first,
                category = "Screen Element",
                signature = el.second,
                description = el.third,
                docUrl = "https://www.renpy.org/doc/html/screens.html"
            ))
        }

        // ==========================================
        // 7. Standard Screen Actions
        // ==========================================
        val screenActions = listOf(
            Triple("Return", "Return(value=None)", "Pops the current screen or ends the current call screen statement."),
            Triple("Jump", "Jump(label)", "Jumps gameplay to the target label in script."),
            Triple("Show", "Show(screen, transition=None, *args, **kwargs)", "Shows another screen on top of the current display."),
            Triple("Hide", "Hide(screen, transition=None)", "Hides the specified screen."),
            Triple("ToggleScreen", "ToggleScreen(screen, transition=None)", "Toggles the visibility of a screen on/off."),
            Triple("SetVariable", "SetVariable(name, value)", "Sets the store variable with name to value."),
            Triple("ToggleVariable", "ToggleVariable(name, true_value=True, false_value=False)", "Toggles the boolean value of a variable."),
            Triple("SetScreenVariable", "SetScreenVariable(name, value)", "Sets a screen-local variable to value."),
            Triple("ToggleScreenVariable", "ToggleScreenVariable(name)", "Toggles the boolean value of a screen-local variable."),
            Triple("ShowMenu", "ShowMenu(screen='save')", "Enters the game menu and displays the specified menu screen."),
            Triple("MainMenu", "MainMenu(confirm=True)", "Returns the game back to the main menu screen."),
            Triple("Quit", "Quit(confirm=True)", "Prompts and quits the game application."),
            Triple("Confirm", "Confirm(prompt, yes_action, no_action=None)", "Displays a confirmation modal before running yes_action."),
            Triple("Notify", "Notify(message)", "Displays a transient notification banner with message on screen."),
            Triple("Function", "Function(callable, *args, **kwargs)", "Invokes an arbitrary Python callable function when activated."),
            Triple("NullAction", "NullAction()", "A no-op action that leaves the button sensitive/clickable."),
            Triple("OpenURL", "OpenURL(url)", "Opens a web URL in the user's default browser."),
            Triple("Play", "Play(channel, file, **kwargs)", "Plays an audio file on the specified audio channel."),
            Triple("Stop", "Stop(channel, fadeout=None)", "Stops audio playback on the specified channel."),
            Triple("Queue", "Queue(channel, file, **kwargs)", "Queues an audio file to play after the current track finishes."),
            Triple("PauseAudio", "PauseAudio(channel, value=True)", "Pauses or unpauses playback on an audio channel."),
            Triple("FileSave", "FileSave(slot, confirm=True)", "Saves the current game state into the specified save slot."),
            Triple("FileLoad", "FileLoad(slot, confirm=True)", "Loads the game state from the specified save slot."),
            Triple("FileDelete", "FileDelete(slot, confirm=True)", "Deletes the save data from the specified slot."),
            Triple("FilePage", "FilePage(page)", "Switches the current save/load menu page."),
            Triple("QuickSave", "QuickSave()", "Performs a quicksave in the quick save slot."),
            Triple("QuickLoad", "QuickLoad()", "Loads the most recent quicksave state."),
            Triple("Rollback", "Rollback()", "Rolls back gameplay by one dialogue step."),
            Triple("Help", "Help(help=None)", "Displays the help / keybindings screen.")
        )

        for (act in screenActions) {
            add(BuiltInEntry(
                name = act.first,
                category = "Screen Action",
                signature = act.second,
                description = act.third,
                docUrl = "https://www.renpy.org/doc/html/screen_actions.html"
            ))
        }

        return map
    }

    /**
     * Looks up an entry by exact or case-insensitive name.
     */
    fun find(name: String): BuiltInEntry? {
        val trimmed = name.trim().trim('"', '\'')
        return ENTRIES[trimmed] ?: ENTRIES[trimmed.lowercase()]
    }

    /**
     * Retrieves all built-in functions starting with `renpy.`
     */
    fun getRenPyFunctions(): List<BuiltInEntry> {
        return ENTRIES.values.filter { it.category == "API Function" }.distinctBy { it.name }
    }

    /**
     * Retrieves all built-in classes and displayables.
     */
    fun getBuiltInClasses(): List<BuiltInEntry> {
        return ENTRIES.values.filter { it.category == "Built-in Class" || it.category == "Transition" }.distinctBy { it.name }
    }
}
