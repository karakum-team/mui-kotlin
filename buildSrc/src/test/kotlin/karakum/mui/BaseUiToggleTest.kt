package karakum.mui

import kotlin.io.path.createTempDirectory
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNull

class BaseUiToggleTest {
    @Test
    fun keepsTheStringBoundedValueParameterUnboundedOnPropsCallbacksAndHelpers() {
        val directory = createTempDirectory("base-ui-toggle-test-").toFile()
        try {
            val (toggle, group) = writeFixtures(directory)
            val aliases = buildBaseUiAliases(listOf(toggle, group))
            fun convert(file: java.io.File) = convertDefinitions(
                definitionFile = file,
                typesOnly = true,
                keepEmptyBodyParents = true,
                knownTypes = emptyMap(),
                preprocess = { adaptBaseUiContent(it, aliases, emptyMap()) },
            ).main

            val toggleBody = convert(toggle)
            assertContains(toggleBody.replace("\n", ""), "ToggleProps<Value>: NativeButtonProps,BaseUiButtonProps")
            assertContains(toggleBody, "var pressed: Boolean?")
            assertContains(toggleBody, "var defaultPressed: Boolean?")
            assertContains(toggleBody, "var onPressedChange: ((pressed: Boolean, eventDetails: ToggleChangeEventDetails)->Unit)?")
            assertContains(toggleBody, "var value: Value?")
            assertContains(toggleBody, "external interface ToggleChangeEventDetails : BaseUIChangeEventDetails")
            assertContains(toggleBody, "external interface ToggleState")

            val groupBody = convert(group)
            assertContains(groupBody.replace("\n", ""), "ToggleGroupProps<Value>: BaseUiDivProps")
            assertContains(groupBody, "var value: ReadonlyArray<Value>?")
            assertContains(groupBody, "var defaultValue: ReadonlyArray<Value>?")
            assertContains(
                groupBody,
                "var onValueChange: ((groupValue: ReadonlyArray<Value>, eventDetails: ToggleGroupChangeEventDetails)->Unit)?",
            )
            assertContains(groupBody, "var orientation: Orientation?")
            assertContains(groupBody, "var loopFocus: Boolean?")
            assertContains(groupBody, "var multiple: Boolean?")
            assertContains(groupBody, "external interface ToggleGroupChangeEventDetails : BaseUIChangeEventDetails")
            // ToggleGroupState's member is non-optional.
            assertContains(groupBody, "var orientation: Orientation\n")

            for ((part, body) in listOf("Toggle" to toggleBody, "ToggleGroup" to groupBody)) {
                // Neither the bound nor a widened fallback reaches the Kotlin output.
                assertFalse("Value : String" in body)
                assertFalse("readonly" in body)
                assertFalse("var value: Any" in body)
                assertFalse("var value: String" in body)

                val helpers = baseUiStateHelpers(part, body)
                for (prop in listOf("className", "style", "render")) {
                    assertContains(helpers, "fun <Value> ${part}Props<Value>.$prop(")
                }
                assertContains(helpers, "state: ${part}State")
            }
        } finally {
            directory.deleteRecursively()
        }
    }

