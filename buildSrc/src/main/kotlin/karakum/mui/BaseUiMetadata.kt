package karakum.mui

import java.io.File

internal data class BaseUiMetadata(
    val name: String,
    val file: File,
    val body: String,
)

private enum class MetadataKind(val prefix: String) {
    DATA_ATTRIBUTE("data-"),
    CSS_VARIABLE("--"),
}

private fun metadataKind(name: String): MetadataKind? = when {
    name.endsWith("DataAttributes") -> MetadataKind.DATA_ATTRIBUTE
    name.endsWith("CssVars") || name.endsWith("CssVariables") -> MetadataKind.CSS_VARIABLE
    else -> null
}

/** Only metadata re-exported by enabled public entry points; never scan private parts or .d.mts twins. */
internal fun baseUiMetadata(
    typesDir: File,
    modules: List<BaseUiModule>,
): List<BaseUiMetadata> {
    val root = typesDir.canonicalFile
    val exports = modules.flatMap { module ->
        typesDir.resolve("${module.id}/index.d.ts").baseUiExportHeaders().mapNotNull { header ->
            if (header.take(2) != listOf("*", "as") || header.getOrNull(3) != "from") return@mapNotNull null
            val name = header[2]
            val path = requireNotNull(header.getOrNull(4)) { "Missing Base UI metadata path for $name" }
                .removeSurrounding("\"").removeSurrounding("'")
            val kind = metadataKind(name)
            val sourceName = path.substringAfterLast('/').removeSuffix(".js")
            val sourceKind = metadataKind(sourceName)
            if (kind == null && sourceKind == null) return@mapNotNull null

            require(kind != null && kind == sourceKind) { "Inconsistent Base UI metadata kind: $name from $path" }
            require(path.startsWith(".") && path.endsWith(".js")) { "Unsupported Base UI metadata path: $path" }
            val file = typesDir.resolve(module.id).resolve(path.removeSuffix(".js") + ".d.ts").canonicalFile
            require(file.startsWith(root) && file.isFile) { "Missing or external Base UI metadata file: $file" }
            name to file
        }.toList()
    }

    for ((name, candidates) in exports.groupBy { it.first }) {
        require(candidates.map { it.second }.distinct().size == 1) {
            "Base UI metadata exports collide on $name: ${candidates.map { it.second }.distinct()}"
        }
    }

    // Validate every unique source before returning any declarations. Shared parts may have several
    // public names (SeparatorDataAttributes, MenuSeparatorDataAttributes, OTPFieldSeparatorDataAttributes).
    val parsed = exports.map { it.second }.distinct().associateWith { file ->
        val name = file.name.removeSuffix(".d.ts")
        val source = file.readText()
        val reexport = METADATA_STAR_EXPORT.matchEntire(source)
        if (reexport == null) {
            parseBaseUiMetadata(name, source)
        } else {
            // Autocomplete.Clear has one plain relative re-export, rather than its own constants.
            // Keep this bounded to one metadata file; mixed declarations and re-export chains still
            // fail the parser rather than silently broadening the discovered public API.
            val path = reexport.groupValues[1]
            require(path.startsWith(".") && path.endsWith(".js")) { "Unsupported Base UI metadata re-export: $path" }
            val target = file.parentFile.resolve(path.removeSuffix(".js") + ".d.ts").canonicalFile
            require(target.startsWith(root) && target.isFile && target != file) {
                "Missing, external or recursive Base UI metadata re-export: $target"
            }
            val targetName = target.name.removeSuffix(".d.ts")
            require(metadataKind(targetName) == metadataKind(name)) { "Inconsistent Base UI metadata re-export kind: $name from $path" }
            parseBaseUiMetadata(targetName, target.readText())
        }
    }
    return exports.distinctBy { it.first }.sortedBy { it.first }.map { (name, file) ->
        BaseUiMetadata(name, file, parsed.getValue(file).render(name))
    }
}

private val METADATA_STAR_EXPORT = Regex("""\s*export\s+\*\s+from\s+["']([^"']+)["']\s*;\s*""")

