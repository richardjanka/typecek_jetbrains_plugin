package sk.typecek.jetbrains.folding

import com.intellij.lang.ASTNode
import com.intellij.lang.folding.FoldingBuilderEx
import com.intellij.lang.folding.FoldingDescriptor
import com.intellij.openapi.editor.Document
import com.intellij.openapi.project.DumbAware
import com.intellij.openapi.util.TextRange
import com.intellij.psi.PsiElement
import com.intellij.psi.util.PsiTreeUtil
import sk.typecek.jetbrains.psi.TypecekBlockStatement
import sk.typecek.jetbrains.psi.TypecekCommentTag

class TypecekFoldingBuilder : FoldingBuilderEx(), DumbAware {
    override fun buildFoldRegions(root: PsiElement, document: Document, quick: Boolean): Array<FoldingDescriptor> {
        val descriptors = mutableListOf<FoldingDescriptor>()

        for (block in PsiTreeUtil.findChildrenOfType(root, TypecekBlockStatement::class.java)) {
            val open = block.openTag ?: continue
            val close = block.closeTag ?: continue
            val foldStart = open.textRange.endOffset
            val foldEnd = close.textRange.startOffset
            if (foldEnd <= foldStart) continue
            if (document.getLineNumber(foldStart) == document.getLineNumber(foldEnd)) continue
            descriptors += FoldingDescriptor(block.node, TextRange(foldStart, foldEnd))
        }

        for (comment in PsiTreeUtil.findChildrenOfType(root, TypecekCommentTag::class.java)) {
            val range = comment.textRange
            if (document.getLineNumber(range.startOffset) == document.getLineNumber(range.endOffset)) continue
            descriptors += FoldingDescriptor(comment.node, range)
        }

        return descriptors.toTypedArray()
    }

    override fun getPlaceholderText(node: ASTNode): String = when (node.psi) {
        is TypecekBlockStatement -> "..."
        is TypecekCommentTag -> "{{! ... }}"
        else -> "..."
    }

    override fun isCollapsedByDefault(node: ASTNode): Boolean = false
}
