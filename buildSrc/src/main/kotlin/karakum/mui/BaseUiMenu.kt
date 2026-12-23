package karakum.mui

import java.io.File

internal val BASE_UI_MENU_FILTER_NAMESPACE_EXPORTS = mapOf("useFilter" to "getFilter")

/** Menu omits two writable props to document context-specific defaults, then indexes the original types. */
internal fun validateBaseUiMenuPositioner(typesDir: File) {
    val menu = typesDir.resolve("menu")
    menu.resolve("index.d.ts").requireBaseUiDeclarations(
        """export * as Menu from "./index.parts.js";""",
        """export type * from "./positioner/MenuPositioner.js";""",
    )
    menu.resolve("index.parts.d.ts").requireBaseUiDeclarations(
        """export { MenuPositioner as Positioner } from "./positioner/MenuPositioner.js";""",
    )
    menu.resolve("positioner/MenuPositioner.d.ts").requireBaseUiDeclarations(
        """import type { Align, Side, UseAnchorPositioningSharedParameters } from "../../internals/useAnchorPositioning.js";""",
        """import type { BaseUIComponentProps } from "../../internals/types.js";""",
        """export declare const MenuPositioner: React.ForwardRefExoticComponent<Omit<MenuPositionerProps, "ref"> & React.RefAttributes<HTMLDivElement>>;""",
        """
        export interface MenuPositionerProps extends Omit<UseAnchorPositioningSharedParameters, 'side' | 'align'>, BaseUIComponentProps<'div', MenuPositionerState> {
          align?: UseAnchorPositioningSharedParameters['align'] | undefined;
          side?: UseAnchorPositioningSharedParameters['side'] | undefined;
        }
        """,
        """
        export interface MenuPositionerState {
          open: boolean;
          side: Side;
          align: Align;
          anchorHidden: boolean;
          nested: boolean;
          instant: string | undefined;
        }
        """,
    )
    typesDir.resolve("internals/useAnchorPositioning.d.ts").requireBaseUiDeclarations(
        BASE_UI_POSITIONER_SIDE_UNION,
        "export type Align = 'start' | 'center' | 'end';",
        BASE_UI_SHARED_POSITIONING_PARAMETERS,
    )
}

/** Validate the public hook and aliases before missing paths or duplicate names can hide drift. */
internal fun baseUiMenuFilterExport(indexParts: File, index: File): BaseUiPart {
    require(indexParts.isFile && index.isFile) { "Missing Menu public declarations" }
    index.requireBaseUiDeclarations("""export * as Menu from "./index.parts.js";""")
    val source = "../internals/filter.js"
    val hook = MenuFilterExport(false, "getFilter", "useFilter", source)
    val hookExports = menuFilterExports(indexParts).filter {
        it.source == source || it.name == hook.name || it.alias == hook.alias
    }
    require(hookExports == listOf(hook)) { "Unsupported Menu.useFilter export: $hookExports" }

    val aliases = setOf(
        MenuFilterExport(true, "Filter", "MenuFilter", source),
        MenuFilterExport(true, "GetFilterParameters", "MenuFilterOptions", source),
    )
    val typeExports = menuFilterExports(index).filter { export ->
        export.source == source || aliases.any { it.name == export.name || it.alias == export.alias }
    }
    require(typeExports.size == aliases.size && typeExports.toSet() == aliases) {
        "Unsupported Menu filter type exports: $typeExports"
    }

    val file = indexParts.parentFile.resolve("../internals/filter.d.ts").normalize()
    require(file.isFile) { "Missing Menu.useFilter contract: $file" }
    return BaseUiPart(hook.alias, hook.name, file)
}

internal fun baseUiMenuFilterNamespaceFunctions(): String = """
/** Match source items with Intl.Collator options. */
fun useFilter(options: MenuFilterOptions = definedExternally): MenuFilter
""".trim()

internal fun baseUiMenuFilterTypeAliases(): String = """
typealias MenuFilter = BaseUiFilter

typealias MenuFilterOptions = BaseUiFilterOptions
""".trim()

private data class MenuFilterExport(val isType: Boolean, val name: String, val alias: String, val source: String)

private fun menuFilterExports(file: File): List<MenuFilterExport> = MENU_FILTER_EXPORT
    .findAll(baseUiDeclarationTokens(file.readText()).joinToString(" "))
    .flatMap { export ->
        export.groupValues[2].split(',').map(String::trim).filter(String::isNotEmpty).map { binding ->
            val match = requireNotNull(MENU_FILTER_BINDING.matchEntire(binding)) {
                "Unsupported Menu export binding: $binding"
            }
            val name = match.groupValues[2]
            MenuFilterExport(
                isType = export.groupValues[1].isNotEmpty() || match.groupValues[1].isNotEmpty(),
                name = name,
                alias = match.groupValues[3].ifEmpty { name },
                source = export.groupValues[4],
            )
        }
    }.toList()

private val MENU_FILTER_EXPORT = Regex("""export\s+(type\s+)?\{([^}]*)}\s+from\s+(['"])([^'"]*)\3""")
private val MENU_FILTER_BINDING = Regex("""(type\s+)?([\w$]+)(?:\s+as\s+([\w$]+))?""")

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
