// Automatically generated - do not modify!

@file:Suppress(
    "VIRTUAL_MEMBER_HIDDEN",
    "VAR_TYPE_MISMATCH_ON_OVERRIDE",
)

package baseui

import kotlinx.js.JsPlainObject

external interface DrawerBackdropProps :
    BaseUiDivProps {
    /**
     * Whether the backdrop is forced to render even when nested.
     * @default false
     */
    var forceRender: Boolean?
}

@JsPlainObject
external interface DrawerBackdropState {
    /**
     * Whether the drawer is currently open.
     */
    val open: Boolean

    /**
     * The transition status of the component.
     */
    val transitionStatus: TransitionStatus?
}
