package karakum.mui

/**
 * Combobox has independent source-item, selection-value and top-level-row types. Its conditional
 * selection mode and private AriaCombobox parent cannot be represented by the shared converter.
 * Validate the complete composed surface before emitting the bounded Kotlin receivers below.
 */
internal fun baseUiComboboxRootDeclarations(root: String, ariaCombobox: String, reasonParts: String): String {
    requireComboboxDeclaration(
        root,
        "export declare function ComboboxRoot<Value, Multiple extends boolean | undefined = false, Item = Value>(props: ComboboxRoot.Props<Value, Multiple, Item>): React.JSX.Element;"
    )
    requireComboboxDeclaration(root, "type ModeFromMultiple<Multiple extends boolean | undefined> = Multiple extends true ? 'multiple' : 'single';")
    requireComboboxDeclaration(root, "type ComboboxInputValue<Value, Multiple extends boolean | undefined> = Multiple extends true ? readonly Value[] : Value;")
    requireComboboxDeclaration(root, "type ComboboxOutputValue<Value, Multiple extends boolean | undefined> = Multiple extends true ? Value[] : Value;")

    val omitted = listOf(
        "fillInputOnItemPress", "autoComplete", "formAutoComplete", "submitOnItemClick", "autoHighlight",
        "keepHighlight", "highlightItemOnHover", "itemToStringLabel", "itemToStringValue", "isItemEqualToValue",
        "selectionMode", "defaultSelectedValue", "selectedValue", "onSelectedValueChange", "actionsRef",
        "onOpenChange", "onInputValueChange", "onItemHighlighted",
    ).joinToString(" | ") { "'$it'" }
    requireComboboxMembers(
        root,
        "export type ComboboxRootProps<Value, Multiple extends boolean | undefined = false, Item = Value> = Omit<AriaCombobox.Props<Value, ModeFromMultiple<Multiple>, Item>, $omitted> & {",
        COMBOBOX_PUBLIC_ROOT_MEMBERS,
    )
    requireComboboxMembers(root, "export interface ComboboxRootState extends AriaComboboxState {", emptyList())
    for (name in listOf("Actions", "OpenChangeEventDetails", "ChangeEventReason", "ChangeEventDetails", "HighlightEventReason", "HighlightEventDetails"))
        requireComboboxDeclaration(root, "export type ComboboxRoot$name = AriaCombobox.$name;")
    requireComboboxMembers(
        root, "export declare namespace ComboboxRoot {",
        listOf(
            "type Props<Value, Multiple extends boolean | undefined = false, Item = Value> = ComboboxRootProps<Value, Multiple, Item>",
            "type State = ComboboxRootState", "type Actions = ComboboxRootActions",
            "type ChangeEventReason = ComboboxRootChangeEventReason", "type ChangeEventDetails = ComboboxRootChangeEventDetails",
            "type OpenChangeEventDetails = ComboboxRootOpenChangeEventDetails",
            "type HighlightEventReason = ComboboxRootHighlightEventReason", "type HighlightEventDetails = ComboboxRootHighlightEventDetails",
        ),
    )
    val (changeReason, highlightReason) = validateBaseUiAriaComboboxRoot(ariaCombobox, reasonParts)
    return listOf(COMBOBOX_ROOT_DECLARATIONS, changeReason, highlightReason).joinToString("\n\n")
}

