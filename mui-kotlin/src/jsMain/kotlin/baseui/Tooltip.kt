// Automatically generated - do not modify!

@file:JsModule("@base-ui/react/tooltip")

package baseui

import react.FC

/**
 * `export * as Tooltip` from `@base-ui/react/tooltip` — the module's component namespace.
 *
 * The package's `exports` map has no wildcard entry, so a part's own subpath is not importable: this
 * object is the only way to reach a part at runtime.
 */
external object Tooltip {
    val Arrow: FC<TooltipArrowProps>
    val Popup: FC<TooltipPopupProps>
    val Portal: FC<TooltipPortalProps>
    val Positioner: FC<TooltipPositionerProps>
    val Provider: FC<TooltipProviderProps>
    val Root: FC<TooltipRootProps<*>>
    val Trigger: FC<TooltipTriggerProps<*>>
    val Viewport: FC<TooltipViewportProps>

    /**
     * Associates detached triggers with one mounted tooltip. Call [open] and [close] from
     * an event handler or effect. Both have no effect while the root is detached.
     */
    class Handle<Payload>() {
        /** Open the tooltip at a registered trigger sharing this handle. */
        fun open(triggerId: String)
        fun close()

        /** Read the current state. Use `onOpenChange` for updates. */
        val isOpen: Boolean
    }

    /** Keep the same handle on the root and each of its detached triggers across renders. */
    fun <Payload> createHandle(): TooltipHandle<Payload>
}
