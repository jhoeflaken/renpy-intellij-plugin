package io.mayasoft.renpy.language

import com.intellij.codeInsight.editorActions.enter.EnterHandlerDelegate
import com.intellij.codeInsight.editorActions.enter.EnterHandlerDelegateAdapter
import com.intellij.openapi.actionSystem.DataContext
import com.intellij.openapi.editor.Editor
import com.intellij.openapi.editor.actionSystem.EditorActionHandler
import com.intellij.openapi.util.Ref
import com.intellij.psi.PsiFile

class RenPyEnterHandler : EnterHandlerDelegateAdapter() {

    override fun preprocessEnter(
        file: PsiFile,
        editor: Editor,
        caretOffset: Ref<Int>,
        caretAdvance: Ref<Int>,
        dataContext: DataContext,
        originalHandler: EditorActionHandler?
    ): EnterHandlerDelegate.Result {
        if (file !is RenPyFile) return EnterHandlerDelegate.Result.Continue
        return EnterHandlerDelegate.Result.Continue
    }

    override fun postProcessEnter(file: PsiFile, editor: Editor, dataContext: DataContext): EnterHandlerDelegate.Result {
        if (file !is RenPyFile) return EnterHandlerDelegate.Result.Continue

        val document = editor.document
        val caretOffset = editor.caretModel.offset
        val lineNumber = document.getLineNumber(caretOffset)
        if (lineNumber <= 0) return EnterHandlerDelegate.Result.Continue

        val prevLineNumber = lineNumber - 1
        val prevLineStart = document.getLineStartOffset(prevLineNumber)
        val prevLineEnd = document.getLineEndOffset(prevLineNumber)
        val prevLineText = document.text.substring(prevLineStart, prevLineEnd)
        val trimmedPrev = prevLineText.trimEnd()

        val currentLineStart = document.getLineStartOffset(lineNumber)
        val currentLineEnd = document.getLineEndOffset(lineNumber)
        val currentLineText = document.text.substring(currentLineStart, currentLineEnd)

        val prevIndent = prevLineText.takeWhile { it == ' ' || it == '\t' }
        val targetIndent = if (trimmedPrev.endsWith(":") && !trimmedPrev.startsWith("#")) {
            prevIndent + "    "
        } else {
            prevIndent
        }

        if (currentLineText.isEmpty() || currentLineText.all { it == ' ' || it == '\t' }) {
            document.replaceString(currentLineStart, currentLineEnd, targetIndent)
            editor.caretModel.moveToOffset(currentLineStart + targetIndent.length)
            return EnterHandlerDelegate.Result.Stop
        }

        return EnterHandlerDelegate.Result.Continue
    }
}
