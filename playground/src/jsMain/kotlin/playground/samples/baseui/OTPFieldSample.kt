package playground.samples.baseui

import baseui.OTPField
import baseui.OTPFieldInputState
import baseui.OTPFieldRootChangeEventDetails
import baseui.OTPFieldRootChangeEventReason
import baseui.OTPFieldRootCompleteEventDetails
import baseui.OTPFieldRootCompleteEventReason
import baseui.OTPFieldRootInvalidEventDetails
import baseui.OTPFieldRootInvalidEventReason
import baseui.OTPFieldRootState
import baseui.OTPValidationType
import baseui.className
import emotion.react.Global
import emotion.react.styles
import playground.shell.Check
import playground.shell.CheckList
import playground.shell.Kind
import playground.shell.Libraries
import playground.shell.Ref
import playground.shell.Sample
import playground.shell.StatusLine
import react.FC
import react.Key
import react.Props
import react.dom.html.ReactHTML.button
import react.dom.html.ReactHTML.label
import react.dom.html.ReactHTML.p
import react.dom.html.ReactHTML.section
import react.useState
import web.aria.AriaLive
import web.aria.polite
import web.cssom.AlignItems
import web.cssom.Border
import web.cssom.BoxSizing
import web.cssom.ClassName
import web.cssom.Color
import web.cssom.Display
import web.cssom.FontWeight
import web.cssom.LineStyle.Companion.solid
import web.cssom.NamedColor
import web.cssom.Outline
import web.cssom.OverflowWrap
import web.cssom.TextAlign
import web.cssom.number
import web.cssom.px
import web.dom.ElementId
import web.html.ButtonType
import web.html.InputMode
import web.html.button
import web.html.tel

private const val OTP_LENGTH = 6

private val otpChangeReasons = setOf(
    OTPFieldRootChangeEventReason.inputChange.toString(),
    OTPFieldRootChangeEventReason.inputClear.toString(),
    OTPFieldRootChangeEventReason.inputPaste.toString(),
    OTPFieldRootChangeEventReason.keyboard.toString(),
)
private val otpInvalidReasons = setOf(
    OTPFieldRootInvalidEventReason.inputChange.toString(),
    OTPFieldRootInvalidEventReason.inputPaste.toString(),
)
private val otpCompleteReasons = setOf(
    OTPFieldRootCompleteEventReason.inputChange.toString(),
    OTPFieldRootCompleteEventReason.inputPaste.toString(),
)

private data class OTPObservation(
    val count: Int = 0,
    val value: String = "",
    val reason: String = "-",
    val event: String = "-",
)

