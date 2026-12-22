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
import react.dom.html.ReactHTML.input
import react.dom.html.ReactHTML.label
import react.dom.html.ReactHTML.p
import react.useEffectOnce
import react.useRef
import react.useState
import web.cssom.*
import web.cssom.Auto.Companion.auto
import web.cssom.LineStyle.Companion.solid
import web.cssom.None.Companion.none
import web.dom.ElementId
import web.dom.document
import web.html.ButtonType
import web.html.HTMLButtonElement
import web.html.button

private val DRAWER_SWIPE_MOVEMENT_Y: CustomPropertyName<Length> =
    CustomPropertyName(DrawerPopupCssVariables.swipeMovementY)

private data class DrawerPanel(val triggerId: String, val title: String)

private val drawerPanels = listOf(
    DrawerPanel("drawer-panel-inbox", "Inbox"),
    DrawerPanel("drawer-panel-activity", "Activity"),
)

val DrawerSample: Sample = Sample(
    id = "drawer",
    library = Libraries.BaseUi,
    title = "Drawer",
    kind = Kind.Check,
    covers = listOf(
        "Drawer.Provider/IndentBackground/Indent",
        "Drawer.Root/Trigger/SwipeArea/Portal/Backdrop/Viewport/Popup",
        "Drawer.Content/Title/Description/Close/VirtualKeyboardProvider",
        "DrawerRootProps.onOpenChange / DrawerRootActions.close / swipe gesture dismissal",
        "Drawer.Handle / createHandle / typed detached button refs and payload children",
        "Controlled trigger switching, open(id or null) / openWithPayload / close / isOpen",
    ),
    fileName = "DrawerSample.kt",
    refs = listOf(Ref("Base UI Drawer", "https://base-ui.com/react/components/drawer")),
    notes = "Opens a modal bottom drawer from its trigger or the swipe area. Escape, the close button, " +
            "an outside press, and a downward swipe dismiss it; focus returns to the trigger. " +
            "A separate drawer shares typed panels between detached buttons. Switch panels by ID while open, " +
            "supply a fresh payload, or detach the trigger and retain the displayed panel.",
    content = FC<Props> {
        val actions = useRef<DrawerRootActions>()
        var isOpen by useState(false)
        var lastReason by useState("none")
        var lastCompletion by useState("none")
        var displayName by useState("Guest")
        val (panelHandle) = useState { Drawer.createHandle<DrawerPanel>() }
        val (handleChecks) = useState {
            val direct: DrawerHandle<DrawerPanel> = Drawer.Handle()
            val inherited: Dialog.Handle<DrawerPanel> = panelHandle
            val runtimeHandle: Any = inherited
            listOf(
                Check("Drawer constructor and factory produce distinct handles", direct !== panelHandle),
                Check("Drawer handles start closed and inherit Dialog.Handle",
                    !direct.isOpen && !panelHandle.isOpen && runtimeHandle is Dialog.Handle<*>),
            )
        }
        val panelButton = useRef<HTMLButtonElement>()
        var panelOpen by useState(false)
        var panelTrigger by useState<String?>(null)
        var panelReason by useState("none")
        var domChecks by useState<List<Check>?>(null)

        useEffectOnce {
            domChecks = listOf(Check(
                "Detached Drawer trigger forwards its button ref",
                panelButton.current != null && panelButton.current?.tagName == "BUTTON" &&
                    panelButton.current == document.getElementById(ElementId(drawerPanels.first().triggerId)),
            ))
        }

        Global {
            styles {
                ".drawer-sample-shell" {
                    position = Position.relative
                    zIndex = integer(1)
                    maxWidth = 680.px
                    padding = 20.px
                    color = Color("#182230")
                    backgroundColor = NamedColor.white
                    border = Border(1.px, solid, Color("#d0d5dd"))
                    borderRadius = 10.px
                }
                ".drawer-sample-actions" {
                    display = Display.flex
                    flexWrap = FlexWrap.wrap
                    gap = 8.px
                    marginTop = 16.px
                }
                ".drawer-sample-button" {
                    padding = 8.px
                    border = Border(1.px, solid, Color("#98a2b3"))
                    borderRadius = 6.px
                    color = Color("#182230")
                    backgroundColor = NamedColor.white
                    cursor = Cursor.pointer
                }
                "#drawer-indent-background" {
                    position = Position.fixed
                    inset = 0.px
                    // This decorative layer also spans other samples on #/all.
                    pointerEvents = none
                    zIndex = integer(0)
                    backgroundColor = Color("#dbeafe")
                    opacity = number(0.12)
                }
                "#drawer-indent-background[data-active]" {
                    opacity = number(0.3)
                }
                "#drawer-indent[data-active]" {
                    opacity = number(0.82)
                }
                "#drawer-swipe-area" {
                    position = Position.fixed
                    left = 0.px
                    right = 0.px
                    bottom = 0.px
                    zIndex = integer(900)
                    height = 36.px
                    display = Display.flex
                    alignItems = AlignItems.center
                    justifyContent = JustifyContent.center
                    color = Color("#175cd3")
                    backgroundColor = Color("rgb(23 92 211 / 10%)")
                    cursor = Cursor.grab
                }
                "#drawer-backdrop, #drawer-panel-backdrop" {
                    position = Position.fixed
                    inset = 0.px
                    zIndex = integer(1000)
                    backgroundColor = Color("rgb(15 23 42 / 45%)")
                }
                "#drawer-viewport, #drawer-panel-viewport" {
                    position = Position.fixed
                    inset = 0.px
                    zIndex = integer(1001)
                    display = Display.flex
                    alignItems = AlignItems.flexEnd
                    pointerEvents = none
                }
                "#drawer-popup, #drawer-panel-popup" {
                    pointerEvents = auto
                    boxSizing = BoxSizing.borderBox
                    width = 100.pct
                    maxHeight = 85.vh
                    overflowY = auto
                    padding = 24.px
                    borderRadius = 16.px
                    color = Color("#182230")
                    backgroundColor = NamedColor.white
                    transform = translatey(`var`(DRAWER_SWIPE_MOVEMENT_Y))
                }
                "#drawer-title, #drawer-panel-title" { margin = 0.px }
                "#drawer-description, #drawer-panel-description" { marginTop = 8.px }
                "#drawer-form" {
                    display = Display.grid
                    gap = 8.px
                    marginTop = 16.px
                }
                "#drawer-actions" {
                    display = Display.flex
                    justifyContent = JustifyContent.flexEnd
                    gap = 8.px
                    marginTop = 20.px
                }
                "#drawer-grip" {
                    width = 48.px
                    height = 5.px
                    marginTop = 0.px
                    marginBottom = 16.px
                    marginLeft = auto
                    marginRight = auto
                    borderRadius = 999.px
                    backgroundColor = Color("#98a2b3")
                    cursor = Cursor.grab
                }
            }
        }

        CheckList {
            id = "drawer-checks"
            val parts = listOf<Any?>(
                Drawer.Provider,
                Drawer.IndentBackground,
                Drawer.Indent,
                Drawer.Root,
                Drawer.Trigger,
                Drawer.SwipeArea,
                Drawer.Portal,
                Drawer.Backdrop,
                Drawer.Viewport,
                Drawer.Popup,
                Drawer.Content,
                Drawer.Title,
                Drawer.Description,
                Drawer.Close,
                Drawer.VirtualKeyboardProvider,
            )
            checks = listOf(
                Check("All 15 Drawer parts are available", parts.all {
                    it != null && (jsTypeOf(it) == "function" || jsTypeOf(it) == "object")
                }),
                Check(
                    "Drawer swipe direction constants are strings", listOf(
                        DrawerSwipeDirection.up,
                        DrawerSwipeDirection.down,
                        DrawerSwipeDirection.left,
                        DrawerSwipeDirection.right,
                    ).all { jsTypeOf(it) == "string" }),
            ) + handleChecks
        }
        domChecks?.let {
            CheckList {
                id = "drawer-dom-checks"
                checks = it
            }
        }
        StatusLine {
            id = "drawer-status"
            fields = listOf(
                "open" to isOpen.toString(),
                "reason" to lastReason,
                "complete" to lastCompletion,
                "name" to displayName,
            )
        }

        Drawer.Provider {
            Drawer.IndentBackground {
                id = ElementId("drawer-indent-background")
                className { state ->
                    ClassName(if (state.active) "drawer-indent-background-active" else "drawer-indent-background-idle")
                }
            }
            Drawer.Root {
                open = isOpen
                modal = true
                actionsRef = actions
                swipeDirection = DrawerSwipeDirection.down
                onOpenChange = { next, details ->
                    isOpen = next
                    lastReason = details.reason
                }
                onOpenChangeComplete = { open ->
                    lastCompletion = if (open) "open" else "closed"
                }
                Drawer.Indent {
                    id = ElementId("drawer-indent")
                    className { state ->
                        ClassName(if (state.active) "drawer-indent-active" else "drawer-indent-idle")
                    }
                    div {
                        id = ElementId("drawer-main")
                        className = ClassName("drawer-sample-shell")
                        p { +"The drawer is modal. Open it with the button, or swipe upward from the bottom edge." }
                        div {
                            className = ClassName("drawer-sample-actions")
                            Drawer.Trigger {
                                id = ElementId("drawer-trigger")
                                type = ButtonType.button
                                className = ClassName("drawer-sample-button")
                                +"Open drawer"
                            }
                        }
                    }
                }
                Drawer.SwipeArea {
                    id = ElementId("drawer-swipe-area")
                    swipeDirection = DrawerSwipeDirection.up
                    className { state ->
                        ClassName(if (state.swiping) "drawer-swipe-area-swiping" else "drawer-swipe-area-idle")
                    }
                    +"Swipe up to open"
                }
                Drawer.Portal {
                    Drawer.Backdrop {
                        id = ElementId("drawer-backdrop")
                        className { state ->
                            ClassName(if (state.open) "drawer-backdrop-open" else "drawer-backdrop-closed")
                        }
                    }
                    Drawer.Viewport {
                        id = ElementId("drawer-viewport")
                        className { state ->
                            ClassName(if (state.nested) "drawer-viewport-nested" else "drawer-viewport-root")
                        }
                        Drawer.Popup {
                            id = ElementId("drawer-popup")
                            className { state ->
                                ClassName(
                                    "drawer-popup" +
                                            (if (state.swiping) " drawer-popup-swiping" else "") +
                                            (if (state.open) " drawer-popup-open" else " drawer-popup-closed"),
                                )
                            }
                            div { id = ElementId("drawer-grip") }
                            Drawer.VirtualKeyboardProvider {
                                Drawer.Content {
                                    Drawer.Title {
                                        id = ElementId("drawer-title")
                                        +"Edit display name"
                                    }
                                    Drawer.Description {
                                        id = ElementId("drawer-description")
                                        +"Close the sheet with Escape, the button, an outside press, or a downward swipe."
                                    }
                                    div {
                                        id = ElementId("drawer-form")
                                        label {
                                            htmlFor = ElementId("drawer-name")
                                            +"Display name"
                                        }
                                        input {
                                            id = ElementId("drawer-name")
                                            value = displayName
                                            onChange = { displayName = it.currentTarget.value }
                                        }
                                        div {
                                            id = ElementId("drawer-actions")
                                            Drawer.Close {
                                                id = ElementId("drawer-close")
                                                type = ButtonType.button
                                                className { state ->
                                                    ClassName(if (state.disabled) "drawer-close-disabled" else "drawer-close-enabled")
                                                }
                                                +"Close"
                                            }
                                            button {
                                                id = ElementId("drawer-action-close")
                                                type = ButtonType.button
                                                className = ClassName("drawer-sample-button")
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
            }

            div {
                className = ClassName("drawer-sample-actions")
                for (panel in drawerPanels) {
                    Drawer.Trigger<DrawerTriggerProps<DrawerPanel>> {
                        key = Key(panel.triggerId)
                        id = ElementId(panel.triggerId)
                        if (panel == drawerPanels.first()) ref = panelButton
                        type = ButtonType.button
                        className = ClassName("drawer-sample-button")
                        handle = panelHandle
                        payload = panel
                        +"View ${panel.title}"
                    }
                }
                Drawer.Trigger<DrawerTriggerProps<DrawerPanel>> {
                    id = ElementId("drawer-panel-empty")
                    type = ButtonType.button
                    className = ClassName("drawer-sample-button")
                    handle = panelHandle
                    +"No panel"
                }
                button {
                    id = ElementId("drawer-panel-open")
                    type = ButtonType.button
                    className = ClassName("drawer-sample-button")
                    onClick = { panelHandle.open(drawerPanels.first().triggerId) }
                    +"Open Inbox by ID"
                }
                button {
                    id = ElementId("drawer-panel-payload")
                    type = ButtonType.button
                    className = ClassName("drawer-sample-button")
                    onClick = { panelHandle.openWithPayload(DrawerPanel("current", "Current messages")) }
                    +"Open current messages"
                }
            }
            Drawer.Root<DrawerRootProps<DrawerPanel>> {
                handle = panelHandle
                open = panelOpen
                triggerId = panelTrigger
                swipeDirection = DrawerSwipeDirection.down
                onOpenChange = { next, details ->
                    panelOpen = next
                    panelTrigger = if (next) details.trigger?.id?.toString() else null
                    panelReason = details.reason
                }
                children { args ->
                    Fragment.create {
                        StatusLine {
                            id = "drawer-panel-status"
                            fields = listOf(
                                "open" to panelOpen, "isOpen" to panelHandle.isOpen,
                                "trigger" to (panelTrigger ?: "none"), "payload" to (args.payload?.title ?: "none"),
                                "reason" to panelReason,
                            )
                        }
                        Drawer.Portal {
                            Drawer.Backdrop { id = ElementId("drawer-panel-backdrop") }
                            Drawer.Viewport {
                                id = ElementId("drawer-panel-viewport")
                                Drawer.Popup {
                                    id = ElementId("drawer-panel-popup")
                                    Drawer.Content {
                                        Drawer.Title {
                                            id = ElementId("drawer-panel-title")
                                            +(args.payload?.title ?: "No panel selected")
                                        }
                                        Drawer.Description {
                                            id = ElementId("drawer-panel-description")
                                            +"Switch the displayed panel or dismiss this sheet with a downward swipe."
                                        }
                                        div {
                                            className = ClassName("drawer-sample-actions")
                                            button {
                                                id = ElementId("drawer-panel-switch")
                                                type = ButtonType.button
                                                className = ClassName("drawer-sample-button")
                                                onClick = { panelHandle.open(drawerPanels.last().triggerId) }
                                                +"Show Activity by ID"
                                            }
                                            button {
                                                id = ElementId("drawer-panel-unassociated")
                                                type = ButtonType.button
                                                className = ClassName("drawer-sample-button")
                                                onClick = { panelHandle.open(null) }
                                                +"Detach trigger"
                                            }
                                            Drawer.Close {
                                                id = ElementId("drawer-panel-close")
                                                type = ButtonType.button
                                                className = ClassName("drawer-sample-button")
                                                +"Close"
                                            }
                                            button {
                                                id = ElementId("drawer-panel-handle-close")
                                                type = ButtonType.button
                                                className = ClassName("drawer-sample-button")
                                                onClick = { panelHandle.close() }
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
        }
    },
)
