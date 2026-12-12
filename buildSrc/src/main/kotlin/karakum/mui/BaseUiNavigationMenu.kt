package karakum.mui

/** Resolve NavigationMenu's public component-specific reason union from upstream reason constants. */
internal fun resolveBaseUiNavigationMenuReasons(content: String, reasonParts: String): String {
    val declaration = Regex("""export type NavigationMenuRootChangeEventReason = ([^;]+);""")
    return declaration.replace(content) { match ->
        resolveBaseUiReasonAlias("NavigationMenuRootChangeEventReason", match.groupValues[1], reasonParts)
    }
}

/** Keep the root callback's reason narrow while leaving the shared BaseUI event stub string-based. */
internal fun adaptBaseUiNavigationMenuChangeEventDetails(content: String): String {
    val old = "export interface NavigationMenuRootChangeEventDetails extends BaseUIChangeEventDetails {"
    require(content.countOccurrencesNavigationMenu(old) == 1) {
        "Unsupported NavigationMenuRootChangeEventDetails declaration"
    }
    return content.replace(old, old.replace("BaseUIChangeEventDetails", "NavigationMenuRootChangeEventBase"))
}

private fun String.countOccurrencesNavigationMenu(value: String): Int =
    windowed(value.length).count { it == value }

internal val BASE_UI_NAVIGATION_MENU_ACTIONS_REF_KNOWN_TYPES = mapOf(
    "React.RefObject<NavigationMenuRootActions | null>" to "react.RefObject<NavigationMenuRootActions>",
)

internal val BASE_UI_NAVIGATION_MENU_KNOWN_TYPES = BASE_UI_NAVIGATION_MENU_ACTIONS_REF_KNOWN_TYPES + mapOf(
    "'left' | 'right' | 'up' | 'down'" to "NavigationMenuActivationDirection",
)

internal val BASE_UI_NAVIGATION_MENU_ACTIVATION_DIRECTION =
    convertUnion("NavigationMenuActivationDirection = 'left' | 'right' | 'up' | 'down'")!!

internal val BASE_UI_NAVIGATION_MENU_CHANGE_EVENT_BASE = """
external interface NavigationMenuRootChangeEventBase {
    var reason: NavigationMenuRootChangeEventReason
    var event: web.events.Event
    var isCanceled: Boolean
    var isPropagationAllowed: Boolean
    var trigger: web.dom.Element?

    fun cancel()
    fun allowPropagation()
}
""".trimIndent()
