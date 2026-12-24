package karakum.mui

import java.io.File

/** Complete the public reason aliases while keeping the existing callback detail interfaces. */
internal fun baseUiEventAliases(
    typesDir: File,
    modules: List<BaseUiModule>,
    aliases: Map<String, String>,
    declaredTypes: Set<String>,
    reasonParts: String,
): String {
    val publicFiles = modules.flatMap { module ->
        val index = typesDir.resolve("${module.id}/index.d.ts")
        EVENT_REASON_TYPE_EXPORT.findAll(index.readText()).map { export ->
            index.parentFile.resolve("${export.groupValues[1]}.d.ts").normalize()
        }.toList()
    }.distinct()
    val publicReasons = eventReasonDeclarations(publicFiles)
    val missing = publicReasons.keys.filterNot { it in declaredTypes }.sorted()
    if (missing.isEmpty()) return ""

    // Menu re-exports this reason through MenuFilterProvider. Its internal target is a source of
    // literals, but is outside the npm public subpath exports.
    val internalFiles = if (publicReasons.values.any { it == FILTER_DROPDOWN_REASON }) {
        listOf(typesDir.resolve("filter-dropdown/root/FilterDropdownRootContext.d.ts"))
    } else emptyList()
    val references = aliases + buildBaseUiAliases(internalFiles)
    val reasonDeclarations = publicReasons + eventReasonDeclarations(internalFiles)

    fun target(name: String): String? {
        val source = requireNotNull(reasonDeclarations[name]) { "Missing Base UI event reason: $name" }
        return (references[source] ?: source).takeIf(EVENT_REASON_NAME::matches)
    }

    fun literalUnion(name: String, visited: Set<String> = emptySet()): String {
        require(name !in visited) { "Circular Base UI event reason alias: ${visited.joinToString(" -> ")} -> $name" }
        val alias = target(name)
        if (alias != null) return literalUnion(alias, visited + name)
        val source = reasonDeclarations.getValue(name)
        return resolveBaseUiReasonAlias(name, source, reasonParts).substringAfter(" = ").removeSuffix(";")
    }

    return missing.joinToString("\n\n") { name ->
        val literals = literalUnion(name)
        val reference = target(name)
        if (reference != null && (reference in publicReasons || reference in declaredTypes)) {
            "typealias $name = $reference"
        } else {
            requireNotNull(convertUnion("$name = $literals")) { "Unsupported Base UI event reason: $name = $literals" }
        }
    }
}

private const val FILTER_DROPDOWN_REASON = "FilterDropdownRoot.ChangeEventReason"

private val EVENT_REASON_TYPE_EXPORT = Regex(
    """^export\s+type\s+\*\s+from\s+["'](\.{1,2}/[^"']+)\.js["']\s*;""",
    RegexOption.MULTILINE,
)
private val EVENT_REASON_NAME = Regex("[A-Z]\\w*EventReason")
private val EVENT_REASON_DECLARATION = Regex(
    """^export\s+type\s+(${EVENT_REASON_NAME.pattern})\s*=\s*([^;]+);""",
    RegexOption.MULTILINE,
)

private fun eventReasonDeclarations(files: List<File>): Map<String, String> = buildMap {
    for (file in files) {
        for (match in EVENT_REASON_DECLARATION.findAll(file.readText())) {
            val (name, source) = match.destructured
            val current = source.split('|').joinToString(" | ") { it.trim().replace(Regex("\\s+"), " ") }
            require(put(name, current) == null) { "Duplicate Base UI event reason: $name ($file)" }
        }
    }
}
