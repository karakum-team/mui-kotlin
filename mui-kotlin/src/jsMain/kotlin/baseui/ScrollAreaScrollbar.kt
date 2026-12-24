// Automatically generated - do not modify!

package baseui

import kotlinx.js.JsPlainObject

external interface ScrollAreaScrollbarProps :
    BaseUiDivProps {
    /**
     * Whether the scrollbar controls vertical or horizontal scroll.
     * @default 'vertical'
     */
    var orientation: Orientation?

    /**
     * Whether to keep the HTML element in the DOM when the viewport isn't scrollable.
     * @default false
     */
    var keepMounted: Boolean?
}

@JsPlainObject
external interface ScrollAreaScrollbarState : ScrollAreaRootState {
    /**
     * Whether the scroll area is being hovered.
     */
    val hovering: Boolean

    /**
     * Whether the scroll area is being scrolled.
     */
    override val scrolling: Boolean

    /**
     * The orientation of the scrollbar.
     */
    val orientation: Orientation
}
