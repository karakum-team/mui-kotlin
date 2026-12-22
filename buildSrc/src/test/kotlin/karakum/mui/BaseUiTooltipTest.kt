package karakum.mui

import java.io.File
import kotlin.io.path.createTempDirectory
import kotlin.test.*

class BaseUiTooltipTest {
    @Test
    fun keepsPayloadOnTooltipRootAndTriggerProps() = withTooltip { _, module ->
        val root = module.parts.single { it.alias == "Root" }.file
        val trigger = module.parts.single { it.alias == "Trigger" }.file
        val aliases = buildBaseUiAliases(listOf(root, trigger))
        fun convert(file: File) = convertDefinitions(
            definitionFile = file,
            typesOnly = true,
            keepEmptyBodyParents = true,
            knownTypes = BASE_UI_TOOLTIP_KNOWN_TYPES,
            preprocess = { adaptBaseUiContent(it, aliases, BASE_UI_TOOLTIP_KNOWN_TYPES) },
        ).main

        val rootBody = convert(root)
        assertContains(rootBody, "external interface TooltipRootProps<Payload>")
        assertContains(rootBody, "var handle: TooltipHandle<Payload>?")
        assertContains(rootBody, "react.PropsWithChildren")
        assertContains(rootBody, "var children: react.ReactNode?")
        assertContains(baseUiPopupChildrenHelper("TooltipRoot"), "fun <P> TooltipRootProps<P>.children(")
        assertEquals("", baseUiPopupChildrenHelper("TooltipTrigger"))

        val triggerBody = convert(trigger)
        assertContains(
            triggerBody.replace(Regex("""\s+"""), " "),
            "external interface TooltipTriggerProps<Payload>: BaseUiButtonProps",
        )
        assertContains(triggerBody, "var handle: TooltipHandle<Payload>?")
        assertContains(triggerBody, "var payload: Payload?")
        assertContains(
            baseUiStateHelpers("TooltipTrigger", triggerBody),
            "fun <Payload> TooltipTriggerProps<Payload>.className(",
        )
    }

    @Test
    fun exposesBothExportsAndTheSharedCallbackWithoutMenu() = withTooltip { directory, module ->
        val types = baseUiPopupDeclarations(listOf(module), directory)
        assertEquals(listOf("PayloadChildRenderFunction", "Tooltip.types"), types.map { it.first })
        assertContains(types.first().second, "val payload: Payload?")
        assertEquals("typealias TooltipHandle<Payload> = Tooltip.Handle<Payload>", types.last().second)
        val namespace = assertNotNull(baseUiNamespaceObject(module, setOf("TooltipRootProps", "TooltipTriggerProps")))
        assertFalse("Omitted" in namespace)
        assertContains(namespace, "val Root: react.FC<TooltipRootProps<*>>")
        assertContains(namespace, "val Trigger: react.FC<TooltipTriggerProps<*>>")
        assertContains(namespace, "class Handle<Payload>()")
        assertContains(namespace, "fun <Payload> createHandle(): TooltipHandle<Payload>")
        assertEquals(listOf("Root", "Trigger", "Handle", "createHandle"), runtimeDeclarations(namespace).single().members)
    }

