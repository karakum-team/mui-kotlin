// Automatically generated - do not modify!

@file:Suppress(
    "VIRTUAL_MEMBER_HIDDEN",
    "VAR_TYPE_MISMATCH_ON_OVERRIDE",
)

package baseui

import kotlinx.js.JsPlainObject

external interface TooltipTriggerProps<Payload> :
    BaseUiButtonProps {
    /**
     * A handle to associate the trigger with a tooltip.
     */
    var handle: Any? /* TooltipHandle<Payload> */

    /**
     * A payload to pass to the tooltip when it is opened.
     */
    var payload: Payload?

    /**
     * How long to wait before opening the tooltip on hover. Specified in milliseconds.
     * @default 600
     */
    var delay: Int?

    /**
     * Whether the tooltip should close when this trigger is clicked.
     * @default true
     */
    var closeOnClick: Boolean?

    /**
     * How long to wait before closing the tooltip. Specified in milliseconds.
     * @default 0
     */
    var closeDelay: Int?

    /**
     * If `true`, the tooltip will not open when interacting with this trigger.
     * Note that this doesn't apply the `disabled` attribute to the trigger element.
     * If you want to disable the trigger element itself, you can pass the `disabled` prop to the trigger element via the `render` prop.
     * @default false
     */
    var disabled: Boolean?
}

@JsPlainObject
external interface TooltipTriggerState {
    /**
     * Whether the tooltip is currently open and was opened by this trigger.
     */
    val open: Boolean
}
