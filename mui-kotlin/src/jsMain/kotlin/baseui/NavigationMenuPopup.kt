// Automatically generated - do not modify!

@file:Suppress(
    "VIRTUAL_MEMBER_HIDDEN",
    "VAR_TYPE_MISMATCH_ON_OVERRIDE",
)

package baseui

import kotlinx.js.JsPlainObject

external interface NavigationMenuPopupProps :
    BaseUiNavProps

@JsPlainObject
external interface NavigationMenuPopupState {
    /**
     * If `true`, the popup is open.
     */
    val open: Boolean

    /**
     * The transition status of the popup.
     */
    val transitionStatus: TransitionStatus?

    /**
     * The side of the anchor the popup is positioned on.
     */
    val side: Side

    /**
     * The alignment of the popup relative to the anchor.
     */
    val align: Align

    /**
     * Whether the anchor element is hidden.
     */
    val anchorHidden: Boolean
}
