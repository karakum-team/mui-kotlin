package karakum.mui

import java.io.File
import kotlin.io.path.createTempDirectory
import kotlin.test.*

class BaseUiFormTest {
    @Test
    fun exposesTheBoundedRecordReceiverThroughTheNamedComponentAndStandardBuilders() {
        val declarations = baseUiFormDeclarations(form, context, reasons)
        assertContains(declarations, "typealias FormValues = ReadonlyRecord<String, Any?>")
        assertContains(declarations, "external interface FormProps<Values : FormValues> : BaseUiFormProps")
        assertContains(declarations, "var onFormSubmit: ((values: Values, details: FormSubmitEventDetails) -> Unit)?")
        assertContains(declarations, "var actionsRef: react.RefObject<FormActions>?")
        assertContains(declarations, "fun validate(fieldName: String = definedExternally)")
        assertFalse("FormProps<Values : Any>" in declarations)
        assertFalse("FormProps<Values>" in declarations)

        withDefinitions { formFile, _ ->
            val module = BaseUiModule("form", null, listOf(BaseUiPart("Form", "Form", formFile)))
            val exports = baseUiDirectExports(module, baseUiDeclaredTypes(listOf(declarations)))
            assertEquals(1, exports.size)
            assertContains(exports.single().declaration, "external val Form: react.FC<FormProps<*>>")
            assertNull(baseUiNamespaceObject(module, baseUiDeclaredTypes(listOf(declarations))))
        }
        val extensions = baseUiFormExtensions()
        for (name in listOf("className", "style", "render"))
            assertContains(extensions, "fun <Values : FormValues> FormProps<Values>.$name(")
        assertContains(extensions, "props: react.dom.html.FormHTMLAttributes<web.html.HTMLFormElement>")
        assertFalse("fun Form(" in extensions)
        assertFalse("fun createForm(" in extensions)
    }

    @Test
    fun representsMixedErrorsAndImmediateOrPromisedValidationWithoutChangingTheirJavaScriptValues() {
        val declarations = baseUiFormDeclarations(form, context, reasons)
        assertContains(declarations, "typealias FormErrors = ReadonlyRecord<String, FormError>")
        assertContains(declarations, "sealed /* union */\nexternal interface FormError")
        assertContains(declarations, "var errors: FormErrors?")
        assertContains(declarations, "typealias FieldValidationResult = PromiseResult<FormError?>")
        for (type in listOf("String", "js.array.ReadonlyArray<String>")) {
            assertContains(declarations, "inline fun FormError(value: $type): FormError =\nunsafeCast(value)")
            assertContains(
                declarations,
                "inline fun FieldValidationResult(value: $type): FieldValidationResult =\nPromiseResult(FormError(value))",
            )
        }
        assertFalse("Promise.resolve" in declarations)
        assertFalse("FieldValidationResult = Any" in declarations)
    }

    @Test
    fun emitsPlainStateAndSubmitDetailsWithOnlyTheNativeEventAndNarrowReason() {
        val declarations = baseUiFormDeclarations(form, context, reasons)
        assertContains(declarations, "@JsPlainObject\nexternal interface FormState")
        assertContains(declarations, "@JsPlainObject\nexternal interface FormSubmitEventDetails {\n    val event: web.events.Event\n    val reason: FormSubmitEventReason\n}")
        assertContains(declarations.lines().joinToString("\n") { it.trimStart() }, "sealed /* union */\nexternal interface FormSubmitEventReason")
        assertContains(declarations, "@JsValue(\"none\")")
        for (mode in listOf("onSubmit", "onBlur", "onChange"))
            assertContains(declarations, "@JsValue(\"$mode\")")
        for (unexpected in listOf("cancel()", "allowPropagation()", "BaseUIChangeEventDetails", "var event:", "var reason:"))
            assertFalse(unexpected in declarations, unexpected)
    }

