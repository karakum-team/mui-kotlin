package playground.samples.baseui

import baseui.AlertDialog
import baseui.AlertDialogHandle
import baseui.AlertDialogRootActions
import baseui.AlertDialogRootProps
import baseui.AlertDialogTriggerProps
import baseui.Dialog
import baseui.children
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
import react.Fragment
import react.Key
import react.Props
import react.create
import react.dom.html.ReactHTML.button
import react.dom.html.ReactHTML.div
import react.useEffectOnce
import react.useRef
import react.useState
import web.cssom.*
import web.cssom.Auto.Companion.auto
import web.cssom.None.Companion.none
import web.dom.ElementId
import web.dom.document
import web.html.ButtonType
import web.html.HTMLButtonElement
import web.html.button

private data class AlertLayout(val triggerId: String, val title: String)

private val alertLayouts = listOf(
    AlertLayout("alert-dialog-layout-overview", "Overview"),
    AlertLayout("alert-dialog-layout-analysis", "Analysis"),
)

val AlertDialogSample: Sample = Sample(
    id = "alert-dialog",
    library = Libraries.BaseUi,
    title = "Alert Dialog",
    kind = Kind.Check,
    covers = listOf(
        "AlertDialog.Root/Trigger/Portal/Backdrop/Viewport/Popup/Title/Description/Close",
        "AlertDialogRootProps.open / onOpenChange / AlertDialogRootActions.close",
        "Dialog part re-exports and Trigger state/helpers retained through the handle Omit",
        "AlertDialog.Handle / createHandle / typed detached triggers and payload children",
        "Controlled trigger switching, openWithPayload / open(null), guarded confirmation and handle close",
    ),
    fileName = "AlertDialogSample.kt",
    refs = listOf(Ref("Base UI Alert Dialog", "https://base-ui.com/react/components/alert-dialog")),
    notes = "Cancel and Escape preserve the saved layout. Confirm calls the root action. " +
        "An outside click keeps the confirmation open, and dismissal returns focus to the trigger. " +
        "The separate per-layout confirmation requires a fresh selection. Reopening without one may retain " +
        "the last payload, but its confirmation stays disabled.",
    content = FC<Props> {
        val actions = useRef<AlertDialogRootActions>()
        var isOpen by useState(false)
        var layout by useState("customized")
        var confirmations by useState(0)
        var triggerClicks by useState(0)
        var lastAction by useState("none")
        var lastReason by useState("none")
        val (layoutHandle) = useState { AlertDialog.createHandle<AlertLayout>() }
        val (handleChecks) = useState {
            val direct: AlertDialogHandle<AlertLayout> = AlertDialog.Handle()
            val inherited: Dialog.Handle<AlertLayout> = layoutHandle
            val runtimeHandle: Any = inherited
            listOf(
                Check("AlertDialog constructor and factory produce distinct handles", direct !== layoutHandle),
                Check("AlertDialog handles start closed and inherit Dialog.Handle",
                    !direct.isOpen && !layoutHandle.isOpen && runtimeHandle is Dialog.Handle<*>),
            )
        }
        val layoutButton = useRef<HTMLButtonElement>()
        var layoutOpen by useState(false)
        var layoutTrigger by useState<String?>(null)
        var layoutReason by useState("none")
        var selectedLayout by useState<AlertLayout?>(null)
        var lastReset by useState("none")
        val (layoutResets, setLayoutResets) = useState(0)
        var domChecks by useState<List<Check>?>(null)

        useEffectOnce {
            domChecks = listOf(Check(
                "Detached AlertDialog trigger forwards its button ref",
                layoutButton.current != null && layoutButton.current?.tagName == "BUTTON" &&
                    layoutButton.current == document.getElementById(ElementId(alertLayouts.first().triggerId)),
            ))
        }

        Global {
            styles {
                "#alert-dialog-backdrop, #alert-dialog-layout-backdrop" {
                    position = Position.fixed
                    inset = 0.px
                    zIndex = integer(1000)
                    backgroundColor = Color("rgb(15 23 42 / 45%)")
                }
                "#alert-dialog-viewport, #alert-dialog-layout-viewport" {
                    position = Position.fixed
                    inset = 0.px
                    zIndex = integer(1001)
                    display = Display.grid
                    alignItems = AlignItems.center
                    justifyItems = JustifyItems.center
                    padding = 16.px
                    pointerEvents = none
                }
                "#alert-dialog-popup, #alert-dialog-layout-popup" {
                    pointerEvents = auto
                    boxSizing = BoxSizing.borderBox
                    width = 400.px
                    maxWidth = 100.pct
                    maxHeight = 100.pct
                    overflowY = auto
                    padding = 24.px
                    borderRadius = 10.px
                    backgroundColor = NamedColor.white
                    color = Color("#182230")
                }
                "#alert-dialog-title, #alert-dialog-layout-title" { margin = 0.px }
                "#alert-dialog-actions, .alert-dialog-layout-actions" {
                    display = Display.flex
                    flexWrap = FlexWrap.wrap
                    justifyContent = JustifyContent.flexEnd
                    gap = 8.px
                    marginTop = 16.px
                }
            }
        }

        CheckList {
            id = "alert-dialog-checks"
            val parts = listOf<Any?>(
                AlertDialog.Root, AlertDialog.Trigger, AlertDialog.Portal, AlertDialog.Backdrop,
                AlertDialog.Viewport, AlertDialog.Popup, AlertDialog.Title, AlertDialog.Description,
                AlertDialog.Close,
            )
            checks = listOf(
                Check("All nine AlertDialog parts are available", parts.all {
                    it != null && (jsTypeOf(it) == "function" || jsTypeOf(it) == "object")
                }),
                Check("Backdrop is the Dialog re-export", AlertDialog.Backdrop === Dialog.Backdrop),
                Check("Close is the Dialog re-export", AlertDialog.Close === Dialog.Close),
                Check("Description is the Dialog re-export", AlertDialog.Description === Dialog.Description),
                Check("Popup is the Dialog re-export", AlertDialog.Popup === Dialog.Popup),
                Check("Portal is the Dialog re-export", AlertDialog.Portal === Dialog.Portal),
                Check("Title is the Dialog re-export", AlertDialog.Title === Dialog.Title),
                Check("Viewport is the Dialog re-export", AlertDialog.Viewport === Dialog.Viewport),
            ) + handleChecks
        }
        domChecks?.let {
            CheckList {
                id = "alert-dialog-dom-checks"
                checks = it
            }
        }
        StatusLine {
            id = "alert-dialog-status"
            fields = listOf(
                "layout" to layout,
                "open" to isOpen.toString(),
                "reason" to lastReason,
                "action" to lastAction,
                "confirmations" to confirmations.toString(),
                "triggerClicks" to triggerClicks.toString(),
            )
        }
        AlertDialog.Root {
            open = isOpen
            actionsRef = actions
            onOpenChange = { next, details ->
                isOpen = next
                lastReason = details.reason
                if (next) lastAction = "pending"
                else if (details.reason == "escape-key") lastAction = "cancelled"
            }
            AlertDialog.Trigger {
                id = ElementId("alert-dialog-trigger")
                type = ButtonType.button
                nativeButton = true
                disabled = false
                onClick = { triggerClicks++ }
                className { state ->
                    ClassName(
                        "alert-dialog-trigger " +
                            (if (state.open) "alert-dialog-trigger-open" else "alert-dialog-trigger-closed") +
                            (if (state.disabled) " alert-dialog-trigger-disabled" else " alert-dialog-trigger-enabled"),
                    )
                }
                +"Reset saved layout"
            }
            AlertDialog.Portal {
                AlertDialog.Backdrop { id = ElementId("alert-dialog-backdrop") }
                AlertDialog.Viewport {
                    id = ElementId("alert-dialog-viewport")
                    AlertDialog.Popup {
                        id = ElementId("alert-dialog-popup")
                        AlertDialog.Title {
                            id = ElementId("alert-dialog-title")
                            +"Reset saved layout?"
                        }
                        AlertDialog.Description {
                            id = ElementId("alert-dialog-description")
                            +"Your saved dashboard layout will be replaced with the default layout. Your reports are kept."
                        }
                        div {
                            id = ElementId("alert-dialog-actions")
                            AlertDialog.Close {
                                id = ElementId("alert-dialog-cancel")
                                type = ButtonType.button
                                onClick = { lastAction = "cancelled" }
                                +"Cancel"
                            }
                            button {
                                id = ElementId("alert-dialog-confirm")
                                type = ButtonType.button
                                onClick = {
                                    layout = "default"
                                    confirmations++
                                    lastAction = "confirmed"
                                    actions.current?.close()
                                }
                                +"Reset layout"
                            }
                        }
                    }
                }
            }
        }

        div {
            className = ClassName("alert-dialog-layout-actions")
            for (item in alertLayouts) {
                AlertDialog.Trigger<AlertDialogTriggerProps<AlertLayout>> {
                    key = Key(item.triggerId)
                    id = ElementId(item.triggerId)
                    if (item == alertLayouts.first()) ref = layoutButton
                    type = ButtonType.button
                    handle = layoutHandle
                    payload = item
                    +"Reset ${item.title}"
                }
            }
            AlertDialog.Trigger<AlertDialogTriggerProps<AlertLayout>> {
                id = ElementId("alert-dialog-layout-empty")
                type = ButtonType.button
                handle = layoutHandle
                +"No layout selected"
            }
            button {
                id = ElementId("alert-dialog-layout-payload")
                type = ButtonType.button
                onClick = {
                    val current = alertLayouts.first()
                    selectedLayout = current
                    layoutHandle.openWithPayload(current)
                }
                +"Confirm current layout"
            }
            button {
                id = ElementId("alert-dialog-layout-unassociated")
                type = ButtonType.button
                onClick = {
                    selectedLayout = null
                    layoutHandle.open(null)
                }
                +"Reopen without selection"
            }
        }
        AlertDialog.Root<AlertDialogRootProps<AlertLayout>> {
            handle = layoutHandle
            open = layoutOpen
            triggerId = layoutTrigger
            onOpenChange = { next, details ->
                layoutOpen = next
                layoutTrigger = if (next) details.trigger?.id?.toString() else null
                layoutReason = details.reason
                if (!next) selectedLayout = null
                else if (details.trigger != null) {
                    selectedLayout = alertLayouts.firstOrNull { it.triggerId == details.trigger?.id?.toString() }
                }
            }
            children { args ->
                val item = args.payload
                val selected = item?.takeIf {
                    layoutOpen && it === selectedLayout && alertLayouts.any { current -> current === it }
                }
                Fragment.create {
                    StatusLine {
                        id = "alert-dialog-layout-status"
                        fields = listOf(
                            "open" to layoutOpen, "isOpen" to layoutHandle.isOpen,
                            "trigger" to (layoutTrigger ?: "none"), "payload" to (item?.title ?: "none"),
                            "selected" to (selectedLayout?.title ?: "none"), "reason" to layoutReason,
                            "lastReset" to lastReset, "confirmations" to layoutResets,
                        )
                    }
                    AlertDialog.Portal {
                        AlertDialog.Backdrop { id = ElementId("alert-dialog-layout-backdrop") }
                        AlertDialog.Viewport {
                            id = ElementId("alert-dialog-layout-viewport")
                            AlertDialog.Popup {
                                id = ElementId("alert-dialog-layout-popup")
                                AlertDialog.Title {
                                    id = ElementId("alert-dialog-layout-title")
                                    +(selected?.let { "Reset ${it.title}?" } ?: "Select a layout")
                                }
                                AlertDialog.Description {
                                    +"Choose a current layout before confirming its reset."
                                }
                                div {
                                    className = ClassName("alert-dialog-layout-actions")
                                    AlertDialog.Close {
                                        id = ElementId("alert-dialog-layout-cancel")
                                        type = ButtonType.button
                                        +"Cancel"
                                    }
                                    button {
                                        id = ElementId("alert-dialog-layout-switch")
                                        type = ButtonType.button
                                        onClick = { layoutHandle.open(alertLayouts.last().triggerId) }
                                        +"Select Analysis by ID"
                                    }
                                    button {
                                        id = ElementId("alert-dialog-layout-confirm")
                                        type = ButtonType.button
                                        disabled = selected == null
                                        onClick = {
                                            if (selected != null) {
                                                lastReset = selected.title
                                                setLayoutResets { it + 1 }
                                                selectedLayout = null
                                                layoutHandle.close()
                                            }
                                        }
                                        +"Reset selected layout"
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
