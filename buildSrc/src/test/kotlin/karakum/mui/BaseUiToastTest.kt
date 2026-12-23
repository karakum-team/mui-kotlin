package karakum.mui

import java.io.File
import kotlin.io.path.createTempDirectory
import kotlin.test.*

class BaseUiToastTest {
    @Test
    fun exposesOnlyTheElevenComponentsAndBothGenericManagerFunctions() = withToast { directory, module, types ->
        assertTrue(baseUiToastDeclarations(emptyList(), directory).isEmpty())
        assertTrue(runtimeDeclarations(types).isEmpty())
        val bodies = components.map { convert(directory, module, it) }
        val declared = baseUiDeclaredTypes(bodies + types)
        val diagnostics = mutableListOf<String>()
        val namespace = assertNotNull(baseUiNamespaceObject(module, declared, diagnostics::add))
        assertTrue(diagnostics.isEmpty(), diagnostics.toString())
        assertEquals((components + functions).sorted(), runtimeDeclarations(namespace).single().members)
        for (part in components)
            assertContains(namespace, "val $part: react.FC<Toast${part}Props>")
        assertContains(namespace, "fun <Data : Any> createToastManager(): ToastManager<Data>")
        assertContains(namespace, "fun <Data : Any> useToastManager(): UseToastManagerReturnValue<Data>")
    }

    @Test
    fun bindsBothManagersAndBothUpdaterOverloadsToTheManagerData() = withToast { _, _, types ->
        val manager = plainObject(types, "ToastManager<Data : Any>")
        val hook = plainObject(types, "UseToastManagerReturnValue<Data : Any>")
        val operations = setOf(
            "val add: (options: ToastManagerAddOptions<Data>) -> String",
            "val close: ToastManagerClose",
            "val update: ToastManagerUpdate<Data>",
            "val promise: ToastManagerPromise<Data>",
        )
        val subscribe = "val subscribe: (listener: (data: ToastManagerEvent) -> Unit) -> () -> Unit"
        assertEquals(operations + subscribe, fields(manager))
        assertContains(manager, "@JsName(\" subscribe\")\n$subscribe")
        assertEquals(operations + "val toasts: js.array.ReadonlyArray<ToastObject<Data>>", fields(hook))
        assertEquals(
            setOf("val action: CreateToastManagerAction", "val options: Any"),
            fields(plainObject(types, "ToastManagerEvent")),
        )
        assertUnion(types, "CreateToastManagerAction", "add", "close", "update", "promise")

        val close = interfaceBody(types, "sealed external interface ToastManagerClose")
        assertContains(close, "operator fun invoke()")
        assertContains(close, "operator fun invoke(id: String)")
        val update = interfaceBody(types, "sealed external interface ToastManagerUpdate<Data : Any>")
        assertContains(update, "operator fun invoke(id: String, updates: ToastManagerUpdateOptions<Data>)")
        assertContains(
            update,
            "operator fun invoke(id: String, updates: (prevToast: ToastObject<Data>) -> ToastManagerUpdateOptions<Data>)",
        )
        for (body in listOf(close, update))
            assertEquals(2, Regex("operator fun").findAll(body).count())
    }