/** Validate the private contract shared by the public Combobox and Autocomplete roots. */
internal fun validateBaseUiAriaComboboxRoot(ariaCombobox: String, reasonParts: String): Pair<String, String> {
    requireComboboxMembers(
        ariaCombobox,
        "interface ComboboxRootProps<ItemValue, Item = ItemValue> {",
        COMBOBOX_ARIA_ROOT_MEMBERS,
    )
    requireComboboxMembers(
        ariaCombobox,
        "export type AriaComboboxProps<Value, Mode extends SelectionMode = 'none', Item = Value> = ComboboxRootProps<Value, Item> & {",
        listOf(
            "selectionMode: Mode",
            "selectedValue?: ComboboxItemValueType<Value, Mode> | undefined",
            "defaultSelectedValue?: ComboboxItemValueType<Value, Mode> | null | undefined",
            "onSelectedValueChange?: ((value: ComboboxItemValueType<Value, Mode>, eventDetails: AriaCombobox.ChangeEventDetails) => void) | undefined",
        ),
    )
    requireComboboxDeclaration(ariaCombobox, "type SelectionMode = 'single' | 'multiple' | 'none';")
    requireComboboxDeclaration(ariaCombobox, "type ComboboxItemValueType<ItemValue, Mode extends SelectionMode> = Mode extends 'multiple' ? ItemValue[] : ItemValue;")
    requireComboboxDeclaration(ariaCombobox, "type Props<Value, Mode extends SelectionMode = 'none', Item = Value> = AriaComboboxProps<Value, Mode, Item>;")
    requireComboboxDeclaration(ariaCombobox, "type State = AriaComboboxState;")
    requireComboboxMembers(ariaCombobox, "export interface AriaComboboxState {", emptyList())
    requireComboboxMembers(ariaCombobox, "interface Actions {", listOf("unmount: () => void", "close: () => void"))
    requireComboboxMembers(
        ariaCombobox, "type HighlightEventDetails = BaseUIHighlightEventDetails<HighlightEventReason, {", listOf("index: number"),
    )
    requireComboboxDeclaration(ariaCombobox, "type HighlightEventDetails = BaseUIHighlightEventDetails<HighlightEventReason, { index: number; }>;")
    requireComboboxMembers(
        ariaCombobox, "type OpenChangeEventDetails = ChangeEventDetails & {", listOf("preventUnmountOnClose: () => void"),
    )
    requireComboboxMembers(
        ariaCombobox, "type ChangeEventDetails = BaseUIChangeEventDetails<ChangeEventReason> & {", listOf("isItemPress?: boolean | undefined"),
    )
    val changeReason = comboboxReason(
        "ChangeEventReason", ariaCombobox, reasonParts,
        listOf(
            "triggerPress",
            "inputPress",
            "outsidePress",
            "itemPress",
            "closePress",
            "escapeKey",
            "listNavigation",
            "focusOut",
            "inputChange",
            "inputClear",
            "clearPress",
            "chipRemovePress",
            "cancelOpen",
            "imperativeAction",
            "none"
        ),
    )
    val highlightReason = comboboxReason("HighlightEventReason", ariaCombobox, reasonParts, listOf("keyboard", "pointer", "none"))
    return changeReason to highlightReason
}

private fun comboboxSource(content: String): String = content
    .replace(Regex("/\\*[\\s\\S]*?\\*/"), "")
    .replace(Regex("(?m)//[^\\n]*"), "")

private fun comboboxCanonical(content: String): String = comboboxSource(content).replace(Regex("\\s+"), "")

internal fun requireComboboxDeclaration(content: String, declaration: String) {
    val source = comboboxCanonical(content)
    val expected = comboboxCanonical(declaration)
    val first = source.indexOf(expected)
    require(first >= 0 && source.lastIndexOf(expected) == first) { "Unsupported Combobox declaration: $declaration" }
}

internal fun requireComboboxMembers(content: String, header: String, declarations: List<String>) {
    val source = comboboxCanonical(content)
    val expectedHeader = comboboxCanonical(header)
    val start = source.indexOf(expectedHeader)
    require(start >= 0 && source.lastIndexOf(expectedHeader) == start) { "Unsupported Combobox declaration: $header" }
    val bodyStart = start + expectedHeader.length
    var depth = 1
    var end = bodyStart
    while (depth != 0 && end < source.length) {
        when (source[end]) {
            '{' -> depth++
            '}' -> depth--
        }
        end++
    }
    require(depth == 0) { "Unclosed Combobox declaration: $header" }
    val members = source.substring(bodyStart, end - 1).split(';').filter(String::isNotEmpty)
    val expected = declarations.map(::comboboxCanonical)
    require(members.size == expected.size && members.toSet() == expected.toSet()) {
        "Unsupported Combobox members in $header: $members"
    }
}

private fun comboboxReason(name: String, aria: String, reasonParts: String, expected: List<String>): String {
    val matches = Regex("type $name = ([^;]+);").findAll(comboboxSource(aria)).toList()
    require(matches.size == 1) { "Missing Combobox $name" }
    val reason = matches.single().groupValues[1]
    require(reason.split('|').map(String::trim) == expected.map { "typeof REASONS.$it" }) { "Unsupported Combobox $name: $reason" }
    val declaration = resolveBaseUiReasonAlias("ComboboxRoot$name", reason, reasonParts)
    return requireNotNull(convertUnion(declaration.removePrefix("export type ").removeSuffix(";")))
}

