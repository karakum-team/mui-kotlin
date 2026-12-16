package karakum.mui

import java.io.File
import kotlin.io.path.createTempDirectory
import kotlin.test.*

class BaseUiAutocompleteTest {
    @Test
    fun exposesTwentyOnePartsAndBothCoreFilteringFunctions() {
        val parts = PART_NAMES.map { alias ->
            val name = if (alias in LOCAL_PARTS) "Autocomplete$alias" else "Combobox$alias"
            BaseUiPart(alias, name, File("missing/$name.d.ts"))
        } + BASE_UI_AUTOCOMPLETE_NAMESPACE_EXPORTS.map { (alias, name) ->
            BaseUiPart(alias, name, File("missing/$name.d.ts"))
        }
        val declared = parts.filter { it.alias in PART_NAMES }.mapTo(mutableSetOf()) { "${it.declaredName}Props" }
        val diagnostics = mutableListOf<String>()
        val namespace = assertNotNull(baseUiNamespaceObject(BaseUiModule("autocomplete", "Autocomplete", parts), declared, diagnostics::add))

        assertTrue(diagnostics.isEmpty())
        assertEquals(21, Regex("(?m)^val ").findAll(namespace).count())
        assertContains(namespace, "val Root: react.FC<AutocompleteRootProps<*>>")
        for (part in parts.filter { it.alias in PART_NAMES && it.alias != "Root" })
            assertContains(namespace, "val ${part.alias}: react.FC<${part.declaredName}Props>")
        assertContains(namespace, "fun useFilter(")
        assertContains(namespace, "fun <T : Any> useFilteredItems(): js.array.ReadonlyArray<T>")
        assertFalse("Omitted" in namespace)
        assertFalse("createItems" in namespace)

        for (badParts in listOf(
            parts.filter { it.alias != "useFilter" },
            parts.map { if (it.alias == "useFilter") it.copy(declaredName = "useComboboxFilter") else it },
        )) {
            assertFailsWith<IllegalArgumentException> {
                baseUiNamespaceObject(BaseUiModule("autocomplete", "Autocomplete", badParts), declared)
            }
        }
    }

    @Test
    fun retainsValueNodeChildrenWithAStringRenderer() = withPackage { root ->
        val source = """
            export interface AutocompleteValueState {}
            export interface AutocompleteValueProps {
              children?: React.ReactNode | ((value: string) => React.ReactNode);
            }
        """.trimIndent()
        val file = root.source("AutocompleteValue.d.ts", source)
        val body = convertPart(file)
        assertContains(body, "external interface AutocompleteValueProps:")
        assertContains(body, "react.PropsWithChildren")
        assertFalse(Regex("(?m)^var children:").containsMatchIn(body))
        val helper = baseUiAutocompleteChildrenHelper("AutocompleteValue")
        assertContains(helper, "block: (value: String) -> react.ReactNode?")
        assertContains(helper, "children = unsafeCast<react.ReactNode>(block)")
        assertEquals("", baseUiAutocompleteChildrenHelper("ComboboxValue"))
        assertEquals("", baseUiAutocompleteChildrenHelper("AutocompleteList"))
        assertFailsWith<IllegalArgumentException> {
            adaptBaseUiAutocompletePart(source.replace("value: string", "value: any"))
        }
    }

