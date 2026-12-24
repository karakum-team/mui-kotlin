// Automatically generated - do not modify!

package baseui

external interface FieldControlProps :
    BaseUiInputProps {
    /**
     * Callback fired when the `value` changes. Use when controlled.
     */
    var onValueChange: ((value: String, eventDetails: FieldControlChangeEventDetails) -> Unit)?

    @Suppress("OVERRIDE_DEPRECATION")
    override var defaultValue: Any? /* string | number | readonly string[] */
}

external interface FieldControlState : FieldRootState

external interface FieldControlChangeEventDetails : BaseUIChangeEventDetails
