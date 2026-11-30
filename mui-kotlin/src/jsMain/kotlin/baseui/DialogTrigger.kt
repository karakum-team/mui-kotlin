// Automatically generated - do not modify!

@file:Suppress(
    "VIRTUAL_MEMBER_HIDDEN",
    "VAR_TYPE_MISMATCH_ON_OVERRIDE",
)

package baseui

import kotlinx.js.JsPlainObject
import web.dom.ElementId

external interface DialogTriggerProps :
    NativeButtonProps,
    BaseUiButtonProps {
    /**
     * A handle to associate the trigger with a dialog.
     * Can be created with the Dialog.createHandle() method.
     */
    var handle: Any? /* DialogHandle<Payload> */

    /**
     * A payload to pass to the dialog when it is opened.
     */
    var payload: Any? /* Payload */

    /**
     * ID of the trigger. In addition to being forwarded to the rendered element,
     * it is also used to specify the active trigger for the dialog in controlled mode (with the DialogRoot `triggerId` prop).
     */
    var id: ElementId?
}

@JsPlainObject
external interface DialogTriggerState {
    /**
     * Whether the trigger is currently disabled.
     */
    val disabled: Boolean

    /**
     * Whether the dialog is currently open and was opened by this trigger.
     */
    val open: Boolean
}
