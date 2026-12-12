package karakum.mui

import java.io.File
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class BaseUiNavigationMenuTest {
    @Test
    fun keepsNavigationMenuActionsRefTyped() {
        assertEquals(
            "react.RefObject<NavigationMenuRootActions>",
            kotlinType(
                "React.RefObject<NavigationMenuRootActions | null> | undefined",
                knownTypes = baseUiRootActionsRefKnownTypes(
                    file = File("navigation-menu/root/NavigationMenuRoot.d.ts"),
                    contextMenuRoot = File("context-menu/root/ContextMenuRoot.d.ts"),
                    navigationMenuRoot = File("navigation-menu/root/NavigationMenuRoot.d.ts"),
                ),
            ),
        )
    }

    @Test
    fun usesASealedTypeForActivationDirection() {
        assertEquals(
            "NavigationMenuActivationDirection?",
            kotlinType(
                "'left' | 'right' | 'up' | 'down' | null",
                knownTypes = BASE_UI_NAVIGATION_MENU_KNOWN_TYPES,
            ),
        )
        assertContains(BASE_UI_NAVIGATION_MENU_ACTIVATION_DIRECTION, "sealed /* union */")
        for (value in listOf("left", "right", "up", "down")) {
            assertContains(BASE_UI_NAVIGATION_MENU_ACTIVATION_DIRECTION, "@JsValue(\"$value\")")
        }
    }

    @Test
    fun resolvesNavigationMenuReasonsFromUpstreamConstants() {
        val reasons = """
            export declare const triggerPress: 'trigger-press';
            export declare const escapeKey: 'escape-key';
            export declare const linkPress: 'link-press';
            export declare const imperativeAction: 'imperative-action';
        """.trimIndent()
        val source = """
            export type NavigationMenuRootChangeEventReason = typeof REASONS.triggerPress | typeof REASONS.escapeKey | typeof REASONS.linkPress | typeof REASONS.imperativeAction;
        """.trimIndent()

        assertContains(
            resolveBaseUiNavigationMenuReasons(source, reasons),
            "NavigationMenuRootChangeEventReason = 'trigger-press' | 'escape-key' | 'link-press' | 'imperative-action'",
        )
    }

    @Test
    fun usesTheNarrowReasonBaseForChangeEventDetails() {
        assertContains(
            adaptBaseUiNavigationMenuChangeEventDetails(
                "export interface NavigationMenuRootChangeEventDetails extends BaseUIChangeEventDetails {",
            ),
            "extends NavigationMenuRootChangeEventBase",
        )

        assertFailsWith<IllegalArgumentException> {
            adaptBaseUiNavigationMenuChangeEventDetails("export interface NavigationMenuRootChangeEventDetails {")
        }
    }
}
