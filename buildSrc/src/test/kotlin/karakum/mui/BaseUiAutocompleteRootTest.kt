package karakum.mui

import kotlin.test.*

class BaseUiAutocompleteRootTest {
    @Test
    fun keepsInputTextAndLeafCallbacksIndependentWhileTyingBothArraysToTheirRows() {
        val declarations = baseUiAutocompleteRootDeclarations(root, aria, reasons)
        val common = declarations.substringAfter("sealed external interface AutocompleteRootProps<Item : Any> : react.PropsWithChildren {")
            .substringBefore("\n}")
        val properties = Regex("var (\\w+):").findAll(common).map { it.groupValues[1] }.toSet()
        assertEquals(
            setOf(
                "name", "form", "id", "required", "readOnly", "disabled", "defaultOpen", "open", "onOpenChange",
                "onOpenChangeComplete", "openOnInputClick", "mode", "autoHighlight", "keepHighlight", "highlightItemOnHover",
                "loopFocus", "value", "defaultValue", "onValueChange", "actionsRef", "onItemHighlighted", "inputRef", "grid",
                "filter", "itemToStringValue", "virtualized", "inline", "modal", "limit", "locale", "submitOnItemClick",
            ),
            properties,
        )
        // 31 common properties + children + the two row properties = the complete 34-prop public contract.
        assertEquals(31, properties.size)
        for (name in listOf("value", "defaultValue"))
            assertContains(common, "var $name: Any? /* string | ReadonlyArray<string> | number */")
        assertContains(common, "var onValueChange: ((value: String, eventDetails: AutocompleteRootChangeEventDetails) -> Unit)?")
        assertContains(common, "var filter: ((item: Item, query: String, itemToString: ((item: Item) -> String)?) -> Boolean)?")
        assertContains(common, "var itemToStringValue: ((itemValue: Item) -> String)?")
        assertContains(common, "var onItemHighlighted: ((highlightedValue: Item?, eventDetails: AutocompleteRootHighlightEventDetails) -> Unit)?")
        assertContains(common, "var actionsRef: react.RefObject<AutocompleteRootActions>?")
        assertContains(common, "var limit: Int?")
        assertContains(common, "var id: web.dom.ElementId?")
        assertContains(
            declarations,
            "external interface AutocompleteFlatRootProps<Item : Any> : AutocompleteRootProps<Item> {\n    var items: js.array.ReadonlyArray<Item>?\n    var filteredItems: js.array.ReadonlyArray<Item>?"
        )
        assertContains(
            declarations,
            "external interface AutocompleteGroupedRootProps<Item : Any, Group : AutocompleteGroupData<Item>> : AutocompleteRootProps<Item> {\n    var items: js.array.ReadonlyArray<Group>\n    var filteredItems: js.array.ReadonlyArray<Group>?"
        )
        for (name in listOf(
            "items",
            "filteredItems",
            "selectionMode",
            "multiple",
            "inputValue",
            "defaultInputValue",
            "onInputValueChange",
            "itemToStringLabel",
            "isItemEqualToValue",
            "filterQuery",
            "autoComplete"
        ))
            assertFalse(Regex("var $name:").containsMatchIn(common), name)
    }

    @Test
    fun exposesStringModesAndRawBooleanAutoHighlightConstants() {
        val declarations = baseUiAutocompleteRootDeclarations(root, aria, reasons)
        assertContains(declarations, "var mode: AutocompleteRootMode?")
        assertContains(declarations, "var autoHighlight: AutocompleteRootAutoHighlight?")
        for (mode in listOf("list", "both", "inline", "none"))
            assertContains(declarations, "@JsValue(\"$mode\")\n        val $mode: AutocompleteRootMode")
        for (value in listOf("true", "false")) {
            assertContains(declarations, "@JsRawValue(\"$value\")\n        val `$value`: AutocompleteRootAutoHighlight")
            assertFalse("@JsValue(\"$value\")" in declarations)
        }
        assertContains(declarations, "@JsValue(\"always\")\n        val always: AutocompleteRootAutoHighlight")
        for (name in listOf("Mode", "AutoHighlight"))
            assertContains(declarations, "sealed /* union */\nexternal interface AutocompleteRoot$name")
    }

