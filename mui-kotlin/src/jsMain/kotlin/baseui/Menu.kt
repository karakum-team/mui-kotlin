// Automatically generated - do not modify!

@file:JsModule("@base-ui/react/menu")

package baseui

import react.FC

/**
 * `export * as Menu` from `@base-ui/react/menu` — the module's component namespace.
 *
 * The package's `exports` map has no wildcard entry, so a part's own subpath is not importable: this
 * object is the only way to reach a part at runtime.
 */
external object Menu {
    val Arrow: FC<MenuArrowProps>
    val Backdrop: FC<MenuBackdropProps>
    val CheckboxItem: FC<MenuCheckboxItemProps>
    val CheckboxItemIndicator: FC<MenuCheckboxItemIndicatorProps>
    val Clear: FC<MenuClearProps>
    val Empty: FC<MenuEmptyProps>
    val FilterProvider: FC<MenuFilterProviderProps>
    val Group: FC<MenuGroupProps>
    val GroupLabel: FC<MenuGroupLabelProps>
    val Input: FC<MenuInputProps>
    val Item: FC<MenuItemProps>
    val LinkItem: FC<MenuLinkItemProps>
    val List: FC<MenuListProps>
    val Popup: FC<MenuPopupProps>
    val Portal: FC<MenuPortalProps>
    val Positioner: FC<MenuPositionerProps>
    val RadioGroup: FC<MenuRadioGroupProps>
    val RadioItem: FC<MenuRadioItemProps>
    val RadioItemIndicator: FC<MenuRadioItemIndicatorProps>
    val Root: FC<MenuRootProps<*>>
    val Separator: FC<SeparatorProps>
    val SubmenuRoot: FC<MenuSubmenuRootProps>
    val SubmenuTrigger: FC<MenuSubmenuTriggerProps>
    val Trigger: FC<MenuTriggerProps<*>>
    val Viewport: FC<MenuViewportProps>

    /**
     * Associates detached triggers with one mounted menu. Call [open] and [close] from
     * an event handler or effect. Both have no effect while the root is detached.
     */
    class Handle<Payload>() {
        /** Open the menu at a registered trigger sharing this handle. */
        fun open(triggerId: String)
        fun close()

        /** Read the current state. Use `onOpenChange` for updates. */
        val isOpen: Boolean
    }

    /** Keep the same handle on the root and each of its detached triggers across renders. */
    fun <Payload> createHandle(): MenuHandle<Payload>

    /** Match source items with Intl.Collator options. */
    fun useFilter(options: MenuFilterOptions = definedExternally): MenuFilter
}