    @Test
    fun keepsPromiseResultsIndependentOfDataAndLoadingStatic() = withToast { _, _, types ->
        val promise = interfaceBody(types, "sealed external interface ToastManagerPromise<Data : Any>")
        assertEquals(
            "operator fun <Value> invoke(promise: Promise<Value>, options: ToastManagerPromiseOptions<Value, Data>): Promise<Value>",
            compact(promise),
        )
        val options = plainObject(types, "ToastManagerPromiseOptions<in Value, out Data : Any>")
        assertEquals(
            setOf(
                "val loading: ToastMessage<Data>",
                "val success: ToastPromiseHandler<Value, Data>",
                "val error: ToastPromiseHandler<js.errors.JsErrorLike?, Data>",
            ),
            fields(options),
        )
        assertContains(types, "sealed /* union */\nexternal interface ToastPromiseHandler<in Input, out Data : Any>")
        assertContains(types, "sealed /* union */\nexternal interface ToastMessage<out Data : Any>")
        val signatures = compact(types)
        assertContains(signatures, "ToastMessage<out Data : Any> : ToastPromiseHandler<Any?, Data>")
        assertContains(signatures, "inline fun ToastMessage(value: String): ToastMessage<Nothing> = unsafeCast(value)")
        assertContains(
            signatures,
            "inline fun <Data : Any> ToastMessage(value: ToastManagerUpdateOptions<Data>): ToastMessage<Data> = unsafeCast(value)",
        )
        assertContains(
            signatures,
            "inline fun <Input, Data : Any> ToastPromiseHandler(noinline block: (Input) -> ToastMessage<Data>): " +
                    "ToastPromiseHandler<Input, Data> = unsafeCast(block)",
        )
    }

    @Test
    fun givesStoredAddedAndUpdatedToastsExactlyTheirOwnFields() = withToast { _, _, types ->
        val common = setOf(
            "val title: react.ReactNode?",
            "val type: String?",
            "val description: react.ReactNode?",
            "val timeout: Int?",
            "val priority: UseToastManagerPriority?",
            "val onClose: (() -> Unit)?",
            "val onRemove: (() -> Unit)?",
            "val actionProps: react.dom.html.ButtonHTMLAttributes<web.html.HTMLButtonElement>?",
            "val positionerProps: ToastManagerPositionerProps?",
            "val data: Data?",
        )
        val status = "val transitionStatus: ToastTransitionStatus?"
        val stored = common + status + setOf(
            "val id: String",
            "val ref: react.RefObject<web.html.HTMLElement>?",
            "val updateKey: Int?",
            "val limited: Boolean?",
            "val height: Double?",
        )
        fun projection(name: String) = fields(plainObject(types, "$name<out Data : Any>"))

        assertEquals(stored, projection("ToastObject"))
        assertEquals(common + status + "val id: String?", projection("ToastManagerAddOptions"))
        assertEquals(common, projection("ToastManagerUpdateOptions"))
        assertUnion(types, "UseToastManagerPriority", "low", "high")
        assertUnion(types, "ToastTransitionStatus", "starting", "ending")
    }

    @Test
    fun keepsTheRootAliasAndSharesPositioningWithoutLeakingTheComponentToast() = withToast { directory, module, types ->
        assertContains(types, "typealias ToastRootToastObject<Data> = ToastObject<Data>")
        val root = convert(directory, module, "Root")
        assertContains(root, "var toast: ToastRootToastObject<*>\n")
        assertContains(plainObject(root, "ToastRootState"), "val swipeDirection: ToastRootSwipeDirection?")
        val provider = convert(directory, module, "Provider")
        assertContains(provider, "var toastManager: ToastManager<*>?")
        assertContains(provider, "var timeout: Int?")
        assertContains(provider, "var limit: Int?")

        val positioner = convert(directory, module, "Positioner")
        val declarations = compact(positioner).replace("Props :", "Props:")
        val shared = interfaceBody(declarations, "external interface ToastPositionerSharedProps: BaseUiDivProps")
        assertContains(shared, "var anchor: web.dom.Element?")
        assertContains(shared, "var side: Side?")
        assertContains(shared, "var align: Align?")
        assertContains(shared, "var arrowPadding: Double?")
        assertFalse("toast:" in shared)
        assertContains(declarations, "external interface ToastManagerPositionerProps: ToastPositionerSharedProps")
        val component = interfaceBody(declarations, "external interface ToastPositionerProps: ToastPositionerSharedProps")
        assertEquals("var toast: ToastObject<*>", component.trim())
        assertEquals(1, Regex("var toast:").findAll(positioner).count())
        assertFalse("UseAnchorPositioningSharedParameters" in positioner)
        assertContains(plainObject(positioner, "ToastPositionerState"), "val anchorHidden: Boolean")
        val helpers = baseUiStateHelpers("ToastPositioner", positioner)
        for (property in listOf("className", "style", "render"))
            assertContains(helpers, "fun ToastPositionerSharedProps.$property(")
        assertContains(helpers, "state: ToastPositionerState")
    }

