// Automatically generated - do not modify!

package baseui

import react.CSSProperties
import react.ReactElement
import react.dom.html.FormHTMLAttributes
import web.cssom.ClassName
import web.html.HTMLFormElement

/** Sets the state-dependent class name. */
fun <Values : FormValues> FormProps<Values>.className(
    block: (state: FormState) -> ClassName?,
) {
    className = block
}

/** Sets the state-dependent style. */
fun <Values : FormValues> FormProps<Values>.style(
    block: (state: FormState) -> CSSProperties?,
) {
    style = block
}

/**
 * Sets the render callback with native form props, including its ref and submit handler.
 * Spread these props onto the returned form element to preserve Base UI's behavior.
 */
fun <Values : FormValues> FormProps<Values>.render(
    block: (props: FormHTMLAttributes<HTMLFormElement>, state: FormState) -> ReactElement<*>,
) {
    render = block
}
