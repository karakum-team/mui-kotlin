package karakum.mui

import java.io.File
import kotlin.io.path.createTempDirectory
import kotlin.test.*

class BaseUiPopoverTest {
    @Test
    fun preservesPayloadChildrenActionsAndNativeButtonProps() = withPopover { _, module ->
        val root = module.parts.single { it.alias == "Root" }.file
        val trigger = module.parts.single { it.alias == "Trigger" }.file
        val aliases = buildBaseUiAliases(listOf(root, trigger), listOf(module))
        fun convert(file: File) = convertDefinitions(
            definitionFile = file,
            typesOnly = true,
            keepEmptyBodyParents = true,
            knownTypes = BASE_UI_POPOVER_KNOWN_TYPES + baseUiPopupKnownTypes("Popover"),
            preprocess = {
                val content = if (file == trigger) adaptBaseUiPopoverTrigger(it) else it
                adaptBaseUiContent(content, aliases, BASE_UI_POPOVER_KNOWN_TYPES)
            },
        ).main

        val rootBody = convert(root)
        assertContains(rootBody, "external interface PopoverRootProps<Payload>")
        assertContains(rootBody, "var handle: PopoverHandle<Payload>?")
        assertContains(rootBody, "var actionsRef: react.RefObject<PopoverRootActions>?")
        assertContains(rootBody, "react.PropsWithChildren")
        assertContains(rootBody, "var children: react.ReactNode?")
        val children = baseUiPopupChildrenHelper("PopoverRoot")
        assertContains(children, "fun <P> PopoverRootProps<P>.children(")
        assertContains(children, "block: PayloadChildRenderFunction<P>")
        assertContains(children, "children = unsafeCast(block)")
        for (part in listOf("PopoverTrigger", "PopoverPopup", "DialogRoot", "AlertDialogRoot")) {
            assertEquals("", baseUiPopupChildrenHelper(part))
        }

        val triggerBody = convert(trigger)
        assertContains(
            triggerBody.replace(Regex("""\s+"""), " "),
            "external interface PopoverTriggerProps<Payload>: NativeButtonProps, BaseUiButtonProps",
        )
        assertContains(triggerBody, "var handle: PopoverHandle<Payload>?")
        assertContains(triggerBody, "var payload: Payload?")
        assertContains(triggerBody, "var nativeButton: Boolean?")
        assertContains(triggerBody, "var openOnHover: Boolean?")
        assertContains(triggerBody, "var delay: Int?")
        assertContains(triggerBody, "var closeDelay: Int?")
        assertContains(triggerBody, "disabled: Boolean")
        val helpers = baseUiStateHelpers("PopoverTrigger", triggerBody)
        for (name in listOf("className", "style", "render")) {
            assertContains(helpers, "fun <Payload> PopoverTriggerProps<Payload>.$name(")
        }
        assertContains(
            helpers,
            "block: (props: react.dom.html.HTMLAttributes<web.html.HTMLElement>, state: PopoverTriggerState) -> react.ReactElement<*>",
        )
    }

    @Test
    fun exposesAllThirteenPublicValuesAndStandalonePayloadTypes() = withPopover { directory, module ->
        val types = baseUiPopupDeclarations(listOf(module), directory)
        assertEquals(listOf("PayloadChildRenderFunction", "Popover.types"), types.map { it.first })
        assertContains(types.first().second, "@JsPlainObject\nexternal interface PayloadChildRenderParams<Payload>")
        assertContains(types.first().second, "val payload: Payload?")
        assertContains(types.first().second, "typealias PayloadChildRenderFunction<P> = (arg: PayloadChildRenderParams<P>) -> react.ReactNode?")
        assertEquals("typealias PopoverHandle<Payload> = Popover.Handle<Payload>", types.last().second)
        assertTrue(runtimeDeclarations(types.joinToString("\n") { it.second }).isEmpty())

        val declared = module.parts.filter { it.alias !in setOf("Handle", "createHandle") }
            .map { "${it.declaredName}Props" }.toSet()
        val diagnostics = mutableListOf<String>()
        val namespace = assertNotNull(baseUiNamespaceObject(module, declared, diagnostics::add))
        assertTrue(diagnostics.isEmpty())
        assertFalse("Omitted" in namespace)
        assertContains(namespace, "val Root: react.FC<PopoverRootProps<*>>")
        assertContains(namespace, "val Trigger: react.FC<PopoverTriggerProps<*>>")
        assertContains(namespace, "class Handle<Payload>()")
        assertContains(namespace, "fun open(triggerId: String)")
        assertContains(namespace, "fun close()")
        assertContains(namespace, "val isOpen: Boolean")
        assertContains(namespace, "fun <Payload> createHandle(): PopoverHandle<Payload>")
        assertEquals(
            listOf("Arrow", "Backdrop", "Close", "Description", "Popup", "Portal", "Positioner", "Root", "Title", "Trigger", "Viewport", "Handle", "createHandle"),
            runtimeDeclarations(namespace).single().members,
        )
    }

