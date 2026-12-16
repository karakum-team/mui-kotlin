// Automatically generated - do not modify!

@file:Suppress(
    "VIRTUAL_MEMBER_HIDDEN",
    "VAR_TYPE_MISMATCH_ON_OVERRIDE",
)

package baseui

import kotlinx.js.JsPlainObject
import react.PropsWithChildren
import react.ReactNode

external interface ComboboxListProps :
    BaseUiDivProps,
    PropsWithChildren {
    override var children: ReactNode? /* React.ReactNode | ((item: any, index: number) => React.ReactNode) */
}

@JsPlainObject
external interface ComboboxListState {
    /**
     * Whether the list is empty.
     */
    val empty: Boolean
}
