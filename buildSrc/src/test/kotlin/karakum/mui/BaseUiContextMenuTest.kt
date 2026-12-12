package karakum.mui

import java.io.File
import kotlin.io.path.createTempDirectory
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertEquals

class BaseUiContextMenuTest {
    @Test
    fun keepsContextMenuActionsRefTyped() {
        assertEquals(
            "react.RefObject<ContextMenuRootActions>",
            kotlinType(
                "React.RefObject<MenuRootActions | null> | undefined",
                knownTypes = baseUiRootActionsRefKnownTypes(
                    file = File("context-menu/root/ContextMenuRoot.d.ts"),
                    contextMenuRoot = File("context-menu/root/ContextMenuRoot.d.ts"),
                    navigationMenuRoot = File("navigation-menu/root/NavigationMenuRoot.d.ts"),
                ),
            ),
        )
    }

    @Test
    fun preservesContextMenuOmitAndReaddedDeprecatedProp() {
        val adapted = adaptBaseUiContextMenuRoot(contextMenuRoot, menuRootWithProps)

        assertFalse("extends Omit<" in adapted)
        for (omitted in listOf("handle", "triggerId", "defaultTriggerId", "modal")) {
            assertFalse(Regex("""(?m)^\s*$omitted\??:""").containsMatchIn(adapted))
        }
        assertContains(adapted, "defaultOpen?:")
        assertContains(adapted, "loopFocus?:")
        assertContains(adapted, "open?:")
        assertContains(adapted, "onOpenChangeComplete?:")
        assertContains(adapted, "actionsRef?:")
        assertContains(adapted, "Deprecated: This prop has no effect on Context Menu.")
        assertContains(adapted, "closeParentOnEsc?: boolean | undefined;")
        assertFalse("@ignore" in adapted)
        assertFalse("@deprecated" in adapted)
    }

    @Test
    fun emitsContextMenuRootActionsAlias() {
        assertEquals(
            "typealias ContextMenuRootActions = MenuRootActions",
            baseUiContextMenuTypeAliases(
                contextMenuRoot,
                aliases = mapOf("MenuRoot.Actions" to "MenuRootActions"),
                declaredTypes = setOf("MenuRootActions"),
            ),
        )
        assertFailsWith<IllegalArgumentException> {
            baseUiContextMenuTypeAliases(contextMenuRoot, aliases = emptyMap(), declaredTypes = emptySet())
        }
    }

    @Test
    fun resolvesMenuRootPropsUsedByContextMenuAcrossModules() {
        val tempDir = createTempDirectory("base-ui-context-menu-test").toFile()
        try {
            val menuRoot = tempDir.resolve("MenuRoot.d.ts").apply {
                writeText(
                    """
                    export declare namespace MenuRoot {
                      type Props<Payload = unknown> = MenuRootProps<Payload>;
                      type State = MenuRootState;
                      type Actions = MenuRootActions;
                      type ChangeEventDetails = MenuRootChangeEventDetails;
                      type ChangeEventReason = MenuRootChangeEventReason;
                    }
                    """.trimIndent()
                )
            }

            val menu = BaseUiModule(
                id = "menu",
                namespace = "Menu",
                parts = listOf(
                    BaseUiPart(
                        alias = "Root",
                        declaredName = "MenuRoot",
                        file = menuRoot,
                    ),
                ),
            )

            val aliases = buildBaseUiAliases(listOf(menuRoot), listOf(menu))

            assertEquals("MenuRootProps", aliases["Menu.Root.Props"])
            assertEquals("MenuRootChangeEventDetails", aliases["Menu.Root.ChangeEventDetails"])
            assertEquals("MenuRootChangeEventReason", aliases["Menu.Root.ChangeEventReason"])
        } finally {
            tempDir.deleteRecursively()
        }
    }

