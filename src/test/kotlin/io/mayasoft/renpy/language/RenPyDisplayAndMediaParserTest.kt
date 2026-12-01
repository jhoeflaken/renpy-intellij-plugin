package io.mayasoft.renpy.language

import com.intellij.psi.PsiErrorElement
import com.intellij.psi.impl.DebugUtil
import com.intellij.psi.util.PsiTreeUtil
import com.intellij.testFramework.fixtures.BasePlatformTestCase
import io.mayasoft.renpy.psi.RenPyHideStatement
import io.mayasoft.renpy.psi.RenPyImageStatement
import io.mayasoft.renpy.psi.RenPyPlayStatement
import io.mayasoft.renpy.psi.RenPyQueueStatement
import io.mayasoft.renpy.psi.RenPySceneStatement
import io.mayasoft.renpy.psi.RenPyShowStatement
import io.mayasoft.renpy.psi.RenPyStopStatement
import io.mayasoft.renpy.psi.RenPyVoiceStatement
import io.mayasoft.renpy.psi.RenPyWithStatement

class RenPyDisplayAndMediaParserTest : BasePlatformTestCase() {

    fun testImageDeclarationsAndAtlBlocks() {
        val source = """
            image bg room = "images/bg_room.png"
            image eileen happy = im.Scale("images/eileen_happy.png", 300, 400)
            image star animated:
                "star1.png"
                pause 0.2
                "star2.png"
                pause 0.2
                repeat
        """.trimIndent()

        val file = myFixture.configureByText("script.rpy", source)
        assertEmpty(PsiTreeUtil.findChildrenOfType(file, PsiErrorElement::class.java))

        val images = PsiTreeUtil.findChildrenOfType(file, RenPyImageStatement::class.java).toList()
        assertEquals(3, images.size)
        assertEquals("bg room", images[0].imageDeclaration?.text)
        assertEquals("\"images/bg_room.png\"", images[0].imageValue?.text)
        assertEquals("eileen happy", images[1].imageDeclaration?.text)
        assertEquals("star animated", images[2].imageDeclaration?.text)
    }

    fun testSceneStatementsWithClausesAndAtl() {
        val source = """
            label start:
                scene
                scene bg room with fade
                scene expression "bg_" + current_time as background at center onlayer master zorder 1
                scene bg space:
                    zoom 2.0
                    linear 5.0 zoom 1.0
                return
        """.trimIndent()

        val file = myFixture.configureByText("script.rpy", source)
        assertTrue(DebugUtil.psiToString(file, false), PsiTreeUtil.findChildrenOfType(file, PsiErrorElement::class.java).isEmpty())

        val scenes = PsiTreeUtil.findChildrenOfType(file, RenPySceneStatement::class.java)
        assertEquals(4, scenes.size)
    }

    fun testShowAndHideStatements() {
        val source = """
            label start:
                show eileen happy at right with dissolve
                show expression "eileen_" + mood as eileen at Position(xpos=0.5, ypos=1.0) onlayer master behind other_char zorder 2
                show eileen happy:
                    alpha 0.0
                    easein 1.0 alpha 1.0
                hide eileen with dissolve
                hide expression current_actor onlayer master
                return
        """.trimIndent()

        val file = myFixture.configureByText("script.rpy", source)
        assertTrue(DebugUtil.psiToString(file, false), PsiTreeUtil.findChildrenOfType(file, PsiErrorElement::class.java).isEmpty())

        val shows = PsiTreeUtil.findChildrenOfType(file, RenPyShowStatement::class.java)
        assertEquals(3, shows.size)

        val hides = PsiTreeUtil.findChildrenOfType(file, RenPyHideStatement::class.java)
        assertEquals(2, hides.size)
    }

    fun testWithStatements() {
        val source = """
            label start:
                with fade
                with dissolve
                with None
                with Pause(1.5)
                return
        """.trimIndent()

        val file = myFixture.configureByText("script.rpy", source)
        assertTrue(DebugUtil.psiToString(file, false), PsiTreeUtil.findChildrenOfType(file, PsiErrorElement::class.java).isEmpty())

        val withStatements = PsiTreeUtil.findChildrenOfType(file, RenPyWithStatement::class.java)
        assertEquals(4, withStatements.size)
    }

    fun testAudioAndVoiceStatements() {
        val source = """
            label start:
                play music "audio/bgm01.ogg" fadein 1.0 fadeout 1.0 loop volume 0.8 if_changed
                play sound "audio/sfx.mp3"
                stop music fadeout 2.0
                stop sound
                queue music "audio/bgm02.ogg" loop
                voice "audio/voice01.ogg"
                voice sustain
                return
        """.trimIndent()

        val file = myFixture.configureByText("script.rpy", source)
        assertTrue(DebugUtil.psiToString(file, false), PsiTreeUtil.findChildrenOfType(file, PsiErrorElement::class.java).isEmpty())

        val plays = PsiTreeUtil.findChildrenOfType(file, RenPyPlayStatement::class.java)
        assertEquals(2, plays.size)

        val stops = PsiTreeUtil.findChildrenOfType(file, RenPyStopStatement::class.java)
        assertEquals(2, stops.size)

        val queues = PsiTreeUtil.findChildrenOfType(file, RenPyQueueStatement::class.java)
        assertEquals(1, queues.size)

        val voices = PsiTreeUtil.findChildrenOfType(file, RenPyVoiceStatement::class.java)
        assertEquals(2, voices.size)
    }
}
