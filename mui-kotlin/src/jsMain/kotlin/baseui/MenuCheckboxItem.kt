// Automatically generated - do not modify!

package baseui

import react.dom.events.EventHandler
import web.dom.ElementId
import web.html.HTMLDivElement

external interface MenuCheckboxItemProps :
    NonNativeButtonProps,
    BaseUiDivProps {
    /**
     * Whether the checkbox item is currently ticked.
     *
     * To render an uncontrolled checkbox item, use the `defaultChecked` prop instead.
     */
    var checked: Boolean?

    /**
     * Whether the checkbox item is initially ticked.
     *
     * To render a controlled checkbox item, use the `checked` prop instead.
     * @default false
     */
    @Suppress("OVERRIDE_DEPRECATION")
    override var defaultChecked: Boolean?

    /**
     * Event handler called when the checkbox item is ticked or unticked.
     */
    var onCheckedChange: ((checked: Boolean, eventDetails: MenuCheckboxItemChangeEventDetails) -> Unit)?

    /**
     * The click handler for the menu item.
     */
    @Suppress("VAR_TYPE_MISMATCH_ON_OVERRIDE")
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
    override var id: ElementId?

    /**
     * Whether to close the menu when the item is clicked.
     * @default false
     */
    var closeOnClick: Boolean?
}

external interface MenuCheckboxItemState {
    /**
     * Whether the checkbox item should ignore user interaction.
     */
    var disabled: Boolean

    /**
     * Whether the checkbox item is currently highlighted.
     */
    var highlighted: Boolean

    /**
     * Whether the checkbox item is currently ticked.
     */
    var checked: Boolean
}

external interface MenuCheckboxItemChangeEventDetails : MenuRootChangeEventDetails
