package karakum.mui

import java.io.File
import kotlin.io.path.createTempDirectory
import kotlin.test.*

class BaseUiTooltipPositionerTest {
    @Test
    fun overridesOnlyTheRequestedSideAndKeepsTheResolvedStateReadOnly() = withPositioner(::checkConversion)

    @Test
    fun acceptsTheInstalledPinnedContractWhenAvailable() {
        val directory = listOf(File("build/js/node_modules/@base-ui/react"), File("../build/js/node_modules/@base-ui/react"))
            .firstOrNull { it.resolve("package.json").isFile } ?: return
        validateBaseUiTooltipPositioner(directory)
        checkConversion(directory)
    }

    @Test
    fun rejectsReboundExportsAndPositioningTypes() = withPositioner { directory ->
        drift(directory, INDEX, "export type *" to "export type { Other }")
        drift(directory, PARTS, "TooltipPositioner as Positioner" to "Other as Positioner")
        drift(directory, POSITIONER, "useAnchorPositioning.js" to "other.js")
        drift(directory, SHARED, "'inline-end'" to "'end'")
    }

    @Test
    fun rejectsChangesToTheOmissionAndBothSideProperties() = withPositioner { directory ->
        drift(
            directory, POSITIONER,
            "Omit<UseAnchorPositioningSharedParameters, 'side'>" to "UseAnchorPositioningSharedParameters",
            "'side'>" to "'side' | 'align'>",
            "side: Side;" to "side?: Side;",
            "side?: Side | undefined;" to "",
            "side?: Side | undefined;" to "side: Side | undefined;",
            "side?: Side | undefined;" to "side?: Align | undefined;",
        )
        drift(
            directory, SHARED,
            "side?: Side | undefined;" to "side: Side | undefined;",
            "side?: Side | undefined;" to "side?: Side | null | undefined;",
            // An identically named nested member cannot satisfy the shared parent.
            "side?: Side | undefined;" to "other?: { side?: Side | undefined; };",
        )
    }

    private fun checkConversion(directory: File) {
        val file = directory.resolve(POSITIONER)
        val aliases = buildBaseUiAliases(listOf(file))
        val knownTypes = mapOf("Side" to "Side")
        val body = convertDefinitions(
            definitionFile = file,
            typesOnly = true,
            keepEmptyBodyParents = true,
            collapseMemberValueObjects = true,
            nullableUndefined = true,
            knownTypes = knownTypes,
            jsPlainObject = { it == "TooltipPositionerState" },
            preprocess = { adaptBaseUiContent(it, aliases, knownTypes) },
        ).main
        assertContains(
            body.replace(Regex("""\s+"""), ""),
            "externalinterfaceTooltipPositionerProps:BaseUiDivProps,UseAnchorPositioningSharedParameters{",
        )
        val props = body.substringAfter("external interface TooltipPositionerProps").substringBefore('}')
        assertContains(props, "@default 'top'")
        assertEquals("override var side: Side?", props.substringAfterLast("*/").trim())

        val state = "@JsPlainObject\nexternal interface TooltipPositionerState {"
        assertContains(body, state)
        assertEquals(1, Regex("@JsPlainObject").findAll(body).count())
        val fields = body.substringAfter(state).substringBefore('}').lineSequence()
            .map(String::trim).filter { it.startsWith("val ") || it.startsWith("var ") || it.startsWith("override ") }
        assertEquals(
            listOf("val open: Boolean", "val side: Side", "val align: Align", "val anchorHidden: Boolean", "val instant: String?"),
            fields.toList(),
        )
        val helpers = baseUiStateHelpers("TooltipPositioner", body)
        val callbacks = mapOf(
            "className" to "(state: TooltipPositionerState) -> web.cssom.ClassName?",
            "style" to "(state: TooltipPositionerState) -> react.CSSProperties?",
            "render" to "(props: react.dom.html.HTMLAttributes<web.html.HTMLElement>, state: TooltipPositionerState) -> react.ReactElement<*>",
        )
        for ((property, signature) in callbacks)
            assertContains(helpers, "fun TooltipPositionerProps.$property(\nblock: $signature,")
    }

    private fun drift(directory: File, path: String, vararg changes: Pair<String, String>) {
        val file = directory.resolve(path)
        val original = file.readText()
        for ((before, after) in changes) {
            require(before in original) { "Missing fixture text: $before" }
            file.writeText(original.replaceFirst(before, after))
            assertFailsWith<IllegalArgumentException>("$path: $before -> $after") {
                validateBaseUiTooltipPositioner(directory)
            }
        }
        file.writeText(original)
    }

    private fun withPositioner(test: (File) -> Unit) {
        val directory = createTempDirectory("base-ui-tooltip-positioner-").toFile()
        try {
            for ((path, source) in fixtures) {
                val file = directory.resolve(path)
                file.parentFile.mkdirs()
                file.writeText(source.trimIndent())
            }
            validateBaseUiTooltipPositioner(directory)
            test(directory)
        } finally {
            directory.deleteRecursively()
        }
    }

    private companion object {
        const val INDEX = "tooltip/index.d.ts"
        const val PARTS = "tooltip/index.parts.d.ts"
        const val POSITIONER = "tooltip/positioner/TooltipPositioner.d.ts"
        const val SHARED = "internals/useAnchorPositioning.d.ts"

        // @base-ui/react 1.9.0 with unrelated declarations removed.
        val fixtures = mapOf(
            INDEX to """
                export * as Tooltip from "./index.parts.js";
                export type * from "./positioner/TooltipPositioner.js";
            """,
            PARTS to """export { TooltipPositioner as Positioner } from "./positioner/TooltipPositioner.js";""",
            POSITIONER to """
                import type { Side, Align, UseAnchorPositioningSharedParameters } from "../../internals/useAnchorPositioning.js";
                import type { BaseUIComponentProps } from "../../internals/types.js";
                export declare const TooltipPositioner: React.ForwardRefExoticComponent<Omit<TooltipPositionerProps, "ref"> & React.RefAttributes<HTMLDivElement>>;
                export interface TooltipPositionerState {
                  open: boolean;
                  side: Side;
                  align: Align;
                  anchorHidden: boolean;
                  instant: string | undefined;
                }
                export interface TooltipPositionerProps extends BaseUIComponentProps<'div', TooltipPositionerState>, Omit<UseAnchorPositioningSharedParameters, 'side'> {
                  /**
                   * @default 'top'
                   */
                  side?: Side | undefined;
                }
            """,
            SHARED to """
                export type Side = 'top' | 'bottom' | 'left' | 'right' | 'inline-end' | 'inline-start';
                export interface UseAnchorPositioningSharedParameters {
                  anchor?: Element | null | VirtualElement | React.RefObject<Element | null> | (() => Element | VirtualElement | null) | undefined;
                  positionMethod?: 'absolute' | 'fixed' | undefined;
                  side?: Side | undefined;
                  sideOffset?: number | OffsetFunction | undefined;
                  align?: Align | undefined;
                  alignOffset?: number | OffsetFunction | undefined;
                  collisionBoundary?: Boundary | undefined;
                  collisionPadding?: Padding | undefined;
                  sticky?: boolean | undefined;
                  arrowPadding?: number | undefined;
                  disableAnchorTracking?: boolean | undefined;
                  collisionAvoidance?: CollisionAvoidance | undefined;
                }
            """,
        )
    }
}