private val COMBOBOX_PUBLIC_ROOT_MEMBERS = listOf(
    "multiple?: Multiple | undefined",
    "autoComplete?: string | undefined",
    "autoHighlight?: boolean | undefined",
    "highlightItemOnHover?: boolean | undefined",
    "itemToStringLabel?: ((itemValue: Value) => string) | undefined",
    "itemToStringValue?: ((itemValue: Value) => string) | undefined",
    "isItemEqualToValue?: ((itemValue: Value, value: Value) => boolean) | undefined",
    "defaultValue?: ComboboxInputValue<Value, Multiple> | null | undefined",
    "actionsRef?: React.RefObject<ComboboxRoot.Actions | null> | undefined",
    "onOpenChange?: ((open: boolean, eventDetails: ComboboxRoot.OpenChangeEventDetails) => void) | undefined",
    "onInputValueChange?: ((inputValue: string, eventDetails: ComboboxRoot.ChangeEventDetails) => void) | undefined",
    "onItemHighlighted?: ((highlightedValue: Value | undefined, eventDetails: ComboboxRoot.HighlightEventDetails) => void) | undefined",
    "value?: ComboboxInputValue<Value, Multiple> | null | undefined",
    "onValueChange?: ((value: ComboboxOutputValue<Value, Multiple> | (Multiple extends true ? never : null), eventDetails: ComboboxRoot.ChangeEventDetails) => void) | undefined",
)

private val COMBOBOX_ARIA_ROOT_MEMBERS = listOf(
    "children?: React.ReactNode", "name?: string | undefined", "form?: string | undefined", "id?: string | undefined",
    "required?: boolean | undefined", "readOnly?: boolean | undefined", "disabled?: boolean | undefined",
    "defaultOpen?: boolean | undefined", "open?: boolean | undefined",
    "onOpenChange?: ((open: boolean, eventDetails: AriaCombobox.OpenChangeEventDetails) => void) | undefined",
    "onOpenChangeComplete?: ((open: boolean) => void) | undefined", "openOnInputClick?: boolean | undefined",
    "autoHighlight?: boolean | 'always' | undefined", "keepHighlight?: boolean | undefined",
    "highlightItemOnHover?: boolean | undefined", "loopFocus?: boolean | undefined",
    "inputValue?: React.ComponentProps<'input'>['value'] | undefined",
    "onInputValueChange?: ((value: string, eventDetails: AriaCombobox.ChangeEventDetails) => void) | undefined",
    "defaultInputValue?: React.ComponentProps<'input'>['defaultValue'] | undefined",
    "actionsRef?: React.RefObject<AriaCombobox.Actions | null> | undefined",
    "onItemHighlighted?: ((itemValue: ItemValue | undefined, eventDetails: AriaCombobox.HighlightEventDetails) => void) | undefined",
    "inputRef?: React.Ref<HTMLInputElement> | undefined", "grid?: boolean | undefined",
    "items?: readonly any[] | readonly Group<any>[] | ComboboxItemCollection<Item, ItemValue> | undefined",
    "filteredItems?: readonly Item[] | readonly Group<Item>[] | undefined",
    "filter?: null | ((item: Item, query: string, itemToString?: (item: Item) => string) => boolean) | undefined",
    "itemToStringLabel?: ((itemValue: ItemValue) => string) | undefined",
    "itemToStringValue?: ((itemValue: ItemValue) => string) | undefined",
    "isItemEqualToValue?: ((itemValue: ItemValue, value: ItemValue) => boolean) | undefined",
    "virtualized?: boolean | undefined", "inline?: boolean | undefined", "modal?: boolean | undefined", "limit?: number | undefined",
    "autoComplete?: 'list' | 'both' | 'inline' | 'none' | undefined", "formAutoComplete?: string | undefined",
    "locale?: Intl.LocalesArgument | undefined", "submitOnItemClick?: boolean | undefined", "fillInputOnItemPress?: boolean | undefined",
)

