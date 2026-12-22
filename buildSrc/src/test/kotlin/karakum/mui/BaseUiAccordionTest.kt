package karakum.mui

import java.io.File
import kotlin.io.path.createTempDirectory
import kotlin.test.*

class BaseUiAccordionTest {
    @Test
    fun keepsTheArrayAliasTypeOnlyAndAllFiveRuntimeComponents() = withAccordion { directory, module ->
        val declarations = baseUiAccordionDeclarations(listOf(module), directory)
        assertEquals(1, declarations.size)
        assertContains(declarations.single().second, "typealias AccordionValue<Value> = js.array.ReadonlyArray<Value>")
        assertTrue(runtimeDeclarations(declarations.single().second).isEmpty())
        assertTrue(baseUiAccordionDeclarations(emptyList(), directory).isEmpty())

        val declared = module.parts.map { "${it.declaredName}Props" }.toSet()
        val diagnostics = mutableListOf<String>()
        val namespace = assertNotNull(baseUiNamespaceObject(module, declared, diagnostics::add))
        assertTrue(diagnostics.isEmpty())
        assertContains(namespace, "val Root: react.FC<AccordionRootProps<*>>")
        for (part in listOf("Item", "Header", "Trigger", "Panel"))
            assertContains(namespace, "val $part: react.FC<Accordion${part}Props>")
        assertEquals(listOf("Header", "Item", "Panel", "Root", "Trigger"), runtimeDeclarations(namespace).single().members)
        assertFalse("AccordionValue" in namespace)
    }

    @Test
    fun relatesBothOptionalArraysAndTheCallbackToTheUnboundedRootElement() = withAccordion { directory, module ->
        baseUiAccordionDeclarations(listOf(module), directory)
        val body = convert(module, "Root")
        assertContains(compact(body), "externalinterfaceAccordionRootProps<Value>:BaseUiDivProps")
        assertContains(body, "var value: AccordionValue<Value>?")
        assertContains(body, "var defaultValue: AccordionValue<Value>?")
        assertContains(
            compact(body),
            "varonValueChange:((value:AccordionValue<Value>,eventDetails:AccordionRootChangeEventDetails)->Unit)?",
        )
        assertContains(body, "var multiple: Boolean?")
        assertContains(body, "var disabled: Boolean?")
        assertContains(body, "var hiddenUntilFound: Boolean?")
        assertContains(body, "var keepMounted: Boolean?")
        assertContains(body, "external interface AccordionRootChangeEventDetails : BaseUIChangeEventDetails")
        for (absent in listOf("Value : Any", "value: Any", "value: ReadonlyArray<Any>", "AccordionValue<Any>"))
            assertFalse(absent in body, absent)

        val helpers = baseUiStateHelpers("AccordionRoot", body)
        for (property in listOf("className", "style", "render"))
            assertContains(helpers, "fun <Value> AccordionRootProps<Value>.$property(")
        assertHelperState(helpers, "AccordionRootState<Value>")
        assertContains(helpers, "See [AccordionRootProps.className]")
        assertFalse("[AccordionRootProps<Value>.className]" in helpers)
    }

    @Test
    fun projectsOnlyTheSelectedItemAndPanelProperties() = withAccordion { directory, module ->
        baseUiAccordionDeclarations(listOf(module), directory)
        val item = convert(module, "Item")
        assertContains(compact(item), "externalinterfaceAccordionItemProps:BaseUiDivProps{")
        assertEquals(setOf("disabled", "value", "onOpenChange"), properties(item, "AccordionItemProps"))
        assertContains(item, "var disabled: Boolean?")
        assertContains(item, "var value: Any?")
        assertContains(
            compact(item),
            "varonOpenChange:((open:Boolean,eventDetails:AccordionItemChangeEventDetails)->Unit)?",
        )
        assertFalse("UseCollapsibleRootParameters" in item)
        assertFalse("AccordionItemProps<" in item)

        val panel = convert(module, "Panel")
        assertContains(compact(panel), "externalinterfaceAccordionPanelProps:BaseUiDivProps{")
        assertEquals(setOf("hiddenUntilFound", "keepMounted"), properties(panel, "AccordionPanelProps"))
        for (property in listOf("hiddenUntilFound", "keepMounted"))
            assertContains(panel, "var $property: Boolean?")
        assertFalse("AccordionRootProps" in panel)
    }

