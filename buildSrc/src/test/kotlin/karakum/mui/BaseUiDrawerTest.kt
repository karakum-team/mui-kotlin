package karakum.mui

import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class BaseUiDrawerTest {
    @Test
    fun generatesTheDrawerSwipeDirectionUnionFromItsUpstreamAlias() {
        val declaration = baseUiDrawerSwipeDirection(
            drawerRootContext = "export type DrawerSwipeDirection = SwipeDirection;",
            useSwipeDismiss = "export type SwipeDirection = 'up' | 'down' | 'left' | 'right';",
        )

        assertContains(declaration, "sealed /* union */")
        assertContains(declaration, "external interface DrawerSwipeDirection")
        for (direction in listOf("up", "down", "left", "right"))
            assertContains(declaration, "@JsValue(\"$direction\")")
    }

    @Test
    fun rejectsAnUpstreamDrawerSwipeDirectionRenameOrUnsupportedShape() {
        assertFailsWith<IllegalArgumentException> {
            baseUiDrawerSwipeDirection(
                drawerRootContext = "export type DrawerSwipeDirection = PointerDirection;",
                useSwipeDismiss = "export type SwipeDirection = 'up' | 'down';",
            )
        }

        assertFailsWith<IllegalStateException> {
            baseUiDrawerSwipeDirection(
                drawerRootContext = "export type DrawerSwipeDirection = SwipeDirection;",
                useSwipeDismiss = "export type SwipeDirection = PointerDirection | 'up';",
            )
        }
    }

    @Test
    fun mapsDrawerSpecificTypeReferences() {
        assertEquals("DrawerSwipeDirection", kotlinType("SwipeDirection", knownTypes = BASE_UI_DRAWER_KNOWN_TYPES))
        assertEquals("DrawerSwipeDirection", kotlinType("DrawerSwipeDirection", knownTypes = BASE_UI_DRAWER_KNOWN_TYPES))
        assertEquals("Any /* number | string */", kotlinType("DrawerSnapPoint", knownTypes = BASE_UI_DRAWER_KNOWN_TYPES))
        assertEquals(
            "react.RefObject<DrawerRootActions>",
            kotlinType("React.RefObject<DrawerRootActions | null>", knownTypes = BASE_UI_DRAWER_KNOWN_TYPES),
        )
    }
}
