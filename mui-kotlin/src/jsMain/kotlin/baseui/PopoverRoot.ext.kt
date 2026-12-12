// Automatically generated - do not modify!

package baseui

import seskar.js.JsValue

sealed /* union */
external interface PopoverRootChangeEventReason {
    companion object {
        @JsValue("trigger-hover")
        val triggerHover: PopoverRootChangeEventReason

        @JsValue("trigger-focus")
        val triggerFocus: PopoverRootChangeEventReason

        @JsValue("trigger-press")
        val triggerPress: PopoverRootChangeEventReason

        @JsValue("outside-press")
        val outsidePress: PopoverRootChangeEventReason

        @JsValue("escape-key")
        val escapeKey: PopoverRootChangeEventReason

        @JsValue("close-press")
        val closePress: PopoverRootChangeEventReason

        @JsValue("focus-out")
        val focusOut: PopoverRootChangeEventReason

        @JsValue("imperative-action")
        val imperativeAction: PopoverRootChangeEventReason

        @JsValue("none")
        val none: PopoverRootChangeEventReason
    }
}
