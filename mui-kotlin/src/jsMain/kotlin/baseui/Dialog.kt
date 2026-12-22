// Automatically generated - do not modify!

@file:JsModule("@base-ui/react/dialog")

package baseui

import react.FC

/**
 * `export * as Dialog` from `@base-ui/react/dialog` — the module's component namespace.
 *
 * The package's `exports` map has no wildcard entry, so a part's own subpath is not importable: this
 * object is the only way to reach a part at runtime.
 */
external object Dialog {
    val Backdrop: FC<DialogBackdropProps>
    val Close: FC<DialogCloseProps>
    val Description: FC<DialogDescriptionProps>
    val Popup: FC<DialogPopupProps>
    val Portal: FC<DialogPortalProps>
    val Root: FC<DialogRootProps<*>>
    val Title: FC<DialogTitleProps>
    val Trigger: FC<DialogTriggerProps<*>>
    val Viewport: FC<DialogViewportProps>

    /**
     * Controls a mounted dialog from handlers or effects. Calls have no effect while the root is detached.
     */
    open class Handle<Payload>() {
        /** Open at a registered trigger, or pass `null` to open without one. The argument is required. */
        fun open(triggerId: String?)

        /** Set fresh payload data and open without a trigger. The payload can survive closing or cancellation. */
        fun openWithPayload(payload: Payload)

        fun close()

        /** Read the current state. Use `onOpenChange` for updates. */
        val isOpen: Boolean
    }

    /** Keep the same handle on the root and each of its detached triggers across renders. */
    fun <Payload> createHandle(): DialogHandle<Payload>
}
