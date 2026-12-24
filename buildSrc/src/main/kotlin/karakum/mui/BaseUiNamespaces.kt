package karakum.mui

import java.io.File

internal data class BaseUiTypeNamespaceExport(
    val file: File,
    val declaredNamespace: String,
    val publicNamespace: String,
)

/** Only follow type re-exports made by a public entry point or its exported component namespace. */
internal fun baseUiTypeNamespaceExports(typesDir: File, modules: Iterable<BaseUiModule>): List<BaseUiTypeNamespaceExport> {
    val root = typesDir.canonicalFile
    val namespaceNames = mutableMapOf<File, List<String>>()
    return buildList {
        for (module in modules) {
            val index = root.resolve("${module.id}/index.d.ts")
            val indexes = listOfNotNull(index to null, module.namespace?.let { index.resolveSibling("index.parts.d.ts") to it })
            for ((entry, owner) in indexes) {
                val source = baseUiDeclarationTokens(entry.readText()).joinToString(" ")
                for (match in TYPE_NAMESPACE_REEXPORT.findAll(source)) {
                    val (typeOnly, selection, _, path) = match.destructured
                    val wildcard = selection == "*"
                    val named = if (wildcard) emptyList() else selection.removeSurrounding("{", "}").split(',')
                        .map(String::trim).filter { it.isNotEmpty() && (typeOnly.isNotEmpty() || it.startsWith("type ")) }
                        .map { binding ->
                            val selected = requireNotNull(NAMESPACE_REEXPORT_BINDING.matchEntire(binding.removePrefix("type "))) {
                                "Unsupported Base UI type re-export $binding in $entry"
                            }
                            val (declared, public) = selected.destructured
                            declared to public.ifEmpty { declared }
                        }
                    if (named.isEmpty() && !(wildcard && typeOnly.isNotEmpty())) continue

                    require((path.startsWith("./") || path.startsWith("../")) && path.endsWith(".js")) {
                        "Unsupported Base UI type re-export $path in $entry"
                    }
                    val file = entry.parentFile.resolve(path.removeSuffix(".js") + ".d.ts").canonicalFile
                    require(file.startsWith(root) && file.isFile) { "Missing or external Base UI type re-export $path in $entry" }
                    val names = namespaceNames.getOrPut(file) { namespaceBlocks(file.readText()).map { it.name }.distinct() }
                    val bindings = if (wildcard) names.map { it to it } else named.filter { it.first in names }
                    for ((declared, public) in bindings) {
                        add(BaseUiTypeNamespaceExport(file, declared, if (owner == null) public else "$owner.$public"))
                    }
                }
            }
        }
    }.distinct()
}

private val TYPE_NAMESPACE_REEXPORT = Regex("""\bexport\s+(type\s+)?(\*|\{[^}]*})\s+from\s+(['"])([^'"]+)\3\s*;""")
private val NAMESPACE_REEXPORT_BINDING = Regex("""(\w+)(?:\s+as\s+(\w+))?""")

/** Preserve the existing lookup API for transparent aliases. Non-forwarded types carry their arguments. */
internal fun buildBaseUiAliases(
    files: Iterable<File>,
    modules: Iterable<BaseUiModule> = emptyList(),
    typeExports: Iterable<BaseUiTypeNamespaceExport> = emptyList(),
): Map<String, String> {
    val byFile = (files + typeExports.map { it.file }).map { it.canonicalFile }.distinct()
        .associateWith { file -> namespaceBlocks(file.readText()).flatMap { it.aliases().entries }.map { it.toPair() } }
    val aliases = linkedMapOf<String, NamespaceAlias>()
    fun add(reference: String, alias: NamespaceAlias) {
        val previous = aliases.putIfAbsent(reference, alias)
        require(previous == null || previous == alias) { "Conflicting Base UI namespace alias $reference" }
    }
    fun exposed(file: File, declared: String, public: String) {
        val prefix = "$declared."
        byFile[file.canonicalFile].orEmpty().filter { (key, _) -> key.startsWith(prefix) }.forEach { (key, alias) ->
            add("$public.${key.removePrefix(prefix)}", alias)
        }
    }

    for ((_, entries) in byFile) for ((reference, alias) in entries) add(reference, alias)
    for (module in modules) {
        for (part in module.parts) {
            val namespace = module.namespace
            if (namespace != null) exposed(part.file, part.declaredName, "$namespace.${part.alias}")
            else if (part.alias != part.declaredName) exposed(part.file, part.declaredName, part.alias)
        }
    }
    for ((file, declared, public) in typeExports) exposed(file, declared, public)
    return BaseUiNamespaceAliases(aliases)
}

