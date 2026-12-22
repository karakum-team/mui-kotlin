package karakum.mui

import java.io.File

private val BASE_UI_ACCORDION_PARTS = mapOf(
    "Root" to "root",
    "Item" to "item",
    "Header" to "header",
    "Trigger" to "trigger",
    "Panel" to "panel",
)

internal val BASE_UI_ACCORDION_STATES = BASE_UI_ACCORDION_PARTS.keys.mapTo(mutableSetOf()) { "Accordion${it}State" }

internal val BASE_UI_ACCORDION_KNOWN_TYPES = mapOf(
    "Value" to "Value",
    "AccordionValue<Value>" to "AccordionValue<Value>",
)

/**
 * Accordion uses the same value array in both selection modes. Keep the public alias and Root's
 * element parameter, while its non-generic descendants retain the upstream default element type.
 * Validate the selected utility members as well as their selections before projecting them locally.
 */
internal fun baseUiAccordionDeclarations(
    modules: List<BaseUiModule>,
    typesDir: File,
): List<Pair<String, String>> {
    val module = modules.singleOrNull { it.id == "accordion" } ?: return emptyList()
    val parts = BASE_UI_ACCORDION_PARTS
    require(module.namespace == "Accordion" && module.functions.isEmpty()) { "Unsupported Accordion exports" }
    require(module.parts.map { it.alias to it.declaredName }.toSet() == parts.keys.map { it to "Accordion$it" }.toSet() &&
            module.parts.size == parts.size) { "Unsupported Accordion parts" }

    val index = typesDir.resolve("accordion/index.d.ts")
    val indexParts = typesDir.resolve("accordion/index.parts.d.ts")
    index.requireBaseUiDeclarations("export * as Accordion from \"./index.parts.js\";")
    for ((alias, directory) in parts) {
        val name = "Accordion$alias"
        val path = "./$directory/$name.js"
        index.requireBaseUiDeclarations("export type * from \"$path\";")
        indexParts.requireBaseUiDeclarations("export { $name as $alias } from \"$path\";")
        val file = module.parts.single { it.alias == alias }.file
        require(file.normalize() == typesDir.resolve("accordion/$directory/$name.d.ts").normalize()) {
            "Unsupported Accordion.$alias declaration path"
        }
        validateAccordionPart(file.readText(), alias)
    }

    val collapsible = typesDir.resolve("collapsible/root/useCollapsibleRoot.d.ts").readText()
    requireAccordionInterface(
        collapsible,
        "export interface UseCollapsibleRootParameters {",
        "disabled: boolean;",
    )
    return listOf("AccordionValue" to "typealias AccordionValue<Value> = js.array.ReadonlyArray<Value>")
}

/** Bounded projections only; general Pick/Partial conversion remains deferred. */
internal fun adaptBaseUiAccordionPart(content: String, declaredName: String): String =
    when (declaredName) {
        "AccordionItem" -> content
            .replaceAccordionDeclaration(
                ACCORDION_ITEM_PROPS,
                "export interface AccordionItemProps extends BaseUIComponentProps<'div', AccordionItemState> {\n" +
                        "  disabled?: boolean | undefined;",
            )
            .replaceAccordionDeclaration(
                "export interface AccordionItemState extends AccordionRootState {",
                "export interface AccordionItemState extends AccordionRootState<any> {",
            )

        "AccordionPanel" -> content
            .replaceAccordionDeclaration(
                "$ACCORDION_PANEL_PROPS {}",
                "export interface AccordionPanelProps extends BaseUIComponentProps<'div', AccordionPanelState> {\n" +
                        "  hiddenUntilFound?: boolean | undefined;\n" +
                        "  keepMounted?: boolean | undefined;\n}",
            )

        else -> content
    }

private const val ACCORDION_ROOT_PROPS =
    "export interface AccordionRootProps<Value = any> extends BaseUIComponentProps<'div', AccordionRoot.State<Value>> {"
private const val ACCORDION_ITEM_PROPS =
    "export interface AccordionItemProps extends BaseUIComponentProps<'div', AccordionItemState>, Partial<Pick<UseCollapsibleRootParameters, 'disabled'>> {"
private const val ACCORDION_PANEL_PROPS =
    "export interface AccordionPanelProps extends BaseUIComponentProps<'div', AccordionPanelState>, Pick<AccordionRoot.Props, 'hiddenUntilFound' | 'keepMounted'>"

