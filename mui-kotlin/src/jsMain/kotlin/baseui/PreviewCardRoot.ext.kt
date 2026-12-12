// Automatically generated - do not modify!

package baseui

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
