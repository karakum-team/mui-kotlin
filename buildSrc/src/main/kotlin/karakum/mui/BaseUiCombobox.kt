package karakum.mui

/** Functions live on the public namespace; their declarations are generated with the root contract. */
internal val BASE_UI_COMBOBOX_NAMESPACE_EXPORTS = mapOf(
    "useFilter" to "useComboboxFilter",
    "useFilteredItems" to "useFilteredItems",
    "createItems" to "createComboboxItems",
)

internal val BASE_UI_COMBOBOX_KNOWN_TYPES = mapOf(
    // Part-level values and rows are deliberately independent of the root's item and selection types.
    "any" to "Any?",
    "readonly any[]" to "js.array.ReadonlyArray<Any?>",
    "(item: any, index: number) => React.ReactNode" to
            "(item: Any?, index: Int) -> react.ReactNode?",
)

/** These four state families inherit the existing non-plain FieldRootState. */
internal val BASE_UI_COMBOBOX_FIELD_STATE_PARTS = setOf(
    "ComboboxInput", "ComboboxInputGroup", "ComboboxTrigger", "ComboboxLabel",
)

/**
 * Check every renderer arm before installing a Kotlin helper over it. List and Value retain their
 * node children through PropsWithChildren; Collection requires the callback itself.
 */
internal fun adaptBaseUiComboboxPart(content: String): String {
    val callbacks = mapOf(
        "ComboboxList" to "children?: React.ReactNode | ((item: any, index: number) => React.ReactNode);",
        "ComboboxCollection" to "children: (item: any, index: number) => React.ReactNode;",
        "ComboboxValue" to "children?: React.ReactNode | ((selectedValue: any) => React.ReactNode);",
    )
    for ((part, callback) in callbacks) {
        if (!Regex("export interface ${part}Props\\b").containsMatchIn(content)) continue
        require(content.indexOf(callback) >= 0 && content.indexOf(callback) == content.lastIndexOf(callback)) {
            "Unsupported $part children callback: expected $callback"
        }
    }
    return content
}

internal fun baseUiComboboxChildrenHelper(componentName: String): String {
    val parameters = when (componentName) {
        "ComboboxList", "ComboboxCollection" -> "item: Any?, index: Int"
        "ComboboxValue" -> "selectedValue: Any?"
        else -> return ""
    }
    val props = "${componentName}Props"
    val assignment = if (componentName == "ComboboxCollection") "block" else "unsafeCast<react.ReactNode>(block)"
    val contract = when (componentName) {
        "ComboboxList" -> "The item is a source row (an item or group), including when a collection projects selection values."
        "ComboboxCollection" -> "The item is a source row, or a group's source item inside [Combobox.Group]."
        else -> "The selected value is independent of the root's Kotlin type and may be a read-only array in multiple mode."
    }
    return """
/**
 * Sets the callback arm of `$props.children`.
 * $contract
 */
fun $props.children(
block: ($parameters) -> react.ReactNode?,
) {
children = $assignment
}
""".trim()
}
