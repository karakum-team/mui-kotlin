// Automatically generated - do not modify!

package baseui

import js.reflect.unsafeCast
import seskar.js.JsValue

sealed /* union */
external interface MenuRootOrientation {
    companion object {
        @JsValue("horizontal")
        val horizontal: MenuRootOrientation

        @JsValue("vertical")
        val vertical: MenuRootOrientation
    }
}

/**
 * Render this menu from the active trigger's payload, which can be absent.
 * Use this callback as the only source of children for the root.
 */
fun <P> MenuRootProps<P>.children(
    block: PayloadChildRenderFunction<P>,
) {
    children = unsafeCast(block)
}
