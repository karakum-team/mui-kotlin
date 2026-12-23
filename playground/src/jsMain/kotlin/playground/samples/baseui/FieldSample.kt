package playground.samples.baseui

import baseui.*
import emotion.react.Global
import emotion.react.styles
import js.objects.Object
import js.objects.unsafeJso
import playground.shell.*
import playground.shell.Ref
import react.*
import react.dom.html.ReactHTML.button
import react.dom.html.ReactHTML.p
import react.dom.html.ReactHTML.span
import web.autofill.AutoFillContactField
import web.autofill.email
import web.cssom.*
import web.cssom.LineStyle.Companion.solid
import web.dom.ElementId
import web.html.InputType
import web.html.email

// Check the public factory shapes separately. Base UI 1.9.0 also spreads an internal
// `state` key into its render argument, so inspecting the runtime callback cannot test Omit.
private fun fieldValidityChecks(): List<Check> {
    val pristine = FieldValidityFlags(
        badInput = false, customError = false, patternMismatch = false,
        rangeOverflow = false, rangeUnderflow = false, stepMismatch = false,
        tooLong = false, tooShort = false, typeMismatch = false, valueMissing = false,
        valid = null,
    )
    val required = FieldValidityData(
        state = FieldValidityFlags.copy(pristine, valueMissing = true, valid = false),
        error = "Required", errors = arrayOf("Required"), value = "", initialValue = "",
    )
    val rendered = FieldValidityState(
        validity = required.state, transitionStatus = TransitionStatus.starting,
        error = required.error, errors = required.errors, value = required.value, initialValue = required.initialValue,
    )
    return listOf(
        Check(
            "Copying the flags preserves the pristine verdict",
            Object.hasOwn(pristine, "valid") && pristine.valid == null && !pristine.valueMissing &&
                required.state.valid == false && required.state.valueMissing,
        ),
        Check(
            "The data and callback factories use distinct keys for the same flags",
            rendered.validity === required.state && !Object.hasOwn(rendered, "state") &&
                !Object.hasOwn(required, "validity") && rendered.transitionStatus == TransitionStatus.starting,
        ),
    )
}

