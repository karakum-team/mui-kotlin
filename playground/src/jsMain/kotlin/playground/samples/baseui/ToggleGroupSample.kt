package playground.samples.baseui

import baseui.Orientation
import baseui.Toggle
import baseui.ToggleChangeEventDetails
import baseui.ToggleGroup
import baseui.ToggleGroupChangeEventDetails
import baseui.ToggleGroupProps
import baseui.ToggleGroupState
import baseui.ToggleProps
import baseui.ToggleState
import baseui.className
import baseui.render
import baseui.style
import emotion.react.Global
import emotion.react.styles
import js.array.ReadonlyArray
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
import react.dom.html.ReactHTML.div
import react.dom.html.ReactHTML.p
import react.dom.html.ReactHTML.section
import react.useEffect
import react.useState
import web.aria.AriaLive
import web.aria.polite
import web.cssom.Border
import web.cssom.ClassName
import web.cssom.Color
import web.cssom.Cursor
import web.cssom.Display
import web.cssom.FlexDirection
import web.cssom.FlexWrap
import web.cssom.FontWeight
import web.cssom.LineStyle.Companion.solid
import web.cssom.NamedColor
import web.cssom.Outline
import web.cssom.OverflowWrap
import web.cssom.number
import web.cssom.px
import web.dom.ElementId
import web.dom.document
import web.html.ButtonType
import web.html.button

private val alignments = listOf("left" to "Left", "center" to "Center", "right" to "Right")
private val formats = listOf("bold" to "Bold", "italic" to "Italic", "underline" to "Underline", "strike" to "Strike")
private val orientations = listOf(Orientation.horizontal to "Horizontal", Orientation.vertical to "Vertical")

// Shared by `defaultValue` and the status, so the status matches the uncontrolled group before its first change.
private val defaultFormats: ReadonlyArray<String> = arrayOf("bold")

private data class ToggleChange(
    val count: Int = 0,
    val values: String = "-",
    val reason: String = "-",
    val event: String = "-",
)

private fun Orientation.label(): String =
    if (this == Orientation.vertical) "vertical" else "horizontal"