    @Test
    fun exposesDirectComponentsWithSpecializablePropsAndDocumentsTheBound() {
        val directory = createTempDirectory("base-ui-toggle-exports-test-").toFile()
        try {
            val (toggle, group) = writeFixtures(directory)
            val props = setOf("ToggleProps", "ToggleGroupProps")

            val toggleExport = baseUiDirectExports(BaseUiModule("toggle", null, listOf(BaseUiPart("Toggle", "Toggle", toggle))), props)
                .single().declaration
            // The note follows upstream's last paragraph, after a blank comment line.
            assertContains(
                toggleExport,
                " * Documentation: [Base UI Toggle](https://base-ui.com/react/components/toggle)\n *\n" +
                    " * Upstream bounds `Value` by `string`; the Kotlin parameter of [ToggleProps] is unbounded.\n" +
                    " * Specialize it with a matching type: `Toggle<ToggleProps<String>> { … }`.\n */\n" +
                    "external val Toggle: react.FC<ToggleProps<*>>",
            )
            assertContains(toggleExport, " * A two-state button that can be on or off.")
            // The upstream comment is extended, not duplicated or left open.
            assertEquals(1, Regex("""/\*\*""").findAll(toggleExport).count())
            assertEquals(1, Regex("""\*/""").findAll(toggleExport).count())

            val groupExport = baseUiDirectExports(BaseUiModule("toggle-group", null, listOf(BaseUiPart("ToggleGroup", "ToggleGroup", group))), props)
                .single().declaration
            assertContains(groupExport, " * Upstream bounds `Value` by `string`; the Kotlin parameter of [ToggleGroupProps] is unbounded.")
            assertContains(groupExport, "\nexternal val ToggleGroup: react.FC<ToggleGroupProps<*>>")
        } finally {
            directory.deleteRecursively()
        }
    }

    @Test
    fun readsTheBoundFromTheValidatedPropsHeader() {
        val directory = createTempDirectory("base-ui-toggle-bound-test-").toFile()
        try {
            val (toggle, group) = writeFixtures(directory)
            assertEquals("string", baseUiValueBound(toggle, "Toggle"))
            assertEquals("string", baseUiValueBound(group, "ToggleGroup"))

            // The header, not the call signature, is read: a reformatted signature cannot lose the bound.
            val withDefault = directory.resolve("ToggleDefault.d.ts").apply {
                writeText(
                    toggle.readText()
                        .replace("<Value extends string>(props", "<\n  Value extends string,\n>(\n  props")
                        .replace("ToggleProps<Value extends string>", "ToggleProps<Value extends string = string>")
                )
            }
            assertEquals("string", baseUiValueBound(withDefault, "Toggle"))

            val radioGroup = directory.resolve("RadioGroup.d.ts").apply {
                writeText("export interface RadioGroupProps<Value = any> extends BaseUIComponentProps<'div', RadioGroupState> {\n}\n")
            }
            assertNull(baseUiValueBound(radioGroup, "RadioGroup"))

            // A props header outside the component's accepted lists fails here as it does in conversion.
            for ((name, header) in listOf(
                "RadioGroup" to "RadioGroupProps<Value extends string>",
                "Toggle" to "ToggleProps<Value>",
                "Toggle" to "ToggleProps<Value extends number>",
            )) {
                val file = directory.resolve("Rejected.d.ts").apply {
                    writeText("export interface $header extends BaseUIComponentProps<'div', State> {\n}\n")
                }
                assertFailsWith<IllegalArgumentException>(header) { baseUiValueBound(file, name) }
            }

            // Not a value component: never documented as bounded, whatever its header says.
            val other = directory.resolve("Other.d.ts").apply {
                writeText(toggle.readText().replace("Toggle", "Other"))
            }
            assertNull(baseUiValueBound(other, "Other"))
        } finally {
            directory.deleteRecursively()
        }
    }

    @Test
    fun acceptsOnlyTheStringBoundOnToggleProps() {
        val toggle = """
            export interface ToggleProps<Value extends string> {
              value?: Value | undefined;
            }
        """.trimIndent()
        for (parameters in listOf("Value extends string", "Value extends string = string")) {
            val adapted = adaptBaseUiContent(toggle.replace("Value extends string", parameters), emptyMap(), emptyMap())
            assertContains(adapted, "ToggleProps<Value = unknown>")
            assertContains(adapted, "value?: Value | undefined;")
        }

        for (parameters in listOf("Value", "Value = any", "Value extends number", "Value extends string | number")) {
            assertFailsWith<IllegalArgumentException>(parameters) {
                adaptBaseUiContent(toggle.replace("Value extends string", parameters), emptyMap(), emptyMap())
            }
        }
    }

