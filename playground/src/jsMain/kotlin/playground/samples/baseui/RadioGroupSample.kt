package playground.samples.baseui

import baseui.Radio
import baseui.RadioGroup
import baseui.RadioGroupChangeEventDetails
import baseui.RadioGroupProps
import baseui.RadioGroupState
import baseui.RadioIndicatorState
import baseui.RadioRootProps
import baseui.RadioRootState
import baseui.className
import baseui.render
import baseui.style
import emotion.react.Global
import emotion.react.styles
import js.objects.unsafeJso
import playground.shell.Check
import playground.shell.CheckList
import playground.shell.Kind
import playground.shell.Libraries
import playground.shell.Ref
import playground.shell.Sample
import playground.shell.StatusLine
import react.CSSProperties
import react.FC
import react.Key
import react.Props
import react.create
import react.dom.html.ReactHTML.button
import react.dom.html.ReactHTML.label
import react.dom.html.ReactHTML.p
import react.dom.html.ReactHTML.section
import react.dom.html.ReactHTML.span
import react.useEffect
import react.useState
import web.aria.AriaLive
import web.aria.polite
import web.cssom.AlignItems
import web.cssom.Border
import web.cssom.BoxSizing
import web.cssom.ClassName
import web.cssom.Color
import web.cssom.Cursor
import web.cssom.Display
import web.cssom.FlexDirection
import web.cssom.FontWeight
import web.cssom.JustifyContent
import web.cssom.LineStyle.Companion.solid
import web.cssom.NamedColor
import web.cssom.Outline
import web.cssom.OverflowWrap
import web.cssom.number
import web.cssom.pct
import web.cssom.px
import web.dom.ElementId
import web.dom.document
import web.html.ButtonType
import web.html.button

private val deliveryOptions = listOf(
    "standard" to "Standard · 3–5 days",
    "express" to "Express · 1–2 days",
    "pickup" to "Pickup · unavailable",
    "overnight" to "Overnight · next day",
)

private data class RadioChange(
    val count: Int = 0,
    val value: String = "standard",
    val reason: String = "-",
    val event: String = "-",
)

