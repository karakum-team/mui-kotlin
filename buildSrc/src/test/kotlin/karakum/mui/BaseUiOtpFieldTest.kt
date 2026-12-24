package karakum.mui

import kotlin.io.path.createTempDirectory
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse

class BaseUiOtpFieldTest {
    @Test
    fun preservesRootAndInputPropsStatesAndCallbacks() {
        val directory = createTempDirectory("base-ui-otp-field-test-").toFile()
        try {
            val root = directory.resolve("OTPFieldRoot.d.ts").apply {
                writeText(
                    """
                    export interface OTPFieldRootProps extends Omit<BaseUIComponentProps<'div', OTPFieldRootState>, 'onChange'> {
                      id?: string | undefined;
                      length: number;
                      inputMode?: React.HTMLAttributes<HTMLInputElement>['inputMode'] | undefined;
                      validationType?: OTPFieldRoot.ValidationType | undefined;
                      normalizeValue?: ((value: string) => string) | undefined;
                      onValueChange?: ((value: string, eventDetails: OTPFieldRoot.ChangeEventDetails) => void) | undefined;
                      onValueInvalid?: ((value: string, eventDetails: OTPFieldRoot.InvalidEventDetails) => void) | undefined;
                      onValueComplete?: ((value: string, eventDetails: OTPFieldRoot.CompleteEventDetails) => void) | undefined;
                    }
                    export interface OTPFieldRootState extends FieldRootState {
                      complete: boolean;
                      length: number;
                      value: string;
                    }
                    export type OTPFieldRootChangeEventDetails = BaseUIChangeEventDetails<OTPFieldRoot.ChangeEventReason>;
                    export type OTPFieldRootInvalidEventDetails = BaseUIGenericEventDetails<OTPFieldRoot.InvalidEventReason>;
                    export type OTPFieldRootCompleteEventDetails = BaseUIGenericEventDetails<OTPFieldRoot.CompleteEventReason>;
                    export declare namespace OTPFieldRoot {
                      type ValidationType = OTPValidationType;
                      type ChangeEventDetails = OTPFieldRootChangeEventDetails;
                      type InvalidEventDetails = OTPFieldRootInvalidEventDetails;
                      type CompleteEventDetails = OTPFieldRootCompleteEventDetails;
                    }
                    export interface UnrelatedProps {
                      length: number;
                    }
                    """.trimIndent()
                )
            }
            val input = directory.resolve("OTPFieldInput.d.ts").apply {
                writeText(
                    """
                    export interface OTPFieldInputState extends Omit<OTPFieldRootState, 'filled' | 'value'> {
                      filled: boolean;
                      index: number;
                      value: string;
                    }
                    export interface OTPFieldInputProps extends BaseUIComponentProps<'input', OTPFieldInputState, React.ComponentPropsWithRef<'input'>> {}
                    """.trimIndent()
                )
            }
            val field = """
                export interface FieldRootState {
                  touched: boolean;
                  filled: boolean;
                  valid: boolean | null;
                }
            """.trimIndent()
            val aliases = buildBaseUiAliases(listOf(root, input))
            val utilityTypes = BaseUiUtilityTypes(listOf(root.readText(), field), aliases)
            val knownTypes = BASE_UI_OTP_FIELD_KNOWN_TYPES + ("OTPValidationType" to "OTPValidationType")
            fun convert(file: java.io.File) = convertDefinitions(
                definitionFile = file,
                typesOnly = true,
                keepEmptyBodyParents = true,
                knownTypes = knownTypes,
                jsPlainObject = { it == "OTPFieldInputState" },
                preprocess = { adaptBaseUiContent(utilityTypes.project(it), aliases, knownTypes) },
            ).main

            val rootBody = convert(root)
            assertContains(rootBody.replace("\n", ""), "OTPFieldRootProps: BaseUiDivProps")
            assertContains(rootBody, "var id: ElementId?")
            assertContains(rootBody, "var length: Int")
            assertContains(
                rootBody.replace(Regex("""\s+"""), " "),
                "external interface UnrelatedProps: react.Props { var length: Number }",
            )
            assertContains(rootBody, "var inputMode: web.html.InputMode?")
            assertContains(rootBody, "var validationType: OTPValidationType?")
            assertContains(rootBody, "var normalizeValue: ((value: String)->String)?")
            for (event in listOf("Change", "Invalid", "Complete")) {
                assertContains(
                    rootBody,
                    "var onValue$event: ((value: String, eventDetails: OTPFieldRoot${event}EventDetails)->Unit)?",
                )
                val base = if (event == "Change") "BaseUIChangeEventDetails" else "BaseUIGenericEventDetails"
                assertContains(rootBody, "external interface OTPFieldRoot${event}EventDetails : $base")
            }
            assertContains(rootBody, "external interface OTPFieldRootState: FieldRootState")
            assertFalse(BASE_UI_OTP_FIELD_LENGTH in rootBody)

            val inputBody = convert(input)
            assertContains(inputBody, "@JsPlainObject\nexternal interface OTPFieldInputState {")
            assertContains(inputBody, "val index: Int")
            assertContains(inputBody, "val length: Int")
            assertContains(inputBody, "val complete: Boolean")
            assertContains(inputBody, "val touched: Boolean")
            assertContains(inputBody, "val valid: Boolean?")
            assertEquals(1, inputBody.lines().count { it.trim() == "val filled: Boolean" })
            assertEquals(1, inputBody.lines().count { it.trim() == "val value: String" })
            assertContains(inputBody.replace("\n", ""), "OTPFieldInputProps: BaseUiInputProps")
            for ((part, body) in listOf("OTPFieldRoot" to rootBody, "OTPFieldInput" to inputBody)) {
                val helpers = baseUiStateHelpers(part, body)
                for (prop in listOf("className", "style", "render")) {
                    assertContains(helpers, "fun ${part}Props.$prop(")
                }
                assertContains(helpers, "state: ${part}State")
            }
        } finally {
            directory.deleteRecursively()
        }
    }

