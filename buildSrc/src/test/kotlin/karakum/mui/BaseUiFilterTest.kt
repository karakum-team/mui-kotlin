package karakum.mui

import java.io.File
import kotlin.io.path.createTempDirectory
import kotlin.test.*

class BaseUiFilterTest {
    @Test
    fun emitsTheSharedContractOnceForEachIndependentConsumerAndEveryCombination() = withContract { directory ->
        val consumers = listOf("menu", "combobox", "autocomplete")
        for (mask in 1 until (1 shl consumers.size)) {
            val modules = consumers.filterIndexed { index, _ -> mask and (1 shl index) != 0 }
                .map { BaseUiModule(it, null, emptyList()) }
            val declarations = baseUiFilterDeclarations(modules + modules, directory)
            assertEquals(listOf("BaseUiFilter"), declarations.map { it.first }, modules.toString())
            val body = declarations.single().second
            assertEquals(1, Regex("external interface BaseUiFilter ").findAll(body).count())
            assertEquals(1, Regex("external interface BaseUiFilterOptions ").findAll(body).count())
            assertTrue(runtimeDeclarations(body).isEmpty())
        }
    }

    @Test
    fun preservesIndependentUnboundedItemTypesAndPlainReadonlyCollatorOptions() = withContract { directory ->
        val body = baseUiFilterDeclarations(listOf(BaseUiModule("menu", "Menu", emptyList())), directory).single().second
        for (name in listOf("contains", "startsWith", "endsWith"))
            assertContains(body, "fun <Item> $name(item: Item, query: String, itemToString: ((item: Item) -> String)? = definedExternally): Boolean")
        assertContains(body, "@JsPlainObject\nexternal interface BaseUiFilterOptions : js.intl.CollatorOptions")
        assertContains(body, "val locale: Any? /* Intl.LocalesArgument */")
        assertFalse("@JsPlainObject\nexternal interface BaseUiFilter {" in body)
        for (absent in listOf("var ", "<Item : Any>", "Payload", "multiple:", "value:"))
            assertFalse(absent in body, absent)
    }

    @Test
    fun skipsTheContractWithoutConsumersAndRequiresItForEachEnabledConsumer() = withContract { directory ->
        directory.resolve(FILTER).delete()
        assertTrue(baseUiFilterDeclarations(emptyList(), directory).isEmpty())
        assertTrue(baseUiFilterDeclarations(listOf(BaseUiModule("select", "Select", emptyList())), directory).isEmpty())
        for (id in listOf("menu", "combobox", "autocomplete")) {
            val modules = listOf(BaseUiModule(id, null, emptyList()))
            assertFailsWith<IllegalArgumentException>(id) { baseUiFilterDeclarations(modules, directory) }
        }
    }

    @Test
    fun rejectsFactoryOptionsAndMatcherContractDriftForEveryConsumer() = withContract { directory ->
        validateBaseUiFilter(baseUiFilterContractFixture)
        val changes = listOf(
            "getFilter(options?: GetFilterParameters)" to "getFilter(options: GetFilterParameters)",
            "getFilter(options?: GetFilterParameters): Filter" to "getFilter(options?: GetFilterParameters): Filter | null",
            "extends Intl.CollatorOptions" to "extends Intl.NumberFormatOptions",
            "locale?: Intl.LocalesArgument | undefined" to "locale?: string | undefined",
            "locale?: Intl.LocalesArgument | undefined;" to "locale?: Intl.LocalesArgument | undefined; multiple?: boolean;",
            "locale?: Intl.LocalesArgument | undefined;" to "locale?: Intl.LocalesArgument | undefined; value?: any;",
            "<Item>(item: Item" to "<Item extends object>(item: Item",
            "query: string" to "query: number",
            "itemToString?:" to "itemToString:",
            "(item: Item) => string" to "(item: Item) => number",
            "=> boolean" to "=> boolean | undefined",
            "  endsWith:" to "  other:",
        )
        val changedContracts = changes.map { (before, after) ->
            require(before in baseUiFilterContractFixture)
            baseUiFilterContractFixture.replace(before, after)
        } + listOf(
            baseUiFilterContractFixture + "\nexport declare function getFilter(options?: GetFilterParameters): Filter;",
            baseUiFilterContractFixture + "\nexport declare function getFilter(options: string): Filter;",
            baseUiFilterContractFixture + "\nexport interface Filter {}",
            baseUiFilterContractFixture + "\nexport interface ExtraFilterOptions { multiple?: boolean; }",
        )
        for (source in changedContracts) {
            directory.resolve(FILTER).writeText(source)
            assertFailsWith<IllegalArgumentException>(source) { validateBaseUiFilter(source) }
            for (id in listOf("menu", "combobox", "autocomplete")) {
                assertFailsWith<IllegalArgumentException>(id) {
                    baseUiFilterDeclarations(listOf(BaseUiModule(id, null, emptyList())), directory)
                }
            }
        }
    }

    @Test
    fun acceptsDocumentationAndFormattingChangesInTheSharedContract() = withContract { directory ->
        val modules = listOf(BaseUiModule("menu", "Menu", emptyList()))
        val expected = baseUiFilterDeclarations(modules, directory)
        directory.resolve(FILTER).writeText(baseUiFilterContractFixture.replace("locale?:", "/** Runtime locale. */\n locale ?:"))
        assertEquals(expected, baseUiFilterDeclarations(modules, directory))
    }

    private fun withContract(block: (File) -> Unit) {
        val directory = createTempDirectory("base-ui-filter-").toFile()
        try {
            directory.resolve(FILTER).apply {
                parentFile.mkdirs()
                writeText(baseUiFilterContractFixture)
            }
            block(directory)
        } finally {
            directory.deleteRecursively()
        }
    }

    private companion object {
        const val FILTER = "internals/filter.d.ts"
    }
}

internal val baseUiFilterContractFixture = """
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
