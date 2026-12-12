package playground.samples.baseui

import baseui.*
import emotion.react.Global
import emotion.react.styles
import playground.shell.*
import react.FC
import react.Props
import react.dom.html.ReactHTML.button
import react.dom.html.ReactHTML.div
import react.dom.html.ReactHTML.p
import react.useRef
import react.useState
import web.cssom.*
import web.cssom.LineStyle.Companion.dashed
import web.cssom.LineStyle.Companion.solid
import web.dom.ElementId
import web.html.ButtonType
import web.html.button

val PopoverSample: Sample = Sample(
    id = "popover",
    library = Libraries.BaseUi,
    title = "Popover",
    kind = Kind.Check,
    covers = listOf(
        "Popover.Root/Trigger/Portal/Positioner/Popup/Arrow/Backdrop/Title/Description/Close/Viewport",
        "PopoverRootProps.actionsRef / onOpenChange / PopoverRootChangeEventReason / triggerId / modal",
        "UseAnchorPositioningSharedParameters.side / align / sideOffset / alignOffset / collisionPadding",
        "PopoverPositionerState.side / align / anchorHidden and PopoverViewportState.transitioning",
    ),
    fileName = "PopoverSample.kt",
    refs = listOf(Ref("Base UI Popover", "https://base-ui.com/react/components/popover")),
    notes = "The upper anchor has room below. The lower anchor uses the viewport collision boundary and should flip above. " +
            "Hover or activate either one, switch between them, " +
            "then close with Escape, the close button, " +
            "the backdrop, or the root action.",
    content = FC<Props> {
        val actions = useRef<PopoverRootActions>()
        var isOpen by useState(false)
        var activeTriggerId by useState<String?>(null)
        var lastReason by useState("none")
        var lastCompletion by useState("none")

        Global {
            styles {
                ".popover-sample-shell" {
                    maxWidth = 680.px
                    padding = 20.px
                    border = Border(1.px, solid, Color("#d0d5dd"))
                    borderRadius = 10.px
                    color = Color("#182230")
                    backgroundColor = NamedColor.white
                }
                ".popover-positioning-stage" {
                    position = Position.relative
                    height = 560.px
                    marginTop = 16.px
                    border = Border(1.px, dashed, Color("#98a2b3"))
                    borderRadius = 8.px
                    backgroundColor = Color("#f8fafc")
                }
                ".popover-trigger" {
                    position = Position.absolute
                    left = 16.px
                    padding = 8.px
                    border = Border(1.px, solid, Color("#98a2b3"))
                    borderRadius = 6.px
                    color = Color("#182230")
                    backgroundColor = NamedColor.white
                    cursor = Cursor.pointer
                }
                "#popover-trigger-profile" { top = 16.px }
                "#popover-trigger-activity" { bottom = 16.px }
                "#popover-backdrop" {
                    position = Position.fixed
                    inset = 0.px
                    zIndex = integer(1000)
                    backgroundColor = Color("rgb(15 23 42 / 12%)")
                }
                "#popover-positioner" { zIndex = integer(1001) }
                "#popover-popup" {
                    boxSizing = BoxSizing.borderBox
                    width = 280.px
                    padding = 16.px
                    border = Border(1.px, solid, Color("#d0d5dd"))
                    borderRadius = 10.px
                    color = Color("#182230")
                    backgroundColor = NamedColor.white
                    boxShadow = BoxShadow(0.px, 12.px, 28.px, Color("rgb(16 24 40 / 18%)"))
                }
                "#popover-title" { margin = 0.px }
                "#popover-description" { marginTop = 8.px }
                "#popover-viewport" {
                    overflow = Overflow.hidden
                    marginTop = 12.px
                }
                ".popover-actions" {
                    display = Display.flex
                    flexWrap = FlexWrap.wrap
                    justifyContent = JustifyContent.flexEnd
                    gap = 8.px
                    marginTop = 16.px
                }
                ".popover-close" {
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
            id = "popover-checks"
            val parts = listOf<Any?>(
                Popover.Root,
                Popover.Trigger,
                Popover.Portal,
                Popover.Positioner,
                Popover.Popup,
                Popover.Arrow,
                Popover.Backdrop,
                Popover.Title,
                Popover.Description,
                Popover.Close,
                Popover.Viewport,
            )
            checks = listOf(
                Check("All 11 Popover parts are available", parts.all {
                    it != null && (jsTypeOf(it) == "function" || jsTypeOf(it) == "object")
                }),
                Check("Positioner side attribute is exported", PopoverPositionerDataAttributes.side == "data-side"),
                Check("Popup instant attribute is exported", PopoverPopupDataAttributes.instant == "data-instant"),
                Check(
                    "Positioner CSS variables are exported", listOf(
                        PopoverPositionerCssVariables.availableWidth,
                        PopoverPositionerCssVariables.transformOrigin,
                        PopoverPopupCssVariables.popupWidth,
                        PopoverViewportCssVariables.popupHeight,
                    ).all { it.startsWith("--") }),
                Check(
                    "Part data-attribute groups are exported", listOf(
                        PopoverArrowDataAttributes.uncentered,
                        PopoverBackdropDataAttributes.open,
                        PopoverTriggerDataAttributes.popupOpen,
                        PopoverViewportDataAttributes.activationDirection,
                    ).all { it.startsWith("data-") }),
                Check(
                    "Popover change reasons are exported", listOf(
                    PopoverRootChangeEventReason.triggerHover,
                    PopoverRootChangeEventReason.triggerFocus,
                    PopoverRootChangeEventReason.triggerPress,
                    PopoverRootChangeEventReason.outsidePress,
                    PopoverRootChangeEventReason.escapeKey,
                    PopoverRootChangeEventReason.closePress,
                    PopoverRootChangeEventReason.focusOut,
                    PopoverRootChangeEventReason.imperativeAction,
                    PopoverRootChangeEventReason.none,
                ).map { it.toString() }.distinct().size == 9
                ),
            )
        }

        StatusLine {
            id = "popover-status"
            fields = listOf(
                "open" to isOpen.toString(),
                "reason" to lastReason,
                "trigger" to (activeTriggerId ?: "none"),
                "complete" to lastCompletion,
                "requested" to "bottom/start",
            )
        }

        div {
            id = ElementId("popover-sample-shell")
            className = ClassName("popover-sample-shell")
            p { +"Both anchors request a bottom placement; the lower one should flip above when the viewport has too little room below." }
            Popover.Root {
                open = isOpen
                triggerId = activeTriggerId
                actionsRef = actions
                modal = "trap-focus"
                onOpenChange = { next, details ->
                    isOpen = next
                    lastReason = details.reason.toString()
                    details.trigger?.let { activeTriggerId = it.id.toString() }
                }
                onOpenChangeComplete = { open ->
                    lastCompletion = if (open) "open" else "closed"
                }

                div {
                    id = ElementId("popover-positioning-stage")
                    className = ClassName("popover-positioning-stage")
                    Popover.Trigger {
                        id = ElementId("popover-trigger-profile")
                        type = ButtonType.button
                        openOnHover = true
                        delay = 180
                        closeDelay = 120
                        className { state ->
                            ClassName(if (state.open) "popover-trigger popover-trigger--open" else "popover-trigger")
                        }
                        +"Profile"
                    }
                    Popover.Trigger {
                        id = ElementId("popover-trigger-activity")
                        type = ButtonType.button
                        className { state ->
                            ClassName(if (state.open) "popover-trigger popover-trigger--open" else "popover-trigger")
                        }
                        +"Activity near the edge"
                    }
                }

                Popover.Portal {
                    Popover.Backdrop {
                        id = ElementId("popover-backdrop")
                        className { state ->
                            ClassName(if (state.open) "popover-backdrop popover-backdrop--open" else "popover-backdrop")
                        }
                    }
                    Popover.Positioner {
                        id = ElementId("popover-positioner")
                        side = Side.bottom
                        align = Align.start
                        sideOffset = 8
                        alignOffset = 12
                        collisionPadding = 12
                        collisionAvoidance = js("({ side: 'flip', align: 'shift', fallbackAxisSide: 'none' })")
                        className { state ->
                            ClassName("popover-positioner popover-positioner--${state.side}--${state.align}")
                        }
                        Popover.Popup {
                            id = ElementId("popover-popup")
                            initialFocus = true
                            finalFocus = true
                            className { state ->
                                ClassName("popover-popup popover-popup--${state.transitionStatus}")
                            }
                            Popover.Arrow {
                                id = ElementId("popover-arrow")
                                className { state -> ClassName("popover-arrow popover-arrow--${state.side}") }
                            }
                            Popover.Viewport {
                                id = ElementId("popover-viewport")
                                className { state ->
                                    val transition = if (state.transitioning) "transitioning" else "idle"
                                    ClassName("popover-viewport popover-viewport--$transition")
                                }
                                Popover.Title {
                                    id = ElementId("popover-title")
                                    +(if (activeTriggerId == "popover-trigger-activity") "Activity" else "Profile")
                                }
                                Popover.Description {
                                    id = ElementId("popover-description")
                                    +(if (activeTriggerId == "popover-trigger-activity") {
                                        "The requested bottom placement flips when the viewport has too little room."
                                    } else {
                                        "This panel opens on hover or activation and stays anchored to its trigger."
                                    })
                                }
                                div {
                                    className = ClassName("popover-actions")
                                    Popover.Close {
                                        id = ElementId("popover-close")
                                        type = ButtonType.button
                                        className = ClassName("popover-close")
                                        +"Close"
                                    }
                                    button {
                                        id = ElementId("popover-action-close")
                                        type = ButtonType.button
                                        className = ClassName("popover-close")
                                        onClick = { actions.current?.close() }
                                        +"Close with root action"
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    },
)
