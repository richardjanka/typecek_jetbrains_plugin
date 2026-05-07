package sk.typecek.jetbrains.reference

import com.intellij.codeInsight.navigation.actions.GotoDeclarationHandler
import com.intellij.openapi.editor.Editor
import com.intellij.psi.PsiElement
import com.intellij.psi.PsiManager
import sk.typecek.jetbrains.lang.TypecekFile

class TypecekGotoDeclarationHandler : GotoDeclarationHandler {
    override fun getGotoDeclarationTargets(
        sourceElement: PsiElement?,
        offset: Int,
        editor: Editor
    ): Array<PsiElement>? {
        val file = sourceElement?.containingFile as? TypecekFile ?: return null

        TypecekReferenceResolver(file)?.resolveAt(offset)?.let { return arrayOf(it) }

        return resolveTemplateReference(file, offset)?.let { arrayOf(it) }
    }

    private fun resolveTemplateReference(file: TypecekFile, offset: Int): PsiElement? {
        val target = findReferencedPath(file.text, offset) ?: return null
        val virtualFile = file.virtualFile ?: return null
        val parent = virtualFile.parent ?: return null
        val resolved = parent.findFileByRelativePath(target)
            ?: parent.findFileByRelativePath("$target.tc")
            ?: parent.findFileByRelativePath("$target.html.tc")
            ?: return null
        return PsiManager.getInstance(file.project).findFile(resolved)
    }

    private fun findReferencedPath(text: String, offset: Int): String? {
        val tagStart = text.lastIndexOf("{{", offset.coerceAtMost(text.length))
        if (tagStart == -1) return null
        val tagEnd = text.indexOf("}}", tagStart)
        if (tagEnd == -1 || offset > tagEnd) return null

        val tag = text.substring(tagStart + 2, tagEnd)
        val trimmed = tag.trimStart()
        if (!trimmed.startsWith("#import") &&
            !trimmed.startsWith("#layout") &&
            !trimmed.startsWith(">")
        ) {
            return null
        }

        Regex("""["']([^"']+)["']""").find(tag)?.let { return it.groupValues[1] }

        return trimmed.removePrefix(">")
            .trim()
            .takeIf { it.isNotEmpty() && !it.contains(' ') }
    }
}
