package karakum.mui

import kotlin.io.path.createTempDirectory
import kotlin.test.Test
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class BaseUiProgressRootNumericTypesTest {

    @Test
    fun preservesNullableDoubleForProgressRootAndAriaCallback() {
        val directory = createTempDirectory("base-ui-progress-number-test-").toFile()
        val definition = directory.resolve("ProgressRoot.d.ts")
        val knownTypes = BASE_UI_PROGRESS_ROOT_NUMERIC_TYPES

        try {
            definition.writeText(
                """
                export interface ProgressRootProps {
                  value: number | null;
                  min?: number;
                  max?: number;
                  getAriaValueText?: ((formattedValue: string, value: number | null) => string) | undefined;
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

            assertTrue("var value: Double?" in converted)
            assertTrue(
                Regex("""var getAriaValueText: \(\(formattedValue: String, value: Double\?\)\s*->\s*String\)\?""")
                    .containsMatchIn(converted),
                converted,
            )
            assertTrue("var min: Double?" in converted)
            assertTrue("var max: Double?" in converted)
            assertTrue("var value: Number" in converted)
            assertFalse(BASE_UI_PROGRESS_ROOT_NUMBER in converted)
        } finally {
            definition.delete()
            directory.delete()
        }
    }

    @Test
    fun failsLoudlyWhenProgressRootNumericShapeChanges() {
        val source = """
            export interface ProgressRootProps {
              value?: number | null;
              getAriaValueText?: ((formattedValue: string, value: number | null) => string) | undefined;
            }
        """.trimIndent()

        assertFailsWith<IllegalStateException> {
            adaptBaseUiProgressRootValueTypes(source)
        }
    }
}
