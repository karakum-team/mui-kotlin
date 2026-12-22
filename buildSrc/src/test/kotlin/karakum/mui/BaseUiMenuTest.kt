package karakum.mui

import java.io.File
import kotlin.io.path.createTempDirectory
import kotlin.test.*

class BaseUiMenuTest {
    @Test
    fun exposesBothHandleExportsAlongsideThePublicComponents() = withMenu { directory, module ->
        val types = baseUiPopupDeclarations(listOf(module), directory).joinToString("\n") { it.second }
        assertContains(types, "typealias MenuHandle<Payload> = Menu.Handle<Payload>")
        assertContains(types, "@JsPlainObject\nexternal interface PayloadChildRenderParams<Payload>")
        assertContains(types, "val payload: Payload?")
        assertContains(types, "typealias PayloadChildRenderFunction<P> = (arg: PayloadChildRenderParams<P>) -> react.ReactNode?")
        assertTrue(runtimeDeclarations(types).isEmpty())

        val declared = setOf("MenuRootProps", "MenuTriggerProps", "MenuSubmenuRootProps")
        val diagnostics = mutableListOf<String>()
        val namespace = assertNotNull(baseUiNamespaceObject(module, declared, diagnostics::add))
        assertTrue(diagnostics.isEmpty())
        assertFalse("Omitted" in namespace)
        assertContains(namespace, "val Root: react.FC<MenuRootProps<*>>")
        assertContains(namespace, "val Trigger: react.FC<MenuTriggerProps<*>>")
        assertContains(namespace, "val SubmenuRoot: react.FC<MenuSubmenuRootProps>")
        assertContains(namespace, "class Handle<Payload>() {")
        assertContains(namespace, "fun open(triggerId: String)")
        assertContains(namespace, "fun close()")
        assertContains(namespace, "val isOpen: Boolean")
        assertContains(namespace, "fun <Payload> createHandle(): MenuHandle<Payload>")
        assertEquals(
            listOf("Root", "SubmenuRoot", "Trigger", "Handle", "createHandle"),
            runtimeDeclarations(namespace).single().members,
        )
    }

    @Test
    fun anchoredPopupsShareOnlyOneCallbackDeclaration() = withMenu { directory, menu ->
        val tooltip = directory.tooltipFixture()
        val previewCard = directory.previewCardFixture()
        val popover = directory.popoverFixture()
        val combined = baseUiPopupDeclarations(listOf(menu, tooltip, previewCard, popover), directory)
        assertEquals(listOf("PayloadChildRenderFunction", "Menu.types", "Tooltip.types", "PreviewCard.types", "Popover.types"), combined.map { it.first })
        assertEquals(1, combined.count { "typealias PayloadChildRenderFunction" in it.second })
        assertEquals("typealias MenuHandle<Payload> = Menu.Handle<Payload>", combined[1].second)
        assertEquals("typealias TooltipHandle<Payload> = Tooltip.Handle<Payload>", combined[2].second)
        assertEquals("typealias PreviewCardHandle<Payload> = PreviewCard.Handle<Payload>", combined[3].second)
        assertEquals("typealias PopoverHandle<Payload> = Popover.Handle<Payload>", combined[4].second)
        assertTrue(baseUiPopupDeclarations(listOf(BaseUiModule("dialog", "Dialog", emptyList())), directory).isEmpty())
    }

    @Test
    fun preservesPayloadAndChildrenOnBothPropsAndTheTriggerStateHelpers() = withMenu { directory, module ->
        val aliases = buildBaseUiAliases(module.parts.map { it.file }.distinct(), listOf(module))
        fun convert(path: String) = convertDefinitions(
            definitionFile = directory.resolve(path),
            typesOnly = true,
            keepEmptyBodyParents = true,
            knownTypes = BASE_UI_MENU_KNOWN_TYPES,
            preprocess = { adaptBaseUiContent(it, aliases, emptyMap()) },
        ).main

        val root = convert(ROOT)
        val trigger = convert(TRIGGER)
        assertContains(root, "external interface MenuRootProps<Payload>")
        assertContains(trigger, "external interface MenuTriggerProps<Payload>")
        for (props in listOf(root, trigger)) {
            assertContains(props, "react.PropsWithChildren")
            assertContains(props, "var handle: MenuHandle<Payload>?")
        }
        assertContains(trigger, "var payload: Payload?")
        val helpers = baseUiStateHelpers("MenuTrigger", trigger)
        for (name in listOf("className", "style", "render"))
            assertContains(helpers, "fun <Payload> MenuTriggerProps<Payload>.$name(")
        val callback = baseUiPopupChildrenHelper("MenuRoot")
        assertContains(callback, "fun <P> MenuRootProps<P>.children(")
        assertContains(callback, "block: PayloadChildRenderFunction<P>")
        assertContains(callback, "children = unsafeCast(block)")
        for (part in listOf("MenuTrigger", "MenuSubmenuRoot", "ContextMenuRoot", "TooltipTrigger", "PreviewCardTrigger"))
            assertEquals("", baseUiPopupChildrenHelper(part))
    }

