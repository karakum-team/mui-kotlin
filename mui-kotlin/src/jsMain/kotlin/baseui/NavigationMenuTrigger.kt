// Automatically generated - do not modify!

package baseui

import kotlinx.js.JsPlainObject

external interface NavigationMenuTriggerProps :
    NativeButtonProps,
    BaseUiButtonProps {
    /**
     * Whether the component should ignore user interaction.
     * @default false
     */
    override var disabled: Boolean?
}

@JsPlainObject
external interface NavigationMenuTriggerState {
    /**
     * If `true`, the popup is open and the item is active.
     */
    val open: Boolean

    /**
     * Whether the component should ignore user interaction.
     */
    val disabled: Boolean
}
