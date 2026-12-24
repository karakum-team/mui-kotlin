package karakum.mui

import java.io.File
import kotlin.io.path.createTempDirectory
import kotlin.test.*

class BaseUiComboboxTest {
    @Test
    fun exposesAllTwentySixPartsAndThreeNamespaceFunctions() {
        val parts = PART_NAMES.map { BaseUiPart(it, "Combobox$it", File("missing/Combobox$it.d.ts")) } +
                BASE_UI_COMBOBOX_NAMESPACE_EXPORTS.map { (alias, name) -> BaseUiPart(alias, name, File("missing/$name.d.ts")) }
        val declared = PART_NAMES.mapTo(mutableSetOf()) { "Combobox${it}Props" }
        val diagnostics = mutableListOf<String>()
        val namespace = assertNotNull(baseUiNamespaceObject(BaseUiModule("combobox", "Combobox", parts), declared, diagnostics::add))

        assertTrue(diagnostics.isEmpty())
        assertEquals(26, Regex("(?m)^val ").findAll(namespace).count())
        assertContains(namespace, "val Root: react.FC<ComboboxRootProps<*, *>>")
        for (name in PART_NAMES.filter { it != "Root" })
            assertContains(namespace, "val $name: react.FC<Combobox${name}Props>")
        for (name in BASE_UI_COMBOBOX_NAMESPACE_EXPORTS.keys)
            assertTrue(Regex("fun (?:<[^\\n]+> )?$name\\(").containsMatchIn(namespace), "Missing Combobox.$name")
        assertFalse("Omitted" in namespace)

        assertFailsWith<IllegalArgumentException> {
            baseUiNamespaceObject(BaseUiModule("combobox", "Combobox", parts.filter { it.alias != "useFilter" }), declared)
        }
        assertFailsWith<IllegalArgumentException> {
            baseUiNamespaceObject(
                BaseUiModule("combobox", "Combobox", parts.map { if (it.alias == "useFilter") it.copy(declaredName = "changedFilter") else it }),
                declared,
            )
        }
    }

    @Test
    fun retainsNodeChildrenAndAddsIndependentSourceRowAndValueCallbacks() {
        val fixtures = mapOf(
            "ComboboxList" to """
                export interface ComboboxListState {
                  empty: boolean;
                }
                export interface ComboboxListProps extends Omit<BaseUIComponentProps<'div', ComboboxListState>, 'children'> {
                  children?: React.ReactNode | ((item: any, index: number) => React.ReactNode);
                }
            """.trimIndent(),
            "ComboboxCollection" to """
                export interface ComboboxCollectionState {}
                export interface ComboboxCollectionProps {
                  children: (item: any, index: number) => React.ReactNode;
                }
            """.trimIndent(),
            "ComboboxValue" to """
                export interface ComboboxValueState {}
                export interface ComboboxValueProps {
                  children?: React.ReactNode | ((selectedValue: any) => React.ReactNode);
                  placeholder?: React.ReactNode;
                }
            """.trimIndent(),
        )
        for ((name, source) in fixtures) {
            withFixture(name, source) { file ->
                val body = convertPart(file)
                val helper = baseUiComboboxChildrenHelper(name)
                if (name == "ComboboxCollection") {
                    assertContains(body, "external interface ComboboxCollectionProps: react.Props")
                    assertContains(body, "var children: (item: Any?, index: Int) -> react.ReactNode?")
                    assertContains(helper, "children = block")
                } else {
                    assertContains(body, "react.PropsWithChildren")
                    assertFalse(Regex("(?m)^var children:").containsMatchIn(body))
                    assertContains(helper, "children = unsafeCast<react.ReactNode>(block)")
                }
                val parameters = if (name == "ComboboxValue") "selectedValue: Any?" else "item: Any?, index: Int"
                assertContains(helper, "block: ($parameters) -> react.ReactNode?")
                assertFalse("<Item" in helper)
                assertFalse("<Value" in helper)
            }
            assertFailsWith<IllegalArgumentException> {
                adaptBaseUiComboboxPart(source.replace("=> React.ReactNode", "=> string"))
            }
        }
        assertEquals("", baseUiComboboxChildrenHelper("ComboboxItem"))
        assertEquals("", baseUiComboboxChildrenHelper("SelectValue"))
    }

    @Test
    fun preservesPlainStateFamiliesWithoutAnnotatingFieldStateDescendants() {
        assertEquals(setOf("ComboboxInput", "ComboboxInputGroup", "ComboboxTrigger", "ComboboxLabel"), BASE_UI_COMBOBOX_FIELD_STATE_PARTS)
        for (part in listOf("Arrow", "Popup", "Positioner", "Item", "Input", "InputGroup", "Trigger", "Label")) {
            val name = "Combobox$part"
            val field = name in BASE_UI_COMBOBOX_FIELD_STATE_PARTS
            val parent = if (field) " extends FieldRootState" else ""
            val source = """
                export interface ${name}State$parent {
                  open: boolean;
                  popupSide: Side | null;
                }
                export interface ${name}Props extends BaseUIComponentProps<'div', ${name}State> {}
            """.trimIndent()
            withFixture(name, source) { file ->
                val body = convertPart(file)
                assertEquals(!field, "@JsPlainObject" in body, name)
                val mutability = if (field) "var" else "val"
                assertContains(body, "$mutability open: Boolean")
                assertContains(body, "$mutability popupSide: Side?")
                if (field) assertContains(body, "FieldRootState")
                val helpers = baseUiStateHelpers(name, body)
                for (helper in listOf("className", "style", "render"))
                    assertContains(helpers, "${name}Props.$helper(")
                assertContains(helpers, "state: ${name}State")
            }
        }
    }

