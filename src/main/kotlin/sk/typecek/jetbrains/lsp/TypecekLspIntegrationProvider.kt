package sk.typecek.jetbrains.lsp

import com.intellij.execution.ExecutionException
import com.intellij.execution.configurations.GeneralCommandLine
import com.intellij.notification.NotificationGroupManager
import com.intellij.notification.NotificationType
import com.intellij.openapi.actionSystem.AnAction
import com.intellij.openapi.actionSystem.AnActionEvent
import com.intellij.openapi.application.PathManager
import com.intellij.openapi.options.ShowSettingsUtil
import com.intellij.openapi.project.Project
import com.intellij.openapi.vfs.VirtualFile
import com.intellij.openapi.util.IconLoader
import com.intellij.platform.lsp.api.LspClient
import com.intellij.platform.lsp.api.LspIntegrationProvider
import com.intellij.platform.lsp.api.ProjectWideLspClientDescriptor
import com.intellij.platform.lsp.api.lsWidget.LspClientWidgetItem
import org.eclipse.lsp4j.ConfigurationItem
import sk.typecek.jetbrains.TypecekFileType
import sk.typecek.jetbrains.settings.TypecekConfigurable
import sk.typecek.jetbrains.settings.TypecekSettings
import java.nio.file.Files
import java.nio.file.Path

class TypecekLspIntegrationProvider : LspIntegrationProvider {
    override fun fileOpened(project: Project, file: VirtualFile, clientStarter: LspIntegrationProvider.LspClientStarter) {
        if (file.fileType == TypecekFileType.INSTANCE) {
            clientStarter.ensureClientStarted(TypecekLspClientDescriptor(project))
        }
    }

    override fun createWidgetItem(lspClient: LspClient, currentFile: VirtualFile?): LspClientWidgetItem =
        LspClientWidgetItem(lspClient, currentFile, TYPECEK_ICON, TypecekConfigurable::class.java)

    private companion object {
        val TYPECEK_ICON = IconLoader.getIcon("/icons/typecek.svg", TypecekLspIntegrationProvider::class.java)
    }
}

private class TypecekLspClientDescriptor(project: Project) : ProjectWideLspClientDescriptor(project, "Typecek") {
    override fun isSupportedFile(file: VirtualFile): Boolean = file.fileType == TypecekFileType.INSTANCE

    override fun getLanguageId(file: VirtualFile): String =
        when {
            file.name.endsWith(".html.tc") -> "typecek-html"
            file.name.endsWith(".ts.tc") -> "typecek-ts"
            else -> "typecek"
        }

    override fun createCommandLine(): GeneralCommandLine {
        val server = TypecekLspServerResource.extractServer()
        val nodePath = TypecekNodeRuntime.resolveNode(project)
        if (!TypecekNodeRuntime.isExecutable(nodePath)) {
            notifyMissingNode(project, nodePath)
            throw ExecutionException("Node.js not found at '$nodePath'. Configure it in Settings | Languages & Frameworks | Typecek.")
        }
        val commandLine = GeneralCommandLine(nodePath, server.toString(), "--stdio")
        project.basePath?.let { commandLine.withWorkDirectory(it) }
        return commandLine
    }

    override fun getWorkspaceConfiguration(item: ConfigurationItem): Any? {
        if (item.section != "typecek") return super.getWorkspaceConfiguration(item)
        val settings = TypecekSettings.getInstance(project)
        return mapOf(
            "typecheck.enabled" to settings.typecheckEnabled,
            "typecheck.debounce" to settings.typecheckDebounceMs,
            "completions.snippets" to settings.completionsSnippets,
            "completions.properties" to settings.completionsProperties,
            "hover.tagHelp" to settings.hoverTagHelp,
            "hover.typeInfo" to settings.hoverTypeInfo
        )
    }
}

private fun notifyMissingNode(project: Project, attemptedPath: String) {
    val group = NotificationGroupManager.getInstance().getNotificationGroup("Typecek")
    val notification = group.createNotification(
        "Typecek language server requires Node.js",
        "Could not find Node.js at '$attemptedPath'. Configure the path in Settings | Languages & Frameworks | Typecek.",
        NotificationType.ERROR
    )
    notification.addAction(object : AnAction("Open Settings") {
        override fun actionPerformed(e: AnActionEvent) {
            ShowSettingsUtil.getInstance().showSettingsDialog(project, TypecekConfigurable::class.java)
        }
    })
    notification.notify(project)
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
    fun resolveNode(project: Project): String {
        TypecekSettings.getInstance(project).nodePath
            .takeIf { it.isNotBlank() }
            ?.let { return it }

        System.getenv("TYPECEK_NODE_PATH")
            ?.takeIf { it.isNotBlank() }
            ?.let { return it }

        listOf(
            "/opt/homebrew/bin/node",
            "/usr/local/bin/node",
            "/usr/bin/node"
        ).firstOrNull { isExecutable(it) }?.let { return it }

        return "node"
    }

    fun isExecutable(path: String): Boolean = runCatching {
        if (path == "node") return@runCatching true
        Files.isExecutable(Path.of(path))
    }.getOrDefault(false)
}
