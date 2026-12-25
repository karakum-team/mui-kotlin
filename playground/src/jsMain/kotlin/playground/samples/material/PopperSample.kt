package playground.samples.material

import js.array.jsArrayOf
import js.objects.unsafeJso
import mui.material.Popper
import mui.material.PopperOwnerState
import mui.material.PopperPlacementType
import mui.material.PopperSlotProps
import mui.material.PopperSlots
import mui.material.children
import mui.system.SlotComponentProps
import mui.system.sx
import playground.shell.Check
import playground.shell.CheckList
import playground.shell.Kind
import playground.shell.Libraries
import playground.shell.Ref
import playground.shell.Sample
import playground.shell.StatusLine
import popper.core.Instance
import popper.core.Options
import popper.core.PositioningStrategy
import react.FC
import react.Props
import react.ReactNode
import react.dom.html.HTMLAttributes
import react.dom.html.ReactHTML.aside
import react.dom.html.ReactHTML.button
import react.dom.html.ReactHTML.div
import react.useEffect
import react.useEffectOnce
import react.useRef
import react.useState
import web.animations.awaitAnimationFrame
import web.cssom.Color
import web.cssom.NamedColor
import web.cssom.getComputedStyle
import web.cssom.px
import web.dom.ElementId
import web.html.ButtonType
import web.html.HTMLButtonElement
import web.html.HTMLDivElement
import web.html.HTMLElement
import web.html.button

private const val ROOT_ID = "popper-root"
private const val PORTAL_TITLE = "Portaled popper"
private const val INLINE_TITLE = "Inline popper"
private const val CLOSED_TITLE = "Closed popper"

private val rootSlots = PopperSlots(root = aside)

private val openSlotProps = PopperSlotProps(
    root = SlotComponentProps<HTMLAttributes<HTMLDivElement>, PopperOwnerState> { state ->
        unsafeJso {
            title = when {
                state.open && state.disablePortal == true -> INLINE_TITLE
                state.open && state.disablePortal == false -> PORTAL_TITLE
                else -> CLOSED_TITLE
            }
        }
    },
)

private val closedRootProps = unsafeJso<HTMLAttributes<HTMLDivElement>> { title = CLOSED_TITLE }
private val closedSlotProps = PopperSlotProps(root = SlotComponentProps(closedRootProps))

private val fixedOptions = Options(
    placement = PopperPlacementType.bottomStart,
    modifiers = jsArrayOf(),
    strategy = PositioningStrategy.fixed,
)

val PopperSample: Sample = Sample(
    id = "popper",
    library = Libraries.Material,
    title = "Popper",
    kind = Kind.Check,
    covers = listOf(
        "PopperProps.anchorEl / container / disablePortal / keepMounted",
        "PopperProps.placement / popperOptions / popperRef / ref",
        "PopperProps.children render function",
        "PopperSlots.root and PopperSlotProps.root with object and owner-state callback",
    ),
    fileName = "PopperSample.kt",
    refs = listOf(Ref("Material Popper API", "https://mui.com/material-ui/api/popper/")),
    notes = "Toggle the Popper to verify that the root stays mounted while the positioning instance is released. " +
            "Switch the portal off and on to move the root between the anchor's parent and the portal container.",
    content = FC<Props> {
        var ready by useState(false)
        var shown by useState(true)
        var inlineMode by useState(false)
        var results by useState<List<Check>?>(null)
        val anchor = useRef<HTMLButtonElement>()
        val inlineParent = useRef<HTMLDivElement>()
        val portalParent = useRef<HTMLDivElement>()
        val rootRef = useRef<HTMLElement>()
        val instanceRef = useRef<Instance>()

        useEffectOnce { ready = true }
        useEffect(ready, shown, inlineMode) {
            if (!ready) return@useEffect
            // A portal mounts in its own commit and Popper.js applies positioning after that commit.
            awaitAnimationFrame()
            awaitAnimationFrame()

            val root = rootRef.current
            val instance = instanceRef.current
            val placement = root?.getAttribute("data-popper-placement")
            val expectedParent = if (inlineMode) inlineParent.current else portalParent.current
            val expectedTitle = when {
                !shown -> CLOSED_TITLE
                inlineMode -> INLINE_TITLE
                else -> PORTAL_TITLE
            }
            val hidden = root?.let { getComputedStyle(it).display == "none" }
            results = listOf(
                Check(
                    "The custom root tag receives the forwarded id and ref",
                    root?.tagName == "ASIDE" && root.id == ElementId(ROOT_ID),
                ),
                Check("The portal option controls the root's DOM parent", root != null && root.parentElement === expectedParent),
                Check("Root slot props match the object or callback result", root?.title == expectedTitle),
                Check("keepMounted retains the root and updates visibility", hidden == !shown),
                Check(
                    "popperRef tracks the fixed-strategy instance",
                    if (shown) instance?.state?.options?.strategy == PositioningStrategy.fixed else instance == null,
                ),
                Check(
                    "The render callback reports the real placement",
                    if (shown) {
                        placement != null && placement == instance?.state?.placement?.toString() &&
                                root.textContent == "Actual placement: $placement"
                    } else {
                        root?.textContent?.startsWith("Actual placement: ") == true
                    },
                ),
            )
        }

        div {
            ref = inlineParent
            id = ElementId("popper-inline-parent")
            style = unsafeJso { minHeight = 70.px }

            button {
                id = ElementId("popper-toggle")
                ref = anchor
                type = ButtonType.button
                onClick = { shown = !shown }
                +if (shown) "Hide Popper" else "Show Popper"
            }
            button {
                id = ElementId("popper-toggle-portal")
                type = ButtonType.button
                onClick = { inlineMode = !inlineMode }
                +if (inlineMode) "Use portal" else "Disable portal"
            }
            div {
                id = ElementId("popper-portal-parent")
                ref = portalParent
            }

            if (ready) {
                Popper {
                    id = ElementId(ROOT_ID)
                    ref = rootRef
                    open = shown
                    anchorEl = anchor.current
                    container = portalParent.current
                    disablePortal = inlineMode
                    keepMounted = true
                    placement = PopperPlacementType.bottomStart
                    popperOptions = fixedOptions
                    popperRef = instanceRef
                    slots = rootSlots
                    slotProps = if (shown) openSlotProps else closedSlotProps
                    sx {
                        backgroundColor = Color("#173552")
                        color = NamedColor.white
                        padding = 8.px
                    }
                    children { props -> ReactNode("Actual placement: ${props.placement}") }
                }
            }
        }

        StatusLine {
            id = "popper-status"
            fields = listOf("open" to shown, "portal" to !inlineMode)
        }
        results?.let { readyChecks ->
            CheckList {
                id = "popper-checks"
                checks = readyChecks
            }
        }
    },
)
