package io.mayasoft.renpy.diagnostics

import com.intellij.codeInsight.daemon.DaemonCodeAnalyzer
import com.intellij.openapi.application.ApplicationManager
import com.intellij.openapi.application.WriteAction
import com.intellij.openapi.project.Project
import com.intellij.openapi.project.guessProjectDir
import com.intellij.openapi.vfs.VirtualFile
import com.intellij.openapi.vfs.VirtualFileManager
import java.io.File

/**
 * Utility for managing and clearing Ren'Py diagnostic and error dump files (`errors.txt` and `traceback.txt`).
 */
object RenPyDiagnosticsUtil {

    private val DIAGNOSTIC_FILE_NAMES = listOf("errors.txt", "traceback.txt")

    /**
     * Clears (deletes or empties) Ren'Py error and crash dump diagnostic files (`errors.txt` and `traceback.txt`)
     * in the project root and game directory, then refreshes the virtual file system and restarts code daemon analysis.
     *
     * @param project the current project
     * @param gameDirectory optional game directory override
     * @return number of diagnostic files cleared/deleted
     */
    fun clearDiagnosticFiles(project: Project, gameDirectory: String? = null): Int {
        var clearedCount = 0

        // 1. Check VirtualFiles in project structure (handles test fixtures and VFS)
        val searchDirs = mutableSetOf<VirtualFile>()
        project.guessProjectDir()?.let { searchDirs.add(it) }

        val processedVirtualFiles = mutableSetOf<VirtualFile>()
        for (dir in searchDirs) {
            val candidateFiles = mutableListOf<VirtualFile>()
            for (name in DIAGNOSTIC_FILE_NAMES) {
                dir.findChild(name)?.let { candidateFiles.add(it) }
                dir.findChild("game")?.findChild(name)?.let { candidateFiles.add(it) }
            }

            for (vf in candidateFiles) {
                if (vf.isValid && !vf.isDirectory && processedVirtualFiles.add(vf)) {
                    try {
                        WriteAction.runAndWait<Throwable> {
                            vf.delete(this)
                        }
                        clearedCount++
                    } catch (_: Exception) {
                        try {
                            WriteAction.runAndWait<Throwable> {
                                vf.setBinaryContent(ByteArray(0))
                            }
                            clearedCount++
                        } catch (_: Exception) {
                            // Ignore
                        }
                    }
                }
            }
        }

        // 2. Check physical java.io.File paths on disk
        val searchRoots = mutableSetOf<File>()
        project.basePath?.let { searchRoots.add(File(it)) }
        project.guessProjectDir()?.path?.let { searchRoots.add(File(it)) }
        if (!gameDirectory.isNullOrBlank()) {
            searchRoots.add(File(gameDirectory))
        }

        val processedIoFiles = mutableSetOf<File>()
        for (root in searchRoots) {
            val candidateFiles = mutableListOf<File>()
            for (name in DIAGNOSTIC_FILE_NAMES) {
                candidateFiles.add(File(root, name))
                candidateFiles.add(File(root, "game/$name"))
            }

            for (file in candidateFiles) {
                if (file.exists() && file.isFile && processedIoFiles.add(file.canonicalFile)) {
                    try {
                        if (file.delete()) {
                            clearedCount++
                        } else {
                            file.writeText("")
                            clearedCount++
                        }
                    } catch (_: Exception) {
                        try {
                            file.writeText("")
                            clearedCount++
                        } catch (_: Exception) {
                            // Ignore
                        }
                    }
                }
            }
        }

        // Refresh VFS and restart DaemonCodeAnalyzer so stale error annotations vanish immediately
        ApplicationManager.getApplication().invokeLater {
            if (!project.isDisposed) {
                @Suppress("DEPRECATION")
                project.guessProjectDir()?.let { rootVf ->
                    rootVf.refresh(true, true) {
                        if (!project.isDisposed) {
                            DaemonCodeAnalyzer.getInstance(project).restart()
                        }
                    }
                } ?: run {
                    VirtualFileManager.getInstance().asyncRefresh {
                        if (!project.isDisposed) {
                            DaemonCodeAnalyzer.getInstance(project).restart()
                        }
                    }
                }
            }
        }

        return clearedCount
    }
}
