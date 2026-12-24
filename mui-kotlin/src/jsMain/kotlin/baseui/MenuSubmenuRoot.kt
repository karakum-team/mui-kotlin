// Automatically generated - do not modify!

@file:Suppress(
    "VIRTUAL_MEMBER_HIDDEN",
    "VAR_TYPE_MISMATCH_ON_OVERRIDE",
)

package baseui

import react.PropsWithChildren
import react.ReactNode
import react.RefObject
import web.html.HTMLElement

external interface MenuSubmenuRootProps : PropsWithChildren {
    /**
     * Whether the menu is initially open.
     *
     * To render a controlled menu, use the `open` prop instead.
     * @default false
     */
    var defaultOpen: Boolean?

    /**
     * Whether to loop keyboard focus back to the first item
     * when the end of the list is reached while using the arrow keys.
     * @default true
     */
    var loopFocus: Boolean?

    /**
     * Whether moving the pointer over items should highlight them.
     * Disabling this prop allows CSS `:hover` to be differentiated from the `:focus` (`data-highlighted`) state.
     * @default true
     */
    var highlightItemOnHover: Boolean?

    /**
     * Event handler called after any animations complete when the menu is opened or closed.
     */
    var onOpenChangeComplete: ((open: Boolean) -> Unit)?

    /**
     * Callback fired when an item is highlighted or unhighlighted.
     * Receives the highlighted item element (or `undefined` if no item is highlighted) and details
     * containing the reason for the change, the event, and the item's text label.
     * The `reason` can be:
     * - `'keyboard'`: the highlight changed due to keyboard navigation.
     * - `'pointer'`: the highlight changed due to pointer hovering. The event may be a `MouseEvent`
     *   rather than a `PointerEvent`.
     * - `'none'`: the highlight changed for another reason, such as automatic highlighting while
     *   filtering, the item list changing, or the popup opening or closing.
     */
    var onItemHighlighted: ((highlightedItem: HTMLElement?, eventDetails: MenuRootHighlightEventDetails) -> Unit)?

    /**
     * Whether the menu is currently open.
     */
    var open: Boolean?

    /**
     * The visual orientation of the menu.
     * Controls whether roving focus uses up/down or left/right arrow keys.
     * @default 'vertical'
     */
    var orientation: MenuRootOrientation?

    /**
     * Whether the component should ignore user interaction.
     * @default false
     */
    var disabled: Boolean?

    /**
     * A ref to imperative actions.
     * - `unmount`: Ends the closing phase of the menu after an externally controlled closing animation finishes.
     *   Call `preventUnmountOnClose()` in `onOpenChange` first, otherwise the menu completes closing on its own.
     *   Whether it leaves the DOM is decided by `keepMounted` on the portal.
     * - `close`: Closes the menu imperatively when called.
     */
    var actionsRef: RefObject<MenuRootActions>?

    /**
     * Event handler called when the menu is opened or closed.
     */
    var onOpenChange: ((open: Boolean, eventDetails: MenuSubmenuRootChangeEventDetails) -> Unit)?

    /**
     * When in a submenu, determines whether pressing the Escape key
     * closes the entire menu, or only the current child menu.
     * @default false
     */
    var closeParentOnEsc: Boolean?

    /**
     * The content of the submenu.
     */
    override var children: ReactNode?
}

external interface MenuSubmenuRootState

external interface MenuSubmenuRootChangeEventDetails : MenuRootChangeEventDetails
