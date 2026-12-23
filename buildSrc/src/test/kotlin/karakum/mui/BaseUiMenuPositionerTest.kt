package karakum.mui

import java.io.File
import kotlin.io.path.createTempDirectory
import kotlin.test.*

class BaseUiMenuPositionerTest {
    @Test
    fun overridesOnlyTheIndexedPropsAndKeepsTheMutableState() = withPositioner(::checkConversion)

    @Test
    fun acceptsTheInstalledContractWhenAvailable() {
        val directory = listOf(File("build/js/node_modules/@base-ui/react"), File("../build/js/node_modules/@base-ui/react"))
            .firstOrNull { it.resolve("package.json").isFile } ?: return
        validateBaseUiMenuPositioner(directory)
        checkConversion(directory)
    }

    @Test
    fun scopesOverridesToPropsEvenWhenStateComesFirst() {
        val state = "external interface MenuPositionerState {\nvar side: Side\nvar align: Align\n}"
        val props = "external interface MenuPositionerProps : UseAnchorPositioningSharedParameters {\nvar align: Align?\nvar side: Side?\n}"
        val input = "$state\n\n$props"
        assertEquals("$state\n\n" + props.replace("var ", "override var "), fixOverrides("MenuPositioner", input))
        assertEquals(input, fixOverrides("ContextMenuPositioner", input))
    }

    @Test
    fun rejectsReboundExportsOrIncompatibleIndexedProperties() = withPositioner { directory ->
        drift(directory, INDEX, "export type *" to "export type { Other }")
        drift(directory, PARTS, "MenuPositioner as Positioner" to "Other as Positioner")
        drift(
            directory, POSITIONER,
            "useAnchorPositioning.js" to "other.js",
            "'side' | 'align'" to "'side'",
            "'side' | 'align'" to "'align'",
            "['align']" to "['side']",
            "['side']" to "['align']",
            "align?:" to "align:",
            "side?:" to "side:",
            "side: Side;" to "side?: Side;",
            "align: Align;" to "align?: Align;",
        )
        drift(
            directory, SHARED,
            "'inline-end'" to "'right'",
            "'center'" to "'middle'",
            "side?: Side | undefined;" to "side?: Align | undefined;",
            "align?: Align | undefined;" to "align: Align | undefined;",
        )
    }

    private fun checkConversion(directory: File) {
        val file = directory.resolve(POSITIONER)
        val aliases = buildBaseUiAliases(listOf(file))
        val knownTypes = BASE_UI_POSITIONER_INDEXED_TYPES + ("Side" to "Side")
        val body = convertDefinitions(
            definitionFile = file,
            typesOnly = true,
            keepEmptyBodyParents = true,
            collapseMemberValueObjects = true,
            nullableUndefined = true,
            knownTypes = knownTypes,
            preprocess = { adaptBaseUiContent(it, aliases, knownTypes) },
        ).main
        assertContains(
            body.replace(Regex("""\s+"""), ""),
            "externalinterfaceMenuPositionerProps:UseAnchorPositioningSharedParameters,BaseUiDivProps{",
        )
        val props = body.substringAfter("external interface MenuPositionerProps").substringBefore('}')
        assertContains(props, "@default 'center'")
        assertContains(props, "@default 'bottom'")
        assertContains(props, "override var align: Align?")
        assertContains(props, "override var side: Side?")
        assertEquals(2, Regex("override var").findAll(body).count())
        val state = body.substringAfter("external interface MenuPositionerState").substringBefore('}')
        assertContains(state, "var align: Align")
        assertContains(state, "var side: Side")
        assertFalse("override" in state || "@JsPlainObject" in body)
        val helpers = baseUiStateHelpers("MenuPositioner", body)
        for (name in listOf("className", "style", "render"))
            assertContains(helpers, "fun MenuPositionerProps.$name(")
    }

    private fun drift(directory: File, path: String, vararg changes: Pair<String, String>) {
        val file = directory.resolve(path)
        val original = file.readText()
        for ((before, after) in changes) {
            require(before in original) { "Missing fixture text: $before" }
            file.writeText(original.replaceFirst(before, after))
            assertFailsWith<IllegalArgumentException>("$path: $before -> $after") {
                validateBaseUiMenuPositioner(directory)
            }
        }
        file.writeText(original)
    }

    private fun withPositioner(test: (File) -> Unit) {
        val directory = createTempDirectory("base-ui-menu-positioner-").toFile()
        try {
            for ((path, source) in fixtures) {
                val file = directory.resolve(path)
                file.parentFile.mkdirs()
                file.writeText(source.trimIndent())
            }
            validateBaseUiMenuPositioner(directory)
            test(directory)
        } finally {
            directory.deleteRecursively()
        }
    }

    private companion object {
        const val INDEX = "menu/index.d.ts"
        const val PARTS = "menu/index.parts.d.ts"
        const val POSITIONER = "menu/positioner/MenuPositioner.d.ts"
        const val SHARED = "internals/useAnchorPositioning.d.ts"

        val fixtures = mapOf(
            INDEX to """
                export * as Menu from "./index.parts.js";
                export type * from "./positioner/MenuPositioner.js";
            """,
            PARTS to """export { MenuPositioner as Positioner } from "./positioner/MenuPositioner.js";""",
            POSITIONER to """
                import type { Align, Side, UseAnchorPositioningSharedParameters } from "../../internals/useAnchorPositioning.js";
                import type { BaseUIComponentProps } from "../../internals/types.js";
                export declare const MenuPositioner: React.ForwardRefExoticComponent<Omit<MenuPositionerProps, "ref"> & React.RefAttributes<HTMLDivElement>>;
                export interface MenuPositionerState {
                  open: boolean;
                  side: Side;
                  align: Align;
                  anchorHidden: boolean;
                  nested: boolean;
                  instant: string | undefined;
                }
                export interface MenuPositionerProps extends Omit<UseAnchorPositioningSharedParameters, 'side' | 'align'>, BaseUIComponentProps<'div', MenuPositionerState> {
                  /**
                   * @default 'center'
                   */
                  align?: UseAnchorPositioningSharedParameters['align'] | undefined;
                  /**
                   * @default 'bottom'
                   */
                  side?: UseAnchorPositioningSharedParameters['side'] | undefined;
                }
            """,
            SHARED to """
                export type Side = 'top' | 'bottom' | 'left' | 'right' | 'inline-end' | 'inline-start';
                export type Align = 'start' | 'center' | 'end';
                $BASE_UI_SHARED_POSITIONING_PARAMETERS
            """,
        )
    }
}
