// Automatically generated - do not modify!

package baseui

import js.array.ReadonlyArray
import react.PropsWithChildren
import react.Ref
import react.RefObject
import seskar.js.JsRawValue
import seskar.js.JsValue
import web.dom.Element
import web.dom.ElementId
import web.events.Event
import web.html.HTMLInputElement

/**
 * Common props for the public [Autocomplete.Root] component reference and typed row receivers.
 * [Item] is a non-null source leaf. The value is input text, independent of the leaf type.
 * Omit [filter] for the built-in matcher; assign `null` to disable filtering.
 */
sealed external interface AutocompleteRootProps<Item : Any> : PropsWithChildren {
    var name: String?
    var form: String?
    var id: ElementId?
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
    var actionsRef: RefObject<AutocompleteRootActions>?
    var onItemHighlighted: ((highlightedValue: Item?, eventDetails: AutocompleteRootHighlightEventDetails) -> Unit)?
    var inputRef: Ref<HTMLInputElement>?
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
    var items: ReadonlyArray<Item>?
    var filteredItems: ReadonlyArray<Item>?
}

/**
 * Grouped rows preserving custom group fields. Assign items explicitly, after any props spreads.
 * A source leaf must not declare the array-valued items field reserved for groups.
 */
external interface AutocompleteGroupedRootProps<Item : Any, Group : AutocompleteGroupData<Item>> :
    AutocompleteRootProps<Item> {
    var items: ReadonlyArray<Group>
    var filteredItems: ReadonlyArray<Group>?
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
    var event: Event
    var isCanceled: Boolean
    var isPropagationAllowed: Boolean
    var trigger: Element?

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
