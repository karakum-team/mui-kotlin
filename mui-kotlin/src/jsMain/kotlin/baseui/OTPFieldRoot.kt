// Automatically generated - do not modify!

package baseui

import web.dom.ElementId

external interface OTPFieldRootProps :
    BaseUiDivProps {
    /**
     * The id of the first input element.
     * Subsequent inputs derive their ids from it (`{id}-2`, `{id}-3`, and so on).
     */
    override var id: ElementId?

    /**
     * The input autocomplete attribute. Applied to the first slot and hidden validation input.
     * @default 'one-time-code'
     */
    var autoComplete: String?

    /**
     * A string specifying the `form` element with which the hidden input is associated.
     * This string's value must match the id of a `form` element in the same document.
     */
    var form: String?

    /**
     * The number of OTP input slots.
     * Required so the root can clamp values, detect completion, and generate
     * consistent validation markup before all slots hydrate.
     */
    var length: Int

    /**
     * Whether to submit the owning form when the OTP becomes complete.
     * @default false
     */
    var autoSubmit: Boolean?

    /**
     * Whether the slot inputs should mask entered characters.
     * Pass `type` directly to individual `<OTPField.Input>` parts to use a custom
     * input type.
     * @default false
     */
    var mask: Boolean?

    /**
     * The virtual keyboard hint applied to the slot inputs and hidden validation input.
     *
     * Built-in validation modes provide sensible defaults, but you can override them when needed.
     */
    override var inputMode: web.html.InputMode?

    /**
     * The type of input validation to apply to the OTP value.
     * @default 'numeric'
     */
    var validationType: OTPValidationType?

    /**
     * Function that normalizes the OTP value after whitespace and `validationType` filtering.
     * It runs whenever OTP Field normalizes a value, including initial/default values, controlled
     * values, and user edits.
     *
     * The returned value is filtered by `validationType` again, then clamped to `length`.
     * It should be idempotent because OTP Field may normalize the same value more than once while
     * handling edits, storing state, and rendering controlled or uncontrolled values. Non-idempotent
     * normalizers can compound across those normalization passes. Characters rejected while
     * normalizing typed or pasted text are reported through `onValueInvalid`.
     */
    var normalizeValue: ((value: String) -> String)?

    /**
     * Whether the user must enter a value before submitting a form.
     * @default false
     */
    var required: Boolean?

    /**
     * Whether the component should ignore user interaction.
     * @default false
     */
    var disabled: Boolean?

    /**
     * Whether the user should be unable to change the field value.
     * @default false
     */
    var readOnly: Boolean?

    /**
     * Identifies the field when a form is submitted.
     */
    var name: String?

    /**
     * The OTP value.
     */
    var value: String?

    /**
     * The uncontrolled OTP value when the component is initially rendered.
     */
    @Suppress("VAR_TYPE_MISMATCH_ON_OVERRIDE", "OVERRIDE_DEPRECATION")
    override var defaultValue: String?

    /**
     * Callback fired when the OTP value changes.
     *
     * The `eventDetails.reason` indicates what triggered the change:
     * - `'input-change'` for typing or autofill
     * - `'input-clear'` when a character is removed by text input
     * - `'input-paste'` for paste interactions
     * - `'keyboard'` for keyboard interactions that change the value
     */
    var onValueChange: ((value: String, eventDetails: OTPFieldRootChangeEventDetails) -> Unit)?

    /**
     * Callback fired when entered text contains characters that are rejected by validation or
     * normalization before the OTP value updates.
     *
     * The `value` argument is the attempted user-entered string before normalization.
     */
    var onValueInvalid: ((value: String, eventDetails: OTPFieldRootInvalidEventDetails) -> Unit)?

    /**
     * Callback function that is fired when the OTP value becomes complete, or when a complete value
     * is pasted while the OTP is already complete.
     *
     * When the value changes, it runs later than `onValueChange`, after the internal value update is
     * applied. If a complete pasted value matches the current value, `onValueChange` does not fire.
     *
     * If `autoSubmit` is enabled, it runs immediately before the owning form is submitted.
     */
    var onValueComplete: ((value: String, eventDetails: OTPFieldRootCompleteEventDetails) -> Unit)?
}

external interface OTPFieldRootState : FieldRootState {
    /**
     * Whether all slots are filled.
     */
    var complete: Boolean

    /**
     * Whether the component should ignore user interaction.
     */
    override var disabled: Boolean

    /**
     * The number of OTP input slots.
     */
    var length: Int

    /**
     * Whether the user should be unable to change the field value.
     */
    var readOnly: Boolean

    /**
     * Whether the user must enter a value before submitting a form.
     */
    var required: Boolean

    /**
     * The OTP value.
     */
    var value: String
}

external interface OTPFieldRootChangeEventDetails : BaseUIChangeEventDetails

external interface OTPFieldRootInvalidEventDetails : BaseUIGenericEventDetails

external interface OTPFieldRootCompleteEventDetails : BaseUIGenericEventDetails
