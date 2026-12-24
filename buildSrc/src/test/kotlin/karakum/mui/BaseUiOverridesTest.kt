package karakum.mui

import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertFalse

class BaseUiOverridesTest {
    @Test
    fun distinguishesSameNamedPropertiesInDifferentInterfaces() {
        val source = """
            external interface Empty: FieldRootState

            external interface ButtonProps: NativeButtonProps,
            BaseUiButtonProps {
            var disabled: Boolean?
            var id: ElementId?
            }
            external interface NotAButton {
            var disabled: Boolean
            }
            external interface State: FieldRootState {
            var disabled: Boolean
            }
        """.trimIndent()
        val output = applyBaseUiOverrides(source)
        assertEquals(2, Regex("override var disabled").findAll(output).count())
        assertContains(output, "override var id: ElementId?")
        assertContains(output, "interface NotAButton {\nvar disabled: Boolean")
        assertFalse("Suppress" in output)
    }

    @Test
    fun inheritsTheAriaSpellingAndSuppressesOnlyTheNarrowerThumbHandler() {
        val source = """
            external interface SliderThumbProps: BaseUiDivProps {
            @JsName("aria-valuetext")
            var ariaValueText: String?
            var onFocus: FocusEventHandler<HTMLInputElement>?
            var other: Boolean?
            }
        """.trimIndent()
        val output = applyBaseUiOverrides(source)
        assertFalse("@JsName" in output)
        assertContains(output, "override var ariaValueText: String?")
        assertContains(output, "@Suppress(\"VAR_TYPE_MISMATCH_ON_OVERRIDE\")\noverride var onFocus:")
        assertEquals(1, Regex("Suppress").findAll(output).count())
        assertFalse("override var other" in output)
    }

    @Test
    fun keepsOneDomParentAndDirectSettersOnSpecializedTags() {
        val button = BASE_UI_ELEMENT_PROPS.substringAfter("interface BaseUiButtonProps ").substringBefore("}")
        assertContains(button, ": react.dom.html.ButtonHTMLAttributes<web.html.HTMLButtonElement> {")
        assertContains(button, "override var className: Any?")
        assertContains(button, "override var style: Any?")
        assertContains(button, "override var defaultValue: Any?")
        assertContains(button, "override var defaultChecked: Boolean?")
        assertEquals(2, Regex("DeprecationLevel.ERROR").findAll(button).count())
    }

    @Test
    fun restoresOnlyExplicitDefaultMembers() {
        val source = """
            external interface CheckboxRootProps: BaseUiSpanProps {
            var defaultChecked: Boolean?
            }
            external interface RadioGroupProps<Value>: BaseUiDivProps {
            var defaultValue: Value?
            }
        """.trimIndent()
        val output = applyBaseUiOverrides(source)
        assertContains(output, """@Suppress("OVERRIDE_DEPRECATION")""")
        assertContains(output, """@Suppress("VAR_TYPE_MISMATCH_ON_OVERRIDE", "OVERRIDE_DEPRECATION")""")
        assertContains(output, "override var defaultChecked: Boolean?")
        assertContains(output, "override var defaultValue: Value?")
    }
}
