package karakum.mui

/** Resolve ContextMenu's reason alias through MenuRoot's public reason union. */
internal fun resolveBaseUiContextMenuReasons(
    content: String,
    menuRoot: String,
    reasonParts: String,
): String {
    val contextReason = Regex(
        """export type ContextMenuRootChangeEventReason = MenuRoot\.ChangeEventReason;""",
    )
    val matches = contextReason.findAll(content).toList()
    if (matches.isEmpty()) return content
    require(matches.size == 1) {
        "Expected one ContextMenuRootChangeEventReason declaration, found ${matches.size}"
    }

    val menuReason = Regex("""export type MenuRootChangeEventReason = ([^;]+);""")
        .find(menuRoot)
        ?: error("Could not find MenuRootChangeEventReason in upstream MenuRoot")
    val resolvedMenuReason = resolveBaseUiReasonAlias(
        "MenuRootChangeEventReason",
        menuReason.groupValues[1],
        reasonParts,
    ).substringAfter(" = ").removeSuffix(";")

    return contextReason.replace(
        content,
        "export type ContextMenuRootChangeEventReason = $resolvedMenuReason;",
    )
}

/** Keep ContextMenu's inherited event-details shape while preserving its exact public reason union. */
internal fun adaptBaseUiContextMenuChangeEventDetails(content: String): String {
    val old = "export interface ContextMenuRootChangeEventDetails extends BaseUIChangeEventDetails {"
    require(content.countOccurrencesContextMenu(old) == 1) {
        "Unsupported ContextMenuRootChangeEventDetails declaration"
    }
    return content.replace(old, old.replace("BaseUIChangeEventDetails", "ContextMenuRootChangeEventBase"))
}

/**
 * ContextMenuRoot omits several MenuRoot props. The shared Kotlin MenuRootProps parent would restore
 * those members, so flatten the inherited remainder into this declaration before conversion.
 */
internal fun adaptBaseUiContextMenuRoot(content: String, menuRoot: String): String {
    val header = requireNotNull(CONTEXT_MENU_ROOT_HEADER.find(content)) {
        "Unsupported ContextMenuRootProps declaration"
    }
    val omitted = header.groupValues[1].split('|').map { it.trim().removeSurrounding("'") }.toSet()
    require(omitted == CONTEXT_MENU_ROOT_OMITTED) {
        "Unexpected ContextMenuRootProps omitted members: $omitted"
    }

    val parent = requireNotNull(CONTEXT_MENU_MENU_ROOT_PROPS.find(menuRoot)) {
        "Unsupported MenuRootProps declaration"
    }
    val body = parent.groupValues[1]
    val members = CONTEXT_MENU_MENU_ROOT_MEMBER.findAll(body).toList()
    require(CONTEXT_MENU_MENU_ROOT_MEMBER.replace(body, "").isBlank()) {
        "Unsupported MenuRootProps member"
    }
    val names = members.map { it.groupValues[1] }
    require(names.distinct().size == names.size && names.containsAll(CONTEXT_MENU_ROOT_INHERITED_OMITS)) {
        "Missing or duplicate MenuRootProps members: $names"
    }

    val inherited = members.filter { it.groupValues[1] !in omitted }.joinToString("") { it.value }
    val flattened = content.replaceRange(header.range, "export interface ContextMenuRootProps {\n$inherited")
    val indexedCloseParent = Regex(
        """closeParentOnEsc\?: Menu\.Root\.Props\['closeParentOnEsc'\] \| undefined;""",
    )
    require(indexedCloseParent.findAll(flattened).count() == 1) {
        "Unsupported ContextMenuRootProps closeParentOnEsc declaration"
    }
    val typed = indexedCloseParent.replace(flattened, "closeParentOnEsc?: boolean | undefined;")
    val ignoredDocTag = Regex("""(?m)(^[ \t]*\* )[ \t]*@ignore\n""")
    require(ignoredDocTag.findAll(typed).count() == 1) {
        "Expected one ignored ContextMenuRootProps deprecation marker"
    }
    val visible = ignoredDocTag.replace(typed, "")
    val deprecatedTag = Regex("""(?m)(^[ \t]*\* )[ \t]*@deprecated(?= )""")
    require(deprecatedTag.findAll(visible).count() == 1) {
        "Expected one deprecated ContextMenuRootProps property"
    }
    return deprecatedTag.replace(visible, "$1Deprecated:")
}

/** Emit ContextMenu's public action alias without duplicating MenuRootActions. */
internal fun baseUiContextMenuTypeAliases(
    root: String,
    aliases: Map<String, String>,
    declaredTypes: Set<String>,
): String {
    val match = requireNotNull(CONTEXT_MENU_ACTIONS_ALIAS.find(root)) {
        "Missing ContextMenuRootActions alias"
    }
    val alias = match.groupValues[1]
    val target = aliases[alias] ?: alias
    require(target in declaredTypes && "ContextMenuRootActions" !in declaredTypes) {
        "Invalid ContextMenuRootActions alias target: $target"
    }
    return "typealias ContextMenuRootActions = $target"
}

private fun String.countOccurrencesContextMenu(value: String): Int =
    windowed(value.length).count { it == value }

private val CONTEXT_MENU_ROOT_HEADER = Regex(
    """^export interface ContextMenuRootProps extends Omit<Menu\.Root\.Props, ([^\n]+)> \{\n""",
    RegexOption.MULTILINE,
)
private val CONTEXT_MENU_MENU_ROOT_PROPS = Regex(
    """^export interface MenuRootProps<Payload = unknown> \{\n([\s\S]*?)^}""",
    RegexOption.MULTILINE,
)
private val CONTEXT_MENU_MENU_ROOT_MEMBER = Regex(
    """^(?:  /\*\*(?:(?!\*/)[\s\S])*\*/\n)?  (\w+)\??: [^\n]+;\n?""",
    RegexOption.MULTILINE,
)
private val CONTEXT_MENU_ACTIONS_ALIAS = Regex(
    """^export type ContextMenuRootActions = ([\w.]+);$""",
    RegexOption.MULTILINE,
)
private val CONTEXT_MENU_ROOT_OMITTED = setOf(
    "handle", "triggerId", "defaultTriggerId", "modal", "openOnHover", "delay", "closeDelay",
    "closeParentOnEsc", "onOpenChange", "children",
)
private val CONTEXT_MENU_ROOT_INHERITED_OMITS = setOf(
    "handle", "triggerId", "defaultTriggerId", "modal", "closeParentOnEsc", "onOpenChange", "children",
)

internal val BASE_UI_CONTEXT_MENU_CHANGE_EVENT_BASE = """
external interface ContextMenuRootChangeEventBase {
    var reason: ContextMenuRootChangeEventReason
    var event: web.events.Event
    var isCanceled: Boolean
    var isPropagationAllowed: Boolean
    var trigger: web.dom.Element?

    fun cancel()
    fun allowPropagation()
}
""".trimIndent()

internal val BASE_UI_CONTEXT_MENU_KNOWN_TYPES = mapOf(
    "React.RefObject<MenuRootActions | null>" to "react.RefObject<ContextMenuRootActions>",
)