    @Test
    fun closesTheFiveImmutableStateInterfacesAndKeepsPartHelpersAndDomParents() = withAccordion { directory, module ->
        baseUiAccordionDeclarations(listOf(module), directory)
        val bodies = module.parts.associate { it.alias to convert(module, it.alias) }
        assertEquals(
            setOf("AccordionRootState", "AccordionItemState", "AccordionHeaderState", "AccordionTriggerState", "AccordionPanelState"),
            BASE_UI_ACCORDION_STATES,
        )
        val root = bodies.getValue("Root")
        assertContains(root, "@JsPlainObject\nexternal interface AccordionRootState<out Value>")
        assertContains(root, "val value: AccordionValue<Value>\n")
        assertContains(root, "val disabled: Boolean\n")
        val item = bodies.getValue("Item")
        assertContains(compact(item), "@JsPlainObjectexternalinterfaceAccordionItemState:AccordionRootState<Any?>")
        assertContains(item, "val hidden: Boolean")
        assertContains(item, "val index: Int")
        assertContains(item, "val open: Boolean")
        for (part in listOf("Header", "Trigger", "Panel"))
            assertContains(compact(bodies.getValue(part)), "@JsPlainObjectexternalinterfaceAccordion${part}State:AccordionItemState")
        assertContains(bodies.getValue("Panel"), "val transitionStatus: TransitionStatus?")

        for ((part, body) in bodies) {
            assertEquals(1, Regex("@JsPlainObject").findAll(body).count(), part)
            assertFalse(Regex("var \\w+:").containsMatchIn(interfaceBody(body, "Accordion${part}State")), part)
            if (part != "Root") {
                val helpers = baseUiStateHelpers("Accordion$part", body)
                for (property in listOf("className", "style", "render"))
                    assertContains(helpers, "fun Accordion${part}Props.$property(")
                assertHelperState(helpers, "Accordion${part}State")
            }
        }
        assertContains(compact(bodies.getValue("Header")), "externalinterfaceAccordionHeaderProps:BaseUiH3Props")
        assertContains(compact(bodies.getValue("Trigger")), "externalinterfaceAccordionTriggerProps:NativeButtonProps,BaseUiButtonProps")
    }

    @Test
    fun rejectsRootAliasGenericArrayCallbackAndStateDrift() = withAccordion { directory, module ->
        drift(
            directory, module, ROOT,
            "<Value = any>(props: AccordionRoot.Props<Value>)" to "<Value extends string>(props: AccordionRoot.Props<Value>)",
            "AccordionRoot.Props<Value>" to "AccordionRoot.Props<any>",
            "export type AccordionValue<Value = any> = Value[];" to "export type AccordionValue<Value = any> = Value;",
            "export type AccordionValue<Value = any>" to "export type AccordionValue<Value = unknown>",
            "AccordionRootState<Value = any>" to "AccordionRootState<Value>",
            "export interface AccordionRootProps" to "export interface AccordionRootOptions",
            "AccordionRootProps<Value = any>" to "AccordionRootProps<Value extends string = string>",
            "AccordionRoot.State<Value>" to "AccordionRoot.State<any>",
            "value?: AccordionValue<Value> | undefined;" to "value?: Value | undefined;",
            "value?: AccordionValue<Value> | undefined;" to "readonly value?: AccordionValue<Value> | undefined;",
            "defaultValue?: AccordionValue<Value> | undefined;" to "defaultValue?: AccordionValue<any> | undefined;",
            "defaultValue?: AccordionValue<Value> | undefined;" to "readonly defaultValue?: AccordionValue<Value> | undefined;",
            "onValueChange?: ((value: AccordionValue<Value>" to "onValueChange?: ((value: Value",
            "eventDetails: AccordionRootChangeEventDetails" to "eventDetails: AccordionItemChangeEventDetails",
            "value: AccordionValue<Value>;" to "value?: AccordionValue<Value>;",
            "value: AccordionValue<Value>;" to "readonly value: AccordionValue<Value>;",
            "disabled: boolean;" to "disabled?: boolean;",
            "disabled: boolean;" to "readonly disabled: boolean;",
            "multiple?: boolean | undefined;" to "multiple?: string | undefined;",
            "type Value<TValue = any> = AccordionValue<TValue>;" to "type Value<TValue = any> = AccordionValue<any>;",
            "type State<TValue = any> = AccordionRootState<TValue>;" to "type State = AccordionRootState;",
            "type Props<TValue = any> = AccordionRootProps<TValue>;" to "type Props<TValue = any> = AccordionRootProps<any>;",
        )
    }

