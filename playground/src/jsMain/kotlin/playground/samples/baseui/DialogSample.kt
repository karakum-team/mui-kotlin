package playground.samples.baseui

import baseui.Dialog
import baseui.DialogHandle
import baseui.DialogRootActions
import baseui.DialogRootProps
import baseui.DialogTriggerProps
import baseui.children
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
import react.dom.html.ReactHTML.form
import react.dom.html.ReactHTML.input
import react.dom.html.ReactHTML.label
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
import web.html.submit

private data class DialogRecord(val triggerId: String, val name: String)

private val dialogRecords = listOf(
    DialogRecord("dialog-record-ada", "Ada"),
    DialogRecord("dialog-record-lin", "Lin"),
)

val DialogSample: Sample = Sample(
    id = "dialog",
    library = Libraries.BaseUi,
    title = "Dialog",
    kind = Kind.Check,
    covers = listOf(
        "Dialog.Root/Trigger/Portal/Backdrop/Viewport/Popup/Title/Description/Close",
        "DialogRootProps.onOpenChange / DialogRootActions.close",
        "Dialog.Handle / createHandle / open(id or null) / openWithPayload / close / isOpen",
        "Controlled detached triggers, button ref and typed payload children",
    ),
    fileName = "DialogSample.kt",
    refs = listOf(Ref("Base UI Dialog", "https://base-ui.com/react/components/dialog")),
    notes = "Cancel, Escape and an outside click discard the edit. Save calls the root action. " +
        "Focus returns to the trigger after dismissal. The separate record dialog uses typed detached buttons. " +
        "Switch records while open, open a fresh payload, or detach the trigger while retaining the last payload.",
    content = FC<Props> {
        val actions = useRef<DialogRootActions>()
        var isOpen by useState(false)
        var savedName by useState("Guest")
        var draft by useState(savedName)
        var lastReason by useState("none")
        val (recordHandle) = useState { Dialog.createHandle<DialogRecord>() }
        val (handleChecks) = useState {
            val direct: DialogHandle<DialogRecord> = Dialog.Handle()
            listOf(
                Check("Dialog constructor and factory produce distinct handles", direct !== recordHandle),
                Check("Both dialog handles start closed", !direct.isOpen && !recordHandle.isOpen),
            )
        }
        val recordButton = useRef<HTMLButtonElement>()
        var recordOpen by useState(false)
        var recordTrigger by useState<String?>(null)
        var recordReason by useState("none")
        var domChecks by useState<List<Check>?>(null)

        useEffectOnce {
            domChecks = listOf(Check(
                "Detached Dialog trigger forwards its button ref",
                recordButton.current != null && recordButton.current?.tagName == "BUTTON" &&
                    recordButton.current == document.getElementById(ElementId(dialogRecords.first().triggerId)),
            ))
        }

        Global {
            styles {
                "#dialog-backdrop, #dialog-record-backdrop" {
                    position = Position.fixed
                    inset = 0.px
                    zIndex = integer(1000)
                    backgroundColor = Color("rgb(15 23 42 / 45%)")
                }
                "#dialog-viewport, #dialog-record-viewport" {
                    position = Position.fixed
                    inset = 0.px
                    zIndex = integer(1001)
                    display = Display.grid
                    alignItems = AlignItems.center
                    justifyItems = JustifyItems.center
                    padding = 16.px
                    pointerEvents = none
                }
                "#dialog-popup, #dialog-record-popup" {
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
                "#dialog-title, #dialog-record-title" { margin = 0.px }
                "#dialog-form" {
                    display = Display.grid
                    gap = 8.px
                }
                "#dialog-actions, .dialog-record-actions" {
                    display = Display.flex
                    flexWrap = FlexWrap.wrap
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
            })) + handleChecks
        }
        domChecks?.let {
            CheckList {
                id = "dialog-dom-checks"
                checks = it
            }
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

        div {
            className = ClassName("dialog-record-actions")
            for (record in dialogRecords) {
                Dialog.Trigger<DialogTriggerProps<DialogRecord>> {
                    key = Key(record.triggerId)
                    id = ElementId(record.triggerId)
                    if (record == dialogRecords.first()) ref = recordButton
                    type = ButtonType.button
                    handle = recordHandle
                    payload = record
                    +"View ${record.name}"
                }
            }
            Dialog.Trigger<DialogTriggerProps<DialogRecord>> {
                id = ElementId("dialog-record-empty")
                type = ButtonType.button
                handle = recordHandle
                +"No record"
            }
            button {
                id = ElementId("dialog-record-open")
                type = ButtonType.button
                onClick = { recordHandle.open(dialogRecords.first().triggerId) }
                +"Open Ada by ID"
            }
            button {
                id = ElementId("dialog-record-payload")
                type = ButtonType.button
                onClick = { recordHandle.openWithPayload(DialogRecord("current", "Current record")) }
                +"Open current record"
            }
        }
        Dialog.Root<DialogRootProps<DialogRecord>> {
            handle = recordHandle
            open = recordOpen
            triggerId = recordTrigger
            onOpenChange = { next, details ->
                recordOpen = next
                recordTrigger = if (next) details.trigger?.id?.toString() else null
                recordReason = details.reason
            }
            children { args ->
                Fragment.create {
                    StatusLine {
                        id = "dialog-record-status"
                        fields = listOf(
                            "open" to recordOpen, "isOpen" to recordHandle.isOpen,
                            "trigger" to (recordTrigger ?: "none"), "payload" to (args.payload?.name ?: "none"),
                            "reason" to recordReason,
                        )
                    }
                    Dialog.Portal {
                        Dialog.Backdrop { id = ElementId("dialog-record-backdrop") }
                        Dialog.Viewport {
                            id = ElementId("dialog-record-viewport")
                            Dialog.Popup {
                                id = ElementId("dialog-record-popup")
                                Dialog.Title {
                                    id = ElementId("dialog-record-title")
                                    +(args.payload?.name ?: "No record selected")
                                }
                                Dialog.Description { +"The selected record comes from a trigger or an explicit payload." }
                                div {
                                    className = ClassName("dialog-record-actions")
                                    button {
                                        id = ElementId("dialog-record-switch")
                                        type = ButtonType.button
                                        onClick = { recordHandle.open(dialogRecords.last().triggerId) }
                                        +"Show Lin by ID"
                                    }
                                    button {
                                        id = ElementId("dialog-record-unassociated")
                                        type = ButtonType.button
                                        onClick = { recordHandle.open(null) }
                                        +"Detach trigger"
                                    }
                                    Dialog.Close {
                                        id = ElementId("dialog-record-close")
                                        type = ButtonType.button
                                        +"Close"
                                    }
                                    button {
                                        id = ElementId("dialog-record-handle-close")
                                        type = ButtonType.button
                                        onClick = { recordHandle.close() }
                                        +"Close through handle"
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
