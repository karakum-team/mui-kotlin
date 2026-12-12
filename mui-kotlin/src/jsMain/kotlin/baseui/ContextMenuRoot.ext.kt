// Automatically generated - do not modify!

package baseui

import seskar.js.JsValue

sealed /* union */
external interface ContextMenuRootChangeEventReason {
    companion object {
        @JsValue("trigger-hover")
        val triggerHover: ContextMenuRootChangeEventReason

        @JsValue("trigger-focus")
        val triggerFocus: ContextMenuRootChangeEventReason

        @JsValue("trigger-press")
        val triggerPress: ContextMenuRootChangeEventReason

        @JsValue("outside-press")
        val outsidePress: ContextMenuRootChangeEventReason

        @JsValue("focus-out")
        val focusOut: ContextMenuRootChangeEventReason

        @JsValue("list-navigation")
        val listNavigation: ContextMenuRootChangeEventReason

        @JsValue("escape-key")
        val escapeKey: ContextMenuRootChangeEventReason

        @JsValue("item-press")
        val itemPress: ContextMenuRootChangeEventReason

        @JsValue("close-press")
        val closePress: ContextMenuRootChangeEventReason

        @JsValue("sibling-open")
        val siblingOpen: ContextMenuRootChangeEventReason

        @JsValue("cancel-open")
        val cancelOpen: ContextMenuRootChangeEventReason

        @JsValue("imperative-action")
        val imperativeAction: ContextMenuRootChangeEventReason

        @JsValue("none")
        val none: ContextMenuRootChangeEventReason
    }
}
