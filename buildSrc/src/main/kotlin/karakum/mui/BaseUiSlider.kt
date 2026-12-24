package karakum.mui

import java.io.File

private const val SLIDER_VALUE_BOUND = "number | readonly number[]"
private const val SLIDER_VALUE_PARAMETER = "Value extends $SLIDER_VALUE_BOUND"
private const val SLIDER_VALUE_PARAMETER_WITH_DEFAULT = "$SLIDER_VALUE_PARAMETER = $SLIDER_VALUE_BOUND"
private const val SLIDER_ROOT_HEADER =
    "export interface SliderRootProps<$SLIDER_VALUE_PARAMETER_WITH_DEFAULT> extends BaseUIComponentProps<'div', SliderRootState> {"
private const val SLIDER_CALLBACK_VALUE = "Value extends number ? number : Value"
private const val SLIDER_NUMBER = "SliderNumber"
private const val SLIDER_INTEGER = "SliderInteger"
private const val SLIDER_VALUES = "SliderValues"

internal val BASE_UI_SLIDER_KNOWN_TYPES = mapOf(
    SLIDER_NUMBER to "Double",
    SLIDER_INTEGER to "Int",
    SLIDER_VALUES to "js.array.ReadonlyArray<Double>",
    "Intl.NumberFormatOptions" to "js.intl.NumberFormatOptions",
    "Element" to "web.dom.Element",
    "SliderRootChangeEventReason" to "SliderRootChangeEventReason",
    "SliderRootCommitEventReason" to "SliderRootCommitEventReason",
)

private val SLIDER_ROOT_PROPS = Regex("^${Regex.escape(SLIDER_ROOT_HEADER)}\\n([\\s\\S]*?)^}", RegexOption.MULTILINE)

private val SLIDER_MODE_PROPERTIES = mapOf(
    "defaultValue" to "Value",
    "value" to "Value",
    "onValueChange" to "((value: $SLIDER_CALLBACK_VALUE, eventDetails: SliderRoot.ChangeEventDetails) => void)",
    "onValueCommitted" to "((value: $SLIDER_CALLBACK_VALUE, eventDetails: SliderRoot.CommitEventDetails) => void)",
)

private const val SLIDER_CHANGE_EVENT_ALIAS =
    "export type SliderRootChangeEventDetails = BaseUIChangeEventDetails<SliderRoot.ChangeEventReason, SliderRootChangeEventCustomProperties>;"
private const val SLIDER_COMMIT_EVENT_ALIAS =
    "export type SliderRootCommitEventDetails = BaseUIGenericEventDetails<SliderRoot.CommitEventReason>;"

internal fun validateBaseUiSlider(typesDir: File) {
    val slider = typesDir.resolve("slider")
    slider.resolve("index.d.ts").requireBaseUiDeclarations(
        """export * as Slider from "./index.parts.js";""",
        """export type * from "./root/SliderRoot.js";""",
    )
    slider.resolve("index.parts.d.ts").requireBaseUiDeclarations(
        """export { SliderRoot as Root } from "./root/SliderRoot.js";""",
    )
    slider.resolve("root/SliderRoot.d.ts").requireBaseUiDeclarations(
        """
        export declare const SliderRoot: {
            <$SLIDER_VALUE_PARAMETER>(props: SliderRoot.Props<Value> & {
                ref?: React.Ref<HTMLDivElement> | undefined;
            }): React.JSX.Element;
        };
        """,
        "type Props<$SLIDER_VALUE_PARAMETER_WITH_DEFAULT> = SliderRootProps<Value>;",
        "type State = SliderRootState;",
        "export interface SliderRootState extends FieldRootState { activeThumbIndex: number;",
        SLIDER_CHANGE_EVENT_ALIAS,
        SLIDER_COMMIT_EVENT_ALIAS,
        """
        export interface SliderRootChangeEventCustomProperties {
            activeThumbIndex: number;
        }
        """,
    )
    typesDir.resolve("internals/createBaseUIEventDetails.d.ts").requireBaseUiDeclarations(
        """
        type BaseUIChangeEventDetail<Reason extends string, CustomProperties extends object> = {
            reason: Reason;
            event: ReasonToEvent<Reason>;
            cancel: () => void;
            allowPropagation: () => void;
            isCanceled: boolean;
            isPropagationAllowed: boolean;
            trigger: Element | undefined;
        } & CustomProperties;
        """,
        """
        type BaseUIGenericEventDetail<Reason extends string, CustomProperties extends object> = {
            reason: Reason;
            event: ReasonToEvent<Reason>;
        } & CustomProperties;
        """,
    )
}

