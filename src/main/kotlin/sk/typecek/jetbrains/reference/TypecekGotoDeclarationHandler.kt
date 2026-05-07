package sk.typecek.jetbrains.reference

import com.intellij.codeInsight.navigation.actions.GotoDeclarationHandler
import com.intellij.openapi.editor.Editor
import com.intellij.psi.PsiElement
import sk.typecek.jetbrains.lang.TypecekFile

class TypecekGotoDeclarationHandler : GotoDeclarationHandler {
    override fun getGotoDeclarationTargets(
        sourceElement: PsiElement?,
        offset: Int,
        editor: Editor
    ): Array<PsiElement>? {
        val file = sourceElement?.containingFile as? TypecekFile ?: return null
        val target = TypecekReferenceResolver(file)?.resolveAt(offset) ?: return null
        return arrayOf(target)
    }
}
