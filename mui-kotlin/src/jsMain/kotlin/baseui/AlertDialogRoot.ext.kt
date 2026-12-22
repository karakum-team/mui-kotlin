// Automatically generated - do not modify!

package baseui

import js.reflect.unsafeCast

/**
 * Render this alert dialog from trigger data or an explicit payload, which can be absent.
 * The last payload can remain after closing or opening without a trigger.
 * Use this callback as the only source of children for the root.
 */
fun <P> AlertDialogRootProps<P>.children(
    block: PayloadChildRenderFunction<P>,
) {
    children = unsafeCast(block)
}
