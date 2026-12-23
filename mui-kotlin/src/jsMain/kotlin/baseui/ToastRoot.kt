// Automatically generated - do not modify!

@file:Suppress(
    "VIRTUAL_MEMBER_HIDDEN",
    "VAR_TYPE_MISMATCH_ON_OVERRIDE",
)

package baseui

import kotlinx.js.JsPlainObject

external interface ToastRootProps :
    BaseUiDivProps {
    /**
     * The toast to render.
     */
    var toast: ToastRootToastObject<*>

    /**
     * Direction(s) in which the toast can be swiped to dismiss.
     * @default ['down', 'right']
     */
    var swipeDirection: Any? /* ToastRootSwipeDirection | ReadonlyArray<ToastRootSwipeDirection> */
}

@JsPlainObject
external interface ToastRootState {
    /**
     * The transition status of the component.
     */
    val transitionStatus: TransitionStatus?

    /**
     * Whether the toasts in the viewport are expanded.
     */
    val expanded: Boolean

    /**
     * Whether the toast was limited because the toast limit was exceeded.
     */
    val limited: Boolean

    /**
     * The type of the toast.
     */
    val type: String?

    /**
     * Whether the toast is being swiped.
     */
    val swiping: Boolean

    /**
     * The direction the toast is being swiped.
     */
    val swipeDirection: ToastRootSwipeDirection?
}
