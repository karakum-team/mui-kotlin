package karakum.mui

import java.io.File

/** Only these modules have validated anchored handles. Dialog has a different opening contract. */
internal val BASE_UI_ANCHORED_POPUPS = mapOf(
    "menu" to "Menu",
    "tooltip" to "Tooltip",
    "preview-card" to "PreviewCard",
    "popover" to "Popover",
)

internal val BASE_UI_DIALOG_POPUPS = mapOf(
    "dialog" to "Dialog",
    "alert-dialog" to "AlertDialog",
    "drawer" to "Drawer",
)

internal val BASE_UI_POPUPS = BASE_UI_ANCHORED_POPUPS + BASE_UI_DIALOG_POPUPS

internal fun baseUiPopupExports(namespace: String) = mapOf(
    "Handle" to "${namespace}Handle",
    "createHandle" to "create${namespace}Handle",
)

internal fun baseUiPopupKnownTypes(namespace: String) = mapOf(
    "Payload" to "Payload",
    "${namespace}Handle<Payload>" to "${namespace}Handle<Payload>",
    "React.ReactNode | PayloadChildRenderFunction<Payload>" to "react.ReactNode",
)

/** Emit one callback contract per package and a distinct class alias for every enabled popup. */
internal fun baseUiPopupDeclarations(
    modules: List<BaseUiModule>,
    typesDir: File,
): List<Pair<String, String>> {
    val popups = modules.filter { it.id in BASE_UI_POPUPS }
    if (popups.isEmpty()) return emptyList()

    typesDir.resolve("utils/popups/index.d.ts").requireBaseUiDeclarations(
        """export * from "./popupStoreUtils.js";""",
    )
    typesDir.resolve("utils/popups/popupStoreUtils.d.ts").requireBaseUiDeclarations(
        "export type PayloadChildRenderFunction<Payload> = (arg: { payload: Payload | undefined; }) => React.ReactNode;",
    )
    return listOf("PayloadChildRenderFunction" to PAYLOAD_CHILD_RENDER_FUNCTION) + popups.map { module ->
        val namespace = BASE_UI_POPUPS.getValue(module.id)
        require(module.namespace == namespace) { "Expected the $namespace namespace" }
        validatePopupParts(module, namespace, typesDir.resolve(module.id))
        "$namespace.types" to listOfNotNull(
            "typealias ${namespace}Handle<Payload> = $namespace.Handle<Payload>",
            if (module.id == "menu") baseUiMenuFilterTypeAliases() else null,
        ).joinToString("\n\n")
    }
}

private fun validatePopupParts(module: BaseUiModule, namespace: String, directory: File) {
    fun part(alias: String, name: String, path: String): File {
        val file = directory.resolve(path).normalize()
        require(module.parts.singleOrNull { it.alias == alias } == BaseUiPart(alias, name, file)) {
            "Unsupported $namespace.$alias export, expected $name from $path"
        }
        return file
    }

    val handleName = "${namespace}Handle"
    val handlePath = if (module.id in BASE_UI_ANCHORED_POPUPS || module.id == "dialog")
        "store/$handleName.d.ts"
    else
        "handle.d.ts"
    val handle = part("Handle", handleName, handlePath)
    part("createHandle", "create$handleName", handlePath)
    val handleContract = when (module.id) {
        in BASE_UI_ANCHORED_POPUPS -> popupHandleContract(namespace)
        "dialog" -> DIALOG_HANDLE_CONTRACT
        "alert-dialog", "drawer" -> derivedDialogHandleContract(namespace)
        else -> error("Unsupported popup: $namespace")
    }
    require(baseUiDeclarationTokens(handle.readText()) == baseUiDeclarationTokens(handleContract)) {
        "Unsupported $handleName class or create$handleName factory"
    }
    if (module.id in setOf("alert-dialog", "drawer")) {
        val dialogHandle = directory.parentFile.resolve("dialog/store/DialogHandle.d.ts")
        require(baseUiDeclarationTokens(dialogHandle.readText()) == baseUiDeclarationTokens(DIALOG_HANDLE_CONTRACT)) {
            "Unsupported DialogHandle base class or factory"
        }
    }

    val root = part("Root", "${namespace}Root", "root/${namespace}Root.d.ts")
    val trigger = part("Trigger", "${namespace}Trigger", "trigger/${namespace}Trigger.d.ts")
    val handleSource = "../" + handlePath.removeSuffix(".d.ts") + ".js"
    val handleImport = """import type { $handleName } from "$handleSource";"""
    val handleProp = "handle?: $handleName<Payload> | undefined;"
    root.requireBaseUiDeclarations(
        handleImport,
        "type Props<Payload = unknown> = ${namespace}RootProps<Payload>;",
        handleProp,
    )
    trigger.requireBaseUiDeclarations(
        handleImport,
        "type Props<Payload = unknown> = ${namespace}TriggerProps<Payload>;",
        handleProp,
    )
    if (module.id != "alert-dialog") {
        root.requireBaseUiDeclarations(
            """import type { PayloadChildRenderFunction } from "../../utils/popups/index.js";""",
            "export interface ${namespace}RootProps<Payload = unknown> {",
            "children?: React.ReactNode | PayloadChildRenderFunction<Payload>;",
        )
        trigger.requireBaseUiDeclarations("payload?: Payload | undefined;")
    }
    when (module.id) {
        "menu" -> {
            validateBaseUiMenuPayload(root, trigger)
            part("SubmenuRoot", "MenuSubmenuRoot", "submenu-root/MenuSubmenuRoot.d.ts")
        }

        "tooltip" -> validateBaseUiTooltipPayload(root, trigger)
        "preview-card" -> validateBaseUiPreviewCardPayload(root, trigger)
        "popover" -> validateBaseUiPopoverPayload(root, trigger)
        "dialog" -> validateBaseUiDialogPayload(root, trigger)
        "alert-dialog" -> {
            val dialogRoot = directory.parentFile.resolve("dialog/root/DialogRoot.d.ts")
            val dialogTrigger = directory.parentFile.resolve("dialog/trigger/DialogTrigger.d.ts")
            validateBaseUiDialogPayload(dialogRoot, dialogTrigger)
            dialogRoot.requireBaseUiDeclarations(
                """import type { PayloadChildRenderFunction } from "../../utils/popups/index.js";""",
                "children?: React.ReactNode | PayloadChildRenderFunction<Payload>;",
            )
            dialogTrigger.requireBaseUiDeclarations("payload?: Payload | undefined;")
            validateBaseUiAlertDialogPayload(root, trigger)
        }

        "drawer" -> validateBaseUiDrawerPayload(root, trigger)
        else -> error("Unsupported popup: $namespace")
    }
}