private data class MetadataMember(val name: String, val value: String, val doc: String?)

private data class ParsedMetadata(val doc: String?, val members: List<MetadataMember>) {
    fun render(name: String): String = buildString {
        if (doc != null) appendLine(doc)
        appendLine("object $name {")
        appendLine(members.joinToString("\n\n") { member ->
            val identifier = member.name.let {
                if (it in METADATA_KEYWORDS || '$' in it || it.all { char -> char == '_' }) "`$it`" else it
            }
            listOfNotNull(member.doc, "const val $identifier = \"${member.value}\"").joinToString("\n")
        })
        append("}")
    }
}

private const val METADATA_IDENTIFIER = """[A-Za-z_$][A-Za-z0-9_$]*"""
private const val METADATA_LITERAL = """(["'])([A-Za-z0-9_-]+)\2"""
private val METADATA_CONST = Regex("""export\s+declare\s+const\s+($METADATA_IDENTIFIER)\s*=\s*$METADATA_LITERAL\s*;""")
private val METADATA_ENUM = Regex("""export\s+declare\s+enum\s+($METADATA_IDENTIFIER)\s*\{""")
private val METADATA_ENUM_MEMBER = Regex("""($METADATA_IDENTIFIER)\s*=\s*$METADATA_LITERAL\s*(?:,|(?=}))""")
private val METADATA_TRIVIA = Regex("""\s+|/\*.*?\*/|//[^\r\n]*""", RegexOption.DOT_MATCHES_ALL)

/** Accept exactly the old string enum or the current exported string constants, consuming the whole file. */
private fun parseBaseUiMetadata(name: String, source: String): ParsedMetadata {
    val kind = requireNotNull(metadataKind(name)) { "Unsupported Base UI metadata kind: $name" }
    var cursor = 0
    fun trivia(): String? {
        var doc: String? = null
        while (true) {
            val match = METADATA_TRIVIA.matchAt(source, cursor) ?: break
            if (match.value.startsWith("/**")) doc = match.value
            cursor = match.range.last + 1
        }
        return doc
    }
    fun match(pattern: Regex): MatchResult {
        val result = requireNotNull(pattern.matchAt(source, cursor)) {
            "Unsupported Base UI metadata in $name at offset $cursor: ${source.drop(cursor).take(100)}"
        }
        cursor = result.range.last + 1
        return result
    }

    val members = mutableListOf<MetadataMember>()
    fun member(pattern: Regex, doc: String?) {
        val declaration = match(pattern)
        val memberName = declaration.groupValues[1]
        val value = declaration.groupValues[3]
        require(value.startsWith(kind.prefix) && value.length > kind.prefix.length) {
            "Unexpected ${kind.name.lowercase()} literal '$value' in $name.$memberName"
        }
        require(members.none { it.name == memberName }) { "Duplicate Base UI metadata member: $name.$memberName" }
        members += MetadataMember(memberName, value, doc)
    }

    var doc = trivia()
    val enum = METADATA_ENUM.matchAt(source, cursor)
    val enumDoc = doc.takeIf { enum != null }
    if (enum != null) {
        require(match(METADATA_ENUM).groupValues[1] == name) { "Unexpected Base UI metadata enum name in $name" }
        doc = trivia()
        while (cursor < source.length && source[cursor] != '}') {
            member(METADATA_ENUM_MEMBER, doc)
            doc = trivia()
        }
        match(Regex("""};?"""))
        trivia()
    } else {
        while (cursor < source.length) {
            member(METADATA_CONST, doc)
            doc = trivia()
        }
    }
    require(cursor == source.length && members.isNotEmpty()) { "Empty or unsupported Base UI metadata in $name" }
    return ParsedMetadata(enumDoc, members)
}

private val METADATA_KEYWORDS = setOf(
    "as", "break", "class", "continue", "do", "else", "false", "for", "fun", "if", "in", "interface", "is",
    "null", "object", "package", "return", "super", "this", "throw", "true", "try", "typealias", "typeof", "val",
    "var", "when", "while",
)
