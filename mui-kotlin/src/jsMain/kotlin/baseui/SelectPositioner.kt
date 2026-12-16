// Automatically generated - do not modify!

@file:Suppress(
    "VIRTUAL_MEMBER_HIDDEN",
    "VAR_TYPE_MISMATCH_ON_OVERRIDE",
)

package baseui

import kotlinx.js.JsPlainObject

external interface SelectPositionerProps :
    UseAnchorPositioningSharedParameters,
    BaseUiDivProps {
    /**
     * Whether the positioner overlaps the trigger so the selected item's text is aligned with the trigger's value text. This only applies to mouse input and is automatically disabled if there is not enough space.
     * @default true
     */
    var alignItemWithTrigger: Boolean?
}

@JsPlainObject
external interface SelectPositionerState {
    /**
     * Whether the component is open.
     */
    val open: Boolean

    /**
     * The side of the anchor the component is placed on.
     */
    val side: SelectSide

    /**
     * The alignment of the component relative to the anchor.
     */
    val align: Align

    /**
     * Whether the anchor element is hidden.
     */
    val anchorHidden: Boolean
}
