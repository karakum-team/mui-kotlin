// Automatically generated - do not modify!

@file:Suppress(
    "VIRTUAL_MEMBER_HIDDEN",
    "VAR_TYPE_MISMATCH_ON_OVERRIDE",
)

package baseui

import kotlinx.js.JsPlainObject

external interface ScrollAreaRootProps :
    BaseUiDivProps {
    /**
     * The threshold in pixels that must be passed before the overflow edge attributes are applied.
     * Accepts a single number for all edges or an object to configure them individually.
     * @default 0
     */
    var overflowEdgeThreshold: ScrollAreaOverflowEdgeThreshold?
}

@JsPlainObject
external interface HiddenState {
    val x: Boolean

    val y: Boolean

    val corner: Boolean
}

@JsPlainObject
external interface OverflowEdges {
    val xStart: Boolean

    val xEnd: Boolean

    val yStart: Boolean

    val yEnd: Boolean
}

@JsPlainObject
external interface Size {
    val width: Double

    val height: Double
}

@JsPlainObject
external interface Coords {
    val x: Double

    val y: Double
}

@JsPlainObject
external interface ScrollAreaRootState {
    /**
     * Whether the scroll area is being scrolled.
     */
    val scrolling: Boolean

    /**
     * Whether horizontal overflow is present.
     */
    val hasOverflowX: Boolean

    /**
     * Whether vertical overflow is present.
     */
    val hasOverflowY: Boolean

    /**
     * Whether there is overflow on the inline start side for the horizontal axis.
     */
    val overflowXStart: Boolean

    /**
     * Whether there is overflow on the inline end side for the horizontal axis.
     */
    val overflowXEnd: Boolean

    /**
     * Whether there is overflow on the block start side.
     */
    val overflowYStart: Boolean

    /**
     * Whether there is overflow on the block end side.
     */
    val overflowYEnd: Boolean

    /**
     * Whether the scrollbar corner is hidden.
     */
    val cornerHidden: Boolean
}

@JsPlainObject
external interface ScrollAreaOverflowEdgeThresholdEdges {
    val xStart: Double?

    val xEnd: Double?

    val yStart: Double?

    val yEnd: Double?
}