internal fun String.flattenBaseUiNamespaces(aliases: Map<String, String>): String {
    val blocks = namespaceBlocks(this)
    val all = if (aliases is BaseUiNamespaceAliases) aliases.all else aliases.mapValues { (_, target) -> NamespaceAlias(target) }
    val references = blocks.flatMap { it.aliases().entries }.associate { it.toPair() } + all
    val types = blocks.flatMap { block -> block.members.filter { it.kind == "interface" }.map { block.flatName(it.name) } }
    for (type in types) {
        require(types.count { it == type } == 1 && !Regex("""(?m)^export\s+(?:declare\s+)?(?:interface|type|class|enum)\s+$type\b""").containsMatchIn(this)) {
            "Conflicting flattened Base UI namespace interface $type"
        }
    }

    val source = blocks.asReversed().fold(this) { text, block ->
        val locals = block.members.associate { it.name to "${block.name}.${it.name}" }
        val flattened = block.members.filter { it.kind == "interface" }.joinToString("\n") { member ->
            val scoped = locals - member.parameters.map { it.name }.toSet()
            val body = member.body.trimIndent().trim()
            val signature = ("${member.header.trimEnd()} {\n" +
                (if (body.isEmpty()) "" else body.prependIndent("  ") + "\n") + "}")
                .qualifyNamespaceLocals(scoped)
            member.documentation + "export interface ${block.flatName(member.name)}$signature"
        }
        text.replaceRange(block.range, flattened)
    }
    return source.replaceNamespaceAliases(references)
}

private class BaseUiNamespaceAliases(val all: Map<String, NamespaceAlias>) : AbstractMap<String, String>() {
    override val entries: Set<Map.Entry<String, String>> = all.mapNotNull { (name, alias) ->
        val target = alias.forwardTarget ?: alias.namedDefault ?: alias.body.takeIf { alias.parameters == null }
        target?.let { name to it }
    }.toMap().entries
}

private data class NamespaceAlias(
    val body: String,
    val parameters: List<NamespaceParameter>? = null,
    val namedDefault: String? = null,
    val forwardTarget: String? = null,
)
private data class NamespaceParameter(val name: String, val default: String?)
private data class NamespaceMember(
    val kind: String,
    val name: String,
    val header: String,
    val body: String,
    val parameters: List<NamespaceParameter>,
    val documentation: String,
)

private data class NamespaceBlock(val name: String, val members: List<NamespaceMember>, val range: IntRange) {
    fun flatName(member: String): String = name.replaceFirstChar(Char::uppercase) + member.replaceFirstChar(Char::uppercase)

    fun aliases(): Map<String, NamespaceAlias> {
        val locals = members.associate { it.name to "$name.${it.name}" }
        return members.associate { member ->
            val target = if (member.kind == "interface") NamespaceAlias(flatName(member.name))
            else {
                val scope = locals - member.parameters.map { it.name }.toSet()
                val parameters = member.parameters.map { parameter ->
                    parameter.copy(default = parameter.default?.qualifyNamespaceLocals(scope))
                }
                val body = member.body.qualifyNamespaceLocals(scope)
                val reference = QUALIFIED_ALIAS.matchEntire(body)
                val forwarded = reference?.groupValues?.get(2)?.takeIf { it.isNotEmpty() }
                    ?.split(',')?.map(String::trim).orEmpty()
                if (reference != null && forwarded == member.parameters.map { it.name }) {
                    val target = reference.groupValues[1]
                    // Keep the target name for declaration lookups, but use the alias's own
                    // defaults when applying it to a type that omits arguments.
                    if (member.parameters.any { it.default != null })
                        NamespaceAlias(body, parameters, forwardTarget = target)
                    else NamespaceAlias(target)
                } else {
                    // The Form adapter emits this named Kotlin type for the upstream default.
                    val namedDefault = "FormValues".takeIf {
                        name == "Form" && member.name == "Values" && body == it &&
                            member.parameters.singleOrNull() == NamespaceParameter(it, "Record<string, any>")
                    }
                    NamespaceAlias(body, parameters, namedDefault)
                }
            }
            "$name.${member.name}" to target
        }
    }
}

