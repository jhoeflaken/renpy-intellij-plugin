package io.mayasoft.renpy.language

import com.intellij.openapi.project.Project
import com.intellij.psi.PsiElement
import com.intellij.psi.PsiFileFactory
import com.intellij.psi.util.PsiTreeUtil
import io.mayasoft.renpy.psi.RenPyLabelDeclaration
import io.mayasoft.renpy.psi.RenPyLabelStatement

object RenPyElementFactory {
    fun createFile(project: Project, text: String): RenPyFile {
        return PsiFileFactory.getInstance(project).createFileFromText("temp.rpy", RenpyFileType, text) as RenPyFile
    }

//    fun createLabelDeclaration(project: Project, name: String): RenPyLabelDeclaration {
//        val file = createFile(project, "label $name:\n    pass\n")
//        val labelStmt = PsiTreeUtil.findChildOfType(file, RenPyLabelStatement::class.java)
//            ?: error("Failed to create label statement for $name")
//        return labelStmt.labelDeclaration ?: error("Failed to create label declaration for $name")
//    }

    fun createIdentifier(project: Project, name: String): PsiElement {
        val file = createFile(project, "label $name:\n    pass\n")
        val labelStmt = PsiTreeUtil.findChildOfType(file, RenPyLabelStatement::class.java)
        return labelStmt?.labelDeclaration?.firstChild ?: file.firstChild
    }

    fun createStringLiteral(project: Project, text: String): PsiElement {
        val file = createFile(project, "define temp = $text\n")
        return PsiTreeUtil.findChildOfType(file, io.mayasoft.renpy.psi.RenPyStoreValue::class.java)?.firstChild
            ?: file.findElementAt(file.text.indexOf(text))
            ?: file.firstChild
    }
}
