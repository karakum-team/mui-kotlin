package playground.samples.baseui

import baseui.DirectionProvider
import baseui.Orientation
import baseui.Tabs
import baseui.TabsRootChangeEventDetails
import baseui.TextDirection
import baseui.useDirection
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
import react.dom.html.ReactHTML.div
import react.dom.html.ReactHTML.p
import react.dom.html.ReactHTML.section
import react.useState
import web.cssom.Border
import web.cssom.ClassName
import web.cssom.Color
import web.cssom.Cursor
import web.cssom.Display
import web.cssom.FlexWrap
import web.cssom.FontWeight
import web.cssom.LineStyle.Companion.solid
import web.cssom.NamedColor
import web.cssom.Outline
import web.cssom.px
import web.dom.ElementId
import web.html.ButtonType
import web.html.button

private fun TextDirection.directionLabel(): String = if (this == TextDirection.rtl) "rtl" else "ltr"

private external interface DirectionPreviewProps : Props {
    var scope: String
    var expectedDirection: TextDirection
}

private val DirectionPreview = FC<DirectionPreviewProps> { props ->
    val direction = useDirection()
    val prefix = "direction-provider-${props.scope}"
    var activeTab by useState<Any?>("middle")
    var changes by useState(0)

    div {
        id = ElementId(prefix)
        className = ClassName("direction-provider-preview")
        // The provider controls Base UI behavior; the DOM direction controls the visual order.
        dir = direction.directionLabel()

        p { +if (props.scope == "outer") "Outer provider" else "Nested provider override" }

        CheckList {
            id = "$prefix-checks"
            checks = listOf(
                Check("${props.scope} useDirection reads its provider", direction == props.expectedDirection),
            )
        }

        StatusLine {
            id = "$prefix-status"
            fields = listOf(
                "direction" to direction.directionLabel(),
                "expected" to props.expectedDirection.directionLabel(),
                "activeTab" to activeTab,
                "changes" to changes,
            )
        }

        Tabs.Root {
            id = ElementId("$prefix-tabs")
            value = activeTab
            orientation = Orientation.horizontal
            onValueChange = { next, _: TabsRootChangeEventDetails ->
                activeTab = next
                changes++
            }

            Tabs.List {
                id = ElementId("$prefix-list")
                className = ClassName("direction-provider-tabs")

                for (tab in listOf("first", "middle", "last")) {
                    Tabs.Tab {
                        key = Key(tab)
                        id = ElementId("$prefix-$tab")
                        value = tab
                        className = ClassName("direction-provider-tab")
                        +tab.replaceFirstChar { it.uppercase() }
                    }
                }
            }

            for (tab in listOf("first", "middle", "last")) {
                Tabs.Panel {
                    key = Key(tab)
                    id = ElementId("$prefix-$tab-panel")
                    value = tab
                    className = ClassName("direction-provider-panel")
                    +"${tab.replaceFirstChar { it.uppercase() }} panel"
                }
            }
        }
    }
}

val DirectionProviderSample: Sample = Sample(
    id = "direction-provider",
    library = Libraries.BaseUi,
    title = "Direction Provider",
    kind = Kind.Check,
    covers = listOf(
        "DirectionProvider (direct component export)",
        "DirectionProviderProps.direction / children",
        "TextDirection.ltr / rtl",
        "useDirection(): TextDirection, inherited and nested override",
        "Horizontal Tabs keyboard navigation in both directions",
    ),
    fileName = "DirectionProviderSample.kt",
    refs = listOf(
        Ref("docs/plans/base-ui.md", "https://github.com/karakum-team/mui-kotlin/blob/main/docs/plans/base-ui.md"),
        Ref("Base UI Direction Provider", "https://base-ui.com/react/utils/direction-provider"),
    ),
    notes = "The typed direction toggle updates the outer provider and gives its nested provider the opposite " +
        "direction. Each child reads useDirection() and controls its own Tabs. Starting from Middle, ArrowRight " +
        "moves focus to Last in LTR and First in RTL. Enter selects the focused tab. Matching DOM dir " +
        "attributes show the visual order, while provider context controls Base UI keyboard behavior.",
    content = FC<Props> {
        var direction by useState(TextDirection.ltr)
        val nestedDirection = if (direction == TextDirection.ltr) TextDirection.rtl else TextDirection.ltr

        Global {
            styles {
                ".direction-provider-sample" {
                    maxWidth = 560.px
                    color = Color("#182230")
                }
                ".direction-provider-preview" {
                    marginTop = 16.px
                    padding = 12.px
                    border = Border(1.px, solid, Color("#d0d5dd"))
                    borderRadius = 6.px
                    backgroundColor = NamedColor.white
                }
                ".direction-provider-nested" {
                    marginInlineStart = 16.px
                }
                ".direction-provider-tabs" {
                    display = Display.flex
                    flexWrap = FlexWrap.wrap
                    gap = 4.px
                }
                ".direction-provider-sample button" {
                    minHeight = 36.px
                    padding = 8.px
                    border = Border(1.px, solid, Color("#475467"))
                    borderRadius = 4.px
                    backgroundColor = NamedColor.white
                    color = Color("#182230")
                    cursor = Cursor.pointer
                }
                ".direction-provider-tab[data-selected]" {
                    fontWeight = FontWeight.bold
                    color = Color("#175cd3")
                    backgroundColor = Color("#eff8ff")
                }
                ".direction-provider-sample button:focus-visible" {
                    outline = Outline(2.px, solid, Color("#175cd3"))
                    outlineOffset = 2.px
                }
                ".direction-provider-panel" {
                    marginTop = 8.px
                    padding = 12.px
                    backgroundColor = Color("#f8f9fa")
                }
            }
        }

        section {
            className = ClassName("direction-provider-sample")

            CheckList {
                id = "direction-provider-checks"
                checks = listOf(
                    Check("DirectionProvider is loaded", jsTypeOf(DirectionProvider) == "function" || jsTypeOf(DirectionProvider) == "object"),
                    Check("TextDirection values are distinct", TextDirection.ltr != TextDirection.rtl),
                )
            }

            StatusLine {
                id = "direction-provider-status"
                fields = listOf(
                    "outer" to direction.directionLabel(),
                    "nested" to nestedDirection.directionLabel(),
                )
            }

            button {
                id = ElementId("direction-provider-toggle")
                type = ButtonType.button
                onClick = { direction = nestedDirection }
                +"Switch outer direction to ${nestedDirection.directionLabel().uppercase()}"
            }

            p { +"Focus Middle in either tab list. Use the arrow keys to move focus and Enter to select a tab." }

            DirectionProvider {
                this.direction = direction

                DirectionPreview {
                    scope = "outer"
                    expectedDirection = direction
                }

                div {
                    className = ClassName("direction-provider-nested")

                    DirectionProvider {
                        this.direction = nestedDirection

                        DirectionPreview {
                            scope = "nested"
                            expectedDirection = nestedDirection
                        }
                    }
                }
            }
        }
    },
)
