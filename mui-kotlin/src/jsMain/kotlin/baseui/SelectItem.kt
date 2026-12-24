// Automatically generated - do not modify!

@file:Suppress(
    "VIRTUAL_MEMBER_HIDDEN",
    "VAR_TYPE_MISMATCH_ON_OVERRIDE",
)

package baseui

import kotlinx.js.JsPlainObject
import react.PropsWithChildren
import react.ReactNode

external interface SelectItemProps :
    NonNativeButtonProps,
    BaseUiDivWithoutIdProps,
    PropsWithChildren {
    override var children: ReactNode?

    /**
     * A unique value that identifies this select item.
     * @default null
     */
    var value: Any?

    /**
     * Whether the component should ignore user interaction.
     * @default false
     */
    var disabled: Boolean?

    /**
     * Specifies the text label to use when the item is matched during keyboard text navigation.
     *
     * Defaults to the item text content if not provided.
     */
    var label: String?
}

@JsPlainObject
external interface SelectItemState {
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
