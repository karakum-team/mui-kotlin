package karakum.mui

import java.io.File
import kotlin.io.path.createTempDirectory
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse

class BaseUiFunctionsTest {
    private fun withPackage(test: (File) -> Unit) {
        val dir = createTempDirectory("base-ui-functions").toFile()
        try {
            test(dir)
        } finally {
            dir.deleteRecursively()
        }
    }

    private fun File.source(path: String, content: String): File =
        resolve(path).apply {
            parentFile.mkdirs()
            writeText(content.trimIndent())
        }

    @Test
    fun followsOnlyPublicFlatBindingsToTheirOwnSource() = withPackage { dir ->
        val module = dir.resolve("direction-provider")
        val index = module.source("index.d.ts", """
            export { Provider as DirectionProvider, useDirection, type TextDirection } from "./index.parts.js";
        """)
        module.source("index.parts.d.ts", """
            export { DirectionProvider as Provider } from "./DirectionProvider.js";
            export { useDirection, hidden } from "../internals/DirectionContext.js";
            export type { TextDirection } from "../internals/DirectionContext.js";
        """)
        module.source("DirectionProvider.d.ts", "export declare const DirectionProvider: React.FC<DirectionProviderProps>;")
        val context = dir.source("internals/DirectionContext.d.ts", """
            export type TextDirection = 'ltr' | 'rtl';
            export declare function useDirection(): TextDirection;
            export declare function hidden(): boolean;
        """)
        val flat = baseUiModules(dir, setOf(module.name)).single()
        assertEquals(listOf("DirectionProvider"), flat.parts.map { it.alias })
        val hook = flat.functions.single()
        assertEquals(BaseUiPart("useDirection", "useDirection", context), hook)
        assertEquals("external fun useDirection(): TextDirection",
            baseUiFunctionDeclaration(hook, flat.id, emptyMap(), mapOf("TextDirection" to "TextDirection")))
        assertContains(baseUiTextDirection(context.readText()), """@JsValue("rtl")""")

        index.writeText("""export * as Direction from "./index.parts.js";""")
        assertEquals(emptyList(), baseUiModules(dir, setOf(module.name)).single().functions)
    }

    @Test
    fun convertsAnInlineEntryWithRequiredAliasedOptionsAndOnlyItsOwnDocs() = withPackage { dir ->
        val index = dir.source("unstable-use-media-query/index.d.ts", """
            /** Options documentation. */
            export interface UseMediaQueryOptions {}
            /** Query documentation. */
            export declare function useMediaQuery(
              query: string, options: useMediaQuery.Options,
            ): boolean;
            export declare namespace useMediaQuery {
              type Options = UseMediaQueryOptions;
            }
        """)
        val module = baseUiModules(dir, setOf(index.parentFile.name)).single()
        assertEquals(emptyList(), module.parts)
        val hook = module.functions.single()
        assertEquals(index, hook.file)
        val declaration = baseUiFunctionDeclaration(hook, module.id, buildBaseUiAliases(listOf(index)),
            mapOf("UseMediaQueryOptions" to "UseMediaQueryOptions"))
        assertContains(declaration, "external fun useMediaQuery(query: String, options: UseMediaQueryOptions): Boolean")
        assertContains(declaration, "Query documentation.")
        assertContains(declaration, "unstable")
        assertFalse("Options documentation." in declaration)
    }

    @Test
    fun rejectsUnsupportedSignaturesInsteadOfDroppingOrWideningThem() = withPackage { dir ->
        for (signature in listOf(
            "probe<T>(value: T): T;",
            "probe(): string;\nexport declare function probe(value: string): boolean;",
            "probe(...values: string[]): string;",
            "probe(value: unresolved): boolean;",
            "probe(value: MissingType): boolean;",
            "probe(): MissingType;",
            "probe(): SlideTransitionProps;",
            "probe(tabsContextValue: TabsContextValue): boolean;",
            "probe(options?: string): boolean;",
        )) {
            dir.source("probe/index.d.ts", "export declare function $signature")
            val module = baseUiModules(dir, setOf("probe")).single()
            assertFailsWith<IllegalArgumentException>(signature) {
                baseUiFunctionDeclaration(module.functions.single(), module.id, emptyMap(), emptyMap())
            }
        }
    }

    @Test
    fun rejectsChangesToThePublicUnionAndCallbackResultShape() {
        assertFailsWith<IllegalArgumentException> { baseUiTextDirection("export type TextDirection = string;") }
        assertFailsWith<IllegalArgumentException> {
            adaptBaseUiMediaQuery("ssrMatchMedia?: ((query: string) => { matches: string; }) | undefined;")
        }
    }
}