/** Specialize the four correlated members while keeping the common props and their documentation. */
internal fun adaptBaseUiSliderRoot(content: String, reasonParts: String): String {
    val props = requireNotNull(SLIDER_ROOT_PROPS.findAll(content).singleOrNull()) { "Unsupported SliderRootProps declaration" }
    var common = props.groupValues[1]
    val modeMembers = SLIDER_MODE_PROPERTIES.map { (name, type) ->
        val declaration = Regex("(?m)^(?:  /\\*\\*(?:(?!\\*/)[\\s\\S])*\\*/\\n)?  ${Regex.escape("$name?: $type | undefined;")}\\n")
        val member = requireNotNull(declaration.findAll(common).singleOrNull()) { "Unsupported SliderRootProps.$name" }
        common = common.removeRange(member.range)
        member.value
    }.joinToString("")

    val commonProps = "${SLIDER_ROOT_HEADER.replace("<$SLIDER_VALUE_PARAMETER_WITH_DEFAULT>", "")}\n$common}"
    val modes = listOf("Single" to SLIDER_NUMBER, "Range" to SLIDER_VALUES).joinToString("\n\n") { (name, valueType) ->
        val members = modeMembers
            .replace("(value: $SLIDER_CALLBACK_VALUE,", "(value: $valueType,")
            .replace(": Value | undefined;", ": $valueType | undefined;")
        "export interface Slider${name}RootProps extends SliderRootProps {\n$members}"
    }
    val normalized = content.replaceRange(props.range, "$commonProps\n\n$modes")
        .replaceSliderDeclaration("  largeStep?: number | undefined;", "  largeStep?: $SLIDER_NUMBER | undefined;")
        .replaceSliderDeclaration("  minStepsBetweenValues?: number | undefined;", "  minStepsBetweenValues?: $SLIDER_INTEGER | undefined;")
        .replaceSliderDeclaration("  minStepsBetweenValues: number;", "  minStepsBetweenValues: $SLIDER_INTEGER;")
        .replaceSliderDeclaration("  values: readonly number[];", "  values: $SLIDER_VALUES;")
        .replace("  activeThumbIndex: number;", "  activeThumbIndex: $SLIDER_INTEGER;")
        .replaceSliderDeclaration(SLIDER_CHANGE_EVENT_ALIAS, SLIDER_CHANGE_EVENT_DETAILS)
        .replaceSliderDeclaration(SLIDER_COMMIT_EVENT_ALIAS, SLIDER_COMMIT_EVENT_DETAILS)

    return listOf("SliderRootChangeEventReason", "SliderRootCommitEventReason").fold(normalized) { result, name ->
        val pattern = Regex("(?m)^export type $name = ([^;]+);")
        val reason = requireNotNull(pattern.findAll(result).singleOrNull()) { "Missing Slider reason alias: $name" }
        result.replaceRange(reason.range, resolveBaseUiReasonAlias(name, reason.groupValues[1], reasonParts))
    }
}

private val SLIDER_CHANGE_EVENT_DETAILS = """
export interface SliderRootChangeEventDetails extends SliderRootChangeEventCustomProperties {
  reason: SliderRootChangeEventReason;
  event: Event;
  cancel(): void;
  allowPropagation(): void;
  isCanceled: boolean;
  isPropagationAllowed: boolean;
  trigger: Element | undefined;
}
""".trimIndent()

private val SLIDER_COMMIT_EVENT_DETAILS = """
export interface SliderRootCommitEventDetails {
  reason: SliderRootCommitEventReason;
  event: Event;
}
""".trimIndent()

internal fun adaptBaseUiSliderThumb(content: String): String = content
    .replaceSliderDeclaration(
        "getAriaLabel?: ((index: number) => string) | null | undefined;",
        "getAriaLabel?: ((index: $SLIDER_INTEGER) => string) | null | undefined;",
    )
    .replaceSliderDeclaration(
        "getAriaValueText?: ((formattedValue: string, value: number, index: number) => string) | null | undefined;",
        "getAriaValueText?: ((formattedValue: string, value: $SLIDER_NUMBER, index: $SLIDER_INTEGER) => string) | null | undefined;",
    )

