package io.mayasoft.renpy.diagnostics

import com.intellij.lang.annotation.AnnotationHolder
import com.intellij.lang.annotation.Annotator
import com.intellij.lang.annotation.HighlightSeverity
import com.intellij.openapi.project.guessProjectDir
import com.intellij.openapi.util.TextRange
import com.intellij.openapi.vfs.VirtualFile
import com.intellij.psi.PsiElement
import io.mayasoft.renpy.i18n.MessageBundle
import io.mayasoft.renpy.language.RenPyFile

/**
 * Annotates lines in `.rpy` and `_ren.py` files with compiler errors (`errors.txt`)
 * and runtime crash dumps (`traceback.txt`) produced by Ren'Py.
 */
class RenPyRuntimeErrorAnnotator : Annotator {

    override fun annotate(element: PsiElement, holder: AnnotationHolder) {
        if (element !is RenPyFile) return

        val virtualFile = element.virtualFile ?: element.originalFile.virtualFile ?: return
        val project = element.project

        val normalizedPath = virtualFile.path.replace('\\', '/')
        val diagnostics = mutableListOf<RenPyDiagnostic>()

        val searchDirs = mutableSetOf<VirtualFile>()
        project.guessProjectDir()?.let { searchDirs.add(it) }
        var parentDir: VirtualFile? = virtualFile.parent
        while (parentDir != null) {
            searchDirs.add(parentDir)
            parentDir = parentDir.parent
        }

        val processedFiles = mutableSetOf<VirtualFile>()
        for (dir in searchDirs) {
            val candidateFiles = listOfNotNull(
                dir.findChild("errors.txt"),
                dir.findChild("game")?.findChild("errors.txt"),
                dir.findChild("traceback.txt"),
                dir.findChild("game")?.findChild("traceback.txt")
            )

            for (cand in candidateFiles) {
                if (cand.exists() && !cand.isDirectory && processedFiles.add(cand)) {
                    try {
                        val content = String(cand.contentsToByteArray(), Charsets.UTF_8)
                        if (cand.name == "errors.txt") {
                            diagnostics.addAll(RenPyRuntimeErrorParser.parseErrorsTxt(content))
                        } else if (cand.name == "traceback.txt") {
                            diagnostics.addAll(RenPyRuntimeErrorParser.parseTracebackTxt(content))
                        }
                    } catch (_: Exception) {
                        // Ignore reading exceptions
                    }
                }
            }
        }

        if (diagnostics.isEmpty()) return

        val document = element.viewProvider.document ?: return
        val seenLineErrors = mutableSetOf<Pair<Int, String>>()

        for (diag in diagnostics) {
            val diagPath = diag.filePath.replace('\\', '/')
            if (normalizedPath.endsWith(diagPath) || diagPath.endsWith(virtualFile.name)) {
                val errorKey = Pair(diag.lineNumber, diag.message.trim())
                if (!seenLineErrors.add(errorKey)) {
                    continue
                }

                val lineIndex = (diag.lineNumber - 1).coerceIn(0, (document.lineCount - 1).coerceAtLeast(0))
                val lineStart = document.getLineStartOffset(lineIndex)
                val lineEnd = document.getLineEndOffset(lineIndex)

                if (lineStart <= lineEnd) {
                    val textRange = TextRange(lineStart, lineEnd)
                    val prefix = if (diag.isCrash) MessageBundle.message("annotator.renpy.runtime.crash") else MessageBundle.message("annotator.renpy.syntax.error")
                    val tooltip = buildString {
                        append("<html><body>")
                        append("<b>$prefix (line ${diag.lineNumber}):</b><br>")
                        append(diag.message)
                        if (diag.details != null) {
                            append("<br><pre><code>${diag.details.replace("<", "&lt;").replace(">", "&gt;")}</code></pre>")
                        }
                        append("</body></html>")
                    }

                    holder.newAnnotation(HighlightSeverity.ERROR, "$prefix: ${diag.message}")
                        .range(textRange)
                        .tooltip(tooltip)
                        .create()
                }
            }
        }
    }
}
