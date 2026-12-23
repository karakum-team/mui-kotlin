// Automatically generated - do not modify!

@file:Suppress(
    "VIRTUAL_MEMBER_HIDDEN",
    "VAR_TYPE_MISMATCH_ON_OVERRIDE",
)

package baseui

import js.array.ReadonlyArray
import kotlinx.js.JsPlainObject
import react.Props
import react.ReactNode

external interface FieldValidityProps : Props {
    /**
     * A function that accepts the field validity state as an argument.
     *
     * ```jsx
     * <Field.Validity>
     *   {(validity) => {
     *     return <div>...</div>
     *   }}
     * </Field.Validity>
     * ```
     */
    var children: (state: FieldValidityState) -> ReactNode?
}

@JsPlainObject
external interface FieldValidityState {
    /** First local message, or an empty string even when an external error marks the field invalid. */
    val error: String

    /** Local validation messages in order. Form errors are displayed separately by Field.Error. */
    val errors: ReadonlyArray<String>

    val value: Any?

    val initialValue: Any?

    /**
     * The validity state.
     */
    val validity: FieldValidityFlags

    /**
     * The transition status of the component.
     */
    val transitionStatus: TransitionStatus?
}
