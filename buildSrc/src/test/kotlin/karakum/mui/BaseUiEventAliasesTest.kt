package karakum.mui

import java.io.File
import kotlin.io.path.createTempDirectory
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse

class BaseUiEventAliasesTest {
    @Test
    fun emitsPublicUnionsAndForwardingAliases() = withReasons { directory ->
        val result = generate(directory)
        assertContains(result, "external interface DrawerRootChangeEventReason")
        assertContains(result, "@JsValue(\"trigger-press\")")
        assertContains(result, "@JsValue(\"none\")")
        assertContains(result, "typealias DrawerRootSnapPointChangeEventReason = DrawerRootChangeEventReason")
        assertContains(result, "typealias InputChangeEventReason = FieldControlChangeEventReason")
        assertFalse("PrivateChangeEventReason" in result)
    }

    @Test
    fun skipsExistingUnionsAndResolvesTheMenuFilterLiterals() = withReasons { directory ->
        val result = generate(directory, setOf("DrawerRootChangeEventReason"))
        assertFalse("external interface DrawerRootChangeEventReason" in result)
        assertFalse("FilterDropdownRootChangeEventReason" in result)
        assertContains(result, "typealias DrawerRootSnapPointChangeEventReason = DrawerRootChangeEventReason")
        assertContains(result, "external interface MenuFilterProviderChangeEventReason")
        for (reason in listOf("input-change", "input-clear", "clear-press", "popup-close")) {
            assertContains(result, "@JsValue(\"$reason\")")
        }
        assertFalse("@JsValue(\"inputChange\")" in result)
    }

    @Test
    fun rejectsCyclicAliasesUnknownTargetsAndUnknownReasonConstants() = withReasons { directory ->
        val root = directory.resolve("test/Root.d.ts")
        val original = root.readText()
        for (replacement in listOf("DrawerRootSnapPointChangeEventReason", "MissingEventReason", "typeof REASONS.other")) {
            root.writeText(original.replace("typeof REASONS.triggerPress | typeof REASONS.none", replacement))
            assertFailsWith<IllegalArgumentException>(replacement) { generate(directory) }
        }
    }

    private fun generate(directory: File, declaredTypes: Set<String> = emptySet()): String = baseUiEventAliases(
        typesDir = directory,
        modules = listOf(BaseUiModule("test", null, emptyList())),
        aliases = mapOf("Field.Control.ChangeEventReason" to "FieldControlChangeEventReason"),
        declaredTypes = declaredTypes,
        reasonParts = REASONS,
    )

    private fun withReasons(test: (File) -> Unit) {
        val directory = createTempDirectory("base-ui-event-reasons-").toFile()
        try {
            for ((path, source) in FIXTURES) {
                val file = directory.resolve(path)
                file.parentFile.mkdirs()
                file.writeText(source.trimIndent() + "\n")
            }
            test(directory)
        } finally {
            directory.deleteRecursively()
        }
    }

    private companion object {
        val REASONS = """
            export declare const triggerPress: 'trigger-press';
            export declare const none: 'none';
            export declare const inputChange: 'input-change';
            export declare const inputClear: 'input-clear';
            export declare const clearPress: 'clear-press';
            export declare const popupClose: 'popup-close';
        """.trimIndent()

        val FIXTURES = mapOf(
            "test/index.d.ts" to """
                export type * from "./Root.js";
                export type * from './Input.js';
            """,
            "test/Root.d.ts" to """
                export type DrawerRootChangeEventReason = typeof REASONS.triggerPress | typeof REASONS.none;
                export type DrawerRootSnapPointChangeEventReason = DrawerRootChangeEventReason;
                export type MenuFilterProviderChangeEventReason = FilterDropdownRoot.ChangeEventReason;
            """,
            "test/Input.d.ts" to """
                export type FieldControlChangeEventReason = typeof REASONS.none;
                export type InputChangeEventReason = Field.Control.ChangeEventReason;
            """,
            "test/Private.d.ts" to "export type PrivateChangeEventReason = 'private';",
            "filter-dropdown/root/FilterDropdownRootContext.d.ts" to """
                export type FilterDropdownRootChangeEventReason = typeof REASONS.inputChange |
                    typeof REASONS.inputClear | typeof REASONS.clearPress | typeof REASONS.popupClose;
                export declare namespace FilterDropdownRoot {
                  type ChangeEventReason = FilterDropdownRootChangeEventReason;
                }
            """,
        )
    }
}
