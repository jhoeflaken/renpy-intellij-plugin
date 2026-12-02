package io.mayasoft.renpy.stubs

import com.intellij.openapi.project.Project
import com.intellij.openapi.roots.AdditionalLibraryRootsProvider
import com.intellij.openapi.roots.SyntheticLibrary
import com.intellij.openapi.vfs.JarFileSystem
import com.intellij.openapi.vfs.LocalFileSystem
import com.intellij.openapi.vfs.VfsUtil
import com.intellij.openapi.vfs.VirtualFile
import io.mayasoft.renpy.RenPyIcons
import java.io.File
import javax.swing.Icon

/**
 * Exposes bundled Ren'Py Python type stubs (.pyi) as a [SyntheticLibrary]
 * to PyCharm's indexer and Python analysis engine.
 */
class RenPyStubRootsProvider : AdditionalLibraryRootsProvider() {

    override fun getAdditionalProjectLibraries(project: Project): Collection<SyntheticLibrary> {
        val root = getStubsVirtualFile() ?: return emptyList()
        return listOf(RenPySyntheticLibrary(listOf(root)))
    }

    override fun getRootsToWatch(project: Project): Collection<VirtualFile> {
        return listOfNotNull(getStubsVirtualFile())
    }

    companion object {
        private var cachedRoot: VirtualFile? = null

        fun getStubsVirtualFile(): VirtualFile? {
            if (cachedRoot != null && cachedRoot!!.isValid) {
                return cachedRoot
            }

            val resourceUrl = RenPyStubRootsProvider::class.java.classLoader.getResource("stubs/renpy/__init__.pyi")
                ?: RenPyStubRootsProvider::class.java.getResource("/stubs/renpy/__init__.pyi")

            if (resourceUrl != null) {
                if (resourceUrl.protocol == "file") {
                    val file = File(resourceUrl.toURI()).parentFile.parentFile
                    cachedRoot = LocalFileSystem.getInstance().refreshAndFindFileByIoFile(file)
                        ?: VfsUtil.findFileByIoFile(file, true)
                    if (cachedRoot != null) return cachedRoot
                } else if (resourceUrl.protocol == "jar") {
                    val path = resourceUrl.path
                    val jarPath = path.substringBefore("!")
                    val subPath = path.substringAfter("!/").substringBeforeLast("/renpy/__init__.pyi")
                    val jarFile = JarFileSystem.getInstance().findFileByPath("$jarPath!/$subPath")
                    if (jarFile != null) {
                        cachedRoot = jarFile
                        return cachedRoot
                    }
                }
            }

            // Fallback: check project source directory if running in local test environment
            val localDevStubs = File("src/main/resources/stubs")
            if (localDevStubs.exists() && localDevStubs.isDirectory) {
                cachedRoot = LocalFileSystem.getInstance().refreshAndFindFileByIoFile(localDevStubs)
                    ?: VfsUtil.findFileByIoFile(localDevStubs, true)
                if (cachedRoot != null) return cachedRoot
            }

            return null
        }
    }
}

class RenPySyntheticLibrary(private val sourceRoots: List<VirtualFile>) : SyntheticLibrary(), com.intellij.navigation.ItemPresentation {

    override fun getSourceRoots(): Collection<VirtualFile> = sourceRoots

    override fun getBinaryRoots(): Collection<VirtualFile> = emptyList()

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is RenPySyntheticLibrary) return false
        return sourceRoots == other.sourceRoots
    }

    override fun hashCode(): Int = sourceRoots.hashCode()

    override fun getPresentableText(): String = "Ren'Py SDK Type Stubs"

    override fun getIcon(unused: Boolean): Icon = RenPyIcons.FILE
}
