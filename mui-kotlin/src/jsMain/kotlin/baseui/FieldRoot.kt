// Automatically generated - do not modify!

@file:Suppress(
    "VIRTUAL_MEMBER_HIDDEN",
    "VAR_TYPE_MISMATCH_ON_OVERRIDE",
)

package baseui

import js.array.ReadonlyArray
import kotlinx.js.JsPlainObject
import react.RefObject

external interface FieldRootProps :
    BaseUiDivProps {
    /**
     * Whether the component should ignore user interaction.
     * Takes precedence over the `disabled` prop on the `<Field.Control>` component.
     * @default false
     */
    var disabled: Boolean?

    /**
     * Identifies the field when a form is submitted.
     * Takes precedence over the `name` prop on the `<Field.Control>` component.
     */
    var name: String?

    /**
     * A function for custom validation. Return a string or an array of strings with
     * the error message(s) if the value is invalid. Returning nothing, `null`, an empty
     * string, or an empty array means the value is valid.
     * Asynchronous functions are supported, but they do not prevent form submission
     * when using `validationMode="onSubmit"`.
     */
    var validate: ((value: Any?, formValues: FormValues) -> FieldValidationResult?)?

    /**
     * Determines when the field should be validated.
     * This takes precedence over the `validationMode` prop on `<Form>`.
     *
     * - `onSubmit`: triggers validation when the form is submitted, and re-validates on change after submission.
     * - `onBlur`: triggers validation when the control loses focus.
     * - `onChange`: triggers validation on every change to the control value.
     *
     * @default 'onSubmit'
     */
    var validationMode: FormValidationMode?

    /**
     * How long to wait between `validate` callbacks if
     * `validationMode="onChange"` is used. Specified in milliseconds.
     * @default 0
     */
    var validationDebounceTime: Number?

    /**
     * Whether the field is invalid.
     * Useful when the field state is controlled by an external library.
     */
    var invalid: Boolean?

    /**
     * Whether the field's value has been changed from its initial value.
     * Useful when the field state is controlled by an external library.
     */
    var dirty: Boolean?

    /**
     * Whether the field has been touched.
     * Useful when the field state is controlled by an external library.
     */
    var touched: Boolean?

    /**
     * A ref to imperative actions.
     * - `validate`: Validates the field when called.
     */
    var actionsRef: RefObject<FieldRootActions>?
}

@JsPlainObject
external interface FieldValidityFlags {
    val badInput: Boolean

    val customError: Boolean

    val patternMismatch: Boolean

    val rangeOverflow: Boolean

    val rangeUnderflow: Boolean

    val stepMismatch: Boolean

    val tooLong: Boolean

    val tooShort: Boolean

    val typeMismatch: Boolean

    val valueMissing: Boolean

    /** Can be null before validation or while an asynchronous validator is pending. */
    val valid: Boolean?
}

@JsPlainObject
external interface FieldValidityData {
    val state: FieldValidityFlags

    /** First local message, or an empty string even when an external error marks the field invalid. */
    val error: String

    /** Local validation messages in order. Form errors are displayed separately by Field.Error. */
    val errors: ReadonlyArray<String>

    val value: Any?

    val initialValue: Any?
}

external interface FieldRootActions {
    fun validate()
}

external interface FieldRootState {
    /**
     * Whether the component should ignore user interaction.
     */
    var disabled: Boolean

    /**
     * Whether the field has been touched.
     */
    var touched: Boolean

    /**
     * Whether the field value has changed from its initial value.
     */
    var dirty: Boolean

    /**
     * Whether the field is valid.
     */
    var valid: Boolean?

    /**
     * Whether the field has a value.
     */
    var filled: Boolean

    /**
     * Whether the field is focused.
     */
    var focused: Boolean
}
