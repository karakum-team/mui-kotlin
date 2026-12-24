// Automatically generated - do not modify!

package baseui

external interface ToolbarButtonProps :
    NativeButtonProps,
    BaseUiButtonProps {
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
}

external interface ToolbarButtonState : ToolbarRootState {
    /**
     * Whether the component is disabled.
     */
    override var disabled: Boolean

    /**
     * Whether the component remains focusable when disabled.
     */
    var focusable: Boolean
}
