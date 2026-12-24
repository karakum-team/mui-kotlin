package karakum.mui

/**
 * Materialize utility types over known Base UI object declarations before the shared Kotlin
 * converter can widen their inheritance to the full source type.
 */
internal class BaseUiUtilityTypes(
    sources: List<String>,
    private val aliases: Map<String, String>,
) {
    private val declarations = sources.flatMap(::utilityDeclarations).groupBy { it.name }

    fun project(content: String): String {
        val local = utilityDeclarations(content)
        val scope = declarations + local.groupBy { it.name }
        return local.asReversed().fold(content) { source, declaration ->
            // These validated positioners deliberately keep compatible overrides on their shared Kotlin parents.
            val component = declaration.name.removeSuffix("Props")
            if (component != declaration.name && component in CHECKED_BASE_UI_POSITIONERS)
                return@fold source

            val projected = project(declaration, scope) ?: return@fold source
            source.replaceRange(declaration.range, projected)
        }
    }

    private fun project(declaration: UtilityDeclaration, scope: UtilityScope): String? {
        val (name, parameters, parents, body, alias) = declaration
        if (alias != null) {
            if (parameters != null || alias.splitUtilityType('&').none { it.utilityOperator() != null }) return null
            val members = resolve(alias, scope, setOf(name)) ?: return null
            return renderInterface(name, parameters, emptyList(), members.values)
        }

        val (utilities, remaining) = parents.partition { it.utilityOperator() != null }
        if (utilities.isEmpty()) return null

        val own = utilityMembers(body.orEmpty()) ?: return null
        val members = linkedMapOf<String, UtilityMember>()
        for (utility in utilities) {
            val selected = resolve(utility, scope, setOf(name)) ?: return null
            if (!members.mergeInherited(selected, own.keys)) return null
        }
        return renderInterface(name, parameters, remaining, (members + own).values)
    }

    private fun resolve(
        type: String,
        scope: UtilityScope,
        visiting: Set<String>,
    ): UtilityMembers? {
        val terms = type.splitUtilityType('&')
        if (terms.size > 1) {
            val members = linkedMapOf<String, UtilityMember>()
            for (term in terms) {
                val selected = resolve(term, scope, visiting) ?: return null
                if (!members.mergeInherited(selected, emptySet())) return null
            }
            return members
        }
        if (type.startsWith('{') && type.endsWith('}'))
            return utilityMembers(type.substring(1, type.lastIndex))

        val name = type.substringBefore('<').trim()
        val arguments = if ('<' in type) {
            if (!type.endsWith('>')) return null
            type.substringAfter('<').dropLast(1).splitUtilityType(',')
        } else emptyList()
        when (type.utilityOperator()) {
            "Partial" -> {
                val base = arguments.singleOrNull() ?: return null
                return resolve(base, scope, visiting)?.mapValues { (_, member) -> member.copy(optional = true) }
            }
            "Omit", "Pick" -> {
                if (arguments.size != 2) return null
                val selected = utilityKeys(arguments[1]) ?: return null
                val members = resolve(arguments[0], scope, visiting) ?: return null
                return if (name == "Omit") members.filterKeys { it !in selected }
                else members.takeIf { it.keys.containsAll(selected) }?.filterKeys { it in selected }
            }
        }

        val target = aliases[name] ?: name
        if (target in visiting) return null
        val declaration = scope[target]?.singleOrNull() ?: return null
        val bindings = utilityBindings(declaration.parameters, arguments) ?: return null
        val next = visiting + target
        declaration.alias?.let { return resolve(it.bindUtilityTypes(bindings) ?: return null, scope, next) }
        val own = utilityMembers(declaration.body.orEmpty())?.mapValues { (_, member) ->
            member.copy(type = member.type.bindUtilityTypes(bindings) ?: return null)
        } ?: return null
        val members = linkedMapOf<String, UtilityMember>()
        for (parent in declaration.parents) {
            val inherited = resolve(parent.bindUtilityTypes(bindings) ?: return null, scope, next) ?: return null
            if (!members.mergeInherited(inherited, own.keys)) return null
        }
        return members + own
    }
}

private typealias UtilityScope = Map<String, List<UtilityDeclaration>>
private typealias UtilityMembers = Map<String, UtilityMember>