    @Test
    fun rejectsProjectionAndSelectedParentMemberDrift() = withAccordion { directory, module ->
        drift(
            directory, module, ITEM,
            "Partial<Pick<UseCollapsibleRootParameters, 'disabled'>>" to "UseCollapsibleRootParameters",
            "Partial<Pick<UseCollapsibleRootParameters, 'disabled'>>" to "Partial<Pick<UseCollapsibleRootParameters, 'open' | 'disabled'>>",
            "extends AccordionRootState" to "extends AccordionRootState<string>",
            "export interface AccordionItemProps" to "export interface AccordionItemOptions",
            "value?: any;" to "value?: string;",
            "value?: any;" to "readonly value?: any;",
            "onOpenChange?: ((open: boolean" to "onOpenChange?: ((open: string",
            "eventDetails: AccordionItem.ChangeEventDetails" to "eventDetails: AccordionRoot.ChangeEventDetails",
            "hidden: boolean;" to "hidden?: boolean;",
            "index: number;" to "index: string;",
            "open: boolean;" to "open?: boolean;",
        )
        drift(
            directory, module, PANEL,
            "Pick<AccordionRoot.Props, 'hiddenUntilFound' | 'keepMounted'>" to "AccordionRoot.Props",
            "export interface AccordionPanelProps" to "export interface AccordionPanelOptions",
            "'hiddenUntilFound' | 'keepMounted'" to "'hiddenUntilFound' | 'keepMounted' | 'value'",
            "extends AccordionItemState" to "extends AccordionRootState",
            "transitionStatus: TransitionStatus;" to "transitionStatus?: TransitionStatus;",
        )
        drift(directory, module, COLLAPSIBLE, "disabled: boolean;" to "disabled?: boolean;")
        drift(directory, module, COLLAPSIBLE, "disabled: boolean;" to "disabled: string;")
        drift(directory, module, COLLAPSIBLE, "disabled: boolean;" to "readonly disabled: boolean;")
        drift(directory, module, ROOT, "hiddenUntilFound?: boolean | undefined;" to "hiddenUntilFound?: string | undefined;")
        drift(directory, module, ROOT, "hiddenUntilFound?: boolean | undefined;" to "readonly hiddenUntilFound?: boolean | undefined;")
        drift(directory, module, ROOT, "keepMounted?: boolean | undefined;" to "keepMounted: boolean;")
        drift(directory, module, ROOT, "keepMounted?: boolean | undefined;" to "readonly keepMounted?: boolean | undefined;")
    }

