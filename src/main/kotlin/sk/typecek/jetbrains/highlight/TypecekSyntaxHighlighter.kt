package sk.typecek.jetbrains.highlight

import com.intellij.lexer.Lexer
import com.intellij.openapi.editor.DefaultLanguageHighlighterColors
import com.intellij.openapi.editor.HighlighterColors
import com.intellij.openapi.editor.colors.TextAttributesKey
import com.intellij.openapi.fileTypes.SyntaxHighlighter
import com.intellij.psi.TokenType
import com.intellij.psi.tree.IElementType
import sk.typecek.jetbrains.lang.TypecekLexer
import sk.typecek.jetbrains.lang.TypecekTokenTypes

class TypecekSyntaxHighlighter : SyntaxHighlighter {
    override fun getHighlightingLexer(): Lexer = TypecekLexer()

    override fun getTokenHighlights(tokenType: IElementType): Array<TextAttributesKey> =
        when (tokenType) {
            TypecekTokenTypes.TAG_OPEN,
            TypecekTokenTypes.TAG_CLOSE -> DELIMITER_KEYS
            TypecekTokenTypes.KEYWORD -> KEYWORD_KEYS
            TypecekTokenTypes.COMMENT -> COMMENT_KEYS
            TypecekTokenTypes.HTML_TAG -> HTML_TAG_KEYS
            TypecekTokenTypes.HTML_ATTRIBUTE -> HTML_ATTRIBUTE_KEYS
            TypecekTokenTypes.IDENTIFIER -> IDENTIFIER_KEYS
            TypecekTokenTypes.STRING -> STRING_KEYS
            TypecekTokenTypes.NUMBER -> NUMBER_KEYS
            TypecekTokenTypes.OPERATOR -> OPERATOR_KEYS
            TokenType.BAD_CHARACTER,
            TypecekTokenTypes.BAD_CHARACTER -> BAD_CHARACTER_KEYS
            else -> EMPTY_KEYS
        }

    companion object {
        val DELIMITER = TextAttributesKey.createTextAttributesKey(
            "TYPECEK_DELIMITER",
            DefaultLanguageHighlighterColors.BRACES
        )
        val IDENTIFIER = TextAttributesKey.createTextAttributesKey(
            "TYPECEK_IDENTIFIER",
            DefaultLanguageHighlighterColors.IDENTIFIER
        )
        val KEYWORD = TextAttributesKey.createTextAttributesKey(
            "TYPECEK_KEYWORD",
            DefaultLanguageHighlighterColors.KEYWORD
        )
        val COMMENT = TextAttributesKey.createTextAttributesKey(
            "TYPECEK_COMMENT",
            DefaultLanguageHighlighterColors.LINE_COMMENT
        )
        val HTML_TAG = TextAttributesKey.createTextAttributesKey(
            "TYPECEK_HTML_TAG",
            DefaultLanguageHighlighterColors.MARKUP_TAG
        )
        val HTML_ATTRIBUTE = TextAttributesKey.createTextAttributesKey(
            "TYPECEK_HTML_ATTRIBUTE",
            DefaultLanguageHighlighterColors.MARKUP_ATTRIBUTE
        )
        val STRING = TextAttributesKey.createTextAttributesKey(
            "TYPECEK_STRING",
            DefaultLanguageHighlighterColors.STRING
        )
        val NUMBER = TextAttributesKey.createTextAttributesKey(
            "TYPECEK_NUMBER",
            DefaultLanguageHighlighterColors.NUMBER
        )
        val OPERATOR = TextAttributesKey.createTextAttributesKey(
            "TYPECEK_OPERATOR",
            DefaultLanguageHighlighterColors.OPERATION_SIGN
        )
        val BAD_CHARACTER = TextAttributesKey.createTextAttributesKey(
            "TYPECEK_BAD_CHARACTER",
            HighlighterColors.BAD_CHARACTER
        )

        private val DELIMITER_KEYS = arrayOf(DELIMITER)
        private val IDENTIFIER_KEYS = arrayOf(IDENTIFIER)
        private val KEYWORD_KEYS = arrayOf(KEYWORD)
        private val COMMENT_KEYS = arrayOf(COMMENT)
        private val HTML_TAG_KEYS = arrayOf(HTML_TAG)
        private val HTML_ATTRIBUTE_KEYS = arrayOf(HTML_ATTRIBUTE)
        private val STRING_KEYS = arrayOf(STRING)
        private val NUMBER_KEYS = arrayOf(NUMBER)
        private val OPERATOR_KEYS = arrayOf(OPERATOR)
        private val BAD_CHARACTER_KEYS = arrayOf(BAD_CHARACTER)
        private val EMPTY_KEYS = emptyArray<TextAttributesKey>()
    }
}