private val QUALIFIED_ALIAS = Regex("""([\w$]+(?:\.[\w$]+)*)(?:\s*<([\w$\s,]+)>)?""")

private fun String.qualifyNamespaceLocals(locals: Map<String, String>): String {
    if (locals.isEmpty()) return this
    val tokens = NamespaceTokens(this)
    require(tokens.tokens.indices.none { tokens[it] == ">" && tokens[it + 1] == "(" }) {
        "Unsupported nested generic signature in Base UI namespace member: $this"
    }
    return tokens.tokens.indices.reversed().fold(this) { text, index ->
        val token = tokens.tokens[index]
        val target = locals[token.value] ?: return@fold text
        if (tokens[index - 1] == "." || tokens[index + 1] in setOf(".", ":", "?")) return@fold text
        text.replaceRange(token.range, target)
    }
}

private fun String.replaceNamespaceAliases(
    aliases: Map<String, NamespaceAlias>,
    visiting: Set<String> = emptySet(),
): String {
    if (aliases.isEmpty()) return this
    val source = NamespaceTokens(this)
    return buildString {
        var from = 0
        var index = 0
        while (index < source.tokens.size) {
            var end = index + 1
            while (source[end] == "." && NAMESPACE_IDENTIFIER.matches(source[end + 1].orEmpty())) end += 2
            val reference = source.tokens.subList(index, end).joinToString("") { it.value }
            val alias = aliases[reference]
            if (alias == null) {
                index = end
                continue
            }

            require(reference !in visiting) { "Cyclic Base UI namespace alias $reference" }
            val scope = visiting + reference
            val parameters = alias.parameters
            val replacement = if (parameters == null) alias.body.replaceNamespaceAliases(aliases, scope)
            else if (source[end] != "<" && alias.namedDefault != null) alias.namedDefault
            else {
                val arguments = if (source[end] == "<") {
                    val close = source.endOfGroup(end)
                    source.split(end + 1, close, ",").also { end = close + 1 }
                } else emptyList()
                require(arguments.size <= parameters.size) { "Unexpected type arguments for Base UI namespace alias $reference" }
                val bindings = linkedMapOf<String, String>()
                for ((position, parameter) in parameters.withIndex()) {
                    val argument = arguments.getOrNull(position)?.replaceNamespaceAliases(aliases, visiting)
                        ?: parameter.default?.qualifyNamespaceLocals(bindings)
                        ?: error("Missing type argument ${parameter.name} for Base UI namespace alias $reference")
                    val nested = NamespaceTokens(argument).hasTypeOperator()
                    bindings[parameter.name] = if (nested) "($argument)" else argument
                }
                val type = alias.body.qualifyNamespaceLocals(bindings).replaceNamespaceAliases(aliases, scope)
                if (source[end] == "[" || source[end] == "&" || source[index - 1] == "&") "($type)" else type
            }
            val token = source.tokens[index]
            append(this@replaceNamespaceAliases, from, token.range.first)
            append(replacement)
            from = source.tokens[end - 1].range.last + 1
            index = end
        }
        append(this@replaceNamespaceAliases, from, this@replaceNamespaceAliases.length)
    }
}

private fun namespaceBlocks(source: String): List<NamespaceBlock> {
    val tokens = NamespaceTokens(source)
    return buildList {
        var index = 0
        while (index < tokens.tokens.size) {
            if (tokens[index] == "{") {
                index = tokens.endOfGroup(index) + 1
                continue
            }
            if (tokens[index] != "export") {
                index++
                continue
            }
            val start = index++
            if (tokens[index] == "declare") index++
            if (tokens[index] != "namespace") continue
            val name = tokens[index + 1].orEmpty()
            val open = index + 2
            require(NAMESPACE_IDENTIFIER.matches(name) && tokens[open] == "{") { "Unsupported Base UI namespace $name" }
            val close = tokens.endOfGroup(open)
            add(NamespaceBlock(name, tokens.members(name, open, close), tokens.tokens[start].range.first..tokens.tokens[close].range.last))
            index = close + 1
        }
    }
}

