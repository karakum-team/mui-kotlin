// Automatically generated - do not modify!

@file:Suppress(
    "VIRTUAL_MEMBER_HIDDEN",
    "VAR_TYPE_MISMATCH_ON_OVERRIDE",
)

package baseui

import kotlinx.js.JsPlainObject
import web.dom.ElementId

external interface PopoverTriggerProps :
    NativeButtonProps,
    BaseUiButtonProps {
    /**
     * Whether the component renders a native `<button>` element when replacing it
     * via the `render` prop.
     * Set to `false` if the rendered element is not a button (e.g. `<div>`).
     * @default true
     */
    var nativeButton: Boolean?

    /**
     * A handle to associate the trigger with a popover.
     */
    var handle: Any? /* PopoverHandle<Payload> */

    /**
     * A payload to pass to the popover when it is opened.
     */
    var payload: Any? /* Payload */

    /**
     * ID of the trigger. In addition to being forwarded to the rendered element,
     * it is also used to specify the active trigger for the popover in controlled mode (with the PopoverRoot `triggerId` prop).
     */
    var id: ElementId?

    /**
     * Whether the popover should also open when the trigger is hovered.
     * @default false
     */
    var openOnHover: Boolean?

    /**
     * How long to wait before the popover may be opened on hover. Specified in milliseconds.
     *
     * Requires the `openOnHover` prop.
     * @default 300
     */
    var delay: Number?

    /**
     * How long to wait before closing the popover that was opened on hover.
     * Specified in milliseconds.
     *
     * Requires the `openOnHover` prop.
     * @default 0
     */
    var closeDelay: Number?
}

@JsPlainObject
external interface PopoverTriggerState {
    /**
     * Whether the trigger is currently disabled.
     */
    val disabled: Boolean

    /**
     * Whether the popover is currently open and was opened by this trigger.
     */
    val open: Boolean
}
