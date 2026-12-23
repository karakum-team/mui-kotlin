package karakum.mui

import java.io.File

internal val BASE_UI_TOAST_NAMESPACE_EXPORTS = listOf("createToastManager", "useToastManager").associateWith { it }

internal fun baseUiToastNamespaceFunctions(): String = """
fun <Data : Any> createToastManager(): ToastManager<Data>
fun <Data : Any> useToastManager(): UseToastManagerReturnValue<Data>
""".trim()

private val TOAST_PARTS = listOf(
    "Action", "Arrow", "Close", "Content", "Description", "Portal", "Positioner", "Provider", "Root", "Title", "Viewport",
).associateWith { "Toast$it" } + BASE_UI_TOAST_NAMESPACE_EXPORTS

/** Check both entry points before the shared converter can substitute away the generic parameters. */
internal fun baseUiToastDeclarations(
    modules: List<BaseUiModule>,
    typesDir: File,
): List<Pair<String, String>> {
    val module = modules.singleOrNull { it.id == "toast" } ?: return emptyList()
    require(module.namespace == "Toast" && module.functions.isEmpty() &&
            module.parts.size == TOAST_PARTS.size && module.parts.associate { it.alias to it.declaredName } == TOAST_PARTS) {
        "Unsupported Toast namespace exports"
    }
    val directory = typesDir.resolve("toast")
    val typeExports = mutableListOf("""export * as Toast from "./index.parts.js";""")
    val valueExports = mutableListOf<String>()
    for ((alias, name, file) in module.parts) {
        val path = if (alias == name) name else "${alias.lowercase()}/$name"
        val binding = if (alias == name) name else "$name as $alias"
        require(file.isFile && file.normalize() == directory.resolve("$path.d.ts").normalize()) {
            "Unsupported Toast.$alias declaration path"
        }
        typeExports += """export type * from "./$path.js";"""
        valueExports += """export { $binding } from "./$path.js";"""
    }
    directory.resolve("index.d.ts").requireBaseUiDeclarations(*typeExports.toTypedArray())
    val parts = directory.resolve("index.parts.d.ts")
    parts.requireBaseUiDeclarations(*valueExports.toTypedArray())
    // The module parser skips unrecognised bindings and exports whose declaration files are absent.
    require(baseUiDeclarationTokens(parts.readText()).count { it == "export" } == valueExports.size) {
        "Unexpected Toast namespace export"
    }

    val manager = directory.resolve("createToastManager.d.ts").readText()
    val hook = directory.resolve("useToastManager.d.ts").readText().replace("\r\n", "\n")
    require(baseUiDeclarationTokens(manager) == baseUiDeclarationTokens(TOAST_MANAGER_CONTRACT)) {
        "Unsupported Toast manager contract in createToastManager.d.ts"
    }
    require(baseUiDeclarationTokens(hook) == baseUiDeclarationTokens(TOAST_HOOK_CONTRACT)) {
        "Unsupported Toast hook or options contract in useToastManager.d.ts"
    }
    validateToastComponents(directory)
    validateToastPositioning(typesDir.resolve("internals/useAnchorPositioning.d.ts"))

    return listOf(
        "ToastRootToastObject" to "typealias ToastRootToastObject<Data> = ToastObject<Data>",
        "createToastManager" to TOAST_MANAGER,
        "createToastManager.ext" to requireNotNull(convertUnion("CreateToastManagerAction = $TOAST_ACTION")),
        "useToastManager" to toastHook(hook),
        "useToastManager.ext" to requireNotNull(convertUnion("UseToastManagerPriority = $TOAST_PRIORITY")),
        "ToastManager.types" to TOAST_MANAGER_TYPES + "\n\n" + requireNotNull(convertUnion("ToastTransitionStatus = $TOAST_STATUS")),
    )
}

