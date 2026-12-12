// Automatically generated - do not modify!

@file:Suppress(
    "VIRTUAL_MEMBER_HIDDEN",
    "VAR_TYPE_MISMATCH_ON_OVERRIDE",
)

package baseui

import kotlinx.js.JsPlainObject

external interface TooltipPopupProps :
    BaseUiDivProps

@JsPlainObject
external interface TooltipPopupState {
    /**
     * Whether the tooltip is currently open.
     */
    val open: Boolean

    /**
     * The side of the anchor the component is placed on.
     */
    val side: Side

    /**
     * The alignment of the component relative to the anchor.
     */
    val align: Align

    /**
     * Whether transitions should be skipped.
     */
    val instant: TooltipPopupInstant?

    /**
     * The transition status of the component.
     */
    val transitionStatus: TransitionStatus?
}