private data class UtilityDeclaration(
    val name: String,
    val parameters: String?,
    val parents: List<String>,
    val body: String?,
    val alias: String?,
    val range: IntRange,
)

private data class UtilityMember(
    val key: String,
    val spelling: String,
    val optional: Boolean,
    val type: String,
    val documentation: String,
    val readOnly: Boolean,
)

private val UTILITY_OPERATOR = Regex("""^(Omit|Pick|Partial)\s*<""")

private fun String.utilityOperator(): String? = UTILITY_OPERATOR.find(this)?.groupValues?.get(1)

private fun utilityKeys(type: String): Set<String>? {
    if (type == "never") return emptySet()
    return type.splitUtilityType('|').map { key ->
        UTILITY_QUOTED_KEY.matchEntire(key)?.groupValues?.get(1) ?: return null
    }.toSet()
}

private val UTILITY_PARAMETER = Regex("""([\w$]+)(?:\s+extends\s+.+)?""", RegexOption.DOT_MATCHES_ALL)

private fun utilityBindings(parameters: String?, arguments: List<String>): Map<String, String>? {
    val declared = parameters?.splitUtilityType(',').orEmpty()
    if (arguments.size > declared.size) return null
    val bindings = linkedMapOf<String, String>()
    for ((index, parameter) in declared.withIndex()) {
        val clauses = parameter.splitUtilityType('=')
        if (clauses.size !in 1..2) return null
        val name = UTILITY_PARAMETER.matchEntire(clauses.first())?.groupValues?.get(1) ?: return null
        val argument = arguments.getOrNull(index) ?: clauses.getOrNull(1)?.bindUtilityTypes(bindings) ?: return null
        if (name != argument) bindings[name] = argument
    }
    return bindings
}

private fun String.bindUtilityTypes(bindings: Map<String, String>): String? {
    if (bindings.isEmpty()) return this
    val tokens = UTILITY_TOKEN.findAll(this).filterNot { it.isUtilityComment() }.toList()
    val replacements = tokens.filterIndexed { index, token ->
        token.value in bindings && tokens.getOrNull(index - 1)?.value != "."
    }
    if (replacements.isEmpty()) return this
    // Declared parameters of nested generic functions and mapped or inferred bindings have their own scope.
    val nestedParameters = tokens.zipWithNext().any { (close, open) -> close.value == ">" && open.value == "(" }
    if (nestedParameters || tokens.any { it.value in setOf("infer", "in") })
        return null
    return replacements.asReversed().fold(this) { text, token ->
        val argument = bindings.getValue(token.value)
        val suffix = substring(token.range.last + 1).trimStart()
        if (suffix.startsWith(':') || suffix.startsWith("?:") || suffix.startsWith('.')) return null
        val value = if (argument.splitUtilityType('|').size > 1 || argument.splitUtilityType('&').size > 1)
            "($argument)"
        else argument
        text.replaceRange(token.range, value)
    }
}

private fun MutableMap<String, UtilityMember>.mergeInherited(
    inherited: UtilityMembers,
    own: Set<String>,
): Boolean {
    for ((key, member) in inherited) {
        if (key in own) continue
        val previous = putIfAbsent(key, member) ?: continue
        if (previous.type != member.type || previous.optional != member.optional || previous.readOnly != member.readOnly)
            return false
    }
    return true
}

private fun renderInterface(
    name: String,
    parameters: String?,
    parents: List<String>,
    members: Collection<UtilityMember>,
): String? {
    // The shared member converter does not interpret a TypeScript readonly property modifier.
    if (members.any { it.readOnly }) return null
    return buildString {
        append("export interface ").append(name)
        if (parameters != null) append('<').append(parameters).append('>')
        if (parents.isNotEmpty()) append(parents.joinToString(", ", " extends "))
        appendLine(" {")
        for (member in members) {
            if (member.documentation.isNotEmpty()) appendLine(member.documentation.prependIndent("  "))
            append("  ").append(member.spelling)
            if (member.optional) append('?')
            append(": ").append(member.type).appendLine(";")
        }
        append('}')
    }
}

private val UTILITY_DECLARATION = Regex("""^export\s+(interface|type)\s+([\w$]+)\b""", RegexOption.MULTILINE)

