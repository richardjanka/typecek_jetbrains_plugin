package sk.typecek.jetbrains.lang

import com.intellij.extapi.psi.PsiFileBase
import com.intellij.psi.FileViewProvider
import sk.typecek.jetbrains.TypecekFileType
import sk.typecek.jetbrains.TypecekLanguage

class TypecekFile(viewProvider: FileViewProvider) : PsiFileBase(viewProvider, TypecekLanguage) {
    override fun getFileType() = TypecekFileType.INSTANCE
    override fun toString(): String = "Typecek File"
}
