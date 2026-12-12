// Automatically generated - do not modify!

@file:Suppress(
    "VIRTUAL_MEMBER_HIDDEN",
    "VAR_TYPE_MISMATCH_ON_OVERRIDE",
)

package baseui

import kotlinx.js.JsPlainObject
import web.dom.ElementId

external interface DrawerTriggerProps :
    NativeButtonProps,
    BaseUiButtonProps {
    /**
     * A handle to associate the trigger with a drawer.
     * Can be created with the Drawer.createHandle() method.
     */
    var handle: Any? /* DrawerHandle<Payload> */

    /**
     * A payload to pass to the drawer when it is opened.
     */
    var payload: Any? /* Payload */

    /**
     * ID of the trigger. In addition to being forwarded to the rendered element,
     * it is also used to specify the active trigger for drawers in controlled mode (with the Drawer.Root `triggerId` prop).
     */
    var id: ElementId?
}

@JsPlainObject
external interface DrawerTriggerState {
    /**
     * Whether the trigger is currently disabled.
     */
    val disabled: Boolean

    /**
     * Whether the drawer is currently open and was opened by this trigger.
     */
    val open: Boolean
}
