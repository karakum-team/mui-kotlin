package playground.samples.baseui

import baseui.Collapsible
import baseui.CollapsiblePanelState
import baseui.CollapsibleRootState
import baseui.CollapsibleTriggerState
import baseui.TransitionStatus
import baseui.className
import baseui.render
import baseui.style
import emotion.react.Global
import emotion.react.styles
import js.objects.unsafeJso
import playground.shell.Check
import playground.shell.CheckList
import playground.shell.Kind
import playground.shell.Libraries
import playground.shell.Ref
import playground.shell.Sample
import playground.shell.StatusLine
import react.CSSProperties
import react.FC
import react.Props
import react.ReactElement
import react.create
import react.dom.html.HTMLAttributes
import react.dom.html.ReactHTML.button
import react.dom.html.ReactHTML.div
import react.dom.html.ReactHTML.p
import react.dom.html.ReactHTML.section
import react.useEffect
import react.useState
import web.aria.*
import web.cssom.AlignItems
import web.cssom.Border
import web.cssom.BoxSizing
import web.cssom.ClassName
import web.cssom.Color
import web.cssom.Cursor
import web.cssom.Display
import web.cssom.FlexDirection
import web.cssom.FlexWrap
import web.cssom.FontWeight
import web.cssom.LineStyle.Companion.solid
import web.cssom.NamedColor
import web.cssom.Outline
import web.cssom.PropertyName
import web.cssom.ms
import web.cssom.number
import web.cssom.px
import web.dom.ElementId
import web.dom.document
import web.html.ButtonType
import web.html.HTMLElement
import web.html.button

private fun collapsibleStateChecks(): List<Check> {
    val root = CollapsibleRootState(open = false, disabled = false, transitionStatus = null)
    val opening = CollapsibleRootState.copy(root, open = true, transitionStatus = TransitionStatus.starting)
    val trigger = CollapsibleTriggerState(open = true, disabled = false, transitionStatus = TransitionStatus.idle)
    val disabled = CollapsibleTriggerState.copy(trigger, disabled = true)
    val panel = CollapsiblePanelState(open = false, disabled = true, transitionStatus = TransitionStatus.ending)
    val hidden = CollapsiblePanelState.copy(panel, transitionStatus = null)
    return listOf(
        Check(
            "Root copy starts opening without changing the closed state",
            !root.open && root.transitionStatus == null && opening.open && !opening.disabled &&
                opening.transitionStatus == TransitionStatus.starting,
        ),
        Check(
            "Trigger copy retains inherited open and transitionStatus",
            !trigger.disabled && disabled.disabled && disabled.open && disabled.transitionStatus == TransitionStatus.idle,
        ),
        Check(
            "Panel copy clears the inherited transitionStatus",
            panel.transitionStatus == TransitionStatus.ending && hidden.transitionStatus == null && !hidden.open && hidden.disabled,
        ),
    )
}

private fun collapsibleClass(part: String, state: CollapsibleRootState): ClassName {
    val base = "bui-collapsible-$part"
    val disabled = if (state.disabled) " $base--disabled" else ""
    return ClassName("$base bui-collapsible-open-${state.open}$disabled")
}

private fun collapsibleStyle(state: CollapsibleRootState): CSSProperties = unsafeJso {
    opacity = number(if (state.disabled) 0.85 else 1.0)
}

private fun collapsibleTitle(state: CollapsibleRootState): String =
    "open=${state.open}, disabled=${state.disabled}, transitionStatus=${state.transitionStatus ?: "none"}"

private fun renderCollapsibleRoot(
    props: HTMLAttributes<HTMLElement>,
    state: CollapsibleRootState,
): ReactElement<*> = div.create {
    +props
    title = collapsibleTitle(state)
}

private fun renderCollapsibleTrigger(
    props: HTMLAttributes<HTMLElement>,
    state: CollapsibleTriggerState,
): ReactElement<*> = button.create {
    +props
    title = collapsibleTitle(state)
}

private fun renderCollapsiblePanel(
    props: HTMLAttributes<HTMLElement>,
    state: CollapsiblePanelState,
): ReactElement<*> = div.create {
    +props
    title = collapsibleTitle(state)
}

