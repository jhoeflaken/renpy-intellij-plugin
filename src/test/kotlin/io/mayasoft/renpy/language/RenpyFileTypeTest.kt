package io.mayasoft.renpy.language

import com.intellij.openapi.fileTypes.FileTypeManager
import com.intellij.testFramework.fixtures.BasePlatformTestCase

class RenpyFileTypeTest : BasePlatformTestCase() {
    fun testRenpyFilesAreRegistered() {
        val scriptFileType = FileTypeManager.getInstance().getFileTypeByFileName("script.rpy")
        val moduleFileType = FileTypeManager.getInstance().getFileTypeByFileName("module.rpym")

        assertSame(RenpyFileType, scriptFileType)
        assertSame(RenpyFileType, moduleFileType)
        assertSame(RenPyLanguage, RenpyFileType.language)
        assertNotNull(RenpyFileType.icon)
    }
}
