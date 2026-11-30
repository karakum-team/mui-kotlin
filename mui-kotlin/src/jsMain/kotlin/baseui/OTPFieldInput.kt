// Automatically generated - do not modify!

@file:Suppress(
    "VIRTUAL_MEMBER_HIDDEN",
    "VAR_TYPE_MISMATCH_ON_OVERRIDE",
)

package baseui

external interface OTPFieldInputProps :
    BaseUiInputProps

external interface OTPFieldInputState : OTPFieldRootState {
    /**
     * Whether this input contains a character.
     */
    var filled: Boolean

    /**
     * The input index.
     */
    var index: Int

    /**
     * The character rendered in this slot.
     */
    var value: String
}
