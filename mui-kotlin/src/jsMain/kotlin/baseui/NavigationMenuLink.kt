// Automatically generated - do not modify!

package baseui

import kotlinx.js.JsPlainObject

external interface NavigationMenuLinkProps :
    BaseUiAProps {
    /**
     * Whether the link is the currently active page.
     * @default false
     */
    var active: Boolean?

    /**
     * Whether to close the navigation menu when the link is clicked.
     * @default false
     */
    var closeOnClick: Boolean?
}

@JsPlainObject
external interface NavigationMenuLinkState {
    /**
     * Whether the link is the currently active page.
     */
    val active: Boolean
}
