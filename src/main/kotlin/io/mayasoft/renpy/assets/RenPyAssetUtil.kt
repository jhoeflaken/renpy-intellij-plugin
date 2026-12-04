package io.mayasoft.renpy.assets

import com.intellij.openapi.project.Project
import com.intellij.openapi.project.guessProjectDir
import com.intellij.openapi.vfs.VirtualFile
import com.intellij.psi.PsiElement
import com.intellij.psi.PsiFile
import com.intellij.psi.PsiManager
import com.intellij.psi.search.FileTypeIndex
import com.intellij.psi.search.FilenameIndex
import com.intellij.psi.search.GlobalSearchScope
import com.intellij.psi.util.PsiTreeUtil
import io.mayasoft.renpy.language.RenPyFile
import io.mayasoft.renpy.language.RenpyFileType
import io.mayasoft.renpy.psi.RenPyImageDeclaration
import io.mayasoft.renpy.psi.RenPyImageStatement

/**
 * Utility service for discovering, normalizing, and resolving Ren'Py media assets (images and audio).
 *
 * Ren'Py features an automatic image naming convention where filenames in `game/images/` are converted
 * into space-separated image names and tags. For example:
 * - `game/images/eileen_happy.png` -> `eileen happy` (image name `eileen`, tag `happy`)
 * - `game/images/bg/room.jpg` -> `bg room`
 *
 * This utility provides:
 * 1. Image and audio file discovery across standard media extensions (`.png`, `.webp`, `.ogg`, `.mp3`, etc.).
 * 2. Bi-directional mapping between file system paths and Ren'Py script image names ([toRenPyImageName]).
 * 3. Poly-variant resolution for `scene`, `show`, `hide`, `image`, `play`, and `voice` statements.
 * 4. Image declaration discovery (`image <name> = ...`) across `.rpy` files.
 */
object RenPyAssetUtil {

    val IMAGE_EXTENSIONS = setOf("png", "jpg", "jpeg", "webp", "bmp", "svg", "avif")
    val AUDIO_EXTENSIONS = setOf("ogg", "mp3", "opus", "wav", "flac", "aac", "m4a")

    /**
     * Finds all image files in the project matching supported image extensions.
     */
    fun findAllImageFiles(project: Project): List<VirtualFile> {
        val scope = GlobalSearchScope.allScope(project)
        val files = mutableListOf<VirtualFile>()
        for (ext in IMAGE_EXTENSIONS) {
            files.addAll(FilenameIndex.getAllFilesByExt(project, ext, scope))
        }
        return files
    }

    /**
     * Finds all audio files in the project matching supported audio extensions.
     */
    fun findAllAudioFiles(project: Project): List<VirtualFile> {
        val scope = GlobalSearchScope.allScope(project)
        val files = mutableListOf<VirtualFile>()
        for (ext in AUDIO_EXTENSIONS) {
            files.addAll(FilenameIndex.getAllFilesByExt(project, ext, scope))
        }
        return files
    }

    /**
     * Converts a file to its auto-generated Ren'Py image name.
     * E.g., `game/images/eileen_happy.png` -> `"eileen happy"`
     *       `game/images/bg room.jpg` -> `"bg room"`
     */
    fun toRenPyImageName(file: VirtualFile): String {
        val path = file.path.replace('\\', '/')
        val relative = if (path.contains("/images/")) {
            path.substringAfter("/images/")
        } else {
            file.name
        }
        val cleanPath = relative.substringBeforeLast('.')
        return cleanPath.replace('/', ' ').replace('_', ' ').trim()
    }

    /**
     * Finds explicit image declarations (`image <name> = ...`) across all project `.rpy` files.
     */
    fun findImageDeclarations(project: Project): List<RenPyImageDeclaration> {
        val declarations = mutableListOf<RenPyImageDeclaration>()
        val psiManager = PsiManager.getInstance(project)
        val files = FileTypeIndex.getFiles(RenpyFileType, GlobalSearchScope.projectScope(project))

        for (vFile in files) {
            val rpyFile = psiManager.findFile(vFile) as? RenPyFile ?: continue
            val statements = PsiTreeUtil.findChildrenOfType(rpyFile, RenPyImageStatement::class.java)
            for (stmt in statements) {
                stmt.imageDeclaration?.let { declarations.add(it) }
            }
        }
        return declarations
    }

