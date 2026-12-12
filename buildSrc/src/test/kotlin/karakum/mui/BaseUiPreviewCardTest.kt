package karakum.mui

import kotlin.io.path.createTempDirectory
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class BaseUiPreviewCardTest {
    @Test
    fun keepsPayloadOnPreviewCardRootAndTriggerProps() {
        val directory = createTempDirectory("base-ui-preview-card-payload-test-").toFile()
        try {
            val root = directory.resolve("PreviewCardRoot.d.ts").apply {
                writeText(
                    """
                    export interface PreviewCardRootProps<Payload = unknown> {
                      handle?: PreviewCardHandle<Payload> | undefined;
                    }
                    """.trimIndent()
                )
            }
            val trigger = directory.resolve("PreviewCardTrigger.d.ts").apply {
                writeText(
                    """
                    export interface PreviewCardTriggerProps<Payload = unknown> extends BaseUIComponentProps<'a', PreviewCardTriggerState> {
                      payload?: Payload | undefined;
                    }
                    export interface PreviewCardTriggerState {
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
                knownTypes = BASE_UI_PREVIEW_CARD_KNOWN_TYPES,
                preprocess = { adaptBaseUiContent(it, aliases, BASE_UI_PREVIEW_CARD_KNOWN_TYPES) },
            ).main

            val rootBody = convert(root)
            assertContains(rootBody, "external interface PreviewCardRootProps<Payload>")
            assertContains(rootBody, "var handle: Any? /* PreviewCardHandle<Payload> */")

            val triggerBody = convert(trigger)
            assertContains(
                triggerBody.replace(Regex("""\s+"""), " "),
                "external interface PreviewCardTriggerProps<Payload>: BaseUiAProps",
            )
            assertContains(triggerBody, "var payload: Payload?")
            assertContains(
                baseUiStateHelpers("PreviewCardTrigger", triggerBody),
                "fun <Payload> PreviewCardTriggerProps<Payload>.className(",
            )
        } finally {
            directory.deleteRecursively()
        }
    }

    @Test
    fun keepsPreviewCardActionsRefTyped() {
        assertEquals(
            "react.RefObject<PreviewCardRootActions>",
            kotlinType(
                "React.RefObject<PreviewCardRootActions | null>",
                knownTypes = BASE_UI_PREVIEW_CARD_KNOWN_TYPES,
            ),
        )
    }

    @Test
    fun resolvesPreviewCardChangeReasonsFromUpstreamConstants() {
        val reasons = """
            export declare const triggerHover: 'trigger-hover';
            export declare const triggerFocus: 'trigger-focus';
            export declare const triggerPress: 'trigger-press';
            export declare const outsidePress: 'outside-press';
            export declare const escapeKey: 'escape-key';
            export declare const imperativeAction: 'imperative-action';
            export declare const none: 'none';
        """.trimIndent()
        val source = """
            export type PreviewCardRootChangeEventReason = typeof REASONS.triggerHover | typeof REASONS.triggerFocus | typeof REASONS.triggerPress | typeof REASONS.outsidePress | typeof REASONS.escapeKey | typeof REASONS.imperativeAction | typeof REASONS.none;
        """.trimIndent()

        assertContains(
            resolveBaseUiPreviewCardReasons(source, reasons),
            "PreviewCardRootChangeEventReason = 'trigger-hover' | 'trigger-focus' | 'trigger-press' | 'outside-press' | 'escape-key' | 'imperative-action' | 'none'",
        )
        val unrelated = "export type UnrelatedReason = string;"
        assertEquals(unrelated, resolveBaseUiPreviewCardReasons(unrelated, reasons))
    }

    @Test
    fun adaptsPreviewCardChangeEventDetailsToTheTypedBase() {
        val source = """
            export interface PreviewCardRootChangeEventDetails extends BaseUIChangeEventDetails {
              preventUnmountOnClose: () => void;
            }
        """.trimIndent()

        assertContains(
            adaptBaseUiPreviewCardChangeEventDetails(source),
            "PreviewCardRootChangeEventDetails extends PreviewCardRootChangeEventBase",
        )
        assertContains(
            adaptBaseUiPreviewCardChangeEventDetails(source),
            "preventUnmountOnClose: () => void;",
        )
        assertFailsWith<IllegalArgumentException> {
            adaptBaseUiPreviewCardChangeEventDetails("export interface PreviewCardRootChangeEventDetails {}")
        }
    }
}
