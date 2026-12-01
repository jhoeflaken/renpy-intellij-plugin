package io.mayasoft.renpy.proof

import com.intellij.lang.ASTNode
import com.intellij.lang.ParserDefinition
import com.intellij.lang.PsiBuilderFactory
import com.intellij.lang.PsiParser
import com.intellij.lexer.FlexAdapter
import com.intellij.lexer.Lexer
import com.intellij.openapi.project.Project
import com.intellij.psi.FileViewProvider
import com.intellij.psi.PsiElement
import com.intellij.psi.PsiFile
import com.intellij.psi.TokenType
import com.intellij.psi.tree.IFileElementType
import com.intellij.psi.tree.TokenSet
import com.intellij.testFramework.fixtures.BasePlatformTestCase
import io.mayasoft.renpy.language.RenPyLanguage
import io.mayasoft.renpy.proof.psi.ProofTypes

class GrammarProofTest : BasePlatformTestCase() {
    private val fileType = IFileElementType(RenPyLanguage)

    fun testFlexRestartAtEveryTokenBoundary() {
        val source = "label start:\r\n    if ready:\n        pass\nreturn"
        val lexer = FlexAdapter(ProofFlexLexer(null))
        lexer.start(source)
        val positions = mutableListOf<LexedToken>()
        while (lexer.tokenType != null) {
            positions += LexedToken(lexer.tokenStart, lexer.tokenEnd, lexer.state, lexer.tokenType!!)
            lexer.advance()
        }
        assertEquals(source.length, positions.last().end)
        for ((index, position) in positions.withIndex()) {
            lexer.start(source, position.start, source.length, position.state)
            val restarted = mutableListOf<LexedToken>()
            while (lexer.tokenType != null) {
                restarted += LexedToken(lexer.tokenStart, lexer.tokenEnd, lexer.state, lexer.tokenType!!)
                lexer.advance()
            }
            assertEquals(positions.drop(index), restarted)
        }
    }

    fun testNestedBlocksAndMultipleDedentsBeforeFollowingLabel() {
        assertParsed(
            "label start:\n    if ready:\n        if again:\n            pass\nlabel end:\n    return\n",
            2,
            2
        )
    }

    fun testNestedBlocksCloseAtEofWithAndWithoutNewline() {
        for (ending in listOf("", "\n")) {
            assertParsed("label start:\n    if ready:\n        pass$ending", 1, 1)
        }
    }

    private fun assertParsed(source: String, labels: Int, conditionals: Int) {
        val definition = object : ParserDefinition {
            override fun createLexer(project: Project?): Lexer = ProofParserLexer()
            override fun createParser(project: Project?): PsiParser = ProofParser()
            override fun getFileNodeType(): IFileElementType = fileType
            override fun getCommentTokens(): TokenSet = TokenSet.EMPTY
            override fun getStringLiteralElements(): TokenSet = TokenSet.EMPTY
            override fun createElement(node: ASTNode): PsiElement = error("Not used by the proof")
            override fun createFile(viewProvider: FileViewProvider): PsiFile = error("Not used by the proof")
        }
        val builder = PsiBuilderFactory.getInstance().createBuilder(definition, ProofParserLexer(), source)
        val tree = ProofParser().parse(fileType, builder)
        fun nodes(node: ASTNode): List<ASTNode> =
            listOf(node) + node.getChildren(null).flatMap(::nodes)
        val all = nodes(tree)
        assertEquals(source, tree.text)
        assertEquals(0, all.count { it.elementType == TokenType.ERROR_ELEMENT })
        assertEquals(labels, all.count { it.elementType == ProofTypes.LABEL_STATEMENT })
        assertEquals(conditionals, all.count { it.elementType == ProofTypes.IF_STATEMENT })
        assertEquals(labels, tree.getChildren(null).count { it.elementType == ProofTypes.LABEL_STATEMENT })
    }

    private data class LexedToken(val start: Int, val end: Int, val state: Int, val type: Any)
}
