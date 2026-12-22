package karakum.mui

import java.io.File

/** Only these modules have validated anchored handles. Dialog has a different opening contract. */
internal val BASE_UI_ANCHORED_POPUPS = mapOf(
    "menu" to "Menu",
    "tooltip" to "Tooltip",
    "preview-card" to "PreviewCard",
    "popover" to "Popover",
)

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
    val popups = modules.filter { it.id in BASE_UI_ANCHORED_POPUPS }
    if (popups.isEmpty()) return emptyList()

    typesDir.resolve("utils/popups/index.d.ts").requireBaseUiDeclarations(
        """export * from "./popupStoreUtils.js";""",
    )
    typesDir.resolve("utils/popups/popupStoreUtils.d.ts").requireBaseUiDeclarations(
        "export type PayloadChildRenderFunction<Payload> = (arg: { payload: Payload | undefined; }) => React.ReactNode;",
    )
    return listOf("PayloadChildRenderFunction" to PAYLOAD_CHILD_RENDER_FUNCTION) + popups.map { module ->
        val namespace = BASE_UI_ANCHORED_POPUPS.getValue(module.id)
        require(module.namespace == namespace) { "Expected the $namespace namespace" }
        validatePopupParts(module, namespace, typesDir.resolve(module.id))
        "$namespace.types" to "typealias ${namespace}Handle<Payload> = $namespace.Handle<Payload>"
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
    val handlePath = "store/$handleName.d.ts"
    val handle = part("Handle", handleName, handlePath)
    part("createHandle", "create$handleName", handlePath)
    require(baseUiDeclarationTokens(handle.readText()) == baseUiDeclarationTokens(popupHandleContract(namespace))) {
        "Unsupported $handleName class or create$handleName factory"
    }

    val root = part("Root", "${namespace}Root", "root/${namespace}Root.d.ts")
    val trigger = part("Trigger", "${namespace}Trigger", "trigger/${namespace}Trigger.d.ts")
    val handleImport = """import type { $handleName } from "../store/$handleName.js";"""
    val handleProp = "handle?: $handleName<Payload> | undefined;"
    root.requireBaseUiDeclarations(
        handleImport,
        """import type { PayloadChildRenderFunction } from "../../utils/popups/index.js";""",
        "type Props<Payload = unknown> = ${namespace}RootProps<Payload>;",
        "export interface ${namespace}RootProps<Payload = unknown> {",
        handleProp,
        "children?: React.ReactNode | PayloadChildRenderFunction<Payload>;",
    )
    trigger.requireBaseUiDeclarations(
        handleImport,
        "type Props<Payload = unknown> = ${namespace}TriggerProps<Payload>;",
        handleProp,
        "payload?: Payload | undefined;",
    )
    when (module.id) {
        "menu" -> {
            validateBaseUiMenuPayload(root, trigger)
            part("SubmenuRoot", "MenuSubmenuRoot", "submenu-root/MenuSubmenuRoot.d.ts")
        }

        "tooltip" -> validateBaseUiTooltipPayload(root, trigger)
        "preview-card" -> validateBaseUiPreviewCardPayload(root, trigger)
        "popover" -> validateBaseUiPopoverPayload(root, trigger)
        else -> error("Unsupported anchored popup: $namespace")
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

internal fun baseUiPopupHandleMembers(namespace: String) = """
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

/** Keep the same handle on the root and each of its detached triggers across renders. */
fun <Payload> createHandle(): ${namespace}Handle<Payload>
""".trim()

internal fun baseUiPopupChildrenHelper(componentName: String): String {
    val namespace = BASE_UI_ANCHORED_POPUPS.values.singleOrNull { componentName == "${it}Root" } ?: return ""
    return """
/**
 * Render this ${popupName(namespace)} from the active trigger's payload, which can be absent.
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
