package sk.typecek.jetbrains.lang

import com.intellij.lexer.LexerBase
import com.intellij.psi.TokenType
import com.intellij.psi.tree.IElementType
import sk.typecek.jetbrains.highlight.TypecekHostKind

class TypecekLexer(private val hostKind: TypecekHostKind = TypecekHostKind.Plain) : LexerBase() {
    private var buffer: CharSequence = ""
    private var startOffset = 0
    private var endOffset = 0
    private var tokenStart = 0
    private var tokenEnd = 0
    private var tokenType: IElementType? = null
    private var tokenState = 0
    private var inTag = false
    private var inHtmlTag = false
    private var inHtmlTagName = false

    override fun start(buffer: CharSequence, startOffset: Int, endOffset: Int, initialState: Int) {
        this.buffer = buffer
        this.startOffset = startOffset
        this.endOffset = endOffset
        tokenStart = startOffset
        tokenEnd = startOffset
        inTag = initialState == STATE_TAG
        inHtmlTag = initialState == STATE_HTML_TAG || initialState == STATE_HTML_TAG_NAME
        inHtmlTagName = initialState == STATE_HTML_TAG_NAME
        advance()
    }

    /** State at the start of the current token, so that `start(buffer, tokenStart, end, state)` re-lexes it identically. */
    override fun getState(): Int = tokenState

    private fun currentState(): Int = when {
        inTag -> STATE_TAG
        inHtmlTag && inHtmlTagName -> STATE_HTML_TAG_NAME
        inHtmlTag -> STATE_HTML_TAG
        else -> STATE_INITIAL
    }
    override fun getTokenType(): IElementType? = tokenType
    override fun getTokenStart(): Int = tokenStart
    override fun getTokenEnd(): Int = tokenEnd
    override fun getBufferSequence(): CharSequence = buffer
    override fun getBufferEnd(): Int = endOffset

    override fun advance() {
        tokenStart = tokenEnd
        tokenState = currentState()
        if (tokenStart >= endOffset) {
            tokenType = null
            return
        }

        if (matches(tokenStart, "{{{")) {
            tokenEnd = tokenStart + 3
            tokenType = TypecekTokenTypes.TAG_OPEN_RAW
            inTag = true
            return
        }

        if (matches(tokenStart, "{{")) {
            tokenEnd = tokenStart + 2
            tokenType = TypecekTokenTypes.TAG_OPEN
            inTag = true
            return
        }

        if (inTag && matches(tokenStart, "}}}")) {
            tokenEnd = tokenStart + 3
            tokenType = TypecekTokenTypes.TAG_CLOSE_RAW
            inTag = false
            return
        }

        if (inTag && matches(tokenStart, "}}")) {
            tokenEnd = tokenStart + 2
            tokenType = TypecekTokenTypes.TAG_CLOSE
            inTag = false
            return
        }

        tokenType = if (inTag) readTagToken() else readTextToken()
    }

    private fun readTextToken(): IElementType {
        val c = buffer[tokenStart]

        if (c.isWhitespace()) {
            tokenEnd = tokenStart + 1
            while (tokenEnd < endOffset && buffer[tokenEnd].isWhitespace() && !matches(tokenEnd, "{{")) {
                tokenEnd++
            }
            return TypecekTokenTypes.WHITESPACE
        }

        if (matches(tokenStart, "//")) {
            tokenEnd = tokenStart + 2
            while (tokenEnd < endOffset && buffer[tokenEnd] != '\n' && !matches(tokenEnd, "{{")) {
                tokenEnd++
            }
            return TypecekTokenTypes.COMMENT
        }

        if (matches(tokenStart, "/*")) {
            tokenEnd = tokenStart + 2
            while (tokenEnd < endOffset && !matches(tokenEnd, "*/") && !matches(tokenEnd, "{{")) {
                tokenEnd++
            }
            if (matches(tokenEnd, "*/")) tokenEnd += 2
            return TypecekTokenTypes.COMMENT
        }

        if (hostKind == TypecekHostKind.Scss && matches(tokenStart, "$")) {
            tokenEnd = tokenStart + 1
            while (tokenEnd < endOffset && isStyleIdentifierPart(buffer[tokenEnd])) {
                tokenEnd++
            }
            return TypecekTokenTypes.IDENTIFIER
        }

        if (hostKind == TypecekHostKind.Scss && c == '@') {
            tokenEnd = tokenStart + 1
            while (tokenEnd < endOffset && isStyleIdentifierPart(buffer[tokenEnd])) {
                tokenEnd++
            }
            return TypecekTokenTypes.KEYWORD
        }

        if (c == '"' || c == '\'' || c == '`') {
            return readQuotedString(c)
        }

        if (c == '<') {
            tokenEnd = tokenStart + 1
            inHtmlTag = true
            inHtmlTagName = true
            return TypecekTokenTypes.HTML_TAG
        }

        if (inHtmlTag && c == '>') {
            tokenEnd = tokenStart + 1
            inHtmlTag = false
            inHtmlTagName = false
            return TypecekTokenTypes.HTML_TAG
        }

        if (c.isDigit()) {
            tokenEnd = tokenStart + 1
            while (tokenEnd < endOffset && (buffer[tokenEnd].isDigit() || buffer[tokenEnd] == '.')) {
                tokenEnd++
            }
            return TypecekTokenTypes.NUMBER
        }

        if (c.isLetter() || c == '_' || c == '$') {
            tokenEnd = tokenStart + 1
            while (tokenEnd < endOffset) {
                val next = buffer[tokenEnd]
                if (!next.isLetterOrDigit() && next !in setOf('_', '$', '-', ':')) {
                    break
                }
                tokenEnd++
            }

            val value = buffer.subSequence(tokenStart, tokenEnd).toString()
            return when {
                value in KEYWORDS -> TypecekTokenTypes.KEYWORD
                inHtmlTagName -> {
                    inHtmlTagName = false
                    TypecekTokenTypes.HTML_TAG
                }
                inHtmlTag -> TypecekTokenTypes.HTML_ATTRIBUTE
                hostKind == TypecekHostKind.Scss && isLikelyStylePropertyName(tokenEnd) -> TypecekTokenTypes.PROPERTY
                else -> TypecekTokenTypes.IDENTIFIER
            }
        }

        tokenEnd = tokenStart + 1
        return when (c) {
            '.' -> TypecekTokenTypes.DOT
            '#', '/', '>', '<', '=', '!', '?', ':', ',', ';', '(', ')', '{', '}', '[', ']', '|', '&', '+', '-', '*', '%' -> TypecekTokenTypes.OPERATOR
            else -> TypecekTokenTypes.TEXT
        }
    }

