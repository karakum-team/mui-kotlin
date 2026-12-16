// Automatically generated - do not modify!

package baseui

import react.ReactElement
import react.create

/** Render single selection. The mode is written after [block] and all props spreads. */
context(builder: react.ChildrenBuilder)
inline fun <Item : Any> Combobox.Root(crossinline block: ComboboxSingleArrayProps<Item, Item>.() -> Unit) {
    with(builder) {
        Root<ComboboxSingleArrayInternalProps<Item, Item>> {
            block()
            multiple = false
        }
    }
}

/** Create a standalone element. Assign items inside [block], after any props spreads. */
fun <Item : Any> Combobox.createRoot(
    block: ComboboxSingleArrayProps<Item, Item>.() -> Unit,
): ReactElement<out ComboboxSingleArrayProps<Item, Item>> =
    Root.create<ComboboxSingleArrayInternalProps<Item, Item>> {
        block()
        multiple = false
    }

/** Render single selection. The mode is written after [block] and all props spreads. */
context(builder: react.ChildrenBuilder)
inline fun <Item : Any, Group : ComboboxGroupData<Item>> Combobox.Root(crossinline block: ComboboxSingleArrayProps<Item, Group>.() -> Unit) {
    with(builder) {
        Root<ComboboxSingleArrayInternalProps<Item, Group>> {
            block()
            multiple = false
        }
    }
}

/** Create a standalone element. Assign items inside [block], after any props spreads. */
fun <Item : Any, Group : ComboboxGroupData<Item>> Combobox.createRoot(
    block: ComboboxSingleArrayProps<Item, Group>.() -> Unit,
): ReactElement<out ComboboxSingleArrayProps<Item, Group>> =
    Root.create<ComboboxSingleArrayInternalProps<Item, Group>> {
        block()
        multiple = false
    }

/** Render single selection. The mode is written after [block] and all props spreads. */
context(builder: react.ChildrenBuilder)
inline fun <Item : Any, Value : Any, Row : Any> Combobox.Root(crossinline block: ComboboxSingleCollectionProps<Item, Value, Row>.() -> Unit) {
    with(builder) {
        Root<ComboboxSingleCollectionInternalProps<Item, Value, Row>> {
            block()
            multiple = false
        }
    }
}

/** Create a standalone element. Assign items inside [block], after any props spreads. */
fun <Item : Any, Value : Any, Row : Any> Combobox.createRoot(
    block: ComboboxSingleCollectionProps<Item, Value, Row>.() -> Unit,
): ReactElement<out ComboboxSingleCollectionProps<Item, Value, Row>> =
    Root.create<ComboboxSingleCollectionInternalProps<Item, Value, Row>> {
        block()
        multiple = false
    }

/** Render multiple selection. The mode is written after [block] and all props spreads. */
context(builder: react.ChildrenBuilder)
inline fun <Item : Any> Combobox.MultipleRoot(crossinline block: ComboboxMultipleArrayProps<Item, Item>.() -> Unit) {
    with(builder) {
        Root<ComboboxMultipleArrayInternalProps<Item, Item>> {
            block()
            multiple = true
        }
    }
}

/** Create a standalone element. Assign items inside [block], after any props spreads. */
fun <Item : Any> Combobox.createMultipleRoot(
    block: ComboboxMultipleArrayProps<Item, Item>.() -> Unit,
): ReactElement<out ComboboxMultipleArrayProps<Item, Item>> =
    Root.create<ComboboxMultipleArrayInternalProps<Item, Item>> {
        block()
        multiple = true
    }

/** Render multiple selection. The mode is written after [block] and all props spreads. */
context(builder: react.ChildrenBuilder)
inline fun <Item : Any, Group : ComboboxGroupData<Item>> Combobox.MultipleRoot(crossinline block: ComboboxMultipleArrayProps<Item, Group>.() -> Unit) {
    with(builder) {
        Root<ComboboxMultipleArrayInternalProps<Item, Group>> {
            block()
            multiple = true
        }
    }
}

/** Create a standalone element. Assign items inside [block], after any props spreads. */
fun <Item : Any, Group : ComboboxGroupData<Item>> Combobox.createMultipleRoot(
    block: ComboboxMultipleArrayProps<Item, Group>.() -> Unit,
): ReactElement<out ComboboxMultipleArrayProps<Item, Group>> =
    Root.create<ComboboxMultipleArrayInternalProps<Item, Group>> {
        block()
        multiple = true
    }

/** Render multiple selection. The mode is written after [block] and all props spreads. */
context(builder: react.ChildrenBuilder)
inline fun <Item : Any, Value : Any, Row : Any> Combobox.MultipleRoot(crossinline block: ComboboxMultipleCollectionProps<Item, Value, Row>.() -> Unit) {
    with(builder) {
        Root<ComboboxMultipleCollectionInternalProps<Item, Value, Row>> {
            block()
            multiple = true
        }
    }
}

/** Create a standalone element. Assign items inside [block], after any props spreads. */
fun <Item : Any, Value : Any, Row : Any> Combobox.createMultipleRoot(
    block: ComboboxMultipleCollectionProps<Item, Value, Row>.() -> Unit,
): ReactElement<out ComboboxMultipleCollectionProps<Item, Value, Row>> =
    Root.create<ComboboxMultipleCollectionInternalProps<Item, Value, Row>> {
        block()
        multiple = true
    }
