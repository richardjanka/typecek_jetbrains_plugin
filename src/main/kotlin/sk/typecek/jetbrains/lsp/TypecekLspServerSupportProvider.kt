package sk.typecek.jetbrains.lsp

import com.intellij.execution.ExecutionException
import com.intellij.execution.configurations.GeneralCommandLine
import com.intellij.openapi.application.PathManager
import com.intellij.openapi.project.Project
import com.intellij.openapi.vfs.VirtualFile
import com.intellij.platform.lsp.api.ProjectWideLspServerDescriptor
import com.intellij.platform.lsp.api.LspServerSupportProvider
import org.eclipse.lsp4j.ConfigurationItem
import sk.typecek.jetbrains.TypecekFileType
import java.nio.file.Files
import java.nio.file.Path

class TypecekLspServerSupportProvider : LspServerSupportProvider {
    override fun fileOpened(project: Project, file: VirtualFile, serverStarter: LspServerSupportProvider.LspServerStarter) {
        if (file.fileType == TypecekFileType.INSTANCE) {
            serverStarter.ensureServerStarted(TypecekLspServerDescriptor(project))
        }
    }
}

private class TypecekLspServerDescriptor(project: Project) : ProjectWideLspServerDescriptor(project, "Typecek") {
    override fun isSupportedFile(file: VirtualFile): Boolean = file.fileType == TypecekFileType.INSTANCE

    override fun getLanguageId(file: VirtualFile): String =
        when {
            file.name.endsWith(".html.tc") -> "typecek-html"
            file.name.endsWith(".ts.tc") -> "typecek-ts"
            else -> "typecek"
        }

    override fun createCommandLine(): GeneralCommandLine {
        val server = TypecekLspServerResource.extractServer()
        val commandLine = GeneralCommandLine(TypecekNodeRuntime.resolveNode(), server.toString(), "--stdio")
        project.basePath?.let { commandLine.withWorkDirectory(it) }
        return commandLine
    }

    override fun getWorkspaceConfiguration(item: ConfigurationItem): Any? =
        if (item.section == "typecek") {
            mapOf(
                "typecheck.enabled" to true,
                "typecheck.debounce" to 200,
                "completions.snippets" to false,
                "completions.properties" to true,
                "hover.tagHelp" to true,
                "hover.typeInfo" to true
            )
        } else {
            super.getWorkspaceConfiguration(item)
        }
}

private object TypecekLspServerResource {
    private const val RESOURCE_PATH = "/typecek-lsp/server.js"

    fun extractServer(): Path {
        val target = Path.of(PathManager.getSystemPath(), "typecek-jetbrains", "lsp", "server.js")
        Files.createDirectories(target.parent)

        val bytes = TypecekLspServerResource::class.java.getResourceAsStream(RESOURCE_PATH)?.use { it.readBytes() }
            ?: throw ExecutionException("Bundled Typecek language server was not found: $RESOURCE_PATH")

        if (!Files.exists(target) || !Files.readAllBytes(target).contentEquals(bytes)) {
            Files.write(target, bytes)
        }

        return target
    }
}

private object TypecekNodeRuntime {
    fun resolveNode(): String {
        System.getenv("TYPECEK_NODE_PATH")
            ?.takeIf { it.isNotBlank() && Files.isExecutable(Path.of(it)) }
            ?.let { return it }

        listOf(
            "/opt/homebrew/bin/node",
            "/usr/local/bin/node",
            "/usr/bin/node"
        ).firstOrNull { Files.isExecutable(Path.of(it)) }?.let { return it }

        return "node"
    }
}
