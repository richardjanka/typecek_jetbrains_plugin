package sk.typecek.jetbrains.lang

import com.intellij.psi.tree.IElementType
import sk.typecek.jetbrains.TypecekLanguage

object TypecekElementTypes {
    val FILE = IElementType("TYPECEK_FILE", TypecekLanguage)
    val TEMPLATE = IElementType("TYPECEK_TEMPLATE", TypecekLanguage)
}
