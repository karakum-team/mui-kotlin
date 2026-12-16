package karakum.mui

import kotlin.test.*

class BaseUiComboboxRootTest {
    @Test
    fun keepsSourceSelectionAndRowsSeparateWithoutExposingTheMode() {
        val declarations = baseUiComboboxRootDeclarations(root, aria, reasons)
        assertContains(declarations, "external interface ComboboxRootCommonProps<Item : Any, Value : Any> : react.PropsWithChildren")
        val common = declarations.substringBefore("sealed external interface ComboboxRootProps")
        assertContains(common, "var filter: ((item: Item, query: String, itemToString: ((item: Item) -> String)?) -> Boolean)?")
        assertContains(common, "var itemToStringLabel: ((itemValue: Value) -> String)?")
        assertContains(common, "var itemToStringValue: ((itemValue: Value) -> String)?")
        assertContains(common, "var isItemEqualToValue: ((itemValue: Value, value: Value) -> Boolean)?")
        assertContains(common, "var onItemHighlighted: ((highlightedValue: Value?, eventDetails: ComboboxRootHighlightEventDetails) -> Unit)?")
        assertContains(common, "var inputValue: Any? /* string | ReadonlyArray<string> | number */")
        assertContains(common, "var defaultInputValue: Any? /* string | ReadonlyArray<string> | number */")
        assertContains(common, "var onInputValueChange: ((inputValue: String, eventDetails: ComboboxRootChangeEventDetails) -> Unit)?")
        assertContains(common, "var limit: Int?")
        assertContains(common, "var autoComplete: String?")
        assertContains(common, "var autoHighlight: Boolean?")
        assertContains(common, "var id: web.dom.ElementId?")
        for (name in listOf(
            "items",
            "filteredItems",
            "value",
            "defaultValue",
            "onValueChange",
            "multiple",
            "keepHighlight",
            "selectionMode",
            "selectedValue",
            "formAutoComplete",
            "submitOnItemClick",
            "fillInputOnItemPress"
        ))
            assertFalse(Regex("var $name:").containsMatchIn(common), name)
        assertContains(declarations, "sealed external interface ComboboxRootProps<Item : Any, Value : Any> : ComboboxRootCommonProps<Item, Value>")
        assertContains(declarations, "var filteredItems: js.array.ReadonlyArray<Row>?")
        assertEquals(2, Regex("var items: js.array.ReadonlyArray<Row>\\?").findAll(declarations).count())
        assertEquals(2, Regex("var items: ComboboxItemCollection<Item, Value, Row>\\n").findAll(declarations).count())
        assertContains(declarations, "var value: Value?")
        assertContains(declarations, "var defaultValue: Value?")
        assertContains(declarations, "var onValueChange: ((value: Value?, eventDetails: ComboboxRootChangeEventDetails) -> Unit)?")
        assertContains(declarations, "var value: js.array.ReadonlyArray<Value>?")
        assertContains(declarations, "var defaultValue: js.array.ReadonlyArray<Value>?")
        assertContains(declarations, "var onValueChange: ((value: js.array.ReadonlyArray<Value>, eventDetails: ComboboxRootChangeEventDetails) -> Unit)?")
        assertEquals(4, Regex("var multiple: Boolean").findAll(declarations).count())
    }

    @Test
    fun exposesNativeChangeAndHighlightDetailsWithOnlyOpenUnmountControl() {
        val declarations = baseUiComboboxRootDeclarations(root, aria, reasons)
        assertContains(declarations, "var actionsRef: react.RefObject<ComboboxRootActions>?")
        assertContains(declarations, "external interface ComboboxRootActions {\n    fun unmount()\n    fun close()")
        val change = declarations.substringAfter("external interface ComboboxRootChangeEventDetails {").substringBefore("\n}")
        for (member in listOf(
            "var reason: ComboboxRootChangeEventReason",
            "var event: web.events.Event",
            "var isCanceled: Boolean",
            "var isPropagationAllowed: Boolean",
            "var trigger: web.dom.Element?",
            "var isItemPress: Boolean?",
            "fun cancel()",
            "fun allowPropagation()"
        ))
            assertContains(change, member)
        assertFalse("preventUnmountOnClose" in change)
        assertContains(declarations, "external interface ComboboxRootOpenChangeEventDetails : ComboboxRootChangeEventDetails {\n    fun preventUnmountOnClose()")
        val highlight = declarations.substringAfter("external interface ComboboxRootHighlightEventDetails {").substringBefore("\n}")
        for (member in listOf("val reason: ComboboxRootHighlightEventReason", "val event: web.events.Event", "val index: Int"))
            assertContains(highlight, member)
        for (member in listOf("cancel", "isCanceled", "preventUnmountOnClose", "allowPropagation"))
            assertFalse(member in highlight, member)
        assertContains(declarations, "@JsPlainObject\nexternal interface ComboboxRootHighlightEventDetails")
        assertTrue(Regex("sealed /\\* union \\*/\\s+external interface ComboboxRootChangeEventReason").containsMatchIn(declarations))
        assertTrue(Regex("sealed /\\* union \\*/\\s+external interface ComboboxRootHighlightEventReason").containsMatchIn(declarations))
        for (reason in reasonValues.values)
            assertContains(declarations, "@JsValue(\"$reason\")")
    }