    @Test
    fun submenuKeepsInheritedPropsAndItsOwnOverridesExactlyOnce() = withMenu { directory, _ ->
        val root = directory.resolve(ROOT).readText()
        val submenu = directory.resolve(SUBMENU).readText()
        val adapted = adaptBaseUiMenuSubmenuRoot(submenu, root)
        for (absent in listOf("extends Omit", "handle?", "triggerId?", "defaultTriggerId?", "modal?", "Payload"))
            assertFalse(absent in adapted)
        assertContains(adapted, "defaultOpen?: boolean | undefined;")
        assertContains(adapted, "eventDetails: MenuSubmenuRoot.ChangeEventDetails")
        assertContains(adapted, "children?: React.ReactNode;")
        for (member in listOf("closeParentOnEsc", "onOpenChange", "children"))
            assertEquals(1, Regex("""$member\?:""").findAll(adapted).count())
        for (changed in listOf(
            submenu.replace("'modal' | ", ""),
            submenu.replace("closeParentOnEsc?: boolean", "closeParentOnEsc?: number"),
            submenu.replace("children?: React.ReactNode", "children?: string"),
        )) {
            assertFailsWith<IllegalArgumentException> { adaptBaseUiMenuSubmenuRoot(changed, root) }
        }
        assertFailsWith<IllegalArgumentException> {
            adaptBaseUiMenuSubmenuRoot(submenu, root.replace("modal?:", "other?:"))
        }
    }

    @Test
    fun rejectsMissingDuplicatedRenamedAndRedirectedMenuExports() = withMenu { directory, module ->
        for (part in module.parts) {
            val remaining = module.parts - part
            for (changed in listOf(
                remaining,
                module.parts + part,
                remaining + part.copy(alias = "Other"),
                remaining + part.copy(declaredName = "Other"),
                remaining + part.copy(file = part.file.resolveSibling("Other.d.ts")),
            )) {
                assertFailsWith<IllegalArgumentException>(part.alias) {
                    baseUiPopupDeclarations(listOf(module.copy(parts = changed)), directory)
                }
            }
        }
    }

    @Test
    fun rejectsDriftInTheHandleCallbackAndPropsContracts() = withMenu { directory, module ->
        fun reject(path: String, vararg changes: Pair<String, String>) {
            val file = directory.resolve(path)
            val source = file.readText()
            for ((before, after) in changes) {
                require(before in source)
                file.writeText(source.replace(before, after))
                assertFailsWith<IllegalArgumentException>(before) { baseUiPopupDeclarations(listOf(module), directory) }
            }
            file.writeText(source)
        }
        reject(
            HANDLE,
            "constructor()" to "constructor(id: string)",
            "triggerId: string" to "triggerId: string | null",
            "close(): void;" to "",
            "get isOpen()" to "isOpen",
            "createMenuHandle<Payload>(): MenuHandle<Payload>" to "createMenuHandle<Payload>(): MenuHandle<any>",
        )
        reject(ROOT, "handle?: MenuHandle<Payload>" to "handle?: MenuHandle<string>", " | PayloadChildRenderFunction<Payload>" to "")
        reject(TRIGGER, "payload?: Payload" to "payload?: unknown", "MenuTriggerProps<Payload>" to "MenuTriggerProps<any>")
        reject(CALLBACK, "payload: Payload | undefined" to "payload: Payload", "=> React.ReactNode" to "=> string")
        reject("utils/popups/index.d.ts", "popupStoreUtils" to "other")
    }

