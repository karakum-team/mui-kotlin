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

external interface PreviewCardRootProps<Payload> : PropsWithChildren {
    /**
     * Whether the preview card is initially open.
     *
     * To render a controlled preview card, use the `open` prop instead.
     * @default false
     */
    var defaultOpen: Boolean?

    /**
     * Whether the preview card is currently open.
     */
    var open: Boolean?

    /**
     * Event handler called when the preview card is opened or closed.
     */
    var onOpenChange: ((open: Boolean, eventDetails: PreviewCardRootChangeEventDetails) -> Unit)?

    /**
     * Event handler called after any animations complete when the preview card is opened or closed.
     */
    var onOpenChangeComplete: ((open: Boolean) -> Unit)?

    /**
     * A ref to imperative actions.
     * - `unmount`: Ends the closing phase of the preview card after an externally controlled closing animation finishes.
     * Call `preventUnmountOnClose()` in `onOpenChange` first, otherwise the preview card completes closing on its own.
     * Whether it leaves the DOM is decided by `keepMounted` on the portal.
     * - `close`: Closes the preview card imperatively when called.
     */
    var actionsRef: RefObject<PreviewCardRootActions>?

    /**
     * A handle to associate the preview card with a trigger.
     * If specified, allows external triggers to control the card's open state.
     * Can be created with the PreviewCard.createHandle() method.
     */
    var handle: Any? /* PreviewCardHandle<Payload> */

    /**
     * The content of the preview card.
     * This can be a regular React node or a render function that receives the `payload` of the active trigger.
     */
    override var children: ReactNode? /* React.ReactNode | PayloadChildRenderFunction<Payload> */

    /**
     * ID of the trigger that the preview card is associated with.
     * This is useful in conjunction with the `open` prop to create a controlled preview card.
     * There's no need to specify this prop when the preview card is uncontrolled (that is, when the `open` prop is not set).
     */
    var triggerId: String?

    /**
     * ID of the trigger that the preview card is associated with.
     * This is useful in conjunction with the `defaultOpen` prop to create an initially open preview card.
     */
    var defaultTriggerId: String?
}

@JsPlainObject
external interface PreviewCardRootState

external interface PreviewCardRootActions {
    fun unmount()
    fun close()
}

external interface PreviewCardRootChangeEventDetails : PreviewCardRootChangeEventBase {
    /** Prevents the popup from unmounting until the `unmount` action is called. */
    var preventUnmountOnClose: () -> Unit
}