    @Test
    fun rejectsTooltipExportAndSignatureDrift() = withTooltip { directory, module ->
        fun reject(module: BaseUiModule) {
            assertFailsWith<IllegalArgumentException> { baseUiPopupDeclarations(listOf(module), directory) }
        }
        reject(module.copy(namespace = "Menu"))
        for (part in module.parts) {
            val rest = module.parts - part
            reject(module.copy(parts = rest))
            reject(module.copy(parts = module.parts + part))
            reject(module.copy(parts = rest + part.copy(declaredName = "Other")))
            reject(module.copy(parts = rest + part.copy(file = directory.resolve("Other.d.ts"))))
        }

        fun drift(alias: String, before: String, after: String) {
            val file = module.parts.single { it.alias == alias }.file
            val original = file.readText()
            require(before in original)
            file.writeText(original.replace(before, after))
            reject(module)
            file.writeText(original)
        }
        drift("Handle", "triggerId: string", "triggerId: string | null")
        drift("Handle", "get isOpen()", "isOpen")
        drift("createHandle", "createTooltipHandle<Payload>()", "createTooltipHandle()")
        drift("Root", "TooltipRoot.Props<Payload>", "TooltipRoot.Props<unknown>")
        drift("Root", "handle?: TooltipHandle", "handle?: MenuHandle")
        drift("Root", " | PayloadChildRenderFunction<Payload>", "")
        drift("Trigger", "TooltipTrigger.Props<Payload>", "TooltipTriggerProps<Payload>")
        drift("Trigger", "TooltipTriggerProps<Payload>;", "TooltipTriggerProps<any>;")
        drift("Trigger", "payload?: Payload", "payload?: unknown")
        drift("Trigger", "handle?: TooltipHandle", "handle?: MenuHandle")
    }

    private fun withTooltip(block: (File, BaseUiModule) -> Unit) {
        val directory = createTempDirectory("base-ui-tooltip-payload-test-").toFile()
        try {
            block(directory, directory.tooltipFixture())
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

/** The Tooltip barrel lists the factory before the class, opposite to Menu. */
internal fun File.tooltipFixture(): BaseUiModule {
    fun source(path: String, content: String) {
        val file = resolve(path)
        file.parentFile.mkdirs()
        file.writeText(content.trimIndent())
    }
    source("tooltip/index.d.ts", """export * as Tooltip from "./index.parts.js";""")
    source(
        "tooltip/index.parts.d.ts", """
        export { TooltipRoot as Root } from "./root/TooltipRoot.js";
        export { TooltipTrigger as Trigger } from "./trigger/TooltipTrigger.js";
        export { createTooltipHandle as createHandle, TooltipHandle as Handle } from "./store/TooltipHandle.js";
    """
    )
    source(
        "tooltip/store/TooltipHandle.d.ts", """
        import type { TooltipStore, TooltipHandleStore } from "./TooltipStore.js";
        import { BasePopupHandle } from "../../utils/popups/popupHandle.js";
        export declare class TooltipHandle<Payload> extends BasePopupHandle<TooltipHandleStore<Payload>, TooltipStore<Payload>> {
          constructor();
          open(triggerId: string): void;
          close(): void;
          get isOpen(): boolean;
        }
        export declare function createTooltipHandle<Payload>(): TooltipHandle<Payload>;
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
        "tooltip/root/TooltipRoot.d.ts", """
        import type { TooltipHandle } from "../store/TooltipHandle.js";
        import type { PayloadChildRenderFunction } from "../../utils/popups/index.js";
        export declare const TooltipRoot: <Payload>(props: TooltipRoot.Props<Payload>) => React.JSX.Element;
        export interface TooltipRootProps<Payload = unknown> {
          handle?: TooltipHandle<Payload> | undefined;
          children?: React.ReactNode | PayloadChildRenderFunction<Payload>;
        }
        export declare namespace TooltipRoot {
          type Props<Payload = unknown> = TooltipRootProps<Payload>;
        }
    """
    )
    source(
        "tooltip/trigger/TooltipTrigger.d.ts", """
        import type { TooltipHandle } from "../store/TooltipHandle.js";
        export declare const TooltipTrigger: TooltipTrigger;
        export interface TooltipTrigger {
          <Payload>(componentProps: TooltipTrigger.Props<Payload> & React.RefAttributes<HTMLElement>): React.JSX.Element;
        }
        export interface TooltipTriggerProps<Payload = unknown> extends BaseUIComponentProps<'button', TooltipTriggerState> {
          handle?: TooltipHandle<Payload> | undefined;
          payload?: Payload | undefined;
        }
        export interface TooltipTriggerState {
          open: boolean;
        }
        export declare namespace TooltipTrigger {
          type Props<Payload = unknown> = TooltipTriggerProps<Payload>;
        }
    """
    )
    return baseUiModules(this, setOf("tooltip")).single()
}