private const val TOAST_ACTION = "'add' | 'close' | 'update' | 'promise'"
private const val TOAST_PRIORITY = "'low' | 'high'"
private const val TOAST_STATUS = "'starting' | 'ending'"
private const val TOAST_ANCHOR = "anchor?: Element | null | undefined;"
private const val TOAST_SWIPE = "'up' | 'down' | 'left' | 'right'"
private const val POSITIONER_DOM = "BaseUIComponentProps<'div', ToastPositionerState>"
private const val POSITIONER_PARENT = "Omit<UseAnchorPositioningSharedParameters, 'side' | 'anchor'>"

private fun validateToastComponents(directory: File) {
    directory.resolve("root/ToastRoot.d.ts").requireBaseUiDeclarations(
        """import type { ToastObject as ToastObjectType } from "../useToastManager.js";""",
        """export declare const ToastRoot: React.ForwardRefExoticComponent<Omit<ToastRootProps, "ref"> & React.RefAttributes<HTMLDivElement>>;""",
        "export type ToastRootToastObject<Data extends object = any> = ToastObjectType<Data>;",
        """
        export interface ToastRootProps extends BaseUIComponentProps<'div', ToastRootState> {
          toast: ToastRootToastObject<any>;
          swipeDirection?: $TOAST_SWIPE | ($TOAST_SWIPE)[] | undefined;
        }
        """,
        """
        export declare namespace ToastRoot {
          type ToastObject<Data extends object = any> = ToastRootToastObject<Data>;
          type State = ToastRootState;
          type Props = ToastRootProps;
        }
        """,
    )
    directory.resolve("provider/ToastProvider.d.ts").requireBaseUiDeclarations(
        """import type { ToastManager } from "../createToastManager.js";""",
        "export declare const ToastProvider: React.FC<ToastProvider.Props>;",
        "export declare namespace ToastProvider { type State = ToastProviderState; type Props = ToastProviderProps; }",
        """
        export interface ToastProviderProps {
          children?: React.ReactNode;
          timeout?: number | undefined;
          limit?: number | undefined;
          toastManager?: ToastManager | undefined;
        }
        """,
    )
    directory.resolve("positioner/ToastPositioner.d.ts").requireBaseUiDeclarations(
        """import type { ToastObject } from "../useToastManager.js";""",
        """import type { Side, Align, UseAnchorPositioningSharedParameters } from "../../internals/useAnchorPositioning.js";""",
        """export declare const ToastPositioner: React.ForwardRefExoticComponent<Omit<ToastPositionerProps, "ref"> & React.RefAttributes<HTMLDivElement>>;""",
        "export interface ToastPositionerState { side: Side; align: Align; anchorHidden: boolean; }",
        """
        export interface ToastPositionerProps extends $POSITIONER_DOM, $POSITIONER_PARENT {
          $TOAST_ANCHOR
          side?: Side | undefined;
          toast: ToastObject<any>;
        }
        """,
    )
}