    private fun withMenu(block: (File, BaseUiModule) -> Unit) {
        val directory = createTempDirectory("base-ui-menu-").toFile()
        fun source(path: String, content: String) {
            val file = directory.resolve(path)
            file.parentFile.mkdirs()
            file.writeText(content.trimIndent())
        }
        try {
            source("menu/index.d.ts", """export * as Menu from "./index.parts.js";""")
            source(
                "menu/index.parts.d.ts", """
                export { MenuRoot as Root } from "./root/MenuRoot.js";
                export { MenuTrigger as Trigger } from "./trigger/MenuTrigger.js";
                export { MenuHandle as Handle, createMenuHandle as createHandle } from "./store/MenuHandle.js";
                export { MenuSubmenuRoot as SubmenuRoot } from "./submenu-root/MenuSubmenuRoot.js";
            """
            )
            source(
                HANDLE, """
                import type { MenuStore, MenuHandleStore } from "./MenuStore.js";
                import { BasePopupHandle } from "../../utils/popups/popupHandle.js";
                export declare class MenuHandle<Payload> extends BasePopupHandle<MenuHandleStore<Payload>, MenuStore<Payload>> {
                  constructor();
                  /** Open at this trigger. */
                  open(triggerId: string): void;
                  close(): void;
                  get isOpen(): boolean;
                }
                export declare function createMenuHandle<Payload>(): MenuHandle<Payload>;
            """
            )
            source("utils/popups/index.d.ts", """export * from "./popupStoreUtils.js";""")
            source(
                CALLBACK, """
                export type PayloadChildRenderFunction<Payload> = (arg: {
                  payload: Payload | undefined;
                }) => React.ReactNode;
            """
            )
            source(
                ROOT, """
                import type { MenuHandle } from "../store/MenuHandle.js";
                import type { PayloadChildRenderFunction } from "../../utils/popups/index.js";
                export declare function MenuRoot<Payload>(props: MenuRoot.Props<Payload>): React.JSX.Element;
                export interface MenuRootProps<Payload = unknown> {
                  defaultOpen?: boolean | undefined;
                  modal?: boolean | undefined;
                  onOpenChange?: ((open: boolean, eventDetails: MenuRoot.ChangeEventDetails) => void) | undefined;
                  closeParentOnEsc?: boolean | undefined;
                  triggerId?: string | null | undefined;
                  defaultTriggerId?: string | null | undefined;
                  handle?: MenuHandle<Payload> | undefined;
                  children?: React.ReactNode | PayloadChildRenderFunction<Payload>;
                }
                export declare namespace MenuRoot {
                  type Props<Payload = unknown> = MenuRootProps<Payload>;
                  type ChangeEventDetails = MenuRootChangeEventDetails;
                }
            """
            )
            source(
                TRIGGER, """
                import type { MenuHandle } from "../store/MenuHandle.js";
                export declare const MenuTrigger: MenuTrigger;
                export interface MenuTrigger {
                  <Payload>(componentProps: MenuTriggerProps<Payload> & React.RefAttributes<HTMLElement>): React.JSX.Element;
                }
                export interface MenuTriggerProps<Payload = unknown> extends NativeButtonProps, BaseUIComponentProps<'button', MenuTriggerState> {
                  children?: React.ReactNode;
                  handle?: MenuHandle<Payload> | undefined;
                  payload?: Payload | undefined;
                }
                export interface MenuTriggerState {
                  open: boolean;
                }
                export declare namespace MenuTrigger {
                  type Props<Payload = unknown> = MenuTriggerProps<Payload>;
                  type State = MenuTriggerState;
                }
            """
            )
            source(
                SUBMENU, """
                export interface MenuSubmenuRootProps extends Omit<MenuRoot.Props, 'modal' | 'openOnHover' | 'onOpenChange' | 'handle' | 'triggerId' | 'defaultTriggerId' | 'children'> {
                  onOpenChange?: ((open: boolean, eventDetails: MenuSubmenuRoot.ChangeEventDetails) => void) | undefined;
                  closeParentOnEsc?: boolean | undefined;
                  children?: React.ReactNode;
                }
            """
            )
            block(directory, baseUiModules(directory, setOf("menu")).single())
        } finally {
            directory.deleteRecursively()
        }
    }

    private companion object {
        const val ROOT = "menu/root/MenuRoot.d.ts"
        const val TRIGGER = "menu/trigger/MenuTrigger.d.ts"
        const val SUBMENU = "menu/submenu-root/MenuSubmenuRoot.d.ts"
        const val HANDLE = "menu/store/MenuHandle.d.ts"
        const val CALLBACK = "utils/popups/popupStoreUtils.d.ts"
    }
}
