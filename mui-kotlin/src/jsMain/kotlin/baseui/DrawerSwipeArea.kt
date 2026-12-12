// Automatically generated - do not modify!

@file:Suppress(
    "VIRTUAL_MEMBER_HIDDEN",
    "VAR_TYPE_MISMATCH_ON_OVERRIDE",
)

package baseui

import kotlinx.js.JsPlainObject

external interface DrawerSwipeAreaProps :
    BaseUiDivProps {
    /**
     * Whether the swipe area is disabled.
     * @default false
     */
    var disabled: Boolean?

    /**
     * The swipe direction that opens the drawer.
     * Defaults to the opposite of `Drawer.Root` `swipeDirection`.
     */
    var swipeDirection: DrawerSwipeDirection?
}

@JsPlainObject
external interface DrawerSwipeAreaState {
    /**
     * Whether the drawer is currently open.
     */
    val open: Boolean

    /**
     * Whether the swipe area is currently being swiped.
     */
    val swiping: Boolean

    /**
     * The swipe direction that opens the drawer.
     */
    val swipeDirection: DrawerSwipeDirection

    /**
     * Whether the swipe area is disabled.
     */
    val disabled: Boolean
}