    @Test
    fun keepsGroupsOpaqueCollectionsOptionsAndTheSharedFilterContractStronglyTyped() {
        val declarations = baseUiComboboxRootDeclarations(root, aria, reasons)
        assertContains(declarations, "sealed external interface ComboboxItemCollection<Item : Any, Value : Any, Row : Any>")
        assertFalse("out Item" in declarations)
        assertFalse("out Value" in declarations)
        assertFalse("out Row" in declarations)
        assertContains(declarations, "@JsPlainObject\nexternal interface ComboboxGroupData<Item : Any> {\n    val items: js.array.ReadonlyArray<Item>")
        assertContains(
            declarations,
            "@JsPlainObject\nexternal interface CreateComboboxItemsOptions<Item : Any, Value : Any> {\n    val getValue: (item: Item) -> Value\n    val getLabel: (item: Item) -> String"
        )
        assertContains(declarations, "@JsPlainObject\nexternal interface BaseUiFilterOptions : js.intl.CollatorOptions")
        assertContains(declarations, "@JsPlainObject\nexternal interface ComboboxFilterOptions : BaseUiFilterOptions")
        assertContains(declarations, "typealias ComboboxFilter = BaseUiFilter")
        for (matcher in listOf("contains", "startsWith", "endsWith"))
            assertContains(declarations, "fun <Item> $matcher(item: Item, query: String, itemToString: ((item: Item) -> String)? = definedExternally): Boolean")
    }

    @Test
    fun emitsExactlyThreeArityFormsForEachModeAndFactoryWithModeWrittenLast() {
        val helpers = baseUiComboboxRootExtensions()
        for ((name, multiple) in listOf("Root" to false, "MultipleRoot" to true, "createRoot" to false, "createMultipleRoot" to true)) {
            assertEquals(3, Regex("Combobox\\.$name\\(").findAll(helpers).count(), name)
            val mode = if (multiple) "Multiple" else "Single"
            for ((parameters, receiver, arguments) in listOf(
                Triple("Item : Any", "${mode}Array", "Item, Item"),
                Triple("Item : Any, Group : ComboboxGroupData<Item>", "${mode}Array", "Item, Group"),
                Triple("Item : Any, Value : Any, Row : Any", "${mode}Collection", "Item, Value, Row"),
            )) {
                assertContains(helpers, "fun <$parameters> Combobox.$name(")
                assertContains(helpers, "block: Combobox${receiver}Props<$arguments>.() -> Unit")
            }
        }
        assertEquals(12, Regex("block\\(\\)\\n +multiple = (false|true)\\n").findAll(helpers).count())
        assertEquals(6, Regex("context\\(builder: react.ChildrenBuilder\\)").findAll(helpers).count())
        assertFalse("items:" in helpers)
        assertFalse(".items(" in helpers)
    }