    /**
     * Resolves an image name or relative path to its target [PsiElement] (either a [PsiFile] on disk
     * or a [RenPyImageDeclaration] in script).
     */
    fun resolveImage(project: Project, nameOrPath: String): PsiElement? {
        val clean = nameOrPath.trim('"', '\'', ' ', '\t')
        if (clean.isEmpty()) return null
        val psiManager = PsiManager.getInstance(project)

        // 1. Direct relative path lookup from project root and game/ folder
        val baseDir = project.guessProjectDir()
        if (baseDir != null) {
            val direct = baseDir.findFileByRelativePath(clean)
                ?: baseDir.findFileByRelativePath("game/$clean")
                ?: baseDir.findFileByRelativePath(clean.removePrefix("game/"))
            if (direct != null && direct.isValid) {
                val psi = psiManager.findFile(direct)
                if (psi != null) return psi
            }
        }

        val allImages = findAllImageFiles(project)
        val normalizedTarget = clean.replace('_', ' ').replace('/', ' ').lowercase()

        // 2. Direct or normalized path/name match across project images
        for (vFile in allImages) {
            val autoName = toRenPyImageName(vFile).lowercase()
            val filename = vFile.name.lowercase()
            val nameWithoutExt = vFile.nameWithoutExtension.lowercase()
            val vPath = vFile.path.replace('\\', '/').lowercase()
            val targetPath = clean.replace('\\', '/').lowercase()

            if (autoName == normalizedTarget ||
                filename == targetPath ||
                nameWithoutExt == normalizedTarget ||
                vPath.endsWith(targetPath) ||
                vPath.endsWith("/$targetPath")
            ) {
                return psiManager.findFile(vFile)
            }
        }

        // 2. Lookup in image declarations (e.g. image bg room = "#000")
        for (decl in findImageDeclarations(project)) {
            if (decl.text.trim().equals(clean, ignoreCase = true)) {
                return decl
            }
        }

        return null
    }

    /**
     * Resolves an audio track name or relative path (e.g., `"audio/bgm.ogg"`) to its corresponding [PsiFile].
     */
    fun resolveAudio(project: Project, nameOrPath: String): PsiFile? {
        val clean = nameOrPath.trim('"', '\'', ' ', '\t')
        if (clean.isEmpty()) return null
        val psiManager = PsiManager.getInstance(project)

        // 1. Direct relative path lookup from project root and game/ folder
        val baseDir = project.guessProjectDir()
        if (baseDir != null) {
            val direct = baseDir.findFileByRelativePath(clean)
                ?: baseDir.findFileByRelativePath("game/$clean")
                ?: baseDir.findFileByRelativePath(clean.removePrefix("game/"))
            if (direct != null && direct.isValid) {
                val psi = psiManager.findFile(direct)
                if (psi != null) return psi
            }
        }

        val allAudio = findAllAudioFiles(project)
        val targetPath = clean.replace('\\', '/').lowercase()
        val targetName = clean.substringAfterLast('/').substringAfterLast('\\').lowercase()
        val targetWithoutExt = targetName.substringBeforeLast('.')

        for (file in allAudio) {
            val fPath = file.path.replace('\\', '/').lowercase()
            val fName = file.name.lowercase()
            val fWithoutExt = file.nameWithoutExtension.lowercase()

            if (fPath.endsWith(targetPath) ||
                fPath.endsWith("/$targetPath") ||
                fName == targetName ||
                fWithoutExt == targetWithoutExt
            ) {
                return psiManager.findFile(file)
            }
        }

        return null
    }

    /**
     * Returns a set of all valid image candidate names for code autocompletion.
     */
    fun getAllImageNames(project: Project): Set<String> {
        val names = linkedSetOf<String>()
        for (file in findAllImageFiles(project)) {
            names.add(toRenPyImageName(file))
            names.add(file.name)
        }
        for (decl in findImageDeclarations(project)) {
            names.add(decl.text.trim())
        }
        return names
    }

    /**
     * Returns a set of all valid audio candidate paths for code autocompletion.
     */
    fun getAllAudioPaths(project: Project): Set<String> {
        val paths = linkedSetOf<String>()
        for (file in findAllAudioFiles(project)) {
            paths.add(file.nameWithoutExtension)
            paths.add(file.name)
            val path = file.path.replace('\\', '/')
            if (path.contains("/game/")) {
                paths.add(path.substringAfter("/game/"))
            }
        }
        return paths
    }
}
