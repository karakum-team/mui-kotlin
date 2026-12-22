package playground.samples.baseui

import baseui.*
import emotion.react.Global
import emotion.react.styles
import playground.shell.*
import react.FC
import react.Fragment
import react.Key
import react.Props
import react.create
import react.dom.html.ReactHTML.button
import react.dom.html.ReactHTML.div
import react.dom.html.ReactHTML.p
import react.useEffectOnce
import react.useRef
import react.useState
import web.cssom.*
import web.cssom.LineStyle.Companion.dashed
import web.cssom.LineStyle.Companion.solid
import web.dom.ElementId
import web.dom.document
import web.html.ButtonType
import web.html.HTMLButtonElement
import web.html.button

private data class PopoverPage(val triggerId: String, val title: String, val description: String, val hover: Boolean)

private val popoverPages = listOf(
    PopoverPage("popover-page-project", "Project", "Open Project by pressing the trigger or by ID.", hover = false),
    PopoverPage("popover-page-team", "Team", "Team details also open on hover.", hover = true),
)

val PopoverSample: Sample = Sample(
    id = "popover",
    library = Libraries.BaseUi,
    title = "Popover",
    kind = Kind.Check,
    covers = listOf(
        "Popover.Root/Trigger/Portal/Positioner/Popup/Arrow/Backdrop/Title/Description/Close/Viewport",
        "PopoverRootProps.actionsRef / onOpenChange / PopoverRootChangeEventReason / triggerId / modal",
        "Popover.Handle / createHandle / open / close / isOpen, detached button refs and typed payload children",
        "UseAnchorPositioningSharedParameters.side / align / sideOffset / alignOffset / collisionPadding",
        "PopoverPositionerState.side / align / anchorHidden and PopoverViewportState.transitioning",
    ),
    fileName = "PopoverSample.kt",
    refs = listOf(Ref("Base UI Popover", "https://base-ui.com/react/components/popover")),
    notes = "Hover over Profile or press either button. Near the bottom edge, Activity should open above its button. " +
        "Close with Escape, Close, the backdrop or the root action. " +
        "Below the stage, press Project, hover over Team or switch to Index to clear the payload. " +
        "Try opening Project by ID and closing it through the handle.",
    content = FC<Props> {
        val actions = useRef<PopoverRootActions>()
        var isOpen by useState(false)
        var activeTriggerId by useState<String?>(null)
        var lastReason by useState("none")
        var lastCompletion by useState("none")
        val (pageHandle) = useState { Popover.createHandle<PopoverPage>() }
        val (handleChecks) = useState {
            val direct: PopoverHandle<PopoverPage> = Popover.Handle()
            listOf(
                Check("Popover.Handle and Popover.createHandle produce distinct handles", direct !== pageHandle),
                Check("Both popover handles start closed", !direct.isOpen && !pageHandle.isOpen),
            )
        }
        val pageButton = useRef<HTMLButtonElement>()
        var pageOpen by useState(false)
        var pageTrigger by useState<String?>(null)
        var pageReason by useState("none")
        val (pageChanges, setPageChanges) = useState(0)
        var domChecks by useState<List<Check>?>(null)

        useEffectOnce {
            val button = pageButton.current
            domChecks = listOf(
                Check(
                    "Detached trigger forwards its native button ref and type",
                    button != null && button == document.getElementById(ElementId(popoverPages.first().triggerId)) &&
                        button.tagName == "BUTTON" && button.getAttribute("type") == "button",
                ),
            )
        }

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
                "#popover-positioner, #popover-page-positioner" { zIndex = integer(1001) }
                "#popover-positioner" {
                    // Viewport can take the popup out of flow. Keep its measured size for collision detection.
                    width = `var`(CustomPropertyName<Length>(PopoverPositionerCssVariables.positionerWidth))
                    height = `var`(CustomPropertyName<Length>(PopoverPositionerCssVariables.positionerHeight))
                }
                "#popover-popup, #popover-page-popup" {
                    boxSizing = BoxSizing.borderBox
                    width = 280.px
                    padding = 16.px
                    border = Border(1.px, solid, Color("#d0d5dd"))
                    borderRadius = 10.px
                    color = Color("#182230")
                    backgroundColor = NamedColor.white
                    boxShadow = BoxShadow(0.px, 12.px, 28.px, Color("rgb(16 24 40 / 18%)"))
                }
                "#popover-title, #popover-page-title" { margin = 0.px }
                "#popover-description, #popover-page-description" { marginTop = 8.px }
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
                ".popover-close, .popover-page-trigger" {
                    padding = 7.px
                    border = Border(1.px, solid, Color("#98a2b3"))
                    borderRadius = 5.px
                    color = Color("#182230")
                    backgroundColor = NamedColor.white
                    cursor = Cursor.pointer
                }
                ".popover-page-controls" {
                    display = Display.flex
                    flexWrap = FlexWrap.wrap
                    gap = 12.px
                    marginTop = 16.px
                }
                ".popover-page-trigger[${PopoverTriggerDataAttributes.popupOpen}]" {
                    backgroundColor = Color("#e0eaff")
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
            ) + handleChecks
        }
        domChecks?.let {
            CheckList {
                id = "popover-dom-checks"
                checks = it
            }
        }

        div {
            id = ElementId("popover-sample-shell")
            className = ClassName("popover-sample-shell")
            p { +"Both anchors request a bottom placement. The lower one should flip above when there is too little room below." }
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

            // Keep each status below its triggers so wrapping text cannot move them away from the pointer.
            StatusLine {
                id = "popover-status"
                fields = listOf(
                    "open" to isOpen,
                    "reason" to lastReason,
                    "trigger" to (activeTriggerId ?: "none"),
                    "complete" to lastCompletion,
                    "requested" to "bottom/start",
                )
            }

            div {
                id = ElementId("popover-page-controls")
                className = ClassName("popover-page-controls")
                for (page in popoverPages) {
                    Popover.Trigger<PopoverTriggerProps<PopoverPage>> {
                        key = Key(page.triggerId)
                        id = ElementId(page.triggerId)
                        if (page == popoverPages.first()) ref = pageButton
                        type = ButtonType.button
                        nativeButton = true
                        handle = pageHandle
                        payload = page
                        if (page.hover) {
                            openOnHover = true
                            delay = 180
                            closeDelay = 120
                        }
                        className = ClassName("popover-page-trigger")
                        +page.title
                    }
                }
                Popover.Trigger<PopoverTriggerProps<PopoverPage>> {
                    id = ElementId("popover-page-index")
                    type = ButtonType.button
                    className = ClassName("popover-page-trigger")
                    handle = pageHandle
                    +"Index"
                }
                button {
                    id = ElementId("popover-page-open")
                    type = ButtonType.button
                    className = ClassName("popover-close")
                    onClick = { pageHandle.open(popoverPages.first().triggerId) }
                    +"Open Project by ID"
                }
            }

            Popover.Root<PopoverRootProps<PopoverPage>> {
                handle = pageHandle
                open = pageOpen
                triggerId = pageTrigger
                modal = false
                onOpenChange = { next, details ->
                    pageOpen = next
                    pageTrigger = if (next) details.trigger?.id?.toString() else null
                    pageReason = details.reason.toString()
                    setPageChanges { it + 1 }
                }
                children { args ->
                    val page = args.payload
                    Fragment.create {
                        StatusLine {
                            id = "popover-page-status"
                            fields = listOf(
                                "open" to pageOpen,
                                "isOpen" to pageHandle.isOpen,
                                "trigger" to (pageTrigger ?: "none"),
                                "payload" to (page?.title ?: "none"),
                                "reason" to pageReason,
                                "changes" to pageChanges,
                            )
                        }
                        Popover.Portal {
                            Popover.Positioner {
                                id = ElementId("popover-page-positioner")
                                side = Side.bottom
                                align = Align.start
                                sideOffset = 8
                                collisionPadding = 12
                                Popover.Popup {
                                    id = ElementId("popover-page-popup")
                                    Popover.Title {
                                        id = ElementId("popover-page-title")
                                        +(page?.title ?: "Index")
                                    }
                                    Popover.Description {
                                        id = ElementId("popover-page-description")
                                        +(page?.description ?: "This trigger has no payload.")
                                    }
                                    div {
                                        className = ClassName("popover-actions")
                                        Popover.Close {
                                            id = ElementId("popover-page-close")
                                            type = ButtonType.button
                                            className = ClassName("popover-close")
                                            +"Close"
                                        }
                                        button {
                                            id = ElementId("popover-page-handle-close")
                                            type = ButtonType.button
                                            className = ClassName("popover-close")
                                            onClick = { pageHandle.close() }
                                            +"Close through handle"
                                        }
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
