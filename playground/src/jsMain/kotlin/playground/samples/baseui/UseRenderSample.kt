package playground.samples.baseui

import baseui.*
import emotion.react.Global
import emotion.react.styles
import js.objects.recordOf
import js.objects.unsafeJso
import kotlinx.js.JsPlainObject
import playground.shell.*
import react.*
import react.dom.html.ButtonHTMLAttributes
import react.dom.html.ReactHTML.button
import react.dom.html.ReactHTML.div
import react.dom.html.ReactHTML.p
import react.dom.html.ReactHTML.section
import web.animations.awaitAnimationFrame
import web.aria.*
import web.cssom.*
import web.cssom.LineStyle.Companion.solid
import web.dom.ElementId
import web.dom.document
import web.html.ButtonType
import web.html.HTMLButtonElement
import web.html.HTMLElement
import web.html.button
import playground.shell.Ref as SampleRef

@JsPlainObject
private external interface UseRenderBadgeState : UseRenderState {
    val active: Boolean
    val count: Int
    val tone: String
}

// Forward children, events, style, className and the merged ref before adding the callback's own title.
// A lowercase named callback avoids Base UI mistaking Kotlin's generated lambda name for a component.
private fun renderUseRenderButton(
    nativeProps: HTMLProps<HTMLElement>,
    state: UseRenderBadgeState,
): ReactElement<*> = button.create {
    +nativeProps
    title = "callback:${state.tone}"
}

