package io.mayasoft.renpy.language

import com.intellij.lang.annotation.AnnotationHolder
import com.intellij.lang.annotation.Annotator
import com.intellij.lang.annotation.HighlightSeverity
import com.intellij.openapi.util.TextRange
import com.intellij.psi.PsiElement
import io.mayasoft.renpy.lexer.RenPyIndentationProcessor
import io.mayasoft.renpy.lexer.RenPyLogicalLineScanner

class RenPyAnnotator : Annotator {
    override fun annotate(element: PsiElement, holder: AnnotationHolder) {
        if (element !is RenPyFile) return
        val source = element.text
        val scan = RenPyLogicalLineScanner().scan(source)
        val indentation = RenPyIndentationProcessor().process(scan.logicalLines, source.length)

        fun report(offset: Int, message: String) {
            if (source.isEmpty()) return
            val start = offset.coerceIn(0, source.lastIndex)
            holder.newAnnotation(HighlightSeverity.ERROR, message)
                .range(TextRange(start, start + 1))
                .create()
        }

        scan.diagnostics.forEach { report(it.offset, it.message) }
        indentation.diagnostics.forEach { report(it.offset, it.message) }
    }
}