val CollapsibleSample: Sample = Sample(
    id = "collapsible",
    library = Libraries.BaseUi,
    title = "Collapsible",
    kind = Kind.Check,
    covers = listOf(
        "Collapsible.Root/Trigger/Panel (3 parts)",
        "CollapsibleRootProps.open / onOpenChange, including the trigger press event",
        "CollapsibleRootProps.disabled",
        "CollapsiblePanelProps.keepMounted",
        "Root, Trigger and Panel state factories, copies and className/style/render helpers",
    ),
    fileName = "CollapsibleSample.kt",
    refs = listOf(
        Ref("docs/plans/base-ui.md", "https://github.com/karakum-team/mui-kotlin/blob/main/docs/plans/base-ui.md"),
        Ref("Base UI Collapsible", "https://base-ui.com/react/components/collapsible"),
    ),
    notes = "Trigger and Panel inherit the three Root state properties. Each element's title shows its own " +
        "transition status. Keep mounted leaves the closed panel hidden in the DOM.",
    content = FC<Props> {
        var open by useState(false)
        var collapsibleDisabled by useState(false)
        var keepPanelMounted by useState(false)
        var changes by useState(0)
        var reason by useState("-")
        var triggerEvent by useState("-")
        var domChecks by useState<List<Check>?>(null)

        useEffect(open, collapsibleDisabled, keepPanelMounted) {
            val root = document.getElementById(ElementId("bui-collapsible-container"))
            val trigger = document.getElementById(ElementId("collapsible-trigger-btn"))
            val panel = document.getElementById(ElementId("collapsible-content-panel"))

            // Compare each part to its own transition attributes. Panel may already be idle while Root is starting.
            fun HTMLElement.matchesState(): Boolean {
                val prefix = "open=$open, disabled=$collapsibleDisabled, transitionStatus="
                val titleMatches = when {
                    hasAttribute("data-starting-style") -> title == prefix + "starting"
                    hasAttribute("data-ending-style") -> title == prefix + "ending"
                    else -> title == prefix + "idle" || title == prefix + "none"
                }
                val expectedOpacity = when {
                    this == panel -> if (matches("[data-starting-style], [data-ending-style]")) "0" else "1"
                    collapsibleDisabled -> "0.85"
                    else -> "1"
                }
                return matches(".bui-collapsible-open-$open") && style.opacity == expectedOpacity && titleMatches
            }

            domChecks = listOf(
                Check("Root helpers reflect controlled state", root?.matchesState() == true),
                Check(
                    "Trigger inherits state and controls the open panel",
                    trigger?.matchesState() == true && trigger.matches(":disabled") == collapsibleDisabled &&
                        trigger.getAttribute("aria-expanded") == open.toString() &&
                        trigger.getAttribute("aria-controls") == if (open) "collapsible-content-panel" else null,
                ),
                Check(
                    "Panel helpers reflect its own transition while mounted",
                    panel?.matchesState() ?: (!open && !keepPanelMounted),
                ),
            )
        }

        Global {
            styles {
                ".bui-collapsible-sample" {
                    boxSizing = BoxSizing.borderBox
                    maxWidth = 520.px
                    padding = 16.px
                    marginBottom = 24.px
                    color = Color("#182230")
                    backgroundColor = NamedColor.white
                    fontSize = 16.px
                    lineHeight = number(1.5)
                }
                ".bui-collapsible-root" {
                    display = Display.flex
                    flexDirection = FlexDirection.column
                    gap = 8.px
                    padding = 12.px
                    border = Border(1.px, solid, Color("#d0d5dd"))
                    borderRadius = 6.px
                    marginTop = 12.px
                    marginBottom = 12.px
                }
                ".bui-collapsible-root--disabled, .bui-collapsible-root[data-disabled]" {
                    backgroundColor = Color("#f8f9fa")
                    borderColor = Color("#eaecf0")
                }
                ".bui-collapsible-trigger" {
                    display = Display.inlineFlex
                    alignItems = AlignItems.center
                    padding = 8.px
                    fontSize = 14.px
                    fontWeight = FontWeight.bold
                    backgroundColor = Color("#175cd3")
                    color = NamedColor.white
                    border = Border(1.px, solid, Color("#154ec1"))
                    borderRadius = 4.px
                    cursor = Cursor.pointer
                }
                ".bui-collapsible-trigger:hover" {
                    backgroundColor = Color("#154ec1")
                }
                ".bui-collapsible-trigger[data-disabled]" {
                    backgroundColor = Color("#eaecf0")
                    color = Color("#98a2b3")
                    borderColor = Color("#d0d5dd")
                    cursor = Cursor.notAllowed
                }
                ".bui-collapsible-panel" {
                    transitionProperty = PropertyName.opacity
                    transitionDuration = 220.ms
                    padding = 12.px
                    backgroundColor = Color("#f8f9fa")
                    borderRadius = 4.px
                    border = Border(1.px, solid, Color("#eaecf0"))
                    marginTop = 4.px
                }
                ".bui-collapsible-controls" {
                    display = Display.flex
                    flexWrap = FlexWrap.wrap
                    gap = 8.px
                    marginTop = 12.px
                }
                ".bui-collapsible-controls button" {
                    minHeight = 36.px
                    padding = 8.px
                    border = Border(1.px, solid, Color("#475467"))
                    borderRadius = 4.px
                    fontSize = 14.px
                    backgroundColor = NamedColor.white
                    color = Color("#182230")
                    cursor = Cursor.pointer
                }
                ".bui-collapsible-controls button[aria-pressed=true]" {
                    backgroundColor = Color("#eff8ff")
                    borderColor = Color("#175cd3")
                }
                ".bui-collapsible-sample button:focus-visible" {
                    outline = Outline(2.px, solid, Color("#175cd3"))
                    outlineOffset = 2.px
                }
            }
        }

        section {
            id = ElementId("bui-collapsible-sample")
            className = ClassName("bui-collapsible-sample")

            CheckList {
                id = "collapsible-checks"
                checks = listOf(
                    Check("Collapsible namespace is loaded", jsTypeOf(Collapsible) == "object"),
                    Check("Collapsible.Root is loaded", jsTypeOf(Collapsible.Root) == "object" || jsTypeOf(Collapsible.Root) == "function"),
                    Check("Collapsible.Trigger is loaded", jsTypeOf(Collapsible.Trigger) == "object" || jsTypeOf(Collapsible.Trigger) == "function"),
                    Check("Collapsible.Panel is loaded", jsTypeOf(Collapsible.Panel) == "object" || jsTypeOf(Collapsible.Panel) == "function"),
                    Check("Trigger changes report their reason", changes == 0 || reason == "trigger-press"),
                ) + collapsibleStateChecks()
            }
            domChecks?.let { committedChecks ->
                CheckList {
                    id = "collapsible-dom-checks"
                    checks = committedChecks
                }
            }

            StatusLine {
                id = "collapsible-status"
                fields = listOf(
                    "open" to open.toString(),
                    "disabled" to collapsibleDisabled.toString(),
                    "keepMounted" to keepPanelMounted.toString(),
                    "changes" to changes,
                    "reason" to reason,
                    "triggerEvent" to triggerEvent,
                )
            }

            p { +"Click the trigger or focus it and press Enter or Space." }

            Collapsible.Root {
                id = ElementId("bui-collapsible-container")
                this.open = open
                onOpenChange = { nextOpen, details ->
                    open = nextOpen
                    changes += 1
                    reason = details.reason
                    triggerEvent = details.event.type.toString()
                }
                disabled = collapsibleDisabled
                className { state -> collapsibleClass("root", state) }
                style(::collapsibleStyle)
                render(::renderCollapsibleRoot)

                Collapsible.Trigger {
                    id = ElementId("collapsible-trigger-btn")
                    className { state -> collapsibleClass("trigger", state) }
                    style(::collapsibleStyle)
                    render(::renderCollapsibleTrigger)
                    +if (open) "Collapse content ▲" else "Expand content ▼"
                }

                Collapsible.Panel {
                    id = ElementId("collapsible-content-panel")
                    keepMounted = keepPanelMounted
                    className { state -> collapsibleClass("panel", state) }
                    style { state ->
                        val fading = state.transitionStatus == TransitionStatus.starting ||
                            state.transitionStatus == TransitionStatus.ending
                        unsafeJso<CSSProperties> { opacity = number(if (fading) 0.0 else 1.0) }
                    }
                    render(::renderCollapsiblePanel)
                    +"When you close this panel it fades out. Turn on Keep mounted to retain its contents in the DOM."
                }
            }

            div {
                className = ClassName("bui-collapsible-controls")
                button {
                    id = ElementId("collapsible-toggle-disabled-btn")
                    type = ButtonType.button
                    onClick = { collapsibleDisabled = !collapsibleDisabled }
                    +if (collapsibleDisabled) "Enable Collapsible" else "Disable Collapsible"
                }
                button {
                    id = ElementId("collapsible-toggle-keep-mounted-btn")
                    type = ButtonType.button
                    ariaPressed = if (keepPanelMounted) AriaPressed.`true` else AriaPressed.`false`
                    onClick = { keepPanelMounted = !keepPanelMounted }
                    +"Keep mounted"
                }
            }
        }
    }
)
