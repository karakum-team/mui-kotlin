// Automatically generated - do not modify!

package baseui

import kotlinx.js.JsPlainObject
import react.PropsWithChildren
import react.ReactNode

external interface ComboboxItemIndicatorProps :
    BaseUiSpanProps,
    PropsWithChildren {
    override var children: ReactNode?

    /**
     * Whether to keep the HTML element in the DOM when the item is not selected.
     * @default false
     */
    var keepMounted: Boolean?
}

@JsPlainObject
external interface ComboboxItemIndicatorState {
    /**
     * Whether the item is selected.
     */
    val selected: Boolean

    /**
     * The transition status of the component.
     */
    val transitionStatus: TransitionStatus?
}
