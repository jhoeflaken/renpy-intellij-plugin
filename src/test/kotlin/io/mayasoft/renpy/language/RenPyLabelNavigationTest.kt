package io.mayasoft.renpy.language

import com.intellij.openapi.command.WriteCommandAction
import com.intellij.openapi.actionSystem.IdeActions
import com.intellij.openapi.fileEditor.FileEditorManager
import com.intellij.openapi.fileEditor.FileDocumentManager
import com.intellij.psi.PsiDocumentManager
import com.intellij.psi.PsiErrorElement
import com.intellij.psi.PsiPolyVariantReference
import com.intellij.psi.util.PsiTreeUtil
import com.intellij.psi.impl.DebugUtil
import com.intellij.psi.search.GlobalSearchScope
import com.intellij.testFramework.fixtures.BasePlatformTestCase
import com.intellij.util.indexing.FileBasedIndex
import io.mayasoft.renpy.lexer.RenPyLabelIndex
import io.mayasoft.renpy.psi.RenPyLabelDeclaration

class RenPyLabelNavigationTest : BasePlatformTestCase() {
    fun testGoToDeclarationAction() {
        myFixture.addFileToProject("chapter.rpy", "label destination:\n    return\n")
        myFixture.configureByText("script.rpy", "label start:\n    jump dest<caret>ination\n")
        myFixture.performEditorAction(IdeActions.ACTION_GOTO_DECLARATION)
        val selected = FileEditorManager.getInstance(project).selectedTextEditor
        assertNotNull(selected)
        assertEquals("label destination:\n    return\n", selected!!.document.text)
        assertEquals("label ".length, selected.caretModel.offset)
    }

    fun testGlobalAndQualifiedLocalTargetsAcrossFiles() {
        myFixture.addFileToProject("game/chapter.rpy", "label chapter(value=1):\n    return\nlabel .finish:\n    return\n")
        val file = myFixture.configureByText("script.rpy", "label start:\n    call chapter(2)\n    jump chapter.finish\n")
        for ((target, declaration) in listOf("chapter(2)" to "chapter", "chapter.finish" to ".finish")) {
            val reference = file.findReferenceAt(file.text.indexOf(target))!!
            val resolved = reference.resolve()
            assertInstanceOf(resolved, RenPyLabelDeclaration::class.java)
            assertEquals(declaration, resolved!!.text)
            assertEquals("chapter.rpy", resolved.containingFile.name)
        }
    }

    fun testLocalScopesRespectNestedBlocksAndNamedMenus() {
        val source = """
            label root:
                jump .end
                if flag:
                    label nested:
                        jump .end
                    label .end:
                        return
                call .end
                menu named:
                    "Go":
                        jump .end
                label .end:
                    return
            label .end:
                return
        """.trimIndent()
        val file = myFixture.configureByText("script.rpy", source)
        val targetOffsets = listOf(
            source.lastIndexOf("label .end:"),
            source.indexOf("label .end:"),
            source.lastIndexOf("label .end:"),
            source.indexOf("label .end:", source.indexOf("menu named:"))
        )
        val referenceOffsets = Regex("(jump|call) \\.end").findAll(source).map { it.range.first + it.value.indexOf('.') }.toList()
        assertSize(4, referenceOffsets)
        referenceOffsets.zip(targetOffsets).forEach { (offset, expected) ->
            val resolved = file.findReferenceAt(offset)!!.resolve()
            assertNotNull("No target at $offset", resolved)
            assertEquals(expected + "label ".length, resolved!!.textOffset)
        }
    }

    fun testDuplicateMissingAndDynamicTargets() {
        myFixture.addFileToProject("one.rpy", "label duplicate:\n    return\n")
        myFixture.addFileToProject("two.rpy", "label duplicate:\n    return\n")
        val source = "label start:\n    jump duplicate\n    call missing\n    jump expression target\n    call screen inventory\n"
        val file = myFixture.configureByText("script.rpy", source)
        val duplicate = file.findReferenceAt(source.indexOf("duplicate")) as PsiPolyVariantReference
        assertEquals(2, duplicate.multiResolve(false).size)
        assertNull(duplicate.resolve())
        assertNull(file.findReferenceAt(source.indexOf("missing"))!!.resolve())
        assertNull(file.findReferenceAt(source.indexOf("target")))
        val inventoryRef = file.findReferenceAt(source.indexOf("inventory"))
        assertNotNull(inventoryRef)
        assertNull(inventoryRef?.resolve())
    }

