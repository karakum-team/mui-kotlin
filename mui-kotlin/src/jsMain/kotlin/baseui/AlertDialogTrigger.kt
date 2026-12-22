// Automatically generated - do not modify!

@file:Suppress(
    "VIRTUAL_MEMBER_HIDDEN",
    "VAR_TYPE_MISMATCH_ON_OVERRIDE",
)

package baseui

import kotlinx.js.JsPlainObject
import web.dom.ElementId

external interface AlertDialogTriggerProps<Payload> :
    NativeButtonProps,
    BaseUiButtonProps {
    /**
     * A payload to pass to the dialog when it is opened.
     */
    var payload: Payload?

    /**
     * ID of the trigger. In addition to being forwarded to the rendered element,
     * it is also used to specify the active trigger for the dialog in controlled mode (with the DialogRoot `triggerId` prop).
     */
    var id: ElementId?

    /**
     * A handle to associate the trigger with an alert dialog.
     * Can be created with the AlertDialog.createHandle() method.
     */
    var handle: AlertDialogHandle<Payload>?
}

@JsPlainObject
external interface AlertDialogTriggerState : DialogTriggerState
