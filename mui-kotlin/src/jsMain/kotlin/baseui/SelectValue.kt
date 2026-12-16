// Automatically generated - do not modify!

@file:Suppress(
    "VIRTUAL_MEMBER_HIDDEN",
    "VAR_TYPE_MISMATCH_ON_OVERRIDE",
)

package baseui

import kotlinx.js.JsPlainObject
import react.PropsWithChildren
import react.ReactNode

external interface SelectValueProps :
    BaseUiSpanProps,
    PropsWithChildren {
    /**
     * Accepts a function that returns a `ReactNode` to format the selected value.
     * Treat the value as read-only: in `multiple` mode it may be a shared frozen array
     * when nothing is selected.
     * @example
     * ```tsx
     * <Select.Value>
     *   {(value: string | null) => value ? labels[value] : 'No value'}
     * </Select.Value>
     * ```
     */
    override var children: ReactNode? /* React.ReactNode | ((value: any) => React.ReactNode) */

    /**
     * The placeholder value to display when no value is selected.
     * This is overridden by `children` if specified, or by a null item's label in `items`.
     */
    var placeholder: ReactNode?
}

@JsPlainObject
external interface SelectValueState {
    /**
     * The value of the currently selected item.
     */
    val value: Any?

    /**
     * Whether the placeholder is being displayed.
     */
    val placeholder: Boolean
}
