package karakum.mui

import java.io.File

/** Both ContextMenuRoot and MenuSubmenuRoot replace or omit the same seven MenuRoot members. */
internal fun inheritedMenuRootMembers(menuRoot: String, omitted: Set<String>): String {
    val parent = requireNotNull(MENU_ROOT_PROPS.find(menuRoot)) {
        "Unsupported MenuRootProps declaration"
    }
    val body = parent.groupValues[1]
    val members = MENU_ROOT_MEMBER.findAll(body).toList()
    require(MENU_ROOT_MEMBER.replace(body, "").isBlank()) {
        "Unsupported MenuRootProps member"
    }
    val names = members.map { it.groupValues[1] }
    require(names.distinct().size == names.size && names.containsAll(MENU_ROOT_INHERITED_OMITS)) {
        "Missing or duplicate MenuRootProps members: $names"
    }

    return members.filter { it.groupValues[1] !in omitted }.joinToString("") { it.value }
}

private val MENU_ROOT_PROPS = Regex(
    """^export interface MenuRootProps<Payload = unknown> \{\n([\s\S]*?)^}""",
    RegexOption.MULTILINE,
)
private val MENU_ROOT_MEMBER = Regex(
    """^(?:  /\*\*(?:(?!\*/)[\s\S])*\*/\n)?  (\w+)\??: [^\n]+;\n?""",
    RegexOption.MULTILINE,
)
private val MENU_ROOT_INHERITED_OMITS = setOf(
    "handle", "triggerId", "defaultTriggerId", "modal", "closeParentOnEsc", "onOpenChange", "children",
)

/** SubmenuRoot redeclares closeParentOnEsc even though its Omit list does not mention it. */
internal fun adaptBaseUiMenuSubmenuRoot(content: String, menuRoot: String): String {
    val header = requireNotNull(SUBMENU_ROOT_HEADER.findAll(content).singleOrNull()) {
        "Unsupported MenuSubmenuRootProps declaration"
    }
    val omitted = header.groupValues[1].split('|').map { it.trim().removeSurrounding("'") }.toSet()
    require(omitted == MENU_ROOT_INHERITED_OMITS - "closeParentOnEsc" + "openOnHover") {
        "Unexpected MenuSubmenuRootProps omitted members: $omitted"
    }
    val members = content.substring(header.range.last + 1).substringBefore("\n}")
    require(baseUiDeclarationTokens(members) == baseUiDeclarationTokens(SUBMENU_ROOT_MEMBERS)) {
        "Unsupported MenuSubmenuRootProps overrides"
    }
    val inherited = inheritedMenuRootMembers(menuRoot, omitted + "closeParentOnEsc")
    return content.replaceRange(header.range, "export interface MenuSubmenuRootProps {\n$inherited")
}

private val SUBMENU_ROOT_HEADER = Regex(
    """^export interface MenuSubmenuRootProps extends Omit<MenuRoot\.Props, ([^\n]+)> \{\n""",
    RegexOption.MULTILINE,
)
private val SUBMENU_ROOT_MEMBERS = """
onOpenChange?: ((open: boolean, eventDetails: MenuSubmenuRoot.ChangeEventDetails) => void) | undefined;
closeParentOnEsc?: boolean | undefined;
children?: React.ReactNode;
"""

internal val BASE_UI_MENU_KNOWN_TYPES = baseUiPopupKnownTypes("Menu")

internal fun validateBaseUiMenuPayload(root: File, trigger: File) {
    root.requireBaseUiDeclarations(
        "export declare function MenuRoot<Payload>(props: MenuRoot.Props<Payload>): React.JSX.Element;",
    )
    trigger.requireBaseUiDeclarations(
        "export declare const MenuTrigger: MenuTrigger;",
        "export interface MenuTrigger { <Payload>(componentProps: MenuTriggerProps<Payload> & React.RefAttributes<HTMLElement>): React.JSX.Element; }",
        "export interface MenuTriggerProps<Payload = unknown> extends NativeButtonProps, BaseUIComponentProps<'button', MenuTriggerState> {",
        "children?: React.ReactNode;",
    )
}
