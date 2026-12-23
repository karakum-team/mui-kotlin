package playground.samples.baseui

import baseui.*
import emotion.react.Global
import emotion.react.styles
import js.objects.unsafeJso
import playground.shell.*
import playground.shell.Ref
import react.*
import react.dom.html.ReactHTML.button
import react.dom.html.ReactHTML.div
import react.dom.html.ReactHTML.p
import web.cssom.*
import web.cssom.Auto.Companion.auto
import web.cssom.LineStyle.Companion.solid
import web.dom.ElementId
import web.html.ButtonType
import web.html.button

private data class ShortcutHint(val triggerId: String, val command: String, val keys: String)

private val shortcutHints = listOf(
    ShortcutHint("tooltip-trigger-save", "Save", "Ctrl+S"),
    ShortcutHint("tooltip-trigger-copy", "Copy", "Ctrl+C"),
)

private fun UseAnchorPositioningSharedParameters.tooltipSpacing() {
    align = Align.center
    sideOffset = 8
    collisionPadding = 12
}

private fun TooltipPositionerProps.showPlacement() {
    tooltipSpacing()
    val requested = side?.toString() ?: "default(top)"
    className { state -> ClassName("tooltip-positioner--${state.side}--${state.align}") }
    style { state ->
        unsafeJso<CSSProperties> { opacity = number(if (state.anchorHidden) 0.0 else 1.0) }
    }
    render { props, state ->
        div.create {
            +props
            title = "requested=$requested, side=${state.side}, align=${state.align}, anchorHidden=${state.anchorHidden}"
        }
    }
}

private fun tooltipPositionerChecks(): List<Check> {
    val props = unsafeJso<TooltipPositionerProps> { tooltipSpacing() }
    val shared: UseAnchorPositioningSharedParameters = props
    val omitted = jsTypeOf(props.side) == "undefined"
    props.side = Side.bottom
    val fromShared = shared.side
    shared.side = Side.inlineEnd
    return listOf(
        Check("Shared spacing leaves the Tooltip side unset", omitted && props.align == Align.center && props.sideOffset == 8),
        Check("Tooltip and shared props read each other's side changes", fromShared == Side.bottom && props.side == Side.inlineEnd),
    )
}