private val PAYLOAD_CHILD_RENDER_FUNCTION = """
@JsPlainObject
external interface PayloadChildRenderParams<Payload> {
    /** The active trigger's payload, absent before selection or for a trigger without a payload. */
    val payload: Payload?
}

typealias PayloadChildRenderFunction<P> = (arg: PayloadChildRenderParams<P>) -> react.ReactNode?
""".trim()

private fun popupHandleContract(namespace: String) = """
import type { ${namespace}Store, ${namespace}HandleStore } from "./${namespace}Store.js";
import { BasePopupHandle } from "../../utils/popups/popupHandle.js";
export declare class ${namespace}Handle<Payload> extends BasePopupHandle<${namespace}HandleStore<Payload>, ${namespace}Store<Payload>> {
  constructor();
  open(triggerId: string): void;
  close(): void;
  get isOpen(): boolean;
}
export declare function create${namespace}Handle<Payload>(): ${namespace}Handle<Payload>;
"""

private const val DIALOG_HANDLE_CONTRACT = """
import type { DialogStore, DialogHandleStore } from "./DialogStore.js";
import { BasePopupHandle } from "../../utils/popups/popupHandle.js";
export declare class DialogHandle<Payload> extends BasePopupHandle<DialogHandleStore<Payload>, DialogStore<Payload>> {
  constructor();
  open(triggerId: string | null): void;
  openWithPayload(payload: Payload): void;
  close(): void;
  get isOpen(): boolean;
}
export declare function createDialogHandle<Payload>(): DialogHandle<Payload>;
"""

private fun derivedDialogHandleContract(namespace: String) = """
import { DialogHandle } from "../dialog/store/DialogHandle.js";
export declare class ${namespace}Handle<Payload> extends DialogHandle<Payload> {
  private readonly __${namespace.replaceFirstChar(Char::lowercase)}Brand;
}
export declare function create${namespace}Handle<Payload>(): ${namespace}Handle<Payload>;
"""

internal fun baseUiPopupHandleMembers(namespace: String): String {
    val handle = when (namespace) {
        "Dialog" -> """
/**
 * Controls a mounted dialog from handlers or effects. Calls have no effect while the root is detached.
 */
open class Handle<Payload>() {
    /** Open at a registered trigger, or pass `null` to open without one. The argument is required. */
    fun open(triggerId: String?)

    /** Set fresh payload data and open without a trigger. The payload can survive closing or cancellation. */
    fun openWithPayload(payload: Payload)

    fun close()

    /** Read the current state. Use `onOpenChange` for updates. */
    val isOpen: Boolean
}
"""

        "AlertDialog", "Drawer" -> """
/** A distinct ${popupName(namespace)} handle with Dialog's imperative opening methods. */
class Handle<Payload>() : Dialog.Handle<Payload>
"""

        else -> """
/**
 * Associates detached triggers with one mounted ${popupName(namespace)}. Call [open] and [close] from
 * an event handler or effect. Both have no effect while the root is detached.
 */
class Handle<Payload>() {
    /** Open the ${popupName(namespace)} at a registered trigger sharing this handle. */
    fun open(triggerId: String)
    fun close()

    /** Read the current state. Use `onOpenChange` for updates. */
    val isOpen: Boolean
}
"""
    }
    return """
${handle.trim()}

/** Keep the same handle on the root and each of its detached triggers across renders. */
fun <Payload> createHandle(): ${namespace}Handle<Payload>
""".trim()
}

internal fun baseUiPopupChildrenHelper(componentName: String): String {
    val namespace = BASE_UI_POPUPS.values.singleOrNull { componentName == "${it}Root" } ?: return ""
    val payloadDescription = if (namespace in BASE_UI_DIALOG_POPUPS.values)
        """
Render this ${popupName(namespace)} from trigger data or an explicit payload, which can be absent.
 * The last payload can remain after closing or opening without a trigger.
""".trim()
    else
        "Render this ${popupName(namespace)} from the active trigger's payload, which can be absent."
    return """
/**
 * $payloadDescription
 * Use this callback as the only source of children for the root.
 */
fun <P> ${componentName}Props<P>.children(
block: PayloadChildRenderFunction<P>,
) {
children = unsafeCast(block)
}
""".trim()
}

private fun popupName(namespace: String): String =
    namespace.replace(Regex("(?<=[a-z])(?=[A-Z])"), " ").lowercase()