    @Test
    fun rejectsPopoverExportDrift() = withPopover { directory, module ->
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
    fun rejectsPopoverHandleRootAndTriggerSignatureDrift() = withPopover { directory, module ->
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
            "createPopoverHandle<Payload>()" to "createPopoverHandle()",
            "createPopoverHandle<Payload>(): PopoverHandle<Payload>" to "createPopoverHandle<Payload>(): PopoverHandle<any>",
        )
        drift(
            "Root",
            "PopoverRoot<Payload = unknown>" to "PopoverRoot<Payload>",
            "PopoverRoot.Props<Payload>" to "PopoverRoot.Props<unknown>",
            "PopoverRootProps<Payload>;" to "PopoverRootProps<any>;",
            "handle?: PopoverHandle<Payload>" to "handle?: PopoverHandle<string>",
            " | PayloadChildRenderFunction<Payload>" to "",
        )
        drift(
            "Trigger",
            "componentProps: PopoverTriggerProps<Payload>" to "componentProps: PopoverTrigger.Props<Payload>",
            "PopoverTriggerProps<Payload>;" to "PopoverTriggerProps<any>;",
            "React.RefAttributes<HTMLElement>" to "React.RefAttributes<HTMLAnchorElement>",
            "payload?: Payload" to "payload?: unknown",
            "handle?: PopoverHandle" to "handle?: TooltipHandle",
            "NativeButtonProps & " to "",
            "BaseUIComponentProps<'button'" to "BaseUIComponentProps<'a'",
        )
    }

    @Test
    fun keepsPayloadMappingsOutOfTheSharedPopoverMap() {
        for (type in baseUiPopupKnownTypes("Popover").keys) {
            assertFalse(type in BASE_UI_POPOVER_KNOWN_TYPES, type)
        }
    }

    @Test
    fun keepsPopoverActionsRefTyped() {
        assertEquals(
            "react.RefObject<PopoverRootActions>",
            kotlinType("React.RefObject<PopoverRootActions | null>", knownTypes = BASE_UI_POPOVER_KNOWN_TYPES),
        )
    }

    @Test
    fun adaptsTriggerPropsIntersectionWithoutDroppingMembers() = withPopover { _, module ->
        val source = module.parts.single { it.alias == "Trigger" }.file.readText()
        val adapted = adaptBaseUiPopoverTrigger(source)

        assertContains(adapted, "export interface PopoverTriggerProps<Payload = unknown> extends NativeButtonProps, BaseUIComponentProps<'button', PopoverTriggerState> {")
        assertContains(adapted, "handle?: PopoverHandle<Payload> | undefined;")
        assertContains(adapted, "payload?: Payload | undefined;")
        assertContains(adapted, "closeDelay?: number | undefined;")
        assertFalse(adapted.contains("export type PopoverTriggerProps"))
        for (changed in listOf(
            source.replace("NativeButtonProps & ", ""),
            source.replace("closeDelay?: number | undefined;", ""),
            source.replace("nativeButton?: boolean | undefined;", "nativeButton?: boolean | undefined;\n  other?: boolean;"),
        )) {
            assertFailsWith<IllegalArgumentException> { adaptBaseUiPopoverTrigger(changed) }
        }
    }

    @Test
    fun rejectsAnUnexpectedTriggerPropsShape() {
        assertFailsWith<IllegalArgumentException> {
            adaptBaseUiPopoverTrigger("export type PopoverTriggerProps = { openOnHover?: boolean; };")
        }
    }

    @Test
    fun resolvesPopoverEventReasonsAndUsesTheNarrowBase() {
        val reasons = """
            export declare const triggerHover: 'trigger-hover';
            export declare const triggerPress: 'trigger-press';
            export declare const escapeKey: 'escape-key';
            export declare const imperativeAction: 'imperative-action';
        """.trimIndent()
        val source = """
            export type PopoverRootChangeEventReason = typeof REASONS.triggerHover | typeof REASONS.triggerPress | typeof REASONS.escapeKey | typeof REASONS.imperativeAction;
        """.trimIndent()

        assertContains(
            resolveBaseUiPopoverReasons(source, reasons),
            "PopoverRootChangeEventReason = 'trigger-hover' | 'trigger-press' | 'escape-key' | 'imperative-action'",
        )
        assertContains(
            adaptBaseUiPopoverChangeEventDetails(
                "export interface PopoverRootChangeEventDetails extends BaseUIChangeEventDetails {",
            ),
            "extends PopoverRootChangeEventBase",
        )
    }

