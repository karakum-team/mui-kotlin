package karakum.mui

import java.io.File
import kotlin.io.path.createTempDirectory
import kotlin.test.*

class BaseUiDialogTest {
    @Test
    fun exportsTheDialogHandleAndBothBrandedSubclasses() = withFamily { directory, modules ->
        val types = baseUiPopupDeclarations(modules, directory)
        assertEquals(
            listOf("PayloadChildRenderFunction", "Dialog.types", "AlertDialog.types", "Drawer.types"),
            types.map { it.first },
        )
        assertTrue(runtimeDeclarations(types.joinToString("\n") { it.second }).isEmpty())
        for (module in modules) {
            val name = module.namespace!!
            val props = module.parts.filter { it.alias !in setOf("Handle", "createHandle") }
                .map { "${it.declaredName}Props" }.toSet()
            val namespace = assertNotNull(baseUiNamespaceObject(module, props) { fail(it) })
            val parts = if (name == "Drawer") {
                listOf("Backdrop", "Close", "Content", "Description", "Indent", "IndentBackground", "Popup", "Portal",
                    "Provider", "Root", "SwipeArea", "Title", "Trigger", "Viewport", "VirtualKeyboardProvider")
            } else {
                listOf("Backdrop", "Close", "Description", "Popup", "Portal", "Root", "Title", "Trigger", "Viewport")
            }
            // The class is a namespace export. Its instance methods and isOpen are not.
            assertEquals(parts + listOf("Handle", "createHandle"), runtimeDeclarations(namespace).single().members)
            assertContains(namespace, "val Root: react.FC<${name}RootProps<*>>")
            assertContains(namespace, "val Trigger: react.FC<${name}TriggerProps<*>>")
            assertContains(namespace, "fun <Payload> createHandle(): ${name}Handle<Payload>")
            when (name) {
                "Dialog" -> {
                    assertContains(namespace, "open class Handle<Payload>()")
                    assertContains(namespace, "fun open(triggerId: String?)")
                    assertContains(namespace, "fun openWithPayload(payload: Payload)")
                    assertContains(namespace, "fun close()")
                    assertContains(namespace, "val isOpen: Boolean")
                }
                else -> {
                    assertContains(namespace.replace(" : ", ": "), "class Handle<Payload>(): Dialog.Handle<Payload>")
                    assertFalse("fun open(" in namespace)
                }
            }
            if (name == "AlertDialog") assertContains(namespace, "val Popup: react.FC<DialogPopupProps>")
            if (name == "Drawer") assertContains(namespace, "val SwipeArea: react.FC<DrawerSwipeAreaProps>")
        }
    }

