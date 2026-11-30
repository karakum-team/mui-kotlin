// Automatically generated - do not modify!

@file:JsModule("@base-ui/react/radio-group")

@file:Suppress(
    "VIRTUAL_MEMBER_HIDDEN",
    "VAR_TYPE_MISMATCH_ON_OVERRIDE",
)

package baseui

import react.FC
import react.Ref
import web.html.HTMLInputElement

external interface RadioGroupProps<Value> :
    BaseUiDivProps {
    /**
     * Whether the component should ignore user interaction.
     * @default false
     */
    var disabled: Boolean?

    /**
     * Whether the user should be unable to select a different radio button in the group.
     * @default false
     */
    var readOnly: Boolean?

    /**
     * Whether the user must choose a value before submitting a form.
     * @default false
     */
    var required: Boolean?

    /**
     * Identifies the field when a form is submitted.
     */
    var name: String?

    /**
     * Identifies the form that owns the radio inputs.
     * Useful when the radio group is rendered outside the form.
     */
    var form: String?

    /**
     * The controlled value of the radio item that should be currently selected.
     *
     * To render an uncontrolled radio group, use the `defaultValue` prop instead.
     */
    var value: Value?

    /**
     * The uncontrolled value of the radio button that should be initially selected.
     *
     * To render a controlled radio group, use the `value` prop instead.
     */
    var defaultValue: Value?

    /**
     * Callback fired when the value changes.
     */
    var onValueChange: ((value: Value, eventDetails: RadioGroupChangeEventDetails) -> Unit)?

    /**
     * A ref to access the hidden input element.
     */
    var inputRef: Ref<HTMLInputElement>?
}

external interface RadioGroupState : FieldRootState {
    /**
     * Whether the user should be unable to select a different radio button in the group.
     */
    var readOnly: Boolean

    /**
     * Whether the user must tick a radio button within the group before submitting a form.
     */
    var required: Boolean
}

external interface RadioGroupChangeEventDetails : BaseUIChangeEventDetails

/**
 * Provides shared state to a series of radio buttons.
 * Renders a `<div>` element.
 *
 * Documentation: [Base UI Radio Group](https://base-ui.com/react/components/radio-group)
 */
external val RadioGroup: FC<RadioGroupProps<*>>