private fun utilityDeclarations(source: String): List<UtilityDeclaration> =
    UTILITY_DECLARATION.findAll(source).mapNotNull { match ->
        val headerStart = match.range.last + 1
        val isAlias = match.groupValues[1] == "type"
        val delimiter = if (isAlias) "=" else "{"
        val opening = source.topLevelUtilityTokens(headerStart).firstOrNull { it.value == delimiter }
            ?: return@mapNotNull null
        val header = source.substring(headerStart, opening.range.first).trim()
        val parameters = if (header.startsWith('<')) {
            val end = header.topLevelUtilityTokens().firstOrNull { it.value == ">" } ?: return@mapNotNull null
            header.substring(1, end.range.first)
        } else null
        val parentClause = header.drop(parameters?.let { it.length + 2 } ?: 0).trim()
        val parents = when {
            parentClause.isEmpty() -> emptyList()
            !isAlias && parentClause.startsWith("extends ") -> parentClause.removePrefix("extends ").splitUtilityType(',')
            else -> return@mapNotNull null
        }
        val closeAt = if (isAlias) ";" else "}"
        val end = source.topLevelUtilityTokens(opening.range.last + 1).firstOrNull { it.value == closeAt }
            ?: return@mapNotNull null
        val value = source.substring(opening.range.last + 1, end.range.first)
        UtilityDeclaration(
            name = match.groupValues[2],
            parameters = parameters,
            parents = parents,
            body = value.takeUnless { isAlias },
            alias = value.trim().takeIf { isAlias },
            range = match.range.first..end.range.last,
        )
    }.toList()

private val UTILITY_QUOTED_KEY = Regex("""['"]([\w$-]+)['"]""")
private val UTILITY_PROPERTY = Regex("""(readonly\s+)?([\w$]+|'[\w$-]+'|"[\w$-]+")(\?)?\s*:\s*([\s\S]+)""")

private fun utilityMembers(body: String): UtilityMembers? {
    val members = linkedMapOf<String, UtilityMember>()
    for (part in body.splitUtilityType(';', trim = false).filter { it.isNotBlank() }) {
        val start = UTILITY_TOKEN.findAll(part).firstOrNull { !it.isUtilityComment() }?.range?.first ?: continue
        val property = UTILITY_PROPERTY.matchEntire(part.substring(start).trimEnd()) ?: return null
        val (readOnly, spelling, optional, type) = property.destructured
        val key = UTILITY_QUOTED_KEY.matchEntire(spelling)?.groupValues?.get(1) ?: spelling
        val kotlinSpelling = if (spelling.startsWith('"')) "'$key'" else spelling
        val doc = part.substring(0, start).trimIndent().trim()
        val member = UtilityMember(key, kotlinSpelling, optional.isNotEmpty(), type, doc, readOnly.isNotEmpty())
        if (members.putIfAbsent(key, member) != null) return null
    }
    return members
}

private fun String.splitUtilityType(separator: Char, trim: Boolean = true): List<String> = buildList {
    var start = 0
    for (delimiter in topLevelUtilityTokens().filter { it.value.singleOrNull() == separator }) {
        add(substring(start, delimiter.range.first))
        start = delimiter.range.last + 1
    }
    add(substring(start))
}.let { if (trim) it.map(String::trim) else it }

private val UTILITY_TOKEN = Regex(
    """/\*.*?\*/|//[^\r\n]*|'(?:\\.|[^'\\])*'|"(?:\\.|[^"\\])*"|\x60(?:\\.|[^\x60\\])*\x60|[\w$]+|=>|\S""",
    RegexOption.DOT_MATCHES_ALL,
)
private val UTILITY_DELIMITERS = mapOf("<" to ">", "(" to ")", "[" to "]", "{" to "}")

private fun MatchResult.isUtilityComment(): Boolean = value.startsWith("/*") || value.startsWith("//")

/** Scan only the top-level tokens, including the first opening and last closing bracket of each group. */
private fun String.topLevelUtilityTokens(start: Int = 0): Sequence<MatchResult> = sequence {
    val closing = ArrayDeque<String>()
    for (token in UTILITY_TOKEN.findAll(this@topLevelUtilityTokens, start)) {
        if (token.isUtilityComment()) continue
        when {
            token.value == closing.lastOrNull() -> {
                closing.removeLast()
                if (closing.isEmpty()) yield(token)
            }
            else -> {
                if (closing.isEmpty()) yield(token)
                UTILITY_DELIMITERS[token.value]?.let(closing::addLast)
            }
        }
    }
}
