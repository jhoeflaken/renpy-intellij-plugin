package io.mayasoft.renpy.project.view

import com.intellij.ide.projectView.impl.nodes.PsiDirectoryNode
import com.intellij.ide.projectView.impl.nodes.PsiFileNode
import com.intellij.ide.util.treeView.AbstractTreeNode
import com.intellij.testFramework.fixtures.BasePlatformTestCase
import io.mayasoft.renpy.project.sdk.RenPyProjectSdkSettings

class RenPyTreeStructureProviderTest : BasePlatformTestCase() {

    fun testIsCompiledRenPyFileHelper() {
        assertTrue(RenPyTreeStructureProvider.isCompiledRenPyFile("script.rpyc"))
        assertTrue(RenPyTreeStructureProvider.isCompiledRenPyFile("options.rpyc"))
        assertTrue(RenPyTreeStructureProvider.isCompiledRenPyFile("common.rpymc"))
        assertTrue(RenPyTreeStructureProvider.isCompiledRenPyFile("cache.rpyb"))
        assertTrue(RenPyTreeStructureProvider.isCompiledRenPyFile("SCRIPT.RPYC"))
        assertTrue(RenPyTreeStructureProvider.isCompiledRenPyFile("MODULE.RPYMC"))

        assertFalse(RenPyTreeStructureProvider.isCompiledRenPyFile("script.rpy"))
        assertFalse(RenPyTreeStructureProvider.isCompiledRenPyFile("module.rpym"))
        assertFalse(RenPyTreeStructureProvider.isCompiledRenPyFile("logic_ren.py"))
        assertFalse(RenPyTreeStructureProvider.isCompiledRenPyFile("image.png"))
        assertFalse(RenPyTreeStructureProvider.isCompiledRenPyFile("README.md"))
        assertFalse(RenPyTreeStructureProvider.isCompiledRenPyFile("rpyc"))
        assertFalse(RenPyTreeStructureProvider.isCompiledRenPyFile(null))
    }

    fun testIsRuntimeLogFileHelper() {
        assertTrue(RenPyTreeStructureProvider.isRuntimeLogFile("log.txt"))
        assertTrue(RenPyTreeStructureProvider.isRuntimeLogFile("traceback.txt"))
        assertTrue(RenPyTreeStructureProvider.isRuntimeLogFile("errors.txt"))
        assertTrue(RenPyTreeStructureProvider.isRuntimeLogFile("LOG.TXT"))
        assertTrue(RenPyTreeStructureProvider.isRuntimeLogFile("TRACEBACK.TXT"))

        assertFalse(RenPyTreeStructureProvider.isRuntimeLogFile("script.rpy"))
        assertFalse(RenPyTreeStructureProvider.isRuntimeLogFile("notes.txt"))
        assertFalse(RenPyTreeStructureProvider.isRuntimeLogFile("custom_log.txt"))
        assertFalse(RenPyTreeStructureProvider.isRuntimeLogFile(null))
    }

    fun testIsCacheOrSaveHelper() {
        assertTrue(RenPyTreeStructureProvider.isCacheOrSave("saves", true))
        assertTrue(RenPyTreeStructureProvider.isCacheOrSave("cache", true))
        assertTrue(RenPyTreeStructureProvider.isCacheOrSave("SAVES", true))
        assertTrue(RenPyTreeStructureProvider.isCacheOrSave("CACHE", true))
        assertTrue(RenPyTreeStructureProvider.isCacheOrSave("persistent", false))
        assertTrue(RenPyTreeStructureProvider.isCacheOrSave("1-1-LT1.save", false))
        assertTrue(RenPyTreeStructureProvider.isCacheOrSave("auto-1.save", false))
        assertTrue(RenPyTreeStructureProvider.isCacheOrSave("quick-1.save", false))

        assertFalse(RenPyTreeStructureProvider.isCacheOrSave("game", true))
        assertFalse(RenPyTreeStructureProvider.isCacheOrSave("images", true))
        assertFalse(RenPyTreeStructureProvider.isCacheOrSave("script.rpy", false))
        assertFalse(RenPyTreeStructureProvider.isCacheOrSave(null, false))
    }

