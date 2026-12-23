// Automatically generated - do not modify!

@file:Suppress(
    "VIRTUAL_MEMBER_HIDDEN",
    "VAR_TYPE_MISMATCH_ON_OVERRIDE",
)

package baseui

import kotlinx.js.JsPlainObject

external interface ToastContentProps :
    BaseUiDivProps

@JsPlainObject
external interface ToastContentState {
    /**
     * Whether the toast viewport is expanded.
     */
    val expanded: Boolean

    /**
     * Whether the toast is behind the frontmost toast in the stack.
     */
    val behind: Boolean
}
