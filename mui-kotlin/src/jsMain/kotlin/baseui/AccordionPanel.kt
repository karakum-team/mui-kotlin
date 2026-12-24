// Automatically generated - do not modify!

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
