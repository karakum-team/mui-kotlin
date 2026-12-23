package karakum.mui

import java.io.File
import kotlin.io.path.createTempDirectory
import kotlin.test.*

class BaseUiFieldValidityTest {
    @Test
    fun emitsIndependentReadOnlySnapshotsWithOneRequiredFlagsType() = withField { directory ->
        val root = convert(directory, ROOT)
        val validity = convert(directory, VALIDITY)
        val constraints = listOf(
            "badInput", "customError", "patternMismatch", "rangeOverflow", "rangeUnderflow",
            "stepMismatch", "tooLong", "tooShort", "typeMismatch", "valueMissing",
        )
        assertPlainObject(root, "FieldValidityFlags", constraints.map { "val $it: Boolean" } + "val valid: Boolean?")
        val common = listOf(
            "val error: String",
            "val errors: ReadonlyArray<String>",
            "val value: Any?",
            "val initialValue: Any?",
        )
        assertPlainObject(root, "FieldValidityData", common + "val state: FieldValidityFlags")
        assertPlainObject(
            validity, "FieldValidityState",
            common + listOf("val validity: FieldValidityFlags", "val transitionStatus: TransitionStatus?"),
        )
        assertFalse("FieldValidityData" in validity)
        assertFalse("FieldValidityFlags" in convertDefinitions(directory.resolve(VALIDITY), typesOnly = true).main)
    }

    @Test
    fun keepsFollowingDeclarationsWhenClosingBraceIndentationChanges() = withField { directory ->
        val root = directory.resolve(ROOT)
        val expected = convert(directory, ROOT)
        val source = root.readText()
        val reformatted = source.replace("\n  };", "\n};")
            .replace("initialValue: unknown;\n}", "initialValue: unknown;\n  }")
        assertContains(reformatted, "\n};")
        assertContains(reformatted, "initialValue: unknown;\n  }")
        root.writeText(reformatted)
        validateBaseUiFieldValidity(directory)
        assertEquals(expected, convert(directory, ROOT))
    }

    @Test
    fun keepsTheCallbackRequiredWithANullableResultAndPreservesFormValidation() = withField { directory ->
        val validity = convert(directory, VALIDITY)
        assertContains(validity, "var children: (state: FieldValidityState) -> react.ReactNode?")
        assertContains(validity.replace(Regex("""\s+"""), ""), "externalinterfaceFieldValidityProps:react.Props{")
        assertFalse("@JsPlainObject\nexternal interface FieldValidityProps" in validity)

        validateBaseUiFieldFormTypes(directory.resolve(ROOT).readText())
        val root = convert(directory, ROOT)
        assertContains(root, "var validate: ((value: Any?, formValues: FormValues) -> FieldValidationResult?)?")
        assertContains(root, "var validationMode: FormValidationMode?")
        assertContains(root, "var actionsRef: react.RefObject<FieldRootActions>?")
        assertContains(root, "var valid: Boolean?")
        assertFalse("@JsPlainObject\nexternal interface FieldRootState" in root)
    }

    @Test
    fun rejectsChangesToTheNestedConstraintsAndCommonFields() = withField { directory ->
        drift(
            directory, ROOT,
            "state: {" to "state?: {",
            "badInput: boolean;" to "",
            "customError: boolean;" to "customError?: boolean;",
            "typeMismatch: boolean;" to "typeMismatch: string;",
            "valid: boolean | null;" to "valid: boolean;",
            "valueMissing: boolean;" to "valueMissing: boolean; additional: boolean;",
            "error: string;" to "error?: string;",
            "errors: string[];" to "errors: string;",
            "value: unknown;" to "value: string;",
            "initialValue: unknown;" to "initialValue: unknown; extra: unknown;",
        )
    }

    @Test
    fun rejectsChangesToTheOmissionIndexedAccessAndRenderCallback() = withField { directory ->
        drift(
            directory, VALIDITY,
            "../root/FieldRoot.js" to "../root/Other.js",
            "Omit<FieldValidityData, 'state'>" to "FieldValidityData",
            "'state'>" to "'state' | 'value'>",
            "FieldValidityData['state']" to "FieldValidityData['errors']",
            "validity:" to "validity?:",
            "transitionStatus: TransitionStatus;" to "transitionStatus: string;",
            "React.FC<FieldValidity.Props>" to "React.FC<FieldRoot.Props>",
            "children:" to "children?:",
            "(state: FieldValidityState)" to "(state: FieldValidityData)",
            "=> React.ReactNode" to "=> string",
            "type State = FieldValidityState;" to "type State = FieldValidityData;",
        )
    }

    @Test
    fun rejectsMissingOrReboundExports() = withField { directory ->
        drift(
            directory, "field/index.d.ts",
            "export * as Field " to "export * as Other ",
            "export type * from \"./root/FieldRoot.js\";" to "",
            "export type * from \"./validity/FieldValidity.js\";" to "",
        )
        drift(
            directory, "field/index.parts.d.ts",
            "FieldRoot as Root" to "FieldRoot as Group",
            "FieldValidity as Validity" to "FieldValidity as Status",
            "export type { FieldValidityData" to "export { FieldValidityData",
            "FieldValidityData as ValidityData" to "FieldValidityState as ValidityData",
        )
    }

