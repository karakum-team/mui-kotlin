package karakum.mui

import java.io.File
import kotlin.io.path.createTempDirectory
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse

class BaseUiNamespacesTest {
    @Test
    fun resolvesAForwardingAliasChainWithoutRewritingCommentsOrLiterals() = inDirectory { root ->
        val definitions = root.writeDeclaration("Options.d.ts", """
            export declare namespace Widget {
              type Local = string;
              type Defaulted<T = Local> = T;
              type Options<Value extends Record<string, Pair<number, string>> = Record<string, Pair<number, string>>> = Other.Options<Value>;
            }
            export declare namespace Other {
              type Options<Value> = SharedOptions<Value>;
            }
        """)
        val text = """
            /** Kept as written: Widget.Options. */
            export interface Example {
              options: Widget . Options<string>;
              marker: 'Widget.Options';
              untouched: prefix.Widget.Options;
            }
        """.trimIndent()

        val aliases = buildBaseUiAliases(listOf(definitions))
        assertEquals("string", "Widget.Defaulted".flattenBaseUiNamespaces(aliases))
        assertEquals("Other.Options", aliases["Widget.Options"])
        assertEquals(
            "SharedOptions<Record<string, Pair<number, string>>>",
            "Widget.Options".flattenBaseUiNamespaces(aliases),
        )
        assertEquals(
            text.replace("options: Widget . Options<string>", "options: SharedOptions<string>"),
            text.flattenBaseUiNamespaces(aliases),
        )
    }

    @Test
    fun flattensNamespaceInterfacesWithLocalAliasesAndBalancedPropertyBodies() = inDirectory { root ->
        val definition = root.writeDeclaration("Widget.d.ts", """
            export namespace Widget {
              type Item = string;
              /** Configuration for an item. */
              export interface Options {
                item: Item;
                transform?: ((item: { value: Item; }) => Item) | undefined;
              }
            }
            export interface ConsumerProps extends Widget.Options {
              current?: string | undefined;
            }
        """)
        val module = BaseUiModule("widgets", "Widgets", listOf(BaseUiPart("Part", "Widget", definition)))
        val aliases = buildBaseUiAliases(listOf(definition), listOf(module))
        assertEquals("WidgetOptions", aliases["Widgets.Part.Options"])

        val flattened = definition.readText().flattenBaseUiNamespaces(aliases)
        assertContains(flattened, "/** Configuration for an item. */\nexport interface WidgetOptions")
        assertContains(flattened, "item: string;")
        assertContains(flattened, "transform?: ((item: { value: string; }) => string) | undefined;")
        assertContains(flattened, "extends WidgetOptions")

        val kotlin = convertDefinitions(
            definitionFile = definition,
            typesOnly = true,
            keepEmptyBodyParents = true,
            preprocess = { adaptBaseUiContent(it, aliases, mapOf("WidgetOptions" to "WidgetOptions")) },
        ).main
        assertContains(kotlin, "external interface WidgetOptions")
        assertContains(kotlin, "var item: String")
        assertContains(kotlin, "WidgetOptions")
    }

    @Test
    fun expandsAParameterizedNullableAliasAndKeepsIndexingPrecedence() = inDirectory { root ->
        val rootDefinition = root.writeDeclaration("NavigationMenuRoot.d.ts", """
            export declare namespace NavigationMenuRoot {
              type State = NavigationMenuRootState;
              type Value<TValue = any> = TValue | null;
              type Result<T> = Promise<T>;
            }
        """)
        val module = BaseUiModule("navigation-menu", "NavigationMenu", listOf(BaseUiPart("Root", "NavigationMenuRoot", rootDefinition)))
        val aliases = buildBaseUiAliases(listOf(rootDefinition), listOf(module))
        val definition = root.writeDeclaration("Consumer.d.ts", """
            export interface ConsumerProps {
              value: NavigationMenuRoot.Value<string>;
              fallback: NavigationMenuRoot.Value;
              list: NavigationMenu.Root.Value<string>[];
              nested: NavigationMenuRoot.Result<NavigationMenu.Root.Value<string>>;
            }
        """)

        val source = definition.readText().flattenBaseUiNamespaces(aliases)
        assertContains(source, "value: string | null;")
        assertContains(source, "fallback: any | null;")
        assertContains(source, "list: (string | null)[];")
        assertContains(source, "nested: Promise<string | null>;")
        assertFalse("TValue<" in source)
        val kotlin = convertDefinitions(
            definitionFile = definition,
            typesOnly = true,
            keepEmptyBodyParents = true,
            preprocess = { adaptBaseUiContent(it, aliases, emptyMap()) },
        ).main
        assertContains(kotlin, "var value: String?")
        assertContains(kotlin, "var list: ReadonlyArray<String?>")
    }

