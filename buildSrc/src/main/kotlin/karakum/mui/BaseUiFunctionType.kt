package karakum.mui

/** Convert Base UI member callbacks without sharing the legacy MUI signature replacements. */
internal fun String.toBaseUiFunctionType(knownTypes: Map<String, String>, optional: Boolean): String? {
    val source = trim()
    if ((!source.startsWith("(") && !source.startsWith("<")) || "=>" !in source) return null
    val type = convertBaseUiCallbackType(source, knownTypes)
    return if (optional) type.nullableCallbackType() else type
}

private fun convertBaseUiCallbackType(source: String, knownTypes: Map<String, String>): String {
    knownTypes[source]?.let { return it }

    val arrow = source.splitBaseUiType("=>", limit = 2) ?: return widenCallbackType(source)
    if (arrow.size == 2) {
        val (parameters, result) = arrow
        val parameterList = parameters.removeSurrounding("(", ")")
        if (parameterList == parameters || result.isEmpty()) return widenCallbackType(source)
        val parts = parameterList.trim().removeSuffix(",").splitBaseUiType(",") ?: return widenCallbackType(source)
        val arguments = mutableListOf<String>()
        for (part in if (parameterList.isBlank()) emptyList() else parts) {
            val match = CALLBACK_PARAMETER.matchEntire(part) ?: return widenCallbackType(source)
            val (name, optional, parameterType) = match.destructured
            // TypeScript's pseudo-parameter gives the receiver type and is not a runtime argument.
            if (name == "this") return widenCallbackType(source)
            val type = convertBaseUiCallbackType(parameterType, knownTypes)
            val label = if (name in KOTLIN_KEYWORDS || name.all { it == '_' }) "`$name`" else name
            arguments += "$label: ${if (optional.isNotEmpty()) type.nullableCallbackType() else type}"
        }
        return "(${arguments.joinToString(", ")})->${convertBaseUiCallbackType(result, knownTypes)}"
    }

    val arms = source.splitBaseUiType("|") ?: return widenCallbackType(source)
    if (arms.size > 1) {
        val (absent, defined) = arms.distinct().partition { it == "null" || it == "undefined" }
        val type = when {
            defined.isEmpty() -> return "Nothing?"
            defined.size == 1 -> convertBaseUiCallbackType(defined.single(), knownTypes)
            defined.toSet() == COLLAPSIBLE_TRIGGER_EVENTS -> "react.dom.events.UIEvent<*, *>"
            else -> return widenCallbackType(source)
        }
        return if (absent.isNotEmpty()) type.nullableCallbackType() else type
    }

    val grouped = source.removeSurrounding("(", ")")
    if (grouped != source) return convertBaseUiCallbackType(grouped.trim(), knownTypes)

    val arrayItem = source.removeSuffix("[]").removePrefix("readonly ")
    if (source.endsWith("[]"))
        return "ReadonlyArray<${convertBaseUiCallbackType(arrayItem.trim(), knownTypes)}>"

    for ((tsType, kotlinType) in CALLBACK_CONTAINERS) {
        val item = source.removeSurrounding("$tsType<", ">")
        if (item != source && item.splitBaseUiType(",")?.size == 1)
            return "$kotlinType<${convertBaseUiCallbackType(item.trim(), knownTypes)}>"
    }

    // The shared member resolver covers primitive, DOM and React type spellings. The namespace
    // adapter has already flattened generated names and supplied overrides for known generics.
    KOTLIN_CALLBACK_TYPES[source]?.let { return it }
    val converted = kotlinType(source, knownTypes = knownTypes)
    if (KOTLIN_CALLBACK_TYPE.matches(converted) && !converted.startsWith("Any? /*") && !converted.startsWith(UNION))
        return converted
    if (CALLBACK_NAMED_TYPE.matches(source))
        return source

    return widenCallbackType(source)
}

private val CALLBACK_PARAMETER = Regex("""([A-Za-z_]\w*)(\?)?\s*:\s*(\S[\s\S]*)""")
private val CALLBACK_NAMED_TYPE = Regex("""[A-Z][A-Za-z_0-9]*""")
private val KOTLIN_CALLBACK_TYPE = Regex("""(?:[A-Za-z_]\w*\.)*[A-Z]\w*(?:<[A-Za-z_0-9.,*?<> ]+>)?\??(?: /\*[\s\S]*\*/)?""")

private val COLLAPSIBLE_TRIGGER_EVENTS = setOf("React.MouseEvent", "React.KeyboardEvent")

private val CALLBACK_CONTAINERS = mapOf(
    "Array" to "ReadonlyArray",
    "ReadonlyArray" to "ReadonlyArray",
    "Promise" to "Promise",
)

private val KOTLIN_CALLBACK_TYPES = mapOf(
    "unknown" to "Any?",
    "undefined" to "Nothing?",
    "never" to "Nothing",
    "Element" to "web.dom.Element",
    "React.SyntheticEvent" to "react.dom.events.SyntheticEvent<*, *>",
    "React.KeyboardEvent" to "react.dom.events.KeyboardEvent<*>",
    "React.FocusEvent" to "react.dom.events.FocusEvent<*>",
)

private val KOTLIN_KEYWORDS = setOf(
    "as", "break", "class", "continue", "do", "else", "false", "for", "fun", "if", "in",
    "interface", "is", "null", "object", "package", "return", "super", "throw", "true", "try",
    "typealias", "typeof", "val", "var", "when", "while",
)

private fun String.nullableCallbackType(): String {
    if (startsWith("("))
        return if (startsWith("((") && endsWith("?")) this else "($this)?"
    if (endsWith("*/"))
        return substringBefore(" /*").nullableCallbackType() + " /*" + substringAfter(" /*")
    return if (endsWith("?") || this == DYNAMIC) this else "$this?"
}

private fun widenCallbackType(source: String): String {
    // Preserve the TypeScript in one Kotlin comment, including when a quoted string contains '*/'.
    val marker = source.replace("/*", "/ *").replace("*/", "* /").replace(Regex("""\s+"""), " ")
    println("Base UI callback type left untranslated, widened: $marker")
    return "Any? /* $marker */"
}

// Tokenize only syntax relevant to boundaries. Delimiters inside objects, tuples, strings, type
// arguments and nested callbacks belong to the value being converted.
private val BASE_UI_TYPE_TOKEN = Regex(
    """=>|/\*[\s\S]*?\*/|//[^\r\n]*|'(?:\\.|[^'\\])*'|"(?:\\.|[^"\\])*"|\x60(?:\\.|[^\x60\\])*\x60|[()<>{}\[\],;|'"`]""",
)
private val TYPE_BRACKETS = mapOf("(" to ")", "<" to ">", "[" to "]", "{" to "}")

internal fun String.splitBaseUiType(separator: String, limit: Int = Int.MAX_VALUE): List<String>? {
    val parts = mutableListOf<String>()
    val brackets = ArrayDeque<String>()
    var start = 0
    for (token in BASE_UI_TYPE_TOKEN.findAll(this)) {
        val value = token.value
        when {
            value in TYPE_BRACKETS -> brackets.addLast(TYPE_BRACKETS.getValue(value))
            value in TYPE_BRACKETS.values -> if (brackets.removeLastOrNull() != value) return null
            value == "'" || value == "\"" || value == "`" -> return null
            value == separator && brackets.isEmpty() && parts.size < limit - 1 -> {
                parts += substring(start, token.range.first).trim()
                start = token.range.last + 1
            }
        }
    }
    if (brackets.isNotEmpty()) return null
    parts += substring(start).trim()
    return parts
}
