// Automatically generated - do not modify!

@file:Suppress(
    "VIRTUAL_MEMBER_HIDDEN",
    "VAR_TYPE_MISMATCH_ON_OVERRIDE",
)

package baseui

import kotlinx.js.JsPlainObject

external interface DialogPopupProps :
    BaseUiDivProps {
    /**
     * Determines the element to focus when the dialog is opened.
     * By default, focus moves to the first tabbable element inside the popup, except when the dialog
     * is opened by touch — then the popup itself is focused to avoid opening the virtual keyboard.
     *
     * - `false`: Do not move focus.
     * - `true`: Move focus based on the default behavior (first tabbable element or popup).
     * - `RefObject`: Move focus to the ref element.
     * - `function`: Called with the interaction type (`mouse`, `touch`, `pen`, or `keyboard`).
     *   Return an element to focus, `true` to use the default behavior, `null` to fall back to the default behavior, or `false`/`undefined` to do nothing.
     */
    var initialFocus: Any? /* boolean | React.RefObject<HTMLElement | null> | ((openType: InteractionType) => boolean | HTMLElement | null | void) */

    /**
     * Determines the element to focus when the dialog is closed.
     *
     * - `false`: Do not move focus.
     * - `true`: Move focus based on the default behavior (trigger or previously focused element).
     * - `RefObject`: Move focus to the ref element.
     * - `function`: Called with the interaction type (`mouse`, `touch`, `pen`, or `keyboard`).
     *   Return an element to focus, `true` to use the default behavior, `null` to fall back to the default behavior, or `false`/`undefined` to do nothing.
     */
    var finalFocus: Any? /* boolean | React.RefObject<HTMLElement | null> | ((closeType: InteractionType) => boolean | HTMLElement | null | void) */
}

@JsPlainObject
external interface DialogPopupState {
    /**
     * Whether the dialog is currently open.
     */
    val open: Boolean

    /**
     * The transition status of the component.
     */
    val transitionStatus: TransitionStatus?

    /**
     * Whether the dialog is nested within a parent dialog.
     */
    val nested: Boolean

    /**
     * Whether the dialog has nested dialogs open.
     */
    val nestedDialogOpen: Boolean
}
