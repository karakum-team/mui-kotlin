// Automatically generated - do not modify!

@file:Suppress(
    "VIRTUAL_MEMBER_HIDDEN",
    "VAR_TYPE_MISMATCH_ON_OVERRIDE",
)

package baseui

import kotlinx.js.JsPlainObject
import react.RefObject

external interface NavigationMenuRootProps<Value> :
    BaseUiNavProps {
    /**
     * A ref to imperative actions.
     * - `unmount`: Ends the closing phase of the navigation menu popup after an externally controlled closing animation finishes.
     * Call `preventUnmountOnClose()` in `onValueChange` first, otherwise the navigation menu popup completes closing on its own.
     * Whether it leaves the DOM is decided by `keepMounted` on the portal.
     * - `close`: Closes the navigation menu imperatively when called.
     */
    var actionsRef: RefObject<NavigationMenuRootActions>?

    /**
     * Event handler called after any animations complete when the navigation menu is closed.
     */
    var onOpenChangeComplete: ((open: Boolean) -> Unit)?

    /**
     * The controlled value of the navigation menu item that should be currently open.
     * When non-nullish, the menu will be open. When nullish, the menu will be closed.
     *
     * To render an uncontrolled navigation menu, use the `defaultValue` prop instead.
     * @default null
     */
    var value: Value?

    /**
     * The uncontrolled value of the item that should be initially selected.
     *
     * To render a controlled navigation menu, use the `value` prop instead.
     * @default null
     */
    var defaultValue: Value?

    /**
     * Callback fired when the value changes.
     */
    var onValueChange: ((value: Value?, eventDetails: NavigationMenuRootChangeEventDetails) -> Unit)?

    /**
     * How long to wait before opening the navigation popup. Specified in milliseconds.
     * @default 50
     */
    var delay: Int?

    /**
     * How long to wait before closing the navigation popup. Specified in milliseconds.
     * @default 50
     */
    var closeDelay: Int?

    /**
     * The orientation of the navigation menu.
     * @default 'horizontal'
     */
    var orientation: Orientation?
}

@JsPlainObject
external interface NavigationMenuRootState {
    /**
     * If `true`, the popup is open.
     */
    val open: Boolean

    /**
     * Whether the navigation menu is nested.
     */
    val nested: Boolean
}

external interface NavigationMenuRootActions {
    fun unmount()
    fun close()
}

external interface NavigationMenuRootChangeEventDetails : NavigationMenuRootChangeEventBase {
    /** Prevents the popup from unmounting until the `unmount` action is called. */
    var preventUnmountOnClose: () -> Unit
}
