// Automatically generated - do not modify!

@file:JsModule("@base-ui/react/autocomplete")

package baseui

import js.array.ReadonlyArray
import react.FC

/**
 * `export * as Autocomplete` from `@base-ui/react/autocomplete` — the module's component namespace.
 *
 * The package's `exports` map has no wildcard entry, so a part's own subpath is not importable: this
 * object is the only way to reach a part at runtime.
 */
external object Autocomplete {
    val Arrow: FC<ComboboxArrowProps>
    val Backdrop: FC<ComboboxBackdropProps>
    val Clear: FC<ComboboxClearProps>
    val Collection: FC<ComboboxCollectionProps>
    val Empty: FC<ComboboxEmptyProps>
    val Group: FC<ComboboxGroupProps>
    val GroupLabel: FC<ComboboxGroupLabelProps>
    val Icon: FC<ComboboxIconProps>
    val Input: FC<ComboboxInputProps>
    val InputGroup: FC<AutocompleteInputGroupProps>
    val Item: FC<AutocompleteItemProps>
    val List: FC<ComboboxListProps>
    val Popup: FC<ComboboxPopupProps>
    val Portal: FC<ComboboxPortalProps>
    val Positioner: FC<ComboboxPositionerProps>
    val Root: FC<AutocompleteRootProps<*>>
    val Row: FC<ComboboxRowProps>
    val Separator: FC<AutocompleteSeparatorProps>
    val Status: FC<ComboboxStatusProps>
    val Trigger: FC<AutocompleteTriggerProps>
    val Value: FC<AutocompleteValueProps>

    /** Match source items with Intl.Collator options. */
    fun useFilter(options: AutocompleteFilterOptions = definedExternally): AutocompleteFilter

    /** A read-only view of current source rows. Choose the source item or group as T. */
    fun <T : Any> useFilteredItems(): ReadonlyArray<T>
}
