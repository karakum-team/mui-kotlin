// Automatically generated - do not modify!

@file:Suppress(
    "VIRTUAL_MEMBER_HIDDEN",
    "VAR_TYPE_MISMATCH_ON_OVERRIDE",
)

package baseui

import kotlinx.js.JsPlainObject
import react.PropsWithChildren
import react.ReactNode

external interface PreviewCardViewportProps :
    BaseUiDivProps,
    PropsWithChildren {
    /**
     * The content to render inside the transition container.
     */
    override var children: ReactNode?
}

@JsPlainObject
external interface PreviewCardViewportState {
    /**
     * The activation direction of the transitioned content.
     */
    val activationDirection: String?

    /**
     * Whether the viewport is currently transitioning between contents.
     */
    val transitioning: Boolean

    /**
     * Present if animations should be instant.
     */
    val instant: PreviewCardViewportInstant?
}
