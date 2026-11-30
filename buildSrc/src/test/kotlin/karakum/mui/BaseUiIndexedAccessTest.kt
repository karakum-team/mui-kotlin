package karakum.mui

import kotlin.io.path.createTempDirectory
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertFalse

class BaseUiIndexedAccessTest {
    @Test
    fun preservesTheOptionalDivClickHandlerOnAllRedeclaringMenuParts() {
        for (name in listOf("MenuItem", "MenuCheckboxItem", "MenuRadioItem", "MenuSubmenuTrigger")) {
            val result = convert(
                name,
                """
                export interface ${name}Props extends BaseUIComponentProps<'div', ${name}State> {
                  onClick?: BaseUIComponentProps<'div', ${name}State>['onClick'] | undefined;
                }
                """,
            )

            assertContains(result, "BaseUiDivProps")
            assertContains(
                result,
                "var onClick: react.dom.events.EventHandler<BaseUIMouseEvent<web.html.HTMLDivElement>>?",
            )
            assertFalse("Any?" in result)
        }
    }

    @Test
    fun resolvesAriaValueTextOnEveryPartUsingTheSameReactMember() {
        for (name in listOf("SliderThumb", "MeterRoot", "ProgressRoot")) {
            val valueMembers = when (name) {
                "MeterRoot" -> """
                    value: number;
                    getAriaValueText?: ((formattedValue: string, value: number) => string) | undefined;
                """.trimIndent()
                "ProgressRoot" -> """
                    value: number | null;
                    getAriaValueText?: ((formattedValue: string, value: number | null) => string) | undefined;
                """.trimIndent()
                else -> ""
            }
            val result = convert(
                name,
                buildString {
                    appendLine("export interface ${name}Props extends BaseUIComponentProps<'div', ${name}State> {")
                    appendLine("  'aria-valuetext'?: React.AriaAttributes['aria-valuetext'] | undefined;")
                    if (valueMembers.isNotEmpty()) appendLine(valueMembers.prependIndent("  "))
                    appendLine("}")
                },
            )

            assertContains(result, "var ariaValueText: String?")
        }
    }

    @Test
    fun leavesUnknownIndexedAccessesAndTheSharedMuiPathUnchanged() {
        val source = """
            export interface OtherProps {
              onClick?: BaseUiDivProps['onClick'] | undefined;
              onMouseDown?: BaseUiDivProps['onMouseDown'] | undefined;
              label?: React.AriaAttributes['aria-valuetext'] | undefined;
              description?: React.AriaAttributes['aria-description'] | undefined;
            }
        """
        val baseUi = convert("Other", source)
        assertContains(baseUi, "var onMouseDown: Any? /* BaseUiDivProps['onMouseDown'] */")
        assertContains(baseUi, "var description: Any? /* React.AriaAttributes['aria-description'] */")

        val mui = convert("Other", source, baseUi = false)
        assertContains(mui, "var onClick: Any? /* BaseUiDivProps['onClick'] */")
        assertContains(mui, "var label: Any? /* React.AriaAttributes['aria-valuetext'] */")
    }

    private fun convert(
        name: String,
        source: String,
        baseUi: Boolean = true,
    ): String {
        val directory = createTempDirectory("base-ui-indexed-access-test-").toFile()
        try {
            val definition = directory.resolve("$name.d.ts").apply { writeText(source.trimIndent()) }
            val knownTypes = if (baseUi)
                BASE_UI_INDEXED_ACCESS_TYPES + BASE_UI_METER_ROOT_NUMERIC_TYPES + BASE_UI_PROGRESS_ROOT_NUMERIC_TYPES
            else emptyMap()
            return convertDefinitions(
                definitionFile = definition,
                typesOnly = true,
                keepEmptyBodyParents = baseUi,
                knownTypes = knownTypes,
                nullableUndefined = baseUi,
                preprocess = if (baseUi) ({ adaptBaseUiContent(it, emptyMap(), knownTypes) }) else null,
            ).main
        } finally {
            directory.deleteRecursively()
        }
    }
}