    fun testResolutionUpdatesAfterUnsavedEdit() {
        val target = myFixture.addFileToProject("target.rpy", "label old:\n    return\n")
        val targetDocument = PsiDocumentManager.getInstance(project).getDocument(target)!!
        val file = myFixture.configureByText("script.rpy", "label start:\n    jump old\n    jump new\n")
        fun resolve(name: String) = file.findReferenceAt(file.text.indexOf("jump $name") + 5)!!.resolve()
        assertEquals("old", resolve("old")!!.text)
        assertNull(resolve("new"))
        WriteCommandAction.runWriteCommandAction(project) {
            val offset = targetDocument.text.indexOf("old")
            targetDocument.replaceString(offset, offset + 3, "new")
            PsiDocumentManager.getInstance(project).commitDocument(targetDocument)
        }
        assertTrue(FileDocumentManager.getInstance().isDocumentUnsaved(targetDocument))
        assertNull(resolve("old"))
        assertEquals("new", resolve("new")!!.text)
    }

    fun testIndexSelectsDeclarationCandidates() {
        val target = myFixture.addFileToProject(
            "target.rpy",
            "label chapter:\n    call other from chapter.after\n    menu choices:\n        \"Yes\":\n            return\nlabel .éinde:\n    return\n"
        )
        val irrelevant = myFixture.addFileToProject(
            "irrelevant.rpy", "label unrelated:\n    \"label chapter choices einde\"\n    # from after\n    return\n"
        )
        val index = FileBasedIndex.getInstance()
        val scope = GlobalSearchScope.projectScope(project)
        for (key in listOf("chapter", "after", "choices", "éinde")) {
            val candidates = index.getContainingFiles(RenPyLabelIndex.NAME, key, scope)
            assertTrue("$key: $candidates", candidates.contains(target.virtualFile))
            assertFalse("$key: $candidates", candidates.contains(irrelevant.virtualFile))
        }
        val file = myFixture.configureByText(
            "script.rpy",
            "label start:\n    jump chapter.éinde\n    jump chapter.after\n    call choices\n"
        )
        for (name in listOf("chapter.éinde", "chapter.after", "choices")) {
            assertNotNull(name, file.findReferenceAt(file.text.indexOf(name))!!.resolve())
        }
    }

    fun testIndexUpdatesAfterRenameAndDeletion() {
        val target = myFixture.addFileToProject("target.rpy", "label destination:\n    return\n").virtualFile
        val folder = myFixture.addFileToProject("chapter/other.txt", "").virtualFile.parent
        val file = myFixture.configureByText("script.rpy", "label start:\n    jump destination\n")
        fun resolve() = file.findReferenceAt(file.text.indexOf("destination"))!!.resolve()
        assertNotNull(resolve())
        WriteCommandAction.runWriteCommandAction(project) { target.move(this, folder) }
        assertEquals("chapter", resolve()!!.containingFile.virtualFile.parent.name)
        WriteCommandAction.runWriteCommandAction(project) { target.rename(this, "renamed.rpy") }
        assertEquals("renamed.rpy", resolve()!!.containingFile.name)
        WriteCommandAction.runWriteCommandAction(project) { target.rename(this, "renamed.txt") }
        assertNull(resolve())
        WriteCommandAction.runWriteCommandAction(project) { target.rename(this, "renamed.rpy") }
        assertNotNull(resolve())
        WriteCommandAction.runWriteCommandAction(project) { target.delete(this) }
        assertNull(resolve())
    }

    fun testIndexFindsKeywordNamedAndLocalDeclarations() {
        myFixture.addFileToProject(
            "labels.rpy",
            "label root:\nlabel .menu:\n    return\nmenu from:\n    \"Continue\":\n        return\n"
        )
        val source = "label start:\n    jump root.menu\n    call from\n"
        val file = myFixture.configureByText("script.rpy", source)
        assertEquals(".menu", file.findReferenceAt(source.indexOf("root.menu"))!!.resolve()!!.text)
        assertEquals("from", file.findReferenceAt(source.lastIndexOf("from"))!!.resolve()!!.text)
    }

