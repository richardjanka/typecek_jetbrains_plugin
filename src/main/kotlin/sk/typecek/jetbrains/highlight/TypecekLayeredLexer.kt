package sk.typecek.jetbrains.highlight

import com.intellij.lexer.Lexer
import com.intellij.lexer.LexerBase
import com.intellij.psi.tree.IElementType
import sk.typecek.jetbrains.lang.TypecekLexer

class TypecekLayeredLexer(
    private val hostLexer: Lexer?,
    private val templateLexer: Lexer = TypecekLexer()
) : LexerBase() {
    private var buffer: CharSequence = ""
    private var startOffset = 0
    private var endOffset = 0
    private var tokenStart = 0
    private var tokenEnd = 0
    private var tokenType: IElementType? = null
    private var activeLexer: Lexer? = null
    private var activeSegmentEnd = 0

    override fun start(buffer: CharSequence, startOffset: Int, endOffset: Int, initialState: Int) {
        this.buffer = buffer
        this.startOffset = startOffset
        this.endOffset = endOffset
        tokenStart = startOffset
        tokenEnd = startOffset
        tokenType = null
        activeLexer = null
        activeSegmentEnd = startOffset
        startNextSegment(startOffset)
    }

    override fun getState(): Int = 0
    override fun getTokenType(): IElementType? = tokenType
    override fun getTokenStart(): Int = tokenStart
    override fun getTokenEnd(): Int = tokenEnd
    override fun getBufferSequence(): CharSequence = buffer
    override fun getBufferEnd(): Int = endOffset

    override fun advance() {
        val lexer = activeLexer
        if (lexer == null) {
            tokenType = null
            return
        }

        lexer.advance()
        if (lexer.tokenType != null) {
            copyTokenFrom(lexer)
            return
        }

        startNextSegment(activeSegmentEnd)
    }

    private fun startNextSegment(offset: Int) {
        if (offset >= endOffset) {
            activeLexer = null
            tokenType = null
            tokenStart = endOffset
            tokenEnd = endOffset
            return
        }

        if (matches(offset, "{{")) {
            val segmentEnd = findTagEnd(offset)
            templateLexer.start(buffer, offset, segmentEnd, 0)
            activeLexer = templateLexer
            activeSegmentEnd = segmentEnd
            copyTokenFrom(templateLexer)
            return
        }

        val segmentEnd = findNextTagOpen(offset)
        val lexer = hostLexer ?: templateLexer
        lexer.start(buffer, offset, segmentEnd, 0)
        activeLexer = lexer
        activeSegmentEnd = segmentEnd
        copyTokenFrom(lexer)
    }

    private fun copyTokenFrom(lexer: Lexer) {
        tokenType = lexer.tokenType
        tokenStart = lexer.tokenStart
        tokenEnd = lexer.tokenEnd
    }

    private fun findNextTagOpen(offset: Int): Int {
        var current = offset
        while (current < endOffset) {
            if (matches(current, "{{")) return current
            current++
        }
        return endOffset
    }

    private fun findTagEnd(offset: Int): Int {
        var current = offset + 2
        while (current < endOffset) {
            if (matches(current, "}}")) return current + 2
            current++
        }
        return endOffset
    }

    private fun matches(offset: Int, value: String): Boolean {
        if (offset + value.length > endOffset) return false
        return value.indices.all { buffer[offset + it] == value[it] }
    }
}