    @Test
    fun rejectsChangedOperationsAndCallbacksBeforeErasingTheirGenericParameters() = withToast { directory, module, _ ->
        for (file in listOf(MANAGER, HOOK)) {
            drift(
                directory, module, file,
                "Data extends object = any>()" to "Data = any>()",
                "ToastManagerAddOptions<T>" to "ToastManagerAddOptions<any>",
                "prevToast: ToastObject<T>" to "prevToast: ToastObject<Data>",
                "=> ToastManagerUpdateOptions<T>" to "=> ToastObject<T>",
                "Promise<Value>, options" to "Promise<Data>, options",
                "ToastManagerPromiseOptions<Value, T>" to "ToastManagerPromiseOptions<T, Value>",
                "=> Promise<Value>" to "=> Promise<any>",
            )
        }
        drift(
            directory, module, MANAGER,
            "' subscribe'" to "'subscribe'",
            "id?: string" to "id: string",
            "options: any" to "options: Data",
            "'update' | 'promise'" to "'update'",
        )
        drift(
            directory, module, HOOK,
            "toasts: ToastObject<Data>[]" to "toasts: ToastObject<any>[]",
            "toastId?: string" to "toastId?: number",
            "loading: string" to "loading: (() => string) | string",
            "result: Value" to "result: Data",
            "error: any" to "error: Error",
            "=> string | ToastManagerUpdateOptions<Data>" to "=> Promise<string>",
        )
    }

    @Test
    fun rejectsChangesToProjectedFieldsUtilitySelectionsAndComponentTypes() = withToast { directory, module, _ ->
        drift(
            directory, module, HOOK,
            "data?: Data" to "data?: unknown",
            "id: string;" to "id?: string;",
            "id?: string | undefined;" to "id: string;",
            "React.ComponentPropsWithoutRef<'button'>" to "React.ComponentPropsWithRef<'button'>",
            "priority?: 'low' | 'high'" to "priority?: string",
            "'starting' | 'ending'" to "'starting' | 'ending' | 'idle'",
            "'animation' | 'height'" to "'transitionStatus' | 'height'",
            "'height' | 'transitionStatus'" to "'height'",
            "Partial<Omit<ToastObject<Data>" to "Required<Omit<ToastObject<Data>",
            "'anchor' | 'toast'" to "'anchor'",
            "anchor?: Element" to "anchor?: HTMLElement",
            "timeout?: number" to "readonly timeout?: number",
            "data?: Data | undefined;" to "data?: Data | undefined; newField?: number;",
            "id: string;\n  ref?:" to "id: string; ref?:",
        )
        drift(
            directory, module, ROOT,
            "ToastObjectType<Data>" to "ToastObjectType<any>",
            "toast: ToastRootToastObject<any>" to "toast?: ToastRootToastObject<any>",
            " = ToastRootToastObject<Data>" to " = ToastRootToastObject<any>",
        )
        drift(
            directory, module, POSITIONER,
            "'side' | 'anchor'" to "'side'",
            "anchor?: Element" to "anchor?: HTMLElement",
            "toast: ToastObject<any>" to "toast?: ToastObject<any>",
        )
        drift(
            directory, module, PROVIDER,
            "toastManager?: ToastManager" to "toastManager?: any",
            "limit?: number" to "limit?: string",
        )
        drift(directory, module, ANCHOR, "alignOffset?: number" to "alignOffset?: string")
    }

