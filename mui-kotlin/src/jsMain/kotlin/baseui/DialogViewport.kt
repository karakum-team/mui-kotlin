// Automatically generated - do not modify!

package baseui

import kotlinx.js.JsPlainObject

external interface DialogViewportProps :
    BaseUiDivProps

@JsPlainObject
external interface DialogViewportState {
    /**
     * Whether the dialog is currently open.
     */
    val open: Boolean

    /**
     * The transition status of the component.
     */
    val transitionStatus: TransitionStatus?

    /**
     * Whether the dialog is nested within another dialog.
     */
    val nested: Boolean

    /**
     * Whether the dialog has nested dialogs open.
     */
    val nestedDialogOpen: Boolean
}