    @Test
    fun keepsValidityDataTypeOnlyAndAllSevenPartsInTheInstalledPackageWhenPresent() {
        val directory = listOf(File("build/js/node_modules/@base-ui/react"), File("../build/js/node_modules/@base-ui/react"))
            .firstOrNull(File::isDirectory) ?: return
        validateBaseUiFieldValidity(directory)
        val module = baseUiModules(directory, setOf("field")).single()
        val declared = module.parts.map { "${it.declaredName}Props" }.toSet()
        val namespace = assertNotNull(baseUiNamespaceObject(module, declared) { fail(it) })
        assertContains(namespace, "val Validity: react.FC<FieldValidityProps>")
        assertEquals(
            listOf("Control", "Description", "Error", "Item", "Label", "Root", "Validity"),
            runtimeDeclarations(namespace).single().members,
        )
        assertContains(convert(directory, ROOT), "val state: FieldValidityFlags")
        assertContains(convert(directory, VALIDITY), "val validity: FieldValidityFlags")
    }

    private fun convert(directory: File, path: String): String {
        val aliases = buildBaseUiAliases(listOf(directory.resolve(ROOT), directory.resolve(VALIDITY))) +
                mapOf("Form.Values" to "FormValues", "Form.ValidationMode" to "FormValidationMode")
        val knownTypes = BASE_UI_FIELD_VALIDITY_KNOWN_TYPES + ("TransitionStatus" to "TransitionStatus?") +
                if (path == ROOT) BASE_UI_FIELD_FORM_KNOWN_TYPES else emptyMap()
        return convertDefinitions(
            definitionFile = directory.resolve(path),
            typesOnly = true,
            keepEmptyBodyParents = true,
            collapseMemberValueObjects = true,
            nullableUndefined = true,
            knownTypes = knownTypes,
            jsPlainObject = { it in BASE_UI_FIELD_VALIDITY_PLAIN_OBJECTS },
            preprocess = {
                val adapted = if (path == ROOT) adaptBaseUiFieldValidityRoot(it) else adaptBaseUiFieldValidity(it)
                adaptBaseUiContent(adapted, aliases, knownTypes)
            },
        ).main
    }

    private fun assertPlainObject(source: String, name: String, expected: List<String>) {
        val header = "@JsPlainObject\nexternal interface $name {"
        assertContains(source, header)
        val fields = source.substringAfter(header).substringBefore('}').lineSequence()
            .map(String::trim).filter { it.startsWith("val ") || it.startsWith("var ") }
        assertEquals(expected.sorted(), fields.sorted().toList(), name)
    }

    private fun drift(directory: File, path: String, vararg changes: Pair<String, String>) {
        val file = directory.resolve(path)
        val original = file.readText()
        for ((before, after) in changes) {
            require(before in original) { "Missing fixture text: $before" }
            file.writeText(original.replaceFirst(before, after))
            assertFailsWith<IllegalArgumentException>("$path: $before -> $after") {
                validateBaseUiFieldValidity(directory)
            }
        }
        file.writeText(original)
    }

    private fun withField(test: (File) -> Unit) {
        val directory = createTempDirectory("base-ui-field-validity-").toFile()
        try {
            for ((path, source) in fixtures) {
                directory.resolve(path).apply {
                    parentFile.mkdirs()
                    writeText(source.trimIndent())
                }
            }
            validateBaseUiFieldValidity(directory)
            test(directory)
        } finally {
            directory.deleteRecursively()
        }
    }

    private companion object {
        const val ROOT = "field/root/FieldRoot.d.ts"
        const val VALIDITY = "field/validity/FieldValidity.d.ts"

        // @base-ui/react 1.9.0 with unrelated parts, props and documentation removed.
        val fixtures = mapOf(
            "field/index.d.ts" to """
                export * as Field from "./index.parts.js";
                export type * from "./root/FieldRoot.js";
                export type * from "./validity/FieldValidity.js";
            """,
            "field/index.parts.d.ts" to """
                export { FieldRoot as Root } from "./root/FieldRoot.js";
                export { FieldValidity as Validity } from "./validity/FieldValidity.js";
                export type { FieldValidityData as ValidityData } from "./root/FieldRoot.js";
            """,
            ROOT to """
                export interface FieldValidityData {
                  state: {
                    badInput: boolean;
                    customError: boolean;
                    patternMismatch: boolean;
                    rangeOverflow: boolean;
                    rangeUnderflow: boolean;
                    stepMismatch: boolean;
                    tooLong: boolean;
                    tooShort: boolean;
                    typeMismatch: boolean;
                    valueMissing: boolean;
                    valid: boolean | null;
                  };
                  error: string;
                  errors: string[];
                  value: unknown;
                  initialValue: unknown;
                }
                export interface FieldRootActions {
                  validate: () => void;
                }
                export interface FieldRootState {
                  valid: boolean | null;
                }
                export interface FieldRootProps extends BaseUIComponentProps<'div', FieldRootState> {
                  validate?: ((value: unknown, formValues: Form.Values) => string | string[] | null | void | Promise<string | string[] | null | void>) | undefined;
                  validationMode?: Form.ValidationMode | undefined;
                  actionsRef?: React.RefObject<FieldRoot.Actions | null> | undefined;
                }
                export declare namespace FieldRoot {
                  type Actions = FieldRootActions;
                }
            """,
            VALIDITY to """
                import type { FieldValidityData } from "../root/FieldRoot.js";
                import type { TransitionStatus } from "../../internals/useTransitionStatus.js";
                export declare const FieldValidity: React.FC<FieldValidity.Props>;
                export interface FieldValidityState extends Omit<FieldValidityData, 'state'> {
                  validity: FieldValidityData['state'];
                  transitionStatus: TransitionStatus;
                }
                export interface FieldValidityProps {
                  children: (state: FieldValidityState) => React.ReactNode;
                }
                export declare namespace FieldValidity {
                  type State = FieldValidityState;
                  type Props = FieldValidityProps;
                }
            """,
        )
    }
}
