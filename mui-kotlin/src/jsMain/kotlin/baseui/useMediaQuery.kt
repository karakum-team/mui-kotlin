// Automatically generated - do not modify!

@file:JsModule("@base-ui/react/unstable-use-media-query")

@file:Suppress(
    "VIRTUAL_MEMBER_HIDDEN",
    "VAR_TYPE_MISMATCH_ON_OVERRIDE",
)

package baseui

import kotlinx.js.JsPlainObject
import web.cssom.MediaQueryList

@JsPlainObject
external interface UseMediaQueryOptions {
    /**
     * As `window.matchMedia()` is unavailable on the server,
     * it returns a default matches during the first mount.
     * @default false
     */
    val defaultMatches: Boolean?

    /**
     * You can provide your own implementation of matchMedia.
     * This can be used for handling an iframe content window.
     */
    val matchMedia: ((query: String) -> MediaQueryList)?

    /**
     * To perform the server-side hydration, the hook needs to render twice.
     * A first time with `defaultMatches`, the value of the server, and a second time with the resolved value.
     * This double pass rendering cycle comes with a drawback: it's slower.
     * You can set this option to `true` if you use the returned value **only** client-side.
     * @default false
     */
    val noSsr: Boolean?

    /**
     * You can provide your own implementation of `matchMedia`, it's used when rendering server-side.
     */
    val ssrMatchMedia: ((query: String) -> UseMediaQueryResult)?
}

@JsPlainObject
external interface UseMediaQueryState

@JsPlainObject
external interface UseMediaQueryResult {
    val matches: Boolean
}

/**
 * This Base UI API is unstable and may change.
 */
external fun useMediaQuery(query: String, options: UseMediaQueryOptions): Boolean
