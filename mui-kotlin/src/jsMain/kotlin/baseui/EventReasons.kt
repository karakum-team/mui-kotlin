// Automatically generated - do not modify!

package baseui

import seskar.js.JsValue

sealed /* union */
external interface AccordionItemChangeEventReason {
    companion object {
        @JsValue("trigger-press")
        val triggerPress: AccordionItemChangeEventReason

        @JsValue("none")
        val none: AccordionItemChangeEventReason
    }
}

sealed /* union */
external interface AccordionRootChangeEventReason {
    companion object {
        @JsValue("trigger-press")
        val triggerPress: AccordionRootChangeEventReason

        @JsValue("none")
        val none: AccordionRootChangeEventReason
    }
}

typealias AlertDialogRootChangeEventReason = DialogRootChangeEventReason

sealed /* union */
external interface CheckboxGroupChangeEventReason {
    companion object {
        @JsValue("none")
        val none: CheckboxGroupChangeEventReason
    }
}

sealed /* union */
external interface CheckboxRootChangeEventReason {
    companion object {
        @JsValue("none")
        val none: CheckboxRootChangeEventReason
    }
}

sealed /* union */
external interface CollapsibleRootChangeEventReason {
    companion object {
        @JsValue("trigger-press")
        val triggerPress: CollapsibleRootChangeEventReason

        @JsValue("none")
        val none: CollapsibleRootChangeEventReason
    }
}

sealed /* union */
external interface DialogRootChangeEventReason {
    companion object {
        @JsValue("trigger-press")
        val triggerPress: DialogRootChangeEventReason

        @JsValue("outside-press")
        val outsidePress: DialogRootChangeEventReason

        @JsValue("escape-key")
        val escapeKey: DialogRootChangeEventReason

        @JsValue("close-press")
        val closePress: DialogRootChangeEventReason

        @JsValue("focus-out")
        val focusOut: DialogRootChangeEventReason

        @JsValue("imperative-action")
        val imperativeAction: DialogRootChangeEventReason

        @JsValue("none")
        val none: DialogRootChangeEventReason
    }
}

sealed /* union */
external interface DrawerRootChangeEventReason {
    companion object {
        @JsValue("trigger-press")
        val triggerPress: DrawerRootChangeEventReason

        @JsValue("outside-press")
        val outsidePress: DrawerRootChangeEventReason

        @JsValue("escape-key")
        val escapeKey: DrawerRootChangeEventReason

        @JsValue("close-watcher")
        val closeWatcher: DrawerRootChangeEventReason

        @JsValue("close-press")
        val closePress: DrawerRootChangeEventReason

        @JsValue("focus-out")
        val focusOut: DrawerRootChangeEventReason

        @JsValue("imperative-action")
        val imperativeAction: DrawerRootChangeEventReason

        @JsValue("swipe")
        val swipe: DrawerRootChangeEventReason

        @JsValue("none")
        val none: DrawerRootChangeEventReason
    }
}

typealias DrawerRootSnapPointChangeEventReason = DrawerRootChangeEventReason

sealed /* union */
external interface FieldControlChangeEventReason {
    companion object {
        @JsValue("none")
        val none: FieldControlChangeEventReason
    }
}

typealias InputChangeEventReason = FieldControlChangeEventReason

typealias MenuCheckboxItemChangeEventReason = MenuRootChangeEventReason

sealed /* union */
external interface MenuFilterProviderChangeEventReason {
    companion object {
        @JsValue("input-change")
        val inputChange: MenuFilterProviderChangeEventReason

        @JsValue("input-clear")
        val inputClear: MenuFilterProviderChangeEventReason

        @JsValue("clear-press")
        val clearPress: MenuFilterProviderChangeEventReason

        @JsValue("popup-close")
        val popupClose: MenuFilterProviderChangeEventReason
    }
}

typealias MenuRadioGroupChangeEventReason = MenuRootChangeEventReason

