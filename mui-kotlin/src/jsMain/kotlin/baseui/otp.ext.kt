// Automatically generated - do not modify!

package baseui

import seskar.js.JsValue

sealed /* union */
external interface OTPValidationType {
    companion object {
        @JsValue("numeric")
        val numeric: OTPValidationType

        @JsValue("alpha")
        val alpha: OTPValidationType

        @JsValue("alphanumeric")
        val alphanumeric: OTPValidationType

        @JsValue("none")
        val none: OTPValidationType
    }
}
