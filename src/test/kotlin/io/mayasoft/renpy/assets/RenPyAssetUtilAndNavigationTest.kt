package io.mayasoft.renpy.assets

import com.intellij.psi.PsiFile
import com.intellij.testFramework.fixtures.BasePlatformTestCase
import io.mayasoft.renpy.psi.RenPyImageDeclaration

class RenPyAssetUtilAndNavigationTest : BasePlatformTestCase() {

    fun testAutoImageDiscoveryAndResolution() {
        val bgRoom = myFixture.addFileToProject("game/images/bg room.png", "fake image bytes")
        val eileenHappy = myFixture.addFileToProject("game/images/eileen_happy.webp", "fake image bytes")

        val resolvedBg = RenPyAssetUtil.resolveImage(project, "bg room")
        assertNotNull("Auto image 'bg room' should resolve to file", resolvedBg)
        assertTrue(resolvedBg is PsiFile)
        assertEquals(bgRoom.virtualFile, (resolvedBg as PsiFile).virtualFile)

        val resolvedEileen = RenPyAssetUtil.resolveImage(project, "eileen happy")
        assertNotNull("Auto image 'eileen happy' should resolve from 'eileen_happy.webp'", resolvedEileen)
        assertTrue(resolvedEileen is PsiFile)
        assertEquals(eileenHappy.virtualFile, (resolvedEileen as PsiFile).virtualFile)
    }

    fun testAudioResolution() {
        val bgmFile = myFixture.addFileToProject("game/audio/bgm01.ogg", "fake audio bytes")
        val sfxFile = myFixture.addFileToProject("game/audio/click.wav", "fake audio bytes")

        val resolvedBgm = RenPyAssetUtil.resolveAudio(project, "audio/bgm01.ogg")
        assertNotNull("Audio with relative path should resolve", resolvedBgm)
        assertEquals(bgmFile.virtualFile, resolvedBgm?.virtualFile)

        val resolvedSfxBare = RenPyAssetUtil.resolveAudio(project, "click")
        assertNotNull("Bare audio name should resolve from audio folder", resolvedSfxBare)
        assertEquals(sfxFile.virtualFile, resolvedSfxBare?.virtualFile)
    }

    fun testImageDeclarationResolution() {
        myFixture.addFileToProject(
            "script.rpy",
            """
            image bg space = "#000"
            image custom_logo = "logo.png"
            """.trimIndent()
        )

        val resolvedSpace = RenPyAssetUtil.resolveImage(project, "bg space")
        assertNotNull("Declared image should resolve", resolvedSpace)
        assertTrue(resolvedSpace is RenPyImageDeclaration)
        assertEquals("bg space", resolvedSpace?.text)
    }

    fun testAssetCompletion() {
        myFixture.addFileToProject("game/images/bg room.png", "image")
        myFixture.addFileToProject("game/images/eileen happy.png", "image")
        myFixture.addFileToProject("game/audio/theme.ogg", "audio")

        myFixture.configureByText(
            "script.rpy",
            """
            label start:
                scene <caret>
            """.trimIndent()
        )

        val sceneLookups = myFixture.completeBasic().map { it.lookupString }
        assertTrue("scene should complete 'bg room'", sceneLookups.contains("bg room"))
        assertTrue("scene should complete 'eileen happy'", sceneLookups.contains("eileen happy"))

        myFixture.configureByText(
            "script2.rpy",
            """
            label start:
                play music <caret>
            """.trimIndent()
        )

        val audioLookups = myFixture.completeBasic().map { it.lookupString }
        assertTrue("audio completion should include 'theme.ogg' or '\"audio/theme.ogg\"'", audioLookups.any { it.contains("theme") })
    }
}
