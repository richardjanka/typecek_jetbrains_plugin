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
import sk.typecek.jetbrains.psi.TypecekExpressionPath
import sk.typecek.jetbrains.psi.TypecekImportTag
import java.io.File

class TypecekReferenceContributor : PsiReferenceContributor() {
    override fun registerReferenceProviders(registrar: PsiReferenceRegistrar) {
        val expressionLeafPattern = PlatformPatterns.psiElement(TypecekTokenTypes.IDENTIFIER)
            .withParent(PlatformPatterns.psiElement(TypecekExpressionPath::class.java))
            .inFile(PlatformPatterns.psiFile(TypecekFile::class.java))

        val expressionPathPattern = PlatformPatterns.psiElement(TypecekExpressionPath::class.java)
            .inFile(PlatformPatterns.psiFile(TypecekFile::class.java))

        val importTypeNamePattern = PlatformPatterns.psiElement(TypecekTokenTypes.IDENTIFIER)
            .withParent(PlatformPatterns.psiElement(TypecekImportTag::class.java))
            .inFile(PlatformPatterns.psiFile(TypecekFile::class.java))

        val provider = TypecekReferenceProvider()
        registrar.registerReferenceProvider(expressionLeafPattern, provider, PsiReferenceRegistrar.HIGHER_PRIORITY)
        registrar.registerReferenceProvider(expressionPathPattern, provider, PsiReferenceRegistrar.HIGHER_PRIORITY)
        registrar.registerReferenceProvider(importTypeNamePattern, provider, PsiReferenceRegistrar.HIGHER_PRIORITY)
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
    private val imports: List<ResolvedImport>
) {
    private val primaryImport: ResolvedImport = imports.first()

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
        return if (tag.content.trimStart().startsWith("#import")) {
            val typeName = importTypeNameAt(offset, tag) ?: primaryImport.directive.typeName
            val import = imports.firstOrNull { it.directive.typeName == typeName } ?: return null
            val target = resolveType(typeName, import) ?: return null
            val psiFile = PsiManager.getInstance(file.project).findFile(import.typeFile) ?: return null
            psiFile.findElementAt(target.offset) ?: psiFile
        } else {
            val path = expressionPathAt(offset) ?: return null
            val (target, import) = resolveExpressionPath(path, offset) ?: return null
            val psiFile = PsiManager.getInstance(file.project).findFile(import.typeFile) ?: return null
            psiFile.findElementAt(target.offset) ?: psiFile
        }
    }

    fun typeInfoAt(offset: Int): String? {
        val tag = tagAround(offset) ?: return null
        if (tag.content.trimStart().startsWith("#import")) {
            return importTypeNameAt(offset, tag) ?: primaryImport.directive.typeName
        }

        val path = expressionPathAt(offset) ?: return null
        if (path.isEmpty()) return null

        val loopVariables = loopVariablesBefore(offset)
        if (path.size == 1 && loopVariables.containsKey(path.first())) {
            return loopVariables[path.first()]?.typeName
        }

        val rootBinding = loopVariables[path.first()]
            ?: importBinding(path.first())
            ?: TypeBinding(primaryImport.directive.typeName, primaryImport)
        val propertyPath = if (loopVariables.containsKey(path.first()) || importBinding(path.first()) != null) {
            path.drop(1)
        } else {
            path
        }
        if (propertyPath.isEmpty()) return rootBinding.typeName

        var current = rootBinding
        var lastTypeName: String? = current.typeName
        for (property in propertyPath) {
            val propertyTarget = resolveProperty(current.typeName, property, current.import) ?: return null
            lastTypeName = propertyTarget.typeName
            current = TypeBinding(propertyTarget.typeName?.removeSuffix("[]") ?: current.typeName, current.import)
        }
        return lastTypeName
    }

    private fun resolveExpressionPath(path: List<String>, offset: Int): Pair<DeclarationTarget, ResolvedImport>? {
        if (path.isEmpty()) return null

        val loopVariables = loopVariablesBefore(offset)
        val rootBinding = loopVariables[path.first()]
            ?: importBinding(path.first())
            ?: TypeBinding(primaryImport.directive.typeName, primaryImport)
        val propertyPath = if (loopVariables.containsKey(path.first()) || importBinding(path.first()) != null) {
            path.drop(1)
        } else {
            path
        }
        if (propertyPath.isEmpty()) {
            val target = resolveType(rootBinding.typeName, rootBinding.import) ?: return null
            return target to rootBinding.import
        }

        var current = rootBinding
        var target: DeclarationTarget? = null
        for (property in propertyPath) {
            val propertyTarget = resolveProperty(current.typeName, property, current.import) ?: return null
            target = propertyTarget
            current = TypeBinding(propertyTarget.typeName?.removeSuffix("[]") ?: current.typeName, current.import)
        }
        return target?.let { it to current.import }
    }

