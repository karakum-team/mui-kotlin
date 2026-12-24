// Automatically generated - do not modify!

package baseui

import react.dom.events.EventHandler
import web.dom.ElementId
import web.html.HTMLDivElement

external interface MenuSubmenuTriggerProps :
    NonNativeButtonProps,
    BaseUiDivProps {
    @Suppress("VAR_TYPE_MISMATCH_ON_OVERRIDE")
    override var onClick: EventHandler<BaseUIMouseEvent<HTMLDivElement>>?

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
     * Whether the component should ignore user interaction.
     * @default false
     */
    var disabled: Boolean?

    /**
     * How long to wait before the menu may be opened on hover. Specified in milliseconds.
     *
     * Requires the `openOnHover` prop.
     * @default 100
     */
    var delay: Int?

    /**
     * How long to wait before closing the menu that was opened on hover.
     * Specified in milliseconds.
     *
     * Requires the `openOnHover` prop.
     * @default 0
     */
    var closeDelay: Int?

    /**
     * Whether the menu should also open when the trigger is hovered.
     * @default true
     */
    var openOnHover: Boolean?
}

external interface MenuSubmenuTriggerState {
    /**
     * Whether the component should ignore user interaction.
     */
    var disabled: Boolean

    /**
     * Whether the item is highlighted.
     */
    var highlighted: Boolean

    /**
     * Whether the menu is currently open.
     */
    var open: Boolean
}
