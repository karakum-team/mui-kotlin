package playground.samples.baseui

import baseui.Dialog
import baseui.DialogRootActions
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
import react.dom.html.ReactHTML.form
import react.dom.html.ReactHTML.input
import react.dom.html.ReactHTML.label
import react.useRef
import react.useState
import web.cssom.*
import web.cssom.Auto.Companion.auto
import web.cssom.None.Companion.none
import web.dom.ElementId
import web.html.ButtonType
import web.html.button
import web.html.submit

val DialogSample: Sample = Sample(
    id = "dialog",
    library = Libraries.BaseUi,
    title = "Dialog",
    kind = Kind.Check,
    covers = listOf(
        "Dialog.Root/Trigger/Portal/Backdrop/Viewport/Popup/Title/Description/Close",
        "DialogRootProps.onOpenChange / DialogRootActions.close",
    ),
    fileName = "DialogSample.kt",
    refs = listOf(Ref("Base UI Dialog", "https://base-ui.com/react/components/dialog")),
    notes = "Cancel, Escape and an outside click discard the edit. Save calls the root action. " +
        "Focus returns to the trigger after dismissal.",
    content = FC<Props> {
        val actions = useRef<DialogRootActions>()
        var isOpen by useState(false)
        var savedName by useState("Guest")
        var draft by useState(savedName)
        var lastReason by useState("none")

        Global {
            styles {
                "#dialog-backdrop" {
                    position = Position.fixed
                    inset = 0.px
                    zIndex = integer(1000)
                    backgroundColor = Color("rgb(15 23 42 / 45%)")
                }
                "#dialog-viewport" {
                    position = Position.fixed
                    inset = 0.px
                    zIndex = integer(1001)
                    display = Display.grid
                    alignItems = AlignItems.center
                    justifyItems = JustifyItems.center
                    padding = 16.px
                    pointerEvents = none
                }
                "#dialog-popup" {
                    pointerEvents = auto
                    boxSizing = BoxSizing.borderBox
                    width = 360.px
                    maxWidth = 100.pct
                    maxHeight = 100.pct
                    overflowY = auto
                    padding = 24.px
                    borderRadius = 10.px
                    backgroundColor = NamedColor.white
                    color = Color("#182230")
                }
                "#dialog-title" { margin = 0.px }
                "#dialog-form" {
                    display = Display.grid
                    gap = 8.px
                }
                "#dialog-actions" {
                    display = Display.flex
                    justifyContent = JustifyContent.flexEnd
                    gap = 8.px
                    marginTop = 8.px
                }
            }
        }

        CheckList {
            id = "dialog-checks"
            val parts = listOf<Any?>(
                Dialog.Root, Dialog.Trigger, Dialog.Portal, Dialog.Backdrop, Dialog.Viewport,
                Dialog.Popup, Dialog.Title, Dialog.Description, Dialog.Close,
            )
            checks = listOf(Check("All nine Dialog parts are available", parts.all {
                it != null && (jsTypeOf(it) == "function" || jsTypeOf(it) == "object")
            }))
        }
        StatusLine {
            id = "dialog-status"
            fields = listOf("name" to savedName, "open" to isOpen.toString(), "reason" to lastReason)
        }
        Dialog.Root {
            open = isOpen
            actionsRef = actions
            onOpenChange = { next, details ->
                if (next) draft = savedName
                isOpen = next
                lastReason = details.reason
            }
            Dialog.Trigger {
                id = ElementId("dialog-trigger")
                +"Edit display name"
            }
            Dialog.Portal {
                Dialog.Backdrop { id = ElementId("dialog-backdrop") }
                Dialog.Viewport {
                    id = ElementId("dialog-viewport")
                    Dialog.Popup {
                        id = ElementId("dialog-popup")
                        Dialog.Title {
                            id = ElementId("dialog-title")
                            +"Edit display name"
                        }
                        Dialog.Description {
                            id = ElementId("dialog-description")
                            +"Save your changes or cancel to keep the current name."
                        }
                        form {
                            id = ElementId("dialog-form")
                            onSubmit = { event ->
                                event.preventDefault()
                                savedName = draft
                                actions.current?.close()
                            }
                            label {
                                htmlFor = ElementId("dialog-name")
                                +"Display name"
                            }
                            input {
                                id = ElementId("dialog-name")
                                value = draft
                                onChange = { draft = it.currentTarget.value }
                            }
                            div {
                                id = ElementId("dialog-actions")
                                Dialog.Close {
                                    id = ElementId("dialog-close")
                                    type = ButtonType.button
                                    +"Cancel"
                                }
                                button {
                                    id = ElementId("dialog-save")
                                    type = ButtonType.submit
                                    +"Save"
                                }
                            }
                        }
                    }
                }
            }
        }
    },
)