private val COMBOBOX_ROOT_DECLARATIONS = """
/**
 * Props shared by all Combobox modes. [Item] is the source object and [Value] is the selection value.
 * Omit [filter] for the built-in matcher; assign `null` to disable filtering.
 */
external interface ComboboxRootCommonProps<Item : Any, Value : Any> : react.PropsWithChildren {
    var name: String?
    var form: String?
    var id: web.dom.ElementId?
    var required: Boolean?
    var readOnly: Boolean?
    var disabled: Boolean?
    var defaultOpen: Boolean?
    var open: Boolean?
    var onOpenChange: ((open: Boolean, eventDetails: ComboboxRootOpenChangeEventDetails) -> Unit)?
    var onOpenChangeComplete: ((open: Boolean) -> Unit)?
    var openOnInputClick: Boolean?
    var autoHighlight: Boolean?
    var highlightItemOnHover: Boolean?
    var loopFocus: Boolean?
    var inputValue: Any? /* string | ReadonlyArray<string> | number */
    var onInputValueChange: ((inputValue: String, eventDetails: ComboboxRootChangeEventDetails) -> Unit)?
    var defaultInputValue: Any? /* string | ReadonlyArray<string> | number */
    var actionsRef: react.RefObject<ComboboxRootActions>?
    var onItemHighlighted: ((highlightedValue: Value?, eventDetails: ComboboxRootHighlightEventDetails) -> Unit)?
    var inputRef: react.Ref<web.html.HTMLInputElement>?
    var grid: Boolean?
    var filter: ((item: Item, query: String, itemToString: ((item: Item) -> String)?) -> Boolean)?
    var itemToStringLabel: ((itemValue: Value) -> String)?
    var itemToStringValue: ((itemValue: Value) -> String)?
    var isItemEqualToValue: ((itemValue: Value, value: Value) -> Boolean)?
    var virtualized: Boolean?
    var inline: Boolean?
    var modal: Boolean?
    var limit: Int?
    var locale: Any? /* Intl.LocalesArgument */
    var autoComplete: String?
}

/**
 * Common-only props for the public [Combobox.Root] component reference.
 * Use the typed [Combobox.Root] / [Combobox.MultipleRoot] builders or the corresponding factories.
 */
sealed external interface ComboboxRootProps<Item : Any, Value : Any> : ComboboxRootCommonProps<Item, Value>

external interface ComboboxRootRowsProps<Row : Any> : react.Props {
    /** Source rows, preserving the flat or grouped structure of items. Omit for internal filtering. */
    var filteredItems: js.array.ReadonlyArray<Row>?
}

external interface ComboboxSingleRootProps<Item : Any, Value : Any, Row : Any> :
    ComboboxRootCommonProps<Item, Value>, ComboboxRootRowsProps<Row> {
    var value: Value?
    var defaultValue: Value?
    var onValueChange: ((value: Value?, eventDetails: ComboboxRootChangeEventDetails) -> Unit)?
}

external interface ComboboxMultipleRootProps<Item : Any, Value : Any, Row : Any> :
    ComboboxRootCommonProps<Item, Value>, ComboboxRootRowsProps<Row> {
    var value: js.array.ReadonlyArray<Value>?
    var defaultValue: js.array.ReadonlyArray<Value>?
    var onValueChange: ((value: js.array.ReadonlyArray<Value>, eventDetails: ComboboxRootChangeEventDetails) -> Unit)?
}

external interface ComboboxSingleArrayProps<Item : Any, Row : Any> : ComboboxSingleRootProps<Item, Item, Row> {
    var items: js.array.ReadonlyArray<Row>?
}

external interface ComboboxMultipleArrayProps<Item : Any, Row : Any> : ComboboxMultipleRootProps<Item, Item, Row> {
    var items: js.array.ReadonlyArray<Row>?
}

external interface ComboboxSingleCollectionProps<Item : Any, Value : Any, Row : Any> : ComboboxSingleRootProps<Item, Value, Row> {
    /** Assign after props spreads. An explicit assignment is required by convention. */
    var items: ComboboxItemCollection<Item, Value, Row>
}

external interface ComboboxMultipleCollectionProps<Item : Any, Value : Any, Row : Any> : ComboboxMultipleRootProps<Item, Value, Row> {
    /** Assign after props spreads. An explicit assignment is required by convention. */
    var items: ComboboxItemCollection<Item, Value, Row>
}

@PublishedApi
internal external interface ComboboxSingleArrayInternalProps<Item : Any, Row : Any> :
    ComboboxRootProps<Item, Item>, ComboboxSingleArrayProps<Item, Row> {
    var multiple: Boolean
}

@PublishedApi
internal external interface ComboboxMultipleArrayInternalProps<Item : Any, Row : Any> :
    ComboboxRootProps<Item, Item>, ComboboxMultipleArrayProps<Item, Row> {
    var multiple: Boolean
}

@PublishedApi
internal external interface ComboboxSingleCollectionInternalProps<Item : Any, Value : Any, Row : Any> :
    ComboboxRootProps<Item, Value>, ComboboxSingleCollectionProps<Item, Value, Row> {
    var multiple: Boolean
}

@PublishedApi
internal external interface ComboboxMultipleCollectionInternalProps<Item : Any, Value : Any, Row : Any> :
    ComboboxRootProps<Item, Value>, ComboboxMultipleCollectionProps<Item, Value, Row> {
    var multiple: Boolean
}

@JsPlainObject
external interface ComboboxRootState

external interface ComboboxRootActions {
    fun unmount()
    fun close()
}

/** Native cancellable details, mutated in place by cancel() and allowPropagation(). */
external interface ComboboxRootChangeEventDetails {
    var reason: ComboboxRootChangeEventReason
    var event: web.events.Event
    var isCanceled: Boolean
    var isPropagationAllowed: Boolean
    var trigger: web.dom.Element?
    var isItemPress: Boolean?

    fun cancel()
    fun allowPropagation()
}

external interface ComboboxRootOpenChangeEventDetails : ComboboxRootChangeEventDetails {
    fun preventUnmountOnClose()
}

/** Highlight notifications are not cancellable; index is -1 when the highlight is cleared. */
@JsPlainObject
external interface ComboboxRootHighlightEventDetails {
    val reason: ComboboxRootHighlightEventReason
    /** The native event, including MouseEvent or PointerEvent for pointer highlights. */
    val event: web.events.Event
    val index: Int
}

/** An opaque invariant collection carrying source, selection and source-row types. */
sealed external interface ComboboxItemCollection<Item : Any, Value : Any, Row : Any>

/** Groups may extend this plain object with additional metadata, for example a label. */
@JsPlainObject
external interface ComboboxGroupData<Item : Any> {
    val items: js.array.ReadonlyArray<Item>
}

/**
 * Derive a unique primitive key for each non-null source item. Null keys are reserved for no selection.
 * A source item must not declare an array-valued `items` field: that field identifies groups.
 */
@JsPlainObject
external interface CreateComboboxItemsOptions<Item : Any, Value : Any> {
    val getValue: (item: Item) -> Value
    val getLabel: (item: Item) -> String
}

/** Locale-aware matching shared by Combobox and future Menu and Autocomplete hooks. */
external interface BaseUiFilter {
    fun <Item> contains(item: Item, query: String, itemToString: ((item: Item) -> String)? = definedExternally): Boolean
    fun <Item> startsWith(item: Item, query: String, itemToString: ((item: Item) -> String)? = definedExternally): Boolean
    fun <Item> endsWith(item: Item, query: String, itemToString: ((item: Item) -> String)? = definedExternally): Boolean
}

/** Public Combobox name for the shared locale-aware matching contract. */
typealias ComboboxFilter = BaseUiFilter

@JsPlainObject
external interface BaseUiFilterOptions : js.intl.CollatorOptions {
    val locale: Any? /* Intl.LocalesArgument */
}

@JsPlainObject
external interface ComboboxFilterOptions : BaseUiFilterOptions {
    val multiple: Boolean?
    /** Upstream accepts any current selection independently of the hook's item argument. */
    val value: Any?
}
""".trimIndent()

