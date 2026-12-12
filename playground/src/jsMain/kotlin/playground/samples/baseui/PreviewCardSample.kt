package playground.samples.baseui

import baseui.Align
import baseui.PreviewCard
import baseui.PreviewCardArrowDataAttributes
import baseui.PreviewCardBackdropDataAttributes
import baseui.PreviewCardPositionerCssVariables
import baseui.PreviewCardPositionerDataAttributes
import baseui.PreviewCardPopupDataAttributes
import baseui.PreviewCardRootActions
import baseui.PreviewCardRootChangeEventReason
import baseui.PreviewCardTriggerDataAttributes
import baseui.PreviewCardViewportCssVariables
import baseui.PreviewCardViewportDataAttributes
import baseui.Side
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
import react.Props
import react.dom.html.ReactHTML.button
import react.dom.html.ReactHTML.div
import react.dom.html.ReactHTML.h3
import react.dom.html.ReactHTML.p
import react.useRef
import react.useState
import web.cssom.*
import web.cssom.LineStyle.Companion.dashed
import web.cssom.LineStyle.Companion.solid
import web.cssom.None.Companion.none
import web.dom.ElementId
import web.html.ButtonType
import web.html.button

val PreviewCardSample: Sample = Sample(
    id = "preview-card",
    library = Libraries.BaseUi,
    title = "Preview Card",
    kind = Kind.Check,
    covers = listOf(
        "PreviewCard.Root/Trigger/Portal/Positioner/Popup/Arrow/Backdrop/Viewport (8 parts)",
        "PreviewCardRootProps.actionsRef / onOpenChange / PreviewCardRootChangeEventReason / triggerId",
        "UseAnchorPositioningSharedParameters.side / align / sideOffset / collisionPadding",
        "PreviewCardPositionerState.side / align / anchorHidden and PreviewCardViewportState.transitioning",
    ),
    fileName = "PreviewCardSample.kt",
    refs = listOf(Ref("Base UI Preview Card", "https://base-ui.com/react/components/preview-card")),
    notes = "The lower anchor is placed close to the viewport edge and should flip above when there is too little room below. " +
        "Focus or hover either link, switch links to observe the viewport transition, then close with Escape or the root action.",
    content = FC<Props> {
        val actions = useRef<PreviewCardRootActions>()
        var isOpen by useState(false)
        var activeTriggerId by useState<String?>(null)
        var lastReason by useState("none")

        Global {
            styles {
                ".preview-card-sample" {
                    maxWidth = 680.px
                    padding = 20.px
                    border = Border(1.px, solid, Color("#d0d5dd"))
                    borderRadius = 10.px
                    color = Color("#182230")
                    backgroundColor = NamedColor.white
                }
                ".preview-card-stage" {
                    position = Position.relative
                    height = 520.px
                    marginTop = 16.px
                    border = Border(1.px, dashed, Color("#98a2b3"))
                    borderRadius = 8.px
                    backgroundColor = Color("#f8fafc")
                }
                ".preview-card-trigger" {
                    position = Position.absolute
                    left = 16.px
                    padding = 8.px
                    border = Border(1.px, solid, Color("#98a2b3"))
                    borderRadius = 6.px
                    color = Color("#175cd3")
                    backgroundColor = NamedColor.white
                    cursor = Cursor.pointer
                }
                "#preview-card-trigger-design" { top = 16.px }
                "#preview-card-trigger-api" { bottom = 16.px }
                "#preview-card-backdrop" {
                    position = Position.fixed
                    inset = 0.px
                    zIndex = integer(1000)
                    pointerEvents = none
                    backgroundColor = Color("rgb(15 23 42 / 4%)")
                }
                "#preview-card-positioner" { zIndex = integer(1001) }
                "#preview-card-popup" {
                    boxSizing = BoxSizing.borderBox
                    width = 300.px
                    padding = 16.px
                    border = Border(1.px, solid, Color("#d0d5dd"))
                    borderRadius = 10.px
                    color = Color("#182230")
                    backgroundColor = NamedColor.white
                    boxShadow = BoxShadow(0.px, 12.px, 28.px, Color("rgb(16 24 40 / 18%)"))
                }
                "#preview-card-title" { margin = 0.px }
                "#preview-card-description" { marginTop = 8.px }
                "#preview-card-arrow" {
                    width = 8.px
                    height = 8.px
                    backgroundColor = NamedColor.white
                }
                ".preview-card-action" {
                    marginTop = 12.px
                    padding = 7.px
                    border = Border(1.px, solid, Color("#98a2b3"))
                    borderRadius = 5.px
                    color = Color("#182230")
                    backgroundColor = NamedColor.white
                    cursor = Cursor.pointer
                }
            }
        }

        CheckList {
            id = "preview-card-checks"
            val parts = listOf<Any?>(
                PreviewCard.Root,
                PreviewCard.Trigger,
                PreviewCard.Portal,
                PreviewCard.Positioner,
                PreviewCard.Popup,
                PreviewCard.Arrow,
                PreviewCard.Backdrop,
                PreviewCard.Viewport,
            )
            checks = listOf(
                Check("All eight PreviewCard parts are available", parts.all {
                    it != null && (jsTypeOf(it) == "function" || jsTypeOf(it) == "object")
                }),
                Check("Positioner side attribute is exported", PreviewCardPositionerDataAttributes.side == "data-side"),
                Check("Popup side attribute is exported", PreviewCardPopupDataAttributes.side == "data-side"),
                Check("Positioner and viewport CSS variables are exported", listOf(
                    PreviewCardPositionerCssVariables.availableWidth,
                    PreviewCardPositionerCssVariables.anchorWidth,
                    PreviewCardViewportCssVariables.popupWidth,
                    PreviewCardViewportCssVariables.popupHeight,
                ).all { it.startsWith("--") }),
                Check("Part data-attribute groups are exported", listOf(
                    PreviewCardTriggerDataAttributes.popupOpen,
                    PreviewCardArrowDataAttributes.uncentered,
                    PreviewCardBackdropDataAttributes.open,
                    PreviewCardViewportDataAttributes.activationDirection,
                ).all { it.startsWith("data-") }),
                Check("PreviewCard change reasons are exported", listOf(
                    PreviewCardRootChangeEventReason.triggerHover,
                    PreviewCardRootChangeEventReason.triggerFocus,
                    PreviewCardRootChangeEventReason.triggerPress,
                    PreviewCardRootChangeEventReason.outsidePress,
                    PreviewCardRootChangeEventReason.escapeKey,
                    PreviewCardRootChangeEventReason.imperativeAction,
                    PreviewCardRootChangeEventReason.none,
                ).map { it.toString() }.distinct().size == 7),
            )
        }

        StatusLine {
            id = "preview-card-status"
            fields = listOf(
                "open" to isOpen.toString(),
                "reason" to lastReason,
                "trigger" to (activeTriggerId ?: "none"),
                "requested" to "bottom/start",
            )
        }

        div {
            id = ElementId("preview-card-sample")
            className = ClassName("preview-card-sample")
            p { +"Both anchors request bottom placement; the lower link should flip above when the viewport has too little room." }

            PreviewCard.Root {
                open = isOpen
                triggerId = activeTriggerId
                actionsRef = actions
                onOpenChange = { next, details ->
                    isOpen = next
                    lastReason = details.reason.toString()
                    details.trigger?.let { activeTriggerId = it.id.toString() }
                }

                div {
                    id = ElementId("preview-card-stage")
                    className = ClassName("preview-card-stage")
                    PreviewCard.Trigger {
                        id = ElementId("preview-card-trigger-design")
                        href = "#preview-card-design"
                        delay = 240
                        closeDelay = 180
                        onClick = { it.preventDefault() }
                        className { state ->
                            ClassName(if (state.open) "preview-card-trigger preview-card-trigger--open" else "preview-card-trigger")
                        }
                        +"Design guide"
                    }
                    PreviewCard.Trigger {
                        id = ElementId("preview-card-trigger-api")
                        href = "#preview-card-api"
                        delay = 240
                        closeDelay = 180
                        onClick = { it.preventDefault() }
                        className { state ->
                            ClassName(if (state.open) "preview-card-trigger preview-card-trigger--open" else "preview-card-trigger")
                        }
                        +"API reference"
                    }
                }

                PreviewCard.Portal {
                    PreviewCard.Backdrop {
                        id = ElementId("preview-card-backdrop")
                        className { state ->
                            ClassName("preview-card-backdrop preview-card-backdrop--${state.transitionStatus}")
                        }
                    }
                    PreviewCard.Positioner {
                        id = ElementId("preview-card-positioner")
                        side = Side.bottom
                        align = Align.start
                        sideOffset = 8
                        collisionPadding = 12
                        className { state ->
                            ClassName("preview-card-positioner preview-card-positioner--${state.side}--${state.align}")
                        }
                        PreviewCard.Popup {
                            id = ElementId("preview-card-popup")
                            className { state ->
                                ClassName("preview-card-popup preview-card-popup--${state.transitionStatus}")
                            }
                            PreviewCard.Arrow {
                                id = ElementId("preview-card-arrow")
                                className { state -> ClassName("preview-card-arrow preview-card-arrow--${state.side}") }
                            }
                            PreviewCard.Viewport {
                                id = ElementId("preview-card-viewport")
                                className { state ->
                                    val transition = if (state.transitioning) "transitioning" else "idle"
                                    ClassName("preview-card-viewport preview-card-viewport--$transition")
                                }
                                h3 {
                                    id = ElementId("preview-card-title")
                                    +(if (activeTriggerId == "preview-card-trigger-api") "API reference" else "Design guide")
                                }
                                p {
                                    id = ElementId("preview-card-description")
                                    +(if (activeTriggerId == "preview-card-trigger-api") {
                                        "The component exports separate props and state declarations for each part."
                                    } else {
                                        "Preview Card opens from a link and positions its content beside the active trigger."
                                    })
                                }
                                button {
                                    id = ElementId("preview-card-action-close")
                                    type = ButtonType.button
                                    className = ClassName("preview-card-action")
                                    onClick = { actions.current?.close() }
                                    +"Close preview"
                                }
                            }
                        }
                    }
                }
            }
        }
    },
)