    @Test
    fun rejectsMissingTypeReexportsAndRenamedOrDuplicateParts() = withToast { directory, module, _ ->
        drift(
            directory, module, "toast/index.d.ts",
            "export type * from \"./root/ToastRoot.js\";" to "",
            "export type * from \"./useToastManager.js\";" to "",
            "export type * from \"./createToastManager.js\";" to "",
        )
        drift(
            directory, module, "toast/index.parts.d.ts",
            "export { createToastManager }" to "export type { createToastManager }",
            "ToastArrow as Arrow" to "ToastArrow as Indicator",
            "export { ToastArrow" to "export * from \"./unknown.js\";\nexport { ToastArrow",
        )
        for (name in listOf("Positioner", "createToastManager", "useToastManager")) {
            val part = module.parts.single { it.alias == name }
            for (parts in listOf(module.parts - part, module.parts + part, module.parts - part + part.copy(alias = "Other")))
                assertFailsWith<IllegalArgumentException>(name) {
                    baseUiToastDeclarations(listOf(module.copy(parts = parts)), directory)
                }
        }
    }

    @Test
    fun acceptsTheInstalledContractsAndGeneratesAllElevenImmutablePartStatesWhenDependenciesArePresent() {
        val directory = listOf(File("build/js/node_modules/@base-ui/react"), File("../build/js/node_modules/@base-ui/react"))
            .firstOrNull(File::isDirectory) ?: return
        val module = baseUiModules(directory, setOf("toast")).single()
        val types = baseUiToastDeclarations(listOf(module), directory)
        assertTrue(types.any { it.first == "ToastRootToastObject" })
        for (part in components) {
            val body = convert(directory, module, part)
            val state = "Toast${part}State"
            assertContains(body, "@JsPlainObject\nexternal interface $state")
            if (part !in setOf("Portal", "Provider"))
                assertTrue(fields(plainObject(body, state)).isNotEmpty(), state)
        }
    }

    private fun convert(directory: File, module: BaseUiModule, alias: String): String {
        val part = module.parts.single { it.alias == alias }
        val aliases = buildBaseUiAliases(module.parts.map { it.file }, listOf(module))
        val knownTypes = mapOf("TransitionStatus" to "TransitionStatus?", "Side" to "Side") +
                baseUiToastKnownTypes(part.declaredName)
        return convertDefinitions(
            definitionFile = part.file,
            typesOnly = true,
            keepEmptyBodyParents = true,
            collapseMemberValueObjects = true,
            nullableUndefined = true,
            knownTypes = knownTypes,
            jsPlainObject = { it == "${part.declaredName}State" },
            preprocess = { adaptBaseUiContent(adaptBaseUiToastPart(it, part.declaredName, directory), aliases, knownTypes) },
        ).main
    }

    private fun compact(source: String): String = source.trim().replace(Regex("""\s+"""), " ")
        .replace("( ", "(").replace(", )", ")")

    private fun interfaceBody(source: String, header: String): String {
        assertContains(source, "$header {")
        return source.substringAfter("$header {").substringBefore('}')
    }

    private fun plainObject(source: String, signature: String): String =
        interfaceBody(source, "@JsPlainObject\nexternal interface $signature").also {
            assertFalse("var " in it, signature)
        }

    private fun fields(body: String): Set<String> =
        body.lineSequence().map(String::trim).filter { it.startsWith("val ") }.toSet()

    private fun assertUnion(source: String, name: String, vararg values: String) {
        val union = interfaceBody(source, "sealed /* union */\nexternal interface $name")
        val literals = Regex("""@JsValue\("([^"]+)"\)""").findAll(union).map { it.groupValues[1] }
        assertEquals(values.toList(), literals.toList(), name)
    }

    private fun drift(directory: File, module: BaseUiModule, path: String, vararg changes: Pair<String, String>) {
        val file = directory.resolve(path)
        val original = file.readText()
        for ((before, after) in changes) {
            require(before in original) { "Missing fixture text: $before" }
            file.writeText(original.replace(before, after))
            assertFailsWith<IllegalArgumentException>("$path: $before -> $after") {
                baseUiToastDeclarations(listOf(module), directory)
            }
        }
        file.writeText(original)
    }

