// Automatically generated - do not modify!

@file:JsModule("@base-ui/react/drawer")

package baseui

import react.FC

/**
 * `export * as Drawer` from `@base-ui/react/drawer` — the module's component namespace.
 *
 * The package's `exports` map has no wildcard entry, so a part's own subpath is not importable: this
 * object is the only way to reach a part at runtime.
 */
external object Drawer {
    val Backdrop: FC<DrawerBackdropProps>
    val Close: FC<DrawerCloseProps>
    val Content: FC<DrawerContentProps>
    val Description: FC<DrawerDescriptionProps>
    val Indent: FC<DrawerIndentProps>
    val IndentBackground: FC<DrawerIndentBackgroundProps>
    val Popup: FC<DrawerPopupProps>
    val Portal: FC<DrawerPortalProps>
    val Provider: FC<DrawerProviderProps>
    val Root: FC<DrawerRootProps<*>>
    val SwipeArea: FC<DrawerSwipeAreaProps>
    val Title: FC<DrawerTitleProps>
    val Trigger: FC<DrawerTriggerProps<*>>
    val Viewport: FC<DrawerViewportProps>
    val VirtualKeyboardProvider: FC<DrawerVirtualKeyboardProviderProps>

    /** A distinct drawer handle with Dialog's imperative opening methods. */
    class Handle<Payload>() : Dialog.Handle<Payload>

    /** Keep the same handle on the root and each of its detached triggers across renders. */
    fun <Payload> createHandle(): DrawerHandle<Payload>
}