    @Test
    fun preservesTheSixLocalContractsAndThirtySharedAliasesFromPinnedTypings() {
        val reactDir = installedReact() ?: return
        // InputGroup inherits Field.Root.State through the cross-module namespace alias.
        val modules = baseUiModules(reactDir, setOf("autocomplete", "field"))
        val module = modules.single { it.id == "autocomplete" }
        assertEquals("Autocomplete", module.namespace)
        assertEquals((PART_NAMES + BASE_UI_AUTOCOMPLETE_NAMESPACE_EXPORTS.keys).toSet(), module.parts.map { it.alias }.toSet())
        assertEquals(23, module.parts.size)
        val aliases = buildBaseUiAliases(modules.flatMap { it.parts }.map { it.file }, modules)
        val declared = module.parts.filter { it.alias in PART_NAMES }
            .flatMap { listOf("${it.declaredName}Props", "${it.declaredName}State") }.toSet()
        val typeAliases = baseUiAutocompleteTypeAliases(module, declared)
        assertEquals(30, Regex("(?m)^typealias ").findAll(typeAliases).count())
        for (part in module.parts.filter { it.declaredName.startsWith("Combobox") }) {
            for (suffix in listOf("Props", "State"))
                assertContains(typeAliases, "typealias Autocomplete${part.alias}$suffix = ${part.declaredName}$suffix")
        }
        assertTrue(runtimeDeclarations(typeAliases).isEmpty())
        assertFailsWith<IllegalArgumentException> { baseUiAutocompleteTypeAliases(module, declared - "ComboboxInputState") }
        assertFailsWith<IllegalArgumentException> { baseUiAutocompleteTypeAliases(module, declared + "AutocompleteInputProps") }

        for (part in module.parts.filter { it.alias in LOCAL_PARTS && it.alias != "Root" }) {
            val body = convertPart(part.file, aliases)
            assertContains(body, "external interface ${part.declaredName}Props")
            assertContains(body, "external interface ${part.declaredName}State")
            val plain = part.declaredName !in BASE_UI_AUTOCOMPLETE_FIELD_STATE_PARTS
            assertEquals(plain, "@JsPlainObject" in body, part.alias)
            assertFalse("placeholder" in body, part.alias)
            assertFalse("selected:" in body, part.alias)
            when (part.alias) {
                "Trigger", "InputGroup" -> {
                    assertContains(body, "FieldRootState")
                    assertContains(body, "var open: Boolean")
                    assertContains(body, "var popupSide: Side?")
                }

                "Item" -> {
                    assertContains(body, "val highlighted: Boolean")
                    assertContains(body, "val disabled: Boolean")
                    assertContains(body, "var value: Any?")
                    assertContains(body, "var index: Int?")
                    assertContains(body, "var onClick: react.dom.events.EventHandler<BaseUIMouseEvent<web.html.HTMLDivElement>>?")
                    // The existing shared DOM parent retains id: tracked utility-type gap 19.
                    assertContains(body, "BaseUiDivProps")
                }

                "Separator" -> {
                    assertContains(body, "var orientation: Orientation?")
                    assertContains(body, "val orientation: Orientation")
                    assertContains(body, "BaseUiDivProps")
                }
            }
            if (part.alias != "Value") {
                val helpers = baseUiStateHelpers(part.declaredName, body)
                for (helper in listOf("className", "style", "render"))
                    assertContains(helpers, "${part.declaredName}Props.$helper(")
                assertContains(helpers, "state: ${part.declaredName}State")
            }
        }
    }

    @Test
    fun discoversElevenMetadataObjectsIncludingClearStarReexport() {
        val reactDir = installedReact() ?: return
        val module = baseUiModules(reactDir, setOf("autocomplete")).single()
        val metadata = baseUiMetadata(reactDir, listOf(module))
        assertEquals(11, metadata.size)
        assertEquals(74, metadata.sumOf { Regex("const val ").findAll(it.body).count() })
        assertTrue(metadata.all { runtimeDeclarations(it.body).isEmpty() })
        val clear = metadata.single { it.name == "AutocompleteClearDataAttributes" }
        assertEquals(reactDir.resolve("autocomplete/clear/AutocompleteClearDataAttributes.d.ts").canonicalFile, clear.file)
        assertContains(clear.body, "object AutocompleteClearDataAttributes {")
        assertContains(clear.body, "const val disabled = \"data-disabled\"")
        val separator = metadata.single { it.name == "AutocompleteSeparatorDataAttributes" }
        assertEquals(reactDir.resolve("separator/SeparatorDataAttributes.d.ts").canonicalFile, separator.file)
        assertContains(separator.body, "const val orientation = \"data-orientation\"")
    }

