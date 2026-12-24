package playground.samples.baseui

import baseui.*
import emotion.react.Global
import emotion.react.styles
import js.objects.unsafeJso
import playground.shell.*
import playground.shell.Ref
import react.*
import react.dom.html.HTMLAttributes
import react.dom.html.ReactHTML.div
import web.cssom.*
import web.cssom.LineStyle.Companion.solid
import web.html.HTMLElement

// Base UI uses the JavaScript function name to distinguish a render callback from a component.
private val renderSliderTrack: (HTMLAttributes<HTMLElement>, SliderTrackState) -> ReactElement<*> =
    { props, _ -> div.create { +props } }

val SliderSample: Sample = Sample(
    id = "slider",
    library = Libraries.BaseUi,
    title = "Slider",
    kind = Kind.Check,
    covers = listOf(
        "Slider.Root/Label/Value/Control/Track/Indicator/Thumb (7 parts)",
        "SliderSingleRootProps and SliderRangeRootProps",
        "className/style/render state helpers",
        "SliderRootChangeEventDetails (activeThumbIndex) / SliderRootCommitEventDetails",
        "Slider.Value typed children formatting callback (formattedValues, values)",
        "Slider.Thumb ariaValueText and getAriaValueText",
        "FieldRootState inheritance (state.dirty)",
    ),
    fileName = "SliderSample.kt",
    refs = listOf(
        Ref("docs/plans/base-ui.md", "https://github.com/karakum-team/mui-kotlin/blob/main/docs/plans/base-ui.md"),
        Ref("b105b29b", "https://github.com/karakum-team/mui-kotlin/commit/b105b29b"),
    ),
    notes = "A controlled single-thumb slider and an uncontrolled range slider report their values and event reasons " +
        "after keyboard and pointer input. Their formatting callbacks display both shapes. Range thumbs step by 0.5.",
    content = FC<Props> {
        var volume by useState(40.0)
        var lastChange by useState("-")
        var lastCommit by useState("-")
        var lastCommittedVolume by useState<Double?>(null)
        var lastRange by useState("-")
        var lastRangeChange by useState("-")
        var lastRangeCommit by useState("-")
        var lastCommittedRange by useState("-")

        val (rangeChecks) = useState {
            val array = arrayOf(20.0, 70.0)
            listOf(
                Check("Controlled range accepts an array", runCatching { Slider.createRangeRoot { value = array } }.isSuccess),
                Check("Range requires an initial array", runCatching { Slider.createRangeRoot {} }.exceptionOrNull() is IllegalArgumentException),
                Check("Controlled null cannot mask the range default", runCatching {
                    Slider.createRangeRoot {
                        defaultValue = array
                        value = null
                    }
                }.exceptionOrNull() is IllegalArgumentException),
            )
        }

        Global {
            styles {
                ".bui-slider-root" {
                    display = Display.flex
                    flexDirection = FlexDirection.column
                    width = 240.px
                    marginBottom = 24.px
                    fontSize = 13.px
                }

                ".bui-slider-label" { color = Color("#666666") }
                ".bui-slider-label--dragging" { color = Color("#111111") }

                ".bui-slider-value" { fontVariantNumeric = FontVariantNumeric.tabularNums }

                ".bui-slider-control" {
                    display = Display.flex
                    alignItems = AlignItems.center
                    width = 100.pct
                    height = 20.px
                    cursor = Cursor.pointer
                }
                ".bui-slider-control--vertical" {
                    width = 20.px
                    height = 120.px
                    justifyContent = JustifyContent.center
                }
                ".bui-slider-control--dirty" { cursor = Cursor.grab }

                ".bui-slider-track" {
                    position = Position.relative
                    width = 100.pct
                    height = 4.px
                    borderRadius = 2.px
                    backgroundColor = Color("#dddddd")
                }
                ".bui-slider-track--vertical" {
                    width = 4.px
                    height = 100.pct
                }

                ".bui-slider-indicator" {
                    position = Position.absolute
                    borderRadius = 2.px
                    backgroundColor = Color("#111111")
                }

                ".bui-slider-thumb" {
                    width = 14.px
                    height = 14.px
                    borderRadius = 50.pct
                    backgroundColor = NamedColor.white
                    border = Border(2.px, solid, Color("#111111"))
                }
                ".bui-slider-thumb--dragging" { backgroundColor = Color("#0a7d00") }
            }
        }

        CheckList {
            id = "slider-range-checks"
            checks = rangeChecks
        }

        StatusLine {
            id = "slider-status"
            fields = listOf(
                "volume" to volume,
                "change" to lastChange,
                "commit" to lastCommit,
                "committedVolume" to lastCommittedVolume,
                "range" to lastRange,
                "rangeChange" to lastRangeChange,
                "rangeCommit" to lastRangeCommit,
                "committedRange" to lastCommittedRange,
            )
            className = ClassName("bui-slider-status")
        }

        Slider.Root<SliderSingleRootProps> {
            className = ClassName("bui-slider-root")

            value = volume
            min = 0.0
            max = 100.0
            step = 5.0
            largeStep = 20.0
            orientation = Orientation.horizontal

            onValueChange = { next, details ->
                volume = next
                lastChange = "${details.reason}@${details.activeThumbIndex}"
            }

            onValueCommitted = { next, details ->
                lastCommittedVolume = next
                lastCommit = "${details.reason}"
            }

            Slider.Label {
                className { state ->
                    if (state.dragging) ClassName("bui-slider-label bui-slider-label--dragging")
                    else ClassName("bui-slider-label")
                }
                +"Volume"
            }

            Slider.Value {
                className = ClassName("bui-slider-value")

                // Not React children: Base UI calls this and renders what it returns, ignoring a plain node
                // entirely. Both inferred parameters are read so a change to either arity fails compilation.
                children { formatted, values ->
                    ReactNode("${formatted[0]} of 100 (raw ${values[0]})")
                }
            }

            Slider.Control {
                // `dirty` is declared by `FieldRootState`, two declarations up and in another module, and
                // reaching it at all is what this line is for. It stays `false` at runtime outside a `Field.Root`, so the modifier
                // class is not expected to appear here.
                className { state ->
                    if (state.dirty) ClassName("bui-slider-control bui-slider-control--dirty")
                    else ClassName("bui-slider-control")
                }

                Slider.Track {
                    className = ClassName("bui-slider-track")

                    // Callback arm of `render`. `+props` is what applies the ref, the `data-*` state
                    // attributes and the `className` above — drop it and the track renders unstyled and
                    // zero-width, which is exactly how the omission shows up. No children in the builder,
                    // since `+props` already carries them.
                    render(renderSliderTrack)

                    Slider.Indicator {
                        className = ClassName("bui-slider-indicator")

                        // Callback arm of `style`, over the part's own state. Base UI's own inline sizing
                        // has to survive alongside it.
                        style { state ->
                            unsafeJso<CSSProperties> { opacity = if (state.dragging) number(1.0) else number(0.75) }
                        }
                    }

                    Slider.Thumb {
                        className { state ->
                            if (state.dragging) ClassName("bui-slider-thumb bui-slider-thumb--dragging")
                            else ClassName("bui-slider-thumb")
                        }
                        getAriaLabel = { _ -> "Volume" }
                        ariaValueText = "$volume percent"
                    }
                }
            }
        }

        // Uncontrolled, vertical, two thumbs — the range shape, and the only place `index` matters.
        Slider.RangeRoot {
            className { state ->
                if (state.values.size > 1) ClassName("bui-slider-root bui-slider-root--range")
                else ClassName("bui-slider-root")
            }

            defaultValue = arrayOf(20.0, 70.0)
            min = 0.0
            max = 100.0
            step = 0.5
            minStepsBetweenValues = 20
            orientation = Orientation.vertical

            // Typed sealed union (SliderRootThumbCollisionBehavior), resolving gap 8.
            thumbCollisionBehavior = SliderRootThumbCollisionBehavior.swap

            onValueChange = { next, details ->
                lastRange = next.joinToString(" – ")
                lastRangeChange = "${details.reason}@${details.activeThumbIndex}"
            }

            onValueCommitted = { next, details ->
                lastCommittedRange = next.joinToString(" – ")
                lastRangeCommit = "${details.reason}"
            }

            Slider.Label {
                className = ClassName("bui-slider-label")
                +"Range"
            }

            Slider.Value {
                className = ClassName("bui-slider-value")
                children { formatted, _ ->
                    ReactNode(formatted.joinToString(" – "))
                }
            }

            Slider.Control {
                // `orientation` is read off the state rather than repeated: it is the seskar union assigned
                // to `Slider.Root` above, and reading it yields the bare JavaScript string.
                className { state ->
                    ClassName("bui-slider-control bui-slider-control--${state.orientation}")
                }

                Slider.Track {
                    className { state ->
                        ClassName("bui-slider-track bui-slider-track--${state.orientation}")
                    }

                    Slider.Indicator { className = ClassName("bui-slider-indicator") }

                    Slider.Thumb {
                        index = 0
                        className = ClassName("bui-slider-thumb")
                        getAriaLabel = { index -> "Range start ($index)" }
                        getAriaValueText = { formattedValue, _, _ -> "From $formattedValue" }
                    }
                    Slider.Thumb {
                        index = 1
                        className = ClassName("bui-slider-thumb")
                        getAriaLabel = { index -> "Range end ($index)" }
                    }
                }
            }
        }
    },
)
