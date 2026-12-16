package karakum.mui

/**
 * Form has one generic props contract. Keep its record bound and use React's standard generic
 * builders, while validating the upstream shapes represented by the explicit Kotlin declarations.
 */
internal fun baseUiFormDeclarations(form: String, context: String, reasonParts: String): String {
    requireFormDeclaration(
        form,
        """
        export declare const Form: {
          <FormValues extends Record<string, any> = Record<string, any>>(props: Form.Props<FormValues> & {
            ref?: React.Ref<HTMLFormElement> | undefined;
          }): React.JSX.Element;
        };
        """.trimIndent(),
    )
    requireFormMembers(
        form,
        "export interface FormProps<FormValues extends Record<string, any> = Record<string, any>> extends BaseUIComponentProps<'form', FormState, React.ComponentPropsWithRef<'form'>> {",
        listOf(
            "validationMode?: FormValidationMode | undefined",
            "errors?: FormContext['errors'] | undefined",
            "onFormSubmit?: ((formValues: FormValues, eventDetails: Form.SubmitEventDetails) => void) | undefined",
            "actionsRef?: React.RefObject<Form.Actions | null> | undefined",
        ),
    )
    requireFormMembers(form, "export interface FormActions {", listOf("validate: (fieldName?: string | undefined) => void"))
    requireFormMembers(form, "export interface FormState {", emptyList())
    requireFormMembers(
        form,
        "export declare namespace Form {",
        listOf(
            "type Props<FormValues extends Record<string, any> = Record<string, any>> = FormProps<FormValues>",
            "type State = FormState", "type Actions = FormActions", "type ValidationMode = FormValidationMode",
            "type SubmitEventReason = FormSubmitEventReason", "type SubmitEventDetails = FormSubmitEventDetails",
            "type Values<FormValues extends Record<string, any> = Record<string, any>> = FormValues",
        ),
    )
    requireFormDeclaration(form, "export type FormValidationMode = 'onSubmit' | 'onBlur' | 'onChange';")
    requireFormDeclaration(form, "export type FormSubmitEventReason = typeof REASONS.none;")
    requireFormDeclaration(form, "export type FormSubmitEventDetails = BaseUIGenericEventDetails<Form.SubmitEventReason>;")
    requireFormDeclaration(context, "export type Errors = Record<string, string | string[]>;")
    requireFormMember(context, "export interface FormContext {", "errors: Errors")

    val reason = resolveBaseUiReasonAlias("FormSubmitEventReason", "typeof REASONS.none", reasonParts)
    val reasonUnion = requireNotNull(convertUnion(reason.removePrefix("export type ").removeSuffix(";")))
    val modeUnion = requireNotNull(convertUnion("FormValidationMode = 'onSubmit' | 'onBlur' | 'onChange'"))
    return "$BASE_UI_FORM_DECLARATIONS\n\n$reasonUnion\n\n$modeUnion"
}

/** These known types are scoped to FieldRoot, after its Form namespace references are flattened. */
internal val BASE_UI_FIELD_FORM_KNOWN_TYPES = mapOf(
    "FormValues" to "FormValues",
    "FormValidationMode" to "FormValidationMode",
    "React.RefObject<FieldRootActions | null>" to "react.RefObject<FieldRootActions>",
    "(value: unknown, formValues: FormValues) => string | string[] | null | void | Promise<string | string[] | null | void>" to
            "(value: Any?, formValues: FormValues) -> FieldValidationResult?",
)

internal fun validateBaseUiFieldFormTypes(field: String) {
    val header = "export interface FieldRootProps extends BaseUIComponentProps<'div', FieldRootState> {"
    requireFormMember(
        field,
        header,
        "validate?: ((value: unknown, formValues: Form.Values) => string | string[] | null | void | Promise<string | string[] | null | void>) | undefined",
    )
    requireFormMember(field, header, "validationMode?: Form.ValidationMode | undefined")
    requireFormMember(field, header, "actionsRef?: React.RefObject<FieldRoot.Actions | null> | undefined")
    requireFormMembers(field, "export interface FieldRootActions {", listOf("validate: () => void"))
}

private fun canonicalFormSource(content: String): String = content
    .replace(Regex("/\\*[\\s\\S]*?\\*/"), "")
    .replace(Regex("\\s+"), "")

private fun requireFormDeclaration(content: String, declaration: String) {
    val source = canonicalFormSource(content)
    val expected = canonicalFormSource(declaration)
    val matches = Regex("(?<![A-Za-z0-9_$])${Regex.escape(expected)}").findAll(source).toList()
    require(matches.size == 1) { "Unsupported Form declaration: $declaration" }
}