    private fun withPopover(block: (File, BaseUiModule) -> Unit) {
        val directory = createTempDirectory("base-ui-popover-payload-test-").toFile()
        try {
            block(directory, directory.popoverFixture())
        } finally {
            directory.deleteRecursively()
        }
    }
}

/** Pinned Popover 1.9.0 combines a generic root function with a flat callable trigger and props intersection. */
internal fun File.popoverFixture(): BaseUiModule {
    fun source(path: String, content: String) {
        val file = resolve(path)
        file.parentFile.mkdirs()
        file.writeText(content.trimIndent())
    }
    source("popover/index.d.ts", """export * as Popover from "./index.parts.js";""")
    source(
        "popover/index.parts.d.ts", """
        export { PopoverRoot as Root } from "./root/PopoverRoot.js";
        export { PopoverTrigger as Trigger } from "./trigger/PopoverTrigger.js";
        export { PopoverPortal as Portal } from "./portal/PopoverPortal.js";
        export { PopoverPositioner as Positioner } from "./positioner/PopoverPositioner.js";
        export { PopoverPopup as Popup } from "./popup/PopoverPopup.js";
        export { PopoverArrow as Arrow } from "./arrow/PopoverArrow.js";
        export { PopoverBackdrop as Backdrop } from "./backdrop/PopoverBackdrop.js";
        export { PopoverTitle as Title } from "./title/PopoverTitle.js";
        export { PopoverDescription as Description } from "./description/PopoverDescription.js";
        export { PopoverClose as Close } from "./close/PopoverClose.js";
        export { PopoverViewport as Viewport } from "./viewport/PopoverViewport.js";
        export { createPopoverHandle as createHandle, PopoverHandle as Handle } from "./store/PopoverHandle.js";
    """
    )
    source(
        "popover/store/PopoverHandle.d.ts", """
        import type { PopoverStore, PopoverHandleStore } from "./PopoverStore.js";
        import { BasePopupHandle } from "../../utils/popups/popupHandle.js";
        export declare class PopoverHandle<Payload> extends BasePopupHandle<PopoverHandleStore<Payload>, PopoverStore<Payload>> {
          constructor();
          open(triggerId: string): void;
          close(): void;
          get isOpen(): boolean;
        }
        export declare function createPopoverHandle<Payload>(): PopoverHandle<Payload>;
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
        "popover/root/PopoverRoot.d.ts", """
        import type { PopoverHandle } from "../store/PopoverHandle.js";
        import type { PayloadChildRenderFunction } from "../../utils/popups/index.js";
        export declare function PopoverRoot<Payload = unknown>(props: PopoverRoot.Props<Payload>): React.JSX.Element;
        export interface PopoverRootProps<Payload = unknown> {
          actionsRef?: React.RefObject<PopoverRoot.Actions | null> | undefined;
          handle?: PopoverHandle<Payload> | undefined;
          children?: React.ReactNode | PayloadChildRenderFunction<Payload>;
        }
        export interface PopoverRootActions {
          unmount: () => void;
          close: () => void;
        }
        export declare namespace PopoverRoot {
          type Props<Payload = unknown> = PopoverRootProps<Payload>;
          type Actions = PopoverRootActions;
        }
    """
    )
    source(
        "popover/trigger/PopoverTrigger.d.ts", """
        import type { PopoverHandle } from "../store/PopoverHandle.js";
        export declare const PopoverTrigger: PopoverTrigger;
        export interface PopoverTrigger {
          <Payload>(componentProps: PopoverTriggerProps<Payload> & React.RefAttributes<HTMLElement>): React.JSX.Element;
        }
        export interface PopoverTriggerState {
          disabled: boolean;
          open: boolean;
        }
        export type PopoverTriggerProps<Payload = unknown> = NativeButtonProps & BaseUIComponentProps<'button', PopoverTriggerState> & {
          nativeButton?: boolean | undefined;
          handle?: PopoverHandle<Payload> | undefined;
          payload?: Payload | undefined;
          id?: string | undefined;
          openOnHover?: boolean | undefined;
          delay?: number | undefined;
          closeDelay?: number | undefined;
        };
        export declare namespace PopoverTrigger {
          type State = PopoverTriggerState;
          type Props<Payload = unknown> = PopoverTriggerProps<Payload>;
        }
    """
    )
    for (part in listOf("Arrow", "Backdrop", "Close", "Description", "Popup", "Portal", "Positioner", "Title", "Viewport")) {
        source(
            "popover/${part.lowercase()}/Popover$part.d.ts",
            "export interface Popover${part}Props {}",
        )
    }
    return baseUiModules(this, setOf("popover")).single()
}
