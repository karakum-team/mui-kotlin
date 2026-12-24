package karakum.mui

import kotlin.io.path.createTempDirectory
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertFalse

class BaseUiUndefinedPropertiesTest {
    @Test
    fun preservesNullabilityThroughLiteralUnionExtraction() {
        // The installed MenuViewport state has both shapes; MenuPopup has the same instant union.
        val result = convert(
            "MenuViewport",
            """
            export interface MenuViewportState {
              activationDirection: string | undefined;
              instant: 'dismiss' | 'click' | 'group' | 'trigger-change' | undefined;
            }
            """,
        )

        assertContains(result.main, "var activationDirection: String?")
        assertContains(result.main, "var instant: MenuViewportInstant?")
        val union = result.extensions.single()
        for (value in listOf("dismiss", "click", "group", "triggerChange")) {
            assertContains(union, "val $value: MenuViewportInstant")
        }
        assertFalse("undefined" in union)
    }

    @Test
    fun retainsMappedAliasesAndMakesOnlyTheOuterValueNullable() {
        val result = convert(
            "SliderThumb",
            """
            export interface ThumbMetadata {
              inputId: string | undefined;
              orientation: Orientation | undefined;
              transitionStatus: TransitionStatus;
              optionalTransitionStatus: TransitionStatus | undefined;
              callback: (() => void) | undefined;
              nullableCallback: (() => void) | null | undefined;
              nullableResult: (() => string | null) | undefined;
              callbackAlias: NullableCallback | undefined;
              undefinedFirst: undefined | string;
              parenthesized: (string | undefined);
            }
            """,
            knownTypes = mapOf("TransitionStatus" to "TransitionStatus?", "NullableCallback" to "(() -> Unit)?"),
        )

        for (property in listOf("inputId", "undefinedFirst", "parenthesized")) {
            assertContains(result.main, "var $property: String?")
        }
        assertContains(result.main, "var orientation: Orientation?")
        assertContains(result.main, "var transitionStatus: TransitionStatus?")
        assertContains(result.main, "var optionalTransitionStatus: TransitionStatus?")
        assertContains(result.main, "var callback: (()->Unit)?")
        assertContains(result.main, "var nullableCallback: (()->Unit)?")
        assertContains(result.main, "var nullableResult: (()->String?)?")
        assertContains(result.main, "var callbackAlias: (() -> Unit)?")
        assertFalse("??" in result.main)
    }

    @Test
    fun keepsSliderThumbCallbacksNullableOnlyOnce() {
        val result = convert(
            "SliderThumb",
            """
            export interface SliderThumbProps {
              getAriaLabel?: ((index: number) => string) | null | undefined;
              getAriaValueText?: ((formattedValue: string, value: number, index: number) => string) | null | undefined;
            }
            """,
        )

        assertEquals(
            listOf(
                "var getAriaLabel: ((index: Number)->String)?",
                "var getAriaValueText: ((formattedValue: String, value: Number, index: Number)->String)?",
            ),
            result.main.lines().map(String::trim).filter { it.startsWith("var ") },
        )
    }

