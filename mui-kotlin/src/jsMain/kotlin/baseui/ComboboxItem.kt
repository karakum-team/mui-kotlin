// Automatically generated - do not modify!

@file:Suppress(
    "VIRTUAL_MEMBER_HIDDEN",
    "VAR_TYPE_MISMATCH_ON_OVERRIDE",
)

package baseui

import kotlinx.js.JsPlainObject
import react.PropsWithChildren
import react.ReactNode
import react.dom.events.EventHandler
import web.html.HTMLDivElement

external interface ComboboxItemProps :
    NonNativeButtonProps,
    BaseUiDivWithoutIdProps,
    PropsWithChildren {
    override var children: ReactNode?

    /**
     * An optional click handler for the item when selected.
     * It fires when clicking the item with the pointer, as well as when pressing `Enter` with the keyboard if the item is highlighted when the `Input` or `List` element has focus.
     */
    var onClick: EventHandler<BaseUIMouseEvent<HTMLDivElement>>?

    /**
     * The index of the item in the list. Improves performance when specified by avoiding the need to calculate the index automatically from the DOM.
     */
    var index: Int?

    /**
     * A unique value that identifies this item.
     * @default null
     */
    var value: Any?

    /**
     * Whether the component should ignore user interaction.
     * @default false
     */
    var disabled: Boolean?
}

@JsPlainObject
external interface ComboboxItemState {
    /**
     * Whether the item should ignore user interaction.
     */
    val disabled: Boolean

    /**
     * Whether the item is selected.
     */
    val selected: Boolean

    /**
     * Whether the item is highlighted.
     */
    val highlighted: Boolean
}
