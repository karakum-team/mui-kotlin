package playground.samples.baseui

import baseui.Slider
import baseui.SliderSingleRootProps
import baseui.SliderThumbDataAttributes
import emotion.react.Global
import emotion.react.styles
import playground.shell.Kind
import playground.shell.Libraries
import playground.shell.Ref
import playground.shell.Sample
import playground.shell.StatusLine
import react.FC
import react.Props
import react.useState
import web.cssom.*
import web.cssom.LineStyle.Companion.solid
import web.cssom.None.Companion.none
import web.dom.ElementId

val SliderStylingSample: Sample = Sample(
    id = "slider-styling",
    library = Libraries.BaseUi,
    title = "Slider styling",
    kind = Kind.Showcase,
    covers = listOf(
        "Slider.Root single value and change/commit callbacks",
        "Slider.Control / Track / Indicator / Thumb",
        "SliderThumbDataAttributes.dragging",
    ),
    fileName = "SliderStylingSample.kt",
    refs = listOf(
        Ref("Base UI Slider", "https://base-ui.com/react/components/slider"),
        Ref(
            "docs/plans/base-ui.md — Group 5 (retirement)",
            "https://github.com/karakum-team/mui-kotlin/blob/main/docs/plans/base-ui.md#group-5--final--retirement-remove-the-old-target-after-its-consumers-move",
        ),
    ),
    notes = "The rail stays visible while the indicator is hidden. The 36px thumb shrinks to 24px on hover " +
        "and while pressed or dragging. Click or drag the rail, or focus the thumb and use the arrow keys, " +
        "to see the slider value and its change and commit reasons.",
    content = FC<Props> {
        var currentValue by useState(50.0)
        var lastChange by useState("-")
        var lastCommit by useState("-")
        var committedValue by useState<Double?>(null)

        Global {
            styles {
                "#slider-styling-root" {
                    // Base UI centers the thumb on the rail's endpoints.
                    padding = Padding(0.px, 18.px)
                }
                "#slider-styling-control" {
                    display = Display.flex
                    alignItems = AlignItems.center
                    height = 36.px
                    cursor = Cursor.pointer
                    touchAction = none
                }
                "#slider-styling-rail" {
                    width = 100.pct
                    height = 4.px
                    borderRadius = 6.px
                    backgroundColor = Color("color-mix(in srgb, currentColor 30%, transparent)")
                }
                "#slider-styling-indicator" {
                    display = none
                }
                "#slider-styling-thumb" {
                    width = 36.px
                    height = 36.px
                    boxSizing = BoxSizing.borderBox
                    borderRadius = 50.pct
                    backgroundColor = Color("#007FFF")
                }
                ("#slider-styling-control:hover #slider-styling-thumb, " +
                    "#slider-styling-control:active #slider-styling-thumb, " +
                    "#slider-styling-thumb[${SliderThumbDataAttributes.dragging}]") {
                    width = 24.px
                    height = 24.px
                    border = Border(2.px, solid, NamedColor.white)
                }
                "#slider-styling-thumb:has(input:focus-visible)" {
                    outline = Outline(2.px, solid, Color("#007FFF"))
                    outlineOffset = 2.px
                }
            }
        }

        Slider.Root<SliderSingleRootProps> {
            id = ElementId("slider-styling-root")
            min = 0.0
            max = 100.0
            value = currentValue
            onValueChange = { next, details ->
                currentValue = next
                lastChange = "${details.reason}"
            }
            onValueCommitted = { next, details ->
                committedValue = next
                lastCommit = "${details.reason}"
            }

            Slider.Control {
                id = ElementId("slider-styling-control")

                Slider.Track {
                    id = ElementId("slider-styling-rail")
                    Slider.Indicator {
                        id = ElementId("slider-styling-indicator")
                    }
                    Slider.Thumb {
                        id = ElementId("slider-styling-thumb")
                        ariaLabel = "Styled slider"
                    }
                }
            }
        }

        StatusLine {
            id = "slider-styling-status"
            fields = listOf(
                "value" to currentValue,
                "change" to lastChange,
                "commit" to lastCommit,
                "committedValue" to committedValue,
            )
        }
    },
)
