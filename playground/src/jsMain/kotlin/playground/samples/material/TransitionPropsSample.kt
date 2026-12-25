package playground.samples.material

import js.objects.unsafeJso
import mui.material.Accordion
import mui.material.AccordionDetails
import mui.material.AccordionSlotProps
import mui.material.AccordionSummary
import mui.material.Button
import mui.material.Collapse
import mui.material.Fade
import mui.material.Grow
import mui.material.Menu
import mui.material.MenuSlotProps
import mui.material.MenuSlots
import mui.material.Orientation
import mui.material.Paper
import mui.material.Popover
import mui.material.PopoverSlotProps
import mui.material.PopoverSlots
import mui.material.Slide
import mui.material.SlideDirection
import mui.material.Tooltip
import mui.material.TooltipSlotProps
import mui.material.Zoom
import mui.material.transitions.TransitionEasing
import mui.material.transitions.TransitionProps
import mui.material.transitions.TransitionTimeout
import mui.system.SlotComponentProps
import playground.shell.Check
import playground.shell.CheckList
import playground.shell.Kind
import playground.shell.Libraries
import playground.shell.Ref
import playground.shell.Sample
import playground.shell.StatusLine
import react.FC
import react.Key
import react.Props
import react.ReactNode
import react.dom.html.ReactHTML.div
import react.dom.html.ReactHTML.li
import react.dom.html.ReactHTML.ul
import react.useEffectOnce
import react.useState
import web.dom.ElementId
import web.dom.document

// Report the value that actually reached the transition slot, including a missing prop.
private val TransitionSlotProbe = FC<TransitionProps> { props ->
    div { +"enter=${props.enter}" }
}

