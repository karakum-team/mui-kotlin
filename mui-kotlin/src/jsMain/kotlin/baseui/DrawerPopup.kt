// Automatically generated - do not modify!

@file:Suppress(
    "VIRTUAL_MEMBER_HIDDEN",
    "VAR_TYPE_MISMATCH_ON_OVERRIDE",
)

package baseui

import kotlinx.js.JsPlainObject

external interface DrawerPopupProps :
    BaseUiDivProps {
    /**
     * Determines the element to focus when the drawer is opened.
     *
     * - `false`: Do not move focus.
     * - `true`: Move focus based on the default behavior (first tabbable element or popup).
     * - `RefObject`: Move focus to the ref element.
     * - `function`: Called with the interaction type (`mouse`, `touch`, `pen`, or `keyboard`).
     *   Return an element to focus, `true` to use the default behavior, or `false`/`undefined` to do nothing.
     */
    var initialFocus: Any? /* boolean | React.RefObject<HTMLElement | null> | ((openType: InteractionType) => boolean | HTMLElement | null | void) */

    /**
     * Determines the element to focus when the drawer is closed.
     *
     * - `false`: Do not move focus.
     * - `true`: Move focus based on the default behavior (trigger or previously focused element).
     * - `RefObject`: Move focus to the ref element.
     * - `function`: Called with the interaction type (`mouse`, `touch`, `pen`, or `keyboard`).
     *   Return an element to focus, `true` to use the default behavior, or `false`/`undefined` to do nothing.
     */
    var finalFocus: Any? /* boolean | React.RefObject<HTMLElement | null> | ((closeType: InteractionType) => boolean | HTMLElement | null | void) */
}

@JsPlainObject
external interface DrawerPopupState {
    /**
     * Whether the drawer is currently open.
     */
    val open: Boolean

    /**
     * The transition status of the component.
     */
    val transitionStatus: TransitionStatus?

    /**
     * Whether the active snap point is the full-height expanded state.
     */
    val expanded: Boolean

    /**
     * Whether the drawer is nested within a parent drawer.
     */
    val nested: Boolean

    /**
     * Whether the drawer has nested drawers open.
     */
    val nestedDrawerOpen: Boolean

    /**
     * Whether a nested drawer is currently being swiped.
     */
    val nestedDrawerSwiping: Boolean

    /**
     * The swipe direction used to dismiss the drawer.
     */
    val swipeDirection: DrawerSwipeDirection

    /**
     * Whether the drawer is being swiped.
     */
    val swiping: Boolean
}