    @Test
    fun discoversTypeOnlyNamespacesThroughThePublicOuterAndPartsIndexes() = inDirectory { root ->
        root.writeDeclaration("widget/index.d.ts", """
            export * as Widget from "./index.parts.js";
            export type { SharedTypes as NamedTypes } from "./SharedTypes.js";
        """)
        root.writeDeclaration("widget/index.parts.d.ts", """
            export { WidgetRoot as Root } from "./WidgetRoot.js";
            export { type SharedTypes as Types } from "./SharedTypes.js";
        """)
        val component = root.writeDeclaration("widget/WidgetRoot.d.ts", "export declare const WidgetRoot: unknown;")
        val shared = root.writeDeclaration("widget/SharedTypes.d.ts", """
            export declare namespace SharedTypes {
              interface Options { label: string; }
            }
        """)
        root.writeDeclaration("internals/Unused.d.ts", "export declare namespace Unused { const unsupported: string; }")
        val modules = listOf(BaseUiModule("widget", "Widget", listOf(BaseUiPart("Root", "WidgetRoot", component))))

        val exports = baseUiTypeNamespaceExports(root, modules)
        assertEquals(setOf("NamedTypes", "Widget.Types"), exports.mapTo(mutableSetOf()) { it.publicNamespace })
        assertEquals(listOf(shared.canonicalFile), exports.map { it.file }.distinct())
        val aliases = buildBaseUiAliases(listOf(component), modules, exports)
        assertEquals("SharedTypesOptions", aliases["NamedTypes.Options"])
        assertEquals("SharedTypesOptions", aliases["Widget.Types.Options"])
        assertContains(shared.readText().flattenBaseUiNamespaces(aliases), "export interface SharedTypesOptions")
    }

    @Test
    fun rejectsAnUnsupportedMemberAndAFlattenedNameCollision() {
        val unsupported = assertFailsWith<IllegalArgumentException> {
            "export declare namespace Widget { const Options: string; }".flattenBaseUiNamespaces(emptyMap())
        }
        assertContains(unsupported.message.orEmpty(), "Unsupported Base UI namespace member Widget.Options")

        val collision = assertFailsWith<IllegalArgumentException> {
            """
                export interface WidgetOptions {}
                export declare namespace Widget { interface Options {} }
            """.trimIndent().flattenBaseUiNamespaces(emptyMap())
        }
        assertContains(collision.message.orEmpty(), "Conflicting flattened Base UI namespace interface WidgetOptions")
    }

    @Test
    fun reportsCyclicNamespaceAliasesAtTheirUseSite() {
        val failure = assertFailsWith<IllegalArgumentException> {
            "export interface View { option: Widget.Options; }".flattenBaseUiNamespaces(
                mapOf("Widget.Options" to "Other.Options", "Other.Options" to "Widget.Options"),
            )
        }
        assertContains(failure.message.orEmpty(), "Cyclic Base UI namespace alias Widget.Options")
    }

    private fun File.writeDeclaration(path: String, text: String): File = resolve(path).apply {
        parentFile.mkdirs()
        writeText(text.trimIndent())
    }

    private fun inDirectory(check: (File) -> Unit) {
        val root = createTempDirectory("base-ui-namespaces-test-").toFile()
        try {
            check(root)
        } finally {
            root.deleteRecursively()
        }
    }
}