    @Test
    fun constrainsEveryProjectionToSupportedPrimitiveKeysAndPreservesGroupsAndLoading() {
        val functions = baseUiComboboxNamespaceFunctions()
        assertContains(functions, "fun useFilter(options: ComboboxFilterOptions = definedExternally): ComboboxFilter")
        assertContains(functions, "fun <T : Any> useFilteredItems(): js.array.ReadonlyArray<T>")
        assertEquals(10, Regex("createItems\\(").findAll(functions).count())
        assertEquals(10, Regex("data: js.array.ReadonlyArray<(Item|Group)> = definedExternally").findAll(functions).count())
        for (value in listOf("String", "Int", "Double", "Boolean", "js.numbers.BigInt")) {
            assertEquals(2, Regex(Regex.escape("options: CreateComboboxItemsOptions<Item, $value>")).findAll(functions).count())
            for (row in listOf("Item", "Group"))
                assertContains(functions, "): ComboboxItemCollection<Item, $value, $row>")
        }
        assertEquals(5, Regex("fun <Item : Any, Group : ComboboxGroupData<Item>> createItems").findAll(functions).count())
        assertFalse("Value : Any" in functions)
        assertFalse("Number" in functions)
    }

    @Test
    fun rejectsRootOmitReplacementModeAndInheritedContractDrift() {
        val changes = listOf(
            "'fillInputOnItemPress' | " to "",
            "'selectionMode'" to "'selection'",
            "Multiple extends true ? 'multiple' : 'single'" to "Multiple extends true ? 'single' : 'multiple'",
            "readonly Value[] : Value" to "readonly Value[] | null : Value",
            "? Value[] : Value" to "? readonly Value[] : Value",
            "Multiple extends true ? never : null" to "Multiple extends true ? null : never",
            "autoComplete?: string" to "autoComplete?: boolean",
            "autoHighlight?: boolean" to "autoHighlight?: boolean | 'always'",
            "itemToStringLabel?: ((itemValue: Value) => string)" to "itemToStringLabel?: ((itemValue: Item) => string)",
            "eventDetails: ComboboxRoot.ChangeEventDetails" to "eventDetails: ComboboxRoot.OpenChangeEventDetails",
            "defaultValue?: ComboboxInputValue<Value, Multiple> | null | undefined" to "defaultValue?: ComboboxInputValue<Value, Multiple> | undefined",
            "actionsRef?: React.RefObject<ComboboxRoot.Actions | null>" to "actionsRef?: React.Ref<ComboboxRoot.Actions>",
            "export interface ComboboxRootState extends AriaComboboxState {}" to "export interface ComboboxRootState extends AriaComboboxState { extra: boolean; }",
        )
        for ((old, replacement) in changes) {
            require(old in root)
            assertFailsWith<IllegalArgumentException>(replacement) {
                baseUiComboboxRootDeclarations(root.replace(old, replacement), aria, reasons)
            }
        }
        val inheritedChanges = listOf(
            "id?: string" to "id?: number",
            "limit?: number" to "limit?: string",
            "React.ComponentProps<'input'>['value']" to "string",
            "filter?: null |" to "filter?:",
            "query: string" to "query: number",
            "readonly Group<Item>[]" to "readonly Group<Item | null>[]",
            "unmount: () => void" to "unmount: (force: boolean) => void",
            "preventUnmountOnClose: () => void" to "preventUnmountOnClose: (force: boolean) => void",
            "isItemPress?: boolean" to "isItemPress: boolean",
            "index: number" to "index?: number",
            "typeof REASONS.keyboard" to "typeof REASONS.listNavigation",
            "typeof REASONS.inputClear | " to "",
            "onSelectedValueChange?: ((value: ComboboxItemValueType<Value, Mode>" to "onSelectedValueChange?: ((value: Value",
            "export interface AriaComboboxState {}" to "export interface AriaComboboxState { extra: boolean; }",
            "type Props<Value, Mode extends SelectionMode = 'none', Item = Value> = AriaComboboxProps<Value, Mode, Item>" to "type Props<Value, Mode extends SelectionMode = 'none', Item = Value> = AriaComboboxProps<Item, Mode, Value>",
        )
        for ((old, replacement) in inheritedChanges) {
            require(old in aria)
            assertFailsWith<IllegalArgumentException>(replacement) {
                baseUiComboboxRootDeclarations(root, aria.replace(old, replacement), reasons)
            }
        }
        assertFailsWith<IllegalArgumentException> { baseUiComboboxRootDeclarations(root, aria, "") }
    }

