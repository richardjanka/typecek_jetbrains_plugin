package sk.typecek.jetbrains.highlight

import com.intellij.lexer.Lexer
import com.intellij.openapi.editor.DefaultLanguageHighlighterColors
import com.intellij.openapi.editor.HighlighterColors
import com.intellij.openapi.editor.colors.TextAttributesKey
import com.intellij.openapi.editor.markup.TextAttributes
import com.intellij.openapi.fileTypes.SyntaxHighlighter
import com.intellij.psi.TokenType
import com.intellij.psi.tree.IElementType
import java.awt.Color
import java.awt.Font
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
            color(0x89, 0xDD, 0xFF)
        )
        val IDENTIFIER = TextAttributesKey.createTextAttributesKey(
            "TYPECEK_IDENTIFIER",
            color(0xEE, 0xFF, 0xFF)
        )
        val KEYWORD = TextAttributesKey.createTextAttributesKey(
            "TYPECEK_KEYWORD",
            color(0xC7, 0x92, 0xEA, Font.BOLD)
        )
        val TEMPLATE_DIRECTIVE = TextAttributesKey.createTextAttributesKey(
            "TYPECEK_TEMPLATE_DIRECTIVE",
            color(0xC7, 0x92, 0xEA, Font.BOLD)
        )
        val PROPERTY = TextAttributesKey.createTextAttributesKey(
            "TYPECEK_PROPERTY",
            color(0xFF, 0xCB, 0x6B)
        )
        val COMMENT = TextAttributesKey.createTextAttributesKey(
            "TYPECEK_COMMENT",
            color(0x54, 0x6E, 0x7A, Font.ITALIC)
        )
        val HTML_TAG = TextAttributesKey.createTextAttributesKey(
            "TYPECEK_HTML_TAG",
            color(0xF0, 0x71, 0x78)
        )
        val HTML_ATTRIBUTE = TextAttributesKey.createTextAttributesKey(
            "TYPECEK_HTML_ATTRIBUTE",
            color(0xFF, 0xCB, 0x6B)
        )
        val STRING = TextAttributesKey.createTextAttributesKey(
            "TYPECEK_STRING",
            color(0xC3, 0xE8, 0x8D)
        )
        val NUMBER = TextAttributesKey.createTextAttributesKey(
            "TYPECEK_NUMBER",
            color(0xF7, 0x8C, 0x6C)
        )
        val OPERATOR = TextAttributesKey.createTextAttributesKey(
            "TYPECEK_OPERATOR",
            color(0x89, 0xDD, 0xFF)
        )
        val DOT = TextAttributesKey.createTextAttributesKey(
            "TYPECEK_DOT",
            color(0x89, 0xDD, 0xFF)
        )
        val BAD_CHARACTER = TextAttributesKey.createTextAttributesKey(
            "TYPECEK_BAD_CHARACTER",
            HighlighterColors.BAD_CHARACTER
        )
        val STYLE_KEYWORD = TextAttributesKey.createTextAttributesKey(
            "TYPECEK_STYLE_KEYWORD",
            color(0xC7, 0x92, 0xEA)
        )
        val STYLE_PROPERTY = TextAttributesKey.createTextAttributesKey(
            "TYPECEK_STYLE_PROPERTY",
            color(0xB2, 0xCC, 0xFF)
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

        private fun color(red: Int, green: Int, blue: Int, fontType: Int = Font.PLAIN): TextAttributes =
            TextAttributes(Color(red, green, blue), null, null, null, fontType)
    }
}
