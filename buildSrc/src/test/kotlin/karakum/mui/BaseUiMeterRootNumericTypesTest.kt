package karakum.mui

import kotlin.io.path.createTempDirectory
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class BaseUiMeterRootNumericTypesTest {

    @Test
    fun usesDoubleOnlyForMeterRootValueAndAriaCallbackValue() {
        val directory = createTempDirectory("base-ui-meter-number-test-").toFile()
        val definition = directory.resolve("MeterRoot.d.ts")
        val knownTypes = BASE_UI_METER_ROOT_NUMERIC_TYPES

        try {
            definition.writeText(
                """
                export interface MeterRootProps extends BaseUIComponentProps<'div', MeterRootState> {
                  value: number;
                  min?: number;
                  max?: number;
                  getAriaValueText?: ((formattedValue: string, value: number) => string) | undefined;
                }

                export interface UnrelatedProps {
                  value: number;
                }
                """.trimIndent()
            )

            val converted = convertDefinitions(
                definitionFile = definition,
                preprocess = { adaptBaseUiContent(it, emptyMap(), knownTypes) },
                knownTypes = knownTypes,
            ).main

            assertTrue("var value: Double" in converted)
            assertTrue(
                Regex("""var getAriaValueText: \(\(formattedValue: String, value: Double\)\s*->\s*String\)\?""")
                    .containsMatchIn(converted),
                converted,
            )
            assertTrue("var min: Double?" in converted)
            assertTrue("var max: Double?" in converted)
            assertTrue("var value: Number" in converted)
            assertFalse(BASE_UI_METER_ROOT_NUMBER in converted)
        } finally {
            definition.delete()
            directory.delete()
        }
    }
}