    @Test
    fun sharesCompatibleContractsAndKeepsChangeDetailsFreeOfSelectionFields() {
        val declarations = baseUiAutocompleteRootDeclarations(root, aria, reasons)
        for ((name, target) in listOf(
            "RootState" to "ComboboxRootState",
            "RootChangeEventReason" to "ComboboxRootChangeEventReason",
            "RootHighlightEventReason" to "ComboboxRootHighlightEventReason",
            "RootHighlightEventDetails" to "ComboboxRootHighlightEventDetails",
            "GroupData<Item>" to "ComboboxGroupData<Item>",
            "Filter" to "BaseUiFilter",
            "FilterOptions" to "BaseUiFilterOptions",
        ))
            assertContains(declarations, "typealias Autocomplete$name = $target")
        val change = declarations.substringAfter("external interface AutocompleteRootChangeEventDetails {").substringBefore("\n}")
        for (member in listOf(
            "var reason: AutocompleteRootChangeEventReason", "var event: web.events.Event", "var isCanceled: Boolean",
            "var isPropagationAllowed: Boolean", "var trigger: web.dom.Element?", "fun cancel()", "fun allowPropagation()",
        ))
            assertContains(change, member)
        for (name in listOf("isItemPress", "preventUnmountOnClose", "@JsPlainObject"))
            assertFalse(name in change, name)
        assertContains(declarations, "external interface AutocompleteRootOpenChangeEventDetails : AutocompleteRootChangeEventDetails {\n    fun preventUnmountOnClose()")
        assertContains(declarations, "external interface AutocompleteRootActions {\n    fun unmount()\n    fun close()")
        assertFalse("external interface AutocompleteRootChangeEventDetails : Combobox" in declarations)
    }

    @Test
    fun emitsTwoPublicReceiverFormsForBothBuildersAndFactoriesWithoutModeMutation() {
        val helpers = baseUiAutocompleteRootExtensions()
        for (name in listOf("Root", "createRoot")) {
            assertEquals(2, Regex("Autocomplete\\.$name\\(").findAll(helpers).count(), name)
            for ((parameters, receiver, arguments) in listOf(
                Triple("Item : Any", "Flat", "Item"),
                Triple("Item : Any, Group : AutocompleteGroupData<Item>", "Grouped", "Item, Group"),
            )) {
                assertContains(helpers, "fun <$parameters> Autocomplete.$name(")
                assertContains(helpers, "block: Autocomplete${receiver}RootProps<$arguments>.() -> Unit")
            }
        }
        assertEquals(2, Regex("context\\(builder: react.ChildrenBuilder\\)").findAll(helpers).count())
        assertEquals(2, Regex("Root<Autocomplete(Flat|Grouped)RootProps<").findAll(helpers).count())
        assertEquals(2, Regex("Root.create<Autocomplete(Flat|Grouped)RootProps<").findAll(helpers).count())
        assertFalse("multiple =" in helpers)
        assertFalse("selectionMode =" in helpers)
        assertFalse("unsafeCast" in helpers)
        assertFalse("ReactElement<out " in helpers)
    }

