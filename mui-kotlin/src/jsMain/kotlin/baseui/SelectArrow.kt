// Automatically generated - do not modify!

package baseui

import kotlinx.js.JsPlainObject

external interface SelectArrowProps :
    BaseUiDivProps

@JsPlainObject
external interface SelectArrowState {
    /**
     * Whether the select popup is currently open.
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
     * Whether the arrow cannot be centered on the anchor.
     */
    val uncentered: Boolean
}
