package io.mayasoft.renpy.project.view

import com.intellij.ide.projectView.TreeStructureProvider
import com.intellij.ide.projectView.ViewSettings
import com.intellij.ide.projectView.impl.nodes.PsiDirectoryNode
import com.intellij.ide.util.treeView.AbstractTreeNode
import com.intellij.openapi.project.DumbAware
import com.intellij.openapi.vfs.VirtualFile
import com.intellij.psi.PsiDirectory
import com.intellij.psi.PsiElement
import com.intellij.psi.PsiFileSystemItem
import io.mayasoft.renpy.project.sdk.RenPyProjectSdkSettings

private val COMPILED_EXTENSIONS = setOf("rpyc", "rpymc", "rpyb")
private val LOG_FILENAMES = setOf("log.txt", "traceback.txt", "errors.txt")
private val CACHE_SAVE_DIRS = setOf("saves", "cache")
private val CACHE_SAVE_FILES = setOf("persistent")

/**
 * TreeStructureProvider that optionally filters out compiled Ren'Py binary files (*.rpyc, *.rpymc, *.rpyb),
 * runtime log and crash files (log.txt, traceback.txt, errors.txt), and cache/save directories
 * from the Project View when configured in Ren'Py settings.
 */
@Suppress("CompanionObjectInExtension")
class RenPyTreeStructureProvider : TreeStructureProvider, DumbAware {

    override fun modify(
        parent: AbstractTreeNode<*>,
        children: MutableCollection<AbstractTreeNode<*>>,
        settings: ViewSettings?
    ): MutableCollection<AbstractTreeNode<*>> {
        val project = parent.project ?: return children
        val sdkSettings = RenPyProjectSdkSettings.getInstance(project)

        val hideCompiled = sdkSettings.hideCompiledFiles
        val hideLogs = sdkSettings.hideRuntimeLogs
        val hideCacheSaves = sdkSettings.hideCacheAndSaves

        if (!hideCompiled && !hideLogs && !hideCacheSaves) {
            return children
        }

        return children.filterTo(ArrayList()) { child ->
            val vf = extractVirtualFile(child)
            val name = vf?.name ?: child.name ?: ""

            if (hideCompiled && isCompiledRenPyFileNode(child, vf, name)) return@filterTo false
            if (hideLogs && isRuntimeLogNode(child, vf, name)) return@filterTo false
            if (hideCacheSaves && isCacheOrSaveNode(child, vf, name)) return@filterTo false
            true
        }
    }

    companion object {
        fun isCompiledRenPyFile(fileName: String?): Boolean {
            if (fileName == null) return false
            val dotIndex = fileName.lastIndexOf('.')
            if (dotIndex < 0 || dotIndex == fileName.length - 1) return false
            val ext = fileName.substring(dotIndex + 1).lowercase()
            return ext in COMPILED_EXTENSIONS
        }

        fun isRuntimeLogFile(fileName: String?): Boolean {
            if (fileName == null) return false
            return fileName.lowercase() in LOG_FILENAMES
        }

        fun isCacheOrSave(fileName: String?, isDirectory: Boolean): Boolean {
            if (fileName == null) return false
            val lower = fileName.lowercase()
            if (isDirectory) {
                return lower in CACHE_SAVE_DIRS
            }
            if (lower in CACHE_SAVE_FILES) return true
            val dotIndex = lower.lastIndexOf('.')
            if (dotIndex >= 0 && dotIndex < lower.length - 1) {
                val ext = lower.substring(dotIndex + 1)
                if (ext == "save") return true
            }
            return false
        }

        fun isCompiledRenPyFileNode(
            node: AbstractTreeNode<*>,
            vf: VirtualFile? = extractVirtualFile(node),
            name: String = vf?.name ?: node.name ?: ""
        ): Boolean {
            if (vf != null) {
                return !vf.isDirectory && isCompiledRenPyFile(vf.name)
            }
            return isCompiledRenPyFile(name)
        }

        fun isRuntimeLogNode(
            node: AbstractTreeNode<*>,
            vf: VirtualFile? = extractVirtualFile(node),
            name: String = vf?.name ?: node.name ?: ""
        ): Boolean {
            if (vf != null) {
                return !vf.isDirectory && isRuntimeLogFile(vf.name)
            }
            return isRuntimeLogFile(name)
        }

        fun isCacheOrSaveNode(
            node: AbstractTreeNode<*>,
            vf: VirtualFile? = extractVirtualFile(node),
            name: String = vf?.name ?: node.name ?: ""
        ): Boolean {
            val isDir = vf?.isDirectory ?: (node is PsiDirectoryNode || node.value is PsiDirectory || name.lowercase() in CACHE_SAVE_DIRS)
            return isCacheOrSave(name, isDir)
        }

        private fun extractVirtualFile(node: AbstractTreeNode<*>): VirtualFile? {
            val value = node.value
            if (value is VirtualFile) return value
            if (value is PsiFileSystemItem) return value.virtualFile
            if (value is PsiElement) return value.containingFile?.virtualFile
            return null
        }
    }
}
