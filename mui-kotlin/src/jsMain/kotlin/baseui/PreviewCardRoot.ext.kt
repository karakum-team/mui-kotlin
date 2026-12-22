// Automatically generated - do not modify!

package baseui

import js.reflect.unsafeCast
import seskar.js.JsValue

sealed /* union */
external interface PreviewCardRootChangeEventReason {
    companion object {
        @JsValue("trigger-hover")
        val triggerHover: PreviewCardRootChangeEventReason

        @JsValue("trigger-focus")
        val triggerFocus: PreviewCardRootChangeEventReason

        @JsValue("trigger-press")
        val triggerPress: PreviewCardRootChangeEventReason

        @JsValue("outside-press")
        val outsidePress: PreviewCardRootChangeEventReason

        @JsValue("escape-key")
        val escapeKey: PreviewCardRootChangeEventReason

        @JsValue("imperative-action")
        val imperativeAction: PreviewCardRootChangeEventReason

        @JsValue("none")
        val none: PreviewCardRootChangeEventReason
    }
}

/**
 * Render this preview card from the active trigger's payload, which can be absent.
 * Use this callback as the only source of children for the root.
 */
fun <P> PreviewCardRootProps<P>.children(
    block: PayloadChildRenderFunction<P>,
) {
    children = unsafeCast(block)
}
