package playground.samples.baseui

import baseui.Meter
import baseui.children
import emotion.react.Global
import emotion.react.styles
import playground.shell.*
import react.FC
import react.Props
import react.ReactNode
import react.dom.html.ReactHTML.button
import react.dom.html.ReactHTML.div
import react.dom.html.ReactHTML.p
import react.dom.html.ReactHTML.section
import react.useState
import web.cssom.*
import web.cssom.LineStyle.Companion.solid
import web.dom.ElementId
import web.html.ButtonType
import web.html.button

private const val METER_MIN = 0.0
private const val METER_MAX = 100.0
private const val METER_INITIAL_VALUE = 42.5
private const val METER_STEP = 10.0

val MeterSample: Sample = Sample(
    id = "meter",
    library = Libraries.BaseUi,
    title = "Meter",
    kind = Kind.Check,
    covers = listOf(
        "Meter.Root/Track/Indicator/Value/Label (5 parts)",
        "MeterRootProps.value/min/max/ariaValueText/getAriaValueText",
        "MeterValueProps.children formattedValue/value callback",
        "meter role, label association, aria-valuenow, and aria-valuetext",
    ),
    fileName = "MeterSample.kt",
    refs = listOf(
        Ref("docs/plans/base-ui.md", "https://github.com/karakum-team/mui-kotlin/blob/main/docs/plans/base-ui.md"),
        Ref("Base UI Meter", "https://base-ui.com/react/components/meter"),
    ),
    notes = "Mounts the complete Meter namespace. The buttons change the controlled value while the visual " +
            "indicator, Meter.Value formatter, and screen-reader value text follow it. Check the root's meter role, " +
            "label relationship, numeric ARIA range, and updated aria-valuetext in the browser.",
    content = FC<Props> {
        var meterValue by useState(METER_INITIAL_VALUE)
        val fullStorageText = if (meterValue == METER_MAX) "Storage full" else null

        Global {
            styles {
                ".bui-meter-sample" {
                    display = Display.flex
                    alignItems = AlignItems.flexStart
                    flexDirection = FlexDirection.column
                    maxWidth = 480.px
                    padding = 16.px
                    marginBottom = 24.px
                    border = Border(1.px, solid, Color("#d0d5dd"))
                    color = Color("#182230")
                    backgroundColor = NamedColor.white
                }
                ".bui-meter-label" {
                    fontVariantNumeric = FontVariantNumeric.tabularNums
                    marginBottom = 8.px
                }
                ".bui-meter-track" {
                    width = 100.pct
                    height = 14.px
                    borderRadius = 50.pct
                    backgroundColor = Color("#eaecf0")
                }
                ".bui-meter-indicator" {
                    borderRadius = 50.pct
                    backgroundColor = Color("#175cd3")
                }
                ".bui-meter-value" {
                    marginTop = 8.px
                    fontVariantNumeric = FontVariantNumeric.tabularNums
                }
                ".bui-meter-controls" {
                    display = Display.flex
                    gap = 8.px
                    marginTop = 12.px
                }
                ".bui-meter-sample button" {
                    minHeight = 36.px
                    padding = 8.px
                    border = Border(1.px, solid, Color("#475467"))
                    borderRadius = 4.px
                    backgroundColor = NamedColor.white
                    color = Color("#182230")
                    cursor = Cursor.pointer
                }
                ".bui-meter-sample button:focus-visible" {
                    outline = Outline(2.px, solid, Color("#175cd3"))
                    outlineOffset = 2.px
                }
            }
        }

        section {
            id = ElementId("meter-sample")
            className = ClassName("bui-meter-sample")

            CheckList {
                id = "meter-checks"
                checks = listOf(
                    Check("Meter namespace is loaded", jsTypeOf(Meter) == "object"),
                    Check("Meter.Root is loaded", jsTypeOf(Meter.Root) == "object" || jsTypeOf(Meter.Root) == "function"),
                    Check("Meter.Track is loaded", jsTypeOf(Meter.Track) == "object" || jsTypeOf(Meter.Track) == "function"),
                    Check("Meter.Indicator is loaded", jsTypeOf(Meter.Indicator) == "object" || jsTypeOf(Meter.Indicator) == "function"),
                    Check("Meter.Value is loaded", jsTypeOf(Meter.Value) == "object" || jsTypeOf(Meter.Value) == "function"),
                    Check("Meter.Label is loaded", jsTypeOf(Meter.Label) == "object" || jsTypeOf(Meter.Label) == "function"),
                    Check("Meter value stays inside its range", meterValue in METER_MIN..METER_MAX),
                )
            }

            StatusLine {
                id = "meter-status"
                fields = listOf(
                    "value" to meterValue.toString(),
                    "range" to "${METER_MIN.toInt()}..${METER_MAX.toInt()}",
                    "ariaText" to (fullStorageText ?: "$meterValue of 100"),
                )
            }

            p { +"Storage used:" }

            Meter.Root {
                id = ElementId("meter-root")
                className = ClassName("bui-meter-root")
                value = meterValue
                min = METER_MIN
                max = METER_MAX
                if (fullStorageText != null) {
                    ariaValueText = fullStorageText
                } else {
                    getAriaValueText = { _, currentValue -> "$currentValue of 100" }
                }

                Meter.Label {
                    id = ElementId("meter-label")
                    className = ClassName("bui-meter-label")
                    +"Storage used"
                }

                Meter.Track {
                    id = ElementId("meter-track")
                    className = ClassName("bui-meter-track")

                    Meter.Indicator {
                        id = ElementId("meter-indicator")
                        className = ClassName("bui-meter-indicator")
                    }
                }

                Meter.Value {
                    id = ElementId("meter-value")
                    className = ClassName("bui-meter-value")
                    children { formattedValue, currentValue ->
                        ReactNode("$formattedValue (raw $currentValue)")
                    }
                }
            }

            div {
                className = ClassName("bui-meter-controls")

                button {
                    id = ElementId("meter-decrease")
                    type = ButtonType.button
                    disabled = meterValue <= METER_MIN
                    onClick = { meterValue = (meterValue - METER_STEP).coerceAtLeast(METER_MIN) }
                    +"Decrease"
                }

                button {
                    id = ElementId("meter-increase")
                    type = ButtonType.button
                    disabled = meterValue >= METER_MAX
                    onClick = { meterValue = (meterValue + METER_STEP).coerceAtMost(METER_MAX) }
                    +"Increase"
                }
            }
        }
    },
)
