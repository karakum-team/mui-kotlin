package karakum.mui

import java.io.File
import kotlin.io.path.createTempDirectory
import kotlin.test.*

class BaseUiPreviewCardTest {
    @Test
    fun keepsPayloadAndTheFullAnchorTriggerContract() = withPreviewCard { _, module ->
        val root = module.parts.single { it.alias == "Root" }.file
        val trigger = module.parts.single { it.alias == "Trigger" }.file
        val aliases = buildBaseUiAliases(listOf(root, trigger), listOf(module))
        fun convert(file: File) = convertDefinitions(
            definitionFile = file,
            typesOnly = true,
            keepEmptyBodyParents = true,
            knownTypes = BASE_UI_PREVIEW_CARD_KNOWN_TYPES,
            preprocess = { adaptBaseUiContent(it, aliases, BASE_UI_PREVIEW_CARD_KNOWN_TYPES) },
        ).main

        val rootBody = convert(root)
        assertContains(rootBody, "external interface PreviewCardRootProps<Payload>")
        assertContains(rootBody, "var handle: PreviewCardHandle<Payload>?")
        assertContains(rootBody, "var actionsRef: react.RefObject<PreviewCardRootActions>?")
        assertContains(rootBody, "react.PropsWithChildren")
        assertContains(rootBody, "var children: react.ReactNode?")
        val children = baseUiPopupChildrenHelper("PreviewCardRoot")
        assertContains(children, "fun <P> PreviewCardRootProps<P>.children(")
        assertContains(children, "block: PayloadChildRenderFunction<P>")
        assertContains(children, "children = unsafeCast(block)")
        assertContains(children, "Render this preview card")
        for (part in listOf("PreviewCardTrigger", "PreviewCardPopup", "PopoverTrigger", "ExampleRoot")) {
            assertEquals("", baseUiPopupChildrenHelper(part))
        }

        val triggerBody = convert(trigger)
        assertContains(
            triggerBody.replace(Regex("""\s+"""), " "),
            "external interface PreviewCardTriggerProps<Payload>: BaseUiAProps",
        )
        assertContains(triggerBody, "var handle: PreviewCardHandle<Payload>?")
        assertContains(triggerBody, "var payload: Payload?")
        assertContains(triggerBody, "var delay: Int?")
        assertContains(triggerBody, "var closeDelay: Int?")
        val helpers = baseUiStateHelpers("PreviewCardTrigger", triggerBody)
        for (name in listOf("className", "style", "render")) {
            assertContains(helpers, "fun <Payload> PreviewCardTriggerProps<Payload>.$name(")
        }
        assertContains(
            helpers,
            "block: (props: react.dom.html.HTMLAttributes<web.html.HTMLElement>, state: PreviewCardTriggerState) -> react.ReactElement<*>",
        )
    }

    @Test
    fun exposesAllTenPublicValuesAndStandalonePayloadTypes() = withPreviewCard { directory, module ->
        val types = baseUiPopupDeclarations(listOf(module), directory)
        assertEquals(listOf("PayloadChildRenderFunction", "PreviewCard.types"), types.map { it.first })
        assertContains(types.first().second, "@JsPlainObject\nexternal interface PayloadChildRenderParams<Payload>")
        assertContains(types.first().second, "val payload: Payload?")
        assertContains(types.first().second, "typealias PayloadChildRenderFunction<P> = (arg: PayloadChildRenderParams<P>) -> react.ReactNode?")
        assertEquals("typealias PreviewCardHandle<Payload> = PreviewCard.Handle<Payload>", types.last().second)
        assertTrue(runtimeDeclarations(types.joinToString("\n") { it.second }).isEmpty())

        val declared = module.parts.filter { it.alias !in setOf("Handle", "createHandle") }
            .map { "${it.declaredName}Props" }.toSet()
        val diagnostics = mutableListOf<String>()
        val namespace = assertNotNull(baseUiNamespaceObject(module, declared, diagnostics::add))
        assertTrue(diagnostics.isEmpty())
        assertFalse("Omitted" in namespace)
        assertFalse("previewcard" in namespace)
        assertContains(namespace, "val Root: react.FC<PreviewCardRootProps<*>>")
        assertContains(namespace, "val Trigger: react.FC<PreviewCardTriggerProps<*>>")
        assertContains(namespace, "class Handle<Payload>()")
        assertContains(namespace, "fun open(triggerId: String)")
        assertContains(namespace, "fun close()")
        assertContains(namespace, "val isOpen: Boolean")
        assertContains(namespace, "fun <Payload> createHandle(): PreviewCardHandle<Payload>")
        assertEquals(
            listOf("Arrow", "Backdrop", "Popup", "Portal", "Positioner", "Root", "Trigger", "Viewport", "Handle", "createHandle"),
            runtimeDeclarations(namespace).single().members,
        )
    }

