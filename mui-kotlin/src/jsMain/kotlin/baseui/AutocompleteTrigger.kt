// Automatically generated - do not modify!

package baseui

external interface AutocompleteTriggerProps :
    NativeButtonProps,
    BaseUiButtonProps {
    /**
     * Whether the component should ignore user interaction.
     * @default false
     */
    override var disabled: Boolean?
}

external interface AutocompleteTriggerState : FieldRootState {
    /**
     * Whether the popup is open.
     */
    var open: Boolean

    /**
     * Whether the component should ignore user interaction.
     */
    override var disabled: Boolean

    /**
     * Indicates which side the corresponding popup is positioned relative to its anchor.
     */
    var popupSide: Side?

    /**
     * Present when the corresponding items list is empty.
     */
    var listEmpty: Boolean

    /**
     *  Whether the component should ignore user edits.
     */
    var readOnly: Boolean
}