    private fun withToast(test: (File, BaseUiModule, String) -> Unit) {
        val directory = createTempDirectory("base-ui-toast-").toFile()
        try {
            val parts = components.associate { "Toast$it as $it" to "./${it.lowercase()}/Toast$it" } +
                    functions.associateWith { "./$it" }
            val toast = directory.resolve("toast").apply { mkdirs() }
            toast.resolve("index.d.ts").writeText(
                "export * as Toast from \"./index.parts.js\";\n" +
                        parts.values.joinToString("\n") { "export type * from \"$it.js\";" },
            )
            toast.resolve("index.parts.d.ts").writeText(parts.entries.joinToString("\n") { (name, path) ->
                "export { $name } from \"$path.js\";"
            })
            for (alias in components) {
                val file = toast.resolve("${alias.lowercase()}/Toast$alias.d.ts")
                file.parentFile.mkdirs()
                file.writeText("export interface Toast${alias}Props {}\n")
            }
            for ((path, source) in fixtures) {
                directory.resolve(path).apply {
                    parentFile.mkdirs()
                    writeText(source.trimIndent())
                }
            }
            val module = baseUiModules(directory, setOf("toast")).single()
            val declarations = baseUiToastDeclarations(listOf(module), directory)
            val types = declarations.joinToString("\n") { it.second }
            test(directory, module, types.lines().joinToString("\n") { it.trimStart() })
        } finally {
            directory.deleteRecursively()
        }
    }

