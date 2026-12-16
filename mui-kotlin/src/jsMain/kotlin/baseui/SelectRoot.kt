// Automatically generated - do not modify!

@file:Suppress(
    "VIRTUAL_MEMBER_HIDDEN",
    "VAR_TYPE_MISMATCH_ON_OVERRIDE",
)

package baseui

import kotlinx.js.JsPlainObject
import react.PropsWithChildren
import react.ReactNode
import react.Ref
import react.RefObject
import web.dom.ElementId
import web.html.HTMLInputElement

external interface SelectRootCommonProps<Value> : PropsWithChildren {
    override var children: ReactNode?

    /**
     * A ref to access the hidden input element.
     */
    var inputRef: Ref<HTMLInputElement>?

    /**
     * Identifies the field when a form is submitted.
     */
    var name: String?

    /**
     * Identifies the form that owns the hidden input.
     * Useful when the select is rendered outside the form.
     */
    var form: String?

    /**
     * Provides a hint to the browser for autofill.
     * @see https://developer.mozilla.org/en-US/docs/Web/HTML/Reference/Attributes/autocomplete
     */
    var autoComplete: String?

    /**
     * The id of the Select.
     */
    var id: ElementId?

    /**
     * Whether the user must choose a value before submitting a form.
     * @default false
     */
    var required: Boolean?

    /**
     * Whether the user should be unable to choose a different option from the select popup.
     * @default false
     */
    var readOnly: Boolean?

    /**
     * Whether the component should ignore user interaction.
     * @default false
     */
    var disabled: Boolean?

    /**
     * Whether moving the pointer over items should highlight them.
     * Disabling this prop allows CSS `:hover` to be differentiated from the `:focus` (`data-highlighted`) state.
     * @default true
     */
    var highlightItemOnHover: Boolean?

    /**
     * Whether the select popup is initially open.
     *
     * To render a controlled select popup, use the `open` prop instead.
     * @default false
     */
    var defaultOpen: Boolean?

    /**
     * Event handler called when the select popup is opened or closed.
     */
    var onOpenChange: ((open: Boolean, eventDetails: SelectRootOpenChangeEventDetails) -> Unit)?

    /**
     * Event handler called after any animations complete when the select popup is opened or closed.
     */
    var onOpenChangeComplete: ((open: Boolean) -> Unit)?

    /**
     * Whether the select popup is currently open.
     */
    var open: Boolean?

    /**
     * Determines if the select enters a modal state when open.
     * - `true`: user interaction is limited to the select: document page scroll is locked and pointer interactions on outside elements are disabled.
     * - `false`: user interaction with the rest of the document is allowed.
     *
     * On touch devices, a `true` modal blocks outside taps but leaves the page scrollable unless the popup spans nearly the full viewport width, matching native iOS behavior.
     * @default true
     */
    var modal: Boolean?

    /**
     * A ref to imperative actions.
     * - `unmount`: Ends the closing phase of the select after an externally controlled closing animation finishes.
     * Call `preventUnmountOnClose()` in `onOpenChange` first, otherwise the select completes closing on its own.
     * Whether it leaves the DOM is decided by `keepMounted` on the portal.
     * - `close`: Closes the select imperatively when called.
     */
    var actionsRef: RefObject<SelectRootActions>?

    /**
     * Data structure of the items rendered in the select popup.
     * When specified, `<Select.Value>` renders the label of the selected item instead of the raw value.
     * @example
     * ```tsx
     * const items = {
     *   sans: 'Sans-serif',
     *   serif: 'Serif',
     *   mono: 'Monospace',
     *   cursive: 'Cursive',
     * };
     * <Select.Root items={items} />
     * ```
     */
    var items: Any? /* Record<string, React.ReactNode> | ReadonlyArray<{
  label: React.ReactNode;
  value: any;
}> | ReadonlyArray<Group<any>> */

    /**
     * When the item values are objects (`<Select.Item value={object}>`), this function converts the object value to a string representation for display in the trigger.
     * If the shape of the object is `{ value, label }`, the label will be used automatically without needing to specify this prop.
     */
    var itemToStringLabel: ((itemValue: Value) -> String)?

    /**
     * When the item values are objects (`<Select.Item value={object}>`), this function converts the object value to a string representation for form submission.
     * If the shape of the object is `{ value, label }`, the value will be used automatically without needing to specify this prop.
     */
    var itemToStringValue: ((itemValue: Value) -> String)?

    /**
     * Custom comparison logic used to determine if a select item value matches the current selected value. Useful when item values are objects without matching referentially.
     * Defaults to `Object.is` comparison.
     */
    var isItemEqualToValue: ((itemValue: Value, value: Value) -> Boolean)?
}

@JsPlainObject
external interface SelectRootState

external interface SelectRootActions {
    fun unmount()
    fun close()
}

external interface SelectRootOpenChangeEventDetails : SelectRootChangeEventDetails {
    /** Prevents the popup from unmounting until the `unmount` action is called. */
    var preventUnmountOnClose: () -> Unit
}

external interface SelectRootChangeEventDetails : SelectRootChangeEventBase
