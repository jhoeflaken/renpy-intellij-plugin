package io.mayasoft.renpy.language

import com.intellij.lang.ASTNode
import com.intellij.lang.ParserDefinition
import com.intellij.openapi.project.Project
import com.intellij.psi.FileViewProvider
import com.intellij.psi.PsiElement
import com.intellij.psi.tree.IFileElementType
import com.intellij.psi.tree.TokenSet
import io.mayasoft.renpy.lexer.RenPyParserLexer
import io.mayasoft.renpy.lexer.RenPyTypes
import io.mayasoft.renpy.parser.RenPyParser
import io.mayasoft.renpy.psi.RenPyPsiTypes

private val FILE = IFileElementType(RenPyLanguage)

class RenPyParserDefinition : ParserDefinition {
    override fun createLexer(project: Project?) = RenPyParserLexer()
    override fun createParser(project: Project?) = RenPyParser()
    override fun getFileNodeType(): IFileElementType = FILE
    override fun getCommentTokens(): TokenSet = TokenSet.create(RenPyTypes.COMMENT)
    override fun getStringLiteralElements(): TokenSet = TokenSet.create(RenPyPsiTypes.STRING)
    override fun createElement(node: ASTNode): PsiElement = RenPyPsiTypes.Factory.createElement(node)
    override fun createFile(viewProvider: FileViewProvider) = RenPyFile(viewProvider)
}