/** The one-, two- and three-parameter forms select flat, grouped and projected rows respectively. */
internal fun baseUiComboboxRootExtensions(): String = listOf(false, true).flatMap { multiple ->
    val mode = if (multiple) "Multiple" else "Single"
    val function = if (multiple) "MultipleRoot" else "Root"
    val factory = if (multiple) "createMultipleRoot" else "createRoot"
    listOf(
        Triple("Item : Any", "${mode}Array", "Item, Item"),
        Triple("Item : Any, Group : ComboboxGroupData<Item>", "${mode}Array", "Item, Group"),
        Triple("Item : Any, Value : Any, Row : Any", "${mode}Collection", "Item, Value, Row"),
    ).map { (parameters, receiver, arguments) ->
        """
        /** Render ${if (multiple) "multiple" else "single"} selection. The mode is written after [block] and all props spreads. */
        context(builder: react.ChildrenBuilder)
        inline fun <$parameters> Combobox.$function(crossinline block: Combobox${receiver}Props<$arguments>.() -> Unit) {
            with(builder) {
                Root<Combobox${receiver}InternalProps<$arguments>> {
                    block()
                    multiple = $multiple
                }
            }
        }

        /** Create a standalone element. Assign items inside [block], after any props spreads. */
        fun <$parameters> Combobox.$factory(
            block: Combobox${receiver}Props<$arguments>.() -> Unit,
        ): react.ReactElement<out Combobox${receiver}Props<$arguments>> =
            Root.create<Combobox${receiver}InternalProps<$arguments>> {
                block()
                multiple = $multiple
            }
        """.trimIndent()
    }
}.joinToString("\n\n")

