// Automatically generated - do not modify!

@file:Suppress(
    "VIRTUAL_MEMBER_HIDDEN",
    "VAR_TYPE_MISMATCH_ON_OVERRIDE",
)

package baseui

external interface ComboboxInputProps :
    BaseUiInputProps {
    /**
     * Whether the component should ignore user interaction.
     * @default false
     */
    var disabled: Boolean?
}

external interface ComboboxInputState : FieldRootState {
    /**
     * Whether the corresponding popup is open.
     */
    var open: Boolean

    /**
     * Indicates which side the corresponding popup is positioned relative to its anchor.
     */
    var popupSide: Side?

    /**
     * Present when the corresponding items list is empty.
     */
    var listEmpty: Boolean

    /**
     * Whether the component should ignore user edits.
     */
    var readOnly: Boolean
}
