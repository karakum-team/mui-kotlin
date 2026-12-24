// Automatically generated - do not modify!

package baseui

import kotlinx.js.JsPlainObject

external interface PreviewCardPopupProps :
    BaseUiDivProps

@JsPlainObject
external interface PreviewCardPopupState {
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
     * Whether transitions should be skipped.
     */
    val instant: PreviewCardPopupInstant?

    /**
     * The transition status of the component.
     */
    val transitionStatus: TransitionStatus?
}
