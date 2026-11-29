package karakum.mui

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class BaseUiFormattingChildrenTest {

    @Test
    fun generatesPartSpecificFormattingCallbackHelpers() {
        val slider = baseUiFormattingChildrenHelper("SliderValue")
        val meter = baseUiFormattingChildrenHelper("MeterValue")
        val progress = baseUiFormattingChildrenHelper("ProgressValue")

        assertTrue("fun SliderValueProps.children(" in slider)
        assertTrue(
            "block: (formattedValues: js.array.ReadonlyArray<String>, " +
                    "values: js.array.ReadonlyArray<Double>) -> react.ReactNode" in slider,
        )

        assertTrue("block: (formattedValue: String, value: Double) -> react.ReactNode" in meter)
        assertTrue("fun MeterValueProps.children(" in meter)

        assertTrue("block: (formattedValue: String?, value: Double?) -> react.ReactNode" in progress)
        assertTrue("fun ProgressValueProps.children(" in progress)
    }

    @Test
    fun doesNotGenerateFormattingHelpersForOtherParts() {
        assertEquals("", baseUiFormattingChildrenHelper("SliderRoot"))
        assertEquals("", baseUiFormattingChildrenHelper("FieldValidity"))
    }
}
