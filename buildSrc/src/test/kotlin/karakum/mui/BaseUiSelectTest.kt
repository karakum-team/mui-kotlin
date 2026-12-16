package karakum.mui

import java.io.File
import kotlin.io.path.createTempDirectory
import kotlin.test.*

class BaseUiSelectTest {
    @Test
    fun keepsCommonGenericCallbacksAndSeparatesOpenDetailsFromValueDetails() {
        withFixture("SelectRoot", root) { file ->
            val known = BASE_UI_SELECT_KNOWN_TYPES
            val aliases = buildBaseUiAliases(listOf(file))
            val converted = convertDefinitions(
                definitionFile = file,
                typesOnly = true,
                keepEmptyBodyParents = true,
                collapseMemberValueObjects = true,
                nullableUndefined = true,
                knownTypes = known,
                preprocess = {
                    adaptBaseUiSelectChangeEventDetails(
                        adaptBaseUiContent(adaptBaseUiSelectRoot(it, reasons), aliases, known),
                    )
                },
            )
            val result = converted.main

            assertContains(result, "external interface SelectRootCommonProps<Value>: react.PropsWithChildren")
            assertContains(result, "var inputRef: react.Ref<web.html.HTMLInputElement>?")
            assertContains(result, "var actionsRef: react.RefObject<SelectRootActions>?")
            assertContains(result, "var onOpenChange: ((open: Boolean, eventDetails: SelectRootOpenChangeEventDetails)->Unit)?")
            for (name in listOf("itemToStringLabel", "itemToStringValue"))
                assertContains(result, "var $name: ((itemValue: Value)->String)?")
            assertContains(result, "var isItemEqualToValue: ((itemValue: Value, value: Value)->Boolean)?")
            for (name in listOf("multiple", "value", "defaultValue", "onValueChange"))
                assertFalse(Regex("(?m)^var $name:").containsMatchIn(result))
            assertContains(result, "external interface SelectRootOpenChangeEventDetails: SelectRootChangeEventDetails")
            assertContains(result, "var preventUnmountOnClose: ()->Unit")
            assertContains(result, "external interface SelectRootChangeEventDetails : SelectRootChangeEventBase")
            assertContains(converted.extensions.joinToString("\n"), "@JsValue(\"item-press\")")
            assertContains(result, "fun unmount ()")
            assertContains(result, "fun close ()")
            assertContains(result, "var items: Any? /* Record<string, React.ReactNode> | ReadonlyArray<{")
            assertContains(result, "value: any;")
            assertContains(result, "ReadonlyArray<Group<any>>")
        }
    }

    @Test
    fun rejectsDriftInConditionalAliasesModeCallbacksAndCommonValueCallbacks() {
        val changes = listOf(
            "readonly Value[] : Value" to "readonly Value[] | null : Value",
            "? Value[] : Value" to "? readonly Value[] : Value",
            "Multiple extends true ? never : null" to "Multiple extends true ? null : never",
            "SelectInputValue<Value, Multiple> | null | undefined" to "SelectInputValue<Value, Multiple> | undefined",
            "eventDetails: SelectRootChangeEventDetails" to "eventDetails: SelectRootOpenChangeEventDetails",
            "eventDetails: SelectRootOpenChangeEventDetails" to "eventDetails: SelectRootChangeEventDetails",
            "itemToStringLabel?: ((itemValue: Value) => string)" to "itemToStringLabel?: ((itemValue: unknown) => string)",
            "itemToStringValue?: ((itemValue: Value) => string)" to "itemToStringValue?: ((itemValue: Value) => number)",
            "isItemEqualToValue?: ((itemValue: Value, value: Value) => boolean)" to "isItemEqualToValue?: ((itemValue: Value, value: Value) => number)",
            "preventUnmountOnClose: () => void;" to "preventUnmountOnClose: (force: boolean) => void;",
        )
        for ((old, replacement) in changes) {
            require(old in root)
            assertFailsWith<IllegalArgumentException>("Must reject $replacement") {
                adaptBaseUiSelectRoot(root.replace(old, replacement), reasons)
            }
        }
    }

    @Test
    fun preservesAddedCommonPropsAndIgnoresDocumentationChanges() {
        val changed = root.replace("children?: React.ReactNode;", "newCommonProp?: string | undefined;\n  children?: React.ReactNode;")
            .replace("/** Defer unmounting. */", "/** Updated documentation. */")
        val adapted = adaptBaseUiSelectRoot(changed, reasons)
        assertContains(adapted, "newCommonProp?: string | undefined;")
        assertContains(adapted, "Updated documentation.")
        assertFalse("multiple?:" in adapted)
    }

    @Test
    fun exposesAllNineteenRuntimePartsWithOnlyRootGeneric() {
        val directory = createTempDirectory("base-ui-select-exports-").toFile()
        try {
            val parts = listOf(
                "Root", "Label", "Trigger", "Value", "Icon", "Portal", "Backdrop", "Positioner", "Popup",
                "List", "Item", "ItemIndicator", "ItemText", "Arrow", "ScrollDownArrow", "ScrollUpArrow",
                "Group", "GroupLabel", "Separator",
            ).map { BaseUiPart(it, "Select$it", directory.resolve("Select$it.d.ts")) }
            val declared = parts.mapTo(mutableSetOf()) { "${it.declaredName}Props" }
            val namespace = baseUiNamespaceObject(BaseUiModule("select", "Select", parts), declared)
            assertNotNull(namespace)
            assertEquals(19, Regex("val ").findAll(namespace).count())
            assertContains(namespace, "val Root: react.FC<SelectRootProps<*>>")
            for (part in parts.filter { it.alias != "Root" })
                assertContains(namespace, "val ${part.alias}: react.FC<${part.declaredName}Props>")
        } finally {
            directory.deleteRecursively()
        }
    }

