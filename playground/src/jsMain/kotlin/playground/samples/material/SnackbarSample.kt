package playground.samples.material

import js.objects.unsafeJso
import mui.material.ClickAwayListenerMouseEvent
import mui.material.ClickAwayListenerProps
import mui.material.Snackbar
import mui.material.SnackbarCloseReason
import mui.material.SnackbarSlotProps
import playground.shell.Check
import playground.shell.CheckList
import playground.shell.Kind
import playground.shell.Libraries
import playground.shell.Sample
import playground.shell.StatusLine
import react.FC
import react.Props
import react.ReactNode
import react.dom.html.ReactHTML.button
import react.useState
import web.dom.ElementId

val SnackbarSample = Sample(
    id = "snackbar",
    library = Libraries.Material,
    title = "Snackbar click-away listener",
    kind = Kind.Check,
    covers = listOf(
        "Snackbar.slotProps.clickAwayListener with Material ClickAwayListenerProps",
        "ClickAwayListenerMouseEvent.onClick and Snackbar.onClose",
    ),
    fileName = "SnackbarSample.kt",
    notes = "Open the snackbar and click its message. It stays open. Clicking outside calls the slot " +
            "handler and closes it with clickaway. Escape closes it without invoking the slot.",
    content = FC<Props> {
        var shown by useState(false)
        var outsideClicks by useState(0)
        var dismissals by useState(0)
        var lastReason by useState("-")

        val listener = unsafeJso<ClickAwayListenerProps> {
            mouseEvent = ClickAwayListenerMouseEvent.onClick
            onClickAway = { if (shown) outsideClicks++ }
        }

        CheckList {
            id = "snackbar-checks"
            checks = listOf(
                Check("Material mouse event is onClick", listener.mouseEvent.toString() == "onClick"),
                Check("Every outside click has a matching dismissal", outsideClicks == dismissals),
            )
        }
        button {
            id = ElementId("snackbar-open")
            disabled = shown
            onClick = { event ->
                // The previous listener stays mounted until Grow finishes exiting.
                event.stopPropagation()
                shown = true
            }
            +"Open snackbar"
        }
        button {
            id = ElementId("snackbar-outside")
            +"Click outside"
        }
        Snackbar {
            open = shown
            message = ReactNode("Changes saved")
            slotProps = unsafeJso<SnackbarSlotProps> {
                clickAwayListener = listener
            }
            onClose = { _, reason ->
                if (shown) {
                    if (reason == SnackbarCloseReason.clickaway) dismissals++
                    lastReason = reason.toString()
                    shown = false
                }
            }
        }
        StatusLine {
            id = "snackbar-status"
            fields = listOf("open" to shown, "outsideClicks" to outsideClicks, "reason" to lastReason)
        }
    },
)
