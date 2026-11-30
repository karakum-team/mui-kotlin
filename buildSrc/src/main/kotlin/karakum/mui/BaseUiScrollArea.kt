package karakum.mui

private val SCROLL_AREA_DATA_TYPES = setOf("HiddenState", "OverflowEdges", "Size", "Coords")
private const val SCROLL_AREA_THRESHOLD = "ScrollAreaOverflowEdgeThreshold"
private const val SCROLL_AREA_THRESHOLD_EDGES = "ScrollAreaOverflowEdgeThresholdEdges"

internal val BASE_UI_SCROLL_AREA_PLAIN_OBJECT_TYPES = SCROLL_AREA_DATA_TYPES + SCROLL_AREA_THRESHOLD_EDGES
internal val BASE_UI_SCROLL_AREA_KNOWN_TYPES =
    (BASE_UI_SCROLL_AREA_PLAIN_OBJECT_TYPES + SCROLL_AREA_THRESHOLD).associateWith { it }

/** Resolves only ScrollArea's public `typeof DEFAULT_*` aliases and its scalar/object threshold. */
internal fun adaptScrollAreaRoot(content: String): String {
    val aliases = Regex("""^export type (\w+) = ([^;]+);$""", RegexOption.MULTILINE)
        .findAll(content).filter { it.groupValues[1] in SCROLL_AREA_DATA_TYPES }.toList()
    require(aliases.map { it.groupValues[1] }.toSet() == SCROLL_AREA_DATA_TYPES && aliases.size == SCROLL_AREA_DATA_TYPES.size) {
        "Missing or unsupported ScrollArea public typeof aliases"
    }

    var adapted = content
    for (alias in aliases) {
        val (name, source) = alias.destructured
        val constant = requireNotNull(Regex("""typeof (DEFAULT_\w+)""").matchEntire(source.trim())) {
            "Unsupported ScrollArea $name alias: $source"
        }.groupValues[1]
        val declaration = Regex("""^declare const $constant: \{(.*?)^};$""", setOf(RegexOption.MULTILINE, RegexOption.DOT_MATCHES_ALL))
            .findAll(content).toList()
        require(declaration.size == 1) { "Missing or unsupported ScrollArea constant shape: $constant" }
        val fields = scrollAreaDataFields(declaration.single().groupValues[1], constant)
        val members = fields.joinToString("\n") { (field, type) -> "  $field: $type;" }
        adapted = adapted.replace(alias.value, "export interface $name {\n$members\n}")
            .replace(declaration.single().value, "")
    }

    val threshold = Regex(
        """overflowEdgeThreshold\?:\s*number\s*\|\s*Partial<\{(.*?)}>\s*\|\s*undefined;""",
        RegexOption.DOT_MATCHES_ALL,
    ).findAll(adapted).toList()
    require(threshold.size == 1) { "Missing or unsupported ScrollArea overflowEdgeThreshold union" }
    val edges = scrollAreaDataFields(threshold.single().groupValues[1], "overflowEdgeThreshold")
    require(edges.all { (_, type) -> type == "number" }) { "Non-numeric ScrollArea overflowEdgeThreshold edge" }
    val members = edges.joinToString("\n") { (field, type) -> "  $field?: $type | undefined;" }
    adapted = adapted.replace(threshold.single().value, "overflowEdgeThreshold?: $SCROLL_AREA_THRESHOLD | undefined;") +
            "\nexport interface $SCROLL_AREA_THRESHOLD_EDGES {\n$members\n}\n"

    return adapted
}

private fun scrollAreaDataFields(body: String, declaration: String): List<Pair<String, String>> {
    val field = Regex("""\s*(\w+):\s*(number|boolean);""")
    val fields = field.findAll(body).toList()
    require(fields.isNotEmpty() && field.replace(body, "").isBlank()) {
        "Unsupported ScrollArea $declaration data shape: $body"
    }
    require(fields.map { it.groupValues[1] }.distinct().size == fields.size) {
        "Duplicate ScrollArea $declaration data field"
    }
    return fields.map { it.groupValues[1] to it.groupValues[2] }
}

// The plain-object arm stays separate from the union: a JsPlainObject hierarchy cannot also contain
// its numeric arm. Both factories preserve the upstream JavaScript value, following SpacingOptions.
internal val BASE_UI_SCROLL_AREA_THRESHOLD = """
sealed /* union */
external interface $SCROLL_AREA_THRESHOLD

inline fun $SCROLL_AREA_THRESHOLD(
value: Double,
): $SCROLL_AREA_THRESHOLD =
unsafeCast(value)

inline fun $SCROLL_AREA_THRESHOLD(
value: $SCROLL_AREA_THRESHOLD_EDGES,
): $SCROLL_AREA_THRESHOLD =
unsafeCast(value)
""".trim()
