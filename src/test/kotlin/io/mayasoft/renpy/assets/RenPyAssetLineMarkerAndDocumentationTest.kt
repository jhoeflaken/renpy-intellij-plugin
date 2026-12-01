package io.mayasoft.renpy.assets

import com.intellij.testFramework.fixtures.BasePlatformTestCase
import io.mayasoft.renpy.psi.RenPySceneStatement
import io.mayasoft.renpy.psi.RenPyShowStatement
import com.intellij.psi.util.PsiTreeUtil

class RenPyAssetLineMarkerAndDocumentationTest : BasePlatformTestCase() {

    fun testImageLineMarkers() {
        myFixture.addFileToProject("game/images/bg room.png", "image data")
        myFixture.addFileToProject("game/images/eileen happy.png", "image data")

        val file = myFixture.configureByText(
            "script.rpy",
            """
            image custom_bg = "images/bg_custom.png"
            
            label start:
                scene bg room
                show eileen happy at right
                return
            """.trimIndent()
        )

        val provider = RenPyAssetLineMarkerProvider()
        val sceneStmt = PsiTreeUtil.findChildOfType(file, RenPySceneStatement::class.java)
        assertNotNull(sceneStmt)
        val sceneLeaf = sceneStmt!!.firstChild
        val sceneMarker = provider.getLineMarkerInfo(sceneLeaf)
        assertNotNull("Scene statement leaf should have line marker", sceneMarker)

        val showStmt = PsiTreeUtil.findChildOfType(file, RenPyShowStatement::class.java)
        assertNotNull(showStmt)
        val showLeaf = showStmt!!.firstChild
        val showMarker = provider.getLineMarkerInfo(showLeaf)
        assertNotNull("Show statement leaf should have line marker", showMarker)
    }

    fun testAssetDocumentation() {
        val imageFile = myFixture.addFileToProject("game/images/bg room.png", "image content")
        val audioFile = myFixture.addFileToProject("game/audio/theme.ogg", "audio content")

        val docProvider = RenPyAssetDocumentationProvider()

        val imageDoc = docProvider.generateDoc(imageFile, null)
        assertNotNull(imageDoc)
        assertTrue(imageDoc!!.contains("Ren'Py Image"))
        assertTrue(imageDoc.contains("bg room.png"))

        val audioDoc = docProvider.generateDoc(audioFile, null)
        assertNotNull(audioDoc)
        assertTrue(audioDoc!!.contains("Ren'Py Audio"))
        assertTrue(audioDoc.contains("theme.ogg"))
    }
}
