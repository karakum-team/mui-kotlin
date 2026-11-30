package playground.samples.baseui

import baseui.Orientation
import baseui.ScrollArea
import baseui.ScrollAreaOverflowEdgeThreshold
import baseui.ScrollAreaOverflowEdgeThresholdEdges
import baseui.ScrollAreaRootState
import baseui.className
import emotion.react.Global
import emotion.react.styles
import playground.shell.Check
import playground.shell.CheckList
import playground.shell.Kind
import playground.shell.Libraries
import playground.shell.Ref
import playground.shell.Sample
import react.FC
import react.Key
import react.Props
import react.dom.html.ReactHTML.button
import react.dom.html.ReactHTML.caption
import react.dom.html.ReactHTML.div
import react.dom.html.ReactHTML.label
import react.dom.html.ReactHTML.option
import react.dom.html.ReactHTML.p
import react.dom.html.ReactHTML.section
import react.dom.html.ReactHTML.select
import react.dom.html.ReactHTML.table
import react.dom.html.ReactHTML.tbody
import react.dom.html.ReactHTML.td
import react.dom.html.ReactHTML.th
import react.dom.html.ReactHTML.thead
import react.dom.html.ReactHTML.tr
import react.useRef
import react.useState
import web.aria.AriaRole
import web.aria.region
import web.cssom.AlignItems
import web.cssom.Border
import web.cssom.BorderCollapse
import web.cssom.BoxSizing
import web.cssom.ClassName
import web.cssom.Color
import web.cssom.Cursor
import web.cssom.Display
import web.cssom.FlexWrap
import web.cssom.LineStyle.Companion.solid
import web.cssom.NamedColor
import web.cssom.Outline
import web.cssom.Overflow
import web.cssom.Position
import web.cssom.TextAlign
import web.cssom.WhiteSpace
import web.cssom.pct
import web.cssom.px
import web.dom.ElementId
import web.html.ButtonType
import web.html.HTMLDivElement
import web.html.button

