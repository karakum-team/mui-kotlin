// Automatically generated - do not modify!

package baseui

external interface AutocompleteInputGroupProps :
    BaseUiDivProps

external interface AutocompleteInputGroupState : FieldRootState {
    /**
     * Whether the corresponding popup is open.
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
}