    @Test
    fun rejectsPreviewCardExportDrift() = withPreviewCard { directory, module ->
        fun reject(module: BaseUiModule) {
            assertFailsWith<IllegalArgumentException> { baseUiPopupDeclarations(listOf(module), directory) }
        }
        reject(module.copy(namespace = "Tooltip"))
        for (part in module.parts.filter { it.alias in setOf("Root", "Trigger", "Handle", "createHandle") }) {
            val rest = module.parts - part
            reject(module.copy(parts = rest))
            reject(module.copy(parts = module.parts + part))
            reject(module.copy(parts = rest + part.copy(alias = "Other")))
            reject(module.copy(parts = rest + part.copy(declaredName = "Other")))
            reject(module.copy(parts = rest + part.copy(file = directory.resolve("Other.d.ts"))))
        }
    }

    @Test
    fun rejectsPreviewCardHandleRootAndAnchorSignatureDrift() = withPreviewCard { directory, module ->
        fun drift(alias: String, vararg changes: Pair<String, String>) {
            val file = module.parts.single { it.alias == alias }.file
            val original = file.readText()
            for ((before, after) in changes) {
                require(before in original)
                file.writeText(original.replace(before, after))
                assertFailsWith<IllegalArgumentException>(before) { baseUiPopupDeclarations(listOf(module), directory) }
            }
            file.writeText(original)
        }
        drift(
            "Handle",
            "constructor()" to "constructor(id: string)",
            "triggerId: string" to "triggerId: string | null",
            "close(): void;" to "",
            "get isOpen()" to "isOpen",
            "createPreviewCardHandle<Payload>()" to "createPreviewCardHandle()",
            "createPreviewCardHandle<Payload>(): PreviewCardHandle<Payload>" to "createPreviewCardHandle<Payload>(): PreviewCardHandle<any>",
        )
        drift(
            "Root",
            "PreviewCardRoot.Props<Payload>" to "PreviewCardRoot.Props<unknown>",
            "PreviewCardRootProps<Payload>;" to "PreviewCardRootProps<any>;",
            "handle?: PreviewCardHandle" to "handle?: TooltipHandle",
            " | PayloadChildRenderFunction<Payload>" to "",
        )
        drift(
            "Trigger",
            "PreviewCardTrigger.Props<Payload>" to "PreviewCardTriggerProps<Payload>",
            "PreviewCardTriggerProps<Payload>;" to "PreviewCardTriggerProps<any>;",
            "React.RefAttributes<HTMLElement>" to "React.RefAttributes<HTMLButtonElement>",
            "payload?: Payload" to "payload?: unknown",
            "handle?: PreviewCardHandle" to "handle?: TooltipHandle",
            "PreviewCardTriggerState, React.ComponentPropsWithRef<'a'>" to "PreviewCardTriggerState",
            "React.ComponentPropsWithRef<'a'>" to "React.ComponentPropsWithRef<'button'>",
            "BaseUIComponentProps<'a'" to "BaseUIComponentProps<'button'",
        )
    }

