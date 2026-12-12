// Automatically generated - do not modify!

@file:Suppress(
    "VIRTUAL_MEMBER_HIDDEN",
    "VAR_TYPE_MISMATCH_ON_OVERRIDE",
)

package baseui

import kotlinx.js.JsPlainObject

external interface TooltipPositionerProps :
    BaseUiDivProps,
    UseAnchorPositioningSharedParameters {
    /**
     * Which side of the anchor element to align the popup against.
     * May automatically change to avoid collisions.
     * @default 'top'
     */
    var side: Side?
}

@JsPlainObject
external interface TooltipPositionerState {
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
     * Whether the anchor element is hidden.
     */
    val anchorHidden: Boolean

    /**
     * Whether CSS transitions should be disabled.
     */
    val instant: String?
}
