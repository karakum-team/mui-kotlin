// Automatically generated - do not modify!

@file:Suppress(
    "VIRTUAL_MEMBER_HIDDEN",
    "VAR_TYPE_MISMATCH_ON_OVERRIDE",
)

package baseui

import js.array.ReadonlyArray
import kotlinx.js.JsPlainObject
import react.PropsWithChildren
import react.ReactNode
import react.RefObject

external interface DrawerRootProps : PropsWithChildren {
    /**
     * Whether the drawer is currently open.
     */
    var open: Boolean?

    /**
     * Whether the drawer is initially open.
     *
     * To render a controlled drawer, use the `open` prop instead.
     * @default false
     */
    var defaultOpen: Boolean?

    /**
     * Determines if the drawer enters a modal state when open.
     * - `true`: user interaction is limited to just the drawer: focus is trapped, document page scroll is locked, and pointer interactions on outside elements are disabled.
     * - `false`: user interaction with the rest of the document is allowed.
     * - `'trap-focus'`: focus is trapped inside the drawer, but document page scroll is not locked and pointer interactions outside of it remain enabled.
     * @default true
     */
    var modal: Any? /* boolean | 'trap-focus' */

    /**
     * Event handler called when the drawer is opened or closed.
     */
    var onOpenChange: ((open: Boolean, eventDetails: DrawerRootChangeEventDetails) -> Unit)?

    /**
     * Event handler called after any animations complete when the drawer is opened or closed.
     */
    var onOpenChangeComplete: ((open: Boolean) -> Unit)?

    /**
     * Whether to prevent the drawer from closing on outside presses.
     * For non-modal drawers, this also prevents the drawer from closing when focus moves outside of it.
     * @default false
     */
    var disablePointerDismissal: Boolean?

    /**
     * A ref to imperative actions.
     * - `unmount`: Ends the closing phase of the drawer after an externally controlled closing animation finishes.
     * Call `preventUnmountOnClose()` in `onOpenChange` first, otherwise the drawer completes closing on its own.
     * Whether it leaves the DOM is decided by `keepMounted` on the portal.
     * - `close`: Closes the drawer imperatively when called.
     */
    var actionsRef: RefObject<DrawerRootActions>?

    /**
     * A handle to associate the drawer with a trigger.
     * If specified, allows detached triggers to control the drawer's open state.
     * Can be created with the Drawer.createHandle() method.
     */
    var handle: Any? /* DrawerHandle<Payload> */

    /**
     * ID of the trigger that the drawer is associated with.
     * This is useful in conjunction with the `open` prop to create a controlled drawer.
     * There's no need to specify this prop when the drawer is uncontrolled (that is, when the `open` prop is not set).
     */
    var triggerId: String?

    /**
     * ID of the trigger that the drawer is associated with.
     * This is useful in conjunction with the `defaultOpen` prop to create an initially open drawer.
     */
    var defaultTriggerId: String?

    /**
     * The content of the drawer.
     */
    override var children: ReactNode? /* React.ReactNode | PayloadChildRenderFunction<Payload> */

    /**
     * The swipe direction used to dismiss the drawer.
     * @default 'down'
     */
    var swipeDirection: DrawerSwipeDirection?

    /**
     * Snap points used to position the drawer.
     * Use numbers between 0 and 1 to represent fractions of the viewport height,
     * numbers greater than 1 as pixel values, or strings in `px`/`rem` units
     * (for example, `'148px'` or `'30rem'`).
     */
    var snapPoints: ReadonlyArray<Any /* number | string */>?

    /**
     * Disables velocity-based snap skipping so drag distance determines the next snap point.
     * @default false
     */
    var snapToSequentialPoints: Boolean?

    /**
     * The currently active snap point. Use with `onSnapPointChange` to control the snap point.
     */
    var snapPoint: Any /* number | string */?

    /**
     * The initial snap point value when uncontrolled.
     */
    var defaultSnapPoint: Any /* number | string */?

    /**
     * Callback fired when the snap point changes.
     */
    var onSnapPointChange: ((snapPoint: Any /* Any /* Number | String */ */?, eventDetails: DrawerRootSnapPointChangeEventDetails) -> Unit)?
}

@JsPlainObject
external interface DrawerRootState

external interface DrawerRootActions {
    fun unmount()
    fun close()
}

external interface DrawerRootChangeEventDetails : BaseUIChangeEventDetails {
    /** Prevents the popup from unmounting until the `unmount` action is called. */
    var preventUnmountOnClose: () -> Unit
}

external interface DrawerRootSnapPointChangeEventDetails : BaseUIChangeEventDetails