    private fun loopVariablesBefore(offset: Int): Map<String, TypeBinding> {
        val result = linkedMapOf<String, TypeBinding>()
        val before = templateText.substring(0, offset.coerceAtMost(templateText.length))
        FOR_DIRECTIVE.findAll(before).forEach { match ->
            val variable = match.groupValues[1]
            val collection = match.groupValues[2]
            val collectionRoot = collection.substringBefore('.')
            val rootBinding = result[collectionRoot]
                ?: importBinding(collectionRoot)
                ?: TypeBinding(primaryImport.directive.typeName, primaryImport)
            val collectionPath = if (collectionRoot == collection) {
                emptyList()
            } else {
                collection.substringAfter('.').split('.')
            }
            val resolvedBinding = resolveCollectionType(rootBinding, collectionPath, collectionRoot)
            val itemType = resolvedBinding?.typeName?.removeSuffix("[]")
            if (!itemType.isNullOrBlank()) {
                result[variable] = TypeBinding(itemType, resolvedBinding.import)
            }
        }
        return result
    }

    private fun resolveCollectionType(
        rootBinding: TypeBinding,
        propertyPath: List<String>,
        rootName: String
    ): TypeBinding? {
        var current: TypeBinding = if (importBinding(rootName) != null && propertyPath.isNotEmpty()) {
            rootBinding
        } else if (importBinding(rootName) != null) {
            return rootBinding
        } else if (propertyPath.isEmpty()) {
            val property = resolveProperty(primaryImport.directive.typeName, rootName, primaryImport) ?: return null
            return TypeBinding(property.typeName ?: return null, primaryImport)
        } else {
            val property = resolveProperty(primaryImport.directive.typeName, rootName, primaryImport) ?: return null
            TypeBinding(property.typeName?.removeSuffix("[]") ?: return null, primaryImport)
        }
        for (segment in propertyPath) {
            val property = resolveProperty(current.typeName, segment, current.import) ?: return null
            current = TypeBinding(property.typeName?.removeSuffix("[]") ?: return null, current.import)
        }
        return current
    }

    private fun importBinding(identifier: String): TypeBinding? =
        imports.firstOrNull { it.directive.typeName == identifier }
            ?.let { TypeBinding(it.directive.typeName, it) }

    private fun importTypeNameAt(offset: Int, tag: TagRange): String? {
        val localOffset = offset - tag.contentStart
        val match = Regex("""#import\s+([A-Za-z_$][\w$]*)""").find(tag.content) ?: return null
        val nameRange = match.groups[1]?.range ?: return null
        return if (localOffset in nameRange) match.groupValues[1] else null
    }

    private fun resolveType(typeName: String, import: ResolvedImport): DeclarationTarget? {
        val regex = Regex("""\b(?:export\s+)?(?:interface|type|class)\s+${Regex.escape(typeName)}\b""")
        val match = regex.find(import.typeText) ?: return null
        return DeclarationTarget(match.range.last - typeName.length + 1, typeName)
    }

    private fun resolveProperty(typeName: String, propertyName: String, import: ResolvedImport): DeclarationTarget? {
        val body = findTypeBody(typeName, import) ?: return null
        val propertyRegex = Regex("""\b${Regex.escape(propertyName)}\??\s*:\s*([^;\n,}]+)""")
        val match = propertyRegex.find(import.typeText, body.startOffset) ?: return null
        if (match.range.first > body.endOffset) return null
        return DeclarationTarget(
            offset = match.range.first + match.value.indexOf(propertyName),
            typeName = normalizeTypeName(match.groupValues[1])
        )
    }

    private fun findTypeBody(typeName: String, import: ResolvedImport): TextRange? {
        val header = Regex("""\b(?:export\s+)?(?:interface|type|class)\s+${Regex.escape(typeName)}\b[^{=]*[={]""")
            .find(import.typeText) ?: return null
        val open = import.typeText.indexOf('{', header.range.first)
        if (open == -1) return null

        var depth = 0
        for (i in open until import.typeText.length) {
            when (import.typeText[i]) {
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
    private data class TypeBinding(val typeName: String, val import: ResolvedImport)

    companion object {
        private val IMPORT_DIRECTIVE = Regex("""\{\{#import\s+([A-Za-z_$][\w$]*)\s+from\s+["']([^"']+)["']\s*}}""")
        private val FOR_DIRECTIVE = Regex("""\{\{#for\s+([A-Za-z_$][\w$]*)\s+in\s+([A-Za-z_$][\w$.]*)\s*}}""")

        operator fun invoke(file: TypecekFile): TypecekReferenceResolver? {
            val text = file.text
            val matches = IMPORT_DIRECTIVE.findAll(text).toList()
            if (matches.isEmpty()) return null

            val resolved = matches.mapNotNull { match ->
                val directive = ImportDirective(match.groupValues[1], match.groupValues[2])
                val typeFile = resolveTypeFile(file, directive.from) ?: return@mapNotNull null
                ResolvedImport(
                    directive = directive,
                    typeFile = typeFile,
                    typeText = String(typeFile.contentsToByteArray())
                )
            }
            if (resolved.isEmpty()) return null

            return TypecekReferenceResolver(
                file = file,
                templateText = text,
                imports = resolved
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

internal data class ImportDirective(val typeName: String, val from: String)
internal data class ResolvedImport(
    val directive: ImportDirective,
    val typeFile: com.intellij.openapi.vfs.VirtualFile,
    val typeText: String
)
