package io.mayasoft.renpy.actions

import com.intellij.ide.fileTemplates.FileTemplateManager
import com.intellij.ide.fileTemplates.FileTemplateUtil
import com.intellij.openapi.actionSystem.ActionManager
import com.intellij.openapi.application.WriteAction
import com.intellij.psi.PsiDirectory
import com.intellij.psi.PsiManager
import com.intellij.testFramework.fixtures.BasePlatformTestCase
import io.mayasoft.renpy.language.RenPyFile
import java.util.Properties

class RenPyCreateFileActionTest : BasePlatformTestCase() {

    fun testActionIsRegisteredInActionManager() {
        val action = ActionManager.getInstance().getAction("RenPy.NewRenPyFile")
        assertNotNull("RenPy.NewRenPyFile action must be registered in plugin.xml", action)
        assertTrue(action is RenPyCreateFileAction)
    }

    fun testCreateScriptTemplate() {
        val templateManager = FileTemplateManager.getInstance(project)
        val template = templateManager.getInternalTemplate("RenPy Script")
        assertNotNull("Template 'RenPy Script' must exist", template)

        val properties = Properties().apply {
            setProperty("NAME", "chapter1")
        }
        val psiDir = PsiManager.getInstance(project).findDirectory(myFixture.tempDirFixture.findOrCreateDir("game"))!!
        val createdElement = WriteAction.compute<Any, Throwable> {
            FileTemplateUtil.createFromTemplate(template, "chapter1.rpy", properties, psiDir)
        }

        assertTrue("Created element should be a RenPyFile", createdElement is RenPyFile)
        val file = createdElement as RenPyFile
        assertTrue("Generated script should contain label chapter1", file.text.contains("label chapter1:"))
        assertTrue("Generated script should contain greeting", file.text.contains("\"Hello, world!\""))
    }

    fun testCreateScreenTemplate() {
        val templateManager = FileTemplateManager.getInstance(project)
        val template = templateManager.getInternalTemplate("RenPy Screen")
        assertNotNull("Template 'RenPy Screen' must exist", template)

        val properties = Properties().apply {
            setProperty("NAME", "inventory_screen")
        }
        val psiDir = PsiManager.getInstance(project).findDirectory(myFixture.tempDirFixture.findOrCreateDir("game"))!!
        val createdElement = WriteAction.compute<Any, Throwable> {
            FileTemplateUtil.createFromTemplate(template, "inventory_screen.rpy", properties, psiDir)
        }

        assertTrue(createdElement is RenPyFile)
        val file = createdElement as RenPyFile
        assertTrue(file.text.contains("screen inventory_screen():"))
        assertTrue(file.text.contains("textbutton _(\"Close\")"))
    }

    fun testCreateModuleTemplate() {
        val templateManager = FileTemplateManager.getInstance(project)
        val template = templateManager.getInternalTemplate("RenPy Module")
        assertNotNull("Template 'RenPy Module' must exist", template)

        val properties = Properties().apply {
            setProperty("NAME", "battle_module")
        }
        val psiDir = PsiManager.getInstance(project).findDirectory(myFixture.tempDirFixture.findOrCreateDir("game"))!!
        val createdElement = WriteAction.compute<Any, Throwable> {
            FileTemplateUtil.createFromTemplate(template, "battle_module.rpym", properties, psiDir)
        }

        assertTrue(createdElement is RenPyFile)
        val file = createdElement as RenPyFile
        assertTrue(file.text.contains("init python:"))
    }

    fun testCreateStoryOutlineTemplate() {
        val templateManager = FileTemplateManager.getInstance(project)
        val template = templateManager.getInternalTemplate("RenPy Story Outline")
        assertNotNull("Template 'RenPy Story Outline' must exist", template)

        val properties = Properties().apply {
            setProperty("NAME", "MainStory")
        }
        val psiDir = PsiManager.getInstance(project).findDirectory(myFixture.tempDirFixture.findOrCreateDir("docs"))!!
        val createdElement = WriteAction.compute<Any, Throwable> {
            FileTemplateUtil.createFromTemplate(template, "MainStory.md", properties, psiDir)
        }

        assertNotNull(createdElement)
        val fileText = (createdElement as com.intellij.psi.PsiFile).text
        assertTrue("Unexpected fileText: $fileText", fileText.contains("# Story Outline: MainStory"))
        assertTrue("Unexpected fileText: $fileText", fileText.contains("Acts & Branching"))
    }

    fun testCreateCharacterSheetTemplate() {
        val templateManager = FileTemplateManager.getInstance(project)
        val template = templateManager.getInternalTemplate("RenPy Character Sheet")
        assertNotNull("Template 'RenPy Character Sheet' must exist", template)

        val properties = Properties().apply {
            setProperty("NAME", "Eileen")
        }
        val psiDir = PsiManager.getInstance(project).findDirectory(myFixture.tempDirFixture.findOrCreateDir("docs"))!!
        val createdElement = WriteAction.compute<Any, Throwable> {
            FileTemplateUtil.createFromTemplate(template, "Eileen.md", properties, psiDir)
        }

        assertNotNull(createdElement)
        val fileText = (createdElement as com.intellij.psi.PsiFile).text
        assertTrue(fileText.contains("# Character Sheet: Eileen"))
        assertTrue(fileText.contains("define Eileen = Character(\"Eileen\""))
    }

    fun testCreatePythonScriptTemplate() {
        val templateManager = FileTemplateManager.getInstance(project)
        val template = templateManager.getInternalTemplate("RenPy Python Script")
        assertNotNull("Template 'RenPy Python Script' must exist", template)

        val properties = Properties().apply {
            setProperty("NAME", "custom_logic")
        }
        val psiDir = PsiManager.getInstance(project).findDirectory(myFixture.tempDirFixture.findOrCreateDir("game"))!!
        val createdElement = WriteAction.compute<Any, Throwable> {
            FileTemplateUtil.createFromTemplate(template, "custom_logic_ren.py", properties, psiDir)
        }

        assertNotNull(createdElement)
        val fileText = (createdElement as com.intellij.psi.PsiFile).text
        assertTrue(fileText.contains("Ren'Py Python module: custom_logic"))
    }
}
