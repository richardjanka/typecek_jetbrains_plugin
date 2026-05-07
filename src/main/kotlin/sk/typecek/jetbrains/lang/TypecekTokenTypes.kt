package sk.typecek.jetbrains.lang

import com.intellij.psi.tree.IElementType
import sk.typecek.jetbrains.TypecekLanguage

open class TypecekTokenType(debugName: String) : IElementType(debugName, TypecekLanguage)

object TypecekTokenTypes {
    val TEXT = TypecekTokenType("TEXT")
    val TAG_OPEN = TypecekTokenType("TAG_OPEN")
    val TAG_CLOSE = TypecekTokenType("TAG_CLOSE")
    val IDENTIFIER = TypecekTokenType("IDENTIFIER")
    val STRING = TypecekTokenType("STRING")
    val NUMBER = TypecekTokenType("NUMBER")
    val OPERATOR = TypecekTokenType("OPERATOR")
    val WHITESPACE = TypecekTokenType("WHITESPACE")
    val BAD_CHARACTER = TypecekTokenType("BAD_CHARACTER")
}
