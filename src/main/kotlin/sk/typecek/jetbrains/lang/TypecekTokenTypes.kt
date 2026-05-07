package sk.typecek.jetbrains.lang

import com.intellij.psi.tree.IElementType
import sk.typecek.jetbrains.TypecekLanguage

open class TypecekTokenType(debugName: String) : IElementType(debugName, TypecekLanguage)

object TypecekTokenTypes {
    val TEXT = TypecekTokenType("TEXT")
    val KEYWORD = TypecekTokenType("KEYWORD")
    val COMMENT = TypecekTokenType("COMMENT")
    val HTML_TAG = TypecekTokenType("HTML_TAG")
    val HTML_ATTRIBUTE = TypecekTokenType("HTML_ATTRIBUTE")
    val TAG_OPEN = TypecekTokenType("TAG_OPEN")
    val TAG_CLOSE = TypecekTokenType("TAG_CLOSE")
    val TAG_OPEN_RAW = TypecekTokenType("TAG_OPEN_RAW")
    val TAG_CLOSE_RAW = TypecekTokenType("TAG_CLOSE_RAW")
    val TAG_HASH = TypecekTokenType("TAG_HASH")
    val TAG_SLASH = TypecekTokenType("TAG_SLASH")
    val TAG_GT = TypecekTokenType("TAG_GT")
    val TAG_BANG = TypecekTokenType("TAG_BANG")
    val TAG_AT = TypecekTokenType("TAG_AT")
    val DIRECTIVE = TypecekTokenType("DIRECTIVE")
    val PROPERTY = TypecekTokenType("PROPERTY")
    val DOT = TypecekTokenType("DOT")
    val IDENTIFIER = TypecekTokenType("IDENTIFIER")
    val STRING = TypecekTokenType("STRING")
    val NUMBER = TypecekTokenType("NUMBER")
    val OPERATOR = TypecekTokenType("OPERATOR")
    val WHITESPACE = TypecekTokenType("WHITESPACE")
    val BAD_CHARACTER = TypecekTokenType("BAD_CHARACTER")
}