    private fun readTagToken(): IElementType {
        val c = buffer[tokenStart]
        if (c.isWhitespace()) {
            tokenEnd = tokenStart + 1
            while (tokenEnd < endOffset && buffer[tokenEnd].isWhitespace() && !matches(tokenEnd, "}}")) {
                tokenEnd++
            }
            return TypecekTokenTypes.WHITESPACE
        }

        if (c == '"' || c == '\'') {
            readQuotedString(c)
            return TypecekTokenTypes.STRING
        }

        if (c.isDigit()) {
            tokenEnd = tokenStart + 1
            while (tokenEnd < endOffset && (buffer[tokenEnd].isDigit() || buffer[tokenEnd] == '.')) {
                tokenEnd++
            }
            return TypecekTokenTypes.NUMBER
        }

        if (c.isLetter() || c == '_' || c == '$') {
            tokenEnd = tokenStart + 1
            while (tokenEnd < endOffset) {
                val next = buffer[tokenEnd]
                if (!next.isLetterOrDigit() && next !in setOf('_', '$')) {
                    break
                }
                tokenEnd++
            }
            val value = buffer.subSequence(tokenStart, tokenEnd).toString()
            val previous = previousNonWhitespaceChar(tokenStart)
            return when {
                previous == '#' || previous == '/' || previous == '@' -> TypecekTokenTypes.DIRECTIVE
                previous == '.' -> TypecekTokenTypes.PROPERTY
                value in TYPECEK_KEYWORDS -> TypecekTokenTypes.KEYWORD
                else -> TypecekTokenTypes.IDENTIFIER
            }
        }

        tokenEnd = tokenStart + 1
        return when (c) {
            '.' -> TypecekTokenTypes.DOT
            '#' -> TypecekTokenTypes.TAG_HASH
            '/' -> TypecekTokenTypes.TAG_SLASH
            '>' -> TypecekTokenTypes.TAG_GT
            '!' -> TypecekTokenTypes.TAG_BANG
            '@' -> TypecekTokenTypes.TAG_AT
            '=', '?', ':', ',', '(', ')', '[', ']', '|', '&', '+', '-', '*', '%' -> TypecekTokenTypes.OPERATOR
            else -> TokenType.BAD_CHARACTER
        }
    }

    private fun matches(offset: Int, value: String): Boolean {
        if (offset + value.length > endOffset) return false
        return value.indices.all { buffer[offset + it] == value[it] }
    }

    private fun readQuotedString(quote: Char): IElementType {
        tokenEnd = tokenStart + 1
        while (tokenEnd < endOffset) {
            if (matches(tokenEnd, "{{")) break
            val current = buffer[tokenEnd]
            tokenEnd++
            if (current == quote && buffer.getOrNull(tokenEnd - 2) != '\\') {
                break
            }
        }
        return TypecekTokenTypes.STRING
    }

    private fun CharSequence.getOrNull(index: Int): Char? =
        if (index in 0 until length) this[index] else null

    private fun previousNonWhitespaceChar(offset: Int): Char? {
        var current = offset - 1
        while (current >= startOffset) {
            val char = buffer[current]
            if (!char.isWhitespace()) return char
            current--
        }
        return null
    }

    private fun isLikelyStylePropertyName(offset: Int): Boolean {
        var current = offset
        while (current < endOffset && buffer[current].isWhitespace()) {
            current++
        }
        return current < endOffset && buffer[current] == ':'
    }

    private fun isStyleIdentifierPart(char: Char): Boolean =
        char.isLetterOrDigit() || char == '_' || char == '-'

    companion object {
        private const val STATE_INITIAL = 0
        private const val STATE_TAG = 1
        private const val STATE_HTML_TAG = 2
        private const val STATE_HTML_TAG_NAME = 3

        private val KEYWORDS = setOf(
            "as",
            "async",
            "await",
            "break",
            "case",
            "catch",
            "class",
            "const",
            "continue",
            "default",
            "else",
            "enum",
            "export",
            "extends",
            "false",
            "finally",
            "for",
            "from",
            "function",
            "if",
            "import",
            "in",
            "interface",
            "let",
            "new",
            "null",
            "of",
            "return",
            "static",
            "switch",
            "true",
            "try",
            "type",
            "undefined",
            "var"
        )

        private val TYPECEK_KEYWORDS = setOf(
            "as",
            "else",
            "from",
            "in"
        )
    }
}
