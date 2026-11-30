package playground.samples.baseui

import baseui.AlertDialog
import baseui.AlertDialogRootActions
import baseui.Dialog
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
import react.useRef
import react.useState
import web.cssom.*
import web.cssom.Auto.Companion.auto
import web.cssom.None.Companion.none
import web.dom.ElementId
import web.html.ButtonType
import web.html.button

val AlertDialogSample: Sample = Sample(
    id = "alert-dialog",
    library = Libraries.BaseUi,
    title = "Alert Dialog",
    kind = Kind.Check,
    covers = listOf(
        "AlertDialog.Root/Trigger/Portal/Backdrop/Viewport/Popup/Title/Description/Close",
        "AlertDialogRootProps.open / onOpenChange / AlertDialogRootActions.close",
        "Dialog part re-exports and inherited Trigger props/state helper",
    ),
    fileName = "AlertDialogSample.kt",
    refs = listOf(Ref("Base UI Alert Dialog", "https://base-ui.com/react/components/alert-dialog")),
    notes = "Cancel and Escape preserve the saved layout. Confirm calls the root action. " +
        "An outside click keeps the confirmation open, and dismissal returns focus to the trigger.",
    content = FC<Props> {
        val actions = useRef<AlertDialogRootActions>()
        var isOpen by useState(false)
        var layout by useState("customized")
        var confirmations by useState(0)
        var triggerClicks by useState(0)
        var lastAction by useState("none")
        var lastReason by useState("none")

        Global {
            styles {
                "#alert-dialog-backdrop" {
                    position = Position.fixed
                    inset = 0.px
                    zIndex = integer(1000)
                    backgroundColor = Color("rgb(15 23 42 / 45%)")
                }
                "#alert-dialog-viewport" {
                    position = Position.fixed
                    inset = 0.px
                    zIndex = integer(1001)
                    display = Display.grid
                    alignItems = AlignItems.center
                    justifyItems = JustifyItems.center
                    padding = 16.px
                    pointerEvents = none
                }
                "#alert-dialog-popup" {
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
                "#alert-dialog-title" { margin = 0.px }
                "#alert-dialog-actions" {
                    display = Display.flex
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
            )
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
    },
)
