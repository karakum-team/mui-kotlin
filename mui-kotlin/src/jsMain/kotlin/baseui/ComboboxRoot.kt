// Automatically generated - do not modify!

package baseui

import js.array.ReadonlyArray
import kotlinx.js.JsPlainObject
import react.Props
import react.PropsWithChildren
import react.Ref
import react.RefObject
import seskar.js.JsValue
import web.dom.Element
import web.dom.ElementId
import web.events.Event
import web.html.HTMLInputElement

/**
 * Props shared by all Combobox modes. [Item] is the source object and [Value] is the selection value.
 * Omit [filter] for the built-in matcher; assign `null` to disable filtering.
 */
external interface ComboboxRootCommonProps<Item : Any, Value : Any> : PropsWithChildren {
    var name: String?
    var form: String?
    var id: ElementId?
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
    var actionsRef: RefObject<ComboboxRootActions>?
    var onItemHighlighted: ((highlightedValue: Value?, eventDetails: ComboboxRootHighlightEventDetails) -> Unit)?
    var inputRef: Ref<HTMLInputElement>?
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

external interface ComboboxRootRowsProps<Row : Any> : Props {
    /** Source rows, preserving the flat or grouped structure of items. Omit for internal filtering. */
    var filteredItems: ReadonlyArray<Row>?
}

external interface ComboboxSingleRootProps<Item : Any, Value : Any, Row : Any> :
    ComboboxRootCommonProps<Item, Value>, ComboboxRootRowsProps<Row> {
    var value: Value?
    var defaultValue: Value?
    var onValueChange: ((value: Value?, eventDetails: ComboboxRootChangeEventDetails) -> Unit)?
}

external interface ComboboxMultipleRootProps<Item : Any, Value : Any, Row : Any> :
    ComboboxRootCommonProps<Item, Value>, ComboboxRootRowsProps<Row> {
    var value: ReadonlyArray<Value>?
    var defaultValue: ReadonlyArray<Value>?
    var onValueChange: ((value: ReadonlyArray<Value>, eventDetails: ComboboxRootChangeEventDetails) -> Unit)?
}

external interface ComboboxSingleArrayProps<Item : Any, Row : Any> : ComboboxSingleRootProps<Item, Item, Row> {
    var items: ReadonlyArray<Row>?
}

external interface ComboboxMultipleArrayProps<Item : Any, Row : Any> : ComboboxMultipleRootProps<Item, Item, Row> {
    var items: ReadonlyArray<Row>?
}

external interface ComboboxSingleCollectionProps<Item : Any, Value : Any, Row : Any> :
    ComboboxSingleRootProps<Item, Value, Row> {
    /** Assign after props spreads. An explicit assignment is required by convention. */
    var items: ComboboxItemCollection<Item, Value, Row>
}

external interface ComboboxMultipleCollectionProps<Item : Any, Value : Any, Row : Any> :
    ComboboxMultipleRootProps<Item, Value, Row> {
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
    var event: Event
    var isCanceled: Boolean
    var isPropagationAllowed: Boolean
    var trigger: Element?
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
    val event: Event
    val index: Int
}

/** An opaque invariant collection carrying source, selection and source-row types. */
sealed external interface ComboboxItemCollection<Item : Any, Value : Any, Row : Any>

/** Groups may extend this plain object with additional metadata, for example a label. */
@JsPlainObject
external interface ComboboxGroupData<Item : Any> {
    val items: ReadonlyArray<Item>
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
    fun <Item> startsWith(
        item: Item,
        query: String,
        itemToString: ((item: Item) -> String)? = definedExternally,
    ): Boolean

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

sealed /* union */
external interface ComboboxRootChangeEventReason {
    companion object {
        @JsValue("trigger-press")
        val triggerPress: ComboboxRootChangeEventReason

        @JsValue("input-press")
        val inputPress: ComboboxRootChangeEventReason

        @JsValue("outside-press")
        val outsidePress: ComboboxRootChangeEventReason

        @JsValue("item-press")
        val itemPress: ComboboxRootChangeEventReason

        @JsValue("close-press")
        val closePress: ComboboxRootChangeEventReason

        @JsValue("escape-key")
        val escapeKey: ComboboxRootChangeEventReason

        @JsValue("list-navigation")
        val listNavigation: ComboboxRootChangeEventReason

        @JsValue("focus-out")
        val focusOut: ComboboxRootChangeEventReason

        @JsValue("input-change")
        val inputChange: ComboboxRootChangeEventReason

        @JsValue("input-clear")
        val inputClear: ComboboxRootChangeEventReason

        @JsValue("clear-press")
        val clearPress: ComboboxRootChangeEventReason

        @JsValue("chip-remove-press")
        val chipRemovePress: ComboboxRootChangeEventReason

        @JsValue("cancel-open")
        val cancelOpen: ComboboxRootChangeEventReason

        @JsValue("imperative-action")
        val imperativeAction: ComboboxRootChangeEventReason

        @JsValue("none")
        val none: ComboboxRootChangeEventReason
    }
}

sealed /* union */
external interface ComboboxRootHighlightEventReason {
    companion object {
        @JsValue("keyboard")
        val keyboard: ComboboxRootHighlightEventReason

        @JsValue("pointer")
        val pointer: ComboboxRootHighlightEventReason

        @JsValue("none")
        val none: ComboboxRootHighlightEventReason
    }
}
