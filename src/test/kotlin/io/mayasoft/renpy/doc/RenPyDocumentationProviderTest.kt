package io.mayasoft.renpy.doc

import com.intellij.psi.util.PsiTreeUtil
import com.intellij.testFramework.fixtures.BasePlatformTestCase
import io.mayasoft.renpy.psi.RenPyLabelStatement
import io.mayasoft.renpy.psi.RenPyScreenStatement
import io.mayasoft.renpy.psi.RenPyTransformStatement

class RenPyDocumentationProviderTest : BasePlatformTestCase() {

    fun testKeywordAndStatementDocumentation() {
        val provider = RenPyDocumentationProvider()

        val labelDoc = provider.generateDoc(null, myFixture.configureByText("dummy.rpy", "label").findElementAt(1))
        assertNotNull("Should provide documentation for 'label'", labelDoc)
        assertTrue(labelDoc!!.contains("label &lt;name&gt;:"))
        assertTrue(labelDoc.contains("Ren'Py Official Documentation"))

        val jumpDoc = provider.generateDoc(null, myFixture.configureByText("dummy2.rpy", "jump").findElementAt(1))
        assertNotNull("Should provide documentation for 'jump'", jumpDoc)
        assertTrue(jumpDoc!!.contains("jump &lt;target&gt;"))

        val sceneDoc = provider.generateDoc(null, myFixture.configureByText("dummy3.rpy", "scene").findElementAt(1))
        assertNotNull("Should provide documentation for 'scene'", sceneDoc)
        assertTrue(sceneDoc!!.contains("scene [image]"))
    }

    fun testBuiltInAndConfigDocumentation() {
        val provider = RenPyDocumentationProvider()

        val charDoc = provider.generateDoc(null, myFixture.configureByText("dummy4.rpy", "Character").findElementAt(2))
        assertNotNull("Should provide documentation for 'Character'", charDoc)
        assertTrue(charDoc!!.contains("Character"))
        assertTrue(charDoc.contains("what_prefix"))

        val configDoc = provider.generateDoc(null, myFixture.configureByText("dummy5.rpy", "define config.name = \"Title\"").findElementAt(10))
        assertNotNull("Should provide documentation for 'config.name'", configDoc)
        assertTrue(configDoc!!.contains("config.name"))

        val pauseDoc = provider.generateDoc(null, myFixture.configureByText("dummy6.rpy", "\$ renpy.pause(1.0)").findElementAt(5))
        assertNotNull("Should provide documentation for 'renpy.pause'", pauseDoc)
        assertTrue(pauseDoc!!.contains("renpy.pause"))
    }

    fun testAtlPropertyDocumentation() {
        val provider = RenPyDocumentationProvider()

        val alignDoc = provider.generateDoc(null, myFixture.configureByText("dummy7.rpy", "xalign").findElementAt(1))
        assertNotNull("Should provide documentation for 'xalign'", alignDoc)
        assertTrue(alignDoc!!.contains("xalign &lt;float&gt;"))

        val linearDoc = provider.generateDoc(null, myFixture.configureByText("dummy8.rpy", "linear").findElementAt(1))
        assertNotNull("Should provide documentation for 'linear'", linearDoc)
        assertTrue(linearDoc!!.contains("linear &lt;duration&gt;"))
    }

    fun testPsiElementDocumentation() {
        val file = myFixture.configureByText(
            "script.rpy",
            """
            screen stats():
                text "Points"
                
            transform slide_in:
                xalign 0.5
                
            label start:
                "Hello"
            """.trimIndent()
        )

        val provider = RenPyDocumentationProvider()

        val screenStmt = PsiTreeUtil.findChildOfType(file, RenPyScreenStatement::class.java)
        assertNotNull(screenStmt)
        val screenDoc = provider.generateDoc(screenStmt, null)
        assertNotNull(screenDoc)
        assertTrue(screenDoc!!.contains("stats"))

        val transformStmt = PsiTreeUtil.findChildOfType(file, RenPyTransformStatement::class.java)
        assertNotNull(transformStmt)
        val transformDoc = provider.generateDoc(transformStmt, null)
        assertNotNull(transformDoc)
        assertTrue(transformDoc!!.contains("slide_in"))

        val labelStmt = PsiTreeUtil.findChildOfType(file, RenPyLabelStatement::class.java)
        assertNotNull(labelStmt)
        val labelDoc = provider.generateDoc(labelStmt, null)
        assertNotNull(labelDoc)
        assertTrue(labelDoc!!.contains("start"))
    }

    fun testAssetFileDocumentation() {
        val imgFile = myFixture.addFileToProject("game/images/bg meadow.png", "image data")
        val audioFile = myFixture.addFileToProject("game/audio/theme.ogg", "audio data")

        val provider = RenPyDocumentationProvider()

        val imgDoc = provider.generateDoc(imgFile, null)
        assertNotNull(imgDoc)
        assertTrue(imgDoc!!.contains("bg meadow.png"))

        val audioDoc = provider.generateDoc(audioFile, null)
        assertNotNull(audioDoc)
        assertTrue(audioDoc!!.contains("theme.ogg"))
    }

    fun testGetCustomDocumentationElementAndCharacterParams() {
        val file = myFixture.configureByText(
            "script.rpy",
            """
            define e = Character("Eileen", color="#c8ffc8", what_prefix="~")
            $ renpy.pause(2.0)
            """.trimIndent()
        )

        val provider = RenPyDocumentationProvider()

        // Test custom doc element on Character
        val charOffset = file.text.indexOf("Character")
        val charElement = file.findElementAt(charOffset)
        assertNotNull(charElement)
        val customElement = provider.getCustomDocumentationElement(myFixture.editor, file, charElement, charOffset)
        assertNotNull(customElement)
        val charDoc = provider.generateDoc(customElement, charElement)
        assertNotNull(charDoc)
        assertTrue(charDoc!!.contains("Character"))

        // Test custom doc element on what_prefix parameter
        val paramOffset = file.text.indexOf("what_prefix")
        val paramElement = file.findElementAt(paramOffset)
        assertNotNull(paramElement)
        val paramDoc = provider.generateDoc(paramElement, paramElement)
        assertNotNull(paramDoc)
        assertTrue(paramDoc!!.contains("what_prefix"))
        assertTrue(paramDoc.contains("Character Parameter"))

        // Test custom doc on renpy.pause
        val pauseOffset = file.text.indexOf("pause")
        val pauseElement = file.findElementAt(pauseOffset)
        assertNotNull(pauseElement)
        val pauseDoc = provider.generateDoc(pauseElement, pauseElement)
        assertNotNull(pauseDoc)
        assertTrue(pauseDoc!!.contains("renpy.pause"))

        // Test custom doc on color parameter
        val colorOffset = file.text.indexOf("color")
        val colorElement = file.findElementAt(colorOffset)
        assertNotNull(colorElement)
        val colorDoc = provider.generateDoc(colorElement, colorElement)
        assertNotNull(colorDoc)
        assertTrue(colorDoc!!.contains("color"))
        assertTrue(colorDoc.contains("Character Parameter"))

        // Test doc on define keyword
        val defineOffset = file.text.indexOf("define")
        val defineElement = file.findElementAt(defineOffset)
        assertNotNull(defineElement)
        val defineDoc = provider.generateDoc(defineElement, defineElement)
        assertNotNull(defineDoc)
        assertTrue(defineDoc!!.contains("define"))
    }
}
