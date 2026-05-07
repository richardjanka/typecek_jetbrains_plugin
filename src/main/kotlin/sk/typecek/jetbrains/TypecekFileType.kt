package sk.typecek.jetbrains

import com.intellij.openapi.fileTypes.LanguageFileType
import javax.swing.Icon

class TypecekFileType private constructor() : LanguageFileType(TypecekLanguage) {
    override fun getName(): String = "Typecek"
    override fun getDescription(): String = "Typecek typed template"
    override fun getDefaultExtension(): String = "tc"
    override fun getIcon(): Icon = TypecekIcons.FILE

    companion object {
        @JvmField
        val INSTANCE = TypecekFileType()
    }
}
