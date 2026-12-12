// Automatically generated - do not modify!

@file:Suppress(
    "VIRTUAL_MEMBER_HIDDEN",
    "VAR_TYPE_MISMATCH_ON_OVERRIDE",
)

package baseui

import kotlinx.js.JsPlainObject
import react.PropsWithChildren
import react.ReactNode
import react.RefObject

external interface PopoverRootProps : PropsWithChildren {
    /**
     * Whether the popover is initially open.
     *
     * To render a controlled popover, use the `open` prop instead.
     * @default false
     */
    var defaultOpen: Boolean?

    /**
     * Whether the popover is currently open.
     */
    var open: Boolean?

    /**
     * Event handler called when the popover is opened or closed.
     */
    var onOpenChange: ((open: Boolean, eventDetails: PopoverRootChangeEventDetails) -> Unit)?

    /**
     * Event handler called after any animations complete when the popover is opened or closed.
     */
    var onOpenChangeComplete: ((open: Boolean) -> Unit)?

    /**
     * A ref to imperative actions.
     * - `unmount`: Ends the closing phase of the popover after an externally controlled closing animation finishes.
     * Call `preventUnmountOnClose()` in `onOpenChange` first, otherwise the popover completes closing on its own.
     * Whether it leaves the DOM is decided by `keepMounted` on the portal.
     * - `close`: Closes the popover imperatively when called.
     */
    var actionsRef: RefObject<PopoverRootActions>?

    /**
     * Determines if the popover enters a modal state when open.
     * - `true`: user interaction is limited to the popover: document page scroll is locked, and pointer interactions on outside elements are disabled.
     * - `false`: user interaction with the rest of the document is allowed.
     * - `'trap-focus'`: focus is trapped inside the popover, but document page scroll is not locked and pointer interactions outside of it remain enabled.
     *
     * On touch devices, a `true` modal blocks outside taps but leaves the page scrollable unless the popup spans nearly the full viewport width, matching native iOS behavior.
     *
     * When `modal` is `true`, focus trapping is enabled only if `<Popover.Close>` is rendered
     * inside `<Popover.Popup>`. It can be visually hidden with your own CSS if needed, such as
     * Tailwind's `sr-only` utility.
     *
     * When `modal` is `'trap-focus'`, render `<Popover.Close>` inside `<Popover.Popup>` so touch
     * screen readers can escape the popup.
     * @default false
     */
    var modal: Any? /* boolean | 'trap-focus' */

    /**
     * ID of the trigger that the popover is associated with.
     * This is useful in conjunction with the `open` prop to create a controlled popover.
     * There's no need to specify this prop when the popover is uncontrolled (that is, when the `open` prop is not set).
     */
    var triggerId: String?

    /**
     * ID of the trigger that the popover is associated with.
     * This is useful in conjunction with the `defaultOpen` prop to create an initially open popover.
     */
    var defaultTriggerId: String?

    /**
     * A handle to associate the popover with a trigger.
     * If specified, allows external triggers to control the popover's open state.
     */
    var handle: Any? /* PopoverHandle<Payload> */

    /**
     * The content of the popover.
     * This can be a regular React node or a render function that receives the `payload` of the active trigger.
     */
    override var children: ReactNode? /* React.ReactNode | PayloadChildRenderFunction<Payload> */
}

@JsPlainObject
external interface PopoverRootState

external interface PopoverRootActions {
    fun unmount()
    fun close()
}

external interface PopoverRootChangeEventDetails : PopoverRootChangeEventBase {
    /** Prevents the popup from unmounting until the `unmount` action is called. */
    var preventUnmountOnClose: () -> Unit
}
