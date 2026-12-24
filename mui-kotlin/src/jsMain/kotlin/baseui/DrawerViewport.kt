// Automatically generated - do not modify!

package baseui

import kotlinx.js.JsPlainObject

external interface DrawerViewportProps :
    BaseUiDivProps

@JsPlainObject
external interface DrawerViewportState {
    /**
     * Whether the drawer is currently open.
     */
    val open: Boolean

    /**
     * The transition status of the component.
     */
    val transitionStatus: TransitionStatus?

    /**
     * Whether the drawer is nested within another drawer.
     */
    val nested: Boolean

    /**
     * Whether the drawer has nested drawers open.
     */
    val nestedDialogOpen: Boolean
}
