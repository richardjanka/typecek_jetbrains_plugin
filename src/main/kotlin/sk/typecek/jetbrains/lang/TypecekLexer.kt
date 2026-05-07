package sk.typecek.jetbrains.lang

import com.intellij.lexer.LexerBase
import com.intellij.psi.TokenType
import com.intellij.psi.tree.IElementType

class TypecekLexer : LexerBase() {
    private var buffer: CharSequence = ""
    private var startOffset = 0
    private var endOffset = 0
    private var tokenStart = 0
    private var tokenEnd = 0
    private var tokenType: IElementType? = null
    private var inTag = false

    override fun start(buffer: CharSequence, startOffset: Int, endOffset: Int, initialState: Int) {
        this.buffer = buffer
        this.startOffset = startOffset
        this.endOffset = endOffset
        tokenStart = startOffset
        tokenEnd = startOffset
        inTag = initialState == 1
        advance()
    }

    override fun getState(): Int = if (inTag) 1 else 0
    override fun getTokenType(): IElementType? = tokenType
    override fun getTokenStart(): Int = tokenStart
    override fun getTokenEnd(): Int = tokenEnd
    override fun getBufferSequence(): CharSequence = buffer
    override fun getBufferEnd(): Int = endOffset

    override fun advance() {
        tokenStart = tokenEnd
        if (tokenStart >= endOffset) {
            tokenType = null
            return
        }

        if (matches(tokenStart, "{{")) {
            tokenEnd = tokenStart + 2
            tokenType = TypecekTokenTypes.TAG_OPEN
            inTag = true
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
        var i = tokenStart
        while (i < endOffset && !matches(i, "{{")) {
            i++
        }
        tokenEnd = i
        return TypecekTokenTypes.TEXT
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
            val quote = c
            tokenEnd = tokenStart + 1
            while (tokenEnd < endOffset) {
                val current = buffer[tokenEnd]
                tokenEnd++
                if (current == quote && buffer.getOrNull(tokenEnd - 2) != '\\') {
                    break
                }
            }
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
                if (!next.isLetterOrDigit() && next !in setOf('_', '$', '.', '-', ':')) {
                    break
                }
                tokenEnd++
            }
            return TypecekTokenTypes.IDENTIFIER
        }

        tokenEnd = tokenStart + 1
        return when (c) {
            '#', '/', '>', '=', '!', '?', ':', '.', ',', '(', ')', '[', ']', '|', '&', '+', '-', '*', '%' -> TypecekTokenTypes.OPERATOR
            else -> TokenType.BAD_CHARACTER
        }
    }

    private fun matches(offset: Int, value: String): Boolean {
        if (offset + value.length > endOffset) return false
        return value.indices.all { buffer[offset + it] == value[it] }
    }

    private fun CharSequence.getOrNull(index: Int): Char? =
        if (index in 0 until length) this[index] else null
}
