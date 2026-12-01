package io.mayasoft.renpy.language

import com.intellij.psi.PsiErrorElement
import com.intellij.psi.impl.DebugUtil
import com.intellij.psi.util.PsiTreeUtil
import com.intellij.testFramework.fixtures.BasePlatformTestCase
import io.mayasoft.renpy.psi.RenPyNewStatement
import io.mayasoft.renpy.psi.RenPyOldStatement
import io.mayasoft.renpy.psi.RenPySayStatement
import io.mayasoft.renpy.psi.RenPyTranslateStatement

class RenPyTranslationParserTest : BasePlatformTestCase() {

    fun testDialogueTranslations() {
        val source = """
            # game/script.rpy:10
            translate spanish start_a123b456:
                # e "Hello, world!"
                e "¡Hola, mundo!"

            # game/script.rpy:20
            translate spanish start_c789d012:
                voice "voice/spanish/01.ogg"
                e "¡Hasta luego!"
                jump after_start

            # Dialogue update for default language
            translate None start_e345f678:
                e "Updated English text!"
        """.trimIndent()

        val file = myFixture.configureByText("script.rpy", source)
        val errors = PsiTreeUtil.findChildrenOfType(file, PsiErrorElement::class.java)
        assertTrue(DebugUtil.psiToString(file, false), errors.isEmpty())

        val translations = PsiTreeUtil.findChildrenOfType(file, RenPyTranslateStatement::class.java).toList()
        assertEquals(3, translations.size)

        assertEquals("spanish", translations[0].translateLanguage?.text)
        assertEquals("start_a123b456", translations[0].translateTarget?.text)

        assertEquals("spanish", translations[1].translateLanguage?.text)
        assertEquals("start_c789d012", translations[1].translateTarget?.text)

        assertEquals("None", translations[2].translateLanguage?.text)
        assertEquals("start_e345f678", translations[2].translateTarget?.text)

        val sayStatements = PsiTreeUtil.findChildrenOfType(file, RenPySayStatement::class.java).toList()
        assertEquals(3, sayStatements.size)
        assertEquals("e \"¡Hola, mundo!\"", sayStatements[0].text.trim())
    }

    fun testStringTranslations() {
        val source = """
            translate spanish strings:
                old "Start Game"
                new "Comenzar Juego"

                old "Load Game"
                new "Cargar Juego"

                old "Preferences"
                new "Preferencias"

                old "Quit"
                new "Salir"

            translate None strings:
                old "Start"
                new "Start Game"
        """.trimIndent()

        val file = myFixture.configureByText("common.rpy", source)
        val errors = PsiTreeUtil.findChildrenOfType(file, PsiErrorElement::class.java)
        assertTrue(DebugUtil.psiToString(file, false), errors.isEmpty())

        val translations = PsiTreeUtil.findChildrenOfType(file, RenPyTranslateStatement::class.java).toList()
        assertEquals(2, translations.size)
        assertEquals("spanish", translations[0].translateLanguage?.text)
        assertEquals("strings", translations[0].translateTarget?.text)
        assertEquals("None", translations[1].translateLanguage?.text)
        assertEquals("strings", translations[1].translateTarget?.text)

        val oldStatements = PsiTreeUtil.findChildrenOfType(file, RenPyOldStatement::class.java).toList()
        val newStatements = PsiTreeUtil.findChildrenOfType(file, RenPyNewStatement::class.java).toList()

        assertEquals(5, oldStatements.size)
        assertEquals(5, newStatements.size)

        assertEquals("old \"Start Game\"", oldStatements[0].text.trim())
        assertEquals("new \"Comenzar Juego\"", newStatements[0].text.trim())
        assertEquals("old \"Quit\"", oldStatements[3].text.trim())
        assertEquals("new \"Salir\"", newStatements[3].text.trim())
    }

    fun testStyleTranslations() {
        val source = """
            translate spanish style default:
                font "gui/font/spanish.ttf"
                size 22

            translate japanese style say_dialogue:
                font "gui/font/japanese.otf"
                line_spacing 4
        """.trimIndent()

        val file = myFixture.configureByText("screens.rpy", source)
        val errors = PsiTreeUtil.findChildrenOfType(file, PsiErrorElement::class.java)
        assertTrue(DebugUtil.psiToString(file, false), errors.isEmpty())

        val translations = PsiTreeUtil.findChildrenOfType(file, RenPyTranslateStatement::class.java).toList()
        assertEquals(2, translations.size)
        assertEquals("spanish", translations[0].translateLanguage?.text)
        assertEquals("style default", translations[0].translateTarget?.text)
        assertEquals("japanese", translations[1].translateLanguage?.text)
        assertEquals("style say_dialogue", translations[1].translateTarget?.text)
    }

    fun testPythonTranslations() {
        val source = """
            translate piglatin python:
                gui.text_font = "piglatin.ttf"
                config.language = "piglatin"
        """.trimIndent()

        val file = myFixture.configureByText("options.rpy", source)
        val errors = PsiTreeUtil.findChildrenOfType(file, PsiErrorElement::class.java)
        assertTrue(DebugUtil.psiToString(file, false), errors.isEmpty())

        val translations = PsiTreeUtil.findChildrenOfType(file, RenPyTranslateStatement::class.java).toList()
        assertEquals(1, translations.size)
        assertEquals("piglatin", translations[0].translateLanguage?.text)
        assertEquals("python", translations[0].translateTarget?.text)
    }

    fun testRealisticTranslationFile() {
        val source = """
            # Translation file generated automatically by Ren'Py.

            init python:
                config.translations["french"] = "Français"

            # game/script.rpy:45
            translate french start_01a2b3c4:
                # e "Welcome to the game!"
                e "Bienvenue dans le jeu !"

            # game/script.rpy:48
            translate french start_02d3e4f5:
                # e "Make your choice."
                e "Faites votre choix."
                menu:
                    "Option A":
                        jump route_a_fr
                    "Option B":
                        jump route_b_fr

            translate french strings:
                old "Back"
                new "Retour"
                old "Auto"
                new "Automatique"

            translate french style default:
                font "fonts/french.ttf"
        """.trimIndent()

        val file = myFixture.configureByText("french_script.rpy", source)
        val errors = PsiTreeUtil.findChildrenOfType(file, PsiErrorElement::class.java)
        assertTrue(DebugUtil.psiToString(file, false), errors.isEmpty())

        val translations = PsiTreeUtil.findChildrenOfType(file, RenPyTranslateStatement::class.java).toList()
        assertEquals(4, translations.size)
        assertEquals("french", translations[0].translateLanguage?.text)
        assertEquals("start_01a2b3c4", translations[0].translateTarget?.text)
        assertEquals("french", translations[1].translateLanguage?.text)
        assertEquals("start_02d3e4f5", translations[1].translateTarget?.text)
        assertEquals("french", translations[2].translateLanguage?.text)
        assertEquals("strings", translations[2].translateTarget?.text)
        assertEquals("french", translations[3].translateLanguage?.text)
        assertEquals("style default", translations[3].translateTarget?.text)
    }
}
