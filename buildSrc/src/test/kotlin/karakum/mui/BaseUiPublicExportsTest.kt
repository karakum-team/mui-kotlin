package karakum.mui

import java.io.File
import kotlin.io.path.createTempDirectory
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertFailsWith

class BaseUiPublicExportsTest {
    @Test
    fun keepsMetadataWithCommentsAndNoTerminatingSemicolon() = withPackage("widget") { root ->
        root.widget()
        root.resolve("widget/index.d.ts").appendText(
            "\nexport * /* shared */ as WidgetDataAttributes from './WidgetDataAttributes.js'",
        )
        root.declaration("widget/WidgetDataAttributes.d.ts", """export declare enum WidgetDataAttributes { open = "data-open" }""")
        val modules = baseUiModules(root, setOf("widget"))
        validateBaseUiPublicExports(root, modules)
        assertContains(baseUiMetadata(root, modules).single().body, "data-open")
    }

    @Test
    fun rejectsNestedPublicSubpathsAndIgnoresInternals() = withPackage("widget", "widget/extra", "internals/utils") { root ->
        root.widget()
        val failure = assertFailsWith<IllegalArgumentException> {
            validateBaseUiPublicExports(root, baseUiModules(root, setOf("widget")))
        }
        assertContains(failure.message.orEmpty(), "Missing [widget/extra]")
    }

    @Test
    fun acceptsNamespacedAndDirectRenamesAndIgnoresTypeOnlyExports() = withPackage("widget", "provider", "types") { root ->
        root.declaration(
            "widget/index.d.ts",
            """
            export * as Widget from "./index.parts.js";
            export type { WidgetRootProps } from "./WidgetRoot.js";
            export * as WidgetRootDataAttributes from "./WidgetRootDataAttributes.js";
            """,
        )
        root.declaration(
            "widget/index.parts.d.ts",
            """export { WidgetRoot as Root, type WidgetRootProps as RootProps } from "./WidgetRoot.js";""",
        )
        root.declaration(
            "widget/WidgetRoot.d.ts",
            """
            export declare const WidgetRoot: unknown;
            export interface WidgetRootProps {}
            """,
        )
        root.declaration(
            "provider/index.d.ts",
            """export { Provider as WidgetProvider } from "./index.parts.js";""",
        )
        root.declaration(
            "provider/index.parts.d.ts",
            """export { OriginalProvider as Provider } from "./OriginalProvider.js";""",
        )
        root.declaration("provider/OriginalProvider.d.ts", "export declare const OriginalProvider: unknown;")
        root.declaration("types/index.d.ts", "export type WidgetLabel = string;")

        validateBaseUiPublicExports(root, baseUiModules(root, setOf("widget", "provider")))
    }

    @Test
    fun rejectsADeclaredModuleThatWasDroppedFromDiscovery() = withPackage("widget", "missing") { root ->
        root.widget()
        val failure = assertFailsWith<IllegalArgumentException> {
            validateBaseUiPublicExports(root, baseUiModules(root, setOf("widget", "missing")))
        }

        assertContains(failure.message.orEmpty(), "Missing [missing]")
    }

    @Test
    fun rejectsMissingTargetsAndNamesThatReferOnlyToTypes() = withPackage("widget") { root ->
        root.widget()
        val indexParts = root.resolve("widget/index.parts.d.ts")
        indexParts.appendText("\nexport { Missing } from \"./Missing.js\";")
        val missingFile = assertFailsWith<IllegalArgumentException> {
            validateBaseUiPublicExports(root, baseUiModules(root, setOf("widget")))
        }
        assertContains(missingFile.message.orEmpty(), "Missing or external Base UI export target ./Missing.js")

        root.declaration("widget/Missing.d.ts", "export interface Missing {}")
        val missingValue = assertFailsWith<IllegalArgumentException> {
            validateBaseUiPublicExports(root, baseUiModules(root, setOf("widget")))
        }
        assertContains(missingValue.message.orEmpty(), "targets missing or unsupported value Missing")
    }

    @Test
    fun catchesInternalAndFormattedReexportsThatDiscoveryWouldDrop() = withPackage("widget") { root ->
        root.widget()
        val indexParts = root.resolve("widget/index.parts.d.ts")
        root.declaration("internals/Hidden.d.ts", "export declare function hidden(): void;")
        val normal = indexParts.readText()
        indexParts.writeText(normal + "\nexport { hidden as Hook } from \"../internals/Hidden.js\";")
        val internal = assertFailsWith<IllegalArgumentException> {
            validateBaseUiPublicExports(root, baseUiModules(root, setOf("widget")))
        }
        assertContains(internal.message.orEmpty(), "alias=Hook")
        assertContains(internal.message.orEmpty(), "internals/Hidden.d.ts")

        indexParts.writeText(normal + "\nexport { WidgetRoot as Renamed } from './WidgetRoot.js';")
        val formatted = assertFailsWith<IllegalArgumentException> {
            validateBaseUiPublicExports(root, baseUiModules(root, setOf("widget")))
        }
        assertContains(formatted.message.orEmpty(), "alias=Renamed")
    }

    @Test
    fun rejectsUnsupportedValueStarReexportsInAnOtherwiseSupportedIndex() = withPackage("widget") { root ->
        root.widget()
        root.resolve("widget/index.d.ts").appendText("\nexport * from \"./additional.js\";")

        val failure = assertFailsWith<IllegalArgumentException> {
            validateBaseUiPublicExports(root, baseUiModules(root, setOf("widget")))
        }
        assertContains(failure.message.orEmpty(), "Unsupported Base UI star re-export")
    }

    @Test
    fun acceptsMergedInlineFunctionsAndDetectsNewUnsupportedDirectValues() = withPackage("widget") { root ->
        val index = root.declaration(
            "widget/index.d.ts",
            """
            export declare function useWidget(): boolean;
            export interface WidgetState {}
            export declare namespace useWidget { type State = WidgetState; }
            """,
        )

        validateBaseUiPublicExports(root, baseUiModules(root, setOf("widget")))

        index.appendText("\nexport declare const unbound: string;")
        val failure = assertFailsWith<IllegalArgumentException> {
            validateBaseUiPublicExports(root, baseUiModules(root, setOf("widget")))
        }
        assertContains(failure.message.orEmpty(), "alias=unbound")
    }

    private fun File.widget() {
        declaration("widget/index.d.ts", """export * as Widget from "./index.parts.js";""")
        declaration("widget/index.parts.d.ts", """export { WidgetRoot as Root } from "./WidgetRoot.js";""")
        declaration("widget/WidgetRoot.d.ts", "export declare const WidgetRoot: unknown;")
    }

    private fun File.declaration(path: String, text: String): File = resolve(path).apply {
        parentFile.mkdirs()
        writeText(text.trimIndent())
    }

    private fun withPackage(vararg modules: String, check: (File) -> Unit) {
        val root = createTempDirectory("base-ui-public-exports-test-").toFile()
        try {
            val exports = modules.joinToString(", ") { "\"./$it\": \"./$it/index.js\"" }
            root.resolve("package.json").writeText("{\"exports\": {$exports}}")
            check(root)
        } finally {
            root.deleteRecursively()
        }
    }
}