    @Test
    fun rejectsOverloadOmitOverrideStateAndDetailContractDrift() {
        val changes = listOf(
            "items: Items" to "items?: Items",
            "Items[number]['items'][number]" to "Items[number]",
            "items?: readonly ItemValue[] | undefined" to "items: readonly ItemValue[]",
            "'selectedValue' | " to "",
            "AriaCombobox.Props<ItemValue, 'none'>, 'selectionMode'" to "AriaCombobox.Props<ItemValue, 'single'>, 'selectionMode'",
            "readonly Group<ItemValue>[]" to "readonly Group<ItemValue | null>[]",
            "filter?: AriaCombobox.Props<ItemValue, 'none'>['filter']" to "filter?: string",
            "mode?: 'list' | 'both' | 'inline' | 'none'" to "mode?: 'list' | 'both' | 'none'",
            "autoHighlight?: boolean | 'always'" to "autoHighlight?: boolean",
            "itemToStringValue?: ((itemValue: ItemValue) => string)" to "itemToStringValue?: ((itemValue: string) => string)",
            "onValueChange?: ((value: string" to "onValueChange?: ((value: ItemValue",
            "eventDetails: AutocompleteRootChangeEventDetails" to "eventDetails: AutocompleteRootOpenChangeEventDetails",
            "['defaultInputValue'] | undefined" to "['inputValue'] | undefined",
            "React.RefObject<AutocompleteRootActions | null>" to "React.Ref<AutocompleteRootActions>",
            "export interface AutocompleteRootState extends AriaComboboxState {}" to "export interface AutocompleteRootState extends AriaComboboxState { extra: boolean; }",
            "unmount: () => void" to "unmount: (force: boolean) => void",
            "BaseUIChangeEventDetails<AutocompleteRootChangeEventReason>" to "AriaCombobox.ChangeEventDetails",
            "preventUnmountOnClose: () => void" to "preventUnmountOnClose: (force: boolean) => void",
            "type Props<ItemValue> = AutocompleteRootProps<ItemValue>" to "type Props<ItemValue> = AutocompleteRootProps<string>",
        )
        for ((old, replacement) in changes) {
            require(old in root)
            assertFailsWith<IllegalArgumentException>(replacement) {
                baseUiAutocompleteRootDeclarations(root.replace(old, replacement), aria, reasons)
            }
        }
    }

    @Test
    fun rejectsInheritedContractDriftAndUnimplementedNewMembersButIgnoresDocumentation() {
        val changes = listOf(
            "id?: string" to "id?: number",
            "limit?: number" to "limit?: string",
            "filter?: null |" to "filter?:",
            "React.ComponentProps<'input'>['value']" to "string",
            "onItemHighlighted?: ((itemValue: ItemValue | undefined" to "onItemHighlighted?: ((itemValue: ItemValue | null",
            "index: number" to "index?: number",
            "typeof REASONS.keyboard" to "typeof REASONS.listNavigation",
            "typeof REASONS.inputClear | " to "",
            "export interface AriaComboboxState {}" to "export interface AriaComboboxState { extra: boolean; }",
            "children?: React.ReactNode;" to "children?: React.ReactNode; filterQuery?: string;",
        )
        for ((old, replacement) in changes) {
            require(old in aria)
            assertFailsWith<IllegalArgumentException>(replacement) {
                baseUiAutocompleteRootDeclarations(root, aria.replace(old, replacement), reasons)
            }
        }
        assertFailsWith<IllegalArgumentException> { baseUiAutocompleteRootDeclarations(root, aria, "") }
        assertFailsWith<IllegalArgumentException> {
            baseUiAutocompleteRootDeclarations(root.replace("form?: string | undefined;", "form?: string | undefined; extra?: string;"), aria, reasons)
        }
        assertEquals(
            baseUiAutocompleteRootDeclarations(root, aria, reasons),
            baseUiAutocompleteRootDeclarations(root.replace("mode?:", "/** New docs. */\n mode ?:"), aria, reasons),
        )
    }