private val TransitionPropsContent = FC<Props> {
    var shown by useState(false)
    var horizontal by useState(false)
    val (log, setLog) = useState(emptyList<String>())
    val (items, setItems) = useState(listOf("alpha", "beta", "gamma"))
    var leaving by useState<String?>(null)
    var initialChecks by useState<List<Check>?>(null)

    useEffectOnce {
        initialChecks = listOf(
            Check("Grow keeps its child mounted", document.getElementById(ElementId("transition-props-grow")) != null),
            Check("Fade defers mounting its child", document.getElementById(ElementId("transition-props-fade")) == null),
            Check(
                "The collapsed Accordion leaves its body unmounted",
                document.getElementById(ElementId("transition-props-accordion-body")) == null,
            ),
        ) + listOf("Menu", "Popover").flatMap { component ->
            listOf("object" to "enter=true", "resolver" to "enter=false").map { (form, expected) ->
                val root = document.getElementById(ElementId("transition-props-${component.lowercase()}-$form"))
                Check("$component forwards the transition $form", root?.textContent == expected)
            }
        }
    }

    initialChecks?.let {
        CheckList {
            id = "transition-props-initial-checks"
            checks = it
        }
    }

    fun record(entry: String) {
        setLog { it.plus(entry).takeLast(14) }
    }

    Button {
        id = ElementId("transition-props-toggle")
        onClick = {
            record("--- toggle -> ${!shown}")
            shown = !shown
        }
        +if (shown) "Hide transitions" else "Show transitions"
    }

    // All six handlers, plus the object arms of timeout and easing, plus appear/enter/exit.
    Grow {
        `in` = shown
        appear = true
        enter = true
        exit = true
        timeout = TransitionTimeout(appear = 900.0, enter = 700.0, exit = 300.0)
        easing = TransitionEasing(enter = "cubic-bezier(0, 0, 0.2, 1)", exit = "cubic-bezier(0.4, 0, 1, 1)")
        onEnter = { _, isAppearing -> record("grow onEnter isAppearing=$isAppearing") }
        onEntering = { _, isAppearing -> record("grow onEntering isAppearing=$isAppearing") }
        onEntered = { _, isAppearing -> record("grow onEntered isAppearing=$isAppearing") }
        onExit = { node -> record("grow onExit tag=${node.tagName}") }
        onExiting = { _ -> record("grow onExiting") }
        onExited = { _ -> record("grow onExited") }

        Paper {
            id = ElementId("transition-props-grow")
            +"Grow — six handlers, object timeout + easing"
        }
    }

    // Fade forwards both mount flags to its internal transition.
    Fade {
        `in` = shown
        mountOnEnter = true
        unmountOnExit = true
        timeout = 500
        onEntered = { _, _ -> record("fade onEntered (mounted)") }
        onExited = { _ -> record("fade onExited (unmounted)") }

        Paper {
            id = ElementId("transition-props-fade")
            +"Fade — mountOnEnter + unmountOnExit"
        }
    }

    // Calling done synchronously finishes the transition before the fallback timeout.
    Zoom {
        `in` = shown
        timeout = 1200
        addEndListener = { node, done ->
            record("zoom addEndListener tag=${node.tagName}")
            done()
        }
        onEntered = { _, _ -> record("zoom onEntered") }
        onExited = { _ -> record("zoom onExited") }

        Paper {
            id = ElementId("transition-props-zoom")
            +"Zoom — addEndListener completes at once (1200ms timeout is bypassed)"
        }
    }

    // The scalar arms of timeout and easing, next to Slide's own props.
    Slide {
        `in` = shown
        direction = SlideDirection.up
        appear = false
        timeout = 400
        easing = "ease-in-out"
        onEntering = { _, _ -> record("slide onEntering") }
        onExiting = { _ -> record("slide onExiting") }

        Paper {
            id = ElementId("transition-props-slide")
            +"Slide — direction = up, scalar timeout + easing"
        }
    }

    Button {
        id = ElementId("transition-props-orientation")
        onClick = { horizontal = !horizontal }
        +"Change collapse orientation"
    }

    Collapse {
        `in` = shown
        orientation = if (horizontal) Orientation.horizontal else Orientation.vertical
        collapsedSize = "0px"
        disablePrefersReducedMotion = true
        timeout = 600
        onEntered = { _, _ -> record("collapse onEntered") }
        onExited = { _ -> record("collapse onExited") }

        div { +"Collapse — disablePrefersReducedMotion = true" }
    }

    // Keep each item in the list until its exit animation completes.
    ul {
        id = ElementId("transition-props-items")
        for (item in items) {
            li {
                key = Key(item)

                Grow {
                    `in` = leaving != item
                    appear = false
                    timeout = 350
                    onExited = { _ ->
                        record("item '$item' removed in onExited")
                        setItems { list -> list.filter { it != item } }
                        leaving = null
                    }

                    Paper {
                        +item
                        Button {
                            id = ElementId("transition-props-remove-$item")
                            onClick = { leaving = item }
                            +"remove"
                        }
                    }
                }
            }
        }
    }

    Tooltip {
        id = ElementId("transition-props-tooltip")
        title = ReactNode("Tooltip transition slot")
        open = shown
        slotProps = unsafeJso<TooltipSlotProps> {
            transition = unsafeJso<TransitionProps> {
                timeout = 800
                onEntered = { _, _ -> record("tooltip slot onEntered") }
                onExited = { _ -> record("tooltip slot onExited") }
            }
        }

        Button {
            id = ElementId("transition-props-tooltip-anchor")
            +"tooltip anchor"
        }
    }

    Accordion {
        id = ElementId("transition-props-accordion")
        expanded = shown
        slotProps = unsafeJso<AccordionSlotProps> {
            transition = unsafeJso<TransitionProps> {
                timeout = 900
                unmountOnExit = true
                onEntered = { _, _ -> record("accordion slot onEntered") }
                onExited = { _ -> record("accordion slot onExited") }
            }
        }

        AccordionSummary {
            +"Accordion transition slot"
        }
        AccordionDetails {
            div {
                id = ElementId("transition-props-accordion-body")
                +"body — unmountOnExit through slotProps.transition"
            }
        }
    }

    val transitionObject = unsafeJso<TransitionProps> { enter = true }
    for (form in listOf("object", "resolver")) {
        Menu {
            key = Key("menu-$form")
            id = ElementId("transition-props-menu-$form")
            open = false
            keepMounted = true
            disablePortal = true
            slots = unsafeJso<MenuSlots> { transition = TransitionSlotProbe }
            slotProps = unsafeJso<MenuSlotProps> {
                transition = if (form == "object") {
                    SlotComponentProps(transitionObject)
                } else {
                    SlotComponentProps { state -> unsafeJso { enter = state.open } }
                }
            }
        }

        Popover {
            key = Key("popover-$form")
            id = ElementId("transition-props-popover-$form")
            open = false
            keepMounted = true
            disablePortal = true
            slots = unsafeJso<PopoverSlots> { transition = TransitionSlotProbe }
            slotProps = unsafeJso<PopoverSlotProps> {
                transition = if (form == "object") {
                    SlotComponentProps(transitionObject)
                } else {
                    SlotComponentProps { state -> unsafeJso { enter = state.open } }
                }
            }
        }
    }

    StatusLine {
        id = "transition-props-status"
        fields = listOf(
            "shown" to shown,
            "orientation" to if (horizontal) Orientation.horizontal else Orientation.vertical,
            "items" to items.joinToString(","),
            "events" to log.joinToString(" | "),
        )
    }
}

val TransitionPropsSample: Sample = Sample(
    id = "transition-props",
    library = Libraries.Material,
    title = "Transition props",
    kind = Kind.Check,
    covers = listOf(
        "Collapse, Fade, Grow, Slide, Zoom transition props",
        "Material Orientation.horizontal and Orientation.vertical",
        "TransitionProps enter and exit callbacks, mount options, timeout and easing",
        "TooltipSlotProps.transition, AccordionSlotProps.transition",
        "MenuSlotProps.transition and PopoverSlotProps.transition via both SlotComponentProps factories",
    ),
    fileName = "TransitionPropsSample.kt",
    refs = listOf(Ref("kotlin-wrappers#1412", "https://github.com/JetBrains/kotlin-wrappers/issues/1412")),
    notes = "Toggle the transitions to observe callback order and mounting. Removing an item waits for Grow.onExited.",
    content = TransitionPropsContent,
)
