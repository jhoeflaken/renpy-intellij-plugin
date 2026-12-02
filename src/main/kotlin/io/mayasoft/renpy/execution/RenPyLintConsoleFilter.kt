package io.mayasoft.renpy.execution

import com.intellij.execution.filters.Filter
import com.intellij.execution.filters.OpenFileHyperlinkInfo
import com.intellij.openapi.project.Project
import com.intellij.openapi.project.guessProjectDir
import com.intellij.openapi.vfs.VfsUtil
import com.intellij.psi.search.FilenameIndex
import com.intellij.psi.search.GlobalSearchScope
import java.io.File
import java.util.regex.Pattern

class RenPyLintConsoleFilter(private val project: Project) : Filter {

    companion object {
        // Matches patterns like:
        // game/script.rpy:42: Error message
        // script.rpy:10 Something wrong
        // File "game/options.rpy", line 25
        // C:\path\game\script.rpy:15
        private val PATTERNS = listOf(
            Pattern.compile("""(?:^|\s)(?<file>[a-zA-Z0-9_.\-/\\]+\.rpym?):(?<line>\d+)"""),
            Pattern.compile("""File "(?<file>[^"]+\.rpym?)", line (?<line>\d+)""")
        )
    }

    override fun applyFilter(line: String, entireLength: Int): Filter.Result? {
        val lineStartOffset = entireLength - line.length

        for (pattern in PATTERNS) {
            val matcher = pattern.matcher(line)
            if (matcher.find()) {
                val filePath = matcher.group("file") ?: continue
                val lineStr = matcher.group("line") ?: continue
                val lineNum = (lineStr.toIntOrNull() ?: 1) - 1

                val start = lineStartOffset + matcher.start()
                val end = lineStartOffset + matcher.end()

                val virtualFile = findVirtualFile(filePath)
                if (virtualFile != null) {
                    val hyperlink = OpenFileHyperlinkInfo(project, virtualFile, lineNum.coerceAtLeast(0))
                    return Filter.Result(start, end, hyperlink)
                }
            }
        }
        return null
    }

    private fun findVirtualFile(filePath: String): com.intellij.openapi.vfs.VirtualFile? {
        val normalized = filePath.replace('\\', '/')
        val fileName = normalized.substringAfterLast('/')

        val candidates = FilenameIndex.getVirtualFilesByName(fileName, GlobalSearchScope.projectScope(project))
        if (candidates.isNotEmpty()) {
            val matching = candidates.firstOrNull { it.path.replace('\\', '/').endsWith(normalized) }
            if (matching != null && matching.isValid) return matching
            val first = candidates.first()
            if (first.isValid) return first
        }

        val file = File(filePath)
        if (file.isAbsolute && file.exists()) {
            return VfsUtil.findFileByIoFile(file, true)
        }

        val baseDir = project.guessProjectDir()
        if (baseDir != null) {
            val direct = baseDir.findFileByRelativePath(filePath)
            if (direct != null && direct.isValid) return direct
            val inGame = baseDir.findFileByRelativePath("game/$normalized")
            if (inGame != null && inGame.isValid) return inGame
        }

        return null
    }
}
