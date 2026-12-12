// Automatically generated - do not modify!

@file:Suppress(
    "VIRTUAL_MEMBER_HIDDEN",
    "VAR_TYPE_MISMATCH_ON_OVERRIDE",
)

package baseui

import kotlinx.js.JsPlainObject

external interface NavigationMenuContentProps :
    BaseUiDivProps {
    /**
     * Whether to keep the content mounted in the DOM while the popup is closed.
     * Ensures the content is present during server-side rendering for web crawlers.
     * @default false
     */
    var keepMounted: Boolean?
}

@JsPlainObject
external interface NavigationMenuContentState {
    /**
     * If `true`, the component is open.
     */
    val open: Boolean

    /**
     * The transition status of the component.
     */
    val transitionStatus: TransitionStatus?

    /**
     * The direction of the activation.
     */
    val activationDirection: NavigationMenuActivationDirection?
}