    private companion object {
        val components = listOf(
            "Provider", "Viewport", "Root", "Content", "Description", "Title", "Close", "Action", "Portal", "Positioner", "Arrow",
        )
        val functions = listOf("useToastManager", "createToastManager")

        const val MANAGER = "toast/createToastManager.d.ts"
        const val HOOK = "toast/useToastManager.d.ts"
        const val ROOT = "toast/root/ToastRoot.d.ts"
        const val POSITIONER = "toast/positioner/ToastPositioner.d.ts"
        const val PROVIDER = "toast/provider/ToastProvider.d.ts"
        const val ANCHOR = "internals/useAnchorPositioning.d.ts"

        // @base-ui/react 1.9.0 declarations with documentation and unrelated positioning types removed.
        val fixtures = mapOf(
            MANAGER to """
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
                  action: 'add' | 'close' | 'update' | 'promise';
                  options: any;
                }
            """,
            HOOK to """
                import * as React from 'react';
                import type { ToastPositionerProps } from "./positioner/ToastPositioner.js";
                export declare function useToastManager<Data extends object = any>(): UseToastManagerReturnValue<Data>;
                export interface ToastObject<Data extends object> {
                  id: string;
                  ref?: React.RefObject<HTMLElement | null> | undefined;
                  title?: React.ReactNode;
                  type?: string | undefined;
                  description?: React.ReactNode;
                  timeout?: number | undefined;
                  priority?: 'low' | 'high' | undefined;
                  transitionStatus?: 'starting' | 'ending' | undefined;
                  updateKey?: number | undefined;
                  limited?: boolean | undefined;
                  height?: number | undefined;
                  onClose?: (() => void) | undefined;
                  onRemove?: (() => void) | undefined;
                  actionProps?: React.ComponentPropsWithoutRef<'button'> | undefined;
                  positionerProps?: ToastManagerPositionerProps | undefined;
                  data?: Data | undefined;
                }
                export interface ToastManagerPositionerProps extends Omit<ToastPositionerProps, 'anchor' | 'toast'> {
                  anchor?: Element | null | undefined;
                }
                export interface UseToastManagerReturnValue<Data extends object = any> {
                  toasts: ToastObject<Data>[];
                  add: <T extends Data = Data>(options: ToastManagerAddOptions<T>) => string;
                  close: (toastId?: string) => void;
                  update: <T extends Data = Data>(toastId: string, options: ToastManagerUpdateOptions<T> | ((prevToast: ToastObject<T>) => ToastManagerUpdateOptions<T>)) => void;
                  promise: <Value, T extends Data = Data>(promise: Promise<Value>, options: ToastManagerPromiseOptions<Value, T>) => Promise<Value>;
                }
                export interface ToastManagerAddOptions<Data extends object> extends Omit<ToastObject<Data>, 'id' | 'animation' | 'height' | 'ref' | 'limited' | 'updateKey'> {
                  id?: string | undefined;
                }
                export interface ToastManagerUpdateOptions<Data extends object> extends Partial<Omit<ToastObject<Data>, 'id' | 'ref' | 'height' | 'transitionStatus' | 'limited' | 'updateKey'>> {}
                export interface ToastManagerPromiseOptions<Value, Data extends object> {
                  loading: string | ToastManagerUpdateOptions<Data>;
                  success: string | ToastManagerUpdateOptions<Data> | ((result: Value) => string | ToastManagerUpdateOptions<Data>);
                  error: string | ToastManagerUpdateOptions<Data> | ((error: any) => string | ToastManagerUpdateOptions<Data>);
                }
            """,
            ROOT to """
                import * as React from 'react';
                import type { BaseUIComponentProps } from "../../internals/types.js";
                import type { ToastObject as ToastObjectType } from "../useToastManager.js";
                import type { TransitionStatus } from "../../internals/useTransitionStatus.js";
                import type { StateAttributesMapping } from "../../internals/getStateAttributesProps.js";
                export declare const toastRootStateAttributesMapping: StateAttributesMapping<ToastRootState>;
                export declare const ToastRoot: React.ForwardRefExoticComponent<Omit<ToastRootProps, "ref"> & React.RefAttributes<HTMLDivElement>>;
                export type ToastRootToastObject<Data extends object = any> = ToastObjectType<Data>;
                export interface ToastRootState {
                  transitionStatus: TransitionStatus;
                  expanded: boolean;
                  limited: boolean;
                  type: string | undefined;
                  swiping: boolean;
                  swipeDirection: 'up' | 'down' | 'left' | 'right' | undefined;
                }
                export interface ToastRootProps extends BaseUIComponentProps<'div', ToastRootState> {
                  toast: ToastRootToastObject<any>;
                  swipeDirection?: 'up' | 'down' | 'left' | 'right' | ('up' | 'down' | 'left' | 'right')[] | undefined;
                }
                export declare namespace ToastRoot {
                  type ToastObject<Data extends object = any> = ToastRootToastObject<Data>;
                  type State = ToastRootState;
                  type Props = ToastRootProps;
                }
            """,
            POSITIONER to """
                import * as React from 'react';
                import type { Side, Align, UseAnchorPositioningSharedParameters } from "../../internals/useAnchorPositioning.js";
                import type { BaseUIComponentProps } from "../../internals/types.js";
                import type { ToastObject } from "../useToastManager.js";
                export declare const ToastPositioner: React.ForwardRefExoticComponent<Omit<ToastPositionerProps, "ref"> & React.RefAttributes<HTMLDivElement>>;
                export interface ToastPositionerState {
                  side: Side;
                  align: Align;
                  anchorHidden: boolean;
                }
                export interface ToastPositionerProps extends BaseUIComponentProps<'div', ToastPositionerState>, Omit<UseAnchorPositioningSharedParameters, 'side' | 'anchor'> {
                  anchor?: Element | null | undefined;
                  side?: Side | undefined;
                  toast: ToastObject<any>;
                }
                export declare namespace ToastPositioner {
                  type State = ToastPositionerState;
                  type Props = ToastPositionerProps;
                }
            """,
            PROVIDER to """
                import * as React from 'react';
                import type { ToastManager } from "../createToastManager.js";
                export declare const ToastProvider: React.FC<ToastProvider.Props>;
                export interface ToastProviderState {}
                export interface ToastProviderProps {
                  children?: React.ReactNode;
                  timeout?: number | undefined;
                  limit?: number | undefined;
                  toastManager?: ToastManager | undefined;
                }
                export declare namespace ToastProvider {
                  type State = ToastProviderState;
                  type Props = ToastProviderProps;
                }
            """,
            ANCHOR to """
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
