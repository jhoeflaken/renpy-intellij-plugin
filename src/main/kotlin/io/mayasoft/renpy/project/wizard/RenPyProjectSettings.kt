package io.mayasoft.renpy.project.wizard

data class RenPyProjectSettings(
    var gameTitle: String = "My Ren'Py Game",
    var author: String = "Author",
    var resolutionWidth: Int = 1920,
    var resolutionHeight: Int = 1080,
    var colorSchemeName: String = "Cyan / Dark (Default)",
    var accentHex: String = "#0099cc",
    var isLight: Boolean = false,
    var template: RenPyProjectTemplate = RenPyProjectTemplate.STANDARD_VN,
    var sdkPath: String = ""
)
