package sk.typecek.jetbrains.lang

import com.intellij.psi.tree.IElementType
import sk.typecek.jetbrains.TypecekLanguage

class TypecekElementType(debugName: String) : IElementType(debugName, TypecekLanguage)

object TypecekElementTypes {
    val FILE = IElementType("TYPECEK_FILE", TypecekLanguage)

    val HOST_TEXT = TypecekElementType("HOST_TEXT")
    val EXPRESSION_PATH = TypecekElementType("EXPRESSION_PATH")

    val OPEN_BLOCK_TAG = TypecekElementType("OPEN_BLOCK_TAG")
    val CLOSE_BLOCK_TAG = TypecekElementType("CLOSE_BLOCK_TAG")
    val OUTPUT_TAG = TypecekElementType("OUTPUT_TAG")
    val RAW_OUTPUT_TAG = TypecekElementType("RAW_OUTPUT_TAG")
    val PARTIAL_TAG = TypecekElementType("PARTIAL_TAG")
    val COMMENT_TAG = TypecekElementType("COMMENT_TAG")
    val SPECIAL_TAG = TypecekElementType("SPECIAL_TAG")
    val IMPORT_TAG = TypecekElementType("IMPORT_TAG")

    val BLOCK_STATEMENT = TypecekElementType("BLOCK_STATEMENT")
}
