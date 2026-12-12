// Automatically generated - do not modify!

@file:Suppress(
    "VIRTUAL_MEMBER_HIDDEN",
    "VAR_TYPE_MISMATCH_ON_OVERRIDE",
)

package baseui

import kotlinx.js.JsPlainObject

external interface PreviewCardPositionerProps :
    UseAnchorPositioningSharedParameters,
    BaseUiDivProps

@JsPlainObject
external interface PreviewCardPositionerState {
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
     * Whether the anchor element is hidden.
     */
    val anchorHidden: Boolean

    /**
     * Whether transitions should be skipped.
     */
    val instant: PreviewCardPositionerInstant?
}
