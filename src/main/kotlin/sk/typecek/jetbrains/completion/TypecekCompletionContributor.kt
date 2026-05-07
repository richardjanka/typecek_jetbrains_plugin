package sk.typecek.jetbrains.completion

import com.intellij.codeInsight.completion.CompletionContributor
import com.intellij.codeInsight.completion.CompletionParameters
import com.intellij.codeInsight.completion.CompletionProvider
import com.intellij.codeInsight.completion.CompletionResultSet
import com.intellij.codeInsight.completion.CompletionType
import com.intellij.codeInsight.lookup.LookupElementBuilder
import com.intellij.patterns.PlatformPatterns
import com.intellij.util.ProcessingContext
import sk.typecek.jetbrains.TypecekLanguage

class TypecekCompletionContributor : CompletionContributor() {
    init {
        extend(
            CompletionType.BASIC,
            PlatformPatterns.psiElement().withLanguage(TypecekLanguage),
            object : CompletionProvider<CompletionParameters>() {
                override fun addCompletions(
                    parameters: CompletionParameters,
                    context: ProcessingContext,
                    result: CompletionResultSet
                ) {
                    val fileText = parameters.originalFile.text
                    val offset = parameters.offset.coerceAtMost(fileText.length)
                    if (!isInsideTag(fileText, offset)) return

                    TYPECEK_TAGS.forEach { tag ->
                        result.addElement(
                            LookupElementBuilder.create(tag.lookup)
                                .withTypeText(tag.typeText, true)
                                .withTailText(tag.tailText, true)
                        )
                    }
                }
            }
        )
    }

    private fun isInsideTag(text: String, offset: Int): Boolean {
        val before = text.substring(0, offset)
        val lastOpen = before.lastIndexOf("{{")
        val lastClose = before.lastIndexOf("}}")
        return lastOpen > lastClose
    }

    private data class TagCompletion(val lookup: String, val typeText: String, val tailText: String)

    companion object {
        private val TYPECEK_TAGS = listOf(
            TagCompletion("#import", "Typecek", " type import"),
            TagCompletion("#layout", "Typecek", " layout template"),
            TagCompletion("#if", "Typecek", " conditional block"),
            TagCompletion("#each", "Typecek", " iteration block"),
            TagCompletion("#with", "Typecek", " scoped block"),
            TagCompletion("else", "Typecek", " conditional branch"),
            TagCompletion("/if", "Typecek", " close conditional"),
            TagCompletion("/each", "Typecek", " close iteration"),
            TagCompletion("/with", "Typecek", " close scoped block"),
            TagCompletion(">", "Typecek", " partial include")
        )
    }
}