    @Test
    fun distinguishesNullableCallbacksFromNullableResultsForOptionalAndRequiredMembers() {
        val result = convert(
            "Callbacks",
            """
            export interface CallbacksProps {
              filter?: ((text: string, query: string) => boolean) | null | undefined;
              optionalResult?: (index: number) => string | null;
              optionalBoth?: ((index: number) => string | null) | null | undefined;
              requiredCallback: ((index: number) => string) | null | undefined;
              requiredResult: (index: number) => string | null;
              requiredBoth: ((index: number) => string | null) | null | undefined;
              optionalCallbackAlias?: NullableCallback | undefined;
              optionalResultAlias?: NullableResult | undefined;
              optionalFunctionResultAlias?: NullableFunctionResult | undefined;
              requiredCallbackAlias: NullableCallback | undefined;
              requiredResultAlias: NullableResult | undefined;
            }
            """,
            knownTypes = mapOf(
                "NullableCallback" to "((index: Number) -> String)?",
                "NullableResult" to "(index: Number) -> String?",
                "NullableFunctionResult" to "(index: Number) -> (() -> String)?",
            ),
        )

        assertEquals(
            listOf(
                "var filter: ((text: String, query: String)->Boolean)?",
                "var optionalResult: ((index: Number)->String?)?",
                "var optionalBoth: ((index: Number)->String?)?",
                "var requiredCallback: ((index: Number)->String)?",
                "var requiredResult: (index: Number)->String?",
                "var requiredBoth: ((index: Number)->String?)?",
                "var optionalCallbackAlias: ((index: Number) -> String)?",
                "var optionalResultAlias: ((index: Number) -> String?)?",
                "var optionalFunctionResultAlias: ((index: Number) -> (() -> String)?)?",
                "var requiredCallbackAlias: ((index: Number) -> String)?",
                "var requiredResultAlias: ((index: Number) -> String?)?",
            ),
            result.main.lines().map(String::trim).filter { it.startsWith("var ") },
        )
    }

    @Test
    fun handlesParsedMembersWithInlineSemicolonsAndMultilineFormatting() {
        val result = convert(
            "Formatting",
            """
            export interface FormattingProps {
                callback: ((config: { enabled: boolean; }) => void) | undefined;
                multiline:
                  string | undefined;
                spaced:    string | undefined;
            }
            """,
        )

        assertContains(result.main, "var callback: ((config: Any? /* { enabled: boolean; } */)->Unit)?")
        assertContains(result.main, "var multiline: String?")
        assertContains(result.main, "var spaced: String?")
    }

    @Test
    fun makesOnlyTheCallbackResultsNullableInRequiredFunctions() {
        val source = """
            export interface Unaffected {
              label?: string | undefined;
              instant?: 'dismiss' | 'click' | undefined;
              callback?: (() => void) | undefined;
              nullableCallback?: (() => void) | null | undefined;
              result: () => string | undefined;
              groupedResult: (() => string | undefined);
              array: (string | undefined)[];
              generic: React.RefObject<string | undefined>;
              functionGeneric: React.RefObject<() => string | undefined>;
              literal: 'contains | undefined';
            }
        """.trimIndent()

        assertEquals(source, adaptBaseUiContent(source, emptyMap(), emptyMap()))
        val baseUi = convert("Unaffected", source)
        val mui = convert("Unaffected", source, baseUi = false)
        assertContains(baseUi.main, "var result: ()->String?")
        assertContains(baseUi.main, "var groupedResult: ()->String?")
        val resultProperties = Regex("""(?m)^\s*var (result|groupedResult): .+$""")
        assertEquals(mui.main.replace(resultProperties, ""), baseUi.main.replace(resultProperties, ""))
        assertEquals(mui.extensions, baseUi.extensions)
    }

    @Test
    fun keepsTheSharedMuiPathUnchanged() {
        val result = convert(
            "Other",
            """
            export interface OtherState {
              label: string | undefined;
              instant: 'dismiss' | 'click' | undefined;
              callback: (() => void) | undefined;
            }
            """,
            baseUi = false,
        )

        assertContains(result.main, "var label: String\n")
        assertContains(result.main, "var instant: OtherInstant\n")
        assertContains(result.main, "var callback: ()->Unit\n")
    }

    private fun convert(
        name: String,
        source: String,
        knownTypes: Map<String, String> = emptyMap(),
        baseUi: Boolean = true,
    ): ConversionResult {
        val directory = createTempDirectory("base-ui-undefined-test-").toFile()
        try {
            val definition = directory.resolve("$name.d.ts").apply { writeText(source.trimIndent()) }
            return convertDefinitions(
                definitionFile = definition,
                typesOnly = true,
                knownTypes = knownTypes,
                nullableUndefined = baseUi,
                collapseMemberValueObjects = baseUi,
                preprocess = if (baseUi) ({ adaptBaseUiContent(it, emptyMap(), knownTypes) }) else null,
            )
        } finally {
            directory.deleteRecursively()
        }
    }
}
