// Automatically generated - do not modify!

package baseui

import js.array.ReadonlyArray
import kotlinx.js.JsPlainObject
import react.ReactNode

/**
 * Common props accepted by the public [Select.Root] component reference.
 * Use [Select.Root] or [Select.MultipleRoot] with a value type to select a mode in the React DSL,
 * or [Select.createRoot] / [Select.createMultipleRoot] for standalone elements.
 */
sealed external interface SelectRootProps<Value> : SelectRootCommonProps<Value>

external interface SelectSingleRootProps<Value> : SelectRootCommonProps<Value> {
    var value: Value?
    var defaultValue: Value?
    var onValueChange: ((value: Value?, eventDetails: SelectRootChangeEventDetails) -> Unit)?
}

external interface SelectMultipleRootProps<Value> : SelectRootCommonProps<Value> {
    var value: ReadonlyArray<Value>?
    var defaultValue: ReadonlyArray<Value>?
    var onValueChange: ((value: ReadonlyArray<Value>, eventDetails: SelectRootChangeEventDetails) -> Unit)?
}

@PublishedApi
internal external interface SelectSingleRootInternalProps<Value> : SelectRootProps<Value>,
    SelectSingleRootProps<Value> {
    var multiple: Boolean
}

@PublishedApi
internal external interface SelectMultipleRootInternalProps<Value> : SelectRootProps<Value>,
    SelectMultipleRootProps<Value> {
    var multiple: Boolean
}

/** An item label entry. Upstream deliberately accepts any value, independently of the root's type. */
@JsPlainObject
external interface SelectRootItem {
    val label: ReactNode?
    val value: Any?
}

/** A group can carry additional fields; upstream reads its items as an array of arbitrary values. */
@JsPlainObject
external interface SelectRootItemGroup {
    val items: ReadonlyArray<Any?>
}
