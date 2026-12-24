package karakum.mui

import java.io.File

/** Expose the callback arm of the shared positioner's offset props. */
internal fun baseUiOffsetDeclarations(positioningFile: File): String {
    positioningFile.requireBaseUiDeclarations(BASE_UI_OFFSET_FUNCTION, BASE_UI_SHARED_POSITIONING_PARAMETERS)
    return BASE_UI_OFFSET_DECLARATIONS
}

private const val BASE_UI_OFFSET_FUNCTION = """
    export type OffsetFunction = (data: {
      side: Side;
      align: Align;
      anchor: {
        width: number;
        height: number;
      };
      positioner: {
        width: number;
        height: number;
      };
    }) => number;
"""

// language=kotlin
private val BASE_UI_OFFSET_DECLARATIONS = """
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
""".trimIndent()
