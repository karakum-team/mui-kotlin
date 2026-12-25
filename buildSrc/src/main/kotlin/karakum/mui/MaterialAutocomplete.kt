package karakum.mui

// Project the interfaces used by Autocomplete from Material's hook declarations. The legacy
// @mui/base hook is generated separately and has a different prop and callback contract.
internal fun adaptMaterialAutocomplete(component: String, hook: String): String {
    val hookTypes = listOf("UseAutocompleteProps", "FilterOptionsState", "AutocompleteChangeDetails")
    val reasons = listOf("Change", "Close", "HighlightChange", "InputChange")
        .map { "Autocomplete${it}Reason" }
    val hookDeclarations = hookTypes.map { name ->
        val declaration = Regex("(?m)^export interface $name<[^{}]+ \\{\\n[\\s\\S]*?^}")
        requireNotNull(declaration.find(hook)?.value) { "Missing Material useAutocomplete interface $name" }
    }
    val reasonDeclarations = reasons.map { name ->
        val declaration = Regex("(?m)^export type $name = [^;]+;")
        requireNotNull(declaration.find(hook)?.value) { "Missing Material useAutocomplete type $name" }
    }

    val blurOnSelect = Regex("(?m)^  blurOnSelect\\?: (.+) \\| undefined;$").find(hookDeclarations.first())
    requireNotNull(blurOnSelect) { "Missing Material useAutocomplete blurOnSelect union" }
    val props = hookDeclarations.first()
        .replace(blurOnSelect.value, "  blurOnSelect?: AutocompleteBlurOnSelect | undefined;")
        .replace(
            "   */\n  isOptionEqualToValue?:",
            "   * The selection can be an original option, a mapped primitive or free-solo text.\n" +
                    "   */\n  isOptionEqualToValue?:",
        )

    return (listOf(component, props) + hookDeclarations.drop(1) + reasonDeclarations +
            "export type AutocompleteBlurOnSelect = ${blurOnSelect.groupValues[1]};")
        .joinToString("\n\n")
}

private const val RESOLVED_VALUE = "AutocompleteResolvedValue<Value, MappedValue>"
private const val AUTOCOMPLETE_VALUE = "AutocompleteValue<$RESOLVED_VALUE, Multiple, DisableClearable, FreeSolo>"

internal val MATERIAL_AUTOCOMPLETE_KNOWN_TYPES = mapOf(
    "AutocompleteBlurOnSelect" to "AutocompleteBlurOnSelect",
    "AutocompleteValueOrFreeSoloValueMapping<Value, FreeSolo>" to "Value",
    "Value | AutocompleteFreeSoloValueMapping<FreeSolo>" to "Value",
    "AutocompleteValueOrFreeSoloValueMapping<$RESOLVED_VALUE, FreeSolo>" to "Any?",
    "Exclude<MappedValue, undefined>" to "AutocompleteMappedValue",
    // Kotlin cannot derive the shape of these props from the other props on this receiver.
    AUTOCOMPLETE_VALUE to "Any?",
    "AutocompleteRenderValue<$RESOLVED_VALUE, Multiple, FreeSolo>" to "Any",
    "AutocompleteRenderValueGetItemProps<Multiple>" to "AutocompleteRenderValueGetItemProps",
    "AutocompleteOwnerState<Value, Multiple, DisableClearable, FreeSolo, ChipComponent, MappedValue>" to
            "AutocompleteOwnerState<Value>",
    "Multiple" to "Boolean",
    "(more: number) => React.ReactNode" to "(more: Int) -> react.ReactNode",
)

internal fun isMaterialAutocompletePlainObject(name: String): Boolean = name in setOf(
    "AutocompleteChangeDetails",
    "AutocompleteRenderOptionState",
    "FilterOptionsState",
)

// language=kotlin
internal val MATERIAL_AUTOCOMPLETE_EXTENSIONS = """
    /**
     * A unique primitive selected by `getOptionValue`. Use a number or Boolean when free-solo mode
     * reserves strings for text entered by the user.
     */
    sealed /* union */
    external interface AutocompleteMappedValue

    inline fun AutocompleteMappedValue(value: String): AutocompleteMappedValue = unsafeCast(value)
    inline fun AutocompleteMappedValue(value: Int): AutocompleteMappedValue = unsafeCast(value)
    inline fun AutocompleteMappedValue(value: Double): AutocompleteMappedValue = unsafeCast(value)
    inline fun AutocompleteMappedValue(value: Boolean): AutocompleteMappedValue = unsafeCast(value)

    sealed external interface AutocompleteRenderValueGetItemProps {
        /** Gets the props of the sole selected item in single-selection mode. */
        operator fun invoke(): AutocompleteRenderValueItemProps

        /** In multiple-selection mode, pass the selected item's index. */
        operator fun invoke(args: AutocompleteRenderValueItemPropsArgs): AutocompleteRenderValueItemProps
    }

    @JsPlainObject
    external interface AutocompleteRenderValueItemPropsArgs {
        val index: Int?
    }

    /** The React `key` is provided in multiple-selection mode. */
    external interface AutocompleteRenderValueItemProps : react.Props {
        val className: ClassName
        val disabled: Boolean
        @JsName("data-item-index")
        val dataItemIndex: Int
        val tabIndex: Int
        val onDelete: ((event: react.dom.events.SyntheticEvent<*, *>) -> Unit)?
    }
""".trimIndent()