private val NAMESPACE_IDENTIFIER = Regex("""[A-Za-z_$][\w$]*""")
private val NAMESPACE_LEXER = Regex(
    """/\*.*?\*/|//[^\r\n]*|'(?:\\.|[^'\\])*'|"(?:\\.|[^"\\])*"|\x60(?:\\.|[^\x60\\])*\x60|[\w$]+|=>|\S""",
    RegexOption.DOT_MATCHES_ALL,
)
private val NAMESPACE_GROUPS = mapOf("{" to "}", "(" to ")", "[" to "]", "<" to ">")

private class NamespaceTokens(private val source: String) {
    val tokens = NAMESPACE_LEXER.findAll(source)
        .filterNot { it.value.startsWith("/*") || it.value.startsWith("//") }.toList()

    operator fun get(index: Int): String? = tokens.getOrNull(index)?.value

    fun endOfGroup(start: Int): Int {
        val closing = ArrayDeque<String>()
        closing.addLast(NAMESPACE_GROUPS.getValue(tokens[start].value))
        for (index in start + 1 until tokens.size) {
            val token = tokens[index].value
            if (token == closing.last()) {
                closing.removeLast()
                if (closing.isEmpty()) return index
            } else {
                NAMESPACE_GROUPS[token]?.let(closing::addLast)
            }
        }
        error("Unclosed Base UI declaration near ${source.substring(tokens[start].range.first).take(60)}")
    }

    private fun next(start: Int, end: Int, delimiters: Set<String>): Int {
        var index = start
        while (index < end) {
            val token = tokens[index].value
            if (token in delimiters) return index
            index = if (token in NAMESPACE_GROUPS) endOfGroup(index) + 1 else index + 1
        }
        return end
    }

    fun split(start: Int, end: Int, delimiter: String): List<String> = buildList {
        var index = start
        while (index < end) {
            val following = next(index, end, setOf(delimiter))
            add(slice(index, following))
            index = following + 1
        }
    }

    private fun slice(start: Int, end: Int): String =
        if (start < end) source.substring(tokens[start].range.first, tokens[end - 1].range.last + 1) else ""

    fun hasTypeOperator(): Boolean = next(0, tokens.size, setOf("|", "&", "=>")) < tokens.size

    private fun parameters(start: Int, end: Int): List<NamespaceParameter> = split(start, end, ",").map { clause ->
        val declaration = NamespaceTokens(clause)
        val name = declaration[0].orEmpty()
        require(NAMESPACE_IDENTIFIER.matches(name)) { "Unsupported Base UI namespace parameter $clause" }
        val default = declaration.next(1, declaration.tokens.size, setOf("=")) + 1
        NamespaceParameter(name, declaration.slice(default, declaration.tokens.size).ifEmpty { null })
    }

    fun members(namespace: String, open: Int, close: Int): List<NamespaceMember> = buildList {
        var index = open + 1
        var previous = open
        while (index < close) {
            val documentation = source.substring(tokens[previous].range.last + 1, tokens[index].range.first).trimIndent().trim()
            if (this@NamespaceTokens[index] == "export") index++
            val kind = this@NamespaceTokens[index++].orEmpty()
            val name = this@NamespaceTokens[index++].orEmpty()
            require(kind in setOf("type", "interface") && NAMESPACE_IDENTIFIER.matches(name)) {
                "Unsupported Base UI namespace member $namespace.$name ($kind)"
            }
            require(none { it.name == name }) { "Duplicate Base UI namespace member $namespace.$name" }
            val nameEnd = tokens[index - 1].range.last + 1
            val parameterNames = if (this@NamespaceTokens[index] == "<") {
                val end = endOfGroup(index)
                parameters(index + 1, end).also { index = end + 1 }
            } else emptyList()
            val delimiter = if (kind == "type") "=" else "{"
            val begin = next(index, close, setOf(delimiter, ";"))
            require(this@NamespaceTokens[begin] == delimiter) { "Unsupported Base UI namespace member $namespace.$name" }
            val end = if (kind == "type") next(begin + 1, close, setOf(";")) else endOfGroup(begin)
            require(end < close) { "Unterminated Base UI namespace member $namespace.$name" }
            val header = source.substring(nameEnd, tokens[begin].range.first)
            val body = source.substring(tokens[begin].range.last + 1, tokens[end].range.first)
            add(NamespaceMember(kind, name, header, if (kind == "type") body.trim() else body, parameterNames,
                if (documentation.isEmpty()) "" else "$documentation\n"))
            if (this@NamespaceTokens[end + 1] == ";") index = end + 2 else index = end + 1
            previous = index - 1
        }
    }
}