    @Test
    fun resolvesNestedGenericAliasesAndFieldReferencesWithoutLeakingIntoTheSharedMuiPath() {
        withDefinitions { formFile, fieldFile ->
            val aliases = buildBaseUiAliases(listOf(formFile, fieldFile))
            assertEquals("FormProps", aliases["Form.Props"])
            assertEquals("FormValues", aliases["Form.Values"])
            assertEquals("FormActions", aliases["Form.Actions"])
            assertEquals("FormValidationMode", aliases["Form.ValidationMode"])
            assertEquals("FormSubmitEventDetails", aliases["Form.SubmitEventDetails"])
            assertEquals("FieldRootActions", aliases["FieldRoot.Actions"])

            val result = convertDefinitions(
                definitionFile = fieldFile,
                typesOnly = true,
                keepEmptyBodyParents = true,
                knownTypes = BASE_UI_FIELD_FORM_KNOWN_TYPES,
                nullableUndefined = true,
                preprocess = { adaptBaseUiContent(it, aliases, BASE_UI_FIELD_FORM_KNOWN_TYPES) },
            ).main
            assertContains(result, "var validate: ((value: Any?, formValues: FormValues) -> FieldValidationResult?)?")
            assertContains(result, "var validationMode: FormValidationMode?")
            assertContains(result, "var actionsRef: react.RefObject<FieldRootActions>?")
            assertContains(result.replace(Regex("\\s+"), ""), "funvalidate()")
            assertFalse("Any? /*" in result)
            assertFalse("Form.Values" in result)

            val shared = convertDefinitions(definitionFile = fieldFile, typesOnly = true).main
            assertContains(shared, "Any? /* React.RefObject<FieldRoot.Actions | null> */")
        }
    }

    @Test
    fun rejectsContractDriftBeforeEmittingTheExplicitDeclarations() {
        val changes = listOf(
            "FormValues extends Record<string, any> = Record<string, any>" to "FormValues = unknown",
            "React.Ref<HTMLFormElement>" to "React.Ref<HTMLDivElement>",
            "React.ComponentPropsWithRef<'form'>" to "React.ComponentPropsWithoutRef<'form'>",
            "errors?: FormContext['errors']" to "errors?: Record<string, string>",
            "formValues: FormValues" to "formValues: unknown",
            "fieldName?: string | undefined" to "fieldName: string",
            "React.RefObject<Form.Actions | null>" to "React.RefObject<FieldRoot.Actions | null>",
            "'onSubmit' | 'onBlur' | 'onChange'" to "'onSubmit' | 'onChange'",
            "typeof REASONS.none" to "typeof REASONS.inputChange",
            "BaseUIGenericEventDetails<Form.SubmitEventReason>" to "BaseUIChangeEventDetails<Form.SubmitEventReason>",
            "export interface FormState {}" to "export interface FormState { submitting: boolean; }",
            "type Values<FormValues extends Record<string, any> = Record<string, any>> = FormValues" to
                    "type Values<FormValues extends Record<string, any> = Record<string, any>> = Record<string, any>",
            "validationMode?: FormValidationMode | undefined;" to "validationMode?: FormValidationMode | undefined; newProp?: boolean;",
        )
        for ((old, replacement) in changes) {
            require(old in form)
            assertFailsWith<IllegalArgumentException>(replacement) {
                baseUiFormDeclarations(form.replace(old, replacement), context, reasons)
            }
        }
        for ((old, replacement) in listOf("string | string[]" to "string", "errors: Errors" to "errors: string"))
            assertFailsWith<IllegalArgumentException>(replacement) {
                baseUiFormDeclarations(form, context.replace(old, replacement), reasons)
            }
        for (replacement in listOf("othererrors: Errors", "errors: string; } export interface Other { errors: Errors"))
            assertFailsWith<IllegalArgumentException>(replacement) {
                baseUiFormDeclarations(form, context.replace("errors: Errors", replacement), reasons)
            }
        assertFailsWith<IllegalArgumentException> { baseUiFormDeclarations(form, context, "") }
        assertEquals(
            baseUiFormDeclarations(form, context, reasons),
            baseUiFormDeclarations(form.replace("errors?:", "/** Updated documentation. */\n errors ?:"), context, reasons),
        )

        validateBaseUiFieldFormTypes(field)
        for ((old, replacement) in listOf(
            "formValues: Form.Values" to "formValues: unknown",
            "validate?:" to "revalidate?:",
            "Promise<string | string[] | null | void>" to "Promise<string>",
            "Form.ValidationMode" to "string",
            "React.RefObject<FieldRoot.Actions | null>" to "React.RefObject<Form.Actions | null>",
            "validate: () => void" to "validate: (name: string) => void",
        ))
            assertFailsWith<IllegalArgumentException>(replacement) {
                validateBaseUiFieldFormTypes(field.replace(old, replacement))
            }
    }

