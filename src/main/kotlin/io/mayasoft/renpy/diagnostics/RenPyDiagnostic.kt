package io.mayasoft.renpy.diagnostics

/**
 * Represents a compiler error from `errors.txt` or a runtime crash from `traceback.txt`.
 */
data class RenPyDiagnostic(
    val filePath: String,
    val lineNumber: Int,
    val message: String,
    val isCrash: Boolean = false,
    val details: String? = null
)