    @Test
    fun preservesContextMenuReasonUnionAndEventDetailType() {
        val reasons = """
            export declare const triggerHover: 'trigger-hover';
            export declare const triggerFocus: 'trigger-focus';
            export declare const triggerPress: 'trigger-press';
            export declare const outsidePress: 'outside-press';
            export declare const focusOut: 'focus-out';
            export declare const listNavigation: 'list-navigation';
            export declare const escapeKey: 'escape-key';
            export declare const itemPress: 'item-press';
            export declare const closePress: 'close-press';
            export declare const siblingOpen: 'sibling-open';
            export declare const cancelOpen: 'cancel-open';
            export declare const imperativeAction: 'imperative-action';
            export declare const none: 'none';
        """.trimIndent()
        val menuRoot = """
            export type MenuRootChangeEventReason = typeof REASONS.triggerHover | typeof REASONS.triggerFocus | typeof REASONS.triggerPress | typeof REASONS.outsidePress | typeof REASONS.focusOut | typeof REASONS.listNavigation | typeof REASONS.escapeKey | typeof REASONS.itemPress | typeof REASONS.closePress | typeof REASONS.siblingOpen | typeof REASONS.cancelOpen | typeof REASONS.imperativeAction | typeof REASONS.none;
        """.trimIndent()
        val contextMenu = """
            export type ContextMenuRootChangeEventReason = MenuRoot.ChangeEventReason;
        """.trimIndent()

        assertContains(
            resolveBaseUiContextMenuReasons(contextMenu, menuRoot, reasons),
            "ContextMenuRootChangeEventReason = 'trigger-hover' | 'trigger-focus' | 'trigger-press' | 'outside-press' | 'focus-out' | 'list-navigation' | 'escape-key' | 'item-press' | 'close-press' | 'sibling-open' | 'cancel-open' | 'imperative-action' | 'none'",
        )
        assertContains(
            adaptBaseUiContextMenuChangeEventDetails(
                "export interface ContextMenuRootChangeEventDetails extends BaseUIChangeEventDetails {",
            ),
            "ContextMenuRootChangeEventDetails extends ContextMenuRootChangeEventBase",
        )
        assertFailsWith<IllegalArgumentException> {
            adaptBaseUiContextMenuChangeEventDetails("export interface ContextMenuRootChangeEventDetails {}")
        }
    }

    private companion object {
        val menuRootWithProps = """
            export interface MenuRootProps<Payload = unknown> {
              defaultOpen?: boolean | undefined;
              loopFocus?: boolean | undefined;
              highlightItemOnHover?: boolean | undefined;
              modal?: boolean | undefined;
              onOpenChange?: ((open: boolean, eventDetails: MenuRoot.ChangeEventDetails) => void) | undefined;
              onOpenChangeComplete?: ((open: boolean) => void) | undefined;
              onItemHighlighted?: ((highlightedItem: HTMLElement | undefined, eventDetails: MenuRoot.HighlightEventDetails) => void) | undefined;
              open?: boolean | undefined;
              orientation?: MenuRoot.Orientation | undefined;
              disabled?: boolean | undefined;
              closeParentOnEsc?: boolean | undefined;
              actionsRef?: React.RefObject<MenuRoot.Actions | null> | undefined;
              triggerId?: string | null | undefined;
              defaultTriggerId?: string | null | undefined;
              handle?: MenuHandle<Payload> | undefined;
              children?: React.ReactNode | PayloadChildRenderFunction<Payload>;
            }
        """.trimIndent()

        val contextMenuRoot = """
            export interface ContextMenuRootProps extends Omit<Menu.Root.Props, 'handle' | 'triggerId' | 'defaultTriggerId' | 'modal' | 'openOnHover' | 'delay' | 'closeDelay' | 'closeParentOnEsc' | 'onOpenChange' | 'children'> {
              /** Event handler called when the menu is opened or closed. */
              onOpenChange?: ((open: boolean, eventDetails: ContextMenuRoot.ChangeEventDetails) => void) | undefined;
              /**
               * @ignore
               * @deprecated This prop has no effect on Context Menu.
               */
              closeParentOnEsc?: Menu.Root.Props['closeParentOnEsc'] | undefined;
              children?: React.ReactNode | undefined;
            }
            export type ContextMenuRootActions = MenuRoot.Actions;
            export declare namespace ContextMenuRoot {
              type ChangeEventDetails = ContextMenuRootChangeEventDetails;
            }
        """.trimIndent()
    }
}
