// Automatically generated - do not modify!

@file:Suppress(
    "VIRTUAL_MEMBER_HIDDEN",
    "VAR_TYPE_MISMATCH_ON_OVERRIDE",
)

package baseui

import react.Ref
import web.html.HTMLInputElement

external interface RadioRootProps<Value> :
    NonNativeButtonProps,
    BaseUiSpanProps {
    /**
     * The unique identifying value of the radio in a group.
     */
    var value: Value

    /**
     * Whether the component should ignore user interaction.
     */
    var disabled: Boolean?

    /**
     * Whether the user must choose a value before submitting a form.
     */
    var required: Boolean?

    /**
     * Whether the user should be unable to select the radio button.
     */
    var readOnly: Boolean?

    /**
     * A ref to access the hidden input element.
     */
    var inputRef: Ref<HTMLInputElement>?
}

external interface RadioRootState : FieldRootState {
    /**
     * Whether the radio button is currently selected.
     */
    var checked: Boolean

    /**
     * Whether the component should ignore user interaction.
     */
    var disabled: Boolean

    /**
     * Whether the user should be unable to select the radio button.
     */
    var readOnly: Boolean

    /**
     * Whether the user must choose a value before submitting a form.
     */
    var required: Boolean

    /**
     * Whether the radio button has been touched (when wrapped in Field.Root).
     */
    var touched: Boolean

    /**
     * Whether the radio button's value has changed from its initial value (when wrapped in Field.Root).
     */
    var dirty: Boolean

    /**
     * Whether the radio button is in a valid state (when wrapped in Field.Root).
     */
    var valid: Boolean?

    /**
     * Whether the radio button has a value (when wrapped in Field.Root).
     */
    var filled: Boolean

    /**
     * Whether the radio button is focused (when wrapped in Field.Root).
     */
    var focused: Boolean
}