private fun requireFormMembers(content: String, header: String, members: List<String>) {
    val actual = formMembers(content, header)
    val expected = members.map(::canonicalFormSource)
    require(actual.size == expected.size && actual.toSet() == expected.toSet()) {
        "Unsupported Form members in $header: $actual"
    }
}

private fun requireFormMember(content: String, header: String, member: String) {
    val expected = canonicalFormSource(member)
    require(formMembers(content, header).count { it == expected } == 1) {
        "Unsupported Form member in $header: $member"
    }
}

private fun formMembers(content: String, header: String): List<String> {
    val source = canonicalFormSource(content)
    val expectedHeader = canonicalFormSource(header)
    val starts = Regex("(?<![A-Za-z0-9_$])${Regex.escape(expectedHeader)}").findAll(source).toList()
    require(starts.size == 1) { "Unsupported Form declaration: $header" }
    var start = starts.single().range.last + 1
    var depth = 1
    val result = mutableListOf<String>()
    for (index in start until source.length) {
        when (source[index]) {
            '{' -> depth++
            '}' -> if (--depth == 0) {
                require(index == start) { "Unterminated Form member in $header" }
                return result
            }

            ';' -> if (depth == 1) {
                source.substring(start, index).takeIf(String::isNotEmpty)?.let(result::add)
                start = index + 1
            }
        }
    }
    error("Unclosed Form declaration: $header")
}

private val BASE_UI_FORM_DECLARATIONS = """
/** Values collected from named fields. A caller's external interface may extend this record. */
typealias FormValues = ReadonlyRecord<String, Any?>

/** External errors keyed by the corresponding Field.Root name. */
typealias FormErrors = ReadonlyRecord<String, FormError>

/** One or more validation messages, preserving the JavaScript string or array. */
sealed /* union */
external interface FormError

inline fun FormError(value: String): FormError =
unsafeCast(value)

inline fun FormError(value: js.array.ReadonlyArray<String>): FormError =
unsafeCast(value)

/**
 * Return null for success, a message factory result for a synchronous error, or a Promise<FormError?>.
 * A pending asynchronous result does not block form submission.
 */
typealias FieldValidationResult = PromiseResult<FormError?>

inline fun FieldValidationResult(value: String): FieldValidationResult =
PromiseResult(FormError(value))

inline fun FieldValidationResult(value: js.array.ReadonlyArray<String>): FieldValidationResult =
PromiseResult(FormError(value))

/**
 * A native form with consolidated validation. Values describes the expected field names and values;
 * Kotlin cannot verify that the mounted fields match this interface. The default receiver is FormValues.
 */
external interface FormProps<Values : FormValues> : BaseUiFormProps {
    /** A Field.Root validationMode takes precedence. The default is onSubmit. */
    var validationMode: FormValidationMode?
    /** External errors keyed by Field.Root name; cleared when the corresponding field changes. */
    var errors: FormErrors?
    /** Called after synchronous validation succeeds, with the native submit default prevented. */
    var onFormSubmit: ((values: Values, details: FormSubmitEventDetails) -> Unit)?
    var actionsRef: react.RefObject<FormActions>?
}

external interface FormActions {
    /** Validate all fields, or only the named field. */
    fun validate(fieldName: String = definedExternally)
}

@JsPlainObject
external interface FormState

/** Generic submit details have no cancellation methods. */
@JsPlainObject
external interface FormSubmitEventDetails {
    val event: web.events.Event
    val reason: FormSubmitEventReason
}
""".trimIndent()

internal fun baseUiFormExtensions(): String = """
/** Sets the state-dependent class name. */
fun <Values : FormValues> FormProps<Values>.className(
block: (state: FormState) -> web.cssom.ClassName?,
) {
className = block
}

/** Sets the state-dependent style. */
fun <Values : FormValues> FormProps<Values>.style(
block: (state: FormState) -> react.CSSProperties?,
) {
style = block
}

/**
 * Sets the render callback with native form props, including its ref and submit handler.
 * Spread these props onto the returned form element to preserve Base UI's behavior.
 */
fun <Values : FormValues> FormProps<Values>.render(
block: (props: react.dom.html.FormHTMLAttributes<web.html.HTMLFormElement>, state: FormState) -> react.ReactElement<*>,
) {
render = block
}
""".trimIndent()