    @Test
    fun retainsIndependentAnyValuesIntegralIndicesAndBaseUiMouseEvents() {
        withFixture(
            "ComboboxItem",
            """
                export interface ComboboxItemState {
                  selected: boolean;
                  highlighted: boolean;
                }
                export interface ComboboxItemProps extends NonNativeButtonProps, Omit<BaseUIComponentProps<'div', ComboboxItemState>, 'id'> {
                  onClick?: BaseUIComponentProps<'div', ComboboxItemState>['onClick'] | undefined;
                  index?: number | undefined;
                  value?: any;
                }
            """.trimIndent(),
        ) { file ->
            val body = convertPart(file)
            assertContains(body, "var value: Any?")
            assertContains(body, "var index: Int?")
            assertContains(body, "var onClick: react.dom.events.EventHandler<BaseUIMouseEvent<web.html.HTMLDivElement>>?")
            assertContains(body, "NonNativeButtonProps")
            assertContains(body, "BaseUiDivWithoutIdProps")
        }
        withFixture(
            "ComboboxGroup",
            """
                export interface ComboboxGroupState {}
                export interface ComboboxGroupProps extends BaseUIComponentProps<'div', ComboboxGroupState> {
                  items?: readonly any[] | undefined;
                }
            """.trimIndent(),
        ) { file ->
            val body = convertPart(file)
            assertContains(body, "var items: js.array.ReadonlyArray<Any?>?")
            assertFalse("Any? /*" in body)
        }
    }

    @Test
    fun discoversPinnedPartsOwnSeparatorAndTwelveMetadataObjects() {
        val reactDir = listOf(File("build/js/node_modules/@base-ui/react"), File("../build/js/node_modules/@base-ui/react"))
            .firstOrNull { it.isDirectory } ?: return
        val module = baseUiModules(reactDir, setOf("combobox")).single()
        assertEquals("Combobox", module.namespace)
        assertEquals((PART_NAMES + BASE_UI_COMBOBOX_NAMESPACE_EXPORTS.keys).toSet(), module.parts.map { it.alias }.toSet())
        assertEquals(29, module.parts.size)
        val separator = module.parts.single { it.alias == "Separator" }
        assertEquals("ComboboxSeparator", separator.declaredName)
        assertEquals(reactDir.resolve("combobox/separator/ComboboxSeparator.d.ts").canonicalFile, separator.file.canonicalFile)

        val metadata = baseUiMetadata(reactDir, listOf(module))
        assertEquals(12, metadata.size)
        assertEquals(79, metadata.sumOf { Regex("const val ").findAll(it.body).count() })
        assertTrue(metadata.all { runtimeDeclarations(it.body).isEmpty() })
        val separatorMetadata = metadata.single { it.name == "ComboboxSeparatorDataAttributes" }
        assertEquals(reactDir.resolve("separator/SeparatorDataAttributes.d.ts").canonicalFile, separatorMetadata.file)
        assertContains(separatorMetadata.body, "const val orientation = \"data-orientation\"")

        val aliases = buildBaseUiAliases(module.parts.map { it.file }, listOf(module))
        for (part in module.parts.filter { it.alias != "Root" && it.alias !in BASE_UI_COMBOBOX_NAMESPACE_EXPORTS }) {
            val body = convertPart(part.file, aliases)
            assertContains(body, "external interface ${part.declaredName}Props")
            assertContains(body, "external interface ${part.declaredName}State")
            assertEquals(part.declaredName !in BASE_UI_COMBOBOX_FIELD_STATE_PARTS, "@JsPlainObject" in body, part.alias)
            if (part.alias !in setOf("Collection", "Value"))
                assertContains(baseUiStateHelpers(part.declaredName, body), "state: ${part.declaredName}State")
            if (part.alias in setOf("Popup", "Portal")) {
                assertContains(body, "React.RefObject<HTMLElement")
                assertContains(body, "Any?")
            } else {
                assertFalse(Regex("(?:var|val) \\w+: Any\\? /\\*").containsMatchIn(body), "Unexpected widening in ${part.alias}: $body")
            }
        }
    }

    private fun convertPart(file: File, aliases: Map<String, String> = emptyMap()): String = convertDefinitions(
        definitionFile = file,
        typesOnly = true,
        keepEmptyBodyParents = true,
        collapseMemberValueObjects = true,
        nullableUndefined = true,
        knownTypes = BASE_UI_COMBOBOX_KNOWN_TYPES + BASE_UI_INDEXED_ACCESS_TYPES +
                mapOf("Side" to "Side", "TransitionStatus" to "TransitionStatus?"),
        jsPlainObject = { it.endsWith("State") && it.removeSuffix("State") !in BASE_UI_COMBOBOX_FIELD_STATE_PARTS },
        preprocess = { adaptBaseUiContent(adaptBaseUiComboboxPart(it), aliases, BASE_UI_COMBOBOX_KNOWN_TYPES) },
    ).main

    private fun withFixture(name: String, source: String, action: (File) -> Unit) {
        val directory = createTempDirectory("base-ui-combobox-").toFile()
        try {
            action(directory.resolve("$name.d.ts").apply { writeText(source) })
        } finally {
            directory.deleteRecursively()
        }
    }

    private companion object {
        val PART_NAMES = listOf(
            "Root", "Label", "Value", "Input", "InputGroup", "Trigger", "List", "Status", "Portal", "Backdrop",
            "Positioner", "Popup", "Arrow", "Icon", "Group", "GroupLabel", "Item", "ItemIndicator", "Chips", "Chip",
            "ChipRemove", "Row", "Collection", "Empty", "Clear", "Separator",
        )
    }
}
