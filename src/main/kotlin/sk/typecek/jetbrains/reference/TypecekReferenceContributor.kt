package sk.typecek.jetbrains.reference

import com.intellij.openapi.util.TextRange
import com.intellij.openapi.vfs.LocalFileSystem
import com.intellij.patterns.PlatformPatterns
import com.intellij.psi.PsiElement
import com.intellij.psi.PsiManager
import com.intellij.psi.PsiReference
import com.intellij.psi.PsiReferenceBase
import com.intellij.psi.PsiReferenceContributor
import com.intellij.psi.PsiReferenceProvider
import com.intellij.psi.PsiReferenceRegistrar
import com.intellij.util.ProcessingContext
import sk.typecek.jetbrains.lang.TypecekFile
import sk.typecek.jetbrains.lang.TypecekTokenTypes
import java.io.File

class TypecekReferenceContributor : PsiReferenceContributor() {
    override fun registerReferenceProviders(registrar: PsiReferenceRegistrar) {
        registrar.registerReferenceProvider(
            PlatformPatterns.psiElement(TypecekTokenTypes.IDENTIFIER)
                .inFile(PlatformPatterns.psiFile(TypecekFile::class.java)),
            TypecekReferenceProvider(),
            PsiReferenceRegistrar.HIGHER_PRIORITY
        )
    }
}

private class TypecekReferenceProvider : PsiReferenceProvider() {
    override fun getReferencesByElement(element: PsiElement, context: ProcessingContext): Array<PsiReference> {
        val file = element.containingFile as? TypecekFile ?: return PsiReference.EMPTY_ARRAY
        val resolver = TypecekReferenceResolver(file) ?: return PsiReference.EMPTY_ARRAY
        if (!resolver.isResolvableToken(element)) return PsiReference.EMPTY_ARRAY
        return arrayOf(TypecekPsiReference(element, resolver))
    }
}

private class TypecekPsiReference(
    element: PsiElement,
    private val resolver: TypecekReferenceResolver
) : PsiReferenceBase<PsiElement>(element, TextRange(0, element.textLength), false) {
    override fun resolve(): PsiElement? = resolver.resolveAt(element.textOffset)
}