    fun testModifyFiltersCompiledFilesWhenEnabled() {
        val settings = RenPyProjectSdkSettings.getInstance(project)
        settings.hideCompiledFiles = true
        settings.hideRuntimeLogs = false
        settings.hideCacheAndSaves = false

        val rpyFile = myFixture.addFileToProject("game/script.rpy", "label start:\n    return\n")
        val rpycFile = myFixture.addFileToProject("game/script.rpyc", "BIN_DATA")
        val rpymcFile = myFixture.addFileToProject("game/extra.rpymc", "BIN_DATA")
        val rpybFile = myFixture.addFileToProject("game/bytecode.rpyb", "BIN_DATA")
        val pngFile = myFixture.addFileToProject("game/images/bg.png", "PNG_DATA")

        val rpyNode = PsiFileNode(project, rpyFile, null)
        val rpycNode = PsiFileNode(project, rpycFile, null)
        val rpymcNode = PsiFileNode(project, rpymcFile, null)
        val rpybNode = PsiFileNode(project, rpybFile, null)
        val pngNode = PsiFileNode(project, pngFile, null)

        val children = mutableListOf<AbstractTreeNode<*>>(
            rpyNode,
            rpycNode,
            rpymcNode,
            rpybNode,
            pngNode
        )

        val provider = RenPyTreeStructureProvider()
        val modified = provider.modify(rpyNode, children, null)

        assertEquals(2, modified.size)
        assertTrue(modified.contains(rpyNode))
        assertTrue(modified.contains(pngNode))
        assertFalse(modified.contains(rpycNode))
        assertFalse(modified.contains(rpymcNode))
        assertFalse(modified.contains(rpybNode))
    }

    fun testModifyFiltersRuntimeLogsAndCacheSavesWhenEnabled() {
        val settings = RenPyProjectSdkSettings.getInstance(project)
        settings.hideCompiledFiles = true
        settings.hideRuntimeLogs = true
        settings.hideCacheAndSaves = true

        val rpyFile = myFixture.addFileToProject("game/script.rpy", "label start:\n    return\n")
        val logFile = myFixture.addFileToProject("log.txt", "LOG")
        val tracebackFile = myFixture.addFileToProject("traceback.txt", "TRACEBACK")
        val errorsFile = myFixture.addFileToProject("errors.txt", "ERRORS")
        val saveFile = myFixture.addFileToProject("game/saves/1-1.save", "SAVE_DATA")
        val persistentFile = myFixture.addFileToProject("game/saves/persistent", "DATA")
        val savesDir = myFixture.findFileInTempDir("game/saves")
        val psiSavesDir = myFixture.psiManager.findDirectory(savesDir!!)!!

        val rpyNode = PsiFileNode(project, rpyFile, null)
        val logNode = PsiFileNode(project, logFile, null)
        val tracebackNode = PsiFileNode(project, tracebackFile, null)
        val errorsNode = PsiFileNode(project, errorsFile, null)
        val saveNode = PsiFileNode(project, saveFile, null)
        val persistentNode = PsiFileNode(project, persistentFile, null)
        val savesDirNode = PsiDirectoryNode(project, psiSavesDir, null)

        val children = mutableListOf<AbstractTreeNode<*>>(
            rpyNode,
            logNode,
            tracebackNode,
            errorsNode,
            saveNode,
            persistentNode,
            savesDirNode
        )

        val provider = RenPyTreeStructureProvider()
        val modified = provider.modify(rpyNode, children, null)

        assertEquals(1, modified.size)
        assertTrue(modified.contains(rpyNode))
        assertFalse(modified.contains(logNode))
        assertFalse(modified.contains(tracebackNode))
        assertFalse(modified.contains(errorsNode))
        assertFalse(modified.contains(saveNode))
        assertFalse(modified.contains(persistentNode))
        assertFalse(modified.contains(savesDirNode))
    }

    fun testModifyRetainsAllWhenDisabled() {
        val settings = RenPyProjectSdkSettings.getInstance(project)
        settings.hideCompiledFiles = false
        settings.hideRuntimeLogs = false
        settings.hideCacheAndSaves = false

        val rpyFile = myFixture.addFileToProject("game/script.rpy", "label start:\n    return\n")
        val rpycFile = myFixture.addFileToProject("game/script.rpyc", "BIN_DATA")
        val logFile = myFixture.addFileToProject("log.txt", "LOG")

        val rpyNode = PsiFileNode(project, rpyFile, null)
        val rpycNode = PsiFileNode(project, rpycFile, null)
        val logNode = PsiFileNode(project, logFile, null)

        val children = mutableListOf<AbstractTreeNode<*>>(
            rpyNode,
            rpycNode,
            logNode
        )

        val provider = RenPyTreeStructureProvider()
        val modified = provider.modify(rpyNode, children, null)

        assertEquals(3, modified.size)
        assertTrue(modified.contains(rpyNode))
        assertTrue(modified.contains(rpycNode))
        assertTrue(modified.contains(logNode))
    }
}
