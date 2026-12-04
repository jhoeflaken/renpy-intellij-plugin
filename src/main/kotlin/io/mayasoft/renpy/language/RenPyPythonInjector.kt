package io.mayasoft.renpy.language

import com.intellij.lang.Language
import com.intellij.lang.injection.MultiHostInjector
import com.intellij.lang.injection.MultiHostRegistrar
import com.intellij.openapi.util.TextRange
import com.intellij.psi.PsiElement
import com.intellij.psi.impl.source.tree.injected.InjectionBackgroundSuppressor
import io.mayasoft.renpy.lexer.PhysicalLineReader
import io.mayasoft.renpy.lexer.RenPyLogicalLineScanner
import io.mayasoft.renpy.psi.RenPyIfCondition
import io.mayasoft.renpy.psi.RenPyCallExpression
import io.mayasoft.renpy.psi.RenPyJumpExpression
import io.mayasoft.renpy.psi.RenPyPythonLine
import io.mayasoft.renpy.psi.RenPyPythonStatement
import io.mayasoft.renpy.psi.RenPyPythonArgumentList
import io.mayasoft.renpy.psi.RenPyReturnValue
import io.mayasoft.renpy.psi.RenPyStoreValue

/**
 * Multi-host language injector embedding Python language support into Ren'Py AST nodes.
 *
 * Ren'Py scripts blend Ren'Py DSL syntax with embedded Python expressions and multi-line blocks:
 * 1. Single-line Python: `$ flag = True` ([RenPyPythonLine])
 * 2. Multi-line Python blocks: `python:` / `init python:` ([RenPyPythonStatement])
 * 3. Store expressions: `define x = 42`, `default hero = Character(...)` ([RenPyStoreValue])
 * 4. Control flow & call expressions: `if condition:`, `return expr`, `call expression expr`
 * 5. Python argument lists: `show expression (arg1, arg2)` ([RenPyPythonArgumentList])
 *
 * ### Indentation & Prefix Handling in Multi-line Python Blocks:
 * In Ren'Py, `python:` blocks are indented relative to the outer Ren'Py script. However, the embedded
 * Python parser expects top-level statements inside the injected file to start at column 0.
 * [pythonBlockRanges] calculates the common indentation level of the block body and maps each physical line
 * with leading block spaces stripped, while retaining continuation lines.
 *
 * ### Argument Lists:
 * For [RenPyPythonArgumentList], the arguments are wrapped with a synthetic `call(` prefix and `)` suffix
 * in [MultiHostRegistrar.addPlace], providing a valid Python call AST context for IDE syntax analysis.
 */
class RenPyPythonInjector : MultiHostInjector, InjectionBackgroundSuppressor {
    override fun elementsToInjectIn(): List<Class<out PsiElement>> =
        listOf(
            RenPyPythonLine::class.java,
            RenPyPythonStatement::class.java,
            RenPyIfCondition::class.java,
            RenPyReturnValue::class.java,
            RenPyJumpExpression::class.java,
            RenPyCallExpression::class.java,
            RenPyPythonArgumentList::class.java,
            RenPyStoreValue::class.java
        )

    override fun getLanguagesToInject(registrar: MultiHostRegistrar, context: PsiElement) {
        val host = context as? RenPyPythonHostMixin ?: return
        val python = Language.findLanguageByID("Python") ?: return
        val text = host.text
        val ranges = when (context) {
            is RenPyPythonLine -> {
                var start = 1
                while (start < text.length && (text[start] == ' ' || text[start] == '\t')) start++
                if (start < text.length) listOf(TextRange(start, text.length)) else emptyList()
            }
            is RenPyPythonStatement -> pythonBlockRanges(text)
            is RenPyPythonArgumentList -> argumentListRanges(text)
            is RenPyStoreValue -> listOf(TextRange(0, text.length))
            is RenPyIfCondition, is RenPyReturnValue, is RenPyJumpExpression, is RenPyCallExpression ->
                listOf(TextRange(0, text.length))
            else -> emptyList()
        }
        if (ranges.isEmpty()) return
        registrar.startInjecting(python, "py")
        ranges.forEach { range ->
            if (context is RenPyPythonArgumentList) {
                registrar.addPlace("call(", ")", host, range)
            } else {
                registrar.addPlace(null, null, host, range)
            }
        }
        registrar.doneInjecting()
    }

    private fun argumentListRanges(text: String): List<TextRange> =
        if (text.length >= 2 && text.first() == '(' && text.last() == ')') {
            listOf(TextRange(1, text.length - 1))
        } else {
            emptyList()
        }

    private fun pythonBlockRanges(text: String): List<TextRange> {
        val lines = RenPyLogicalLineScanner().scan(text).logicalLines
        val body = lines.filter { it.startLineNumber > 1 }
        val indent = body.firstOrNull()?.indent ?: return emptyList()
        val continuations = body.flatMap { (it.startLineNumber + 1)..it.endLineNumber }.toSet()
        return PhysicalLineReader.read(text).asSequence()
            .filter { it.lineNumber > 1 }
            .mapNotNull { line ->
                val spaces = if (line.lineNumber in continuations) 0 else line.content.takeWhile { it == ' ' }.length.coerceAtMost(indent)
                val start = line.startOffset + spaces
                if (start < line.endOffset) TextRange(start, line.endOffset) else null
            }
            .toList()
    }
}
