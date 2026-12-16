// Automatically generated - do not modify!

@file:Suppress(
    "VIRTUAL_MEMBER_HIDDEN",
    "VAR_TYPE_MISMATCH_ON_OVERRIDE",
)

package baseui

import react.PropsWithChildren
import react.ReactNode

external interface SelectTriggerProps :
    NativeButtonProps,
    BaseUiButtonProps,
    PropsWithChildren {
    override var children: ReactNode?

    /**
     * Whether the component should ignore user interaction.
     */
    var disabled: Boolean?
}

external interface SelectTriggerState : FieldRootState {
    /**
     * Whether the select popup is currently open.
     */
    var open: Boolean

    /**
     * Whether the select popup is readonly.
     */
    var readOnly: Boolean

    /**
     * Indicates which side the corresponding popup is positioned relative to its anchor.
     */
    var popupSide: Side?

    /**
     * The value of the currently selected item.
     */
    var value: Any?

    /**
     * Whether the select doesn't have a value.
     */
    var placeholder: Boolean
}
