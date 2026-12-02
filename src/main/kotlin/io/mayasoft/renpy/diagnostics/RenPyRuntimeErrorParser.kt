package io.mayasoft.renpy.diagnostics

/**
 * Parses compiler errors (`errors.txt`) and runtime crash dumps (`traceback.txt`) produced by Ren'Py.
 */
object RenPyRuntimeErrorParser {

    private val ERROR_LINE_REGEX = Regex("""File\s+"([^"]+)",\s+line\s+(\d+)(?:,\s+in\s+([^:\n]+))?:\s*(.*)""")
    private val TRACEBACK_FRAME_REGEX = Regex("""File\s+"([^"]+)",\s+line\s+(\d+)(?:,\s+in\s+([^\n]+))?""")
    private val EXCEPTION_REGEX = Regex("""^([A-Za-z0-9_.]+(?:Error|Exception|Warning|Fault)):\s*(.*)$""")

    /**
     * Parses Ren'Py `errors.txt` content into a list of [RenPyDiagnostic].
     */
    fun parseErrorsTxt(content: String): List<RenPyDiagnostic> {
        val lines = content.lines()
        val diagnostics = mutableListOf<RenPyDiagnostic>()
        var i = 0

        while (i < lines.size) {
            val line = lines[i].trim()
            val match = ERROR_LINE_REGEX.find(line)
            if (match != null) {
                val filePath = match.groupValues[1].replace('\\', '/')
                val lineNum = match.groupValues[2].toIntOrNull() ?: 1
                val message = match.groupValues[4].ifBlank { "Syntax or compilation error" }

                // Gather details (e.g. following code snippet or pointer lines)
                val detailLines = mutableListOf<String>()
                var j = i + 1
                while (j < lines.size && !lines[j].trim().startsWith("File \"") && !lines[j].trim().startsWith("Ren'Py Version:")) {
                    if (lines[j].isNotBlank()) {
                        detailLines.add(lines[j])
                    }
                    j++
                }
                val details = if (detailLines.isNotEmpty()) detailLines.joinToString("\n") else null

                diagnostics.add(
                    RenPyDiagnostic(
                        filePath = filePath,
                        lineNumber = lineNum,
                        message = message,
                        isCrash = false,
                        details = details
                    )
                )
                i = j - 1
            }
            i++
        }

        return diagnostics.distinctBy { Triple(it.filePath, it.lineNumber, it.message) }
    }

    /**
     * Parses Ren'Py `traceback.txt` content into a list of [RenPyDiagnostic].
     */
    fun parseTracebackTxt(content: String): List<RenPyDiagnostic> {
        val lines = content.lines()
        val diagnostics = mutableListOf<RenPyDiagnostic>()

        // 1. Find exception message
        var exceptionMsg = "Unhandled Exception"
        for (line in lines) {
            val exMatch = EXCEPTION_REGEX.find(line.trim())
            if (exMatch != null) {
                exceptionMsg = line.trim()
                break
            }
        }

        // 2. Extract script call frames (prioritizing .rpy / .rpym script locations)
        val scriptFrames = mutableListOf<Pair<String, Int>>()
        for (line in lines) {
            val match = TRACEBACK_FRAME_REGEX.find(line.trim())
            if (match != null) {
                val filePath = match.groupValues[1].replace('\\', '/')
                val lineNum = match.groupValues[2].toIntOrNull() ?: 1
                if (filePath.endsWith(".rpy") || filePath.endsWith(".rpym") || filePath.endsWith("_ren.py")) {
                    scriptFrames.add(Pair(filePath, lineNum))
                }
            }
        }

        // Use the most specific script frame (last in the call stack before engine crash)
        for ((filePath, lineNum) in scriptFrames.distinct()) {
            diagnostics.add(
                RenPyDiagnostic(
                    filePath = filePath,
                    lineNumber = lineNum,
                    message = exceptionMsg,
                    isCrash = true,
                    details = content.take(1500)
                )
            )
        }

        return diagnostics
    }
}