    @Test
    fun metadataAllowsOnlyOnePlainRelativeReexportOfTheSameKind() = withPackage { root ->
        root.source(
            "autocomplete/index.d.ts", """
            export * as AutocompleteClearDataAttributes from "./clear/AutocompleteClearDataAttributes.js";
        """
        )
        val clear = root.source(
            "autocomplete/clear/AutocompleteClearDataAttributes.d.ts", """
            export * from "../../combobox/clear/ComboboxClearDataAttributes.js";
        """
        )
        val target = root.source(
            "combobox/clear/ComboboxClearDataAttributes.d.ts", """
            /** Present when disabled. */
            export declare const disabled = "data-disabled";
        """
        )
        val modules = listOf(BaseUiModule("autocomplete", "Autocomplete", emptyList()))
        val body = baseUiMetadata(root, modules).single().body
        assertContains(body, "/** Present when disabled. */")
        assertContains(body, "const val disabled = \"data-disabled\"")

        for (source in listOf(
            "export * from \"@base-ui/react/combobox\";",
            "export * from \"./AutocompleteClearDataAttributes.js\";",
            "export * from \"../../combobox/clear/MissingDataAttributes.js\";",
            "export * from \"../../combobox/clear/ComboboxClearCssVars.js\";",
            "export * from \"../../combobox/clear/ComboboxClearDataAttributes.js\"; export declare const extra = \"data-extra\";",
            "export * from \"../../combobox/clear/ComboboxClearDataAttributes.js\"; export * from \"./OtherDataAttributes.js\";",
        )) {
            clear.writeText(source)
            assertFailsWith<IllegalArgumentException>(source) { baseUiMetadata(root, modules) }
        }
        root.source("combobox/clear/ComboboxClearCssVars.d.ts", "export declare const width = \"--width\";")
        clear.writeText("export * from \"../../combobox/clear/ComboboxClearCssVars.js\";")
        assertFailsWith<IllegalArgumentException> { baseUiMetadata(root, modules) }

        clear.writeText("export * from \"../../combobox/clear/ComboboxClearDataAttributes.js\";")
        target.writeText("export * from \"../../autocomplete/clear/AutocompleteClearDataAttributes.js\";")
        assertFailsWith<IllegalArgumentException> { baseUiMetadata(root, modules) }
    }

    private fun convertPart(file: File, aliases: Map<String, String> = emptyMap()): String = convertDefinitions(
        definitionFile = file,
        typesOnly = true,
        keepEmptyBodyParents = true,
        collapseMemberValueObjects = true,
        nullableUndefined = true,
        knownTypes = BASE_UI_COMBOBOX_KNOWN_TYPES + BASE_UI_INDEXED_ACCESS_TYPES + mapOf("Side" to "Side"),
        jsPlainObject = { it.endsWith("State") && it.removeSuffix("State") !in BASE_UI_AUTOCOMPLETE_FIELD_STATE_PARTS },
        preprocess = { adaptBaseUiContent(adaptBaseUiAutocompletePart(it), aliases, BASE_UI_COMBOBOX_KNOWN_TYPES) },
    ).main

    private fun installedReact(): File? =
        listOf(File("build/js/node_modules/@base-ui/react"), File("../build/js/node_modules/@base-ui/react"))
            .firstOrNull { it.isDirectory }

    private fun File.source(path: String, text: String): File = resolve(path).apply {
        parentFile.mkdirs()
        writeText(text.trimIndent())
    }

    private fun withPackage(block: (File) -> Unit) {
        val directory = createTempDirectory("base-ui-autocomplete-").toFile()
        try {
            block(directory)
        } finally {
            directory.deleteRecursively()
        }
    }

    private companion object {
        val PART_NAMES = listOf(
            "Root", "Value", "Trigger", "Input", "InputGroup", "Icon", "Clear", "List", "Status", "Portal",
            "Backdrop", "Positioner", "Popup", "Arrow", "Group", "GroupLabel", "Item", "Row", "Collection", "Empty", "Separator",
        )
        val LOCAL_PARTS = setOf("Root", "Value", "Trigger", "InputGroup", "Item", "Separator")
    }
}
