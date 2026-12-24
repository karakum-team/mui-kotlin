// Automatically generated - do not modify!

package baseui

external interface ToolbarInputProps :
    BaseUiInputProps {
    /**
     * When `true` the item is disabled.
     * @default false
     */
    override var disabled: Boolean?

    /**
     * When `true` the item remains focusable when disabled.
     * @default true
     */
    var focusableWhenDisabled: Boolean?

    @Suppress("OVERRIDE_DEPRECATION")
    override var defaultValue: Any? /* string | number | readonly string[] */
}

external interface ToolbarInputState : ToolbarRootState {
    /**
     * Whether the component is disabled.
     */
    override var disabled: Boolean

    /**
     * Whether the component remains focusable when disabled.
     */
    var focusable: Boolean
}
