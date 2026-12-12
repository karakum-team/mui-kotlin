// Automatically generated - do not modify!

@file:Suppress(
    "VIRTUAL_MEMBER_HIDDEN",
    "VAR_TYPE_MISMATCH_ON_OVERRIDE",
)

package baseui

import kotlinx.js.JsPlainObject

external interface PreviewCardArrowProps :
    BaseUiDivProps

@JsPlainObject
external interface PreviewCardArrowState {
    /**
     * Whether the preview card is currently open.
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
     * Whether the arrow cannot be centered on the anchor.
     */
    val uncentered: Boolean
}
