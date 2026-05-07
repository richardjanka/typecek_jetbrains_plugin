package sk.typecek.jetbrains.highlight

import com.intellij.openapi.fileTypes.FileTypeManager
import com.intellij.openapi.fileTypes.SyntaxHighlighter
import com.intellij.openapi.fileTypes.SyntaxHighlighterFactory
import com.intellij.openapi.project.Project
import com.intellij.openapi.vfs.VirtualFile

class TypecekSyntaxHighlighterFactory : SyntaxHighlighterFactory() {
    override fun getSyntaxHighlighter(project: Project?, virtualFile: VirtualFile?): SyntaxHighlighter =
        TypecekSyntaxHighlighter(hostHighlighter(project, virtualFile))

    private fun hostHighlighter(project: Project?, virtualFile: VirtualFile?): SyntaxHighlighter? {
        val extension = hostExtension(virtualFile?.name) ?: return null
        val fileType = FileTypeManager.getInstance().getFileTypeByExtension(extension)
        return SyntaxHighlighterFactory.getSyntaxHighlighter(fileType, project, virtualFile)
    }

    private fun hostExtension(name: String?): String? =
        when {
            name?.endsWith(".ts.tc") == true -> "ts"
            name?.endsWith(".html.tc") == true -> "html"
            name?.endsWith(".scss.tc") == true -> "scss"
            name?.endsWith(".css.tc") == true -> "css"
            else -> null
        }
}
