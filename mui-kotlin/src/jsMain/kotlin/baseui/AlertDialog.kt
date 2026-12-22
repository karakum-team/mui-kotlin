// Automatically generated - do not modify!

@file:JsModule("@base-ui/react/alert-dialog")

package baseui

import react.FC

/**
 * `export * as AlertDialog` from `@base-ui/react/alert-dialog` — the module's component namespace.
 *
 * The package's `exports` map has no wildcard entry, so a part's own subpath is not importable: this
 * object is the only way to reach a part at runtime.
 */
external object AlertDialog {
    val Backdrop: FC<DialogBackdropProps>
    val Close: FC<DialogCloseProps>
    val Description: FC<DialogDescriptionProps>
    val Popup: FC<DialogPopupProps>
    val Portal: FC<DialogPortalProps>
    val Root: FC<AlertDialogRootProps<*>>
    val Title: FC<DialogTitleProps>
    val Trigger: FC<AlertDialogTriggerProps<*>>
    val Viewport: FC<DialogViewportProps>

    /** A distinct alert dialog handle with Dialog's imperative opening methods. */
    class Handle<Payload>() : Dialog.Handle<Payload>

    /** Keep the same handle on the root and each of its detached triggers across renders. */
    fun <Payload> createHandle(): AlertDialogHandle<Payload>
}