val UseRenderSample: Sample = Sample(
    id = "use-render",
    library = Libraries.BaseUi,
    title = "useRender",
    kind = Kind.Check,
    covers = listOf(
        "All four useRender overloads: state and enabled omitted or supplied",
        "Default div/button tags, record props, typed plain-object state and nullable results",
        "RenderProp element merging and callback forwarding, event/style/class/ordinary prop precedence",
        "Default data attributes, custom mapping and suppression",
        "Single and multiple UseRenderRef attachment, enabled cleanup and reattachment",
    ),
    fileName = "UseRenderSample.kt",
    refs = listOf(SampleRef("Base UI useRender", "https://base-ui.com/react/utils/use-render")),
    notes = "Click the merged button to observe element>props event order. Change state to update default and " +
            "mapped attributes. Hide then show the optional buttons to verify both nullable overloads and ref " +
            "cleanup/reattachment; every hook is called on every render. The callback button forwards its supplied props.",
    content = FC<Props> {
        var enabled by useState(true)
        var active by useState(true)
        var mergedClicks by useState(0)
        var singleClicks by useState(0)
        var callbackClicks by useState(0)
        var callbackEvent by useState("none")
        var domChecks by useState<List<Check>?>(null)
        val singleRef = useRef<HTMLButtonElement>()
        val firstRef = useRef<HTMLButtonElement>()
        val secondRef = useRef<HTMLButtonElement>()
        val eventOrder = useRef("")
        val cleanupSeen = useRef(false)
        val reattached = useRef(false)
        val state = UseRenderBadgeState(active = active, count = if (active) 2 else 0, tone = if (active) "calm" else "quiet")

        // Keep these four calls unconditional, including both calls whose enabled flag changes.
        val defaultElement: ReactElement<*> = useRender(
            props = UseRenderProps(
                recordOf(
                    "id" to "use-render-default",
                    "children" to "Default div from record props",
                    "title" to "record props",
                )
            ),
        )
        val singleElement: ReactElement<*>? = useRender(
            enabled = enabled,
            defaultTagName = button,
            ref = UseRenderRef(singleRef),
            props = unsafeJso<ButtonHTMLAttributes<HTMLButtonElement>> {
                id = ElementId("use-render-single")
                type = ButtonType.button
                children = ReactNode("Single ref button")
                onClick = { singleClicks++ }
            },
        )
        val mergedElement: ReactElement<*> = useRender(
            state = state,
            defaultTagName = div,
            props = unsafeJso<ButtonHTMLAttributes<HTMLButtonElement>> {
                id = ElementId("use-render-merged")
                title = "props title"
                className = ClassName("bui-use-render-props")
                style = unsafeJso {
                    color = NamedColor.red
                    padding = 4.px
                    borderWidth = 2.px
                }
                children = ReactNode("Props children")
                onClick = {
                    eventOrder.current = "${eventOrder.current}>props"
                    mergedClicks++
                }
            },
            render = RenderProp(button.create {
                type = ButtonType.button
                title = "element title"
                className = ClassName("bui-use-render-element")
                style = unsafeJso {
                    color = NamedColor.green
                    padding = 10.px
                    borderRadius = 8.px
                }
                onClick = { eventOrder.current = "element" }
                +"Merged element button"
            }),
        )
        val callbackElement: ReactElement<*>? = useRender(
            state = state,
            enabled = enabled,
            defaultTagName = div,
            ref = UseRenderRef(arrayOf(firstRef, secondRef)),
            props = unsafeJso<ButtonHTMLAttributes<HTMLButtonElement>> {
                id = ElementId("use-render-callback")
                type = ButtonType.button
                title = "forwarded title"
                className = ClassName("bui-use-render-callback")
                style = unsafeJso { padding = 12.px }
                children = ReactNode("Forwarded callback button")
                onClick = { event ->
                    callbackClicks++
                    callbackEvent = "${event.type}:${event.currentTarget.id}"
                }
            },
            stateAttributesMapping = recordOf(
                "count" to { value -> recordOf("data-quantity" to value.toString(), "data-scale" to "mapped") },
                "tone" to { _ -> null },
            ),
            render = RenderProp(::renderUseRenderButton),
        )

        useEffect(enabled, active, mergedClicks, singleClicks, callbackClicks) {
            awaitAnimationFrame()
            val defaultNode = document.getElementById(ElementId("use-render-default"))
            val merged = document.getElementById(ElementId("use-render-merged"))?.unsafeCast<HTMLButtonElement>()
            val single = document.getElementById(ElementId("use-render-single"))
            val callback = document.getElementById(ElementId("use-render-callback"))?.unsafeCast<HTMLButtonElement>()
            val singleAttached = single != null && singleRef.current == single
            val multipleAttached = callback != null && firstRef.current == callback && secondRef.current == callback
            val cleaned = single == null && callback == null &&
                    singleRef.current == null && firstRef.current == null && secondRef.current == null
            if (!enabled && cleaned) cleanupSeen.current = true
            if (enabled && cleanupSeen.current == true && singleAttached && multipleAttached) reattached.current = true
            domChecks = listOf(
                Check(
                    "Default tag and record props reach the DOM", defaultNode?.tagName == "DIV" &&
                            defaultNode.textContent == "Default div from record props" && defaultNode.getAttribute("title") == "record props"
                ),
                Check(
                    "Fixed render replaces the default tag and wins ordinary props/children", merged?.tagName == "BUTTON" &&
                            merged.title == "element title" && merged.textContent == "Merged element button"
                ),
                Check(
                    "Fixed element classes precede supplied classes", merged?.getAttribute("class") ==
                            "bui-use-render-element bui-use-render-props"
                ),
                Check(
                    "Fixed styles override conflicts and preserve both objects' unique styles", merged?.style?.padding == "10px" &&
                            merged.style.borderWidth == "2px" && merged.style.borderRadius == "8px"
                ),
                Check("Fixed element events run before supplied handlers", mergedClicks == 0 || eventOrder.current == "element>props"),
                Check(
                    "Default state attributes track truthy values and omit false/zero", merged?.getAttribute("data-active") ==
                            (if (active) "" else null) && merged?.getAttribute("data-count") ==
                            (if (active) "2" else null) && merged?.getAttribute("data-tone") == state.tone
                ),
                Check(
                    "Single ref attaches to the default button or clears when disabled", if (enabled) singleAttached &&
                            single.tagName == "BUTTON" else single == null && singleRef.current == null
                ),
                Check(
                    "Both array refs attach to the callback result or clear when disabled", if (enabled) multipleAttached
                    else callback == null && firstRef.current == null && secondRef.current == null
                ),
                Check(
                    "Callback forwards children/class/style and owns its title", !enabled ||
                            (callback?.textContent == "Forwarded callback button" && callback.title == "callback:${state.tone}" &&
                                    callback.classList.contains(ClassName("bui-use-render-callback")) && callback.style.padding == "12px")
                ),
                Check(
                    "Custom mapping expands count, suppresses tone and keeps default active", !enabled ||
                            (callback?.getAttribute("data-quantity") == state.count.toString() &&
                                    callback.getAttribute("data-scale") == "mapped" && !callback.hasAttribute("data-count") &&
                                    !callback.hasAttribute("data-tone") && callback.getAttribute("data-active") == (if (active) "" else null))
                ),
                Check("Forwarded callback click receives its native button", callbackClicks == 0 || callbackEvent == "click:use-render-callback"),
            )
        }

        Global {
            styles {
                ".bui-use-render-sample" {
                    maxWidth = 720.px
                    color = Color("#182230")
                }
                ".bui-use-render-controls, .bui-use-render-targets" {
                    display = Display.flex
                    flexWrap = FlexWrap.wrap
                    alignItems = AlignItems.center
                    gap = 10.px
                    marginTop = 12.px
                }
                ".bui-use-render-sample button" {
                    padding = Padding(9.px, 12.px)
                    border = Border(1.px, solid, Color("#98a2b3"))
                    borderRadius = 6.px
                    backgroundColor = NamedColor.white
                    cursor = Cursor.pointer
                }
                ".bui-use-render-sample button:focus-visible" {
                    outline = Outline(2.px, solid, Color("#175cd3"))
                    outlineOffset = 2.px
                }
                ".bui-use-render-controls button[aria-pressed=true]" {
                    backgroundColor = Color("#eff8ff")
                }
                ".bui-use-render-targets" {
                    padding = 14.px
                    border = Border(1.px, solid, Color("#d0d5dd"))
                    borderRadius = 8.px
                }
            }
        }
        CheckList {
            id = "use-render-api-checks"
            checks = listOf(
                Check(
                    "Both Boolean overloads return an element exactly when enabled",
                    (singleElement != null) == enabled && (callbackElement != null) == enabled
                )
            )
        }
        section {
            className = ClassName("bui-use-render-sample")
            p { +"The fixed element merges its props. The render callback forwards its props to a native button." }
            div {
                className = ClassName("bui-use-render-controls")
                button {
                    id = ElementId("use-render-toggle-enabled")
                    type = ButtonType.button
                    ariaPressed = if (enabled) AriaPressed.`true` else AriaPressed.`false`
                    ariaControls = ElementId("use-render-optional")
                    onClick = { enabled = !enabled }
                    +if (enabled) "Hide optional buttons" else "Show optional buttons"
                }
                button {
                    id = ElementId("use-render-toggle-state")
                    type = ButtonType.button
                    ariaPressed = if (active) AriaPressed.`true` else AriaPressed.`false`
                    onClick = { active = !active }
                    +if (active) "Use inactive / zero state" else "Use active / count 2 state"
                }
            }
            div {
                className = ClassName("bui-use-render-targets")
                +defaultElement
                +mergedElement
            }
            div {
                id = ElementId("use-render-optional")
                className = ClassName("bui-use-render-targets")
                role = AriaRole.group
                ariaLabel = "Optional useRender buttons"
                +singleElement
                +callbackElement
                if (!enabled) p { +"Both hooks returned null. Show the buttons to reattach the refs." }
            }
            StatusLine {
                id = "use-render-status"
                ariaLive = AriaLive.polite
                fields = listOf(
                    "enabled" to enabled,
                    "active" to active,
                    "count" to state.count,
                    "mergedClicks" to mergedClicks,
                    "order" to eventOrder.current,
                    "singleClicks" to singleClicks,
                    "callbackClicks" to callbackClicks,
                    "singleRef" to singleRef.current?.tagName,
                    "arrayRefs" to (firstRef.current != null && firstRef.current == secondRef.current),
                    "cleanupSeen" to cleanupSeen.current,
                    "reattached" to reattached.current,
                )
            }
        }
        domChecks?.let { committed ->
            CheckList {
                id = "use-render-dom-checks"
                checks = committed
            }
        }
    },
)
