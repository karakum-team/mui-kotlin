package karakum.mui

import kotlin.io.path.createTempDirectory
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNotNull

class BaseUiRadioTest {
    @Test
    fun preservesTheUnconstrainedValueRelationshipAndStateHelpers() {
        val directory = createTempDirectory("base-ui-radio-test-").toFile()
        try {
            val root = directory.resolve("RadioRoot.d.ts").apply {
                writeText(
                    """
                    export interface RadioRootProps<Value = any> extends NonNativeButtonProps, Omit<BaseUIComponentProps<'span', RadioRootState>, 'value'> {
                      value: Value;
                      disabled?: boolean | undefined;
                      inputRef?: React.Ref<HTMLInputElement> | undefined;
                    }
                    export interface RadioRootState extends FieldRootState {
                      checked: boolean;
                      valid: boolean | null;
                    }
                    export declare namespace RadioRoot {
                      type Props<TValue = any> = RadioRootProps<TValue>;
                      type State = RadioRootState;
                    }
                    """.trimIndent()
                )
            }
            val group = directory.resolve("RadioGroup.d.ts").apply {
                writeText(
                    """
                    export interface RadioGroupProps<Value = any> extends Omit<BaseUIComponentProps<'div', RadioGroupState>, 'value'> {
                      value?: Value | undefined;
                      defaultValue?: Value | undefined;
                      onValueChange?: ((value: Value, eventDetails: RadioGroup.ChangeEventDetails) => void) | undefined;
                      inputRef?: React.Ref<HTMLInputElement> | undefined;
                    }
                    export interface RadioGroupState extends FieldRootState {
                      readOnly: boolean;
                      required: boolean;
                    }
                    export type RadioGroupChangeEventDetails = BaseUIChangeEventDetails<RadioGroup.ChangeEventReason>;
                    export declare namespace RadioGroup {
                      type Props<TValue = any> = RadioGroupProps<TValue>;
                      type ChangeEventDetails = RadioGroupChangeEventDetails;
                    }
                    """.trimIndent()
                )
            }
            val indicator = directory.resolve("RadioIndicator.d.ts").apply {
                writeText(
                    """
                    export interface RadioIndicatorProps extends BaseUIComponentProps<'span', RadioIndicatorState> {
                      keepMounted?: boolean | undefined;
                    }
                    export interface RadioIndicatorState extends RadioRootState {
                      transitionStatus: TransitionStatus;
                    }
                    """.trimIndent()
                )
            }
            val aliases = buildBaseUiAliases(listOf(root, group, indicator))
            val knownTypes = mapOf("TransitionStatus" to "TransitionStatus?")
            fun convert(file: java.io.File) = convertDefinitions(
                definitionFile = file,
                typesOnly = true,
                keepEmptyBodyParents = true,
                knownTypes = knownTypes,
                preprocess = { adaptBaseUiContent(it, aliases, knownTypes) },
            ).main

            val rootBody = convert(root)
            assertContains(rootBody.replace("\n", ""), "RadioRootProps<Value>: NonNativeButtonProps,BaseUiSpanProps")
            assertContains(rootBody, "var value: Value")
            assertContains(rootBody, "var inputRef: react.Ref<web.html.HTMLInputElement>?")
            assertContains(rootBody, "external interface RadioRootState: FieldRootState")
            assertContains(rootBody, "var valid: Boolean?")

            val groupBody = convert(group)
            assertContains(groupBody.replace("\n", ""), "RadioGroupProps<Value>: BaseUiDivProps")
            assertContains(groupBody, "var value: Value?")
            assertContains(groupBody, "var defaultValue: Value?")
            assertContains(groupBody, "var onValueChange: ((value: Value, eventDetails: RadioGroupChangeEventDetails)->Unit)?")
            assertContains(groupBody, "var inputRef: react.Ref<web.html.HTMLInputElement>?")
            assertContains(groupBody, "external interface RadioGroupChangeEventDetails : BaseUIChangeEventDetails")
            assertContains(groupBody, "external interface RadioGroupState: FieldRootState")

            // An unbounded Kotlin Value also admits nullable specializations such as String?.
            for ((part, body) in listOf("RadioRoot" to rootBody, "RadioGroup" to groupBody)) {
                assertFalse("<Value : Any>" in body)
                assertFalse("var value: Any" in body)
                val helpers = baseUiStateHelpers(part, body)
                for (prop in listOf("className", "style", "render")) {
                    assertContains(helpers, "fun <Value> ${part}Props<Value>.$prop(")
                }
                assertContains(helpers, "state: ${part}State")
                assertContains(helpers, "See [${part}Props.className]")
                assertFalse("[${part}Props<Value>.className]" in helpers)
            }

            val indicatorBody = convert(indicator)
            assertContains(indicatorBody.replace("\n", ""), "RadioIndicatorProps: BaseUiSpanProps")
            assertContains(indicatorBody, "var keepMounted: Boolean?")
            assertContains(indicatorBody, "external interface RadioIndicatorState: RadioRootState")
            assertContains(indicatorBody, "var transitionStatus: TransitionStatus?")
            assertContains(baseUiStateHelpers("RadioIndicator", indicatorBody), "fun RadioIndicatorProps.render(")
        } finally {
            directory.deleteRecursively()
        }
    }

    @Test
    fun exposesNamespaceAndDirectComponentsWithSpecializableProps() {
        val directory = createTempDirectory("base-ui-radio-exports-test-").toFile()
        try {
            val root = BaseUiPart("Root", "RadioRoot", directory.resolve("RadioRoot.d.ts"))
            val indicator = BaseUiPart("Indicator", "RadioIndicator", directory.resolve("RadioIndicator.d.ts"))
            val group = BaseUiPart("RadioGroup", "RadioGroup", directory.resolve("RadioGroup.d.ts"))
            val props = setOf("RadioRootProps", "RadioIndicatorProps", "RadioGroupProps")
            val namespace = baseUiNamespaceObject(BaseUiModule("radio", "Radio", listOf(root, indicator)), props)
            assertNotNull(namespace)
            assertContains(namespace, "val Root: react.FC<RadioRootProps<*>>")
            assertContains(namespace, "val Indicator: react.FC<RadioIndicatorProps>")

            val direct = baseUiDirectExports(BaseUiModule("radio-group", null, listOf(group)), props)
            assertEquals(1, direct.size)
            assertEquals("external val RadioGroup: react.FC<RadioGroupProps<*>>", direct.single().declaration)
        } finally {
            directory.deleteRecursively()
        }
    }

    @Test
    fun retainsExistingGenericFallbacksAndRejectsUnsupportedValueParameters() {
        val unrelated = """
            export interface OtherProps<Value = any> {
              value: Value;
            }
        """.trimIndent()
        assertContains(adaptBaseUiContent(unrelated, emptyMap(), emptyMap()), "value: any;")

        val radio = unrelated.replace("OtherProps", "RadioGroupProps")
        for (parameters in listOf("Value", "Value = any", "Value = unknown")) {
            val adapted = adaptBaseUiContent(radio.replace("Value = any", parameters), emptyMap(), emptyMap())
            assertContains(adapted, "RadioGroupProps<Value = unknown>")
            assertContains(adapted, "value: Value;")
        }

        // Toggle's `string` bound is accepted for Toggle only: on Radio any bound still fails generation.
        for (parameters in listOf("Value extends string", "Value extends string = string", "Value extends number", "TValue = any")) {
            assertFailsWith<IllegalArgumentException> {
                adaptBaseUiContent(radio.replace("Value = any", parameters), emptyMap(), emptyMap())
            }
        }
    }
}
