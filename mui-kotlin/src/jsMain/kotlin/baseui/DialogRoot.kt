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

external interface DialogRootProps : PropsWithChildren {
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
     * Determines if the dialog enters a modal state when open.
     * - `true`: user interaction is limited to just the dialog: focus is trapped, document page scroll is locked, and pointer interactions on outside elements are disabled.
     * - `false`: user interaction with the rest of the document is allowed.
     * - `'trap-focus'`: focus is trapped inside the dialog, but document page scroll is not locked and pointer interactions outside of it remain enabled.
     *
     * When `modal` is `true` or `'trap-focus'`, render `<Dialog.Close>` inside `<Dialog.Popup>` so
     * touch screen readers can escape the popup.
     * @default true
     */
    var modal: Any? /* boolean | 'trap-focus' */

    /**
     * Event handler called when the dialog is opened or closed.
     */
    var onOpenChange: ((open: Boolean, eventDetails: DialogRootChangeEventDetails) -> Unit)?

    /**
     * Event handler called after any animations complete when the dialog is opened or closed.
     */
    var onOpenChangeComplete: ((open: Boolean) -> Unit)?

    /**
     * Whether to prevent the dialog from closing on outside presses.
     * For non-modal dialogs, this also prevents the dialog from closing when focus moves outside of it.
     * @default false
     */
    var disablePointerDismissal: Boolean?

    /**
     * A ref to imperative actions.
     * - `unmount`: Ends the closing phase of the dialog after an externally controlled closing animation finishes.
     * Call `preventUnmountOnClose()` in `onOpenChange` first, otherwise the dialog completes closing on its own.
     * Whether it leaves the DOM is decided by `keepMounted` on the portal.
     * - `close`: Closes the dialog imperatively when called.
     */
    var actionsRef: RefObject<DialogRootActions>?

    /**
     * A handle to associate the dialog with a trigger.
     * If specified, allows external triggers to control the dialog's open state.
     * Can be created with the Dialog.createHandle() method.
     */
    var handle: Any? /* DialogHandle<Payload> */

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
}

@JsPlainObject
external interface DialogRootState

external interface DialogRootActions {
    fun unmount()
    fun close()
}

external interface DialogRootChangeEventDetails : BaseUIChangeEventDetails {
    /** Prevents the popup from unmounting until the `unmount` action is called. */
    var preventUnmountOnClose: () -> Unit
}
