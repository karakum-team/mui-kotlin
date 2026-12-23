package playground.samples.baseui

import baseui.*
import emotion.react.Global
import emotion.react.styles
import js.array.ReadonlyArray
import js.objects.recordOf
import js.objects.unsafeJso
import js.promise.Promise
import js.promise.PromiseResolve
import playground.shell.*
import react.*
import react.dom.html.FormHTMLAttributes
import react.dom.html.ReactHTML.button
import react.dom.html.ReactHTML.div
import react.dom.html.ReactHTML.form
import react.dom.html.ReactHTML.h3
import react.dom.html.ReactHTML.p
import react.dom.html.ReactHTML.section
import web.animations.awaitAnimationFrame
import web.aria.*
import web.autofill.*
import web.cssom.*
import web.cssom.LineStyle.Companion.solid
import web.dom.ElementId
import web.dom.document
import web.html.*
import playground.shell.Ref as SampleRef

// The consumer owns this view of the registered field names and values.
private external interface FormProfileValues : FormValues {
    val email: String
    val confirm: String
}

private external interface FormFieldStatusProps : Props {
    var prefix: String
}

private val FormFieldStatus = FC<FormFieldStatusProps> { props ->
    Field.Validity {
        children = { state ->
            StatusLine.create {
                id = "${props.prefix}-validity"
                className = ClassName("bui-form-validity")
                fields = listOf(
                    "valid" to state.validity.valid,
                    "errors" to state.errors.size,
                    "messages" to state.errors.joinToString("|"),
                    "first" to state.error,
                    "custom" to state.validity.customError,
                    "missing" to state.validity.valueMissing,
                    "value" to state.value,
                    "initial" to state.initialValue,
                )
            }
        }
    }
}

// A lowercase named callback also avoids Base UI mistaking Kotlin's generated lambda name for a component.
private fun renderFormElement(
    nativeProps: FormHTMLAttributes<HTMLFormElement>,
    @Suppress("UNUSED_PARAMETER") state: FormState,
): ReactElement<*> =
    form.create {
        +nativeProps
        title = "native noValidate=${nativeProps.noValidate}"
    }

private data class FormPendingValidation(val value: String, val resolve: PromiseResolve<FormError?>)