    @Test
    fun ignoresDocumentationAndFormattingButRejectsAddedUnimplementedMembers() {
        val expected = baseUiComboboxRootDeclarations(root, aria, reasons)
        assertEquals(expected, baseUiComboboxRootDeclarations(root.replace("multiple?:", "/** New docs. */\n multiple ?:"), aria, reasons))
        assertFailsWith<IllegalArgumentException> {
            baseUiComboboxRootDeclarations(root, aria.replace("children?: React.ReactNode;", "children?: React.ReactNode; newProp?: string;"), reasons)
        }
    }

    @Test
    fun validatesTheUpstreamHookFactoryAndOpaqueCollectionContracts() {
        validateBaseUiComboboxFunctions(filter, filteredItems, filterContract, createItems, itemCollection)
        val changes = listOf(
            Triple(0, "value?: any", "value?: string"),
            Triple(1, "T[]", "(T | null)[]"),
            Triple(2, "extends Intl.CollatorOptions", "extends Intl.NumberFormatOptions"),
            Triple(2, "itemToString?:", "itemToString:"),
            Triple(3, "string | number | bigint | boolean", "string | number"),
            Triple(3, "getLabel: (item: Item) => string", "getLabel: (value: Value) => string"),
            Triple(3, "RejectGroupShapedItems<Item> | undefined", "RejectGroupShapedItems<Item> | null | undefined"),
            Triple(4, "<in out Item, Value = Item>", "<out Item, Value = Item>"),
            Triple(4, "private readonly __itemCollectionBrand;", "__itemCollectionBrand: string;"),
        )
        for ((index, old, replacement) in changes) {
            val sources = mutableListOf(filter, filteredItems, filterContract, createItems, itemCollection)
            require(old in sources[index])
            sources[index] = sources[index].replace(old, replacement)
            assertFailsWith<IllegalArgumentException>(replacement) {
                validateBaseUiComboboxFunctions(sources[0], sources[1], sources[2], sources[3], sources[4])
            }
        }
    }