val ToggleGroupSample: Sample = Sample(
    id = "toggle-group",
    library = Libraries.BaseUi,
    title = "Toggle Group",
    kind = Kind.Check,
    covers = listOf(
        "Toggle (standalone) and ToggleGroup with Toggle items",
        "ToggleProps<String> pressed / defaultPressed / onPressedChange with ToggleChangeEventDetails",
        "ToggleGroupProps<String> controlled value and ReadonlyArray<String> callback, single and multiple",
        "ToggleGroupProps<Orientation> / ToggleProps<Orientation>: a seskar union as the value type",
        "orientation, disabled, loopFocus, defaultValue, disabled item",
        "ToggleState / ToggleGroupState className, style and render helpers",
    ),
    fileName = "ToggleGroupSample.kt",
    refs = listOf(
        Ref("docs/plans/base-ui.md", "https://github.com/karakum-team/mui-kotlin/blob/main/docs/plans/base-ui.md"),
        Ref("Base UI Toggle", "https://base-ui.com/react/components/toggle"),
        Ref("Base UI Toggle Group", "https://base-ui.com/react/components/toggle-group"),
    ),
    notes = "The standalone Mute toggle round-trips its controlled pressed state through onPressedChange; Mentions " +
        "starts pressed through defaultPressed and dims through its style helper when released. The " +
        "alignment group is single-select and controlled: pressing the pressed item clears it, and the callback " +
        "receives the whole ReadonlyArray<String>. The Orientation group is specialized with the generated " +
        "Orientation union and drives the alignment group's orientation, which switches its arrow keys between " +
        "← → and ↑ ↓; focus loops there and stops at the ends of the formatting group (loopFocus = false). The " +
        "formatting group is uncontrolled, allows several pressed items and skips the disabled Strike item. " +
        "Checks read the committed DOM after each change.",
    content = FC<Props> {
        var muted by useState(false)
        val (pressChange, setPressChange) = useState(ToggleChange())
        var mentions by useState(true)
        var alignment by useState<ReadonlyArray<String>>(arrayOf("left"))
        val (alignChange, setAlignChange) = useState(ToggleChange())
        var orientation by useState(Orientation.horizontal)
        var pressedFormats by useState(defaultFormats)
        var groupDisabled by useState(false)
        var domChecks by useState<List<Check>?>(null)

        useEffect(muted, mentions, alignment, orientation, pressedFormats, groupDisabled) {
            val mute = document.getElementById(ElementId("toggle-group-mute"))
            val mention = document.getElementById(ElementId("toggle-group-mentions"))
            val alignGroup = document.getElementById(ElementId("toggle-group-align"))
            val alignToggles = alignments.map { (value) -> document.getElementById(ElementId("toggle-group-align-$value")) }
            val formatGroup = document.getElementById(ElementId("toggle-group-format"))
            val strike = document.getElementById(ElementId("toggle-group-format-strike"))
            val orientationGroup = document.getElementById(ElementId("toggle-group-orientation"))

            domChecks = listOf(
                Check(
                    "Standalone toggle exposes the controlled pressed state",
                    mute?.getAttribute("aria-pressed") == muted.toString() &&
                        mute.hasAttribute("data-pressed") == muted,
                ),
                Check(
                    "Uncontrolled toggle starts from defaultPressed and reaches the style helper",
                    mention?.getAttribute("aria-pressed") == mentions.toString() &&
                        mention.getAttribute("style")?.contains("opacity: ${if (mentions) "1" else "0.7"}") == true,
                ),
                Check(
                    "Alignment group presses exactly the controlled value",
                    alignGroup?.getAttribute("role") == "group" &&
                        alignGroup.querySelectorAll("[aria-pressed=true]").length == alignment.size &&
                        alignments.zip(alignToggles).all { (option, toggle) ->
                            toggle?.getAttribute("aria-pressed") == (option.first in alignment).toString()
                        },
                ),
                Check(
                    "Alignment group reflects the selected orientation and disabled state",
                    alignGroup?.getAttribute("data-orientation") == orientation.label() &&
                        alignGroup.hasAttribute("data-disabled") == groupDisabled &&
                        alignToggles.all { it?.hasAttribute("data-disabled") == groupDisabled },
                ),
                Check(
                    "Orientation group presses the Orientation union value",
                    orientationGroup?.querySelectorAll("[aria-pressed=true]")?.length == 1 &&
                        document.getElementById(ElementId("toggle-group-orientation-${orientation.label()}"))
                            ?.getAttribute("aria-pressed") == "true",
                ),
                Check(
                    "Multiple group keeps several pressed values and a disabled item",
                    formatGroup?.hasAttribute("data-multiple") == true &&
                        formatGroup.querySelectorAll("[aria-pressed=true]").length == pressedFormats.size &&
                        strike?.hasAttribute("data-disabled") == true &&
                        strike.getAttribute("aria-pressed") == "false",
                ),
                Check(
                    "Toggle state reaches the className and render helpers",
                    alignments.zip(alignToggles).all { (option, toggle) ->
                        val pressed = option.first in alignment
                        toggle?.matches(".toggle-group-pressed-$pressed") == true &&
                            toggle.getAttribute("title") == "pressed=$pressed; disabled=$groupDisabled"
                    } && mute?.matches(".toggle-group-pressed-$muted") == true,
                ),
                Check(
                    "Group state reaches the className, style and render helpers",
                    alignGroup?.matches(".toggle-group-orientation-${orientation.label()}") == true &&
                        alignGroup.getAttribute("style")?.contains("opacity: ${if (groupDisabled) "0.6" else "1"}") == true &&
                        formatGroup?.matches(".toggle-group-multiple-true") == true &&
                        formatGroup.getAttribute("title") == "multiple=true; disabled=false",
                ),
            )
        }

        Global {
            styles {
                ".toggle-group-sample" {
                    maxWidth = 560.px
                    color = Color("#182230")
                    backgroundColor = NamedColor.white
                }
                ".toggle-group-label" { fontWeight = FontWeight.bold; marginBottom = 4.px }
                ".toggle-group-row" {
                    display = Display.flex
                    flexWrap = FlexWrap.wrap
                    gap = 4.px
                    marginBottom = 12.px
                }
                ".toggle-group-orientation-vertical" { flexDirection = FlexDirection.column; maxWidth = 160.px }
                ".toggle-group-toggle" {
                    minHeight = 40.px
                    padding = 8.px
                    border = Border(1.px, solid, Color("#d0d5dd"))
                    borderRadius = 6.px
                    backgroundColor = NamedColor.white
                    color = Color("#182230")
                    cursor = Cursor.pointer
                }
                ".toggle-group-toggle[data-pressed]" {
                    backgroundColor = Color("#d1e0ff")
                    borderColor = Color("#175cd3")
                }
                ".toggle-group-toggle[data-disabled]" { color = Color("#667085"); cursor = Cursor.notAllowed }
                ".toggle-group-sample button:focus-visible" {
                    outline = Outline(3.px, solid, Color("#175cd3"))
                    outlineOffset = 2.px
                }
                ".toggle-group-sample > button" { minHeight = 40.px; padding = 8.px }
                ".toggle-group-status" { overflowWrap = OverflowWrap.anywhere }
            }
        }

        section {
            className = ClassName("toggle-group-sample")

            p { className = ClassName("toggle-group-label"); +"Notifications" }
            div {
                className = ClassName("toggle-group-row")
                Toggle<ToggleProps<String>> {
                    id = ElementId("toggle-group-mute")
                    pressed = muted
                    className { state: ToggleState ->
                        ClassName("toggle-group-toggle toggle-group-pressed-${state.pressed}")
                    }
                    onPressedChange = { next, details: ToggleChangeEventDetails ->
                        muted = next
                        setPressChange { previous ->
                            ToggleChange(previous.count + 1, next.toString(), details.reason, details.event.type.toString())
                        }
                    }
                    +if (muted) "Muted" else "Mute"
                }
                Toggle<ToggleProps<String>> {
                    id = ElementId("toggle-group-mentions")
                    defaultPressed = true
                    className = ClassName("toggle-group-toggle")
                    style { state: ToggleState ->
                        unsafeJso<CSSProperties> { opacity = number(if (state.pressed) 1.0 else 0.7) }
                    }
                    onPressedChange = { next, _: ToggleChangeEventDetails -> mentions = next }
                    +"Mentions"
                }
            }

            p {
                id = ElementId("toggle-group-align-label")
                className = ClassName("toggle-group-label")
                +"Text alignment"
            }
            ToggleGroup<ToggleGroupProps<String>> {
                id = ElementId("toggle-group-align")
                ariaLabelledBy = ElementId("toggle-group-align-label")
                value = alignment
                this.orientation = orientation
                disabled = groupDisabled
                className { state: ToggleGroupState ->
                    ClassName("toggle-group-row toggle-group-orientation-${state.orientation.label()}")
                }
                style { state: ToggleGroupState ->
                    unsafeJso<CSSProperties> { opacity = number(if (state.disabled) 0.6 else 1.0) }
                }
                onValueChange = { next, details: ToggleGroupChangeEventDetails ->
                    alignment = next
                    setAlignChange { previous ->
                        ToggleChange(
                            previous.count + 1,
                            next.joinToString(",").ifEmpty { "none" },
                            details.reason,
                            details.event.type.toString(),
                        )
                    }
                }

                for ((optionValue, optionLabel) in alignments) {
                    Toggle<ToggleProps<String>> {
                        key = Key(optionValue)
                        id = ElementId("toggle-group-align-$optionValue")
                        value = optionValue
                        className { state: ToggleState ->
                            ClassName("toggle-group-toggle toggle-group-pressed-${state.pressed}")
                        }
                        render { props, state: ToggleState ->
                            button.create { +props; title = "pressed=${state.pressed}; disabled=${state.disabled}" }
                        }
                        +optionLabel
                    }
                }
            }

            p {
                id = ElementId("toggle-group-orientation-label")
                className = ClassName("toggle-group-label")
                +"Alignment orientation"
            }
            ToggleGroup<ToggleGroupProps<Orientation>> {
                id = ElementId("toggle-group-orientation")
                ariaLabelledBy = ElementId("toggle-group-orientation-label")
                className = ClassName("toggle-group-row")
                value = arrayOf(orientation)
                // Single-select: pressing the pressed item reports an empty array. Keep the current orientation.
                onValueChange = { next, _: ToggleGroupChangeEventDetails ->
                    next.firstOrNull()?.let { orientation = it }
                }

                for ((optionValue, optionLabel) in orientations) {
                    Toggle<ToggleProps<Orientation>> {
                        key = Key(optionValue.label())
                        id = ElementId("toggle-group-orientation-${optionValue.label()}")
                        value = optionValue
                        className = ClassName("toggle-group-toggle")
                        +optionLabel
                    }
                }
            }

            p {
                id = ElementId("toggle-group-format-label")
                className = ClassName("toggle-group-label")
                +"Formatting"
            }
            ToggleGroup<ToggleGroupProps<String>> {
                id = ElementId("toggle-group-format")
                ariaLabelledBy = ElementId("toggle-group-format-label")
                multiple = true
                loopFocus = false
                defaultValue = defaultFormats
                className { state: ToggleGroupState ->
                    ClassName("toggle-group-row toggle-group-multiple-${state.multiple}")
                }
                // `+props` carries the toggles in as `children`, so the builder adds none of its own.
                render { props, state: ToggleGroupState ->
                    div.create { +props; title = "multiple=${state.multiple}; disabled=${state.disabled}" }
                }
                onValueChange = { next, _: ToggleGroupChangeEventDetails ->
                    pressedFormats = next
                }

                for ((optionValue, optionLabel) in formats) {
                    Toggle<ToggleProps<String>> {
                        key = Key(optionValue)
                        id = ElementId("toggle-group-format-$optionValue")
                        value = optionValue
                        disabled = optionValue == "strike"
                        className = ClassName("toggle-group-toggle")
                        +optionLabel
                    }
                }
            }

            button {
                id = ElementId("toggle-group-toggle-disabled")
                type = ButtonType.button
                onClick = { groupDisabled = !groupDisabled }
                +if (groupDisabled) "Enable alignment" else "Disable alignment"
            }
            StatusLine {
                id = "toggle-group-status"
                className = ClassName("toggle-group-status")
                ariaLive = AriaLive.polite
                fields = listOf(
                    "muted" to muted,
                    "pressChanges" to pressChange.count,
                    "pressReason" to pressChange.reason,
                    "mentions" to mentions,
                    "alignment" to alignment.joinToString(",").ifEmpty { "none" },
                    "alignChanges" to alignChange.count,
                    "alignReason" to alignChange.reason,
                    "alignEvent" to alignChange.event,
                    "orientation" to orientation.label(),
                    "formats" to pressedFormats.joinToString(",").ifEmpty { "none" },
                    "disabled" to groupDisabled,
                )
            }
            domChecks?.let { committedChecks ->
                CheckList {
                    id = "toggle-group-checks"
                    checks = committedChecks + listOf(
                        Check(
                            "Typed pressed callback reports the new state, none reason and native event",
                            pressChange.count == 0 ||
                                (pressChange.values == muted.toString() && pressChange.reason == "none" && pressChange.event != "-"),
                        ),
                        Check(
                            "Typed group callback reports the whole value array, none reason and native event",
                            alignChange.count == 0 ||
                                (alignChange.values == alignment.joinToString(",").ifEmpty { "none" } &&
                                    alignChange.reason == "none" && alignChange.event != "-"),
                        ),
                        Check("Single-select alignment holds at most one value", alignment.size <= 1),
                        Check("Disabled Strike never enters the formatting value", "strike" !in pressedFormats),
                    )
                }
            }
        }
    },
)
