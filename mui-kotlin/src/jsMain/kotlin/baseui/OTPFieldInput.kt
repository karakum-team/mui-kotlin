// Automatically generated - do not modify!

@file:Suppress(
    "VIRTUAL_MEMBER_HIDDEN",
    "VAR_TYPE_MISMATCH_ON_OVERRIDE",
)

package baseui

import kotlinx.js.JsPlainObject

external interface OTPFieldInputProps :
    BaseUiInputProps

@JsPlainObject
external interface OTPFieldInputState {
    /**
     * Whether the field has been touched.
     */
    val touched: Boolean

    /**
     * Whether the field value has changed from its initial value.
     */
    val dirty: Boolean

    /**
     * Whether the field is valid.
     */
    val valid: Boolean?

    /**
     * Whether the field is focused.
     */
    val focused: Boolean

    /**
     * Whether all slots are filled.
     */
    val complete: Boolean

    /**
     * Whether the component should ignore user interaction.
     */
    val disabled: Boolean

    /**
     * The number of OTP input slots.
     */
    val length: Int

    /**
     * Whether the user should be unable to change the field value.
     */
    val readOnly: Boolean

    /**
     * Whether the user must enter a value before submitting a form.
     */
    val required: Boolean

    /**
     * Whether this input contains a character.
     */
    val filled: Boolean

    /**
     * The input index.
     */
    val index: Int

    /**
     * The character rendered in this slot.
     */
    val value: String
}