internal fun adaptBaseUiSliderRootKotlin(content: String): String = content
    .replaceSliderDeclaration(
        "external interface SliderRootProps:",
        """
        /** Common DOM, positioning and state props for both Slider modes. */
        external interface SliderRootCommonProps:
        """.trimIndent(),
    )
    .replaceSliderDeclaration(
        "external interface SliderRangeRootProps: \nSliderRootProps",
        """
        /** Supply an array value or default through [Slider.RangeRoot] or [Slider.createRangeRoot]. */
        external interface SliderRangeRootProps: SliderRootCommonProps
        """.trimIndent(),
    )
    // HTMLAttributes has an untyped defaultValue for other DOM elements. Upstream omits it and
    // gives Slider its own value type instead, while Kotlin inherits the rest of the DOM surface.
    .replaceSliderDeclaration(
        "var defaultValue: Double?",
        "@Suppress(\"VAR_TYPE_MISMATCH_ON_OVERRIDE\", \"OVERRIDE_DEPRECATION\")\noverride var defaultValue: Double?",
    )
    .replaceSliderDeclaration(
        "var defaultValue: js.array.ReadonlyArray<Double>?",
        "@Suppress(\"VAR_TYPE_MISMATCH_ON_OVERRIDE\", \"OVERRIDE_DEPRECATION\")\noverride var defaultValue: js.array.ReadonlyArray<Double>?",
    )
    // Keep HTMLAttributes.defaultValue from accepting arbitrary values on the unspecialized FC.
    .replaceSliderDeclaration(
        "BaseUiDivProps {",
        """
        BaseUiDivProps {
        @Deprecated("Choose SliderSingleRootProps or Slider.RangeRoot", level = DeprecationLevel.ERROR)
        override var defaultValue: Any?
        """.trimIndent(),
    )
    .replaceSliderDeclaration("var disabled: Boolean\n", "override var disabled: Boolean\n")
    .replaceSliderDeclaration("var cancel: ()->Unit", "fun cancel()")
    .replaceSliderDeclaration("var allowPropagation: ()->Unit", "fun allowPropagation()") + SLIDER_ROOT_BRIDGE

private val SLIDER_ROOT_BRIDGE = """

/** Use `Slider.Root<SliderSingleRootProps>` for a scalar or [Slider.RangeRoot] for an array. */
sealed external interface SliderRootProps : SliderRootCommonProps

@PublishedApi
internal external interface SliderRangeRootInternalProps : SliderRootProps, SliderRangeRootProps
"""

internal val BASE_UI_SLIDER_HELPERS = """
/** Base UI chooses the mode from the controlled value, or the initial default when uncontrolled. */
@PublishedApi
internal fun SliderRangeRootProps.requireRangeValue() {
    val initial: Any? = if (value === kotlin.js.undefined) defaultValue else value
    require(initial is Array<*>) { "Slider.RangeRoot requires an array value or defaultValue" }
}

/** Set value or defaultValue to an array with one value per thumb. Change the React key when switching Slider modes. */
context(builder: react.ChildrenBuilder)
inline fun Slider.RangeRoot(crossinline block: SliderRangeRootProps.() -> Unit) {
    with(builder) {
        Root<SliderRangeRootInternalProps> {
            block()
            requireRangeValue()
        }
    }
}

/** Create a range element with the same initialization check as [Slider.RangeRoot]. Change the React key when switching modes. */
fun Slider.createRangeRoot(
    block: SliderRangeRootProps.() -> Unit,
): react.ReactElement<out SliderRangeRootProps> =
    Root.create<SliderRangeRootInternalProps> {
        block()
        requireRangeValue()
    }
""".trimIndent()

private fun String.replaceSliderDeclaration(declaration: String, replacement: String): String {
    val start = indexOf(declaration)
    require(start >= 0 && start == lastIndexOf(declaration)) { "Unsupported Slider declaration: ${declaration.trim()}" }
    return replaceRange(start, start + declaration.length, replacement)
}
