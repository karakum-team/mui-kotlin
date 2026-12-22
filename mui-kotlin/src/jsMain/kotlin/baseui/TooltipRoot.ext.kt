// Automatically generated - do not modify!

package baseui

import js.reflect.unsafeCast
import seskar.js.JsValue

sealed /* union */
external interface TooltipRootChangeEventReason {
    companion object {
        @JsValue("trigger-hover")
        val triggerHover: TooltipRootChangeEventReason

        @JsValue("trigger-focus")
        val triggerFocus: TooltipRootChangeEventReason

        @JsValue("trigger-press")
        val triggerPress: TooltipRootChangeEventReason

        @JsValue("outside-press")
        val outsidePress: TooltipRootChangeEventReason

        @JsValue("escape-key")
        val escapeKey: TooltipRootChangeEventReason

        @JsValue("disabled")
        val disabled: TooltipRootChangeEventReason

        @JsValue("imperative-action")
        val imperativeAction: TooltipRootChangeEventReason

        @JsValue("none")
        val none: TooltipRootChangeEventReason
    }
}

/**
 * Render this tooltip from the active trigger's payload, which can be absent.
 * Use this callback as the only source of children for the root.
 */
fun <P> TooltipRootProps<P>.children(
    block: PayloadChildRenderFunction<P>,
) {
    children = unsafeCast(block)
}