private fun validateAccordionPart(content: String, alias: String) {
    when (alias) {
        "Root" -> {
            requireAccordionDeclaration(
                content,
                "export declare const AccordionRoot: { <Value = any>(props: AccordionRoot.Props<Value>): React.JSX.Element; };",
            )
            requireAccordionDeclaration(content, "export type AccordionValue<Value = any> = Value[];")
            requireAccordionInterface(
                content,
                "export interface AccordionRootState<Value = any> {",
                "value: AccordionValue<Value>;",
                "disabled: boolean;",
                "orientation: Orientation;",
            )
            requireAccordionInterface(
                content,
                ACCORDION_ROOT_PROPS,
                "value?: AccordionValue<Value> | undefined;",
                "defaultValue?: AccordionValue<Value> | undefined;",
                "disabled?: boolean | undefined;",
                "hiddenUntilFound?: boolean | undefined;",
                "keepMounted?: boolean | undefined;",
                "multiple?: boolean | undefined;",
                "onValueChange?: ((value: AccordionValue<Value>, eventDetails: AccordionRootChangeEventDetails) => void) | undefined;",
            )
            requireAccordionInterface(
                content,
                "export declare namespace AccordionRoot {",
                "type Value<TValue = any> = AccordionValue<TValue>;",
                "type State<TValue = any> = AccordionRootState<TValue>;",
                "type Props<TValue = any> = AccordionRootProps<TValue>;",
            )
        }

        "Item" -> {
            requireAccordionRef(content, "Item", "HTMLDivElement")
            requireAccordionInterface(
                content,
                "export interface AccordionItemState extends AccordionRootState {",
                "hidden: boolean;",
                "index: number;",
                "open: boolean;",
            )
            requireAccordionInterface(
                content,
                ACCORDION_ITEM_PROPS,
                "value?: any;",
                "onOpenChange?: ((open: boolean, eventDetails: AccordionItem.ChangeEventDetails) => void) | undefined;",
            )
        }

        "Header" -> {
            requireAccordionRef(content, "Header", "HTMLHeadingElement")
            requireAccordionDeclaration(content, "export interface AccordionHeaderState extends AccordionItemState {}")
            requireAccordionDeclaration(content, "export interface AccordionHeaderProps extends BaseUIComponentProps<'h3', AccordionHeaderState> {}")
        }

        "Trigger" -> {
            requireAccordionRef(content, "Trigger", "HTMLElement")
            requireAccordionDeclaration(content, "export interface AccordionTriggerState extends AccordionItemState {}")
            requireAccordionDeclaration(content, "export interface AccordionTriggerProps extends NativeButtonProps, BaseUIComponentProps<'button', AccordionTriggerState> {}")
        }

        "Panel" -> {
            requireAccordionRef(content, "Panel", "HTMLDivElement")
            requireAccordionInterface(
                content,
                "export interface AccordionPanelState extends AccordionItemState {",
                "transitionStatus: TransitionStatus;",
            )
            requireAccordionDeclaration(content, "$ACCORDION_PANEL_PROPS {}")
        }
    }
}

private fun requireAccordionRef(content: String, part: String, element: String) =
    requireAccordionDeclaration(
        content,
        "export declare const Accordion$part: React.ForwardRefExoticComponent<Omit<Accordion${part}Props, \"ref\"> & React.RefAttributes<$element>>;",
    )

private fun requireAccordionInterface(content: String, header: String, vararg members: String) {
    val tokens = baseUiDeclarationTokens(content)
    val expected = baseUiDeclarationTokens(header)
    requireAccordionTokens(tokens, header)
    val start = tokens.windowed(expected.size).indexOfFirst { it == expected } + expected.size
    var depth = 1
    val body = tokens.drop(start).takeWhile {
        when (it) {
            "{" -> depth++
            "}" -> depth--
        }
        depth > 0
    }
    require(depth == 0) { "Unclosed Accordion declaration: $header" }
    // Include the member boundary so a new modifier such as `readonly` cannot be ignored.
    for (member in members) requireAccordionTokens(listOf(";") + body, "; $member")
}

private fun requireAccordionDeclaration(content: String, declaration: String) =
    requireAccordionTokens(baseUiDeclarationTokens(content), declaration)

private fun requireAccordionTokens(tokens: List<String>, declaration: String) {
    val expected = baseUiDeclarationTokens(declaration)
    require(tokens.windowed(expected.size).count { it == expected } == 1) {
        "Unsupported Accordion declaration: $declaration"
    }
}

private fun String.replaceAccordionDeclaration(before: String, after: String): String {
    val start = indexOf(before)
    require(start >= 0 && lastIndexOf(before) == start) { "Unsupported Accordion declaration: $before" }
    return replaceRange(start, start + before.length, after)
}