    @Test
    fun preservesTypedSideForEveryFloatingPartAndMakesAnySelectionNullable() {
        for (part in listOf("Arrow", "Popup", "Positioner")) {
            withFixture(
                "Select$part",
                """
                export interface Select${part}Props extends BaseUIComponentProps<'div', Select${part}State> {}
                export interface Select${part}State {
                  side: Side | 'none';
                  value: any;
                }
                """.trimIndent(),
            ) { file ->
                val result = convertDefinitions(
                    definitionFile = file,
                    typesOnly = true,
                    knownTypes = BASE_UI_SELECT_KNOWN_TYPES,
                    preprocess = { adaptBaseUiContent(it, emptyMap(), BASE_UI_SELECT_KNOWN_TYPES) },
                ).main
                assertContains(result, "var side: SelectSide")
                assertContains(result, "var value: Any?")
                assertContains(baseUiStateHelpers("Select$part", result), "state: Select${part}State")
            }
        }
        val side = baseUiSelectSide("export type Side = 'top' | 'bottom' | 'inline-end';")
        assertContains(side, "sealed /* union */")
        for (value in listOf("top", "bottom", "inline-end", "none"))
            assertContains(side, "@JsValue(\"$value\")")
        assertFailsWith<IllegalArgumentException> { baseUiSelectSide("export type Side = PhysicalSide;") }
    }

    @Test
    fun preservesTheFieldLabelStateAliasAndPublicAnyItemContract() {
        withFixture(
            "SelectLabel",
            """
            export type SelectLabelState = FieldRoot.State;
            export interface SelectLabelProps extends Omit<BaseUIComponentProps<'div', SelectLabel.State>, 'id'> {}
            export declare namespace SelectLabel {
              type State = SelectLabelState;
              type Props = SelectLabelProps;
            }
            """.trimIndent(),
        ) { file ->
            val aliases = buildBaseUiAliases(listOf(file)) + ("FieldRoot.State" to "FieldRootState")
            val result = convertDefinitions(
                definitionFile = file,
                typesOnly = true,
                keepEmptyBodyParents = true,
                preprocess = { adaptBaseUiContent(it, aliases, BASE_UI_SELECT_KNOWN_TYPES) },
            ).main
            assertContains(result, "external interface SelectLabelState : FieldRootState")
            assertContains(baseUiStateHelpers("SelectLabel", result), "state: SelectLabelState")
        }
        assertEquals("Any?", kotlinType("any", knownTypes = BASE_UI_SELECT_KNOWN_TYPES))
        val children = baseUiFormattingChildrenHelper("SelectValue")
        assertContains(children, "block: (value: Any?) -> react.ReactNode?")
        assertContains(children, "children = block.unsafeCast<react.ReactNode>()")
    }

    private fun withFixture(name: String, source: String, action: (File) -> Unit) {
        val directory = createTempDirectory("base-ui-select-").toFile()
        try {
            action(directory.resolve("$name.d.ts").apply { writeText(source) })
        } finally {
            directory.deleteRecursively()
        }
    }

    private companion object {
        val reasons = "export declare const itemPress: 'item-press';\nexport declare const none: 'none';"
        val root = """
            export declare function SelectRoot<Value, Multiple extends boolean | undefined = false>(props: SelectRoot.Props<Value, Multiple>): React.JSX.Element;
            type SelectInputValue<Value, Multiple extends boolean | undefined> = Multiple extends true ? readonly Value[] : Value;
            type SelectOutputValue<Value, Multiple extends boolean | undefined> = Multiple extends true ? Value[] : Value;
            export interface SelectRootProps<Value, Multiple extends boolean | undefined = false> {
              children?: React.ReactNode;
              inputRef?: React.Ref<HTMLInputElement> | undefined;
              name?: string | undefined;
              multiple?: Multiple | undefined;
              onOpenChange?: ((open: boolean, eventDetails: SelectRootOpenChangeEventDetails) => void) | undefined;
              onOpenChangeComplete?: ((open: boolean) => void) | undefined;
              actionsRef?: React.RefObject<SelectRootActions | null> | undefined;
              items?: Record<string, React.ReactNode> | ReadonlyArray<{
                label: React.ReactNode;
                value: any;
              }> | ReadonlyArray<Group<any>> | undefined;
              itemToStringLabel?: ((itemValue: Value) => string) | undefined;
              itemToStringValue?: ((itemValue: Value) => string) | undefined;
              isItemEqualToValue?: ((itemValue: Value, value: Value) => boolean) | undefined;
              defaultValue?: SelectInputValue<Value, Multiple> | null | undefined;
              value?: SelectInputValue<Value, Multiple> | null | undefined;
              onValueChange?: ((value: SelectOutputValue<Value, Multiple> | (Multiple extends true ? never : null), eventDetails: SelectRootChangeEventDetails) => void) | undefined;
            }
            export interface SelectRootState {}
            export interface SelectRootActions {
              unmount: () => void;
              close: () => void;
            }
            export type SelectRootChangeEventReason = typeof REASONS.itemPress | typeof REASONS.none;
            export type SelectRootOpenChangeEventDetails = SelectRootChangeEventDetails & {
              /** Defer unmounting. */
              preventUnmountOnClose: () => void;
            };
            export type SelectRootChangeEventDetails = BaseUIChangeEventDetails<SelectRootChangeEventReason>;
            export declare namespace SelectRoot {
              type Props<Value, Multiple extends boolean | undefined = false> = SelectRootProps<Value, Multiple>;
              type State = SelectRootState;
            }
        """.trimIndent()
    }
}