    @Test
    fun exposesOnlyCoreFilterOptionsAndChecksBothHookContracts() {
        val functions = baseUiAutocompleteNamespaceFunctions()
        assertContains(functions, "fun useFilter(options: AutocompleteFilterOptions = definedExternally): AutocompleteFilter")
        assertContains(functions, "fun <T : Any> useFilteredItems(): js.array.ReadonlyArray<T>")
        assertFalse("ComboboxFilterOptions" in functions)
        assertFalse("createItems" in functions)
        validateBaseUiAutocompleteFunctions(filter, filteredItems, filterContract)
        val changes = listOf(
            Triple(0, "typeof getFilter", "typeof useComboboxFilter"),
            Triple(1, "T[]", "(T | null)[]"),
            Triple(2, "extends Intl.CollatorOptions", "extends Intl.NumberFormatOptions"),
            Triple(2, "itemToString?:", "itemToString:"),
            Triple(2, "locale?: Intl.LocalesArgument | undefined;", "locale?: Intl.LocalesArgument | undefined; multiple?: boolean;"),
        )
        for ((index, old, replacement) in changes) {
            val sources = mutableListOf(filter, filteredItems, filterContract)
            require(old in sources[index])
            sources[index] = sources[index].replace(old, replacement)
            assertFailsWith<IllegalArgumentException>(replacement) {
                validateBaseUiAutocompleteFunctions(sources[0], sources[1], sources[2])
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
            export declare function AutocompleteRoot<Items extends readonly {
              items: readonly any[];
            }[]>(props: Omit<AutocompleteRoot.Props<Items[number]['items'][number]>, 'items'> & {
              items: Items;
            }): React.JSX.Element;
            export declare function AutocompleteRoot<ItemValue>(props: Omit<AutocompleteRoot.Props<ItemValue>, 'items'> & {
              items?: readonly ItemValue[] | undefined;
            }): React.JSX.Element;
            export interface AutocompleteRootState extends AriaComboboxState {}
            export interface AutocompleteRootActions {
              unmount: () => void;
              close: () => void;
            }
            export type AutocompleteRootChangeEventReason = AriaCombobox.ChangeEventReason;
            export type AutocompleteRootChangeEventDetails = BaseUIChangeEventDetails<AutocompleteRootChangeEventReason>;
            export type AutocompleteRootOpenChangeEventDetails = AutocompleteRootChangeEventDetails & {
              preventUnmountOnClose: () => void;
            };
            export type AutocompleteRootHighlightEventReason = AriaCombobox.HighlightEventReason;
            export type AutocompleteRootHighlightEventDetails = AriaCombobox.HighlightEventDetails;
            export interface AutocompleteRootProps<ItemValue> extends Omit<AriaCombobox.Props<ItemValue, 'none'>, 'selectionMode' | 'selectedValue' | 'defaultSelectedValue' | 'onSelectedValueChange' | 'fillInputOnItemPress' | 'itemToStringValue' | 'isItemEqualToValue' | 'inputValue' | 'defaultInputValue' | 'onInputValueChange' | 'autoComplete' | 'formAutoComplete' | 'itemToStringLabel' | 'inline' | 'autoHighlight' | 'keepHighlight' | 'highlightItemOnHover' | 'actionsRef' | 'onOpenChange' | 'openOnInputClick' | 'form' | 'items' | 'filteredItems' | 'filter'> {
              form?: string | undefined;
              items?: readonly ItemValue[] | readonly Group<ItemValue>[] | undefined;
              filteredItems?: readonly ItemValue[] | readonly Group<ItemValue>[] | undefined;
              filter?: AriaCombobox.Props<ItemValue, 'none'>['filter'] | undefined;
              mode?: 'list' | 'both' | 'inline' | 'none' | undefined;
              inline?: boolean | undefined;
              autoHighlight?: boolean | 'always' | undefined;
              keepHighlight?: boolean | undefined;
              highlightItemOnHover?: boolean | undefined;
              defaultValue?: AriaCombobox.Props<React.ComponentProps<'input'>['defaultValue'], 'none'>['defaultInputValue'] | undefined;
              value?: AriaCombobox.Props<React.ComponentProps<'input'>['value'], 'none'>['inputValue'] | undefined;
              onValueChange?: ((value: string, eventDetails: AutocompleteRootChangeEventDetails) => void) | undefined;
              submitOnItemClick?: AriaCombobox.Props<ItemValue, 'none'>['submitOnItemClick'] | undefined;
              itemToStringValue?: ((itemValue: ItemValue) => string) | undefined;
              actionsRef?: React.RefObject<AutocompleteRootActions | null> | undefined;
              onOpenChange?: ((open: boolean, eventDetails: AutocompleteRootOpenChangeEventDetails) => void) | undefined;
              onItemHighlighted?: ((highlightedValue: ItemValue | undefined, eventDetails: AutocompleteRootHighlightEventDetails) => void) | undefined;
              openOnInputClick?: boolean | undefined;
            }
            export declare namespace AutocompleteRoot {
              type Props<ItemValue> = AutocompleteRootProps<ItemValue>;
              type State = AutocompleteRootState;
              type Actions = AutocompleteRootActions;
              type ChangeEventReason = AutocompleteRootChangeEventReason;
              type ChangeEventDetails = AutocompleteRootChangeEventDetails;
              type OpenChangeEventDetails = AutocompleteRootOpenChangeEventDetails;
              type HighlightEventReason = AutocompleteRootHighlightEventReason;
              type HighlightEventDetails = AutocompleteRootHighlightEventDetails;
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
    }
}
