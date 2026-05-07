package sk.typecek.jetbrains.highlight

import com.intellij.openapi.editor.colors.TextAttributesKey
import com.intellij.openapi.fileTypes.SyntaxHighlighter
import com.intellij.openapi.options.colors.AttributesDescriptor
import com.intellij.openapi.options.colors.ColorDescriptor
import com.intellij.openapi.options.colors.ColorSettingsPage
import sk.typecek.jetbrains.TypecekIcons
import javax.swing.Icon

class TypecekColorSettingsPage : ColorSettingsPage {
    override fun getIcon(): Icon = TypecekIcons.FILE
    override fun getHighlighter(): SyntaxHighlighter = TypecekSyntaxHighlighter()
    override fun getDemoText(): String = DEMO

    override fun getAdditionalHighlightingTagToDescriptorMap(): Map<String, TextAttributesKey>? = null
    override fun getAttributeDescriptors(): Array<AttributesDescriptor> = ATTRIBUTES
    override fun getColorDescriptors(): Array<ColorDescriptor> = ColorDescriptor.EMPTY_ARRAY
    override fun getDisplayName(): String = "Typecek"

    companion object {
        private val ATTRIBUTES = arrayOf(
            AttributesDescriptor("Tag delimiters ({{ }} and {{{ }}})", TypecekSyntaxHighlighter.TEMPLATE_DELIMITER),
            AttributesDescriptor("Directives (#if, /for, >, !, @content)", TypecekSyntaxHighlighter.TEMPLATE_DIRECTIVE),
            AttributesDescriptor("Identifiers", TypecekSyntaxHighlighter.IDENTIFIER),
            AttributesDescriptor("Properties", TypecekSyntaxHighlighter.PROPERTY),
            AttributesDescriptor("Keywords", TypecekSyntaxHighlighter.KEYWORD),
            AttributesDescriptor("Strings", TypecekSyntaxHighlighter.STRING),
            AttributesDescriptor("Numbers", TypecekSyntaxHighlighter.NUMBER),
            AttributesDescriptor("Operators", TypecekSyntaxHighlighter.OPERATOR),
            AttributesDescriptor("Dot", TypecekSyntaxHighlighter.DOT),
            AttributesDescriptor("Comments", TypecekSyntaxHighlighter.COMMENT),
            AttributesDescriptor("HTML tag", TypecekSyntaxHighlighter.HTML_TAG),
            AttributesDescriptor("HTML attribute", TypecekSyntaxHighlighter.HTML_ATTRIBUTE),
            AttributesDescriptor("Bad character", TypecekSyntaxHighlighter.BAD_CHARACTER)
        )

        private val DEMO = """
            {{#import User from "./types"}}
            {{#layout "main"}}
            <h1>{{ user.name }}</h1>
            {{! a comment }}
            {{#if user.isAdmin}}
              <p>Hello, {{ user.name }}!</p>
            {{#else}}
              <p>Welcome, guest.</p>
            {{/if}}
            {{#for item in user.items}}
              <li>{{ @index }}: {{{ item.html }}}</li>
            {{/for}}
            {{> "footer"}}
            {{/layout}}
        """.trimIndent()
    }
}
