package io.mayasoft.renpy.project.wizard

data class RenPyProjectSettings(
    var gameTitle: String = "My Ren'Py Game",
    var author: String = "Author",
    var template: RenPyProjectTemplate = RenPyProjectTemplate.STANDARD_VN,
    var sdkPath: String = ""
)
