package sk.typecek.jetbrains.navigation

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
        val target = findReferencedPath(file.text, offset) ?: return null
        val virtualFile = file.virtualFile ?: return null
        val parent = virtualFile.parent ?: return null
        val resolved = parent.findFileByRelativePath(target) ?: parent.findFileByRelativePath("$target.tc") ?: return null
        val psiFile = PsiManager.getInstance(file.project).findFile(resolved) ?: return null
        return arrayOf(psiFile)
    }

    private fun findReferencedPath(text: String, offset: Int): String? {
        val tagStart = text.lastIndexOf("{{", offset.coerceAtMost(text.length))
        if (tagStart == -1) return null
        val tagEnd = text.indexOf("}}", tagStart)
        if (tagEnd == -1 || offset > tagEnd) return null

        val tag = text.substring(tagStart + 2, tagEnd)
        if (!tag.contains("#import") && !tag.contains("#layout") && !tag.trimStart().startsWith(">")) {
            return null
        }

        val quoted = Regex("""["']([^"']+)["']""").find(tag)?.groupValues?.get(1)
        if (quoted != null) return quoted

        return tag.trim()
            .removePrefix(">")
            .trim()
            .takeIf { it.isNotEmpty() && !it.contains(' ') }
    }
}
