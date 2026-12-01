package io.mayasoft.renpy.project.sdk

import com.intellij.openapi.util.io.FileUtil
import com.intellij.testFramework.fixtures.BasePlatformTestCase
import java.io.File

class RenPySdkUtilTest : BasePlatformTestCase() {

    fun testInvalidPathsReturnFalse() {
        assertFalse(RenPySdkUtil.isValidRenPySdk(null))
        assertFalse(RenPySdkUtil.isValidRenPySdk(""))
        assertFalse(RenPySdkUtil.isValidRenPySdk("   "))
        assertFalse(RenPySdkUtil.isValidRenPySdk("C:/non/existent/path/for/sdk"))
    }

    fun testValidSdkDetectionWithExecutable() {
        val tempDir = FileUtil.createTempDirectory("renpy_sdk_test", null)
        try {
            // Initially without renpy.exe
            assertFalse(RenPySdkUtil.isValidRenPySdk(tempDir.absolutePath))

            // Create renpy.exe or renpy.py
            val fakeExe = File(tempDir, "renpy.exe")
            fakeExe.createNewFile()

            assertTrue(RenPySdkUtil.isValidRenPySdk(tempDir.absolutePath))
            assertNotNull(RenPySdkUtil.findExecutable(tempDir.absolutePath))
        } finally {
            FileUtil.delete(tempDir)
        }
    }
}
