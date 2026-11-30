package karakum.mui

import java.io.File
import kotlin.io.path.createTempDirectory
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

class BaseUiMetadataTest {
    @Test
    fun convertsExportedStringConstantsAndPreservesMemberNamesLiteralsAndDocs() {
        val declaration = declaration(
            "ExampleDataAttributes",
            """
                /** Present while the element is open. */
                export declare const open = "data-open";
                /** Retains upstream spelling. */
                export declare const camelCase = 'data-CamelCase';
                export declare const in = "data-in";
                export declare const when = "data-when";
            """.trimIndent(),
        )

        assertEquals(
            """
                object ExampleDataAttributes {
                /** Present while the element is open. */
                const val open = "data-open"

                /** Retains upstream spelling. */
                const val camelCase = "data-CamelCase"

                const val `in` = "data-in"

                const val `when` = "data-when"
                }
            """.trimIndent(),
            declaration,
        )
        assertTrue(runtimeDeclarations(declaration).isEmpty())
    }

    @Test
    fun convertsLegacyStringEnumsWithObjectAndMemberDocs() {
        val declaration = declaration(
            "ExampleCssVars",
            """
                /** The element's CSS custom properties. */
                export declare enum ExampleCssVars {
                  /** The available width. */
                  availableWidth = "--available-width",
                  offsetY = '--offset-Y'
                }
            """.trimIndent(),
        )

        assertContains(declaration, "/** The element's CSS custom properties. */\nobject ExampleCssVars {")
        assertContains(declaration, "/** The available width. */\nconst val availableWidth = \"--available-width\"")
        assertContains(declaration, "const val offsetY = \"--offset-Y\"")
        assertTrue(runtimeDeclarations(declaration).isEmpty())
    }

    @Test
    fun rejectsIncompleteUnsupportedAndWrongKindSources() {
        val invalidSources = listOf(
            "",
            "/** No declarations. */",
            "export declare const open: string;",
            "export declare const open = 1;",
            "export declare const open = SOME_CONSTANT;",
            "export declare const open = \"--open\";",
            "export declare const open = \"data-\";",
            "export declare const open = \"data-open\"; export type Open = string;",
            "import { open } from './other.js'; export declare const value = \"data-value\";",
            "export declare enum OtherDataAttributes { open = \"data-open\" }",
            "export declare enum ExampleDataAttributes { open = 1 }",
            "export declare enum ExampleDataAttributes { open = \"data-open\", broken }",
            "export declare enum ExampleDataAttributes { open = \"data-open\" }; export declare const extra = \"data-extra\";",
        )
        for (source in invalidSources) {
            assertFailsWith<IllegalArgumentException>(source) {
                declaration("ExampleDataAttributes", source)
            }
        }
    }

    @Test
    fun rejectsDuplicateMembersInEitherSourceShape() {
        for (source in listOf(
            "export declare const open = \"data-open\"; export declare const open = \"data-other\";",
            "export declare enum ExampleDataAttributes { open = \"data-open\", open = \"data-other\" }",
        )) {
            val failure = assertFailsWith<IllegalArgumentException> {
                declaration("ExampleDataAttributes", source)
            }
            assertContains(failure.message.orEmpty(), "Duplicate Base UI metadata member: ExampleDataAttributes.open")
        }
    }