    @Test
    fun preservesPayloadOnRootsButtonsAndStateHelpers() = withFamily { directory, modules ->
        val aliases = buildBaseUiAliases(modules.flatMap { module ->
            module.parts.filter { it.alias in setOf("Root", "Trigger") }.map { it.file }
        }, modules)
        for (module in modules) {
            val name = module.namespace!!
            val known = when (name) {
                "Drawer" -> BASE_UI_DRAWER_KNOWN_TYPES
                else -> mapOf("React.RefObject<${name}RootActions | null>" to "react.RefObject<${name}RootActions>")
            }
            fun convert(part: String) = convertDefinitions(
                definitionFile = module.parts.single { it.alias == part }.file,
                typesOnly = true,
                keepEmptyBodyParents = true,
                knownTypes = known + baseUiPopupKnownTypes(name),
                jsPlainObject = { it == "$name${part}State" },
                preprocess = {
                    val content = when ("$name$part") {
                        "AlertDialogRoot" -> adaptBaseUiAlertDialogRoot(it, directory.resolve("dialog/root/DialogRoot.d.ts").readText())
                        "AlertDialogTrigger" -> adaptBaseUiAlertDialogTrigger(it, directory.resolve("dialog/trigger/DialogTrigger.d.ts").readText())
                        else -> it
                    }
                    adaptBaseUiContent(content, aliases, known)
                },
            ).main

            val root = convert("Root")
            assertContains(root, "external interface ${name}RootProps<Payload>")
            assertContains(root, "react.PropsWithChildren")
            assertContains(root, "var actionsRef: react.RefObject<${name}RootActions>?")
            assertContains(root, "var handle: ${name}Handle<Payload>?")
            assertContains(root, "var children: react.ReactNode?")
            if (name == "Drawer") assertContains(root, "var swipeDirection: DrawerSwipeDirection?")
            val children = baseUiPopupChildrenHelper("${name}Root")
            assertContains(children, "fun <P> ${name}RootProps<P>.children(")
            assertContains(children, "block: PayloadChildRenderFunction<P>")
            assertContains(children, "children = unsafeCast(block)")
            assertEquals("", baseUiPopupChildrenHelper("${name}Trigger"))

            val trigger = convert("Trigger")
            assertContains(
                trigger.replace(Regex("""\s+"""), " "),
                "external interface ${name}TriggerProps<Payload>: NativeButtonProps, BaseUiButtonProps",
            )
            assertContains(trigger, "var handle: ${name}Handle<Payload>?")
            assertEquals(1, trigger.lines().count { "var handle:" in it })
            assertContains(trigger, "var payload: Payload?")
            assertContains(trigger, "var id: ElementId?")
            assertContains(trigger, "@JsPlainObject\nexternal interface ${name}TriggerState")
            if (name == "AlertDialog") {
                assertContains(trigger, "external interface AlertDialogTriggerState : DialogTriggerState")
                assertFalse(Regex("""\bDialogTriggerProps\b""").containsMatchIn(trigger))
            }
            val helpers = baseUiStateHelpers("${name}Trigger", trigger)
            for (helper in listOf("className", "style", "render")) {
                assertContains(helpers, "fun <Payload> ${name}TriggerProps<Payload>.$helper(")
            }
            val state = if (name == "AlertDialog") "DialogTriggerState" else "${name}TriggerState"
            assertContains(helpers, "block: (props: react.dom.html.HTMLAttributes<web.html.HTMLElement>, state: $state) -> react.ReactElement<*>")
        }
        assertEquals("", baseUiPopupChildrenHelper("DrawerSwipeArea"))
    }

    @Test
    fun rejectsMissingDuplicateAndRedirectedExports() = withFamily { directory, modules ->
        for (module in modules) {
            fun reject(changed: BaseUiModule) {
                assertFailsWith<IllegalArgumentException> {
                    baseUiPopupDeclarations(modules - module + changed, directory)
                }
            }
            reject(module.copy(namespace = "Other"))
            for (part in module.parts.filter { it.alias in setOf("Root", "Trigger", "Handle", "createHandle") }) {
                val rest = module.parts - part
                reject(module.copy(parts = rest))
                reject(module.copy(parts = module.parts + part))
                reject(module.copy(parts = rest + part.copy(declaredName = "Other")))
                reject(module.copy(parts = rest + part.copy(file = directory.resolve("Other.d.ts"))))
            }
        }
    }

    @Test
    fun rejectsHandleAndPayloadContractDrift() = withFamily { directory, modules ->
        fun reject(path: String, vararg changes: Pair<String, String>) {
            val file = directory.resolve(path)
            val source = file.readText()
            for ((before, after) in changes) {
                require(before in source)
                file.writeText(source.replace(before, after))
                assertFailsWith<IllegalArgumentException>("$path: $before") { baseUiPopupDeclarations(modules, directory) }
            }
            file.writeText(source)
        }
        reject(
            "dialog/store/DialogHandle.d.ts",
            "triggerId: string | null" to "triggerId: string",
            "openWithPayload(payload: Payload)" to "openWithPayload(payload?: Payload)",
            "get isOpen()" to "isOpen",
            "createDialogHandle<Payload>()" to "createDialogHandle()",
        )
        reject("dialog/root/DialogRoot.d.ts", "DialogRoot.Props<Payload>" to "DialogRoot.Props<any>")
        reject("dialog/trigger/DialogTrigger.d.ts", "payload?: Payload" to "payload?: unknown")
        for (id in listOf("alert-dialog", "drawer")) {
            val name = if (id == "drawer") "Drawer" else "AlertDialog"
            reject(
                "$id/handle.d.ts",
                "extends DialogHandle<Payload>" to "extends DialogHandle<any>",
                "private readonly __${name.replaceFirstChar(Char::lowercase)}Brand;" to "",
                "(): ${name}Handle<Payload>" to "(): DialogHandle<Payload>",
            )
            reject("$id/root/${name}Root.d.ts", "handle?: ${name}Handle" to "handle?: DialogHandle")
            reject("$id/trigger/${name}Trigger.d.ts", "handle?: ${name}Handle" to "handle?: DialogHandle")
        }
        reject("alert-dialog/trigger/AlertDialogTrigger.d.ts", "componentProps: AlertDialogTriggerProps<Payload>" to "componentProps: DialogTriggerProps<Payload>")
        reject("drawer/root/DrawerRoot.d.ts", " | PayloadChildRenderFunction<Payload>" to "")
        reject("drawer/trigger/DrawerTrigger.d.ts", "React.RefAttributes<HTMLElement>" to "React.RefAttributes<HTMLAnchorElement>")
    }