sealed /* union */
external interface MenuRootChangeEventReason {
    companion object {
        @JsValue("trigger-hover")
        val triggerHover: MenuRootChangeEventReason

        @JsValue("trigger-focus")
        val triggerFocus: MenuRootChangeEventReason

        @JsValue("trigger-press")
        val triggerPress: MenuRootChangeEventReason

        @JsValue("outside-press")
        val outsidePress: MenuRootChangeEventReason

        @JsValue("focus-out")
        val focusOut: MenuRootChangeEventReason

        @JsValue("list-navigation")
        val listNavigation: MenuRootChangeEventReason

        @JsValue("escape-key")
        val escapeKey: MenuRootChangeEventReason

        @JsValue("item-press")
        val itemPress: MenuRootChangeEventReason

        @JsValue("close-press")
        val closePress: MenuRootChangeEventReason

        @JsValue("sibling-open")
        val siblingOpen: MenuRootChangeEventReason

        @JsValue("cancel-open")
        val cancelOpen: MenuRootChangeEventReason

        @JsValue("imperative-action")
        val imperativeAction: MenuRootChangeEventReason

        @JsValue("none")
        val none: MenuRootChangeEventReason
    }
}

sealed /* union */
external interface MenuRootHighlightEventReason {
    companion object {
        @JsValue("keyboard")
        val keyboard: MenuRootHighlightEventReason

        @JsValue("pointer")
        val pointer: MenuRootHighlightEventReason

        @JsValue("none")
        val none: MenuRootHighlightEventReason
    }
}

typealias MenuSubmenuRootChangeEventReason = MenuRootChangeEventReason

sealed /* union */
external interface NumberFieldRootChangeEventReason {
    companion object {
        @JsValue("input-change")
        val inputChange: NumberFieldRootChangeEventReason

        @JsValue("input-clear")
        val inputClear: NumberFieldRootChangeEventReason

        @JsValue("input-blur")
        val inputBlur: NumberFieldRootChangeEventReason

        @JsValue("input-paste")
        val inputPaste: NumberFieldRootChangeEventReason

        @JsValue("keyboard")
        val keyboard: NumberFieldRootChangeEventReason

        @JsValue("increment-press")
        val incrementPress: NumberFieldRootChangeEventReason

        @JsValue("decrement-press")
        val decrementPress: NumberFieldRootChangeEventReason

        @JsValue("wheel")
        val wheel: NumberFieldRootChangeEventReason

        @JsValue("scrub")
        val scrub: NumberFieldRootChangeEventReason

        @JsValue("none")
        val none: NumberFieldRootChangeEventReason
    }
}

sealed /* union */
external interface NumberFieldRootCommitEventReason {
    companion object {
        @JsValue("input-blur")
        val inputBlur: NumberFieldRootCommitEventReason

        @JsValue("input-clear")
        val inputClear: NumberFieldRootCommitEventReason

        @JsValue("keyboard")
        val keyboard: NumberFieldRootCommitEventReason

        @JsValue("increment-press")
        val incrementPress: NumberFieldRootCommitEventReason

        @JsValue("decrement-press")
        val decrementPress: NumberFieldRootCommitEventReason

        @JsValue("wheel")
        val wheel: NumberFieldRootCommitEventReason

        @JsValue("scrub")
        val scrub: NumberFieldRootCommitEventReason

        @JsValue("none")
        val none: NumberFieldRootCommitEventReason
    }
}

sealed /* union */
external interface RadioGroupChangeEventReason {
    companion object {
        @JsValue("none")
        val none: RadioGroupChangeEventReason
    }
}

sealed /* union */
external interface SwitchRootChangeEventReason {
    companion object {
        @JsValue("none")
        val none: SwitchRootChangeEventReason
    }
}

sealed /* union */
external interface TabsRootChangeEventReason {
    companion object {
        @JsValue("none")
        val none: TabsRootChangeEventReason

        @JsValue("disabled")
        val disabled: TabsRootChangeEventReason

        @JsValue("missing")
        val missing: TabsRootChangeEventReason

        @JsValue("initial")
        val initial: TabsRootChangeEventReason
    }
}

sealed /* union */
external interface ToggleChangeEventReason {
    companion object {
        @JsValue("none")
        val none: ToggleChangeEventReason
    }
}

sealed /* union */
external interface ToggleGroupChangeEventReason {
    companion object {
        @JsValue("none")
        val none: ToggleGroupChangeEventReason
    }
}
