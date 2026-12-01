package io.mayasoft.renpy.language

import com.intellij.openapi.fileTypes.FileTypeManager
import com.intellij.testFramework.fixtures.BasePlatformTestCase

class RenpyFileTypeTest : BasePlatformTestCase() {
    fun testRenpyFilesAreRegistered() {
        val fileType = FileTypeManager.getInstance().getFileTypeByFileName("script.rpy")

        assertSame(RenpyFileType, fileType)
        assertSame(RenPyLanguage, RenpyFileType.language)
    }
}
