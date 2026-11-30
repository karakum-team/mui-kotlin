// Automatically generated - do not modify!

@file:Suppress(
    "VIRTUAL_MEMBER_HIDDEN",
    "VAR_TYPE_MISMATCH_ON_OVERRIDE",
)

package baseui

import kotlinx.js.JsPlainObject

external interface DialogBackdropProps :
    BaseUiDivProps {
    /**
     * Whether the backdrop is forced to render even when nested.
     * @default false
     */
    var forceRender: Boolean?
}

@JsPlainObject
external interface DialogBackdropState {
    /**
     * Whether the dialog is currently open.
     */
    val open: Boolean

    /**
     * The transition status of the component.
     */
    val transitionStatus: TransitionStatus?
}
