package io.mayasoft.renpy.language

import com.intellij.psi.PsiErrorElement
import com.intellij.psi.impl.DebugUtil
import com.intellij.psi.util.PsiTreeUtil
import com.intellij.testFramework.fixtures.BasePlatformTestCase
import io.mayasoft.renpy.psi.RenPyScreenStatement
import io.mayasoft.renpy.psi.RenPyTransformStatement

class RenPyScreenAndTransformParserTest : BasePlatformTestCase() {

    fun testScreenDeclarationsAndProperties() {
        val source = """
            screen main_menu():
                tag menu
                style_prefix "main_menu"
                modal True
                zorder 100
                add "gui/main_menu.png"
                frame:
                    vbox:
                        textbutton _("Start") action Start()
                        textbutton _("Load") action ShowMenu("load")
                        textbutton _("Quit") action Quit()

            screen inventory(player, items, max_weight=50):
                tag hud
                modal False
                frame:
                    has vbox
                    text "Player: [player.name]"
                    for item in items:
                        textbutton item.name action item.use

            init screen notify(message):
                zorder 200
                frame:
                    text message

            init -1 screen custom_dialog(who, what):
                window:
                    id "window"
                    if who is not None:
                        text who id "who"
                    text what id "what"
        """.trimIndent()

        val file = myFixture.configureByText("screens.rpy", source)
        assertTrue(DebugUtil.psiToString(file, false), PsiTreeUtil.findChildrenOfType(file, PsiErrorElement::class.java).isEmpty())

        val screens = PsiTreeUtil.findChildrenOfType(file, RenPyScreenStatement::class.java).toList()
        assertEquals(4, screens.size)
        assertEquals("main_menu", screens[0].screenDeclaration?.text)
        assertEquals("inventory", screens[1].screenDeclaration?.text)
        assertEquals("notify", screens[2].screenDeclaration?.text)
        assertEquals("custom_dialog", screens[3].screenDeclaration?.text)
    }

    fun testScreenLayoutContainersAndWidgets() {
        val source = """
            screen test_ui():
                frame:
                    xalign 0.5
                    yalign 0.5
                    vbox:
                        spacing 10
                        hbox:
                            text "Label:"
                            textbutton "Click Me" action Return(1)
                        grid 2 2:
                            text "1,1"
                            text "1,2"
                            text "2,1"
                            text "2,2"
                        viewport:
                            scrollbars "vertical"
                            mousewheel True
                            vbox:
                                text "Scrollable Content"
                        window:
                            text "A window"
                        fixed:
                            text "Fixed overlay"
                        side "c r":
                            text "Side content"
                        imagebutton auto "gui/btn_%s.png" action Start()
                        button:
                            text "Custom Button Body"
                            action NullAction()
                        bar value VariableValue("health", 100)
                        vbar value Preference("sound volume")
                        null height 20 width 10
                        key "K_ESCAPE" action Return()
                        timer 5.0 action Hide("test_ui")
                        input value VariableInputValue("player_name")
        """.trimIndent()

        val file = myFixture.configureByText("screens.rpy", source)
        assertTrue(DebugUtil.psiToString(file, false), PsiTreeUtil.findChildrenOfType(file, PsiErrorElement::class.java).isEmpty())

        val screens = PsiTreeUtil.findChildrenOfType(file, RenPyScreenStatement::class.java).toList()
        assertEquals(1, screens.size)
        assertEquals("test_ui", screens[0].screenDeclaration?.text)
    }

