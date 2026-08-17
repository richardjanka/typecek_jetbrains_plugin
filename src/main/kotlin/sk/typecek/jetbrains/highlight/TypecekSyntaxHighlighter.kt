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

class TypecekSyntaxHighlighter(private val hostHighlighter: SyntaxHighlighter? = null) : SyntaxHighlighter {
    override fun getHighlightingLexer(): Lexer =
        TypecekLayeredLexer(hostHighlighter?.highlightingLexer, TypecekLexer())

    override fun getTokenHighlights(tokenType: IElementType): Array<TextAttributesKey> =
        when (tokenType) {
            TypecekTokenTypes.TAG_OPEN,
            TypecekTokenTypes.TAG_CLOSE,
            TypecekTokenTypes.TAG_OPEN_RAW,
            TypecekTokenTypes.TAG_CLOSE_RAW -> TEMPLATE_DELIMITER_KEYS
            TypecekTokenTypes.DIRECTIVE,
            TypecekTokenTypes.TAG_HASH,
            TypecekTokenTypes.TAG_SLASH,
            TypecekTokenTypes.TAG_GT,
            TypecekTokenTypes.TAG_BANG,
            TypecekTokenTypes.TAG_AT -> TEMPLATE_DIRECTIVE_KEYS
            TypecekTokenTypes.KEYWORD -> KEYWORD_KEYS
            TypecekTokenTypes.COMMENT -> COMMENT_KEYS
            TypecekTokenTypes.HTML_TAG -> HTML_TAG_KEYS
            TypecekTokenTypes.HTML_ATTRIBUTE -> HTML_ATTRIBUTE_KEYS
            TypecekTokenTypes.PROPERTY -> PROPERTY_KEYS
            TypecekTokenTypes.DOT -> DOT_KEYS
            TypecekTokenTypes.IDENTIFIER -> IDENTIFIER_KEYS
            TypecekTokenTypes.STRING -> STRING_KEYS
            TypecekTokenTypes.NUMBER -> NUMBER_KEYS
            TypecekTokenTypes.OPERATOR -> OPERATOR_KEYS
            TokenType.BAD_CHARACTER,
            TypecekTokenTypes.BAD_CHARACTER -> BAD_CHARACTER_KEYS
            else -> hostHighlighter?.getTokenHighlights(tokenType) ?: EMPTY_KEYS
        }

    companion object {
        val DELIMITER = TextAttributesKey.createTextAttributesKey(
            "TYPECEK_DELIMITER",
            DefaultLanguageHighlighterColors.BRACES
        )
        val TEMPLATE_DELIMITER = TextAttributesKey.createTextAttributesKey(
            "TYPECEK_TEMPLATE_DELIMITER",
            DefaultLanguageHighlighterColors.MARKUP_TAG
        )
        val IDENTIFIER = TextAttributesKey.createTextAttributesKey(
            "TYPECEK_IDENTIFIER",
            DefaultLanguageHighlighterColors.IDENTIFIER
        )
        val KEYWORD = TextAttributesKey.createTextAttributesKey(
            "TYPECEK_KEYWORD",
            DefaultLanguageHighlighterColors.KEYWORD
        )
        val TEMPLATE_DIRECTIVE = TextAttributesKey.createTextAttributesKey(
            "TYPECEK_TEMPLATE_DIRECTIVE",
            DefaultLanguageHighlighterColors.KEYWORD
        )
        val PROPERTY = TextAttributesKey.createTextAttributesKey(
            "TYPECEK_PROPERTY",
            DefaultLanguageHighlighterColors.INSTANCE_FIELD
        )
        val COMMENT = TextAttributesKey.createTextAttributesKey(
            "TYPECEK_COMMENT",
            DefaultLanguageHighlighterColors.BLOCK_COMMENT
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
        val DOT = TextAttributesKey.createTextAttributesKey(
            "TYPECEK_DOT",
            DefaultLanguageHighlighterColors.DOT
        )
        val BAD_CHARACTER = TextAttributesKey.createTextAttributesKey(
            "TYPECEK_BAD_CHARACTER",
            HighlighterColors.BAD_CHARACTER
        )
        val STYLE_KEYWORD = TextAttributesKey.createTextAttributesKey(
            "TYPECEK_STYLE_KEYWORD",
            DefaultLanguageHighlighterColors.KEYWORD
        )
        val STYLE_PROPERTY = TextAttributesKey.createTextAttributesKey(
            "TYPECEK_STYLE_PROPERTY",
            DefaultLanguageHighlighterColors.INSTANCE_FIELD
        )

        private val TEMPLATE_DELIMITER_KEYS = arrayOf(TEMPLATE_DELIMITER)
        private val IDENTIFIER_KEYS = arrayOf(IDENTIFIER)
        private val KEYWORD_KEYS = arrayOf(KEYWORD)
        private val TEMPLATE_DIRECTIVE_KEYS = arrayOf(TEMPLATE_DIRECTIVE)
        private val PROPERTY_KEYS = arrayOf(PROPERTY)
        private val COMMENT_KEYS = arrayOf(COMMENT)
        private val HTML_TAG_KEYS = arrayOf(HTML_TAG)
        private val HTML_ATTRIBUTE_KEYS = arrayOf(HTML_ATTRIBUTE)
        private val STRING_KEYS = arrayOf(STRING)
        private val NUMBER_KEYS = arrayOf(NUMBER)
        private val OPERATOR_KEYS = arrayOf(OPERATOR)
        private val DOT_KEYS = arrayOf(DOT)
        private val BAD_CHARACTER_KEYS = arrayOf(BAD_CHARACTER)
        private val EMPTY_KEYS = emptyArray<TextAttributesKey>()
    }
}
