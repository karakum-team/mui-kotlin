// Automatically generated - do not modify!

package baseui

import js.array.ReadonlyArray
import js.objects.ReadonlyRecord
import react.ReactElement
import react.ReactNode
import react.create

/** Render single selection. The mode is written after [block], including any props spread. */
context(builder: react.ChildrenBuilder)
inline fun <Value> Select.Root(crossinline block: SelectSingleRootProps<Value>.() -> Unit) {
    with(builder) {
        Root<SelectSingleRootInternalProps<Value>> {
            block()
            multiple = false
        }
    }
}

/** Render multiple selection. The mode is written after [block], including any props spread. */
context(builder: react.ChildrenBuilder)
inline fun <Value> Select.MultipleRoot(crossinline block: SelectMultipleRootProps<Value>.() -> Unit) {
    with(builder) {
        Root<SelectMultipleRootInternalProps<Value>> {
            block()
            multiple = true
        }
    }
}

/** Create a standalone single-selection element with its mode fixed after [block]. */
fun <Value> Select.createRoot(
    block: SelectSingleRootProps<Value>.() -> Unit,
): ReactElement<out SelectSingleRootProps<Value>> =
    Root.create<SelectSingleRootInternalProps<Value>> {
        block()
        multiple = false
    }

/** Create a standalone multiple-selection element with its mode fixed after [block]. */
fun <Value> Select.createMultipleRoot(
    block: SelectMultipleRootProps<Value>.() -> Unit,
): ReactElement<out SelectMultipleRootProps<Value>> =
    Root.create<SelectMultipleRootInternalProps<Value>> {
        block()
        multiple = true
    }

/** Supply labels indexed by serialized values. */
fun <Value> SelectRootCommonProps<Value>.items(value: ReadonlyRecord<String, ReactNode>) {
    items = value
}

/** Supply a flat list of value/label entries. */
fun <Value> SelectRootCommonProps<Value>.items(value: ReadonlyArray<SelectRootItem>) {
    items = value
}

/** Supply groups of entries. Group metadata can be added through ordinary JS object properties. */
fun <Value> SelectRootCommonProps<Value>.groupedItems(value: ReadonlyArray<SelectRootItemGroup>) {
    items = value
}
