package io.mayasoft.renpy.lexer

import io.mayasoft.renpy.lexer.model.IndentationDiagnostic
import io.mayasoft.renpy.lexer.model.IndentationDiagnosticCode
import io.mayasoft.renpy.lexer.model.IndentationEvent
import io.mayasoft.renpy.lexer.model.IndentationResult
import io.mayasoft.renpy.lexer.model.IndentationTokenType
import io.mayasoft.renpy.lexer.model.LogicalLine

/**
 * Converts indentation information from logical lines into
 * structural INDENT, DEDENT and NEWLINE events.
 *
 * The processor does not inspect source characters or perform
 * lexical analysis. It relies entirely on the indentation
 * metadata calculated by [RenPyLogicalLineScanner].
 *
 * Indentation is managed using a stack of indentation levels.
 *
 * Example:
 *
 *     label start:      indentation = 0
 *         if condition: indentation = 4
 *             "Hello"   indentation = 8
 *         return        indentation = 4
 *
 * Produces:
 *
 *     INDENT(4)
 *     INDENT(8)
 *     DEDENT(4)
 *     DEDENT(0)          // EOF
 *
 * The parser can then use these events to identify blocks.
 *
 * This class is independent of IntelliJ and can be unit tested
 * without starting the IDE.
 */
class RenPyIndentationProcessor {

    /**
     * Process logical lines and generate indentation events.
     *
     * @param lines Logical statements produced by the logical scanner.
     * @param sourceLength Length of the original source document.
     * @return Indentation events and recoverable diagnostics.
     */
    fun process(
        lines: List<LogicalLine>,
        sourceLength: Int
    ): IndentationResult {

        val events = mutableListOf<IndentationEvent>()
        val diagnostics = mutableListOf<IndentationDiagnostic>()

        /*
         * Indentation stack.
         *
         * The first entry always represents the top-level indentation.
         * Ren'Py files normally start at indentation level zero.
         */
        val indentationStack = mutableListOf(0)

        if (lines.isNotEmpty() && lines.first().indent > 0) {
            val first = lines.first()
            diagnostics += IndentationDiagnostic(
                code = IndentationDiagnosticCode.UNEXPECTED_INDENTATION,
                message = "Unexpected indentation at start of file.",
                offset = first.startOffset,
                line = first.startLineNumber
            )
        }

        for (logicalLine in lines) {
            val currentIndent = logicalLine.indent

            /*
             * Case 1: Indentation increased.
             *
             * A new indentation level is introduced.
             * Push it onto the stack and generate INDENT.
             */
            if (currentIndent > indentationStack.last()) {
                indentationStack.add(currentIndent)

                events += IndentationEvent(
                    type = IndentationTokenType.INDENT,
                    offset = logicalLine.startOffset,
                    line = logicalLine.startLineNumber,
                    indentation = currentIndent
                )
            }

            /*
             * Case 2: Indentation decreased.
             *
             * Pop indentation levels until we reach the current
             * indentation or a lower indentation level.
             *
             * Each removed level generates one DEDENT event.
             */
            else if (currentIndent < indentationStack.last()) {
                while (
                    indentationStack.size > 1 &&
                    currentIndent < indentationStack.last()
                ) {
                    indentationStack.removeAt(indentationStack.lastIndex)

                    events += IndentationEvent(
                        type = IndentationTokenType.DEDENT,
                        offset = logicalLine.startOffset,
                        line = logicalLine.startLineNumber,
                        indentation = indentationStack.last()
                    )
                }

                /*
                 * Case 2a: Inconsistent indentation.
                 *
                 * The current indentation does not match an
                 * indentation level already present on the stack.
                 *
                 * Example:
                 *
                 *     indentation levels: 0, 4, 8
                 *     current indentation: 6
                 *
                 * We have popped 8, but 6 does not match 4.
                 *
                 * Report the problem and recover by introducing
                 * 6 as a new indentation level.
                 *
                 * This allows parsing to continue while the user
                 * is editing an incomplete or malformed script.
                 */
                if (currentIndent != indentationStack.last()) {

                    diagnostics += IndentationDiagnostic(
                        code = IndentationDiagnosticCode.INCONSISTENT_INDENTATION,
                        message = "Unindent does not match any outer indentation level.",
                        offset = logicalLine.startOffset,
                        line = logicalLine.startLineNumber
                    )

                    indentationStack.add(currentIndent)

                    events += IndentationEvent(
                        type = IndentationTokenType.INDENT,
                        offset = logicalLine.startOffset,
                        line = logicalLine.startLineNumber,
                        indentation = currentIndent
                    )
                }
            }

            /*
             * Every completed logical line produces NEWLINE.
             *
             * Physical line breaks inside multiline expressions
             * have already been handled by LogicalLineScanner.
             */
            events += IndentationEvent(
                type = IndentationTokenType.NEWLINE,
                offset = logicalLine.endOffset,
                line = logicalLine.endLineNumber,
                indentation = currentIndent
            )
        }

        /*
         * End-of-file handling.
         *
         * Any remaining indentation levels must be closed.
         * Generate one DEDENT for each remaining level.
         *
         * This ensures that the parser receives properly closed
         * blocks, even when the file ends inside an indented block.
         */
        val eofLine = lines.lastOrNull()?.endLineNumber ?: 1

        while (indentationStack.size > 1) {
            indentationStack.removeAt(indentationStack.lastIndex)

            events += IndentationEvent(
                type = IndentationTokenType.DEDENT,
                offset = sourceLength,
                line = eofLine,
                indentation = indentationStack.last()
            )
        }

        return IndentationResult(
            events = events,
            diagnostics = diagnostics
        )
    }
}