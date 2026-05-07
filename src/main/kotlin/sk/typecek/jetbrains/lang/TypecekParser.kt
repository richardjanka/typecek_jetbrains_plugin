package sk.typecek.jetbrains.lang

import com.intellij.lang.ASTNode
import com.intellij.lang.PsiBuilder
import com.intellij.lang.PsiParser
import com.intellij.psi.tree.IElementType

class TypecekParser : PsiParser {
    override fun parse(root: IElementType, builder: PsiBuilder): ASTNode {
        val rootMarker = builder.mark()
        parseChildren(builder, parentBlock = null)
        rootMarker.done(root)
        return builder.treeBuilt
    }

    private fun parseChildren(builder: PsiBuilder, parentBlock: String?) {
        while (!builder.eof()) {
            if (parentBlock != null && peekIsClosingFor(builder, parentBlock)) return
            parseTopLevelItem(builder)
        }
    }

    private fun parseTopLevelItem(builder: PsiBuilder) {
        when (builder.tokenType) {
            TypecekTokenTypes.TAG_OPEN, TypecekTokenTypes.TAG_OPEN_RAW -> parseTag(builder)
            else -> parseHostText(builder)
        }
    }

    private fun parseHostText(builder: PsiBuilder) {
        val marker = builder.mark()
        var consumed = false
        while (!builder.eof() &&
            builder.tokenType != TypecekTokenTypes.TAG_OPEN &&
            builder.tokenType != TypecekTokenTypes.TAG_OPEN_RAW
        ) {
            builder.advanceLexer()
            consumed = true
        }
        if (consumed) {
            marker.done(TypecekElementTypes.HOST_TEXT)
        } else {
            marker.drop()
            if (!builder.eof()) builder.advanceLexer()
        }
    }

    private fun parseTag(builder: PsiBuilder) {
        val isRaw = builder.tokenType == TypecekTokenTypes.TAG_OPEN_RAW
        val (kind, name) = peekTagKind(builder, isRaw)

        when (kind) {
            TagKind.OPEN_BLOCK -> parseBlockStatement(builder, name ?: "")
            TagKind.CLOSE_BLOCK -> parseSimpleTag(builder, TypecekElementTypes.CLOSE_BLOCK_TAG)
            TagKind.OUTPUT -> parseSimpleTag(
                builder,
                if (isRaw) TypecekElementTypes.RAW_OUTPUT_TAG else TypecekElementTypes.OUTPUT_TAG
            )
            TagKind.PARTIAL -> parseSimpleTag(builder, TypecekElementTypes.PARTIAL_TAG)
            TagKind.COMMENT -> parseSimpleTag(builder, TypecekElementTypes.COMMENT_TAG)
            TagKind.SPECIAL -> parseSimpleTag(builder, TypecekElementTypes.SPECIAL_TAG)
            TagKind.IMPORT -> parseSimpleTag(builder, TypecekElementTypes.IMPORT_TAG)
        }
    }

    private fun peekTagKind(builder: PsiBuilder, isRaw: Boolean): Pair<TagKind, String?> {
        if (isRaw) return TagKind.OUTPUT to null

        val mark = builder.mark()
        try {
            builder.advanceLexer()
            skipWhitespace(builder)
            return when (builder.tokenType) {
                TypecekTokenTypes.TAG_HASH -> {
                    builder.advanceLexer()
                    skipWhitespace(builder)
                    val name = readBareName(builder)
                    if (name == "import") TagKind.IMPORT to name
                    else TagKind.OPEN_BLOCK to name
                }
                TypecekTokenTypes.TAG_SLASH -> {
                    builder.advanceLexer()
                    skipWhitespace(builder)
                    TagKind.CLOSE_BLOCK to readBareName(builder)
                }
                TypecekTokenTypes.TAG_GT -> TagKind.PARTIAL to null
                TypecekTokenTypes.TAG_BANG -> TagKind.COMMENT to null
                TypecekTokenTypes.TAG_AT -> TagKind.SPECIAL to null
                else -> TagKind.OUTPUT to null
            }
        } finally {
            mark.rollbackTo()
        }
    }

    private fun parseBlockStatement(builder: PsiBuilder, blockName: String) {
        if (blockName.isEmpty()) {
            parseSimpleTag(builder, TypecekElementTypes.OPEN_BLOCK_TAG)
            return
        }

        val blockMarker = builder.mark()
        parseSimpleTag(builder, TypecekElementTypes.OPEN_BLOCK_TAG)
        parseChildren(builder, blockName)
        if (peekIsClosingFor(builder, blockName)) {
            parseSimpleTag(builder, TypecekElementTypes.CLOSE_BLOCK_TAG)
            blockMarker.done(TypecekElementTypes.BLOCK_STATEMENT)
        } else {
            blockMarker.drop()
        }
    }

    private fun parseSimpleTag(builder: PsiBuilder, elementType: IElementType) {
        val marker = builder.mark()
        builder.advanceLexer()
        var insideExpression = false
        while (!builder.eof() &&
            builder.tokenType != TypecekTokenTypes.TAG_CLOSE &&
            builder.tokenType != TypecekTokenTypes.TAG_CLOSE_RAW
        ) {
            if (builder.tokenType == TypecekTokenTypes.IDENTIFIER && !insideExpression) {
                parseExpressionPath(builder)
            } else {
                builder.advanceLexer()
            }
        }
        if (builder.tokenType == TypecekTokenTypes.TAG_CLOSE ||
            builder.tokenType == TypecekTokenTypes.TAG_CLOSE_RAW
        ) {
            builder.advanceLexer()
        }
        marker.done(elementType)
    }

    private fun parseExpressionPath(builder: PsiBuilder) {
        val marker = builder.mark()
        builder.advanceLexer()
        while (builder.tokenType == TypecekTokenTypes.DOT) {
            builder.advanceLexer()
            val next = builder.tokenType
            if (next == TypecekTokenTypes.PROPERTY ||
                next == TypecekTokenTypes.IDENTIFIER ||
                next == TypecekTokenTypes.KEYWORD
            ) {
                builder.advanceLexer()
            } else {
                break
            }
        }
        marker.done(TypecekElementTypes.EXPRESSION_PATH)
    }

    private fun peekIsClosingFor(builder: PsiBuilder, expectedName: String): Boolean {
        if (builder.tokenType != TypecekTokenTypes.TAG_OPEN) return false
        val mark = builder.mark()
        try {
            builder.advanceLexer()
            skipWhitespace(builder)
            if (builder.tokenType != TypecekTokenTypes.TAG_SLASH) return false
            builder.advanceLexer()
            skipWhitespace(builder)
            return readBareName(builder) == expectedName
        } finally {
            mark.rollbackTo()
        }
    }

    private fun skipWhitespace(builder: PsiBuilder) {
        while (builder.tokenType == TypecekTokenTypes.WHITESPACE) builder.advanceLexer()
    }

    private fun readBareName(builder: PsiBuilder): String? {
        return when (builder.tokenType) {
            TypecekTokenTypes.DIRECTIVE,
            TypecekTokenTypes.KEYWORD,
            TypecekTokenTypes.IDENTIFIER -> builder.tokenText
            else -> null
        }
    }

    private enum class TagKind {
        OPEN_BLOCK,
        CLOSE_BLOCK,
        OUTPUT,
        PARTIAL,
        COMMENT,
        SPECIAL,
        IMPORT
    }
}
