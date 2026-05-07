package sk.typecek.jetbrains.psi

import com.intellij.extapi.psi.ASTWrapperPsiElement
import com.intellij.lang.ASTNode
import sk.typecek.jetbrains.lang.TypecekTokenTypes

abstract class TypecekTag(node: ASTNode) : ASTWrapperPsiElement(node) {
    val isRaw: Boolean
        get() = node.firstChildNode?.elementType == TypecekTokenTypes.TAG_OPEN_RAW

    val tagText: String
        get() = node.text
}

class TypecekOpenBlockTag(node: ASTNode) : TypecekTag(node) {
    val directiveName: String?
        get() = directiveNameFromOpen(node)

    val arguments: String
        get() = argumentsAfterDirective(node)
}

class TypecekCloseBlockTag(node: ASTNode) : TypecekTag(node) {
    val directiveName: String?
        get() = directiveNameFromClose(node)
}

class TypecekOutputTag(node: ASTNode) : TypecekTag(node)
class TypecekPartialTag(node: ASTNode) : TypecekTag(node) {
    val partialPath: String?
        get() = quotedPath(node)
}

class TypecekCommentTag(node: ASTNode) : TypecekTag(node)
class TypecekSpecialTag(node: ASTNode) : TypecekTag(node) {
    val variableName: String?
        get() = afterPrefixIdentifier(node, TypecekTokenTypes.TAG_AT)
}

class TypecekImportTag(node: ASTNode) : TypecekTag(node) {
    val typeName: String?
        get() {
            val text = node.text
            val match = Regex("""\{\{#import\s+([A-Za-z_$][\w$]*)\s+from""").find(text) ?: return null
            return match.groupValues[1]
        }

    val fromPath: String?
        get() {
            val text = node.text
            val match = Regex("""from\s+["']([^"']+)["']""").find(text) ?: return null
            return match.groupValues[1]
        }
}

class TypecekBlockStatement(node: ASTNode) : ASTWrapperPsiElement(node) {
    val openTag: TypecekOpenBlockTag?
        get() = children.firstOrNull { it is TypecekOpenBlockTag } as? TypecekOpenBlockTag

    val closeTag: TypecekCloseBlockTag?
        get() = children.lastOrNull { it is TypecekCloseBlockTag } as? TypecekCloseBlockTag

    val directiveName: String?
        get() = openTag?.directiveName
}

class TypecekExpressionPath(node: ASTNode) : ASTWrapperPsiElement(node) {
    val segments: List<String>
        get() = node.text.split('.').filter { it.isNotBlank() }
}

class TypecekHostText(node: ASTNode) : ASTWrapperPsiElement(node)

private fun directiveNameFromOpen(node: ASTNode): String? {
    val tagText = node.text
    val match = Regex("""\{\{\s*#\s*([A-Za-z_$][\w$]*)""").find(tagText) ?: return null
    return match.groupValues[1]
}

private fun directiveNameFromClose(node: ASTNode): String? {
    val tagText = node.text
    val match = Regex("""\{\{\s*/\s*([A-Za-z_$][\w$]*)""").find(tagText) ?: return null
    return match.groupValues[1]
}

private fun argumentsAfterDirective(node: ASTNode): String {
    val text = node.text.removeSurrounding("{{", "}}").trim()
    val withoutPrefix = text.removePrefix("#").trimStart()
    val firstSpace = withoutPrefix.indexOfFirst { it.isWhitespace() }
    return if (firstSpace == -1) "" else withoutPrefix.substring(firstSpace).trim()
}

private fun quotedPath(node: ASTNode): String? {
    val match = Regex("""["']([^"']+)["']""").find(node.text) ?: return null
    return match.groupValues[1]
}

private fun afterPrefixIdentifier(node: ASTNode, prefixToken: com.intellij.psi.tree.IElementType): String? {
    val match = Regex("""\{\{\s*@\s*([A-Za-z_$][\w$]*)""").find(node.text) ?: return null
    return match.groupValues[1]
}