    private fun withFamily(block: (File, List<BaseUiModule>) -> Unit) {
        val directory = createTempDirectory("base-ui-dialog-family-").toFile()
        try {
            block(directory, directory.dialogFamilyFixture())
        } finally {
            directory.deleteRecursively()
        }
    }
}

/** Minimal 1.9.0 declarations. Only Dialog owns the methods and the seven shared AlertDialog parts. */
internal fun File.dialogFamilyFixture(): List<BaseUiModule> {
    fun source(path: String, content: String) = resolve(path).apply {
        parentFile.mkdirs()
        writeText(content.trimIndent())
    }
    source("utils/popups/index.d.ts", """export * from "./popupStoreUtils.js";""")
    source("utils/popups/popupStoreUtils.d.ts", """
        export type PayloadChildRenderFunction<Payload> = (arg: { payload: Payload | undefined; }) => React.ReactNode;
    """)
    source("dialog/store/DialogHandle.d.ts", """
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
    """)
    source("alert-dialog/root/AlertDialogRoot.d.ts", """
        import type { DialogRoot } from "../../dialog/root/DialogRoot.js";
        import type { AlertDialogHandle } from "../handle.js";
        export declare function AlertDialogRoot<Payload>(props: AlertDialogRoot.Props<Payload>): React.JSX.Element;
        export interface AlertDialogRootProps<Payload = unknown> extends Omit<DialogRoot.Props<Payload>, 'modal' | 'disablePointerDismissal' | 'onOpenChange' | 'actionsRef' | 'handle'> {
          onOpenChange?: ((open: boolean, eventDetails: AlertDialogRoot.ChangeEventDetails) => void) | undefined;
          actionsRef?: React.RefObject<AlertDialogRoot.Actions | null> | undefined;
          handle?: AlertDialogHandle<Payload> | undefined;
        }
        export type AlertDialogRootActions = DialogRoot.Actions;
        export declare namespace AlertDialogRoot {
          type Props<Payload = unknown> = AlertDialogRootProps<Payload>;
          type Actions = AlertDialogRootActions;
          type ChangeEventDetails = AlertDialogRootChangeEventDetails;
        }
    """)
    source("alert-dialog/trigger/AlertDialogTrigger.d.ts", """
        import type { DialogTriggerProps, DialogTriggerState } from "../../dialog/trigger/DialogTrigger.js";
        import type { AlertDialogHandle } from "../handle.js";
        export declare const AlertDialogTrigger: AlertDialogTrigger;
        export interface AlertDialogTrigger {
          <Payload>(componentProps: AlertDialogTriggerProps<Payload>): React.JSX.Element;
        }
        export interface AlertDialogTriggerProps<Payload = unknown> extends Omit<DialogTriggerProps<Payload>, 'handle'> {
          handle?: AlertDialogHandle<Payload> | undefined;
        }
        export interface AlertDialogTriggerState extends DialogTriggerState {}
        export declare namespace AlertDialogTrigger {
          type Props<Payload = unknown> = AlertDialogTriggerProps<Payload>;
          type State = AlertDialogTriggerState;
        }
    """)
    val ids = mapOf("dialog" to "Dialog", "alert-dialog" to "AlertDialog", "drawer" to "Drawer")
    return ids.map { (id, name) ->
        val handlePath = if (name == "Dialog") "store/DialogHandle" else "handle"
        if (name != "Dialog") source("$id/handle.d.ts", """
            import { DialogHandle } from "../dialog/store/DialogHandle.js";
            export declare class ${name}Handle<Payload> extends DialogHandle<Payload> {
              private readonly __${name.replaceFirstChar(Char::lowercase)}Brand;
            }
            export declare function create${name}Handle<Payload>(): ${name}Handle<Payload>;
        """)
        if (name != "AlertDialog") {
            val root = if (name == "Dialog")
                "export declare const DialogRoot: <Payload>(props: DialogRoot.Props<Payload>) => React.JSX.Element;"
            else
                "export declare function DrawerRoot<Payload = unknown>(props: DrawerRoot.Props<Payload>): React.JSX.Element;"
            source("$id/root/${name}Root.d.ts", """
                import type { ${name}Handle } from "../$handlePath.js";
                import type { PayloadChildRenderFunction } from "../../utils/popups/index.js";
                $root
                export interface ${name}RootProps<Payload = unknown> {
                  modal?: boolean | 'trap-focus' | undefined;
                  onOpenChange?: ((open: boolean, eventDetails: ${name}Root.ChangeEventDetails) => void) | undefined;
                  disablePointerDismissal?: boolean | undefined;
                  actionsRef?: React.RefObject<${name}Root.Actions | null> | undefined;
                  handle?: ${name}Handle<Payload> | undefined;
                  /** Render a node or a payload callback. */
                  children?: React.ReactNode | PayloadChildRenderFunction<Payload>;
                  ${if (name == "Drawer") "swipeDirection?: DrawerSwipeDirection | undefined;" else "triggerId?: string | null | undefined;"}
                }
                export declare namespace ${name}Root {
                  type Props<Payload = unknown> = ${name}RootProps<Payload>;
                  type Actions = ${name}RootActions;
                  type ChangeEventDetails = ${name}RootChangeEventDetails;
                }
            """)
            source("$id/trigger/${name}Trigger.d.ts", """
                import type { ${name}Handle } from "../$handlePath.js";
                import type { BaseUIComponentProps, NativeButtonProps } from "../../internals/types.js";
                export declare const ${name}Trigger: ${name}Trigger;
                export interface ${name}Trigger {
                  <Payload>(componentProps: ${name}TriggerProps<Payload> & React.RefAttributes<HTMLElement>): React.JSX.Element;
                }
                export interface ${name}TriggerProps<Payload = unknown> extends NativeButtonProps, BaseUIComponentProps<'button', ${name}TriggerState> {
                  handle?: ${name}Handle<Payload> | undefined;
                  /** The trigger payload. */
                  payload?: Payload | undefined;
                  id?: string | undefined;
                }
                export interface ${name}TriggerState {
                  disabled: boolean;
                  open: boolean;
                }
                export declare namespace ${name}Trigger {
                  type Props<Payload = unknown> = ${name}TriggerProps<Payload>;
                  type State = ${name}TriggerState;
                }
            """)
        }

        val handle = resolve("$id/$handlePath.d.ts")
        val shared = listOf("Backdrop", "Close", "Description", "Popup", "Portal", "Title", "Viewport")
        val extra = listOf("Provider", "Indent", "IndentBackground", "Content", "SwipeArea", "VirtualKeyboardProvider")
        val components = if (name == "Drawer") shared + extra else shared
        val parts = components.map {
            val owner = if (name == "AlertDialog") "Dialog" else name
            BaseUiPart(it, "$owner$it", resolve("${owner.lowercase()}/$owner$it.d.ts"))
        }
        BaseUiModule(id, name, parts + listOf(
            BaseUiPart("Root", "${name}Root", resolve("$id/root/${name}Root.d.ts")),
            BaseUiPart("Trigger", "${name}Trigger", resolve("$id/trigger/${name}Trigger.d.ts")),
            BaseUiPart("Handle", "${name}Handle", handle),
            BaseUiPart("createHandle", "create${name}Handle", handle),
        ))
    }
}