    @Test
    fun emitsValidationUnionWithoutInternalConfigurationOrFunctions() {
        val directory = createTempDirectory("base-ui-otp-validation-test-").toFile()
        try {
            val definition = directory.resolve("otp.d.ts").apply {
                writeText(
                    """
                    interface OTPValidationConfig {
                      inputMode: 'numeric' | 'text';
                    }
                    export type OTPValidationType = 'numeric' | 'alpha' | 'alphanumeric' | 'none';
                    export declare function getOTPValidationConfig(validationType: OTPValidationType): OTPValidationConfig | null;
                    export declare function normalizeOTPValue(value: string, length: number): string;
                    """.trimIndent()
                )
            }
            val knownTypes = harvestBaseUiExportedTypes(listOf(definition))
            assertEquals("OTPValidationType", knownTypes["OTPValidationType"])
            val converted = convertDefinitions(
                definitionFile = definition,
                typesOnly = true,
                knownTypes = knownTypes,
                preprocess = { adaptBaseUiContent(it, emptyMap(), knownTypes) },
            )
            assertEquals("", converted.main)
            assertEquals(1, converted.extensions.size)
            val union = converted.extensions.single()
            assertContains(
                union.replace(Regex("""\s+"""), " "),
                "sealed /* union */ external interface OTPValidationType",
            )
            for (value in listOf("numeric", "alpha", "alphanumeric", "none")) {
                assertContains(union, "val $value: OTPValidationType")
            }
        } finally {
            directory.deleteRecursively()
        }
    }

    @Test
    fun resolvesOnlyOtpFieldReasonsAndRejectsUnknownConstants() {
        val constants = """
            export declare const inputChange: 'input-change';
            export declare const inputPaste: 'input-paste';
        """.trimIndent()
        val source = """
            export type OTPFieldRootChangeEventReason = typeof REASONS.inputChange | typeof REASONS.inputPaste;
            export type OTPFieldRootInvalidEventReason = typeof REASONS.inputPaste;
            export type OTPFieldRootCompleteEventReason = typeof REASONS.inputChange;
            export type OtherEventReason = typeof REASONS.inputChange;
        """.trimIndent()
        val adapted = resolveBaseUiOtpFieldReasons(source, constants)
        assertContains(adapted, "OTPFieldRootChangeEventReason = 'input-change' | 'input-paste'")
        assertContains(adapted, "OTPFieldRootInvalidEventReason = 'input-paste'")
        assertContains(adapted, "OTPFieldRootCompleteEventReason = 'input-change'")
        assertContains(adapted, "OtherEventReason = typeof REASONS.inputChange")
        assertFailsWith<IllegalArgumentException> {
            resolveBaseUiOtpFieldReasons(source.replace("REASONS.inputPaste", "REASONS.missing"), constants)
        }
    }
}