    fun testScreenControlFlowAndScriptIntegration() {
        val source = """
            screen quest_log():
                default current_tab = "main"
                ${'$'} active_count = len(quests)
                python:
                    sorted_quests = sorted(quests, key=lambda q: q.id)
                use nav_bar(current_tab)
                if current_tab == "main":
                    text "Main quests: [active_count]"
                elif current_tab == "side":
                    text "Side quests"
                else:
                    text "Completed"
                for q in quests:
                    if q.active:
                        textbutton q.title action SetVariable("selected_quest", q)
                showif is_unlocked:
                    text "Secret Quest Available!"
        """.trimIndent()

        val file = myFixture.configureByText("screens.rpy", source)
        assertTrue(DebugUtil.psiToString(file, false), PsiTreeUtil.findChildrenOfType(file, PsiErrorElement::class.java).isEmpty())

        val screens = PsiTreeUtil.findChildrenOfType(file, RenPyScreenStatement::class.java).toList()
        assertEquals(1, screens.size)
        assertEquals("quest_log", screens[0].screenDeclaration?.text)
    }

    fun testTransformDeclarations() {
        val source = """
            transform move_right(start_x=0.0, end_x=1.0):
                xalign start_x
                linear 2.0 xalign end_x
                repeat

            transform simple_bounce:
                yoffset 0
                easein 0.3 yoffset -20
                easeout 0.3 yoffset 0
                repeat

            transform dynamic_fade = Transform(function=fade_function)

            init -2 transform zoom_in:
                zoom 0.5
                linear 1.0 zoom 1.0
        """.trimIndent()

        val file = myFixture.configureByText("transforms.rpy", source)
        assertTrue(DebugUtil.psiToString(file, false), PsiTreeUtil.findChildrenOfType(file, PsiErrorElement::class.java).isEmpty())

        val transforms = PsiTreeUtil.findChildrenOfType(file, RenPyTransformStatement::class.java).toList()
        assertEquals(4, transforms.size)
        assertEquals("move_right", transforms[0].transformDeclaration?.text)
        assertEquals("simple_bounce", transforms[1].transformDeclaration?.text)
        assertEquals("dynamic_fade", transforms[2].transformDeclaration?.text)
        assertEquals("zoom_in", transforms[3].transformDeclaration?.text)
    }

    fun testAtlBlocksAndComplexAnimations() {
        val source = """
            transform complex_anim:
                parallel:
                    alpha 0.0
                    linear 1.0 alpha 1.0
                parallel:
                    xpos 0.0
                    easein 2.0 xpos 0.8
                block:
                    zoom 1.0
                    linear 0.5 zoom 1.2
                    linear 0.5 zoom 1.0
                    repeat 3
                choice:
                    rotate 0
                    linear 1.0 rotate 360
                choice 2:
                    rotate 0
                    linear 1.0 rotate -360
                contains:
                    "sparkle1.png"
                    pause 0.2
                    "sparkle2.png"
                on show:
                    alpha 0.0
                    linear 0.5 alpha 1.0
                on hide:
                    linear 0.5 alpha 0.0
                time 5.0
                function my_custom_effect
        """.trimIndent()

        val file = myFixture.configureByText("transforms.rpy", source)
        assertTrue(DebugUtil.psiToString(file, false), PsiTreeUtil.findChildrenOfType(file, PsiErrorElement::class.java).isEmpty())

        val transforms = PsiTreeUtil.findChildrenOfType(file, RenPyTransformStatement::class.java).toList()
        assertEquals(1, transforms.size)
        assertEquals("complex_anim", transforms[0].transformDeclaration?.text)
    }

    fun testInScreenInlineTransformBlock() {
        val source = """
            screen animated_box():
                frame:
                    transform:
                        alpha 0.0
                        easein 0.5 alpha 1.0
                    text "Fade In Box"
        """.trimIndent()

        val file = myFixture.configureByText("screens.rpy", source)
        assertTrue(DebugUtil.psiToString(file, false), PsiTreeUtil.findChildrenOfType(file, PsiErrorElement::class.java).isEmpty())

        val screens = PsiTreeUtil.findChildrenOfType(file, RenPyScreenStatement::class.java).toList()
        assertEquals(1, screens.size)

        val transforms = PsiTreeUtil.findChildrenOfType(file, RenPyTransformStatement::class.java).toList()
        assertEquals(1, transforms.size)
        assertNull("Anonymous transform inside screen should have null declaration", transforms[0].transformDeclaration)
    }
}
