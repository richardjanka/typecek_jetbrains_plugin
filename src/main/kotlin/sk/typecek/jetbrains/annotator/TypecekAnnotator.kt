package sk.typecek.jetbrains.annotator

import com.intellij.lang.annotation.AnnotationHolder
import com.intellij.lang.annotation.Annotator
import com.intellij.lang.annotation.HighlightSeverity
import com.intellij.openapi.util.TextRange
import com.intellij.psi.PsiElement
import sk.typecek.jetbrains.lang.TypecekFile

class TypecekAnnotator : Annotator {
    override fun annotate(element: PsiElement, holder: AnnotationHolder) {
        if (element !is TypecekFile) return

        val text = element.text
        var offset = 0
        while (offset < text.length) {
            val open = text.indexOf("{{", offset)
            val close = text.indexOf("}}", offset)

            when {
                open == -1 && close == -1 -> return
                close != -1 && (open == -1 || close < open) -> {
                    holder.newAnnotation(HighlightSeverity.ERROR, "Unmatched Typecek tag close")
                        .range(TextRange(close, close + 2))
                        .create()
                    offset = close + 2
                }
                open != -1 -> {
                    val matchingClose = text.indexOf("}}", open + 2)
                    if (matchingClose == -1) {
                        holder.newAnnotation(HighlightSeverity.ERROR, "Unclosed Typecek tag")
                            .range(TextRange(open, open + 2))
                            .create()
                        return
                    }
                    offset = matchingClose + 2
                }
            }
        }
    }
}
