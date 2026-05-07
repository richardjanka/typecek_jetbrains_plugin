package sk.typecek.jetbrains.annotator

import com.intellij.lang.annotation.AnnotationHolder
import com.intellij.lang.annotation.Annotator
import com.intellij.lang.annotation.HighlightSeverity
import com.intellij.psi.PsiElement
import com.intellij.psi.util.PsiTreeUtil
import sk.typecek.jetbrains.lang.TypecekFile
import sk.typecek.jetbrains.psi.TypecekBlockStatement
import sk.typecek.jetbrains.psi.TypecekCloseBlockTag
import sk.typecek.jetbrains.psi.TypecekImportTag
import sk.typecek.jetbrains.psi.TypecekOpenBlockTag

class TypecekAnnotator : Annotator {
    override fun annotate(element: PsiElement, holder: AnnotationHolder) {
        when (element) {
            is TypecekFile -> annotateFile(element, holder)
            is TypecekOpenBlockTag -> annotateOpenTag(element, holder)
            is TypecekCloseBlockTag -> annotateCloseTag(element, holder)
            is TypecekBlockStatement -> annotateBlock(element, holder)
        }
    }

    private fun annotateFile(file: TypecekFile, holder: AnnotationHolder) {
        val layoutTags = PsiTreeUtil.findChildrenOfType(file, TypecekOpenBlockTag::class.java)
            .filter { it.directiveName == "layout" }
        if (layoutTags.size > 1) {
            layoutTags.drop(1).forEach { tag ->
                holder.newAnnotation(HighlightSeverity.WARNING, "Duplicate #layout declaration")
                    .range(tag.textRange)
                    .create()
            }
        }

        val imports = PsiTreeUtil.findChildrenOfType(file, TypecekImportTag::class.java)
        if (imports.size > 1) {
            imports.forEachIndexed { index, tag ->
                if (index == 0) return@forEachIndexed
                if (tag.typeName != null && imports.take(index).any { it.typeName == tag.typeName }) {
                    holder.newAnnotation(HighlightSeverity.WARNING, "Duplicate #import for type '${tag.typeName}'")
                        .range(tag.textRange)
                        .create()
                }
            }
        }
    }

    private fun annotateOpenTag(tag: TypecekOpenBlockTag, holder: AnnotationHolder) {
        if (tag.parent !is TypecekBlockStatement) {
            val name = tag.directiveName ?: "?"
            holder.newAnnotation(HighlightSeverity.ERROR, "Unmatched {{#$name}} (no closing {{/$name}})")
                .range(tag.textRange)
                .create()
            return
        }

        val name = tag.directiveName
        if (name != null && name !in KNOWN_BLOCK_DIRECTIVES) {
            holder.newAnnotation(HighlightSeverity.WEAK_WARNING, "Unknown directive #$name")
                .range(tag.textRange)
                .create()
        }
    }

    private fun annotateCloseTag(tag: TypecekCloseBlockTag, holder: AnnotationHolder) {
        if (tag.parent !is TypecekBlockStatement) {
            val name = tag.directiveName ?: "?"
            holder.newAnnotation(HighlightSeverity.ERROR, "Unmatched {{/$name}} (no matching {{#$name}})")
                .range(tag.textRange)
                .create()
        }
    }

    private fun annotateBlock(block: TypecekBlockStatement, holder: AnnotationHolder) {
        val openName = block.openTag?.directiveName ?: return
        val closeName = block.closeTag?.directiveName ?: return
        if (openName != closeName) {
            holder.newAnnotation(
                HighlightSeverity.ERROR,
                "{{#$openName}} closed with {{/$closeName}}"
            )
                .range(block.closeTag!!.textRange)
                .create()
        }
    }

    companion object {
        private val KNOWN_BLOCK_DIRECTIVES = setOf(
            "if",
            "else",
            "for",
            "empty",
            "with",
            "switch",
            "case",
            "default",
            "layout",
            "raw",
            "import"
        )
    }
}
