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

external interface AlertDialogRootProps : PropsWithChildren {
    /**
     * Whether the dialog is currently open.
     */
    var open: Boolean?

    /**
     * Whether the dialog is initially open.
     *
     * To render a controlled dialog, use the `open` prop instead.
     * @default false
     */
    var defaultOpen: Boolean?

    /**
     * Event handler called after any animations complete when the dialog is opened or closed.
     */
    var onOpenChangeComplete: ((open: Boolean) -> Unit)?

    /**
     * The content of the dialog.
     * This can be a regular React node or a render function that receives the `payload` of the active trigger.
     */
    override var children: ReactNode? /* React.ReactNode | PayloadChildRenderFunction<Payload> */

    /**
     * ID of the trigger that the dialog is associated with.
     * This is useful in conjunction with the `open` prop to create a controlled dialog.
     * There's no need to specify this prop when the dialog is uncontrolled (that is, when the `open` prop is not set).
     */
    var triggerId: String?

    /**
     * ID of the trigger that the dialog is associated with.
     * This is useful in conjunction with the `defaultOpen` prop to create an initially open dialog.
     */
    var defaultTriggerId: String?

    /**
     * Event handler called when the alert dialog is opened or closed.
     */
    var onOpenChange: ((open: Boolean, eventDetails: AlertDialogRootChangeEventDetails) -> Unit)?

    /**
     * A ref to imperative actions.
     * - `unmount`: Ends the closing phase of the alert dialog after an externally controlled closing animation finishes.
     * Call `preventUnmountOnClose()` in `onOpenChange` first, otherwise the alert dialog completes closing on its own.
     * Whether it leaves the DOM is decided by `keepMounted` on the portal.
     * - `close`: Closes the alert dialog imperatively when called.
     */
    var actionsRef: RefObject<AlertDialogRootActions>?

    /**
     * A handle to associate the alert dialog with a trigger.
     * If specified, allows external triggers to control the alert dialog's open state.
     * Can be created with the AlertDialog.createHandle() method.
     */
    var handle: Any? /* AlertDialogHandle<Payload> */
}

@JsPlainObject
external interface AlertDialogRootState

external interface AlertDialogRootChangeEventDetails : BaseUIChangeEventDetails {
    /** Prevents the popup from unmounting until the `unmount` action is called. */
    var preventUnmountOnClose: () -> Unit
}
