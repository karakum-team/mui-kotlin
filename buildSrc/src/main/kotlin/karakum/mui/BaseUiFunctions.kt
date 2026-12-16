package karakum.mui

private val FUNCTION_HEADER = Regex("""(?m)^export\s+declare\s+function\s+(\w+)\b""")
private const val TYPE_NAME = """[A-Za-z_]\w*(?:\.\w+)*"""
private val SIMPLE_SIGNATURE = Regex("""\s*\(([^()]*)\)\s*:\s*($TYPE_NAME)\s*;""")
private val SIMPLE_PARAMETER = Regex("""(\w+)\s*:\s*($TYPE_NAME)""")
private val SIMPLE_PRIMITIVES = setOf("boolean", "string", "number", "void")

internal fun baseUiFunctionNames(content: String): List<String> =
    FUNCTION_HEADER.findAll(content).map { it.groupValues[1] }.distinct().toList()

internal fun isBaseUiFunction(part: BaseUiPart): Boolean {
    val content = part.file.readText()
    val name = part.declaredName
    if (name !in baseUiFunctionNames(content)) return false
    // CSPProvider is declared as a function returning JSX and stays on the FC path.
    val component = Regex("""(?m)^export\s+declare\s+function\s+$name\s*\([^)]*\)\s*:\s*React\.JSX\.Element\s*;""")
    return !component.containsMatchIn(content)
}

/**
 * Outside the validated local star contracts, only required parameters and simple named types are supported.
 * Recognize the name before checking its signature so unsupported overloads stop generation.
 */
internal fun baseUiFunctionDeclaration(
    part: BaseUiPart,
    moduleId: String,
    aliases: Map<String, String>,
    knownTypes: Map<String, String>,
): String {
    val name = part.declaredName
    val location = "Base UI $moduleId.$name"
    require(part.alias == name) { "Unsupported renamed function $location as ${part.alias}" }
    // baseUiMergePropsDeclarations validates all four arities together before emitting this one binding.
    if (moduleId == "merge-props") return baseUiMergePropsFunction(name)

    val content = part.file.readText()
    val header = FUNCTION_HEADER.findAll(content).singleOrNull { it.groupValues[1] == name }
    requireNotNull(header) { "Missing or overloaded function $location" }
    if (moduleId == "use-render") {
        require(name == "useRender") { "Unsupported function $location" }
        // The correlated public API and upstream contract are validated by baseUiUseRenderDeclarations.
        // Keep this single runtime import private to the Kotlin overloads in UseRender.helpers.kt.
        return listOfNotNull(
            extractComponentKDoc(part.file, name),
            "internal external fun useRender(params: UseRenderParameters<*>): react.ReactElement<*>?",
        ).joinToString("\n")
    }
    val signature = SIMPLE_SIGNATURE.matchAt(content, header.range.last + 1)
    requireNotNull(signature) { "Unsupported signature for $location" }

    fun convertType(type: String, parameter: String? = null): String {
        val resolved = aliases[type] ?: type
        // The shared MUI converter also accepts foreign names on suffix alone and widens some
        // MUI-only types to Any. Neither establishes a type for a public Base UI function.
        require(resolved in SIMPLE_PRIMITIVES || resolved in knownTypes) { "Unsupported type '$type' in $location" }
        val result = kotlinType(resolved, parameter, knownTypes)
        require("/*" !in result && result != "Any" && result != "Any?") {
            "Unsupported type '$type' in $location"
        }
        return result
    }

    val (parameters, returnType) = signature.destructured
    val arguments = if (parameters.isBlank()) "" else parameters.trim().removeSuffix(",").split(",")
        .joinToString(", ") { parameter ->
            val match = requireNotNull(SIMPLE_PARAMETER.matchEntire(parameter.trim())) {
                "Unsupported parameter '$parameter' in $location"
            }
            val (argument, type) = match.destructured
            "$argument: ${convertType(type, argument)}"
        }
    val kdoc = extractComponentKDoc(part.file, name)
    return buildString {
        if (moduleId.startsWith("unstable-")) {
            appendLine(kdoc?.removeSuffix("*/")?.trimEnd() ?: "/**")
            appendLine(" * This Base UI API is unstable and may change.")
            appendLine(" */")
        } else if (kdoc != null) appendLine(kdoc)
        append("external fun $name($arguments): ${convertType(returnType)}")
    }
}

/** Only this string union is public from the internal context file. */
internal fun baseUiTextDirection(content: String): String {
    val declaration = Regex("""(?m)^export type TextDirection\s*=\s*('[^'\n]+'(?:\s*\|\s*'[^'\n]+')+)\s*;""")
        .find(content)
    val values = requireNotNull(declaration) { "Missing or unsupported Base UI TextDirection union" }
        .groupValues[1].split('|').joinToString(" | ") { it.trim() }
    return checkNotNull(convertUnion("TextDirection = $values"))
}

/** Name the upstream callback result before shared function-type conversion collapses inline objects. */
internal fun adaptBaseUiMediaQuery(content: String): String {
    val result = Regex("""ssrMatchMedia\?\s*:\s*\(\(query:\s*string\)\s*=>\s*(\{\s*matches:\s*boolean;\s*})""")
        .find(content)?.groups?.get(1)
    requireNotNull(result) { "Missing or unsupported Base UI ssrMatchMedia result" }
    val member = result.value.removeSurrounding("{", "}").trim()
    return content.replaceRange(result.range, "UseMediaQueryResult") +
            "\nexport interface UseMediaQueryResult {\n  $member\n}\n"
}
