// Automatically generated - do not modify!

package baseui

external interface ComboboxTriggerProps :
    NativeButtonProps,
    BaseUiButtonProps {
    /**
     * Whether the component should ignore user interaction.
     * @default false
     */
    override var disabled: Boolean?
}

external interface ComboboxTriggerState : FieldRootState {
    /**
     * Whether the popup is open.
     */
    var open: Boolean

    /**
     * Whether the component should ignore user interaction.
     */
    override var disabled: Boolean

    /**
     * Whether the component should ignore user edits.
     */
    var readOnly: Boolean

    /**
     * Indicates which side the corresponding popup is positioned relative to its anchor.
     */
    var popupSide: Side?

    /**
     * Present when the corresponding items list is empty.
     */
    var listEmpty: Boolean

    /**
     * Whether the combobox doesn't have a value.
     */
    var placeholder: Boolean
}
