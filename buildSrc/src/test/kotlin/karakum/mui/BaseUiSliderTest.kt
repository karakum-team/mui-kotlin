package karakum.mui

import java.io.File
import kotlin.io.path.createTempDirectory
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse

class BaseUiSliderTest {
    @Test
    fun specializesBothModesOnTheSameRootComponent() = withSlider { root, _ ->
        val body = rootConversion(root).main
        val modes = mapOf("Single" to "Double", "Range" to "js.array.ReadonlyArray<Double>")
        for ((mode, type) in modes) {
            val props = interfaceBody(body, "Slider${mode}RootProps")
            assertContains(props, if (mode == "Range") "SliderRootCommonProps" else "SliderRootProps")
            assertContains(props, "override var defaultValue: $type?")
            assertContains(props, "var value: $type?")
            for ((callback, event) in mapOf("onValueChange" to "Change", "onValueCommitted" to "Commit")) {
                assertContains(
                    props.filterNot(Char::isWhitespace),
                    "var$callback:((value:$type,eventDetails:SliderRoot${event}EventDetails)->Unit)?",
                )
            }
        }
        assertFalse("Value extends" in body)
        assertEquals(2, Regex("VAR_TYPE_MISMATCH_ON_OVERRIDE").findAll(body).count())
        val parts = listOf(BaseUiPart("Root", "SliderRoot", root))
        val module = BaseUiModule("slider", "Slider", parts)
        val namespace = requireNotNull(baseUiNamespaceObject(module, baseUiDeclaredTypes(listOf(body))))
        assertContains(namespace, "val Root: react.FC<SliderRootProps>")
        assertContains(baseUiStateHelpers("SliderRoot", body), "fun SliderRootCommonProps.render(")
    }

    @Test
    fun preservesRawStateValuesThumbCallbacksAndEventDetails() = withSlider { root, thumb ->
        val conversion = rootConversion(root)
        val body = conversion.main
        val state = interfaceBody(body, "SliderRootState")
        assertContains(state, "FieldRootState")
        assertContains(state, "var activeThumbIndex: Int")
        assertContains(state, "var values: js.array.ReadonlyArray<Double>")
        assertContains(body, "var largeStep: Double?")
        assertContains(body, "var minStepsBetweenValues: Int?")
        assertContains(body, "var format: js.intl.NumberFormatOptions?")
        val change = interfaceBody(body, "SliderRootChangeEventDetails")
        assertContains(change, "SliderRootChangeEventCustomProperties")
        assertContains(change, "var reason: SliderRootChangeEventReason")
        assertContains(change, "fun cancel()")
        assertContains(change, "fun allowPropagation()")
        assertContains(change, "var trigger: web.dom.Element?")
        val commit = interfaceBody(body, "SliderRootCommitEventDetails")
        assertContains(commit, "var reason: SliderRootCommitEventReason")
        assertContains(commit, "var event: web.events.Event")
        assertFalse("cancel" in commit)
        for (kind in listOf("Change", "Commit")) {
            val union = conversion.extensions.single { "external interface SliderRoot${kind}EventReason" in it }
            for (reason in listOf("input-change", "track-press", "drag", "keyboard", "none")) {
                assertContains(union, "@JsValue(\"$reason\")")
            }
        }

        val thumbBody = convertSlider(thumb, ::adaptBaseUiSliderThumb).main.filterNot(Char::isWhitespace)
        assertContains(thumbBody, "vargetAriaLabel:((index:Int)->String)?")
        assertContains(thumbBody, "vargetAriaValueText:((formattedValue:String,value:Double,index:Int)->String)?")
        assertContains(thumbBody, "SliderThumbState:SliderRootState")
    }

    @Test
    fun rejectsChangesToTheModeDependentSignatures() = withSlider { root, _ ->
        for ((original, changed) in listOf(
            "Value extends number | readonly number[] =" to "Value extends string | readonly string[] =",
            "defaultValue?: Value | undefined" to "defaultValue?: number | undefined",
            "value?: Value | undefined" to "value?: number | undefined",
            "eventDetails: SliderRoot.ChangeEventDetails" to "eventDetails: SliderRoot.CommitEventDetails",
            "eventDetails: SliderRoot.CommitEventDetails" to "eventDetails: SliderRoot.ChangeEventDetails",
            "typeof REASONS.keyboard" to "typeof REASONS.unknownReason",
        )) {
            val content = root.readText()
            assertContains(content, original)
            assertFailsWith<IllegalArgumentException>(original) {
                adaptBaseUiSliderRoot(content.replaceFirst(original, changed), REASONS)
            }
        }
    }

