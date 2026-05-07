package sk.typecek.jetbrains.documentation

import com.intellij.lang.documentation.AbstractDocumentationProvider
import com.intellij.psi.PsiElement
import sk.typecek.jetbrains.lang.TypecekFile
import sk.typecek.jetbrains.reference.TypecekReferenceResolver

class TypecekTypeDocumentationProvider : AbstractDocumentationProvider() {
    override fun generateDoc(element: PsiElement, originalElement: PsiElement?): String? {
        val source = originalElement ?: element
        val file = source.containingFile as? TypecekFile ?: return null
        val info = TypecekReferenceResolver(file)?.typeInfoAt(source.textOffset) ?: return null
        return "<pre>${escapeHtml(info)}</pre>"
    }

    override fun getQuickNavigateInfo(element: PsiElement, originalElement: PsiElement?): String? {
        val source = originalElement ?: element
        val file = source.containingFile as? TypecekFile ?: return null
        return TypecekReferenceResolver(file)?.typeInfoAt(source.textOffset)
    }

    private fun escapeHtml(value: String): String =
        value.replace("&", "&amp;")
            .replace("<", "&lt;")
            .replace(">", "&gt;")
}
