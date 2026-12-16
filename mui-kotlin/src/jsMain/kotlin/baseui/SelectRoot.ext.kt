// Automatically generated - do not modify!

package baseui

import seskar.js.JsValue

sealed /* union */
external interface SelectRootChangeEventReason {
    companion object {
        @JsValue("trigger-press")
        val triggerPress: SelectRootChangeEventReason

        @JsValue("outside-press")
        val outsidePress: SelectRootChangeEventReason

        @JsValue("escape-key")
        val escapeKey: SelectRootChangeEventReason

        @JsValue("window-resize")
        val windowResize: SelectRootChangeEventReason

        @JsValue("item-press")
        val itemPress: SelectRootChangeEventReason

        @JsValue("focus-out")
        val focusOut: SelectRootChangeEventReason

        @JsValue("list-navigation")
        val listNavigation: SelectRootChangeEventReason

        @JsValue("cancel-open")
        val cancelOpen: SelectRootChangeEventReason

        @JsValue("imperative-action")
        val imperativeAction: SelectRootChangeEventReason

        @JsValue("none")
        val none: SelectRootChangeEventReason
    }
}
