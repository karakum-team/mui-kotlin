package karakum.mui

import java.io.File

private const val VALIDITY_INDEX = "FieldValidityData['state']"
private const val VALIDITY_CHILDREN = "(state: FieldValidityState) => React.ReactNode"
private const val VALIDITY_STATE = "export interface FieldValidityState extends Omit<FieldValidityData, 'state'> {"

internal val BASE_UI_FIELD_VALIDITY_PLAIN_OBJECTS = setOf("FieldValidityFlags", "FieldValidityData", "FieldValidityState")

internal val BASE_UI_FIELD_VALIDITY_KNOWN_TYPES = mapOf(
    "FieldValidityFlags" to "FieldValidityFlags",
    VALIDITY_INDEX to "FieldValidityFlags",
    "unknown" to "Any?", // Both value and initialValue can be null before a control registers.
    VALIDITY_CHILDREN to "(state: FieldValidityState) -> react.ReactNode?",
)

private val VALIDITY_FLAGS = """
    badInput: boolean;
    customError: boolean;
    patternMismatch: boolean;
    rangeOverflow: boolean;
    rangeUnderflow: boolean;
    stepMismatch: boolean;
    tooLong: boolean;
    tooShort: boolean;
    typeMismatch: boolean;
    valueMissing: boolean;
    /** Can be null before validation or while an asynchronous validator is pending. */
    valid: boolean | null;
""".trimIndent()

private val VALIDITY_FIELDS = """
    /** First local message, or an empty string even when an external error marks the field invalid. */
    error: string;
    /** Local validation messages in order. Form errors are displayed separately by Field.Error. */
    errors: string[];
    value: unknown;
    initialValue: unknown;
""".trimIndent().prependIndent("  ")

internal fun validateBaseUiFieldValidity(typesDir: File) {
    val field = typesDir.resolve("field")
    field.resolve("index.d.ts").requireBaseUiDeclarations(
        """export * as Field from "./index.parts.js";""",
        """export type * from "./root/FieldRoot.js";""",
        """export type * from "./validity/FieldValidity.js";""",
    )
    field.resolve("index.parts.d.ts").requireBaseUiDeclarations(
        """export { FieldRoot as Root } from "./root/FieldRoot.js";""",
        """export { FieldValidity as Validity } from "./validity/FieldValidity.js";""",
        """export type { FieldValidityData as ValidityData } from "./root/FieldRoot.js";""",
    )
    field.resolve("root/FieldRoot.d.ts").requireBaseUiDeclarations(
        "export interface FieldValidityData { state: { $VALIDITY_FLAGS }; $VALIDITY_FIELDS }",
    )
    field.resolve("validity/FieldValidity.d.ts").requireBaseUiDeclarations(
        """import type { FieldValidityData } from "../root/FieldRoot.js";""",
        """import type { TransitionStatus } from "../../internals/useTransitionStatus.js";""",
        "export declare const FieldValidity: React.FC<FieldValidity.Props>;",
        "$VALIDITY_STATE validity: $VALIDITY_INDEX; transitionStatus: TransitionStatus; }",
        "export interface FieldValidityProps { children: $VALIDITY_CHILDREN; }",
        "export declare namespace FieldValidity { type State = FieldValidityState; type Props = FieldValidityProps; }",
    )
}

/** Extract the checked inline object before the shared adapter collapses its members. */
internal fun adaptBaseUiFieldValidityRoot(content: String): String {
    // Match just the checked pair of brace levels, independent of the closing braces' indentation.
    val pattern = Regex("""^export interface FieldValidityData \{\s*state:\s*\{[^{}]*}\s*;[^{}]*}""", RegexOption.MULTILINE)
    val data = requireNotNull(pattern.findAll(content).singleOrNull()) { "Unsupported FieldValidityData declaration" }
    val replacement = """
export interface FieldValidityFlags {
${VALIDITY_FLAGS.prependIndent("  ")}
}
export interface FieldValidityData {
  state: FieldValidityFlags;
$VALIDITY_FIELDS
}
""".trim()
    return content.replaceRange(data.range, replacement)
}

/** Project the four retained fields before the shared Omit handling restores the excluded state. */
internal fun adaptBaseUiFieldValidity(content: String): String {
    require(VALIDITY_STATE in content && "validity: $VALIDITY_INDEX;" in content && "children: $VALIDITY_CHILDREN;" in content) {
        "Unsupported FieldValidity declaration layout"
    }
    return content.replace(VALIDITY_STATE, "export interface FieldValidityState {\n$VALIDITY_FIELDS")
}
