// Automatically generated - do not modify!

@file:JsModule("@base-ui/react/popover")

package baseui

import react.FC

/**
 * `export * as Popover` from `@base-ui/react/popover` — the module's component namespace.
 *
 * The package's `exports` map has no wildcard entry, so a part's own subpath is not importable: this
 * object is the only way to reach a part at runtime.
 */
external object Popover {
    val Arrow: FC<PopoverArrowProps>
    val Backdrop: FC<PopoverBackdropProps>
    val Close: FC<PopoverCloseProps>
    val Description: FC<PopoverDescriptionProps>
    val Popup: FC<PopoverPopupProps>
    val Portal: FC<PopoverPortalProps>
    val Positioner: FC<PopoverPositionerProps>
    val Root: FC<PopoverRootProps<*>>
    val Title: FC<PopoverTitleProps>
    val Trigger: FC<PopoverTriggerProps<*>>
    val Viewport: FC<PopoverViewportProps>

    /**
     * Associates detached triggers with one mounted popover. Call [open] and [close] from
     * an event handler or effect. Both have no effect while the root is detached.
     */
    class Handle<Payload>() {
        /** Open the popover at a registered trigger sharing this handle. */
        fun open(triggerId: String)
        fun close()

        /** Read the current state. Use `onOpenChange` for updates. */
        val isOpen: Boolean
    }

    /** Keep the same handle on the root and each of its detached triggers across renders. */
    fun <Payload> createHandle(): PopoverHandle<Payload>
}