    @Test
    fun rejectsInheritedStateDomAndRuntimeExportDrift() = withAccordion { directory, module ->
        drift(
            directory, module, HEADER,
            "AccordionHeaderState extends AccordionItemState" to "AccordionHeaderState extends AccordionRootState",
            "export interface AccordionHeaderProps" to "export interface AccordionHeaderOptions",
            "BaseUIComponentProps<'h3', AccordionHeaderState>" to "BaseUIComponentProps<'div', AccordionHeaderState>",
            "React.RefAttributes<HTMLHeadingElement>" to "React.RefAttributes<HTMLDivElement>",
        )
        drift(
            directory, module, TRIGGER,
            "AccordionTriggerState extends AccordionItemState" to "AccordionTriggerState extends AccordionRootState",
            "export interface AccordionTriggerProps" to "export interface AccordionTriggerOptions",
            "NativeButtonProps, BaseUIComponentProps" to "BaseUIComponentProps",
            "React.RefAttributes<HTMLElement>" to "React.RefAttributes<HTMLButtonElement>",
        )
        val root = module.parts.single { it.alias == "Root" }
        for (parts in listOf(
            module.parts - root,
            module.parts + root,
            module.parts - root + root.copy(alias = "Other"),
            module.parts - root + root.copy(declaredName = "Other"),
            module.parts - root + root.copy(file = directory.resolve("Other.d.ts")),
        ))
            assertFailsWith<IllegalArgumentException> { baseUiAccordionDeclarations(listOf(module.copy(parts = parts)), directory) }
        drift(
            directory, module, "accordion/index.d.ts",
            "export type * from \"./root/AccordionRoot.js\";" to "export * from \"./root/AccordionRoot.js\";",
        )
    }

    @Test
    fun leavesOtherComponentsAndUnselectedParentMembersAlone() = withAccordion { directory, module ->
        val other = "export interface OtherProps<Value = any> {\n  value: Value;\n}"
        assertEquals(other, adaptBaseUiAccordionPart(other, "Other"))
        assertContains(adaptBaseUiContent(other, emptyMap(), emptyMap()), "value: any;")
        val collapsible = directory.resolve(COLLAPSIBLE)
        val source = collapsible.readText()
        assertEquals(source, adaptBaseUiAccordionPart(source, "useCollapsibleRoot"))
        // Only disabled is selected from this parent. Its unrelated API must remain independently evolvable.
        collapsible.writeText(source.replace("open?: boolean | undefined;", "open?: boolean | null | undefined;"))
        baseUiAccordionDeclarations(listOf(module), directory)
        assertEquals(setOf("disabled", "value", "onOpenChange"), properties(convert(module, "Item"), "AccordionItemProps"))
    }

    @Test
    fun usesTheDeclaredPartWhenSourceFormattingOrCommentsResembleAnotherPart() = withAccordion { directory, module ->
        val item = directory.resolve(ITEM)
        item.writeText(item.readText().replace("export interface AccordionItemProps", "export interface\nAccordionItemProps"))
        baseUiAccordionDeclarations(listOf(module), directory)
        assertFailsWith<IllegalArgumentException> { convert(module, "Item") }

        val root = directory.resolve(ROOT).readText()
        val misleadingComment = "/** Example: export interface AccordionItemProps {} */\n$root"
        assertEquals(misleadingComment, adaptBaseUiAccordionPart(misleadingComment, "AccordionRoot"))
    }

    @Test
    fun acceptsTheInstalledPinnedContractsWhenDependenciesArePresent() {
        val directory = listOf(File("build/js/node_modules/@base-ui/react"), File("../build/js/node_modules/@base-ui/react"))
            .firstOrNull { it.isDirectory } ?: return
        val module = baseUiModules(directory, setOf("accordion")).single()
        assertEquals("AccordionValue", baseUiAccordionDeclarations(listOf(module), directory).single().first)
    }

    private fun convert(module: BaseUiModule, alias: String): String {
        val aliases = buildBaseUiAliases(module.parts.map { it.file }, listOf(module))
        val part = module.parts.single { it.alias == alias }
        return convertDefinitions(
            definitionFile = part.file,
            typesOnly = true,
            keepEmptyBodyParents = true,
            collapseMemberValueObjects = true,
            nullableUndefined = true,
            knownTypes = BASE_UI_ACCORDION_KNOWN_TYPES + ("TransitionStatus" to "TransitionStatus?"),
            jsPlainObject = { it in BASE_UI_ACCORDION_STATES },
            preprocess = { adaptBaseUiContent(adaptBaseUiAccordionPart(it, part.declaredName), aliases, BASE_UI_ACCORDION_KNOWN_TYPES) },
        ).main
    }

