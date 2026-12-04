package io.mayasoft.renpy.project.wizard

import io.mayasoft.renpy.i18n.MessageBundle

enum class RenPyProjectTemplate(val displayNameKey: String, val descriptionKey: String) {
    STANDARD_VN(
        "template.renpy.standard.name",
        "template.renpy.standard.description"
    ),
    MINIMAL_GAME(
        "template.renpy.minimal.name",
        "template.renpy.minimal.description"
    );

    val displayName: String
        get() = MessageBundle.message(displayNameKey)

    val description: String
        get() = MessageBundle.message(descriptionKey)

    override fun toString(): String = displayName
}