    fun testInitAsLabelNameAndLabelsOutsideInitPython() {
        myFixture.addFileToProject("labels.rpy", "init python:\n    label fake:\n        return\nlabel init:\n    return\n")
        val source = "label start:\n    jump init\n    jump fake\n"
        val file = myFixture.configureByText("script.rpy", source)
        assertEquals("init", file.findReferenceAt(source.indexOf("jump init") + 5)!!.resolve()!!.text)
        assertNull(file.findReferenceAt(source.indexOf("jump fake") + 5)!!.resolve())
    }

    fun testElifLabelNameAndLabelsInsideElif() {
        myFixture.addFileToProject("labels.rpy", "label elif:\n    return\n")
        val source = "label start:\n    if condition:\n        return\n    elif other:\n        label nested:\n            return\n    jump nested\n    jump elif\n"
        val file = myFixture.configureByText("script.rpy", source)
        assertEquals("nested", file.findReferenceAt(source.indexOf("jump nested") + 5)!!.resolve()!!.text)
        assertEquals("elif", file.findReferenceAt(source.indexOf("jump elif") + 5)!!.resolve()!!.text)
    }

    fun testWhileLabelNameAndLabelsInsideWhile() {
        myFixture.addFileToProject("labels.rpy", "label while:\n    return\n")
        val source = "label start:\n    while ready:\n        label nested:\n            jump .next\n        label .next:\n            return\n    jump nested.next\n    jump while\n"
        val file = myFixture.configureByText("script.rpy", source)
        assertEquals(".next", file.findReferenceAt(source.indexOf("jump .next") + 5)!!.resolve()!!.text)
        assertEquals(".next", file.findReferenceAt(source.indexOf("nested.next"))!!.resolve()!!.text)
        assertEquals("while", file.findReferenceAt(source.indexOf("jump while") + 5)!!.resolve()!!.text)
    }

    fun testLocalTargetWithoutGlobalAndUnknownBlocksDoNotResolve() {
        val source = """
            jump .orphan
            python:
                label hidden:
                    return
            label known.part:
                jump .next
            label .next:
                return
            jump hidden
        """.trimIndent()
        val file = myFixture.configureByText("script.rpy", source)
        assertNull(file.findReferenceAt(source.indexOf(".orphan"))!!.resolve())
        assertNull(file.findReferenceAt(source.lastIndexOf("hidden"))!!.resolve())
        assertEquals(".next", file.findReferenceAt(source.indexOf("jump .next") + 5)!!.resolve()!!.text)
    }

    fun testFromClauseDeclaresLabelWithoutChangingLocalScope() {
        val source = """
            label start:
                call elsewhere from other.after
                jump other.after
                call expression target pass (1) from .dynamic_return
                jump .dynamic_return
            label .own:
                jump .own
        """.trimIndent()
        val file = myFixture.configureByText("script.rpy", source)
        assertEmpty(PsiTreeUtil.findChildrenOfType(file, PsiErrorElement::class.java))
        val fullName = file.findReferenceAt(source.indexOf("jump other.after") + 5)!!.resolve()
        assertEquals("other.after", fullName!!.text)
        val local = file.findReferenceAt(source.indexOf("jump .dynamic_return") + 5)!!.resolve()
        assertEquals(".dynamic_return", local!!.text)
        val own = file.findReferenceAt(source.indexOf("jump .own") + 5)!!.resolve()
        assertEquals(".own", own!!.text)
    }

    fun testLabelsInsideSupportedGenericScriptBlocks() {
        val source = """
            init -1:
                label initial:
                    return
            label start:
                while ready:
                    label inner:
                        jump .next
                    label .next:
                        return
                jump initial
                jump inner.next
        """.trimIndent()
        val file = myFixture.configureByText("script.rpy", source)
        assertEquals("initial", file.findReferenceAt(source.lastIndexOf("initial"))!!.resolve()!!.text)
        assertEquals(".next", file.findReferenceAt(source.indexOf("jump .next") + 5)!!.resolve()!!.text)
        assertEquals(".next", file.findReferenceAt(source.indexOf("inner.next"))!!.resolve()!!.text)
    }

    fun testIncompleteLabelIsNotANavigationTarget() {
        val source = "label unfinished\nlabel start:\n    jump unfinished\n"
        val file = myFixture.configureByText("script.rpy", source)
        val reference = file.findReferenceAt(source.lastIndexOf("unfinished"))
        assertNotNull(DebugUtil.psiToString(file, false), reference)
        assertNull(reference!!.resolve())
    }
}
