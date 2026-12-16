// Automatically generated - do not modify!

@file:JsModule("@base-ui/react/combobox")

package baseui

import js.array.ReadonlyArray
import react.FC

/**
 * `export * as Combobox` from `@base-ui/react/combobox` — the module's component namespace.
 *
 * The package's `exports` map has no wildcard entry, so a part's own subpath is not importable: this
 * object is the only way to reach a part at runtime.
 */
external object Combobox {
    val Arrow: FC<ComboboxArrowProps>
    val Backdrop: FC<ComboboxBackdropProps>
    val Chip: FC<ComboboxChipProps>
    val ChipRemove: FC<ComboboxChipRemoveProps>
    val Chips: FC<ComboboxChipsProps>
    val Clear: FC<ComboboxClearProps>
    val Collection: FC<ComboboxCollectionProps>
    val Empty: FC<ComboboxEmptyProps>
    val Group: FC<ComboboxGroupProps>
    val GroupLabel: FC<ComboboxGroupLabelProps>
    val Icon: FC<ComboboxIconProps>
    val Input: FC<ComboboxInputProps>
    val InputGroup: FC<ComboboxInputGroupProps>
    val Item: FC<ComboboxItemProps>
    val ItemIndicator: FC<ComboboxItemIndicatorProps>
    val Label: FC<ComboboxLabelProps>
    val List: FC<ComboboxListProps>
    val Popup: FC<ComboboxPopupProps>
    val Portal: FC<ComboboxPortalProps>
    val Positioner: FC<ComboboxPositionerProps>
    val Root: FC<ComboboxRootProps<*, *>>
    val Row: FC<ComboboxRowProps>
    val Separator: FC<ComboboxSeparatorProps>
    val Status: FC<ComboboxStatusProps>
    val Trigger: FC<ComboboxTriggerProps>
    val Value: FC<ComboboxValueProps>

    /** Match source items with Intl.Collator options. */
    fun useFilter(options: ComboboxFilterOptions = definedExternally): ComboboxFilter

    /** A read-only view of current source rows. Choose the source item or group as T. */
    fun <T : Any> useFilteredItems(): ReadonlyArray<T>

    /**
     * Derive unique primitive keys and labels. Keep static collections at module scope and memoize dynamic data.
     * Source items must not have an array-valued `items` field. Omit data while loading.
     */
    fun <Item : Any> createItems(
        data: ReadonlyArray<Item> = definedExternally,
        options: CreateComboboxItemsOptions<Item, String>,
    ): ComboboxItemCollection<Item, String, Item>

    /**
     * Derive unique primitive keys and labels. Keep static collections at module scope and memoize dynamic data.
     * Source items must not have an array-valued `items` field. Omit data while loading.
     */
    fun <Item : Any, Group : ComboboxGroupData<Item>> createItems(
        data: ReadonlyArray<Group> = definedExternally,
        options: CreateComboboxItemsOptions<Item, String>,
    ): ComboboxItemCollection<Item, String, Group>

    /**
     * Derive unique primitive keys and labels. Keep static collections at module scope and memoize dynamic data.
     * Source items must not have an array-valued `items` field. Omit data while loading.
     */
    fun <Item : Any> createItems(
        data: ReadonlyArray<Item> = definedExternally,
        options: CreateComboboxItemsOptions<Item, Int>,
    ): ComboboxItemCollection<Item, Int, Item>

    /**
     * Derive unique primitive keys and labels. Keep static collections at module scope and memoize dynamic data.
     * Source items must not have an array-valued `items` field. Omit data while loading.
     */
    fun <Item : Any, Group : ComboboxGroupData<Item>> createItems(
        data: ReadonlyArray<Group> = definedExternally,
        options: CreateComboboxItemsOptions<Item, Int>,
    ): ComboboxItemCollection<Item, Int, Group>

    /**
     * Derive unique primitive keys and labels. Keep static collections at module scope and memoize dynamic data.
     * Source items must not have an array-valued `items` field. Omit data while loading.
     */
    fun <Item : Any> createItems(
        data: ReadonlyArray<Item> = definedExternally,
        options: CreateComboboxItemsOptions<Item, Double>,
    ): ComboboxItemCollection<Item, Double, Item>

    /**
     * Derive unique primitive keys and labels. Keep static collections at module scope and memoize dynamic data.
     * Source items must not have an array-valued `items` field. Omit data while loading.
     */
    fun <Item : Any, Group : ComboboxGroupData<Item>> createItems(
        data: ReadonlyArray<Group> = definedExternally,
        options: CreateComboboxItemsOptions<Item, Double>,
    ): ComboboxItemCollection<Item, Double, Group>

    /**
     * Derive unique primitive keys and labels. Keep static collections at module scope and memoize dynamic data.
     * Source items must not have an array-valued `items` field. Omit data while loading.
     */
    fun <Item : Any> createItems(
        data: ReadonlyArray<Item> = definedExternally,
        options: CreateComboboxItemsOptions<Item, Boolean>,
    ): ComboboxItemCollection<Item, Boolean, Item>

    /**
     * Derive unique primitive keys and labels. Keep static collections at module scope and memoize dynamic data.
     * Source items must not have an array-valued `items` field. Omit data while loading.
     */
    fun <Item : Any, Group : ComboboxGroupData<Item>> createItems(
        data: ReadonlyArray<Group> = definedExternally,
        options: CreateComboboxItemsOptions<Item, Boolean>,
    ): ComboboxItemCollection<Item, Boolean, Group>

    /**
     * Derive unique primitive keys and labels. Keep static collections at module scope and memoize dynamic data.
     * Source items must not have an array-valued `items` field. Omit data while loading.
     */
    fun <Item : Any> createItems(
        data: ReadonlyArray<Item> = definedExternally,
        options: CreateComboboxItemsOptions<Item, js.numbers.BigInt>,
    ): ComboboxItemCollection<Item, js.numbers.BigInt, Item>

    /**
     * Derive unique primitive keys and labels. Keep static collections at module scope and memoize dynamic data.
     * Source items must not have an array-valued `items` field. Omit data while loading.
     */
    fun <Item : Any, Group : ComboboxGroupData<Item>> createItems(
        data: ReadonlyArray<Group> = definedExternally,
        options: CreateComboboxItemsOptions<Item, js.numbers.BigInt>,
    ): ComboboxItemCollection<Item, js.numbers.BigInt, Group>
}
