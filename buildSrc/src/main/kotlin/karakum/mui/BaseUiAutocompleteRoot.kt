package karakum.mui

/**
 * Autocomplete selects input text, while its source rows are either leaves or groups. Validate
 * the public overrides and private composed contract before emitting those two Kotlin receivers.
 */
internal fun baseUiAutocompleteRootDeclarations(root: String, ariaCombobox: String, reasonParts: String): String {
    requireComboboxDeclaration(
        root,
        """
        export declare function AutocompleteRoot<Items extends readonly { items: readonly any[]; }[]>(
            props: Omit<AutocompleteRoot.Props<Items[number]['items'][number]>, 'items'> & { items: Items; }
        ): React.JSX.Element;
        """.trimIndent(),
    )
    requireComboboxDeclaration(
        root,
        """
        export declare function AutocompleteRoot<ItemValue>(
            props: Omit<AutocompleteRoot.Props<ItemValue>, 'items'> & { items?: readonly ItemValue[] | undefined; }
        ): React.JSX.Element;
        """.trimIndent(),
    )
    val omitted = listOf(
        "selectionMode", "selectedValue", "defaultSelectedValue", "onSelectedValueChange", "fillInputOnItemPress",
        "itemToStringValue", "isItemEqualToValue", "inputValue", "defaultInputValue", "onInputValueChange",
        "autoComplete", "formAutoComplete", "itemToStringLabel", "inline", "autoHighlight", "keepHighlight",
        "highlightItemOnHover", "actionsRef", "onOpenChange", "openOnInputClick", "form", "items", "filteredItems", "filter",
    ).joinToString(" | ") { "'$it'" }
    requireComboboxMembers(
        root,
        "export interface AutocompleteRootProps<ItemValue> extends Omit<AriaCombobox.Props<ItemValue, 'none'>, $omitted> {",
        AUTOCOMPLETE_PUBLIC_ROOT_MEMBERS,
    )
    requireComboboxMembers(root, "export interface AutocompleteRootState extends AriaComboboxState {", emptyList())
    requireComboboxMembers(root, "export interface AutocompleteRootActions {", listOf("unmount: () => void", "close: () => void"))
    for (name in listOf("ChangeEventReason", "HighlightEventReason", "HighlightEventDetails"))
        requireComboboxDeclaration(root, "export type AutocompleteRoot$name = AriaCombobox.$name;")
    requireComboboxDeclaration(root, "export type AutocompleteRootChangeEventDetails = BaseUIChangeEventDetails<AutocompleteRootChangeEventReason>;")
    requireComboboxMembers(
        root,
        "export type AutocompleteRootOpenChangeEventDetails = AutocompleteRootChangeEventDetails & {",
        listOf("preventUnmountOnClose: () => void"),
    )
    requireComboboxMembers(
        root,
        "export declare namespace AutocompleteRoot {",
        listOf(
            "type Props<ItemValue> = AutocompleteRootProps<ItemValue>",
            "type State = AutocompleteRootState", "type Actions = AutocompleteRootActions",
            "type ChangeEventReason = AutocompleteRootChangeEventReason", "type ChangeEventDetails = AutocompleteRootChangeEventDetails",
            "type OpenChangeEventDetails = AutocompleteRootOpenChangeEventDetails",
            "type HighlightEventReason = AutocompleteRootHighlightEventReason", "type HighlightEventDetails = AutocompleteRootHighlightEventDetails",
        ),
    )
    validateBaseUiAriaComboboxRoot(ariaCombobox, reasonParts)
    return AUTOCOMPLETE_ROOT_DECLARATIONS
}

