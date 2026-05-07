package sk.typecek.jetbrains.lang

import com.intellij.extapi.psi.ASTWrapperPsiElement
import com.intellij.lang.ASTNode
import com.intellij.lang.ParserDefinition
import com.intellij.lang.PsiParser
import com.intellij.lexer.Lexer
import com.intellij.openapi.project.Project
import com.intellij.psi.FileViewProvider
import com.intellij.psi.PsiElement
import com.intellij.psi.PsiFile
import com.intellij.psi.TokenType
import com.intellij.psi.tree.IFileElementType
import com.intellij.psi.tree.TokenSet
import sk.typecek.jetbrains.TypecekLanguage
import sk.typecek.jetbrains.psi.TypecekBlockStatement
import sk.typecek.jetbrains.psi.TypecekCloseBlockTag
import sk.typecek.jetbrains.psi.TypecekCommentTag
import sk.typecek.jetbrains.psi.TypecekExpressionPath
import sk.typecek.jetbrains.psi.TypecekHostText
import sk.typecek.jetbrains.psi.TypecekImportTag
import sk.typecek.jetbrains.psi.TypecekOpenBlockTag
import sk.typecek.jetbrains.psi.TypecekOutputTag
import sk.typecek.jetbrains.psi.TypecekPartialTag
import sk.typecek.jetbrains.psi.TypecekSpecialTag

class TypecekParserDefinition : ParserDefinition {
    override fun createLexer(project: Project?): Lexer = TypecekLexer()

    override fun createParser(project: Project?): PsiParser = TypecekParser()

    override fun getFileNodeType(): IFileElementType = FILE
    override fun getCommentTokens(): TokenSet = TokenSet.create(TypecekTokenTypes.COMMENT)
    override fun getStringLiteralElements(): TokenSet = TokenSet.create(TypecekTokenTypes.STRING)
    override fun createFile(viewProvider: FileViewProvider): PsiFile = TypecekFile(viewProvider)
    override fun getWhitespaceTokens(): TokenSet =
        TokenSet.create(TypecekTokenTypes.WHITESPACE, TokenType.WHITE_SPACE)

    override fun createElement(node: ASTNode): PsiElement = when (node.elementType) {
        TypecekElementTypes.OPEN_BLOCK_TAG -> TypecekOpenBlockTag(node)
        TypecekElementTypes.CLOSE_BLOCK_TAG -> TypecekCloseBlockTag(node)
        TypecekElementTypes.OUTPUT_TAG,
        TypecekElementTypes.RAW_OUTPUT_TAG -> TypecekOutputTag(node)
        TypecekElementTypes.PARTIAL_TAG -> TypecekPartialTag(node)
        TypecekElementTypes.COMMENT_TAG -> TypecekCommentTag(node)
        TypecekElementTypes.SPECIAL_TAG -> TypecekSpecialTag(node)
        TypecekElementTypes.IMPORT_TAG -> TypecekImportTag(node)
        TypecekElementTypes.BLOCK_STATEMENT -> TypecekBlockStatement(node)
        TypecekElementTypes.EXPRESSION_PATH -> TypecekExpressionPath(node)
        TypecekElementTypes.HOST_TEXT -> TypecekHostText(node)
        else -> ASTWrapperPsiElement(node)
    }

    companion object {
        val FILE = IFileElementType(TypecekLanguage)
    }
}
