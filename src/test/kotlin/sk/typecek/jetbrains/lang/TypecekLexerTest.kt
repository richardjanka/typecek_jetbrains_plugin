package sk.typecek.jetbrains.lang

import com.intellij.lexer.Lexer
import com.intellij.testFramework.LexerTestCase

class TypecekLexerTest : LexerTestCase() {
    override fun createLexer(): Lexer = TypecekLexer()
    override fun getDirPath(): String = ""

    fun testTagDelimiters() {
        doTest(
            "{{ x }}",
            """
                TAG_OPEN ('{{')
                WHITESPACE (' ')
                IDENTIFIER ('x')
                WHITESPACE (' ')
                TAG_CLOSE ('}}')
            """.trimIndent()
        )
    }

    fun testTripleBraceRawOutput() {
        doTest(
            "{{{x}}}",
            """
                TAG_OPEN_RAW ('{{{')
                IDENTIFIER ('x')
                TAG_CLOSE_RAW ('}}}')
            """.trimIndent()
        )
    }

    fun testHashDirective() {
        doTest(
            "{{#if x}}",
            """
                TAG_OPEN ('{{')
                TAG_HASH ('#')
                DIRECTIVE ('if')
                WHITESPACE (' ')
                IDENTIFIER ('x')
                TAG_CLOSE ('}}')
            """.trimIndent()
        )
    }

    fun testSlashClose() {
        doTest(
            "{{/if}}",
            """
                TAG_OPEN ('{{')
                TAG_SLASH ('/')
                DIRECTIVE ('if')
                TAG_CLOSE ('}}')
            """.trimIndent()
        )
    }

    fun testPartial() {
        doTest(
            "{{> \"footer\"}}",
            """
                TAG_OPEN ('{{')
                TAG_GT ('>')
                WHITESPACE (' ')
                STRING ('"footer"')
                TAG_CLOSE ('}}')
            """.trimIndent()
        )
    }

    fun testCommentTag() {
        doTest(
            "{{! a note }}",
            """
                TAG_OPEN ('{{')
                TAG_BANG ('!')
                WHITESPACE (' ')
                IDENTIFIER ('a')
                WHITESPACE (' ')
                IDENTIFIER ('note')
                WHITESPACE (' ')
                TAG_CLOSE ('}}')
            """.trimIndent()
        )
    }

    fun testAtSpecial() {
        doTest(
            "{{@content}}",
            """
                TAG_OPEN ('{{')
                TAG_AT ('@')
                DIRECTIVE ('content')
                TAG_CLOSE ('}}')
            """.trimIndent()
        )
    }

    fun testDottedExpression() {
        doTest(
            "{{ user.address.city }}",
            """
                TAG_OPEN ('{{')
                WHITESPACE (' ')
                IDENTIFIER ('user')
                DOT ('.')
                PROPERTY ('address')
                DOT ('.')
                PROPERTY ('city')
                WHITESPACE (' ')
                TAG_CLOSE ('}}')
            """.trimIndent()
        )
    }
}