internal class TypecekReferenceResolver private constructor(
    private val file: TypecekFile,
    private val templateText: String,
    private val importDirective: ImportDirective,
    private val typeFile: com.intellij.openapi.vfs.VirtualFile,
    private val typeText: String
) {
    fun isResolvableToken(element: PsiElement): Boolean {
        if (!isInsideTypecekTag(element.textOffset)) return false
        val tag = tagAround(element.textOffset) ?: return false
        if (tag.content.trimStart().startsWith("#import")) return true
        return expressionPathAt(element.textOffset) != null
    }

    fun resolve(element: PsiElement): PsiElement? {
        return resolveAt(element.textOffset)
    }

    fun resolveAt(offset: Int): PsiElement? {
        val tag = tagAround(offset) ?: return null
        val target = if (tag.content.trimStart().startsWith("#import")) {
            resolveType(importDirective.typeName)
        } else {
            val path = expressionPathAt(offset) ?: return null
            resolveExpressionPath(path, offset)
        } ?: return null

        val psiFile = PsiManager.getInstance(file.project).findFile(typeFile) ?: return null
        return psiFile.findElementAt(target.offset) ?: psiFile
    }

    fun typeInfoAt(offset: Int): String? {
        val tag = tagAround(offset) ?: return null
        if (tag.content.trimStart().startsWith("#import")) {
            return importDirective.typeName
        }

        val path = expressionPathAt(offset) ?: return null
        if (path.isEmpty()) return null

        val loopVariables = loopVariablesBefore(offset)
        if (path.size == 1 && loopVariables.containsKey(path.first())) {
            return loopVariables[path.first()]
        }

        val rootType = loopVariables[path.first()] ?: importDirective.typeName
        val propertyPath = if (loopVariables.containsKey(path.first())) path.drop(1) else path
        if (propertyPath.isEmpty()) return rootType

        var currentType = rootType
        var lastType: String? = null
        for (property in propertyPath) {
            val propertyTarget = resolveProperty(currentType, property) ?: return null
            lastType = propertyTarget.typeName
            currentType = propertyTarget.typeName?.removeSuffix("[]") ?: currentType
        }
        return lastType
    }

    private fun resolveExpressionPath(path: List<String>, offset: Int): DeclarationTarget? {
        if (path.isEmpty()) return null

        val loopVariables = loopVariablesBefore(offset)
        val rootType = loopVariables[path.first()] ?: importDirective.typeName
        val propertyPath = if (loopVariables.containsKey(path.first())) path.drop(1) else path
        if (propertyPath.isEmpty()) return resolveType(rootType)

        var currentType = rootType
        var target: DeclarationTarget? = null
        for (property in propertyPath) {
            val propertyTarget = resolveProperty(currentType, property) ?: return null
            target = propertyTarget
            currentType = propertyTarget.typeName?.removeSuffix("[]") ?: currentType
        }
        return target
    }

    private fun loopVariablesBefore(offset: Int): Map<String, String> {
        val result = linkedMapOf<String, String>()
        FOR_DIRECTIVE.findAll(templateText.substring(0, offset.coerceAtMost(templateText.length))).forEach { match ->
            val variable = match.groupValues[1]
            val collection = match.groupValues[2]
            val property = resolveProperty(importDirective.typeName, collection)
            val itemType = property?.typeName?.removeSuffix("[]")
            if (!itemType.isNullOrBlank()) result[variable] = itemType
        }
        return result
    }

    private fun resolveType(typeName: String): DeclarationTarget? {
        val regex = Regex("""\b(?:export\s+)?(?:interface|type|class)\s+${Regex.escape(typeName)}\b""")
        val match = regex.find(typeText) ?: return null
        return DeclarationTarget(match.range.last - typeName.length + 1, typeName)
    }

    private fun resolveProperty(typeName: String, propertyName: String): DeclarationTarget? {
        val body = findTypeBody(typeName) ?: return null
        val propertyRegex = Regex("""\b${Regex.escape(propertyName)}\??\s*:\s*([^;\n,}]+)""")
        val match = propertyRegex.find(typeText, body.startOffset) ?: return null
        if (match.range.first > body.endOffset) return null
        return DeclarationTarget(
            offset = match.range.first + match.value.indexOf(propertyName),
            typeName = normalizeTypeName(match.groupValues[1])
        )
    }

    private fun findTypeBody(typeName: String): TextRange? {
        val header = Regex("""\b(?:export\s+)?(?:interface|type|class)\s+${Regex.escape(typeName)}\b[^{=]*[={]""")
            .find(typeText) ?: return null
        val open = typeText.indexOf('{', header.range.first)
        if (open == -1) return null

        var depth = 0
        for (i in open until typeText.length) {
            when (typeText[i]) {
                '{' -> depth++
                '}' -> {
                    depth--
                    if (depth == 0) return TextRange(open + 1, i)
                }
            }
        }
        return null
    }

    private fun normalizeTypeName(typeText: String): String? {
        var value = typeText.trim()
            .removeSuffix(";")
            .removeSuffix(",")
            .trim()

        var isArray = false
        if (value.endsWith("[]")) {
            isArray = true
            value = value.removeSuffix("[]").trim()
        } else {
            val arrayMatch = Regex("""Array<\s*([A-Za-z_$][\w$]*)\s*>""").matchEntire(value)
            if (arrayMatch != null) {
                isArray = true
                value = arrayMatch.groupValues[1]
            }
        }

        val typeName = Regex("""[A-Za-z_$][\w$]*""").find(value)?.value ?: return null
        return if (isArray) "$typeName[]" else typeName
    }

    private fun expressionPathAt(offset: Int): List<String>? {
        val tag = tagAround(offset) ?: return null
        val localOffset = offset - tag.contentStart
        val pathRegex = Regex("""[A-Za-z_$][\w$]*(?:\.[A-Za-z_$][\w$]*)*""")
        val match = pathRegex.findAll(tag.content).firstOrNull { localOffset in it.range } ?: return null
        val matchedPath = tag.content.substring(match.range)
        var relativeStart = match.range.first
        val result = mutableListOf<String>()

        matchedPath.split('.').forEach { segment ->
            val segmentStart = relativeStart
            val segmentEnd = segmentStart + segment.length
            result += segment
            if (localOffset in segmentStart..segmentEnd) {
                return result
            }
            relativeStart = segmentEnd + 1
        }

        return result.takeIf { it.isNotEmpty() }
    }

    private fun isInsideTypecekTag(offset: Int): Boolean = tagAround(offset) != null

    private fun tagAround(offset: Int): TagRange? {
        val open = templateText.lastIndexOf("{{", offset.coerceAtMost(templateText.length))
        if (open == -1) return null
        val close = templateText.indexOf("}}", open + 2)
        if (close == -1 || offset > close) return null
        return TagRange(open + 2, close, templateText.substring(open + 2, close))
    }

    private data class TagRange(val contentStart: Int, val contentEnd: Int, val content: String)
    private data class DeclarationTarget(val offset: Int, val typeName: String?)

    companion object {
        private val IMPORT_DIRECTIVE = Regex("""\{\{#import\s+([A-Za-z_$][\w$]*)\s+from\s+["']([^"']+)["']\s*}}""")
        private val FOR_DIRECTIVE = Regex("""\{\{#for\s+([A-Za-z_$][\w$]*)\s+in\s+([A-Za-z_$][\w$]*)\s*}}""")

        operator fun invoke(file: TypecekFile): TypecekReferenceResolver? {
            val text = file.text
            val match = IMPORT_DIRECTIVE.find(text) ?: return null
            val directive = ImportDirective(match.groupValues[1], match.groupValues[2])
            val typeFile = resolveTypeFile(file, directive.from) ?: return null
            return TypecekReferenceResolver(
                file = file,
                templateText = text,
                importDirective = directive,
                typeFile = typeFile,
                typeText = String(typeFile.contentsToByteArray())
            )
        }

        private fun resolveTypeFile(file: TypecekFile, importPath: String): com.intellij.openapi.vfs.VirtualFile? {
            val templateFile = file.virtualFile ?: return null
            val parentPath = templateFile.parent?.path ?: return null
            val normalized = if (importPath.endsWith(".ts")) importPath else "$importPath.ts"
            val ioFile = File(parentPath, normalized).normalize()
            return LocalFileSystem.getInstance().refreshAndFindFileByIoFile(ioFile)
        }
    }
}

private data class ImportDirective(val typeName: String, val from: String)
