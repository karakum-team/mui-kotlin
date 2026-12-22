package karakum.mui

import java.io.File

private val BASE_UI_FILTER_MODULES = setOf("menu", "combobox", "autocomplete")

/** Emit and validate the common matching contract once, independently of any consumer's root. */
internal fun baseUiFilterDeclarations(
    modules: List<BaseUiModule>,
    typesDir: File,
): List<Pair<String, String>> {
    if (modules.none { it.id in BASE_UI_FILTER_MODULES }) return emptyList()

    val contract = typesDir.resolve("internals/filter.d.ts")
    require(contract.isFile) { "Missing Base UI filter contract: $contract" }
    validateBaseUiFilter(contract.readText())
    return listOf("BaseUiFilter" to BASE_UI_FILTER_DECLARATIONS)
}

/** Menu and Autocomplete call this factory directly; Combobox adds selection-aware options. */
internal fun validateBaseUiFilter(content: String) {
    require(baseUiDeclarationTokens(content) == baseUiDeclarationTokens(BASE_UI_FILTER_CONTRACT)) {
        "Unsupported Base UI filter contract"
    }
}

private val BASE_UI_FILTER_CONTRACT = """
export declare function getFilter(options?: GetFilterParameters): Filter;
export interface GetFilterParameters extends Intl.CollatorOptions {
    locale?: Intl.LocalesArgument | undefined;
}
export interface Filter {
    contains: <Item>(item: Item, query: string, itemToString?: (item: Item) => string) => boolean;
    startsWith: <Item>(item: Item, query: string, itemToString?: (item: Item) => string) => boolean;
    endsWith: <Item>(item: Item, query: string, itemToString?: (item: Item) => string) => boolean;
}
""".trimIndent()

private val BASE_UI_FILTER_DECLARATIONS = """
/** Locale-aware matching shared by Combobox, Autocomplete and Menu. */
external interface BaseUiFilter {
    fun <Item> contains(item: Item, query: String, itemToString: ((item: Item) -> String)? = definedExternally): Boolean
    fun <Item> startsWith(item: Item, query: String, itemToString: ((item: Item) -> String)? = definedExternally): Boolean
    fun <Item> endsWith(item: Item, query: String, itemToString: ((item: Item) -> String)? = definedExternally): Boolean
}

@JsPlainObject
external interface BaseUiFilterOptions : js.intl.CollatorOptions {
    val locale: Any? /* Intl.LocalesArgument */
}
""".trimIndent()