val RadioGroupSample: Sample = Sample(
    id = "radio-group",
    library = Libraries.BaseUi,
    title = "Radio Group",
    kind = Kind.Check,
    covers = listOf(
        "RadioGroup and Radio.Root/Indicator",
        "RadioGroupProps<String> value and inferred callback value",
        "RadioGroupChangeEventDetails reason and event",
        "RadioGroupState / RadioRootState / RadioIndicatorState helpers",
        "label activation, four arrow keys, disabled options and group",
    ),
    fileName = "RadioGroupSample.kt",
    refs = listOf(
        Ref("docs/plans/base-ui.md", "https://github.com/karakum-team/mui-kotlin/blob/main/docs/plans/base-ui.md"),
        Ref("Base UI Radio Group", "https://base-ui.com/react/components/radio-group"),
    ),
    notes = "The controlled String value round-trips through the inferred callback parameter. Click labels or use " +
        "all four arrow keys; navigation skips Pickup and wraps. Clicking the selected option or a disabled " +
        "option must not increase the callback count. State helpers on the generic group and root receivers and " +
        "on the indicator expose checked/disabled state in classes, opacity and titles. Checks read the " +
        "committed DOM after each selection or disabled change.",
    content = FC<Props> {
        var selected by useState("standard")
        var groupDisabled by useState(false)
        val (change, setChange) = useState(RadioChange())
        var domChecks by useState<List<Check>?>(null)

        useEffect(selected, groupDisabled, change) {
            val group = document.getElementById(ElementId("radio-group-root"))
            val selectedRow = document.getElementById(ElementId("radio-group-option-$selected"))
            val selectedRadio = selectedRow?.querySelector("[role=radio]")
            val selectedInput = document.getElementById(ElementId("radio-group-$selected"))
            val pickup = document.getElementById(ElementId("radio-group-pickup"))
            domChecks = listOf(
                Check(
                    "Named radio group contains all four options",
                    group?.getAttribute("role") == "radiogroup" &&
                        group.getAttribute("aria-labelledby") == "radio-group-label" &&
                        group.querySelectorAll("[role=radio]").length == deliveryOptions.size,
                ),
                Check(
                    "Exactly one radio and native input match the controlled value",
                    group?.querySelectorAll("[role=radio][aria-checked=true]")?.length == 1 &&
                        selectedRadio?.getAttribute("aria-checked") == "true" &&
                        group.querySelectorAll("input[type=radio]:checked").length == 1 &&
                        selectedInput?.matches(":checked") == true,
                ),
                Check(
                    "Unavailable Pickup stays disabled and unselected",
                    pickup?.matches(":disabled") == true && !pickup.matches(":checked") &&
                        document.getElementById(ElementId("radio-group-option-pickup"))
                            ?.querySelector("[role=radio][data-disabled]") != null,
                ),
                Check(
                    "Selected state reaches Root and Indicator helpers",
                    selectedRadio?.matches(".radio-group-checked-true") == true &&
                        selectedRadio.getAttribute("title") == "root checked=true; readOnly=false" &&
                        selectedRadio.querySelector(".radio-group-indicator-checked-true")
                            ?.getAttribute("title") == "checked=true; disabled=$groupDisabled",
                ),
                Check(
                    "Group state reaches the className and style helpers",
                    group?.matches(".radio-group-disabled-$groupDisabled") == true &&
                        group.getAttribute("style")?.contains("opacity: ${if (groupDisabled) "0.8" else "1"}") == true,
                ),
            )
        }

        Global {
            styles {
                ".radio-group-sample" {
                    maxWidth = 480.px
                    color = Color("#182230")
                    backgroundColor = NamedColor.white
                }
                ".radio-group-label" { fontWeight = FontWeight.bold }
                ".radio-group-list" {
                    display = Display.flex
                    flexDirection = FlexDirection.column
                    gap = 8.px
                    marginBottom = 12.px
                }
                ".radio-group-option" {
                    display = Display.flex
                    alignItems = AlignItems.center
                    gap = 12.px
                    minHeight = 44.px
                    padding = 8.px
                    border = Border(1.px, solid, Color("#d0d5dd"))
                    borderRadius = 6.px
                    cursor = Cursor.pointer
                }
                ".radio-group-option-disabled" { color = Color("#667085"); cursor = Cursor.notAllowed }
                ".radio-group-radio" {
                    display = Display.inlineFlex
                    alignItems = AlignItems.center
                    justifyContent = JustifyContent.center
                    boxSizing = BoxSizing.borderBox
                    minWidth = 24.px
                    height = 24.px
                    border = Border(2.px, solid, Color("#475467"))
                    borderRadius = 50.pct
                }
                ".radio-group-radio[data-checked]" { borderColor = Color("#175cd3") }
                ".radio-group-radio[data-disabled]" { cursor = Cursor.notAllowed }
                ".radio-group-indicator" {
                    display = Display.block
                    width = 12.px
                    height = 12.px
                    borderRadius = 50.pct
                    backgroundColor = Color("#175cd3")
                }
                ".radio-group-indicator-checked-false" { opacity = number(0.0) }
                ".radio-group-radio:focus-visible, .radio-group-sample button:focus-visible" {
                    outline = Outline(3.px, solid, Color("#175cd3"))
                    outlineOffset = 3.px
                }
                ".radio-group-sample button" { minHeight = 40.px; padding = 8.px }
                ".radio-group-status" { overflowWrap = OverflowWrap.anywhere }
            }
        }

        section {
            className = ClassName("radio-group-sample")
            p {
                id = ElementId("radio-group-label")
                className = ClassName("radio-group-label")
                +"Delivery speed"
            }
            p {
                id = ElementId("radio-group-help")
                +"Click a label, or Tab to the group and use ← ↑ → ↓ to select. Pickup is unavailable."
            }

            RadioGroup<RadioGroupProps<String>> {
                id = ElementId("radio-group-root")
                ariaLabelledBy = ElementId("radio-group-label")
                ariaDescribedBy = ElementId("radio-group-help")
                name = "deliverySpeed"
                value = selected
                disabled = groupDisabled
                className { state: RadioGroupState ->
                    ClassName("radio-group-list radio-group-disabled-${state.disabled}")
                }
                style { state: RadioGroupState ->
                    unsafeJso<CSSProperties> { opacity = number(if (state.disabled) 0.8 else 1.0) }
                }
                onValueChange = { next, details: RadioGroupChangeEventDetails ->
                    selected = next
                    setChange { previous ->
                        RadioChange(previous.count + 1, next, details.reason, details.event.type.toString())
                    }
                }

                for ((optionValue, optionLabel) in deliveryOptions) {
                    label {
                        key = Key(optionValue)
                        id = ElementId("radio-group-option-$optionValue")
                        htmlFor = ElementId("radio-group-$optionValue")
                        className = ClassName("radio-group-option" + if (optionValue == "pickup") " radio-group-option-disabled" else "")
                        Radio.Root<RadioRootProps<String>> {
                            id = ElementId("radio-group-$optionValue")
                            value = optionValue
                            disabled = optionValue == "pickup"
                            className { state: RadioRootState ->
                                ClassName("radio-group-radio radio-group-checked-${state.checked}")
                            }
                            style { state: RadioRootState ->
                                unsafeJso<CSSProperties> { opacity = number(if (state.disabled) 0.45 else 1.0) }
                            }
                            render { props, state: RadioRootState ->
                                span.create { +props; title = "root checked=${state.checked}; readOnly=${state.readOnly}" }
                            }
                            Radio.Indicator {
                                keepMounted = true
                                className { state: RadioIndicatorState ->
                                    ClassName("radio-group-indicator radio-group-indicator-checked-${state.checked}")
                                }
                                render { props, state: RadioIndicatorState ->
                                    span.create { +props; title = "checked=${state.checked}; disabled=${state.disabled}" }
                                }
                            }
                        }
                        span { +optionLabel }
                    }
                }
            }

            button {
                id = ElementId("radio-group-toggle-disabled")
                type = ButtonType.button
                onClick = { groupDisabled = !groupDisabled }
                +if (groupDisabled) "Enable group" else "Disable group"
            }
            StatusLine {
                id = "radio-group-status"
                className = ClassName("radio-group-status")
                ariaLive = AriaLive.polite
                fields = listOf(
                    "selected" to selected,
                    "changes" to change.count,
                    "reason" to change.reason,
                    "event" to change.event,
                    "disabled" to groupDisabled,
                )
            }
            domChecks?.let { committedChecks ->
                CheckList {
                    id = "radio-group-checks"
                    checks = committedChecks + listOf(
                        Check("Controlled value is an enabled delivery option", selected in setOf("standard", "express", "overnight")),
                        Check(
                            "Typed callback reports the selected value, none reason and native event",
                            change.count == 0 || (change.value == selected && change.reason == "none" && change.event != "-"),
                        ),
                    )
                }
            }
        }
    },
)
