package karakum.mui

/** Autocomplete shares its filtering implementation, but not Combobox's selection-aware hook. */
internal val BASE_UI_AUTOCOMPLETE_NAMESPACE_EXPORTS = mapOf(
    "useFilter" to "useCoreFilter",
    "useFilteredItems" to "useFilteredItems",
)

/** Both local state families inherit the existing non-plain FieldRootState. */
internal val BASE_UI_AUTOCOMPLETE_FIELD_STATE_PARTS = setOf(
    "AutocompleteInputGroup", "AutocompleteTrigger",
)

/** Validate the string renderer before replacing the union with its typed Kotlin helper. */
internal fun adaptBaseUiAutocompletePart(content: String): String {
    if (Regex("export interface AutocompleteValueProps\\b").containsMatchIn(content)) {
        val callback = "children?: React.ReactNode | ((value: string) => React.ReactNode);"
        require(content.indexOf(callback) >= 0 && content.indexOf(callback) == content.lastIndexOf(callback)) {
            "Unsupported AutocompleteValue children callback: expected $callback"
        }
    }
    return content
}

internal fun baseUiAutocompleteChildrenHelper(componentName: String): String =
    if (componentName != "AutocompleteValue") "" else """
/** Sets the callback arm of `AutocompleteValueProps.children` to render the current input text. */
fun AutocompleteValueProps.children(
block: (value: String) -> react.ReactNode?,
) {
children = unsafeCast<react.ReactNode>(block)
}
""".trim()

/** Preserve the upstream aliases so the shared parts keep their existing Combobox helpers. */
internal fun baseUiAutocompleteTypeAliases(
    module: BaseUiModule,
    declaredTypes: Set<String>,
): String {
    require(module.id == "autocomplete")
    val root = module.parts.single { it.declaredName == "AutocompleteRoot" }.file
    val index = root.parentFile.parentFile.resolve("index.d.ts")
    val sharedParts = module.parts.filter { it.declaredName.startsWith("Combobox") }
    require(sharedParts.size == 15) { "Expected fifteen Autocomplete shared parts, got ${sharedParts.size}" }
    val expected = sharedParts.flatMap { part ->
        listOf("Props", "State").map { suffix -> "Autocomplete${part.alias}$suffix" to "${part.declaredName}$suffix" }
    }.toMap()
    val exports = AUTOCOMPLETE_TYPE_EXPORT.findAll(index.readText()).flatMap { export ->
        val source = index.parentFile.resolve(export.groupValues[2].removeSuffix(".js") + ".d.ts").normalize()
        export.groupValues[1].split(',').mapNotNull { binding ->
            val text = binding.trim()
            if (!text.startsWith("Combobox")) return@mapNotNull null
            val match = requireNotNull(AUTOCOMPLETE_TYPE_BINDING.matchEntire(text)) {
                "Unsupported Autocomplete shared type export: $text"
            }
            val (target, name) = match.destructured
            require(sharedParts.any { it.file == source && target in setOf("${it.declaredName}Props", "${it.declaredName}State") }) {
                "Autocomplete alias source is not its shared part: $name from $source"
            }
            name to target
        }
    }.toList()
    require(exports.size == expected.size && exports.toMap() == expected) {
        "Unsupported Autocomplete shared type aliases: $exports"
    }
    return exports.joinToString("\n\n") { (name, target) ->
        require(target in declaredTypes && name !in declaredTypes) { "Invalid Autocomplete alias: $name = $target" }
        "typealias $name = $target"
    }
}

private val AUTOCOMPLETE_TYPE_EXPORT = Regex("""^export type \{([^}]+)} from "([^"]+)";""", RegexOption.MULTILINE)
private val AUTOCOMPLETE_TYPE_BINDING = Regex("""(Combobox\w+(?:Props|State)) as (Autocomplete\w+(?:Props|State))""")