    @Test
    fun rejectsABoundedValueComponentAsANamespaceMember() {
        val directory = createTempDirectory("base-ui-toggle-namespace-test-").toFile()
        try {
            val (toggle, _) = writeFixtures(directory)
            val module = BaseUiModule("toggle", "Toggle", listOf(BaseUiPart("Root", "Toggle", toggle)))
            assertFailsWith<IllegalStateException> { baseUiNamespaceObject(module, setOf("ToggleProps")) }
        } finally {
            directory.deleteRecursively()
        }
    }

    // Trimmed from `@base-ui/react` 1.9.0 `toggle/Toggle.d.ts` and `toggle-group/ToggleGroup.d.ts`.
    private fun writeFixtures(directory: java.io.File): Pair<java.io.File, java.io.File> {
        val toggle = directory.resolve("Toggle.d.ts").apply {
            writeText(
                """
                /**
                 * A two-state button that can be on or off.
                 * Renders a `<button>` element.
                 *
                 * Documentation: [Base UI Toggle](https://base-ui.com/react/components/toggle)
                 */
                export declare const Toggle: {
                  <Value extends string>(props: Toggle.Props<Value> & React.RefAttributes<HTMLButtonElement>): React.JSX.Element;
                };
                export interface ToggleState {
                  pressed: boolean;
                  disabled: boolean;
                }
                export interface ToggleProps<Value extends string> extends NativeButtonProps, BaseUIComponentProps<'button', ToggleState> {
                  pressed?: boolean | undefined;
                  defaultPressed?: boolean | undefined;
                  disabled?: boolean | undefined;
                  onPressedChange?: ((pressed: boolean, eventDetails: Toggle.ChangeEventDetails) => void) | undefined;
                  value?: Value | undefined;
                }
                export type ToggleChangeEventReason = typeof REASONS.none;
                export type ToggleChangeEventDetails = BaseUIChangeEventDetails<Toggle.ChangeEventReason>;
                export declare namespace Toggle {
                  type State = ToggleState;
                  type Props<TValue extends string = string> = ToggleProps<TValue>;
                  type ChangeEventReason = ToggleChangeEventReason;
                  type ChangeEventDetails = ToggleChangeEventDetails;
                }
                """.trimIndent()
            )
        }
        val group = directory.resolve("ToggleGroup.d.ts").apply {
            writeText(
                """
                /**
                 * Provides a shared state to a series of toggle buttons.
                 *
                 * Documentation: [Base UI Toggle Group](https://base-ui.com/react/components/toggle-group)
                 */
                export declare const ToggleGroup: {
                  <Value extends string>(props: ToggleGroup.Props<Value> & React.RefAttributes<HTMLDivElement>): React.JSX.Element;
                };
                export interface ToggleGroupState {
                  disabled: boolean;
                  multiple: boolean;
                  orientation: Orientation;
                }
                export interface ToggleGroupProps<Value extends string> extends BaseUIComponentProps<'div', ToggleGroupState> {
                  value?: readonly Value[] | undefined;
                  defaultValue?: readonly Value[] | undefined;
                  onValueChange?: ((groupValue: Value[], eventDetails: ToggleGroup.ChangeEventDetails) => void) | undefined;
                  disabled?: boolean | undefined;
                  orientation?: Orientation | undefined;
                  loopFocus?: boolean | undefined;
                  multiple?: boolean | undefined;
                }
                export type ToggleGroupChangeEventReason = typeof REASONS.none;
                export type ToggleGroupChangeEventDetails = BaseUIChangeEventDetails<ToggleGroup.ChangeEventReason>;
                export declare namespace ToggleGroup {
                  type State = ToggleGroupState;
                  type Props<Value extends string = string> = ToggleGroupProps<Value>;
                  type ChangeEventReason = ToggleGroupChangeEventReason;
                  type ChangeEventDetails = ToggleGroupChangeEventDetails;
                }
                """.trimIndent()
            )
        }
        return toggle to group
    }
}