private val AUTOCOMPLETE_PUBLIC_ROOT_MEMBERS = listOf(
    "form?: string | undefined",
    "items?: readonly ItemValue[] | readonly Group<ItemValue>[] | undefined",
    "filteredItems?: readonly ItemValue[] | readonly Group<ItemValue>[] | undefined",
    "filter?: AriaCombobox.Props<ItemValue, 'none'>['filter'] | undefined",
    "mode?: 'list' | 'both' | 'inline' | 'none' | undefined",
    "inline?: boolean | undefined",
    "autoHighlight?: boolean | 'always' | undefined",
    "keepHighlight?: boolean | undefined",
    "highlightItemOnHover?: boolean | undefined",
    "defaultValue?: AriaCombobox.Props<React.ComponentProps<'input'>['defaultValue'], 'none'>['defaultInputValue'] | undefined",
    "value?: AriaCombobox.Props<React.ComponentProps<'input'>['value'], 'none'>['inputValue'] | undefined",
    "onValueChange?: ((value: string, eventDetails: AutocompleteRootChangeEventDetails) => void) | undefined",
    "submitOnItemClick?: AriaCombobox.Props<ItemValue, 'none'>['submitOnItemClick'] | undefined",
    "itemToStringValue?: ((itemValue: ItemValue) => string) | undefined",
    "actionsRef?: React.RefObject<AutocompleteRootActions | null> | undefined",
    "onOpenChange?: ((open: boolean, eventDetails: AutocompleteRootOpenChangeEventDetails) => void) | undefined",
    "onItemHighlighted?: ((highlightedValue: ItemValue | undefined, eventDetails: AutocompleteRootHighlightEventDetails) => void) | undefined",
    "openOnInputClick?: boolean | undefined",
)

private val AUTOCOMPLETE_ROOT_DECLARATIONS = """
/**
 * Common props for the public [Autocomplete.Root] component reference and typed row receivers.
 * [Item] is a non-null source leaf. The value is input text, independent of the leaf type.
 * Omit [filter] for the built-in matcher; assign `null` to disable filtering.
 */
sealed external interface AutocompleteRootProps<Item : Any> : react.PropsWithChildren {
    var name: String?
    var form: String?
    var id: web.dom.ElementId?
    var required: Boolean?
    var readOnly: Boolean?
    var disabled: Boolean?
    var defaultOpen: Boolean?
    var open: Boolean?
    var onOpenChange: ((open: Boolean, eventDetails: AutocompleteRootOpenChangeEventDetails) -> Unit)?
    var onOpenChangeComplete: ((open: Boolean) -> Unit)?
    var openOnInputClick: Boolean?
    var mode: AutocompleteRootMode?
    var autoHighlight: AutocompleteRootAutoHighlight?
    var keepHighlight: Boolean?
    var highlightItemOnHover: Boolean?
    var loopFocus: Boolean?
    var value: Any? /* string | ReadonlyArray<string> | number */
    var defaultValue: Any? /* string | ReadonlyArray<string> | number */
    var onValueChange: ((value: String, eventDetails: AutocompleteRootChangeEventDetails) -> Unit)?
    var actionsRef: react.RefObject<AutocompleteRootActions>?
    var onItemHighlighted: ((highlightedValue: Item?, eventDetails: AutocompleteRootHighlightEventDetails) -> Unit)?
    var inputRef: react.Ref<web.html.HTMLInputElement>?
    var grid: Boolean?
    var filter: ((item: Item, query: String, itemToString: ((item: Item) -> String)?) -> Boolean)?
    var itemToStringValue: ((itemValue: Item) -> String)?
    var virtualized: Boolean?
    /** Render the list in the page; also set open to keep it visible. */
    var inline: Boolean?
    var modal: Boolean?
    var limit: Int?
    var locale: Any? /* Intl.LocalesArgument */
    var submitOnItemClick: Boolean?
}

/** Flat rows. Omit items while loading, or omit both arrays when rendering items manually. */
external interface AutocompleteFlatRootProps<Item : Any> : AutocompleteRootProps<Item> {
    var items: js.array.ReadonlyArray<Item>?
    var filteredItems: js.array.ReadonlyArray<Item>?
}

/**
 * Grouped rows preserving custom group fields. Assign items explicitly, after any props spreads.
 * A source leaf must not declare the array-valued items field reserved for groups.
 */
external interface AutocompleteGroupedRootProps<Item : Any, Group : AutocompleteGroupData<Item>> : AutocompleteRootProps<Item> {
    var items: js.array.ReadonlyArray<Group>
    var filteredItems: js.array.ReadonlyArray<Group>?
}

sealed /* union */
external interface AutocompleteRootMode {
    companion object {
        @JsValue("list")
        val list: AutocompleteRootMode

        @JsValue("both")
        val both: AutocompleteRootMode

        @JsValue("inline")
        val inline: AutocompleteRootMode

        @JsValue("none")
        val none: AutocompleteRootMode
    }
}

sealed /* union */
external interface AutocompleteRootAutoHighlight {
    companion object {
        @JsRawValue("true")
        val `true`: AutocompleteRootAutoHighlight

        @JsRawValue("false")
        val `false`: AutocompleteRootAutoHighlight

        @JsValue("always")
        val always: AutocompleteRootAutoHighlight
    }
}

typealias AutocompleteRootState = ComboboxRootState

typealias AutocompleteRootChangeEventReason = ComboboxRootChangeEventReason

typealias AutocompleteRootHighlightEventReason = ComboboxRootHighlightEventReason

typealias AutocompleteRootHighlightEventDetails = ComboboxRootHighlightEventDetails

external interface AutocompleteRootActions {
    fun unmount()
    fun close()
}

/** Native cancellable details, mutated in place by cancel() and allowPropagation(). */
external interface AutocompleteRootChangeEventDetails {
    var reason: AutocompleteRootChangeEventReason
    var event: web.events.Event
    var isCanceled: Boolean
    var isPropagationAllowed: Boolean
    var trigger: web.dom.Element?

    fun cancel()
    fun allowPropagation()
}

external interface AutocompleteRootOpenChangeEventDetails : AutocompleteRootChangeEventDetails {
    fun preventUnmountOnClose()
}

/** Groups may extend this plain object with additional metadata, for example a label. */
typealias AutocompleteGroupData<Item> = ComboboxGroupData<Item>

typealias AutocompleteFilter = BaseUiFilter

typealias AutocompleteFilterOptions = BaseUiFilterOptions
""".trimIndent()