    @Test
    fun acceptsTheInstalledPackageAndDiscoversFormAsADirectExport() {
        val reactDir = listOf(File("build/js/node_modules/@base-ui/react"), File("../build/js/node_modules/@base-ui/react"))
            .firstOrNull(File::isDirectory) ?: return
        val modules = baseUiModules(reactDir, setOf("form"))
        assertEquals(1, modules.size)
        val module = modules.single()
        assertNull(module.namespace)
        assertEquals("Form", module.parts.single().declaredName)
        val declarations = baseUiFormDeclarations(
            module.parts.single().file.readText(),
            reactDir.resolve("internals/form-context/FormContext.d.ts").readText(),
            reactDir.resolve("internals/reason-parts.d.ts").readText(),
        )
        assertNotNull(baseUiDirectExports(module, baseUiDeclaredTypes(listOf(declarations))).singleOrNull())
        validateBaseUiFieldFormTypes(reactDir.resolve("field/root/FieldRoot.d.ts").readText())
    }

    private fun withDefinitions(block: (File, File) -> Unit) {
        val directory = createTempDirectory("base-ui-form-test-").toFile()
        try {
            val formFile = directory.resolve("Form.d.ts").apply { writeText(form) }
            val fieldFile = directory.resolve("FieldRoot.d.ts").apply { writeText(field) }
            block(formFile, fieldFile)
        } finally {
            directory.deleteRecursively()
        }
    }

    private companion object {
        const val reasons = "export declare const none: 'none';"
        const val context = "export type Errors = Record<string, string | string[]>;\nexport interface FormContext { errors: Errors; }"
        val form = """
            export declare const Form: {
              <FormValues extends Record<string, any> = Record<string, any>>(props: Form.Props<FormValues> & {
                ref?: React.Ref<HTMLFormElement> | undefined;
              }): React.JSX.Element;
            };
            export type FormSubmitEventReason = typeof REASONS.none;
            export type FormSubmitEventDetails = BaseUIGenericEventDetails<Form.SubmitEventReason>;
            export type FormValidationMode = 'onSubmit' | 'onBlur' | 'onChange';
            export interface FormActions {
              validate: (fieldName?: string | undefined) => void;
            }
            export interface FormState {}
            export interface FormProps<FormValues extends Record<string, any> = Record<string, any>> extends BaseUIComponentProps<'form', FormState, React.ComponentPropsWithRef<'form'>> {
              validationMode?: FormValidationMode | undefined;
              errors?: FormContext['errors'] | undefined;
              onFormSubmit?: ((formValues: FormValues, eventDetails: Form.SubmitEventDetails) => void) | undefined;
              actionsRef?: React.RefObject<Form.Actions | null> | undefined;
            }
            export declare namespace Form {
              type Props<FormValues extends Record<string, any> = Record<string, any>> = FormProps<FormValues>;
              type State = FormState;
              type Actions = FormActions;
              type ValidationMode = FormValidationMode;
              type SubmitEventReason = FormSubmitEventReason;
              type SubmitEventDetails = FormSubmitEventDetails;
              type Values<FormValues extends Record<string, any> = Record<string, any>> = FormValues;
            }
        """.trimIndent()
        val field = """
            export interface FieldRootActions {
              validate: () => void;
            }
            export interface FieldRootProps extends BaseUIComponentProps<'div', FieldRootState> {
              validate?: ((value: unknown, formValues: Form.Values) => string | string[] | null | void | Promise<string | string[] | null | void>) | undefined;
              validationMode?: Form.ValidationMode | undefined;
              actionsRef?: React.RefObject<FieldRoot.Actions | null> | undefined;
            }
            export declare namespace FieldRoot {
              type Actions = FieldRootActions;
            }
        """.trimIndent()
    }
}
