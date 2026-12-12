// Automatically generated - do not modify!

@file:Suppress(
    "VIRTUAL_MEMBER_HIDDEN",
    "VAR_TYPE_MISMATCH_ON_OVERRIDE",
)

package baseui

import kotlinx.js.JsPlainObject
import react.PropsWithChildren
import react.ReactNode

external interface TooltipProviderProps : PropsWithChildren {
    override var children: ReactNode?

    /**
     * How long to wait before opening the tooltip on hover. Specified in milliseconds.
     */
    var delay: Int?

    /**
     * How long to wait before closing a tooltip. Specified in milliseconds.
     */
    var closeDelay: Int?

    /**
     * Another tooltip will open instantly if the previous tooltip
     * is closed within this timeout. Specified in milliseconds.
     * @default 400
     */
    var timeout: Number?
}

@JsPlainObject
external interface TooltipProviderState