/** One type parameter selects flat rows; explicit item and group parameters preserve group metadata. */
internal fun baseUiAutocompleteRootExtensions(): String = listOf(
    Triple("Item : Any", "Flat", "Item"),
    Triple("Item : Any, Group : AutocompleteGroupData<Item>", "Grouped", "Item, Group"),
).joinToString("\n\n") { (parameters, receiver, arguments) ->
    """
    /** Render source rows. Assign arrays inside [block], after any props spreads. */
    context(builder: react.ChildrenBuilder)
    inline fun <$parameters> Autocomplete.Root(crossinline block: Autocomplete${receiver}RootProps<$arguments>.() -> Unit) {
        with(builder) {
            Root<Autocomplete${receiver}RootProps<$arguments>> {
                block()
            }
        }
    }

    /** Create a standalone element with the same typed row receiver as [Autocomplete.Root]. */
    fun <$parameters> Autocomplete.createRoot(
        block: Autocomplete${receiver}RootProps<$arguments>.() -> Unit,
    ): react.ReactElement<Autocomplete${receiver}RootProps<$arguments>> =
        Root.create<Autocomplete${receiver}RootProps<$arguments>>(block)
    """.trimIndent()
}

/** Emitted inside the external Autocomplete namespace; filtering uses source leaves. */
internal fun baseUiAutocompleteNamespaceFunctions(): String = """
/** Match source items with Intl.Collator options. */
fun useFilter(options: AutocompleteFilterOptions = definedExternally): AutocompleteFilter

/** A read-only view of current source rows. Choose the source item or group as T. */
fun <T : Any> useFilteredItems(): js.array.ReadonlyArray<T>
""".trimIndent()

/** Fail closed when the shared hook changes; Autocomplete uses the core filter without selection options. */
internal fun validateBaseUiAutocompleteFunctions(filter: String, filteredItems: String, filterContract: String) {
    requireComboboxDeclaration(filter, "export declare const useCoreFilter: typeof getFilter;")
    requireComboboxDeclaration(filteredItems, "export declare function useFilteredItems<T>(): T[];")
    requireComboboxDeclaration(filterContract, "export declare function getFilter(options?: GetFilterParameters): Filter;")
    requireComboboxMembers(
        filterContract,
        "export interface GetFilterParameters extends Intl.CollatorOptions {",
        listOf("locale?: Intl.LocalesArgument | undefined"),
    )
    requireComboboxMembers(filterContract, "export interface Filter {", listOf("contains", "startsWith", "endsWith").map {
        "$it: <Item>(item: Item, query: string, itemToString?: (item: Item) => string) => boolean"
    })
}
