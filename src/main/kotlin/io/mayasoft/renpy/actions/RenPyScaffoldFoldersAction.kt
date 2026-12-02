package io.mayasoft.renpy.actions

import com.intellij.openapi.actionSystem.ActionUpdateThread
import com.intellij.openapi.actionSystem.AnAction
import com.intellij.openapi.actionSystem.AnActionEvent
import com.intellij.openapi.actionSystem.CommonDataKeys
import com.intellij.openapi.application.WriteAction
import com.intellij.openapi.project.DumbAware
import com.intellij.openapi.vfs.VfsUtil
import com.intellij.openapi.vfs.VirtualFile
import io.mayasoft.renpy.RenPyIcons

@Suppress("ActionPresentationInstantiatedInCtor")
class RenPyScaffoldFoldersAction : AnAction(
    "Scaffold Ren'Py Folders",
    "Creates missing standard Ren'Py folders (game, images, audio, gui, tl)",
    RenPyIcons.PROJECT
), DumbAware {

    override fun getActionUpdateThread(): ActionUpdateThread = ActionUpdateThread.BGT

    override fun update(e: AnActionEvent) {
        val project = e.project
        val file = e.getData(CommonDataKeys.VIRTUAL_FILE)
        e.presentation.isEnabledAndVisible = project != null && file != null && file.isDirectory
    }

    override fun actionPerformed(e: AnActionEvent) {
        val selectedDir = e.getData(CommonDataKeys.VIRTUAL_FILE) ?: return
        scaffoldFolders(selectedDir)
    }

    companion object {
        fun scaffoldFolders(targetDir: VirtualFile): List<VirtualFile> {
            val created = mutableListOf<VirtualFile>()
            WriteAction.run<Throwable> {
                val gameDir = if (targetDir.name == "game") {
                    targetDir
                } else {
                    targetDir.findChild("game") ?: VfsUtil.createDirectoryIfMissing(targetDir, "game")?.also { created.add(it) } ?: targetDir
                }

                val standardDirs = listOf("images", "audio", "gui", "tl")
                for (dirName in standardDirs) {
                    if (gameDir.findChild(dirName) == null) {
                        VfsUtil.createDirectoryIfMissing(gameDir, dirName)?.let { created.add(it) }
                    }
                }
            }
            return created
        }
    }
}
