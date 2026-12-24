// Automatically generated - do not modify!

package baseui

import kotlinx.js.JsPlainObject

external interface ComboboxClearProps :
    NativeButtonProps,
    BaseUiButtonProps {
    /**
     * Whether the component should ignore user interaction.
     * @default false
     */
    override var disabled: Boolean?

    /**
     * Whether the component should remain mounted in the DOM when not visible.
     * @default false
     */
    var keepMounted: Boolean?
}

@JsPlainObject
external interface ComboboxClearState {
    /**
     * Whether the popup is open.
     */
    val open: Boolean

    /**
     * Whether the component should ignore user interaction.
     */
    val disabled: Boolean

    /**
     * Whether the clear button should be visible.
     */
    val visible: Boolean

    /**
     * The transition status of the component.
     */
    val transitionStatus: TransitionStatus?
}