val ScrollAreaSample: Sample = Sample(
    id = "scroll-area",
    library = Libraries.BaseUi,
    title = "Scroll Area",
    kind = Kind.Check,
    covers = listOf(
        "ScrollArea.Root/Viewport/Content/Scrollbar/Thumb/Corner (6 parts)",
        "ScrollAreaOverflowEdgeThreshold number and partial per-edge object",
        "horizontal and vertical overflow, scrollbars and draggable thumbs",
        "typed root state callback highlights active overflow edges",
    ),
    fileName = "ScrollAreaSample.kt",
    refs = listOf(
        Ref("docs/plans/base-ui.md", "https://github.com/karakum-team/mui-kotlin/blob/main/docs/plans/base-ui.md"),
        Ref("Base UI Scroll Area", "https://base-ui.com/react/components/scroll-area"),
    ),
    notes = "Mounts every part with overflow on both axes. Switch threshold modes at the same scroll position; " +
        "the typed state callback highlights active overflow edges in blue. " +
        "Edge attributes appear only after the threshold is passed; omitted per-edge values default to zero.",
    content = FC<Props> {
        var perEdgeMode by useState(false)
        val viewport = useRef<HTMLDivElement>(null)
        val scalarThreshold = ScrollAreaOverflowEdgeThreshold(24.0)
        val edgeThresholds = ScrollAreaOverflowEdgeThresholdEdges(xStart = 12.0, yStart = 40.0)
        val perEdgeThreshold = ScrollAreaOverflowEdgeThreshold(edgeThresholds)

        Global {
            styles {
                ".scroll-area-sample" {
                    maxWidth = 600.px
                    color = Color("#182230")
                }
                ".scroll-area-controls" {
                    display = Display.flex
                    flexWrap = FlexWrap.wrap
                    alignItems = AlignItems.center
                    gap = 12.px
                    marginBottom = 12.px
                }
                ".scroll-area-controls select, .scroll-area-controls button" {
                    minHeight = 36.px
                    padding = 6.px
                    border = Border(1.px, solid, Color("#475467"))
                    borderRadius = 4.px
                    backgroundColor = NamedColor.white
                    color = Color("#182230")
                    fontSize = 14.px
                }
                ".scroll-area-controls button" { cursor = Cursor.pointer }
                ".scroll-area-controls select:focus-visible, .scroll-area-controls button:focus-visible" {
                    outline = Outline(2.px, solid, Color("#175cd3"))
                    outlineOffset = 2.px
                }
                ".scroll-area-root" {
                    position = Position.relative
                    boxSizing = BoxSizing.borderBox
                    width = 100.pct
                    maxWidth = 560.px
                    height = 260.px
                    overflow = Overflow.hidden
                    border = Border(3.px, solid, Color("#d0d5dd"))
                    borderRadius = 8.px
                    backgroundColor = NamedColor.white
                }
                ".scroll-area-x-start" { borderLeftColor = Color("#175cd3") }
                ".scroll-area-x-end" { borderRightColor = Color("#175cd3") }
                ".scroll-area-y-start" { borderTopColor = Color("#175cd3") }
                ".scroll-area-y-end" { borderBottomColor = Color("#175cd3") }
                ".scroll-area-viewport" {
                    width = 100.pct
                    height = 100.pct
                }
                ".scroll-area-viewport:focus-visible" {
                    outline = Outline(3.px, solid, Color("#175cd3"))
                    outlineOffset = (-3).px
                }
                ".scroll-area-content" {
                    boxSizing = BoxSizing.borderBox
                    width = 760.px
                    padding = 16.px
                }
                ".scroll-area-content table" {
                    width = 100.pct
                    borderCollapse = BorderCollapse.collapse
                    fontSize = 14.px
                    whiteSpace = WhiteSpace.nowrap
                }
                ".scroll-area-content caption" {
                    textAlign = TextAlign.start
                    paddingBottom = 12.px
                }
                ".scroll-area-content th, .scroll-area-content td" {
                    textAlign = TextAlign.start
                    padding = 10.px
                    borderBottom = Border(1.px, solid, Color("#d0d5dd"))
                }
                ".scroll-area-content th" { backgroundColor = Color("#f2f4f7") }
                ".scroll-area-scrollbar" {
                    boxSizing = BoxSizing.borderBox
                    padding = 2.px
                    backgroundColor = Color("#d0d5dd")
                }
                ".scroll-area-scrollbar[data-orientation='vertical']" { width = 14.px }
                ".scroll-area-scrollbar[data-orientation='horizontal']" { height = 14.px }
                ".scroll-area-thumb" {
                    borderRadius = 6.px
                    backgroundColor = Color("#344054")
                }
                ".scroll-area-thumb[data-orientation='vertical']" { width = 100.pct }
                ".scroll-area-thumb[data-orientation='horizontal']" { height = 100.pct }
                ".scroll-area-thumb:hover, .scroll-area-thumb[data-scrolling]" {
                    backgroundColor = Color("#175cd3")
                }
                ".scroll-area-corner" { backgroundColor = Color("#98a2b3") }
            }
        }

        section {
            className = ClassName("scroll-area-sample")

            CheckList {
                id = "scroll-area-checks"
                checks = listOf(
                    Check("All six ScrollArea parts are exported", listOf(
                        ScrollArea.Root, ScrollArea.Viewport, ScrollArea.Content,
                        ScrollArea.Scrollbar, ScrollArea.Thumb, ScrollArea.Corner,
                    ).all { jsTypeOf(it) in listOf("object", "function") }),
                    Check("Scalar threshold is a number", jsTypeOf(scalarThreshold) == "number"),
                    Check("Partial threshold preserves unequal starts and omitted ends",
                        jsTypeOf(perEdgeThreshold) == "object" &&
                            edgeThresholds.xStart == 12.0 && edgeThresholds.yStart == 40.0 &&
                            edgeThresholds.xEnd == null && edgeThresholds.yEnd == null),
                )
            }

            p {
                id = ElementId("scroll-area-help")
                +"Blue borders mark edges past the threshold. At (20, 20), switch modes to see the left border change."
            }

            div {
                className = ClassName("scroll-area-controls")
                label {
                    htmlFor = ElementId("scroll-area-threshold-mode")
                    +"Edge threshold "
                }
                select {
                    id = ElementId("scroll-area-threshold-mode")
                    value = if (perEdgeMode) "per-edge" else "scalar"
                    onChange = { perEdgeMode = it.currentTarget.value == "per-edge" }
                    option {
                        value = "scalar"
                        +"All edges: 24 px"
                    }
                    option {
                        value = "per-edge"
                        +"Per edge: xStart 12, yStart 40; ends omitted (0)"
                    }
                }
                button {
                    id = ElementId("scroll-area-mixed-point")
                    type = ButtonType.button
                    onClick = { viewport.current?.scrollTo(20.0, 20.0) }
                    +"Scroll to (20, 20)"
                }
            }

            ScrollArea.Root {
                id = ElementId("scroll-area-root")
                overflowEdgeThreshold = if (perEdgeMode) perEdgeThreshold else scalarThreshold
                className { state: ScrollAreaRootState ->
                    ClassName(buildList {
                        add("scroll-area-root")
                        if (state.overflowXStart) add("scroll-area-x-start")
                        if (state.overflowXEnd) add("scroll-area-x-end")
                        if (state.overflowYStart) add("scroll-area-y-start")
                        if (state.overflowYEnd) add("scroll-area-y-end")
                    }.joinToString(" "))
                }

                ScrollArea.Viewport {
                    id = ElementId("scroll-area-viewport")
                    ref = viewport
                    role = AriaRole.region
                    ariaLabel = "Regional flight dispatch board"
                    ariaDescribedBy = ElementId("scroll-area-help")
                    className = ClassName("scroll-area-viewport")

                    ScrollArea.Content {
                        id = ElementId("scroll-area-content")
                        className = ClassName("scroll-area-content")
                        table {
                            caption { +"Regional dispatch — planned flights" }
                            thead {
                                tr {
                                    for (heading in listOf("Flight", "Departure", "Route", "Status")) {
                                        th {
                                            key = Key(heading)
                                            +heading
                                        }
                                    }
                                }
                            }
                            tbody {
                                for ((index, route) in listOf(
                                    "Larnaca — Athens", "Athens — Sofia", "Sofia — Vienna", "Vienna — Prague",
                                    "Prague — Berlin", "Berlin — Copenhagen", "Copenhagen — Oslo", "Oslo — Stockholm",
                                    "Stockholm — Helsinki", "Helsinki — Tallinn", "Tallinn — Riga", "Riga — Vilnius",
                                ).withIndex()) {
                                    tr {
                                        key = Key(route)
                                        td { +"FS${210 + index}" }
                                        td { +"${8 + index}:15 UTC" }
                                        td { +route }
                                        td { +if (index < 3) "Ready for boarding" else "Scheduled" }
                                    }
                                }
                            }
                        }
                    }
                }

                for (axis in listOf(Orientation.vertical, Orientation.horizontal)) {
                    ScrollArea.Scrollbar {
                        key = Key(axis.toString())
                        id = ElementId("scroll-area-$axis-scrollbar")
                        orientation = axis
                        className = ClassName("scroll-area-scrollbar")
                        ScrollArea.Thumb {
                            id = ElementId("scroll-area-$axis-thumb")
                            className = ClassName("scroll-area-thumb")
                        }
                    }
                }
                ScrollArea.Corner {
                    id = ElementId("scroll-area-corner")
                    className = ClassName("scroll-area-corner")
                }
            }
        }
    },
)
