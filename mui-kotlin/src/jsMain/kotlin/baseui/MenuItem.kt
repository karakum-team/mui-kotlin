// Automatically generated - do not modify!

@file:Suppress(
    "VIRTUAL_MEMBER_HIDDEN",
    "VAR_TYPE_MISMATCH_ON_OVERRIDE",
)

package baseui

import react.dom.events.EventHandler
import web.dom.ElementId
import web.html.HTMLDivElement

external interface MenuItemProps :
    NonNativeButtonProps,
    BaseUiDivProps {
    /**
     * The click handler for the menu item.
     */
    override var onClick: EventHandler<BaseUIMouseEvent<HTMLDivElement>>?

    /**
     * Whether the component should ignore user interaction.
     * @default false
     */
    var disabled: Boolean?

    /**
     * Overrides the text used for keyboard text navigation and filtering.
     * Falls back to the rendered text when not provided.
     */
    var label: String?

    /**
     * @ignore
     */
    var id: ElementId?

    /**
     * Whether to close the menu when the item is clicked.
     *
     * @default true
     */
    var closeOnClick: Boolean?
}

external interface MenuItemState {
    /**
     * Whether the item should ignore user interaction.
     */
    var disabled: Boolean

    /**
     * Whether the item is highlighted.
     */
    var highlighted: Boolean
}