    private fun drift(directory: File, module: BaseUiModule, path: String, vararg changes: Pair<String, String>) {
        val file = directory.resolve(path)
        val original = file.readText()
        for ((before, after) in changes) {
            require(before in original) { "Missing fixture text: $before" }
            file.writeText(original.replace(before, after))
            assertFailsWith<IllegalArgumentException>("$path: $before -> $after") {
                baseUiAccordionDeclarations(listOf(module), directory)
            }
        }
        file.writeText(original)
    }

    private fun interfaceBody(body: String, name: String): String {
        val declaration = Regex("""external interface $name(?:<[^>]*>)?(?=\s|:|$)""")
            .find(body) ?: error("Missing $name in $body")
        val tail = body.substring(declaration.range.last + 1).substringBefore("\n\nexternal interface")
        return tail.substringAfter('{', "").substringBefore('}')
    }

    private fun properties(body: String, name: String): Set<String> =
        Regex("""(?:var|val) (\w+):""").findAll(interfaceBody(body, name)).map { it.groupValues[1] }.toSet()

    private fun compact(source: String): String = source.replace(Regex("""\s+"""), "")

    private fun assertHelperState(helpers: String, state: String) {
        assertContains(helpers, "block: (state: $state) -> web.cssom.ClassName?,")
        assertContains(helpers, "block: (state: $state) -> react.CSSProperties?,")
        assertContains(
            helpers,
            "block: (props: react.dom.html.HTMLAttributes<web.html.HTMLElement>, state: $state) -> react.ReactElement<*>,",
        )
    }

    private fun withAccordion(action: (File, BaseUiModule) -> Unit) {
        val directory = createTempDirectory("base-ui-accordion-").toFile()
        try {
            for ((path, source) in fixtures) {
                directory.resolve(path).apply {
                    parentFile.mkdirs()
                    writeText(source.trimIndent())
                }
            }
            action(directory, baseUiModules(directory, setOf("accordion")).single())
        } finally {
            directory.deleteRecursively()
        }
    }

