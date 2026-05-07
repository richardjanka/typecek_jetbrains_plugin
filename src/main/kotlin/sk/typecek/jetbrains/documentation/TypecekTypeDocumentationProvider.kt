package sk.typecek.jetbrains.documentation

import com.intellij.lang.documentation.AbstractDocumentationProvider
import com.intellij.psi.PsiElement
import sk.typecek.jetbrains.lang.TypecekFile
import sk.typecek.jetbrains.reference.TypecekReferenceResolver

class TypecekTypeDocumentationProvider : AbstractDocumentationProvider() {
    override fun generateDoc(element: PsiElement, originalElement: PsiElement?): String? {
        val source = originalElement ?: element
        val file = source.containingFile as? TypecekFile

        val typeInfo = file?.let { TypecekReferenceResolver(it)?.typeInfoAt(source.textOffset) }
        if (typeInfo != null) {
            return "<pre>${escapeHtml(typeInfo)}</pre>"
        }

        return directiveDocAt(file, source.textOffset)
    }

    override fun getQuickNavigateInfo(element: PsiElement, originalElement: PsiElement?): String? {
        val source = originalElement ?: element
        val file = source.containingFile as? TypecekFile ?: return null
        return TypecekReferenceResolver(file)?.typeInfoAt(source.textOffset)
    }

    private fun directiveDocAt(file: TypecekFile?, offset: Int): String? {
        val text = file?.text ?: return null
        val open = text.lastIndexOf("{{", offset.coerceAtMost(text.length))
        if (open == -1) return null
        val close = text.indexOf("}}", open + 2)
        if (close == -1 || offset > close) return null

        val tag = text.substring(open + 2, close).trim()
        val keyword = directiveKeyword(tag) ?: return null
        val description = DIRECTIVE_DOCS[keyword] ?: return null
        return "<b>${escapeHtml(keyword)}</b><br/>${escapeHtml(description)}"
    }

    private fun directiveKeyword(tag: String): String? {
        if (tag.isEmpty()) return null
        return when {
            tag.startsWith("#") -> tag.substringBefore(' ').takeIf { it.length > 1 }
            tag.startsWith("/") -> tag.substringBefore(' ').takeIf { it.length > 1 }
            tag.startsWith(">") -> ">"
            tag.startsWith("!") -> "!"
            tag.startsWith("@") -> tag.substringBefore(' ').takeIf { it.length > 1 }
            else -> null
        }
    }

    private fun escapeHtml(value: String): String =
        value.replace("&", "&amp;")
            .replace("<", "&lt;")
            .replace(">", "&gt;")

    companion object {
        private val DIRECTIVE_DOCS = mapOf(
            "#import" to "Declares the TypeScript data type used to type-check this template. Must appear as the first line of the template file.",
            "#layout" to "Selects a layout template for the current template.",
            "/layout" to "Closes a #layout block.",
            "#if" to "Starts a conditional block. Typecek can narrow union types inside truthy branches.",
            "#else" to "Adds an alternate branch to a conditional block. Use \"#else if\" for additional conditions.",
            "/if" to "Closes an #if block.",
            "#for" to "Iterates over an array-like value and exposes the current item in the block.",
            "#empty" to "Renders if the surrounding #for or #with iterates zero items.",
            "/for" to "Closes a #for block.",
            "#with" to "Changes the current scope for the nested block.",
            "/with" to "Closes a #with block.",
            "#switch" to "Starts a switch block. Use #case and #default to define branches.",
            "#case" to "Defines a branch within a #switch block.",
            "#default" to "Defines the default branch within a #switch block.",
            "/switch" to "Closes a #switch block.",
            "#raw" to "Renders the contents without escaping or template processing.",
            "/raw" to "Closes a #raw block.",
            ">" to "Includes a partial template.",
            "!" to "Comment. Content is not rendered.",
            "@content" to "Insertion point for child template content within a #layout.",
            "@index" to "Current zero-based loop index inside #for.",
            "@first" to "True on the first iteration of #for.",
            "@last" to "True on the last iteration of #for.",
            "@length" to "Total number of items being iterated by #for."
        )
    }
}