val FieldSample: Sample = Sample(
    id = "field",
    library = Libraries.BaseUi,
    title = "Field",
    kind = Kind.Check,
    covers = listOf(
        "Field.Root/Label/Control/Description/Error/Validity/Item (7 parts)",
        "className/style/render state helpers",
        "FieldControlChangeEventDetails",
        "FieldRootActions via actionsRef",
        "TransitionStatus sealed type",
        "FieldValidityFlags, FieldValidityData and FieldValidityState factories",
        "Field.Validity callback with typed constraints, nullable verdict and optional output",
    ),
    fileName = "FieldSample.kt",
    refs = listOf(
        Ref("docs/plans/base-ui.md", "https://github.com/karakum-team/mui-kotlin/blob/main/docs/plans/base-ui.md"),
        Ref(
            "What only the sample can catch",
            "https://github.com/karakum-team/mui-kotlin/blob/main/docs/plans/base-ui.md#what-only-the-sample-can-catch",
        ),
        Ref("8faa8911", "https://github.com/karakum-team/mui-kotlin/commit/8faa8911"),
    ),
    notes = "Validate the empty email to see the required flag. Try an incomplete address, then a different " +
        "domain to isolate the custom error. An @example.com address shows the success message and " +
        "`leaving=true` as the error transitions out.",
    content = FC<Props> {
        var address by useState("")
        var lastChange by useState("-")
        var lastAction by useState("-")
        val actions = useRef<FieldRootActions>(null)

        Global {
            styles {
                ".bui-field-root" {
                    display = Display.flex
                    flexDirection = FlexDirection.column
                    gap = 4.px
                    width = 320.px
                    maxWidth = 100.pct
                    marginBottom = 24.px
                    fontSize = 13.px
                }

                ".bui-field-label" { color = Color("#666666") }
                ".bui-field-label--filled" { color = Color("#111111") }

                ".bui-field-control" {
                    padding = 6.px
                    border = Border(1.px, solid, Color("#cccccc"))
                    borderRadius = 4.px
                }
                ".bui-field-control--invalid" { borderColor = Color("#c00000") }
                ".bui-field-control--valid" { borderColor = Color("#0a7d00") }

                ".bui-field-description" { color = Color("#888888") }
                ".bui-field-error" { color = Color("#c00000") }
                ".bui-field-status, .bui-field-validity" { overflowWrap = OverflowWrap.anywhere }
                ".bui-field-validity" {
                    color = Color("#444444")
                    margin = 0.px
                }

                ".bui-field-item" {
                    display = Display.flex
                    flexDirection = FlexDirection.column
                    gap = 2.px
                    padding = 6.px
                    border = Border(1.px, solid, Color("#eeeeee"))
                    borderRadius = 4.px
                }
            }
        }

        CheckList {
            id = "field-api-checks"
            checks = fieldValidityChecks()
        }
        StatusLine {
            id = "field-status"
            fields = listOf(
                "email" to address,
                "change" to lastChange,
                "action" to lastAction,
            )
            className = ClassName("bui-field-status")
        }

        Field.Root {
            // Value arm of `className`, alongside the state-typed helpers used further down.
            className = ClassName("bui-field-root")

            name = "email"

            // Standalone fields share Form's validation modes. Validate while typing without a Form.
            validationMode = FormValidationMode.onChange
            validationDebounceTime = 0

            validate = { value, _ ->
                val text = value as? String
                if (!text.isNullOrEmpty() && !text.endsWith("@example.com")) {
                    FieldValidationResult("Must be an @example.com address")
                }
                else null
            }

            actionsRef = actions

            Field.Label {
                // `filled` comes from `FieldRootState`, which every one of these state types inherits and
                // declares nothing else of its own.
                className { state ->
                    if (state.filled) ClassName("bui-field-label bui-field-label--filled")
                    else ClassName("bui-field-label")
                }
                // Explicit rather than defaulted, so a rename upstream fails here.
                nativeLabel = true
                +"Email"
            }

            Field.Control {
                required = true
                type = InputType.email
                autoComplete = AutoFillContactField.email
                placeholder = "you@example.com"
                value = address

                className { state ->
                    when (state.valid) {
                        false -> ClassName("bui-field-control bui-field-control--invalid")
                        true -> ClassName("bui-field-control bui-field-control--valid")
                        else -> ClassName("bui-field-control")
                    }
                }

                // Typed end to end: `value` is a `String` and `eventDetails` is the generated
                // `FieldControlChangeEventDetails`, whose `reason` comes from the hand-written
                // `BaseUIChangeEventDetails` parent.
                onValueChange = { next: String, details: FieldControlChangeEventDetails ->
                    address = next
                    lastChange = "${next.length}ch/${details.reason}"
                }
            }

            Field.Description {
                className = ClassName("bui-field-description")

                // Callback arm of `render`. `+props` is what carries the generated `id` that the control's
                // `aria-describedby` points at — drop it and the description stops being announced while
                // still looking right. No children in the builder, since `+props` already has them.
                render { props, _ -> p.create { +props } }

                +"Only @example.com addresses are accepted."
            }

            // `match = true` keeps the native message container mounted even when empty.
            Field.Error {
                // Interpolating `transitionStatus` yields the bare JavaScript string, the way every seskar
                // union does — the class is `bui-field-error--null` while nothing is transitioning. The
                // *comparison* against a member of the sealed type is in `Field.Validity` below, which
                // stays mounted long enough to observe it; this part is being removed when its own status
                // becomes `ending`.
                className { state -> ClassName("bui-field-error bui-field-error--${state.transitionStatus}") }
                match = true
            }

            // `match` also takes a `keyof ValidityState`, which is the other arm of the same `Any?`.
            Field.Error {
                className = ClassName("bui-field-error bui-field-error--required")
                match = "valueMissing"
                +"An email address is required."
            }

            Field.Validity {
                children = { state ->
                    val flags = state.validity
                    StatusLine.create {
                        id = "field-validity"
                        className = ClassName("bui-field-validity")
                        fields = listOf(
                            "valid" to flags.valid,
                            "missing" to flags.valueMissing,
                            "typeMismatch" to flags.typeMismatch,
                            "custom" to flags.customError,
                            "errors" to state.errors.size,
                            "status" to state.transitionStatus,
                            "leaving" to (state.transitionStatus == TransitionStatus.ending),
                            "other" to (flags.badInput || flags.patternMismatch || flags.rangeOverflow ||
                                flags.rangeUnderflow || flags.stepMismatch || flags.tooLong || flags.tooShort),
                            "value" to state.value,
                            "initial" to state.initialValue,
                            "first" to state.error,
                        )
                    }
                }
            }

            Field.Validity {
                children = { state ->
                    if (state.validity.valid == true) span.create {
                        id = ElementId("field-accepted")
                        +"Address accepted."
                    } else null
                }
            }

            button {
                className = ClassName("bui-field-validate")
                // Calling the typed handle proves that Base UI fills it at runtime.
                onClick = {
                    val handle = actions.current
                    lastAction = if (handle == null) "actionsRef never filled" else {
                        handle.validate()
                        "validate() called"
                    }
                }
                +"Validate imperatively"
            }
        }

        // `Field.Item` is the grouping shape `checkbox-group` and `radio-group` will reuse: its own label
        // and description around one control, inside a field that owns the name.
        Field.Root {
            className = ClassName("bui-field-root")
            name = "nickname"

            // The control belongs to Field.Item and has its own label below.
            span {
                className = ClassName("bui-field-label")
                +"Nickname"
            }

            Field.Item {
                className { state ->
                    // `touched` is `FieldRootState` again, reached through `FieldItemState`, which upstream
                    // declares with an empty body.
                    ClassName("bui-field-item bui-field-item--${if (state.touched) "touched" else "pristine"}")
                }

                // Callback arm of `style`, over the part's own state.
                style { state ->
                    unsafeJso<CSSProperties> {
                        opacity = if (state.disabled) number(0.5) else number(1.0)
                    }
                }

                Field.Label {
                    className = ClassName("bui-field-label")
                    +"Display name"
                }

                Field.Control {
                    className = ClassName("bui-field-control")
                    placeholder = "optional"
                }

                Field.Description {
                    className = ClassName("bui-field-description")
                    +"Shown next to your comments."
                }
            }
        }
    },
)