private fun validateToastPositioning(file: File) = file.requireBaseUiDeclarations(
    """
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

internal fun baseUiToastKnownTypes(declaredName: String): Map<String, String> = when (declaredName) {
    "ToastRoot" -> mapOf("ToastRootToastObject<any>" to "ToastRootToastObject<*>")
    "ToastProvider" -> mapOf("ToastManager" to "ToastManager<*>", "number" to "Int")
    "ToastPositioner" -> mapOf(
        "ToastObject<any>" to "ToastObject<*>",
        "Element" to "web.dom.Element",
        "UseAnchorPositioningPositionMethod" to "UseAnchorPositioningPositionMethod",
        "number" to "Double", // arrowPadding is measured in pixels.
    )
    else -> emptyMap()
}

internal fun adaptBaseUiToastPart(content: String, declaredName: String, typesDir: File): String =
    when (declaredName) {
        "ToastRoot" -> content
            .replace(
                "export interface ToastRootState",
                "export type ToastRootSwipeDirection = $TOAST_SWIPE;\nexport interface ToastRootState",
            )
            .replace("swipeDirection: $TOAST_SWIPE | undefined;", "swipeDirection: ToastRootSwipeDirection | undefined;")
            .replace(
                "swipeDirection?: $TOAST_SWIPE | ($TOAST_SWIPE)[] | undefined;",
                "swipeDirection?: ToastRootSwipeDirection | ReadonlyArray<ToastRootSwipeDirection> | undefined;",
            )
        "ToastPositioner" -> adaptToastPositioner(content, typesDir.resolve("internals/useAnchorPositioning.d.ts").readText())
        else -> content
    }

// Omit replaces the broad positioning anchor, then omits toast on the manager. Neither mutable
// props interface can safely inherit the other. Reuse the original docs and the shared method union.
private fun adaptToastPositioner(content: String, positioning: String): String {
    val members = toastMembers(content, "ToastPositionerProps")
    val shared = toastMembers(positioning.replace("\r\n", "\n"), "UseAnchorPositioningSharedParameters")
        .map { (name, source) ->
            when (name) {
                "anchor", "side" -> members.getValue(name)
                "positionMethod" -> source.replace("'absolute' | 'fixed'", "UseAnchorPositioningPositionMethod")
                else -> source
            }
        }
    val replacement = """
export interface ToastPositionerSharedProps extends $POSITIONER_DOM {
${shared.joinToString("\n")}
}
export interface ToastManagerPositionerProps extends ToastPositionerSharedProps {}
export interface ToastPositionerProps extends ToastPositionerSharedProps {
${members.getValue("toast")}
}
""".trim()
    val original = toastInterface(content, "ToastPositionerProps")
    return content.replaceRange(original.range, replacement)
}

private fun toastInterface(source: String, name: String): MatchResult =
    requireNotNull(Regex("""^export interface $name\b[^{]*\{\n([\s\S]*?)^}""", RegexOption.MULTILINE)
        .findAll(source).singleOrNull()) { "Unsupported $name declaration" }

// Each selected interface consists of one-line properties with optional leading JSDoc.
private val TOAST_MEMBER = Regex(
    """^(?:  /\*\*(?:[^*]++|\*(?!/))*+\*/\n)?  (\w+)\??: [^;\n]+;""",
    RegexOption.MULTILINE,
)

private fun toastMembers(source: String, name: String): Map<String, String> {
    val body = toastInterface(source, name).groupValues[1]
    val fields = TOAST_MEMBER.findAll(body).toList()
    val members = fields.associate { it.groupValues[1] to it.value }
    require(fields.size == members.size && TOAST_MEMBER.replace(body, "").isBlank()) {
        "Unsupported or duplicate $name member"
    }
    return members
}

// The same list checks the complete source object and drives all three independent Kotlin factories.
private val TOAST_FIELDS = mapOf(
    "id: string" to "String",
    "ref?: React.RefObject<HTMLElement | null> | undefined" to "react.RefObject<web.html.HTMLElement>?",
    "title?: React.ReactNode" to "react.ReactNode?",
    "type?: string | undefined" to "String?",
    "description?: React.ReactNode" to "react.ReactNode?",
    "timeout?: number | undefined" to "Int?",
    "priority?: $TOAST_PRIORITY | undefined" to "UseToastManagerPriority?",
    "transitionStatus?: $TOAST_STATUS | undefined" to "ToastTransitionStatus?",
    "updateKey?: number | undefined" to "Int?",
    "limited?: boolean | undefined" to "Boolean?",
    "height?: number | undefined" to "Double?",
    "onClose?: (() => void) | undefined" to "(() -> Unit)?",
    "onRemove?: (() => void) | undefined" to "(() -> Unit)?",
    "actionProps?: React.ComponentPropsWithoutRef<'button'> | undefined" to
            "react.dom.html.ButtonHTMLAttributes<web.html.HTMLButtonElement>?",
    "positionerProps?: ToastManagerPositionerProps | undefined" to "ToastManagerPositionerProps?",
    "data?: Data | undefined" to "Data?",
)

// The pinned Add omits the absent 'animation' key and keeps transitionStatus. Update omits the status.
private val ADD_OMITS = setOf("id", "animation", "height", "ref", "limited", "updateKey")
private val UPDATE_OMITS = setOf("id", "ref", "height", "transitionStatus", "limited", "updateKey")

private fun toastOmit(keys: Set<String>): String =
    "Omit<ToastObject<Data>, ${keys.joinToString(" | ") { "'$it'" }}>"

private val TOAST_MANAGER_CONTRACT = """
import type { ToastObject, ToastManagerAddOptions, ToastManagerPromiseOptions, ToastManagerUpdateOptions } from "./useToastManager.js";
export declare function createToastManager<Data extends object = any>(): ToastManager<Data>;
export interface ToastManager<Data extends object = any> {
  ' subscribe': (listener: (data: ToastManagerEvent) => void) => () => void;
  add: <T extends Data = Data>(options: ToastManagerAddOptions<T>) => string;
  close: (id?: string) => void;
  update: <T extends Data = Data>(id: string, updates: ToastManagerUpdateOptions<T> | ((prevToast: ToastObject<T>) => ToastManagerUpdateOptions<T>)) => void;
  promise: <Value, T extends Data = Data>(promiseValue: Promise<Value>, options: ToastManagerPromiseOptions<Value, T>) => Promise<Value>;
}
export interface ToastManagerEvent {
  action: $TOAST_ACTION;
  options: any;
}
"""

private val TOAST_HOOK_CONTRACT = """
import * as React from 'react';
import type { ToastPositionerProps } from "./positioner/ToastPositioner.js";
export declare function useToastManager<Data extends object = any>(): UseToastManagerReturnValue<Data>;
export interface ToastObject<Data extends object> {
  ${TOAST_FIELDS.keys.joinToString(";\n  ")};
}
export interface ToastManagerPositionerProps extends Omit<ToastPositionerProps, 'anchor' | 'toast'> {
  $TOAST_ANCHOR
}
export interface UseToastManagerReturnValue<Data extends object = any> {
  toasts: ToastObject<Data>[];
  add: <T extends Data = Data>(options: ToastManagerAddOptions<T>) => string;
  close: (toastId?: string) => void;
  update: <T extends Data = Data>(toastId: string, options: ToastManagerUpdateOptions<T> | ((prevToast: ToastObject<T>) => ToastManagerUpdateOptions<T>)) => void;
  promise: <Value, T extends Data = Data>(promise: Promise<Value>, options: ToastManagerPromiseOptions<Value, T>) => Promise<Value>;
}
export interface ToastManagerAddOptions<Data extends object> extends ${toastOmit(ADD_OMITS)} {
  id?: string | undefined;
}
export interface ToastManagerUpdateOptions<Data extends object> extends Partial<${toastOmit(UPDATE_OMITS)}> {}
export interface ToastManagerPromiseOptions<Value, Data extends object> {
  loading: string | ToastManagerUpdateOptions<Data>;
  success: string | ToastManagerUpdateOptions<Data> | ((result: Value) => string | ToastManagerUpdateOptions<Data>);
  error: string | ToastManagerUpdateOptions<Data> | ((error: any) => string | ToastManagerUpdateOptions<Data>);
}
"""

private fun toastHook(hook: String): String {
    val fields = toastMembers(hook, "ToastObject")
    val addId = toastMembers(hook, "ToastManagerAddOptions").getValue("id")
    fun projection(name: String, omitted: Set<String>, includeAddId: Boolean = false): String {
        val members = buildList {
            if (includeAddId) add(toastProperty(addId, "id", "String?"))
            for ((declaration, type) in TOAST_FIELDS) {
                val key = declaration.substringBefore(':').removeSuffix("?")
                if (key !in omitted) add(toastProperty(fields.getValue(key), key, type))
            }
        }
        return "@JsPlainObject\nexternal interface $name<out Data : Any> {\n${members.joinToString("\n\n")}\n}"
    }

    return listOf(
        projection("ToastObject", emptySet()),
        projection("ToastManagerAddOptions", ADD_OMITS, includeAddId = true),
        projection("ToastManagerUpdateOptions", UPDATE_OMITS),
        TOAST_HOOK,
    ).joinToString("\n\n")
}

private fun toastProperty(source: String, name: String, type: String): String {
    val doc = source.trimIndent().substringBeforeLast('\n', "")
    val note = if (name == "actionProps")
        "The Kotlin button attributes also expose ref, which ComponentPropsWithoutRef excludes."
    else null
    val documentation = when {
        note == null -> doc
        doc.isEmpty() -> "/** $note */"
        else -> doc.removeSuffix("*/").trimEnd() + "\n * $note\n */"
    }
    return listOf(documentation, "val $name: $type").filter { it.isNotEmpty() }.joinToString("\n")
}

private const val TOAST_OPERATIONS = """
    val add: (options: ToastManagerAddOptions<Data>) -> String
    val close: ToastManagerClose
    val update: ToastManagerUpdate<Data>
    val promise: ToastManagerPromise<Data>
"""

private val TOAST_MANAGER = """
/**
 * Use an object type for Data and pass the same type to Toast.useToastManager.
 * React context cannot check that both entry points agree.
 */
@JsPlainObject
external interface ToastManager<Data : Any> {
    @JsName(" subscribe")
    val subscribe: (listener: (data: ToastManagerEvent) -> Unit) -> () -> Unit
$TOAST_OPERATIONS}

@JsPlainObject
external interface ToastManagerEvent {
    val action: CreateToastManagerAction

    /** The event payload depends on the action and can include control callbacks. */
    val options: Any
}
""".trim()

private val TOAST_HOOK = """
/** Use the same Data type as the manager connected to the surrounding Toast.Provider. */
@JsPlainObject
external interface UseToastManagerReturnValue<Data : Any> {
    val toasts: js.array.ReadonlyArray<ToastObject<Data>>
$TOAST_OPERATIONS}

@JsPlainObject
external interface ToastManagerPromiseOptions<in Value, out Data : Any> {
    val loading: ToastMessage<Data>
    val success: ToastPromiseHandler<Value, Data>
    val error: ToastPromiseHandler<js.errors.JsErrorLike?, Data>
}
""".trim()

private val TOAST_MANAGER_TYPES = """
sealed external interface ToastManagerClose {
    /** Close all toasts. */
    operator fun invoke()
    operator fun invoke(id: String)
}

/** An ID can refer to any toast in the manager. An updater therefore reads the manager's full Data type. */
sealed external interface ToastManagerUpdate<Data : Any> {
    operator fun invoke(id: String, updates: ToastManagerUpdateOptions<Data>)
    operator fun invoke(id: String, updates: (prevToast: ToastObject<Data>) -> ToastManagerUpdateOptions<Data>)
}

/**
 * Show a loading toast and update it on settlement. The returned promise still rejects on failure.
 * Without a subscribed Provider, an external manager returns the original promise and skips the handlers.
 */
sealed external interface ToastManagerPromise<Data : Any> {
    operator fun <Value> invoke(
        promise: Promise<Value>,
        options: ToastManagerPromiseOptions<Value, Data>,
    ): Promise<Value>
}

/** A static message or a synchronous function of the result or rejection reason. */
sealed /* union */
external interface ToastPromiseHandler<in Input, out Data : Any>

inline fun <Input, Data : Any> ToastPromiseHandler(
    noinline block: (Input) -> ToastMessage<Data>,
): ToastPromiseHandler<Input, Data> =
    unsafeCast(block)

/** A description or an update object, usable in all three promise phases. */
sealed /* union */
external interface ToastMessage<out Data : Any> : ToastPromiseHandler<Any?, Data>

inline fun ToastMessage(value: String): ToastMessage<Nothing> =
    unsafeCast(value)

inline fun <Data : Any> ToastMessage(value: ToastManagerUpdateOptions<Data>): ToastMessage<Data> =
    unsafeCast(value)
""".trim()
