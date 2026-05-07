package sk.typecek.jetbrains.lang

import com.intellij.lang.ASTNode
import com.intellij.lang.ParserDefinition
import com.intellij.lang.PsiBuilder
import com.intellij.lang.PsiParser
import com.intellij.lexer.Lexer
import com.intellij.psi.FileViewProvider
import com.intellij.psi.PsiElement
import com.intellij.psi.PsiFile
import com.intellij.psi.TokenType
import com.intellij.psi.tree.IFileElementType
import com.intellij.psi.tree.TokenSet
import sk.typecek.jetbrains.TypecekLanguage

class TypecekParserDefinition : ParserDefinition {
    override fun createLexer(project: com.intellij.openapi.project.Project?): Lexer = TypecekLexer()

    override fun createParser(project: com.intellij.openapi.project.Project?): PsiParser =
        PsiParser { root, builder ->
            val marker = builder.mark()
            while (!builder.eof()) {
                builder.advanceLexer()
            }
            marker.done(root)
            builder.treeBuilt
        }

    override fun getFileNodeType(): IFileElementType = FILE
    override fun getCommentTokens(): TokenSet = TokenSet.EMPTY
    override fun getStringLiteralElements(): TokenSet = TokenSet.create(TypecekTokenTypes.STRING)
    override fun createElement(node: ASTNode): PsiElement = com.intellij.extapi.psi.ASTWrapperPsiElement(node)
    override fun createFile(viewProvider: FileViewProvider): PsiFile = TypecekFile(viewProvider)
    override fun getWhitespaceTokens(): TokenSet = TokenSet.create(TypecekTokenTypes.WHITESPACE, TokenType.WHITE_SPACE)

    companion object {
        val FILE = IFileElementType(TypecekLanguage)
    }
}
