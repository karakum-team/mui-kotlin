package karakum.mui

import kotlin.io.path.createTempDirectory
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals

class BaseUiTooltipTest {
    @Test
    fun keepsPayloadOnTooltipRootAndTriggerProps() {
        val directory = createTempDirectory("base-ui-tooltip-payload-test-").toFile()
        try {
            val root = directory.resolve("TooltipRoot.d.ts").apply {
                writeText(
                    """
                    export interface TooltipRootProps<Payload = unknown> {
                      handle?: TooltipHandle<Payload> | undefined;
                    }
                    """.trimIndent()
                )
            }
            val trigger = directory.resolve("TooltipTrigger.d.ts").apply {
                writeText(
                    """
                    export interface TooltipTriggerProps<Payload = unknown> extends BaseUIComponentProps<'button', TooltipTriggerState> {
                      payload?: Payload | undefined;
                    }
                    export interface TooltipTriggerState {
                      open: boolean;
                    }
                    """.trimIndent()
                )
            }
            val aliases = buildBaseUiAliases(listOf(root, trigger))
            fun convert(file: java.io.File) = convertDefinitions(
                definitionFile = file,
                typesOnly = true,
                keepEmptyBodyParents = true,
                knownTypes = BASE_UI_TOOLTIP_KNOWN_TYPES,
                preprocess = { adaptBaseUiContent(it, aliases, BASE_UI_TOOLTIP_KNOWN_TYPES) },
            ).main

            val rootBody = convert(root)
            assertContains(rootBody, "external interface TooltipRootProps<Payload>")
            assertContains(rootBody, "var handle: Any? /* TooltipHandle<Payload> */")

            val triggerBody = convert(trigger)
            assertContains(
                triggerBody.replace(Regex("""\s+"""), " "),
                "external interface TooltipTriggerProps<Payload>: BaseUiButtonProps",
            )
            assertContains(triggerBody, "var payload: Payload?")
            assertContains(
                baseUiStateHelpers("TooltipTrigger", triggerBody),
                "fun <Payload> TooltipTriggerProps<Payload>.className(",
            )
        } finally {
            directory.deleteRecursively()
        }
    }

    @Test
    fun keepsTooltipActionsRefTyped() {
        assertEquals(
            "react.RefObject<TooltipRootActions>",
            kotlinType("React.RefObject<TooltipRootActions | null>", knownTypes = BASE_UI_TOOLTIP_KNOWN_TYPES),
        )
    }

    @Test
    fun usesASealedTypeForTrackCursorAxis() {
        assertEquals(
            "TooltipTrackCursorAxis",
            kotlinType("'none' | 'x' | 'y' | 'both' | undefined", knownTypes = BASE_UI_TOOLTIP_KNOWN_TYPES),
        )
        assertContains(BASE_UI_TOOLTIP_TRACK_CURSOR_AXIS, "sealed /* union */")
        for (value in listOf("none", "x", "y", "both")) {
            assertContains(BASE_UI_TOOLTIP_TRACK_CURSOR_AXIS, "@JsValue(\"$value\")")
        }
    }

    @Test
    fun resolvesTooltipEventReasonsFromSharedConstants() {
        val reasons = """
            export declare const triggerHover: 'trigger-hover';
            export declare const triggerFocus: 'trigger-focus';
            export declare const triggerPress: 'trigger-press';
            export declare const outsidePress: 'outside-press';
            export declare const escapeKey: 'escape-key';
            export declare const disabled: 'disabled';
            export declare const imperativeAction: 'imperative-action';
            export declare const none: 'none';
        """.trimIndent()
        val source = """
            export type TooltipRootChangeEventReason = typeof REASONS.triggerHover | typeof REASONS.triggerFocus | typeof REASONS.triggerPress | typeof REASONS.outsidePress | typeof REASONS.escapeKey | typeof REASONS.disabled | typeof REASONS.imperativeAction | typeof REASONS.none;
        """.trimIndent()

        assertContains(
            resolveBaseUiTooltipReasons(source, reasons),
            "TooltipRootChangeEventReason = 'trigger-hover' | 'trigger-focus' | 'trigger-press' | 'outside-press' | 'escape-key' | 'disabled' | 'imperative-action' | 'none'",
        )
    }

    @Test
    fun narrowsTooltipChangeDetailsToItsReasonSpecificBase() {
        val source = "export interface TooltipRootChangeEventDetails extends BaseUIChangeEventDetails<TooltipRoot.ChangeEventReason> {"

        assertContains(
            adaptBaseUiTooltipChangeEventDetails(source),
            "TooltipRootChangeEventDetails extends TooltipRootChangeEventBase {",
        )
    }
}
