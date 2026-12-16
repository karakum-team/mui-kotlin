// Automatically generated - do not modify!

package baseui

import react.ReactElement
import react.create

/** Render source rows. Assign arrays inside [block], after any props spreads. */
context(builder: react.ChildrenBuilder)
inline fun <Item : Any> Autocomplete.Root(crossinline block: AutocompleteFlatRootProps<Item>.() -> Unit) {
    with(builder) {
        Root<AutocompleteFlatRootProps<Item>> {
            block()
        }
    }
}

/** Create a standalone element with the same typed row receiver as [Autocomplete.Root]. */
fun <Item : Any> Autocomplete.createRoot(
    block: AutocompleteFlatRootProps<Item>.() -> Unit,
): ReactElement<AutocompleteFlatRootProps<Item>> =
    Root.create<AutocompleteFlatRootProps<Item>>(block)

/** Render source rows. Assign arrays inside [block], after any props spreads. */
context(builder: react.ChildrenBuilder)
inline fun <Item : Any, Group : AutocompleteGroupData<Item>> Autocomplete.Root(crossinline block: AutocompleteGroupedRootProps<Item, Group>.() -> Unit) {
    with(builder) {
        Root<AutocompleteGroupedRootProps<Item, Group>> {
            block()
        }
    }
}

/** Create a standalone element with the same typed row receiver as [Autocomplete.Root]. */
fun <Item : Any, Group : AutocompleteGroupData<Item>> Autocomplete.createRoot(
    block: AutocompleteGroupedRootProps<Item, Group>.() -> Unit,
): ReactElement<AutocompleteGroupedRootProps<Item, Group>> =
    Root.create<AutocompleteGroupedRootProps<Item, Group>>(block)
