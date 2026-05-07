package sk.typecek.jetbrains.documentation

import com.intellij.lang.documentation.AbstractDocumentationProvider
import com.intellij.psi.PsiElement

class TypecekDocumentationProvider : AbstractDocumentationProvider() {
    override fun generateDoc(element: PsiElement, originalElement: PsiElement?): String? {
        val token = originalElement?.text ?: element.text
        val doc = DOCS[token] ?: DOCS[token.trimStart('{', '#')]
        return doc?.let { "<b>$token</b><br/>$it" }
    }

    companion object {
        private val DOCS = mapOf(
            "#import" to "Declares the TypeScript data type used to type-check this template.",
            "import" to "Declares the TypeScript data type used to type-check this template.",
            "#layout" to "Selects a layout template for the current template.",
            "layout" to "Selects a layout template for the current template.",
            "#if" to "Starts a conditional block. Typecek can narrow union types inside truthy branches.",
            "if" to "Starts a conditional block. Typecek can narrow union types inside truthy branches.",
            "#each" to "Iterates over an array-like value and exposes the current item in the block.",
            "each" to "Iterates over an array-like value and exposes the current item in the block.",
            "#with" to "Changes the current scope for the nested block.",
            "with" to "Changes the current scope for the nested block.",
            "else" to "Adds an alternate branch to a conditional block.",
            ">" to "Includes a partial template."
        )
    }
}
