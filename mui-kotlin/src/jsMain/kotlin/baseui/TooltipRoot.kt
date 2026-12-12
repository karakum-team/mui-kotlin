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

external interface TooltipRootProps<Payload> : PropsWithChildren {
    /**
     * Whether the tooltip is initially open.
     *
     * To render a controlled tooltip, use the `open` prop instead.
     * @default false
     */
    var defaultOpen: Boolean?

    /**
     * Whether the tooltip is currently open.
     */
    var open: Boolean?

    /**
     * Event handler called when the tooltip is opened or closed.
     */
    var onOpenChange: ((open: Boolean, eventDetails: TooltipRootChangeEventDetails) -> Unit)?

    /**
     * Event handler called after any animations complete when the tooltip is opened or closed.
     */
    var onOpenChangeComplete: ((open: Boolean) -> Unit)?

    /**
     * Whether the tooltip contents can be hovered without closing the tooltip.
     * @default false
     */
    var disableHoverablePopup: Boolean?

    /**
     * Determines which axis the tooltip should track the cursor on.
     * @default 'none'
     */
    var trackCursorAxis: TooltipTrackCursorAxis?

    /**
     * A ref to imperative actions.
     * - `unmount`: Ends the closing phase of the tooltip after an externally controlled closing animation finishes.
     * Call `preventUnmountOnClose()` in `onOpenChange` first, otherwise the tooltip completes closing on its own.
     * Whether it leaves the DOM is decided by `keepMounted` on the portal.
     * - `close`: Closes the tooltip imperatively when called.
     */
    var actionsRef: RefObject<TooltipRootActions>?

    /**
     * Whether the tooltip is disabled.
     * @default false
     */
    var disabled: Boolean?

    /**
     * A handle to associate the tooltip with a trigger.
     * If specified, allows external triggers to control the tooltip's open state.
     * Can be created with the Tooltip.createHandle() method.
     */
    var handle: Any? /* TooltipHandle<Payload> */

    /**
     * The content of the tooltip.
     * This can be a regular React node or a render function that receives the `payload` of the active trigger.
     */
    override var children: ReactNode? /* React.ReactNode | PayloadChildRenderFunction<Payload> */

    /**
     * ID of the trigger that the tooltip is associated with.
     * This is useful in conjunction with the `open` prop to create a controlled tooltip.
     * There's no need to specify this prop when the tooltip is uncontrolled (that is, when the `open` prop is not set).
     */
    var triggerId: String?

    /**
     * ID of the trigger that the tooltip is associated with.
     * This is useful in conjunction with the `defaultOpen` prop to create an initially open tooltip.
     */
    var defaultTriggerId: String?
}

@JsPlainObject
external interface TooltipRootState

external interface TooltipRootActions {
    fun unmount()
    fun close()
}

external interface TooltipRootChangeEventDetails : TooltipRootChangeEventBase {
    /** Prevents the popup from unmounting until the `unmount` action is called. */
    var preventUnmountOnClose: () -> Unit
}
