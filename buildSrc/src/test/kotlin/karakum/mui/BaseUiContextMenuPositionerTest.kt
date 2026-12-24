package karakum.mui

import java.io.File
import kotlin.io.path.createTempDirectory
import kotlin.test.*

class BaseUiContextMenuPositionerTest {
    @Test
    fun preservesAllSevenOverridesAndInheritedState() = withPositioner(::checkConversion)

    @Test
    fun acceptsTheInstalledContractWhenAvailable() {
        val directory = listOf(File("build/js/node_modules/@base-ui/react"), File("../build/js/node_modules/@base-ui/react"))
            .firstOrNull { it.resolve("package.json").isFile } ?: return
        validateBaseUiContextMenuPositioner(directory)
        checkConversion(directory)
    }

    @Test
    fun rejectsReboundExportsAndIncompatibleParents() = withPositioner { directory ->
        drift(directory, INDEX, "export type *" to "export type { Other }")
        drift(directory, PARTS, "ContextMenuPositioner as Positioner" to "Other as Positioner")
        drift(
            directory, POSITIONER,
            "menu/positioner/MenuPositioner.js" to "menu/positioner/Other.js",
            "extends MenuPositionerState {}" to "extends MenuPositionerState { active: boolean; }",
            "keyof BaseUIComponentProps" to "keyof OtherProps",
            " | 'positionMethod'" to "",
            " | 'arrowPadding'" to "",
            "React.RefAttributes<HTMLDivElement>" to "React.RefAttributes<HTMLSpanElement>",
        )
        drift(directory, MENU, "['side']" to "['align']")
        drift(directory, SHARED, "arrowPadding?: number" to "arrowPadding?: string")
    }

    @Test
    fun rejectsChangesToEveryIndexedKeyAndItsOptionality() = withPositioner { directory ->
        for (name in listOf("anchor", "positionMethod", "side", "sideOffset", "align", "alignOffset", "arrowPadding")) {
            drift(directory, POSITIONER, "['$name']" to "['other']", "$name?:" to "$name:")
        }
    }

    private fun checkConversion(directory: File) {
        val file = directory.resolve(POSITIONER)
        val aliases = buildBaseUiAliases(listOf(file))
        val knownTypes = BASE_UI_CONTEXT_MENU_POSITIONER_INDEXED_TYPES
        val body = convertDefinitions(
            definitionFile = file,
            typesOnly = true,
            keepEmptyBodyParents = true,
            collapseMemberValueObjects = true,
            nullableUndefined = true,
            knownTypes = knownTypes,
            preprocess = { adaptBaseUiContent(adaptBaseUiContextMenuPositioner(it), aliases, knownTypes) },
        ).main
        val compact = body.replace(Regex("""\s+"""), "")
        assertContains(compact, "externalinterfaceContextMenuPositionerProps:MenuPositionerProps{")
        assertContains(compact, "externalinterfaceContextMenuPositionerState:MenuPositionerState")
        assertContains(body, "Deprecated: This prop has no effect on Context Menu.")
        assertContains(body, "@default 'start'")
        assertFalse("@Deprecated" in body || "@JsPlainObject" in body || "@ignore" in body)
        assertEquals(
            listOf(
                "override var anchor: Any?",
                "override var positionMethod: UseAnchorPositioningPositionMethod?",
                "override var side: Side?",
                "override var sideOffset: Any?",
                "override var align: Align?",
                "override var alignOffset: Any?",
                "override var arrowPadding: Number?",
            ),
            body.lineSequence().map { it.substringBefore("/*").trim() }.filter { "var " in it }.toList(),
        )
        assertTrue(baseUiStateHelpers("ContextMenuPositioner", body).isEmpty())
    }

    private fun drift(directory: File, path: String, vararg changes: Pair<String, String>) {
        val file = directory.resolve(path)
        val original = file.readText()
        for ((before, after) in changes) {
            require(before in original) { "Missing fixture text: $before" }
            file.writeText(original.replaceFirst(before, after))
            assertFailsWith<IllegalArgumentException>("$path: $before -> $after") {
                validateBaseUiContextMenuPositioner(directory)
            }
        }
        file.writeText(original)
    }

    private fun withPositioner(test: (File) -> Unit) {
        val directory = createTempDirectory("base-ui-context-menu-positioner-").toFile()
        try {
            for ((path, source) in fixtures) {
                val file = directory.resolve(path)
                file.parentFile.mkdirs()
                file.writeText(source.trimIndent())
            }
            validateBaseUiContextMenuPositioner(directory)
            test(directory)
        } finally {
            directory.deleteRecursively()
        }
    }

    private companion object {
        const val INDEX = "context-menu/index.d.ts"
        const val PARTS = "context-menu/index.parts.d.ts"
        const val POSITIONER = "context-menu/positioner/ContextMenuPositioner.d.ts"
        const val MENU = "menu/positioner/MenuPositioner.d.ts"
        const val SHARED = "internals/useAnchorPositioning.d.ts"

        val fixtures = mapOf(
            INDEX to """
                export * as ContextMenu from "./index.parts.js";
                export type * from "./positioner/ContextMenuPositioner.js";
            """,
            PARTS to """export { ContextMenuPositioner as Positioner } from "./positioner/ContextMenuPositioner.js";""",
            POSITIONER to """
                import type { MenuPositionerProps, MenuPositionerState } from "../../menu/positioner/MenuPositioner.js";
                import type { BaseUIComponentProps } from "../../internals/types.js";
                export interface ContextMenuPositionerState extends MenuPositionerState {}
                export declare const ContextMenuPositioner: React.ForwardRefExoticComponent<ContextMenuPositionerProps & React.RefAttributes<HTMLDivElement>>;
                export interface ContextMenuPositionerProps extends Omit<MenuPositionerProps, keyof BaseUIComponentProps<'div', ContextMenuPositionerState> | 'anchor' | 'positionMethod' | 'side' | 'sideOffset' | 'align' | 'alignOffset' | 'arrowPadding'>, BaseUIComponentProps<'div', ContextMenuPositionerState> {
                  anchor?: MenuPositionerProps['anchor'] | undefined;
                  /**
                   * @ignore
                   * @deprecated This prop has no effect on Context Menu.
                   */
                  positionMethod?: MenuPositionerProps['positionMethod'] | undefined;
                  side?: MenuPositionerProps['side'] | undefined;
                  sideOffset?: MenuPositionerProps['sideOffset'] | undefined;
                  /**
                   * @default 'start'
                   */
                  align?: MenuPositionerProps['align'] | undefined;
                  alignOffset?: MenuPositionerProps['alignOffset'] | undefined;
                  arrowPadding?: MenuPositionerProps['arrowPadding'] | undefined;
                }
            """,
            "menu/index.d.ts" to """
                export * as Menu from "./index.parts.js";
                export type * from "./positioner/MenuPositioner.js";
            """,
            "menu/index.parts.d.ts" to """export { MenuPositioner as Positioner } from "./positioner/MenuPositioner.js";""",
            MENU to """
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
                  align?: UseAnchorPositioningSharedParameters['align'] | undefined;
                  side?: UseAnchorPositioningSharedParameters['side'] | undefined;
                }
            """,
            SHARED to """
                $BASE_UI_POSITIONER_SIDE_UNION
                export type Align = 'start' | 'center' | 'end';
                $BASE_UI_SHARED_POSITIONING_PARAMETERS
            """,
        )
    }
}