    private fun rootConversion(root: File): ConversionResult {
        val converted = convertSlider(root) { adaptBaseUiSliderRoot(it, REASONS) }
        return converted.copy(main = adaptBaseUiSliderRootKotlin(converted.main))
    }

    private fun interfaceBody(source: String, name: String): String =
        source.substringAfter("external interface $name", "").substringBefore("\n}")

    private fun convertSlider(file: File, adapt: (String) -> String): ConversionResult {
        val aliases = buildBaseUiAliases(listOf(file))
        return convertDefinitions(
            definitionFile = file,
            typesOnly = true,
            keepEmptyBodyParents = true,
            collapseMemberValueObjects = true,
            nullableUndefined = true,
            knownTypes = BASE_UI_SLIDER_KNOWN_TYPES,
            preprocess = { adaptBaseUiContent(adapt(it), aliases, BASE_UI_SLIDER_KNOWN_TYPES) },
        )
    }

    private fun withSlider(test: (File, File) -> Unit) {
        val directory = createTempDirectory("base-ui-slider-test-").toFile()
        try {
            val root = directory.resolve("SliderRoot.d.ts").apply { writeText(ROOT) }
            val thumb = directory.resolve("SliderThumb.d.ts").apply { writeText(THUMB) }
            test(root, thumb)
        } finally {
            directory.deleteRecursively()
        }
    }

    private companion object {
        val REASONS = """
            export declare const inputChange: 'input-change';
            export declare const trackPress: 'track-press';
            export declare const drag: 'drag';
            export declare const keyboard: 'keyboard';
            export declare const none: 'none';
        """.trimIndent()

        const val REASON_UNION =
            "typeof REASONS.inputChange | typeof REASONS.trackPress | typeof REASONS.drag | typeof REASONS.keyboard | typeof REASONS.none"

        val ROOT = """
            export interface SliderRootState extends FieldRootState {
              activeThumbIndex: number;
              disabled: boolean;
              minStepsBetweenValues: number;
              values: readonly number[];
            }
            export interface SliderRootProps<Value extends number | readonly number[] = number | readonly number[]> extends BaseUIComponentProps<'div', SliderRootState> {
              disabled?: boolean | undefined;
              /** Initial value. */
              defaultValue?: Value | undefined;
              format?: Intl.NumberFormatOptions | undefined;
              largeStep?: number | undefined;
              minStepsBetweenValues?: number | undefined;
              value?: Value | undefined;
              onValueChange?: ((value: Value extends number ? number : Value, eventDetails: SliderRoot.ChangeEventDetails) => void) | undefined;
              onValueCommitted?: ((value: Value extends number ? number : Value, eventDetails: SliderRoot.CommitEventDetails) => void) | undefined;
            }
            export interface SliderRootChangeEventCustomProperties {
              activeThumbIndex: number;
            }
            export type SliderRootChangeEventReason = $REASON_UNION;
            export type SliderRootChangeEventDetails = BaseUIChangeEventDetails<SliderRoot.ChangeEventReason, SliderRootChangeEventCustomProperties>;
            export type SliderRootCommitEventReason = $REASON_UNION;
            export type SliderRootCommitEventDetails = BaseUIGenericEventDetails<SliderRoot.CommitEventReason>;
            export declare namespace SliderRoot {
              type ChangeEventDetails = SliderRootChangeEventDetails;
              type CommitEventDetails = SliderRootCommitEventDetails;
            }
        """.trimIndent()

        val THUMB = """
            export interface SliderThumbState extends SliderRootState {}
            export interface SliderThumbProps extends BaseUIComponentProps<'div', SliderThumbState> {
              getAriaLabel?: ((index: number) => string) | null | undefined;
              getAriaValueText?: ((formattedValue: string, value: number, index: number) => string) | null | undefined;
            }
        """.trimIndent()
    }
}
