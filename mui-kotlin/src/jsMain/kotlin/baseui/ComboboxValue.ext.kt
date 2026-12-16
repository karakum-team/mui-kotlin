// Automatically generated - do not modify!

package baseui

import js.reflect.unsafeCast
import react.ReactNode

/**
 * Sets the callback arm of `ComboboxValueProps.children`.
 * The selected value is independent of the root's Kotlin type and may be a read-only array in multiple mode.
 */
fun ComboboxValueProps.children(
    block: (selectedValue: Any?) -> ReactNode?,
) {
    children = unsafeCast<ReactNode>(block)
}
