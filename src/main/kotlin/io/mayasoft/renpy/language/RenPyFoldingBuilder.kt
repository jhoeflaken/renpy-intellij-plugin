package io.mayasoft.renpy.language

import com.intellij.lang.ASTNode
import com.intellij.lang.folding.FoldingBuilderEx
import com.intellij.lang.folding.FoldingDescriptor
import com.intellij.openapi.editor.Document
import com.intellij.openapi.project.DumbAware
import com.intellij.openapi.util.TextRange
import com.intellij.psi.PsiComment
import com.intellij.psi.PsiElement
import com.intellij.psi.util.PsiTreeUtil
import io.mayasoft.renpy.lexer.RenPyTypes
import io.mayasoft.renpy.psi.RenPyElifStatement
import io.mayasoft.renpy.psi.RenPyIfStatement
import io.mayasoft.renpy.psi.RenPyImageStatement
import io.mayasoft.renpy.psi.RenPyLabelStatement
import io.mayasoft.renpy.psi.RenPyMenuChoice
import io.mayasoft.renpy.psi.RenPyMenuStatement
import io.mayasoft.renpy.psi.RenPyOtherStatement
import io.mayasoft.renpy.psi.RenPyPythonStatement
import io.mayasoft.renpy.psi.RenPySceneStatement
import io.mayasoft.renpy.psi.RenPyScreenStatement
import io.mayasoft.renpy.psi.RenPyShowStatement
import io.mayasoft.renpy.psi.RenPyTransformStatement
import io.mayasoft.renpy.psi.RenPyTranslateStatement
import io.mayasoft.renpy.psi.RenPyWhileStatement

class RenPyFoldingBuilder : FoldingBuilderEx(), DumbAware {

    override fun buildFoldRegions(root: PsiElement, document: Document, quick: Boolean): Array<FoldingDescriptor> {
        val descriptors = mutableListOf<FoldingDescriptor>()

        // 1. Fold block statements: labels, menus, python blocks, conditionals, display blocks, screens, transforms, translations, etc.
        val blockStatements = PsiTreeUtil.findChildrenOfAnyType(
            root,
            RenPyLabelStatement::class.java,
            RenPyMenuStatement::class.java,
            RenPyMenuChoice::class.java,
            RenPyPythonStatement::class.java,
            RenPyIfStatement::class.java,
            RenPyElifStatement::class.java,
            RenPyWhileStatement::class.java,
            RenPyImageStatement::class.java,
            RenPySceneStatement::class.java,
            RenPyShowStatement::class.java,
            RenPyScreenStatement::class.java,
            RenPyTransformStatement::class.java,
            RenPyTranslateStatement::class.java,
            RenPyOtherStatement::class.java
        )

        for (statement in blockStatements) {
            val textRange = statement.textRange
            val startLine = document.getLineNumber(textRange.startOffset)
            val contentEnd = (textRange.endOffset - 1).coerceAtLeast(textRange.startOffset)
            val endLine = document.getLineNumber(contentEnd)
            if (endLine > startLine) {
                val colon = statement.node.findChildByType(RenPyTypes.COLON)
                val foldStart = if (colon != null) {
                    colon.textRange.endOffset
                } else {
                    document.getLineEndOffset(startLine)
                }

                val foldEnd = textRange.endOffset
                if (foldEnd > foldStart) {
                    descriptors += FoldingDescriptor(statement.node, TextRange(foldStart, foldEnd))
                }
            }
        }

        // 2. Fold consecutive comment lines
        collectCommentRegions(root, document, descriptors)

        return descriptors.toTypedArray()
    }

    private fun collectCommentRegions(
        root: PsiElement,
        document: Document,
        descriptors: MutableList<FoldingDescriptor>
    ) {
        val comments = PsiTreeUtil.findChildrenOfType(root, PsiComment::class.java).toList()
        var i = 0
        while (i < comments.size) {
            val startComment = comments[i]
            var endComment = startComment
            var j = i + 1

            while (j < comments.size) {
                val nextComment = comments[j]
                val prevEndLine = document.getLineNumber(endComment.textRange.endOffset)
                val nextStartLine = document.getLineNumber(nextComment.textRange.startOffset)
                if (nextStartLine == prevEndLine + 1) {
                    endComment = nextComment
                    j++
                } else {
                    break
                }
            }

            if (endComment != startComment) {
                val range = TextRange(startComment.textRange.startOffset, endComment.textRange.endOffset)
                descriptors += FoldingDescriptor(startComment.node, range)
            }
            i = j
        }
    }

    override fun getPlaceholderText(node: ASTNode): String {
        val psi = node.psi
        return if (psi is PsiComment) {
            "# ..."
        } else {
            "..."
        }
    }

    override fun isCollapsedByDefault(node: ASTNode): Boolean = false
}
