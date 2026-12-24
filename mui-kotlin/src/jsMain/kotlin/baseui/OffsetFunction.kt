// Automatically generated - do not modify!

package baseui

import kotlinx.js.JsPlainObject

/** Computes a pixel offset from the popup placement and measured dimensions. */
typealias OffsetFunction = (data: OffsetFunctionData) -> Double

@kotlinx.js.JsPlainObject
external interface OffsetFunctionData {
    val side: Side
    val align: Align
    val anchor: OffsetDimensions
    val positioner: OffsetDimensions
}

@kotlinx.js.JsPlainObject
external interface OffsetDimensions {
    val width: Double
    val height: Double
}
