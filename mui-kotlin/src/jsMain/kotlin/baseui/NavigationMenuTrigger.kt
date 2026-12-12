// Automatically generated - do not modify!

@file:Suppress(
    "VIRTUAL_MEMBER_HIDDEN",
    "VAR_TYPE_MISMATCH_ON_OVERRIDE",
)

package baseui

import kotlinx.js.JsPlainObject

external interface NavigationMenuTriggerProps :
    NativeButtonProps,
    BaseUiButtonProps {
    /**
     * Whether the component should ignore user interaction.
     * @default false
     */
    var disabled: Boolean?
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
