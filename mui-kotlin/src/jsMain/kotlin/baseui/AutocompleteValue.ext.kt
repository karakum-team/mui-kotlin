// Automatically generated - do not modify!

package baseui

import js.reflect.unsafeCast
import react.ReactNode

/** Sets the callback arm of `AutocompleteValueProps.children` to render the current input text. */
fun AutocompleteValueProps.children(
    block: (value: String) -> ReactNode?,
) {
    children = unsafeCast<ReactNode>(block)
}
