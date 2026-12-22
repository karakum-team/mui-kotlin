// Automatically generated - do not modify!

package baseui

import kotlinx.js.JsPlainObject
import react.ReactNode

@JsPlainObject
external interface PayloadChildRenderParams<Payload> {
    /** The active trigger's payload, absent before selection or for a trigger without a payload. */
    val payload: Payload?
}

typealias PayloadChildRenderFunction<P> = (arg: PayloadChildRenderParams<P>) -> ReactNode?