/** Emitted inside the external Combobox namespace; overloads restrict projected keys to JS primitives. */
internal fun baseUiComboboxNamespaceFunctions(): String = buildString {
    appendLine(
        """
        /** Match source items with Intl.Collator options. */
        fun useFilter(options: ComboboxFilterOptions = definedExternally): ComboboxFilter

        /** A read-only view of current source rows. Choose the source item or group as T. */
        fun <T : Any> useFilteredItems(): js.array.ReadonlyArray<T>
    """.trimIndent()
    )
    for (value in listOf("String", "Int", "Double", "Boolean", "js.numbers.BigInt")) {
        for (grouped in listOf(false, true)) {
            val parameters = if (grouped) "Item : Any, Group : ComboboxGroupData<Item>" else "Item : Any"
            val row = if (grouped) "Group" else "Item"
            appendLine()
            appendLine(
                """
                /**
                 * Derive unique primitive keys and labels. Keep static collections at module scope and memoize dynamic data.
                 * Source items must not have an array-valued `items` field. Omit data while loading.
                 */
                fun <$parameters> createItems(
                    data: js.array.ReadonlyArray<$row> = definedExternally,
                    options: CreateComboboxItemsOptions<Item, $value>,
                ): ComboboxItemCollection<Item, $value, $row>
            """.trimIndent()
            )
        }
    }
}.trimEnd()

/** Fail closed when any upstream contract behind the typed hook/factory bindings changes. */
internal fun validateBaseUiComboboxFunctions(
    filter: String,
    filteredItems: String,
    filterContract: String,
    createItems: String,
    itemCollection: String,
) {
    requireComboboxDeclaration(filter, "export declare const useCoreFilter: typeof getFilter;")
    requireComboboxDeclaration(filter, "export declare function useComboboxFilter(options?: UseComboboxFilterOptions): Filter;")
    requireComboboxMembers(filter, "export interface UseComboboxFilterOptions extends UseFilterOptions {", listOf("multiple?: boolean | undefined", "value?: any"))
    requireComboboxDeclaration(filteredItems, "export declare function useFilteredItems<T>(): T[];")
    requireComboboxDeclaration(filterContract, "export declare function getFilter(options?: GetFilterParameters): Filter;")
    requireComboboxMembers(filterContract, "export interface GetFilterParameters extends Intl.CollatorOptions {", listOf("locale?: Intl.LocalesArgument | undefined"))
    requireComboboxMembers(filterContract, "export interface Filter {", listOf("contains", "startsWith", "endsWith").map {
        "$it: <Item>(item: Item, query: string, itemToString?: (item: Item) => string) => boolean"
    })
    requireComboboxDeclaration(createItems, "export type ComboboxPrimitiveValue = string | number | bigint | boolean;")
    requireComboboxMembers(
        createItems,
        "export interface CreateComboboxItemsOptions<Item, Value extends ComboboxPrimitiveValue = ComboboxPrimitiveValue> {",
        listOf("getValue: (item: Item) => Value", "getLabel: (item: Item) => string")
    )
    requireComboboxDeclaration(
        createItems,
        "type ComboboxItemsData<Item> = (Extract<Item, { items: ReadonlyArray<unknown>; }> extends never ? readonly Item[] : never) | readonly { items: ReadonlyArray<Item>; }[];"
    )
    requireComboboxDeclaration(
        createItems,
        "export declare function createComboboxItems<Item, Value extends ComboboxPrimitiveValue>(data: ComboboxItemsData<Item> & RejectGroupShapedItems<Item> | undefined, options: CreateComboboxItemsOptions<Item, Value>): ComboboxItemCollection<Item, Value>;"
    )
    requireComboboxMembers(itemCollection, "export declare class ComboboxItemCollection<in out Item, Value = Item> {", listOf("private constructor()", "private readonly __itemCollectionBrand"))
}