    @Test
    fun discoversOnlyEnabledPublicExportsAndPreservesSharedAndCssAliases() = withPackage { root ->
        root.source("separator/index.d.ts", """
            export * as SeparatorDataAttributes from "./SeparatorDataAttributes.js";
        """)
        root.source("separator/SeparatorDataAttributes.d.ts", """
            export declare const orientation = "data-orientation";
        """)
        root.source("menu/index.d.ts", """
            export * as Menu from "./index.parts.js";
            export * as MenuSeparatorDataAttributes from "../separator/SeparatorDataAttributes.js";
            export * as MenuPositionerCssVariables from "./positioner/MenuPositionerCssVars.js";
        """)
        root.source("menu/positioner/MenuPositionerCssVars.d.ts", """
            export declare enum MenuPositionerCssVars { availableWidth = "--available-width" }
        """)
        root.source("otp-field/index.d.ts", """
            export * as OTPFieldSeparatorDataAttributes from "../separator/SeparatorDataAttributes.js";
        """)

        // These would all fail parsing if discovered by scanning files or all package entry points.
        root.source("menu/positioner/MenuPositionerCssVars.d.mts", "unsupported twin")
        root.source("menu/positioner/PrivateDataAttributes.d.ts", "unsupported private part")
        root.source("internals/InternalDataAttributes.d.ts", "unsupported internal")
        root.source("dialog/index.d.ts", """
            export * as DialogRootDataAttributes from "./DialogRootDataAttributes.js";
        """)
        root.source("dialog/DialogRootDataAttributes.d.ts", "unsupported deferred module")

        val declarations = baseUiMetadata(root, modules("menu", "separator", "otp-field", "menu"))
        assertEquals(
            listOf("MenuPositionerCssVariables", "MenuSeparatorDataAttributes", "OTPFieldSeparatorDataAttributes", "SeparatorDataAttributes"),
            declarations.map { it.name },
        )
        assertEquals(2, declarations.map { it.file }.distinct().size)
        declarations.forEach { declaration ->
            assertContains(declaration.body, "object ${declaration.name} {")
            assertTrue(runtimeDeclarations(declaration.body).isEmpty())
        }
        assertContains(declarations.first().body, "const val availableWidth = \"--available-width\"")
        declarations.drop(1).forEach { assertContains(it.body, "const val orientation = \"data-orientation\"") }
    }

    @Test
    fun rejectsConflictingPublicObjectNames() = withPackage { root ->
        for (module in listOf("menu", "slider")) {
            root.source("$module/index.d.ts", """
                export * as SharedDataAttributes from "./RootDataAttributes.js";
            """)
            root.source("$module/RootDataAttributes.d.ts", "export declare const open = \"data-open\";")
        }

        val failure = assertFailsWith<IllegalArgumentException> {
            baseUiMetadata(root, modules("menu", "slider"))
        }
        assertContains(failure.message.orEmpty(), "Base UI metadata exports collide on SharedDataAttributes")
    }

    @Test
    fun rejectsKindMismatchesAndMissingDeclarationFiles() = withPackage { root ->
        root.source("menu/index.d.ts", """
            export * as RootDataAttributes from "./RootCssVars.js";
        """)
        assertFailsWith<IllegalArgumentException> { baseUiMetadata(root, modules("menu")) }

        root.source("menu/index.d.ts", """
            export * as RootStyles from "./RootDataAttributes.js";
        """)
        assertFailsWith<IllegalArgumentException> { baseUiMetadata(root, modules("menu")) }

        root.source("menu/index.d.ts", """
            export * as RootDataAttributes from "./RootDataAttributes.js";
        """)
        root.source("menu/RootDataAttributes.d.mts", "export declare const open = \"data-open\";")
        val failure = assertFailsWith<IllegalArgumentException> { baseUiMetadata(root, modules("menu")) }
        assertContains(failure.message.orEmpty(), "Missing or external Base UI metadata file")
    }

    private fun modules(vararg ids: String): List<BaseUiModule> =
        ids.map { BaseUiModule(it, null, emptyList()) }

    private fun declaration(name: String, source: String): String = withPackage { root ->
        root.source("example/index.d.ts", """
            export * as $name from "./$name.js";
        """)
        root.source("example/$name.d.ts", source)
        baseUiMetadata(root, modules("example")).single().body
    }

    private fun File.source(path: String, text: String) {
        resolve(path).apply {
            parentFile.mkdirs()
            writeText(text.trimIndent())
        }
    }

    private fun <T> withPackage(block: (File) -> T): T {
        val root = createTempDirectory("base-ui-metadata").toFile()
        try {
            return block(root)
        } finally {
            root.deleteRecursively()
        }
    }
}
