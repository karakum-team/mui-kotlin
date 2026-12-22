// Automatically generated - do not modify!

@file:JsModule("@base-ui/react/preview-card")

package baseui

import react.FC

/**
 * `export * as PreviewCard` from `@base-ui/react/preview-card` — the module's component namespace.
 *
 * The package's `exports` map has no wildcard entry, so a part's own subpath is not importable: this
 * object is the only way to reach a part at runtime.
 */
external object PreviewCard {
    val Arrow: FC<PreviewCardArrowProps>
    val Backdrop: FC<PreviewCardBackdropProps>
    val Popup: FC<PreviewCardPopupProps>
    val Portal: FC<PreviewCardPortalProps>
    val Positioner: FC<PreviewCardPositionerProps>
    val Root: FC<PreviewCardRootProps<*>>
    val Trigger: FC<PreviewCardTriggerProps<*>>
    val Viewport: FC<PreviewCardViewportProps>

    /**
     * Associates detached triggers with one mounted preview card. Call [open] and [close] from
     * an event handler or effect. Both have no effect while the root is detached.
     */
    class Handle<Payload>() {
        /** Open the preview card at a registered trigger sharing this handle. */
        fun open(triggerId: String)
        fun close()

        /** Read the current state. Use `onOpenChange` for updates. */
        val isOpen: Boolean
    }

    /** Keep the same handle on the root and each of its detached triggers across renders. */
    fun <Payload> createHandle(): PreviewCardHandle<Payload>
}
