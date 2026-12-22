// Automatically generated - do not modify!

package baseui

import kotlinx.js.JsPlainObject

/** Locale-aware matching shared by Combobox, Autocomplete and Menu. */
external interface BaseUiFilter {
    fun <Item> contains(item: Item, query: String, itemToString: ((item: Item) -> String)? = definedExternally): Boolean
    fun <Item> startsWith(
        item: Item,
        query: String,
        itemToString: ((item: Item) -> String)? = definedExternally,
    ): Boolean

    fun <Item> endsWith(item: Item, query: String, itemToString: ((item: Item) -> String)? = definedExternally): Boolean
}

@JsPlainObject
external interface BaseUiFilterOptions : js.intl.CollatorOptions {
    val locale: Any? /* Intl.LocalesArgument */
}