val TooltipSample: Sample = Sample(
    id = "tooltip",
    library = Libraries.BaseUi,
    title = "Tooltip",
    kind = Kind.Check,
    covers = listOf(
        "Tooltip.Root/Trigger/Portal/Positioner/Popup/Arrow/Provider/Viewport",
        "TooltipRootProps.actionsRef / onOpenChange / TooltipRootChangeEventReason / triggerId / disabled",
        "Tooltip.Handle / createHandle / open / close / isOpen, detached triggers and typed payload children",
        "TooltipPositionerProps.side override and shared align / sideOffset / collisionPadding",
        "TooltipPositionerState.side / align / anchorHidden through className, style and render",
        "TooltipViewportState.transitioning",
    ),
    fileName = "TooltipSample.kt",
    refs = listOf(Ref("Base UI Tooltip", "https://base-ui.com/react/components/tooltip")),
    notes = "Hover or focus a trigger, then press Escape to dismiss the tooltip. " +
            "Help requests bottom and can close through actionsRef. Save and Copy use the default top placement. " +
            "Near the viewport edge, compare the requested and actual sides in the positioner's title. " +
            "Share has no payload. Open Save by ID and close it through the handle.",
    content = FC<Props> {
        val actions = useRef<TooltipRootActions>()
        var isOpen by useState(false)
        var isDisabled by useState(false)
        var activeTriggerId by useState<String?>(null)
        var lastReason by useState("none")
        var lastCompletion by useState("none")
        val (hintHandle) = useState { Tooltip.createHandle<ShortcutHint>() }
        val (handleChecks) = useState {
            val direct: TooltipHandle<ShortcutHint> = Tooltip.Handle()
            listOf(
                Check("Tooltip.Handle and Tooltip.createHandle produce distinct handles", direct !== hintHandle),
                Check("Both tooltip handles start closed", !direct.isOpen && !hintHandle.isOpen),
            )
        }
        var hintReason by useState("none")
        var hintTrigger by useState("none")

        Global {
            styles {
                ".tooltip-sample-shell" {
                    maxWidth = 680.px
                    padding = 20.px
                    border = Border(1.px, solid, Color("#d0d5dd"))
                    borderRadius = 10.px
                    color = Color("#182230")
                    backgroundColor = NamedColor.white
                }
                ".tooltip-trigger-row" {
                    display = Display.flex
                    flexWrap = FlexWrap.wrap
                    gap = 8.px
                    marginTop = 16.px
                }
                // Leave room for either popup between the trigger rows.
                ".tooltip-placement-note" {
                    maxWidth = 320.px
                    minHeight = 96.px
                    marginLeft = auto
                }
                ".tooltip-hint-note" {
                    minHeight = 42.px
                }
                ".tooltip-trigger" {
                    padding = 8.px
                    border = Border(1.px, solid, Color("#98a2b3"))
                    borderRadius = 6.px
                    color = Color("#182230")
                    backgroundColor = NamedColor.white
                    cursor = Cursor.pointer
                }
                "#tooltip-positioner, #tooltip-hint-positioner" { zIndex = integer(1001) }
                "#tooltip-positioner" {
                    // The viewport can take the popup out of flow when its placement flips.
                    width = `var`(CustomPropertyName<Length>(TooltipPositionerCssVariables.positionerWidth))
                    height = `var`(CustomPropertyName<Length>(TooltipPositionerCssVariables.positionerHeight))
                }
                "#tooltip-popup" {
                    width = 300.px
                    maxWidth = `var`(CustomPropertyName<Length>(TooltipPositionerCssVariables.availableWidth))
                }
                "#tooltip-hint-popup" { maxWidth = 300.px }
                "#tooltip-popup, #tooltip-hint-popup" {
                    boxSizing = BoxSizing.borderBox
                    padding = 12.px
                    fontFamily = FontFamily.sansSerif
                    fontSize = 14.px
                    lineHeight = number(1.4)
                    border = Border(1.px, solid, Color("#344054"))
                    borderRadius = 8.px
                    color = NamedColor.white
                    backgroundColor = Color("#182230")
                    boxShadow = BoxShadow(0.px, 8.px, 20.px, Color("rgb(16 24 40 / 20%)"))
                }
                "#tooltip-arrow" { color = Color("#182230") }
                "#tooltip-content" { margin = 0.px }
                "#tooltip-action-close" {
                    marginTop = 8.px
                    padding = 5.px
                    border = Border(1.px, solid, Color("#98a2b3"))
                    borderRadius = 5.px
                    color = Color("#182230")
                    backgroundColor = NamedColor.white
                    cursor = Cursor.pointer
                }
            }
        }

        CheckList {
            id = "tooltip-checks"
            val parts = listOf<Any?>(
                Tooltip.Root,
                Tooltip.Trigger,
                Tooltip.Portal,
                Tooltip.Positioner,
                Tooltip.Popup,
                Tooltip.Arrow,
                Tooltip.Provider,
                Tooltip.Viewport,
            )
            checks = listOf(
                Check("All eight Tooltip parts are available", parts.all {
                    it != null && (jsTypeOf(it) == "function" || jsTypeOf(it) == "object")
                }),
                Check("Tooltip change reasons are exported", listOf(
                    TooltipRootChangeEventReason.triggerHover,
                    TooltipRootChangeEventReason.triggerFocus,
                    TooltipRootChangeEventReason.triggerPress,
                    TooltipRootChangeEventReason.outsidePress,
                    TooltipRootChangeEventReason.escapeKey,
                    TooltipRootChangeEventReason.disabled,
                    TooltipRootChangeEventReason.imperativeAction,
                    TooltipRootChangeEventReason.none,
                ).map { it.toString() }.distinct().size == 8),
                Check("Positioner metadata is exported", listOf(
                    TooltipPositionerDataAttributes.side,
                    TooltipPositionerCssVariables.availableWidth,
                    TooltipPositionerCssVariables.positionerWidth,
                    TooltipPositionerCssVariables.positionerHeight,
                    TooltipPositionerCssVariables.transformOrigin,
                ).all { it.startsWith("data-") || it.startsWith("--") }),
                Check("Popup, trigger, arrow and viewport metadata are exported", listOf(
                    TooltipPopupDataAttributes.instant,
                    TooltipTriggerDataAttributes.popupOpen,
                    TooltipArrowDataAttributes.uncentered,
                    TooltipViewportDataAttributes.activationDirection,
                ).all { it.startsWith("data-") }),
            ) + handleChecks + tooltipPositionerChecks()
        }

        div {
            id = ElementId("tooltip-sample-shell")
            className = ClassName("tooltip-sample-shell")
            Tooltip.Provider {
                delay = 350
                closeDelay = 120
                timeout = 400
                Tooltip.Root {
                    open = isOpen
                    disabled = isDisabled
                    triggerId = activeTriggerId
                    actionsRef = actions
                    onOpenChange = { next, details ->
                        isOpen = next
                        lastReason = details.reason.toString()
                        details.trigger?.let { activeTriggerId = it.id.toString() }
                    }
                    onOpenChangeComplete = { open ->
                        lastCompletion = if (open) "open" else "closed"
                    }

                    div {
                        className = ClassName("tooltip-trigger-row")
                        Tooltip.Trigger {
                            id = ElementId("tooltip-trigger-help")
                            type = ButtonType.button
                            delay = 350
                            closeDelay = 120
                            className { state ->
                                ClassName(if (state.open) "tooltip-trigger tooltip-trigger--open" else "tooltip-trigger")
                            }
                            +"Help with this setting"
                        }
                        Tooltip.Trigger {
                            id = ElementId("tooltip-trigger-shortcut")
                            type = ButtonType.button
                            delay = 350
                            closeDelay = 120
                            closeOnClick = true
                            className { state ->
                                ClassName(if (state.open) "tooltip-trigger tooltip-trigger--open" else "tooltip-trigger")
                            }
                            +"Keyboard shortcut"
                        }
                    }

                    Tooltip.Portal {
                        Tooltip.Positioner {
                            id = ElementId("tooltip-positioner")
                            side = Side.bottom
                            showPlacement()
                            Tooltip.Popup {
                                id = ElementId("tooltip-popup")
                                className { state ->
                                    ClassName("tooltip-popup tooltip-popup--${state.transitionStatus}")
                                }
                                Tooltip.Arrow {
                                    id = ElementId("tooltip-arrow")
                                    className { state -> ClassName("tooltip-arrow tooltip-arrow--${state.side}") }
                                }
                                Tooltip.Viewport {
                                    id = ElementId("tooltip-viewport")
                                    className { state ->
                                        val transition = if (state.transitioning) "transitioning" else "idle"
                                        ClassName("tooltip-viewport tooltip-viewport--$transition")
                                    }
                                    p {
                                        id = ElementId("tooltip-content")
                                        +(if (activeTriggerId == "tooltip-trigger-shortcut") {
                                            "Press Escape to dismiss this tooltip."
                                        } else {
                                            "This description is associated with its trigger and closes when focus leaves."
                                        })
                                    }
                                    button {
                                        id = ElementId("tooltip-action-close")
                                        type = ButtonType.button
                                        onClick = { actions.current?.close() }
                                        +"Close through actionsRef"
                                    }
                                }
                            }
                        }
                    }
                }
            }
            p {
                className = ClassName("tooltip-placement-note")
                +"Help and Keyboard shortcut share a popup below them. The shortcut hints open above by default. "
                +"Scroll a trigger near the window edge and open it again to see the placement flip."
            }

            div {
                className = ClassName("tooltip-trigger-row")
                for (hint in shortcutHints) {
                    Tooltip.Trigger<TooltipTriggerProps<ShortcutHint>> {
                        key = Key(hint.triggerId)
                        id = ElementId(hint.triggerId)
                        type = ButtonType.button
                        className = ClassName("tooltip-trigger")
                        handle = hintHandle
                        payload = hint
                        delay = 120
                        +hint.command
                    }
                }
                Tooltip.Trigger<TooltipTriggerProps<ShortcutHint>> {
                    id = ElementId("tooltip-trigger-share")
                    type = ButtonType.button
                    className = ClassName("tooltip-trigger")
                    handle = hintHandle
                    delay = 120
                    +"Share"
                }
            }
            p {
                className = ClassName("tooltip-hint-note")
                +"Save and Copy have keyboard shortcuts. Share has no payload. Use the handle to open Save by ID or close the hint."
            }
            div {
                className = ClassName("tooltip-trigger-row")
                button {
                    id = ElementId("tooltip-toggle-disabled")
                    type = ButtonType.button
                    onClick = { isDisabled = !isDisabled }
                    +(if (isDisabled) "Enable tooltip" else "Disable tooltip")
                }
                button {
                    id = ElementId("tooltip-hint-open")
                    type = ButtonType.button
                    disabled = isDisabled
                    val target = shortcutHints.first()
                    onClick = { hintHandle.open(target.triggerId) }
                    +"Open ${target.command} by ID"
                }
                button {
                    id = ElementId("tooltip-hint-close")
                    type = ButtonType.button
                    onClick = { hintHandle.close() }
                    +"Close through handle"
                }
            }

            StatusLine {
                id = "tooltip-status"
                fields = listOf(
                    "open" to isOpen.toString(),
                    "disabled" to isDisabled.toString(),
                    "reason" to lastReason,
                    "trigger" to (activeTriggerId ?: "none"),
                    "complete" to lastCompletion,
                )
            }

            Tooltip.Root<TooltipRootProps<ShortcutHint>> {
                handle = hintHandle
                disabled = isDisabled
                onOpenChange = { next, details ->
                    hintReason = details.reason.toString()
                    hintTrigger = if (next) details.trigger?.id?.toString() ?: "none" else "none"
                }
                children { args ->
                    val shortcut = args.payload?.keys
                    Fragment.create {
                        StatusLine {
                            id = "tooltip-hint-status"
                            fields = listOf(
                                "isOpen" to hintHandle.isOpen,
                                "trigger" to hintTrigger,
                                "payload" to (shortcut ?: "none"),
                                "reason" to hintReason,
                            )
                        }
                        Tooltip.Portal {
                            Tooltip.Positioner {
                                id = ElementId("tooltip-hint-positioner")
                                // Omit side so Tooltip applies its own default of top.
                                showPlacement()
                                Tooltip.Popup {
                                    id = ElementId("tooltip-hint-popup")
                                    +(shortcut ?: "No shortcut")
                                }
                            }
                        }
                    }
                }
            }
        }
    },
)
