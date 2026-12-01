package io.mayasoft.renpy.project.wizard

enum class RenPyProjectTemplate(val displayName: String, val description: String) {
    STANDARD_VN(
        "Standard Visual Novel",
        "Complete Ren'Py project structure with script, options, screens, GUI definitions, and asset folders."
    ),
    MINIMAL_GAME(
        "Minimal Game",
        "Lightweight starting setup with core script, options, and basic image/audio folders."
    );

    override fun toString(): String = displayName
}