    private companion object {
        val reasonValues = linkedMapOf(
            "triggerPress" to "trigger-press", "inputPress" to "input-press", "outsidePress" to "outside-press",
            "itemPress" to "item-press", "closePress" to "close-press", "escapeKey" to "escape-key",
            "listNavigation" to "list-navigation", "focusOut" to "focus-out", "inputChange" to "input-change",
            "inputClear" to "input-clear", "clearPress" to "clear-press", "chipRemovePress" to "chip-remove-press",
            "cancelOpen" to "cancel-open", "imperativeAction" to "imperative-action", "none" to "none",
            "keyboard" to "keyboard", "pointer" to "pointer",
        )
        val reasons = reasonValues.entries.joinToString("\n") { (name, value) -> "export declare const $name: '$value';" }
        val root = """
            export declare function ComboboxRoot<Value, Multiple extends boolean | undefined = false, Item = Value>(props: ComboboxRoot.Props<Value, Multiple, Item>): React.JSX.Element;
            type ModeFromMultiple<Multiple extends boolean | undefined> = Multiple extends true ? 'multiple' : 'single';
            type ComboboxInputValue<Value, Multiple extends boolean | undefined> = Multiple extends true ? readonly Value[] : Value;
            type ComboboxOutputValue<Value, Multiple extends boolean | undefined> = Multiple extends true ? Value[] : Value;
            export type ComboboxRootProps<Value, Multiple extends boolean | undefined = false, Item = Value> = Omit<AriaCombobox.Props<Value, ModeFromMultiple<Multiple>, Item>, 'fillInputOnItemPress' | 'autoComplete' | 'formAutoComplete' | 'submitOnItemClick' | 'autoHighlight' | 'keepHighlight' | 'highlightItemOnHover' | 'itemToStringLabel' | 'itemToStringValue' | 'isItemEqualToValue' | 'selectionMode' | 'defaultSelectedValue' | 'selectedValue' | 'onSelectedValueChange' | 'actionsRef' | 'onOpenChange' | 'onInputValueChange' | 'onItemHighlighted'> & {
              multiple?: Multiple | undefined;
              autoComplete?: string | undefined;
              autoHighlight?: boolean | undefined;
              highlightItemOnHover?: boolean | undefined;
              itemToStringLabel?: ((itemValue: Value) => string) | undefined;
              itemToStringValue?: ((itemValue: Value) => string) | undefined;
              isItemEqualToValue?: ((itemValue: Value, value: Value) => boolean) | undefined;
              defaultValue?: ComboboxInputValue<Value, Multiple> | null | undefined;
              actionsRef?: React.RefObject<ComboboxRoot.Actions | null> | undefined;
              onOpenChange?: ((open: boolean, eventDetails: ComboboxRoot.OpenChangeEventDetails) => void) | undefined;
              onInputValueChange?: ((inputValue: string, eventDetails: ComboboxRoot.ChangeEventDetails) => void) | undefined;
              onItemHighlighted?: ((highlightedValue: Value | undefined, eventDetails: ComboboxRoot.HighlightEventDetails) => void) | undefined;
              value?: ComboboxInputValue<Value, Multiple> | null | undefined;
              onValueChange?: ((value: ComboboxOutputValue<Value, Multiple> | (Multiple extends true ? never : null), eventDetails: ComboboxRoot.ChangeEventDetails) => void) | undefined;
            };
            export interface ComboboxRootState extends AriaComboboxState {}
            export type ComboboxRootActions = AriaCombobox.Actions;
            export type ComboboxRootOpenChangeEventDetails = AriaCombobox.OpenChangeEventDetails;
            export type ComboboxRootChangeEventReason = AriaCombobox.ChangeEventReason;
            export type ComboboxRootChangeEventDetails = AriaCombobox.ChangeEventDetails;
            export type ComboboxRootHighlightEventReason = AriaCombobox.HighlightEventReason;
            export type ComboboxRootHighlightEventDetails = AriaCombobox.HighlightEventDetails;
            export declare namespace ComboboxRoot {
              type Props<Value, Multiple extends boolean | undefined = false, Item = Value> = ComboboxRootProps<Value, Multiple, Item>;
              type State = ComboboxRootState;
              type Actions = ComboboxRootActions;
              type ChangeEventReason = ComboboxRootChangeEventReason;
              type ChangeEventDetails = ComboboxRootChangeEventDetails;
              type OpenChangeEventDetails = ComboboxRootOpenChangeEventDetails;
              type HighlightEventReason = ComboboxRootHighlightEventReason;
              type HighlightEventDetails = ComboboxRootHighlightEventDetails;
            }
        """.trimIndent()
        val aria = """
            type SelectionMode = 'single' | 'multiple' | 'none';
            type ComboboxItemValueType<ItemValue, Mode extends SelectionMode> = Mode extends 'multiple' ? ItemValue[] : ItemValue;
            interface ComboboxRootProps<ItemValue, Item = ItemValue> {
              children?: React.ReactNode;
              name?: string | undefined;
              form?: string | undefined;
              id?: string | undefined;
              required?: boolean | undefined;
              readOnly?: boolean | undefined;
              disabled?: boolean | undefined;
              defaultOpen?: boolean | undefined;
              open?: boolean | undefined;
              onOpenChange?: ((open: boolean, eventDetails: AriaCombobox.OpenChangeEventDetails) => void) | undefined;
              onOpenChangeComplete?: ((open: boolean) => void) | undefined;
              openOnInputClick?: boolean | undefined;
              autoHighlight?: boolean | 'always' | undefined;
              keepHighlight?: boolean | undefined;
              highlightItemOnHover?: boolean | undefined;
              loopFocus?: boolean | undefined;
              inputValue?: React.ComponentProps<'input'>['value'] | undefined;
              onInputValueChange?: ((value: string, eventDetails: AriaCombobox.ChangeEventDetails) => void) | undefined;
              defaultInputValue?: React.ComponentProps<'input'>['defaultValue'] | undefined;
              actionsRef?: React.RefObject<AriaCombobox.Actions | null> | undefined;
              onItemHighlighted?: ((itemValue: ItemValue | undefined, eventDetails: AriaCombobox.HighlightEventDetails) => void) | undefined;
              inputRef?: React.Ref<HTMLInputElement> | undefined;
              grid?: boolean | undefined;
              items?: readonly any[] | readonly Group<any>[] | ComboboxItemCollection<Item, ItemValue> | undefined;
              filteredItems?: readonly Item[] | readonly Group<Item>[] | undefined;
              filter?: null | ((item: Item, query: string, itemToString?: (item: Item) => string) => boolean) | undefined;
              itemToStringLabel?: ((itemValue: ItemValue) => string) | undefined;
              itemToStringValue?: ((itemValue: ItemValue) => string) | undefined;
              isItemEqualToValue?: ((itemValue: ItemValue, value: ItemValue) => boolean) | undefined;
              virtualized?: boolean | undefined;
              inline?: boolean | undefined;
              modal?: boolean | undefined;
              limit?: number | undefined;
              autoComplete?: 'list' | 'both' | 'inline' | 'none' | undefined;
              formAutoComplete?: string | undefined;
              locale?: Intl.LocalesArgument | undefined;
              submitOnItemClick?: boolean | undefined;
              fillInputOnItemPress?: boolean | undefined;
            }
            export interface AriaComboboxState {}
            export type AriaComboboxProps<Value, Mode extends SelectionMode = 'none', Item = Value> = ComboboxRootProps<Value, Item> & {
              selectionMode: Mode;
              selectedValue?: ComboboxItemValueType<Value, Mode> | undefined;
              defaultSelectedValue?: ComboboxItemValueType<Value, Mode> | null | undefined;
              onSelectedValueChange?: ((value: ComboboxItemValueType<Value, Mode>, eventDetails: AriaCombobox.ChangeEventDetails) => void) | undefined;
            };
            export declare namespace AriaCombobox {
              type Props<Value, Mode extends SelectionMode = 'none', Item = Value> = AriaComboboxProps<Value, Mode, Item>;
              type State = AriaComboboxState;
              interface Actions {
                unmount: () => void;
                close: () => void;
              }
              type HighlightEventReason = typeof REASONS.keyboard | typeof REASONS.pointer | typeof REASONS.none;
              type HighlightEventDetails = BaseUIHighlightEventDetails<HighlightEventReason, { index: number; }>;
              type ChangeEventReason = typeof REASONS.triggerPress | typeof REASONS.inputPress | typeof REASONS.outsidePress | typeof REASONS.itemPress | typeof REASONS.closePress | typeof REASONS.escapeKey | typeof REASONS.listNavigation | typeof REASONS.focusOut | typeof REASONS.inputChange | typeof REASONS.inputClear | typeof REASONS.clearPress | typeof REASONS.chipRemovePress | typeof REASONS.cancelOpen | typeof REASONS.imperativeAction | typeof REASONS.none;
              type OpenChangeEventDetails = ChangeEventDetails & { preventUnmountOnClose: () => void; };
              type ChangeEventDetails = BaseUIChangeEventDetails<ChangeEventReason> & { isItemPress?: boolean | undefined; };
            }
        """.trimIndent()
        val filter = """
            export declare const useCoreFilter: typeof getFilter;
            export interface UseComboboxFilterOptions extends UseFilterOptions { multiple?: boolean | undefined; value?: any; }
            export declare function useComboboxFilter(options?: UseComboboxFilterOptions): Filter;
        """.trimIndent()
        val filteredItems = "export declare function useFilteredItems<T>(): T[];"
        val filterContract = """
            export declare function getFilter(options?: GetFilterParameters): Filter;
            export interface GetFilterParameters extends Intl.CollatorOptions { locale?: Intl.LocalesArgument | undefined; }
            export interface Filter {
              contains: <Item>(item: Item, query: string, itemToString?: (item: Item) => string) => boolean;
              startsWith: <Item>(item: Item, query: string, itemToString?: (item: Item) => string) => boolean;
              endsWith: <Item>(item: Item, query: string, itemToString?: (item: Item) => string) => boolean;
            }
        """.trimIndent()
        val createItems = """
            export type ComboboxPrimitiveValue = string | number | bigint | boolean;
            type ComboboxItemsData<Item> = (Extract<Item, { items: ReadonlyArray<unknown>; }> extends never ? readonly Item[] : never) | readonly { items: ReadonlyArray<Item>; }[];
            export interface CreateComboboxItemsOptions<Item, Value extends ComboboxPrimitiveValue = ComboboxPrimitiveValue> { getValue: (item: Item) => Value; getLabel: (item: Item) => string; }
            export declare function createComboboxItems<Item, Value extends ComboboxPrimitiveValue>(data: ComboboxItemsData<Item> & RejectGroupShapedItems<Item> | undefined, options: CreateComboboxItemsOptions<Item, Value>): ComboboxItemCollection<Item, Value>;
        """.trimIndent()
        val itemCollection = "export declare class ComboboxItemCollection<in out Item, Value = Item> { private constructor(); private readonly __itemCollectionBrand; }"
    }
}