val OTPFieldSample: Sample = Sample(
    id = "otp-field",
    library = Libraries.BaseUi,
    title = "OTPField",
    kind = Kind.Check,
    covers = listOf(
        "OTPField.Root/Input/Separator (3 parts)",
        "OTPValidationType and indexed inputMode prop",
        "OTPFieldRootState / OTPFieldInputState className helpers",
        "typed change, invalid and complete event details",
        "controlled typing, rejected characters, paste and same-value completion",
    ),
    fileName = "OTPFieldSample.kt",
    refs = listOf(
        Ref("docs/plans/base-ui.md", "https://github.com/karakum-team/mui-kotlin/blob/main/docs/plans/base-ui.md"),
        Ref("Base UI OTP Field", "https://base-ui.com/react/components/otp-field"),
    ),
    notes = "Enter six digits, try a letter, or paste a code into the first slot. Pasting the same complete " +
        "code again must increase completions without increasing changes. Each callback reports its value, " +
        "reason and native event type; the state helpers expose completion and per-slot state in DOM classes.",
    content = FC<Props> {
        var otpValue by useState("")
        val (change, setChange) = useState(OTPObservation())
        val (invalid, setInvalid) = useState(OTPObservation())
        val (complete, setComplete) = useState(OTPObservation())

        Global {
            styles {
                ".bui-otp-field-sample" {
                    maxWidth = 480.px
                    padding = 16.px
                    color = Color("#182230")
                    backgroundColor = NamedColor.white
                    fontSize = 16.px
                    lineHeight = number(1.5)
                }
                ".bui-otp-field-label" {
                    display = Display.block
                    marginBottom = 8.px
                    fontWeight = FontWeight.bold
                }
                ".bui-otp-field-root" {
                    display = Display.flex
                    alignItems = AlignItems.center
                    gap = 6.px
                    marginBottom = 12.px
                }
                ".bui-otp-field-slot" {
                    boxSizing = BoxSizing.borderBox
                    width = 40.px
                    height = 48.px
                    padding = 4.px
                    border = Border(1.px, solid, Color("#667085"))
                    borderRadius = 6.px
                    color = Color("#182230")
                    backgroundColor = NamedColor.white
                    fontSize = 24.px
                    textAlign = TextAlign.center
                }
                ".bui-otp-field-slot:focus" {
                    outline = Outline(3.px, solid, Color("#175cd3"))
                    outlineOffset = 1.px
                }
                ".bui-otp-field-root--complete .bui-otp-field-slot" {
                    borderColor = Color("#067647")
                }
                ".bui-otp-field-separator" {
                    width = 10.px
                    height = 2.px
                    backgroundColor = Color("#667085")
                }
                ".bui-otp-field-sample button" {
                    minHeight = 40.px
                    padding = 8.px
                    marginBottom = 12.px
                }
                ".bui-otp-field-status" { overflowWrap = OverflowWrap.anywhere }
            }
        }

        section {
            id = ElementId("otp-field-sample")
            className = ClassName("bui-otp-field-sample")

            CheckList {
                id = "otp-field-checks"
                checks = listOf(
                    Check("OTPField namespace is loaded", jsTypeOf(OTPField) == "object"),
                    Check(
                        "Root, Input and shared Separator exports exist",
                        jsTypeOf(OTPField.Root) != "undefined" &&
                            jsTypeOf(OTPField.Input) != "undefined" &&
                            jsTypeOf(OTPField.Separator) != "undefined",
                    ),
                    Check("Controlled value contains at most six digits", otpValue.length <= OTP_LENGTH && otpValue.all { it in '0'..'9' }),
                    Check(
                        "Complete callbacks contain six digits",
                        complete.count == 0 || (complete.value.length == OTP_LENGTH && complete.value.all { it in '0'..'9' }),
                    ),
                    Check(
                        "Change callbacks report a supported reason and event",
                        change.count == 0 || (change.reason in otpChangeReasons && change.event != "-"),
                    ),
                    Check(
                        "Invalid callbacks report input or paste events",
                        invalid.count == 0 || (invalid.reason in otpInvalidReasons && invalid.event != "-"),
                    ),
                    Check(
                        "Complete callbacks report input or paste events",
                        complete.count == 0 || (complete.reason in otpCompleteReasons && complete.event != "-"),
                    ),
                )
            }

            p { +"Type six digits. Letters are rejected. Paste a code into the first slot, then paste it again to repeat completion." }
            label {
                id = ElementId("otp-field-label")
                htmlFor = ElementId("otp-field-input")
                className = ClassName("bui-otp-field-label")
                +"Verification code"
            }
            OTPField.Root {
                id = ElementId("otp-field-input")
                length = OTP_LENGTH
                value = otpValue
                validationType = OTPValidationType.numeric
                inputMode = InputMode.tel
                name = "verificationCode"
                className { state: OTPFieldRootState ->
                    ClassName("bui-otp-field-root bui-otp-field-root--${if (state.complete) "complete" else "incomplete"} " +
                        "otp-field-length-${state.length} otp-field-filled-${state.filled} otp-field-focused-${state.focused}")
                }
                onValueChange = { next: String, details: OTPFieldRootChangeEventDetails ->
                    otpValue = next
                    setChange { previous ->
                        OTPObservation(previous.count + 1, next, details.reason, details.event.type.toString())
                    }
                }
                onValueInvalid = { attempted: String, details: OTPFieldRootInvalidEventDetails ->
                    setInvalid { previous ->
                        OTPObservation(previous.count + 1, attempted, details.reason, details.event.type.toString())
                    }
                }
                onValueComplete = { next: String, details: OTPFieldRootCompleteEventDetails ->
                    setComplete { previous ->
                        OTPObservation(previous.count + 1, next, details.reason, details.event.type.toString())
                    }
                }

                for (slotIndex in 0 until OTP_LENGTH) {
                    if (slotIndex == 3) {
                        OTPField.Separator {
                            key = Key("separator")
                            id = ElementId("otp-field-separator")
                            className = ClassName("bui-otp-field-separator")
                        }
                    }
                    OTPField.Input {
                        key = Key(slotIndex.toString())
                        if (slotIndex > 0) ariaLabel = "Verification code digit ${slotIndex + 1}"
                        className { state: OTPFieldInputState ->
                            ClassName("bui-otp-field-slot otp-field-slot-${state.index} " +
                                "otp-field-slot-length-${state.length} otp-field-slot-complete-${state.complete} " +
                                "otp-field-slot-filled-${state.filled} otp-field-slot-value-${state.value.ifEmpty { "empty" }}")
                        }
                    }
                }
            }

            button {
                id = ElementId("otp-field-reset")
                type = ButtonType.button
                onClick = {
                    otpValue = ""
                    setChange(OTPObservation())
                    setInvalid(OTPObservation())
                    setComplete(OTPObservation())
                }
                +"Reset code and observations"
            }

            StatusLine {
                id = "otp-field-status"
                className = ClassName("bui-otp-field-status")
                ariaLive = AriaLive.polite
                fields = listOf(
                    "value" to otpValue.ifEmpty { "(empty)" },
                    "complete" to (otpValue.length == OTP_LENGTH),
                    "changes" to change.count,
                    "changeReason" to change.reason,
                    "changeEvent" to change.event,
                    "invalids" to invalid.count,
                    "attempted" to invalid.value.ifEmpty { "(empty)" },
                    "invalidReason" to invalid.reason,
                    "invalidEvent" to invalid.event,
                    "completions" to complete.count,
                    "completedValue" to complete.value.ifEmpty { "(empty)" },
                    "completeReason" to complete.reason,
                    "completeEvent" to complete.event,
                )
            }
        }
    },
)