    private companion object {
        const val ROOT = "accordion/root/AccordionRoot.d.ts"
        const val ITEM = "accordion/item/AccordionItem.d.ts"
        const val HEADER = "accordion/header/AccordionHeader.d.ts"
        const val TRIGGER = "accordion/trigger/AccordionTrigger.d.ts"
        const val PANEL = "accordion/panel/AccordionPanel.d.ts"
        const val COLLAPSIBLE = "collapsible/root/useCollapsibleRoot.d.ts"

        // Trimmed from the pinned @base-ui/react 1.9.0 declarations; retain the contract syntax.
        val fixtures = mapOf(
            "accordion/index.d.ts" to """
                export * as Accordion from "./index.parts.js";
                export type * from "./root/AccordionRoot.js";
                export type * from "./item/AccordionItem.js";
                export type * from "./header/AccordionHeader.js";
                export type * from "./trigger/AccordionTrigger.js";
                export type * from "./panel/AccordionPanel.js";
            """,
            "accordion/index.parts.d.ts" to """
                export { AccordionRoot as Root } from "./root/AccordionRoot.js";
                export { AccordionItem as Item } from "./item/AccordionItem.js";
                export { AccordionHeader as Header } from "./header/AccordionHeader.js";
                export { AccordionTrigger as Trigger } from "./trigger/AccordionTrigger.js";
                export { AccordionPanel as Panel } from "./panel/AccordionPanel.js";
            """,
            ROOT to """
                export declare const AccordionRoot: {
                  <Value = any>(props: AccordionRoot.Props<Value>): React.JSX.Element;
                };
                export type AccordionValue<Value = any> = Value[];
                export interface AccordionRootState<Value = any> {
                  value: AccordionValue<Value>;
                  disabled: boolean;
                  orientation: Orientation;
                }
                export interface AccordionRootProps<Value = any> extends BaseUIComponentProps<'div', AccordionRoot.State<Value>> {
                  value?: AccordionValue<Value> | undefined;
                  defaultValue?: AccordionValue<Value> | undefined;
                  disabled?: boolean | undefined;
                  hiddenUntilFound?: boolean | undefined;
                  keepMounted?: boolean | undefined;
                  loopFocus?: boolean | undefined;
                  onValueChange?: ((value: AccordionValue<Value>, eventDetails: AccordionRootChangeEventDetails) => void) | undefined;
                  multiple?: boolean | undefined;
                  orientation?: Orientation | undefined;
                }
                export type AccordionRootChangeEventReason = typeof REASONS.triggerPress | typeof REASONS.none;
                export type AccordionRootChangeEventDetails = BaseUIChangeEventDetails<AccordionRoot.ChangeEventReason>;
                export declare namespace AccordionRoot {
                  type Value<TValue = any> = AccordionValue<TValue>;
                  type State<TValue = any> = AccordionRootState<TValue>;
                  type Props<TValue = any> = AccordionRootProps<TValue>;
                  type ChangeEventReason = AccordionRootChangeEventReason;
                  type ChangeEventDetails = AccordionRootChangeEventDetails;
                }
            """,
            ITEM to """
                export declare const AccordionItem: React.ForwardRefExoticComponent<Omit<AccordionItemProps, "ref"> & React.RefAttributes<HTMLDivElement>>;
                export interface AccordionItemState extends AccordionRootState {
                  hidden: boolean;
                  index: number;
                  open: boolean;
                }
                export interface AccordionItemProps extends BaseUIComponentProps<'div', AccordionItemState>, Partial<Pick<UseCollapsibleRootParameters, 'disabled'>> {
                  value?: any;
                  onOpenChange?: ((open: boolean, eventDetails: AccordionItem.ChangeEventDetails) => void) | undefined;
                }
                export type AccordionItemChangeEventReason = typeof REASONS.triggerPress | typeof REASONS.none;
                export type AccordionItemChangeEventDetails = BaseUIChangeEventDetails<AccordionItem.ChangeEventReason>;
                export declare namespace AccordionItem {
                  type State = AccordionItemState;
                  type Props = AccordionItemProps;
                  type ChangeEventReason = AccordionItemChangeEventReason;
                  type ChangeEventDetails = AccordionItemChangeEventDetails;
                }
            """,
            HEADER to """
                export declare const AccordionHeader: React.ForwardRefExoticComponent<Omit<AccordionHeaderProps, "ref"> & React.RefAttributes<HTMLHeadingElement>>;
                export interface AccordionHeaderState extends AccordionItemState {}
                export interface AccordionHeaderProps extends BaseUIComponentProps<'h3', AccordionHeaderState> {}
                export declare namespace AccordionHeader {
                  type State = AccordionHeaderState;
                  type Props = AccordionHeaderProps;
                }
            """,
            TRIGGER to """
                export declare const AccordionTrigger: React.ForwardRefExoticComponent<Omit<AccordionTriggerProps, "ref"> & React.RefAttributes<HTMLElement>>;
                export interface AccordionTriggerState extends AccordionItemState {}
                export interface AccordionTriggerProps extends NativeButtonProps, BaseUIComponentProps<'button', AccordionTriggerState> {}
                export declare namespace AccordionTrigger {
                  type State = AccordionTriggerState;
                  type Props = AccordionTriggerProps;
                }
            """,
            PANEL to """
                export declare const AccordionPanel: React.ForwardRefExoticComponent<Omit<AccordionPanelProps, "ref"> & React.RefAttributes<HTMLDivElement>>;
                export interface AccordionPanelState extends AccordionItemState {
                  transitionStatus: TransitionStatus;
                }
                export interface AccordionPanelProps extends BaseUIComponentProps<'div', AccordionPanelState>, Pick<AccordionRoot.Props, 'hiddenUntilFound' | 'keepMounted'> {}
                export declare namespace AccordionPanel {
                  type State = AccordionPanelState;
                  type Props = AccordionPanelProps;
                }
            """,
            COLLAPSIBLE to """
                export interface UseCollapsibleRootParameters {
                  open?: boolean | undefined;
                  defaultOpen?: boolean | undefined;
                  onOpenChange: (open: boolean, eventDetails: CollapsibleRoot.ChangeEventDetails) => void;
                  disabled: boolean;
                }
            """,
        )
    }
}