    private fun withPreviewCard(block: (File, BaseUiModule) -> Unit) {
        val directory = createTempDirectory("base-ui-preview-card-payload-test-").toFile()
        try {
            block(directory, directory.previewCardFixture())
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

/** Pinned Preview Card 1.9.0 uses an anchor render-props argument as well as a generic callable trigger. */
internal fun File.previewCardFixture(): BaseUiModule {
    fun source(path: String, content: String) {
        val file = resolve(path)
        file.parentFile.mkdirs()
        file.writeText(content.trimIndent())
    }
    source("preview-card/index.d.ts", """export * as PreviewCard from "./index.parts.js";""")
    source(
        "preview-card/index.parts.d.ts", """
        export { PreviewCardRoot as Root } from "./root/PreviewCardRoot.js";
        export { PreviewCardPortal as Portal } from "./portal/PreviewCardPortal.js";
        export { PreviewCardTrigger as Trigger } from "./trigger/PreviewCardTrigger.js";
        export { PreviewCardPositioner as Positioner } from "./positioner/PreviewCardPositioner.js";
        export { PreviewCardPopup as Popup } from "./popup/PreviewCardPopup.js";
        export { PreviewCardArrow as Arrow } from "./arrow/PreviewCardArrow.js";
        export { PreviewCardBackdrop as Backdrop } from "./backdrop/PreviewCardBackdrop.js";
        export { PreviewCardViewport as Viewport } from "./viewport/PreviewCardViewport.js";
        export { createPreviewCardHandle as createHandle, PreviewCardHandle as Handle } from "./store/PreviewCardHandle.js";
    """
    )
    source(
        "preview-card/store/PreviewCardHandle.d.ts", """
        import type { PreviewCardStore, PreviewCardHandleStore } from "./PreviewCardStore.js";
        import { BasePopupHandle } from "../../utils/popups/popupHandle.js";
        export declare class PreviewCardHandle<Payload> extends BasePopupHandle<PreviewCardHandleStore<Payload>, PreviewCardStore<Payload>> {
          constructor();
          open(triggerId: string): void;
          close(): void;
          get isOpen(): boolean;
        }
        export declare function createPreviewCardHandle<Payload>(): PreviewCardHandle<Payload>;
    """
    )
    source("utils/popups/index.d.ts", """export * from "./popupStoreUtils.js";""")
    source(
        "utils/popups/popupStoreUtils.d.ts", """
        export type PayloadChildRenderFunction<Payload> = (arg: {
          payload: Payload | undefined;
        }) => React.ReactNode;
    """
    )
    source(
        "preview-card/root/PreviewCardRoot.d.ts", """
        import type { PreviewCardHandle } from "../store/PreviewCardHandle.js";
        import type { PayloadChildRenderFunction } from "../../utils/popups/index.js";
        export declare const PreviewCardRoot: <Payload>(props: PreviewCardRoot.Props<Payload>) => React.JSX.Element;
        export interface PreviewCardRootProps<Payload = unknown> {
          actionsRef?: React.RefObject<PreviewCardRoot.Actions | null> | undefined;
          handle?: PreviewCardHandle<Payload> | undefined;
          children?: React.ReactNode | PayloadChildRenderFunction<Payload>;
        }
        export interface PreviewCardRootActions {
          unmount: () => void;
          close: () => void;
        }
        export declare namespace PreviewCardRoot {
          type Props<Payload = unknown> = PreviewCardRootProps<Payload>;
          type Actions = PreviewCardRootActions;
        }
    """
    )
    source(
        "preview-card/trigger/PreviewCardTrigger.d.ts", """
        import type { PreviewCardHandle } from "../store/PreviewCardHandle.js";
        export declare const PreviewCardTrigger: PreviewCardTrigger;
        export interface PreviewCardTrigger {
          <Payload>(componentProps: PreviewCardTrigger.Props<Payload> & React.RefAttributes<HTMLElement>): React.JSX.Element;
        }
        export interface PreviewCardTriggerState {
          open: boolean;
        }
        export interface PreviewCardTriggerProps<Payload = unknown> extends BaseUIComponentProps<'a', PreviewCardTriggerState, React.ComponentPropsWithRef<'a'>> {
          handle?: PreviewCardHandle<Payload> | undefined;
          payload?: Payload | undefined;
          delay?: number | undefined;
          closeDelay?: number | undefined;
        }
        export declare namespace PreviewCardTrigger {
          type State = PreviewCardTriggerState;
          type Props<Payload = unknown> = PreviewCardTriggerProps<Payload>;
        }
    """
    )
    for (part in listOf("Arrow", "Backdrop", "Popup", "Portal", "Positioner", "Viewport")) {
        source(
            "preview-card/${part.lowercase()}/PreviewCard$part.d.ts",
            "export interface PreviewCard${part}Props {}",
        )
    }
    return baseUiModules(this, setOf("preview-card")).single()
}