val FormSample: Sample = Sample(
    id = "form",
    library = Libraries.BaseUi,
    title = "Form",
    kind = Kind.Check,
    covers = listOf(
        "Direct Form FC, generic FormProps, standard create and default record submission",
        "FormValues/FormErrors, string and array FormError and FieldValidationResult factories",
        "Typed submit details, native onSubmit order, DOM ref and native form render props",
        "Shared validation modes, field override, cross-field validation and invalid focus",
        "Mixed external errors, per-field clearing, FormActions and FieldRootActions",
        "Promise validation and submission while an availability response is pending",
        "Field.Validity verdict, first and multiple local errors, initial and validated values",
    ),
    fileName = "FormSample.kt",
    refs = listOf(SampleRef("Base UI Form", "https://base-ui.com/react/components/form")),
    notes = "Submit empty fields to focus the first invalid input. Email inherits the selected form mode; " +
            "confirmation always validates on change. Use matching @example.com addresses for a successful typed " +
            "submission. Add server errors to see valid=false even with no local messages, then edit each field " +
            "to clear its error. Submit the availability form and compare the pending verdict with the result " +
            "after finishing the check. ‘taken’ fails asynchronously even though submission already ran.",
    content = FC<Props> {
        var email by useState("")
        var confirmation by useState("")
        var mode by useState(FormValidationMode.onBlur)
        var externalErrors by useState<FormErrors?>(null)
        var submissions by useState(0)
        var submittedValues by useState("-")
        var submitDetails by useState("-")
        var lastAction by useState("-")
        var serverBatches by useState(0)
        var handle by useState("taken")
        var pendingCount by useState(0)
        var asyncSubmissions by useState(0)
        var asyncSnapshot by useState("-")
        var asyncResult by useState("not-checked")
        var domChecks by useState<List<Check>?>(null)
        val actions = useRef<FormActions>()
        val fieldActions = useRef<FieldRootActions>()
        val nativeForm = useRef<HTMLFormElement>(null)
        val submitOrder = useRef("")
        val nativeSubmissions = useRef(0)
        val pending = useMemo { mutableListOf<FormPendingValidation>() }
        val component: FC<FormProps<*>> = Form
        val typedElement = component.create<FormProps<FormProfileValues>>()
        val recordElement = Form.create {
            onFormSubmit = { values, _ -> values["email"] }
        }
        val mixedErrors: FormErrors = recordOf(
            "email" to FormError("This email is already registered."),
            "confirm" to FormError(arrayOf("Confirmation needs review.", "Please enter it again.")),
        )

        useEffect(email, confirmation, mode, submissions, serverBatches, lastAction, handle, pendingCount) {
            awaitAnimationFrame()
            val element = document.getElementById(ElementId("form-profile"))
            val emailInput = document.getElementById(ElementId("form-email"))
            val confirmInput = document.getElementById(ElementId("form-confirm"))
            domChecks = listOf(
                Check(
                    "The native form ref and forwarded render props reach the same form",
                    nativeForm.current == element && element?.tagName == "FORM" &&
                            nativeForm.current?.noValidate == true &&
                            element.getAttribute("title") == "native noValidate=true",
                ),
                Check(
                    "Form className and style callbacks reach the native element",
                    element?.classList?.contains(ClassName("bui-form-profile")) == true &&
                            nativeForm.current?.style?.display == "block",
                ),
                Check(
                    "Both action refs receive imperative handles",
                    actions.current != null && fieldActions.current != null,
                ),
                Check(
                    "Field labels target the named controls",
                    document.querySelector("label[for=form-email]") != null &&
                            document.querySelector("label[for=form-confirm]") != null &&
                            emailInput?.getAttribute("name") == "email" && confirmInput?.getAttribute("name") == "confirm",
                ),
                Check(
                    "Descriptions remain associated with each input",
                    emailInput?.getAttribute("aria-describedby")?.split(" ")?.contains("form-email-description") == true &&
                            confirmInput?.getAttribute("aria-describedby")?.split(" ")?.contains("form-confirm-description") == true,
                ),
                Check(
                    "All three Field.Validity verdicts agree with the control attributes",
                    listOf("form-email", "form-confirm", "form-handle").all { prefix ->
                        val control = document.getElementById(ElementId(prefix)) ?: return@all false
                        val valid = when {
                            control.hasAttribute(FieldControlDataAttributes.invalid) -> false
                            control.hasAttribute(FieldControlDataAttributes.valid) -> true
                            else -> null
                        }
                        val status = document.getElementById(ElementId("${prefix}-validity"))
                        status?.textContent?.startsWith("valid=$valid ") == true
                    },
                ),
                Check(
                    "Successful submits run native onSubmit before the typed callback",
                    submissions == nativeSubmissions.current && (submissions == 0 || submitOrder.current == "react>typed"),
                ),
            )
        }

        Global {
            styles {
                ".bui-form-sample" {
                    maxWidth = 850.px
                    color = Color("#182230")
                }
                ".bui-form-columns" {
                    display = Display.flex
                    flexWrap = FlexWrap.wrap
                    gap = 20.px
                    alignItems = AlignItems.flexStart
                }
                ".bui-form-card" {
                    boxSizing = BoxSizing.borderBox
                    width = 400.px
                    maxWidth = 100.pct
                    padding = 18.px
                    border = Border(1.px, solid, Color("#d0d5dd"))
                    borderRadius = 10.px
                    backgroundColor = NamedColor.white
                }
                ".bui-form-card h3" {
                    marginTop = 0.px
                    marginBottom = 8.px
                    fontSize = 17.px
                }
                ".bui-form-help" {
                    color = Color("#475467")
                    fontSize = 13.px
                    lineHeight = number(1.5)
                }
                ".bui-form-field" {
                    display = Display.flex
                    flexDirection = FlexDirection.column
                    gap = 6.px
                    marginTop = 18.px
                }
                ".bui-form-label" {
                    fontSize = 14.px
                    fontWeight = FontWeight.bold
                }
                ".bui-form-control" {
                    boxSizing = BoxSizing.borderBox
                    width = 100.pct
                    padding = Padding(9.px, 10.px)
                    border = Border(1.px, solid, Color("#98a2b3"))
                    borderRadius = 6.px
                    color = Color("#182230")
                    backgroundColor = NamedColor.white
                    fontSize = 14.px
                }
                ".bui-form-control[aria-invalid=true]" { borderColor = Color("#b42318") }
                ".bui-form-control:focus-visible, .bui-form-actions button:focus-visible, .bui-form-modes button:focus-visible" {
                    outline = Outline(2.px, solid, Color("#175cd3"))
                    outlineOffset = 2.px
                }
                ".bui-form-description" {
                    color = Color("#475467")
                    fontSize = 12.px
                }
                ".bui-form-error" {
                    color = Color("#b42318")
                    fontSize = 13.px
                }
                ".bui-form-error ul" {
                    margin = 0.px
                    paddingLeft = 18.px
                }
                ".bui-form-validity.pg-status" {
                    fontSize = 11.px
                    margin = 0.px
                    color = Color("#667085")
                    overflowWrap = OverflowWrap.anywhere
                }
                ".bui-form-actions, .bui-form-modes" {
                    display = Display.flex
                    flexWrap = FlexWrap.wrap
                    gap = 7.px
                    marginTop = 14.px
                }
                ".bui-form-actions button, .bui-form-modes button" {
                    padding = Padding(7.px, 10.px)
                    border = Border(1.px, solid, Color("#d0d5dd"))
                    borderRadius = 6.px
                    backgroundColor = NamedColor.white
                    color = Color("#344054")
                    cursor = Cursor.pointer
                    fontSize = 12.px
                }
                ".bui-form-actions .bui-form-primary, .bui-form-modes button[aria-pressed=true]" {
                    backgroundColor = Color("#175cd3")
                    borderColor = Color("#175cd3")
                    color = NamedColor.white
                }
                ".bui-form-actions button:disabled" {
                    opacity = number(0.5)
                    cursor = Cursor.default
                }
                ".bui-form-status" {
                    fontSize = 12.px
                    overflowWrap = OverflowWrap.anywhere
                }
            }
        }
        CheckList {
            id = "form-api-checks"
            checks = listOf(
                Check(
                    "The direct FC supports typed and default standard React creation",
                    typedElement.type == component && recordElement.type == component
                ),
                Check(
                    "Mixed error factories preserve a string and an array in the same record",
                    jsTypeOf(mixedErrors["email"]) == "string" &&
                            mixedErrors["confirm"].unsafeCast<ReadonlyArray<String>>().size == 2
                ),
            )
        }
        section {
            className = ClassName("bui-form-sample")
            div {
                className = ClassName("bui-form-columns")
                div {
                    className = ClassName("bui-form-card")
                    h3 { +"Create a profile" }
                    p {
                        className = ClassName("bui-form-help")
                        +"Email follows the form mode. Confirmation validates on every change and must match email."
                    }
                    div {
                        className = ClassName("bui-form-modes")
                        role = AriaRole.group
                        ariaLabel = "Form validation mode"
                        for ((validationMode, label) in listOf(
                            FormValidationMode.onBlur to "On blur",
                            FormValidationMode.onSubmit to "On submit",
                            FormValidationMode.onChange to "On change",
                        )) {
                            button {
                                key = Key(validationMode.toString())
                                id = ElementId("form-mode-$validationMode")
                                type = ButtonType.button
                                ariaPressed = if (mode == validationMode) AriaPressed.`true` else AriaPressed.`false`
                                onClick = {
                                    mode = validationMode
                                    externalErrors = null
                                }
                                +label
                            }
                        }
                    }
                    Form<FormProps<FormProfileValues>> {
                        key = Key(mode.toString())
                        id = ElementId("form-profile")
                        ref = nativeForm
                        actionsRef = actions
                        validationMode = mode
                        errors = externalErrors
                        className { _: FormState -> ClassName("bui-form-profile") }
                        style { _: FormState -> unsafeJso<CSSProperties> { display = Display.block } }
                        render(::renderFormElement)
                        onSubmit = { event ->
                            nativeSubmissions.current = (nativeSubmissions.current ?: 0) + 1
                            submitOrder.current = "react"
                            submitDetails = "react:${event.type}"
                        }
                        onFormSubmit = { values, details ->
                            submitOrder.current = "${submitOrder.current}>typed"
                            submissions += 1
                            submittedValues = "email=${values.email};confirm=${values.confirm}"
                            submitDetails = "${details.reason}/${details.event.type}/prevented=${details.event.defaultPrevented}"
                        }
                        Field.Root {
                            className = ClassName("bui-form-field")
                            name = "email"
                            validate = { value, _ ->
                                val text = value as? String
                                if (!text.isNullOrEmpty() && !text.endsWith("@example.com")) {
                                    FieldValidationResult("Use an @example.com address.")
                                } else null
                            }
                            Field.Label {
                                className = ClassName("bui-form-label")
                                +"Email"
                            }
                            Field.Control {
                                id = ElementId("form-email")
                                className = ClassName("bui-form-control")
                                type = InputType.email
                                autoComplete = AutoFillContactField.email
                                required = true
                                value = email
                                placeholder = "you@example.com"
                                onValueChange = { next, _ -> email = next }
                            }
                            Field.Description {
                                id = ElementId("form-email-description")
                                className = ClassName("bui-form-description")
                                +"Required · accepts @example.com addresses."
                            }
                            Field.Error {
                                id = ElementId("form-email-error")
                                className = ClassName("bui-form-error")
                            }
                            FormFieldStatus { prefix = "form-email" }
                        }
                        Field.Root {
                            className = ClassName("bui-form-field")
                            name = "confirm"
                            validationMode = FormValidationMode.onChange
                            actionsRef = fieldActions
                            validate = { value, values ->
                                if (value == values["email"]) null
                                else FieldValidationResult(arrayOf("Email addresses must match.", "Copy the complete email address."))
                            }
                            Field.Label {
                                className = ClassName("bui-form-label")
                                +"Confirm email"
                            }
                            Field.Control {
                                id = ElementId("form-confirm")
                                className = ClassName("bui-form-control")
                                type = InputType.email
                                autoComplete = AutoFillBase.off
                                required = true
                                value = confirmation
                                placeholder = "Repeat your email"
                                onValueChange = { next, _ -> confirmation = next }
                            }
                            Field.Description {
                                id = ElementId("form-confirm-description")
                                className = ClassName("bui-form-description")
                                +"Required · always validates on change."
                            }
                            Field.Error {
                                id = ElementId("form-confirm-error")
                                className = ClassName("bui-form-error")
                            }
                            FormFieldStatus { prefix = "form-confirm" }
                        }
                        div {
                            className = ClassName("bui-form-actions")
                            button {
                                id = ElementId("form-submit")
                                type = ButtonType.submit
                                className = ClassName("bui-form-primary")
                                +"Create profile"
                            }
                            button {
                                id = ElementId("form-server-errors")
                                type = ButtonType.button
                                onClick = {
                                    externalErrors = mixedErrors
                                    serverBatches += 1
                                }
                                +"Add server errors"
                            }
                        }
                        div {
                            className = ClassName("bui-form-actions")
                            button {
                                id = ElementId("form-validate-all")
                                type = ButtonType.button
                                onClick = {
                                    actions.current?.validate()
                                    lastAction = "form.validate()"
                                }
                                +"Validate all"
                            }
                            button {
                                id = ElementId("form-validate-email")
                                type = ButtonType.button
                                onClick = {
                                    actions.current?.validate("email")
                                    lastAction = "form.validate(email)"
                                }
                                +"Validate email"
                            }
                            button {
                                id = ElementId("form-validate-confirm")
                                type = ButtonType.button
                                onClick = {
                                    fieldActions.current?.validate()
                                    lastAction = "field.validate()"
                                }
                                +"Validate confirmation"
                            }
                        }
                    }
                }
                div {
                    className = ClassName("bui-form-card")
                    h3 { +"Check availability" }
                    p {
                        className = ClassName("bui-form-help")
                        +"Submit to start a delayed availability check. Submission continues while it is pending. "
                        +"Finish the response to see the result: ‘taken’ is unavailable."
                    }
                    Form {
                        id = ElementId("form-availability")
                        onFormSubmit = { values, details ->
                            asyncSubmissions += 1
                            asyncSnapshot = "handle=${values["handle"]};pending=${pending.isNotEmpty()};reason=${details.reason}"
                        }
                        Field.Root {
                            className = ClassName("bui-form-field")
                            name = "handle"
                            validate = { value, _ ->
                                Promise<FormError?> { resolve ->
                                    pending.add(FormPendingValidation(value as? String ?: "", resolve))
                                    pendingCount = pending.size
                                    asyncResult = "pending"
                                }
                            }
                            Field.Label {
                                className = ClassName("bui-form-label")
                                +"Profile name"
                            }
                            Field.Control {
                                id = ElementId("form-handle")
                                autoComplete = AutoFillNormalField.username
                                className = ClassName("bui-form-control")
                                value = handle
                                onValueChange = { next, _ -> handle = next }
                            }
                            Field.Description {
                                className = ClassName("bui-form-description")
                                +"Try ‘taken’, then a different name. The form uses the default onSubmit mode."
                            }
                            Field.Error {
                                id = ElementId("form-handle-error")
                                className = ClassName("bui-form-error")
                            }
                            FormFieldStatus { prefix = "form-handle" }
                        }
                        div {
                            className = ClassName("bui-form-actions")
                            button {
                                id = ElementId("form-async-submit")
                                type = ButtonType.submit
                                className = ClassName("bui-form-primary")
                                +"Submit availability"
                            }
                            button {
                                id = ElementId("form-finish-check")
                                type = ButtonType.button
                                disabled = pendingCount == 0
                                onClick = {
                                    val responses = pending.toList()
                                    pending.clear()
                                    for (response in responses) response.resolve(
                                        if (response.value == "taken") FormError("This profile name is taken.") else null,
                                    )
                                    pendingCount = 0
                                    asyncResult = if (responses.lastOrNull()?.value == "taken") "unavailable" else "available"
                                }
                                +"Finish availability check"
                            }
                        }
                    }
                    StatusLine {
                        id = "form-async-status"
                        className = ClassName("bui-form-status")
                        ariaLive = AriaLive.polite
                        fields = listOf(
                            "submissions" to asyncSubmissions,
                            "pending" to pendingCount,
                            "result" to asyncResult,
                            "snapshot" to asyncSnapshot,
                        )
                    }
                }
            }
            StatusLine {
                id = "form-status"
                className = ClassName("bui-form-status")
                ariaLive = AriaLive.polite
                fields = listOf(
                    "mode" to mode,
                    "submissions" to submissions,
                    "values" to submittedValues,
                    "details" to submitDetails,
                    "order" to submitOrder.current,
                    "action" to lastAction,
                    "serverBatches" to serverBatches,
                )
            }
        }
        domChecks?.let { committed ->
            CheckList {
                id = "form-dom-checks"
                checks = committed
            }
        }
    },
)
