package io.mayasoft.renpy.project.sdk

import com.intellij.openapi.util.SystemInfo
import java.io.File

object RenPySdkUtil {

    fun isValidRenPySdk(path: String?): Boolean {
        if (path.isNullOrBlank()) return false
        val dir = File(path)
        if (!dir.exists() || !dir.isDirectory) return false

        val executableCandidates = listOf(
            "renpy.exe",
            "renpy.py",
            "renpy.sh",
            "renpy",
            "lib"
        )
        return executableCandidates.any { File(dir, it).exists() }
    }

    fun findExecutable(sdkPath: String?): File? {
        if (!isValidRenPySdk(sdkPath)) return null
        val dir = File(sdkPath!!)
        val candidates = when {
            SystemInfo.isWindows -> listOf("renpy.exe", "renpy.py")
            SystemInfo.isMac -> listOf("renpy.sh", "renpy.py", "renpy")
            else -> listOf("renpy.sh", "renpy.py", "renpy")
        }
        return candidates.map { File(dir, it) }.firstOrNull { it.exists() }
    }

    fun detectInstalledSdk(): String? {
        val envSdk = System.getenv("RENPY_HOME") ?: System.getenv("RENPY_SDK")
        if (isValidRenPySdk(envSdk)) return envSdk

        val userHome = System.getProperty("user.home") ?: ""
        val commonPaths = when {
            SystemInfo.isWindows -> listOf(
                "C:\\renpy",
                "C:\\Program Files\\RenPy",
                "C:\\Program Files (x86)\\RenPy",
                "$userHome\\AppData\\Local\\Programs\\renpy"
            )
            SystemInfo.isMac -> listOf(
                "/Applications/RenPy.app",
                "/Applications/renpy"
            )
            else -> listOf(
                "/opt/renpy",
                "/usr/local/renpy",
                "$userHome/renpy"
            )
        }
        return commonPaths.firstOrNull { isValidRenPySdk(it) }
    }
}
