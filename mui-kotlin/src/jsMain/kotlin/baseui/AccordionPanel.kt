// Automatically generated - do not modify!

@file:Suppress(
    "VIRTUAL_MEMBER_HIDDEN",
    "VAR_TYPE_MISMATCH_ON_OVERRIDE",
)

package baseui

import kotlinx.js.JsPlainObject

external interface AccordionPanelProps :
    BaseUiDivProps {
    var hiddenUntilFound: Boolean?

    var keepMounted: Boolean?
}

@JsPlainObject
external interface AccordionPanelState : AccordionItemState {
    /**
     * The transition status of the component.
     */
    val transitionStatus: TransitionStatus?
}
