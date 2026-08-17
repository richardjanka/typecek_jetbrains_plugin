package sk.typecek.jetbrains.settings

import com.intellij.openapi.fileChooser.FileChooserDescriptor
import com.intellij.openapi.options.Configurable
import com.intellij.openapi.project.Project
import com.intellij.openapi.ui.TextFieldWithBrowseButton
import com.intellij.ui.components.JBCheckBox
import com.intellij.ui.components.JBLabel
import com.intellij.ui.components.JBTextField
import com.intellij.util.ui.FormBuilder
import com.intellij.util.ui.JBUI
import javax.swing.JComponent
import javax.swing.JPanel

class TypecekConfigurable(private val project: Project) : Configurable {
    private val nodePathField = TextFieldWithBrowseButton().apply {
        val descriptor = FileChooserDescriptor(true, false, false, false, false, false)
            .withTitle("Select Node.js Executable")
            .withDescription("Path to the Node.js binary used to run the Typecek language server")
        addBrowseFolderListener(project, descriptor)
    }
    private val typecheckEnabled = JBCheckBox("Enable type-checking diagnostics")
    private val typecheckDebounceField = JBTextField()
    private val completionsSnippets = JBCheckBox("Suggest snippet completions")
    private val completionsProperties = JBCheckBox("Suggest property completions")
    private val hoverTagHelp = JBCheckBox("Show tag help on hover")
    private val hoverTypeInfo = JBCheckBox("Show type info on hover")

    private var rootPanel: JPanel? = null

    override fun getDisplayName(): String = "Typecek"

    override fun createComponent(): JComponent {
        val panel = FormBuilder.createFormBuilder()
            .addLabeledComponent(JBLabel("Node.js path:"), nodePathField, 1, false)
            .addComponent(JBLabel("<html><i>Leave blank to use TYPECEK_NODE_PATH env var or system PATH.</i></html>"))
            .addSeparator()
            .addComponent(typecheckEnabled)
            .addLabeledComponent(JBLabel("Type-check debounce (ms):"), typecheckDebounceField, 1, false)
            .addSeparator()
            .addComponent(completionsSnippets)
            .addComponent(completionsProperties)
            .addSeparator()
            .addComponent(hoverTagHelp)
            .addComponent(hoverTypeInfo)
            .addComponentFillVertically(JPanel(), 0)
            .panel
        panel.border = JBUI.Borders.empty(8)
        rootPanel = panel
        return panel
    }

    override fun isModified(): Boolean {
        val s = TypecekSettings.getInstance(project)
        return nodePathField.text != s.nodePath ||
            typecheckEnabled.isSelected != s.typecheckEnabled ||
            (typecheckDebounceField.text.toIntOrNull() ?: s.typecheckDebounceMs) != s.typecheckDebounceMs ||
            completionsSnippets.isSelected != s.completionsSnippets ||
            completionsProperties.isSelected != s.completionsProperties ||
            hoverTagHelp.isSelected != s.hoverTagHelp ||
            hoverTypeInfo.isSelected != s.hoverTypeInfo
    }

    override fun apply() {
        val s = TypecekSettings.getInstance(project)
        s.nodePath = nodePathField.text.trim()
        s.typecheckEnabled = typecheckEnabled.isSelected
        s.typecheckDebounceMs = typecheckDebounceField.text.toIntOrNull()?.coerceAtLeast(0) ?: s.typecheckDebounceMs
        s.completionsSnippets = completionsSnippets.isSelected
        s.completionsProperties = completionsProperties.isSelected
        s.hoverTagHelp = hoverTagHelp.isSelected
        s.hoverTypeInfo = hoverTypeInfo.isSelected
    }

    override fun reset() {
        val s = TypecekSettings.getInstance(project)
        nodePathField.text = s.nodePath
        typecheckEnabled.isSelected = s.typecheckEnabled
        typecheckDebounceField.text = s.typecheckDebounceMs.toString()
        completionsSnippets.isSelected = s.completionsSnippets
        completionsProperties.isSelected = s.completionsProperties
        hoverTagHelp.isSelected = s.hoverTagHelp
        hoverTypeInfo.isSelected = s.hoverTypeInfo
    }

    override fun disposeUIResources() {
        rootPanel = null
    }
}
