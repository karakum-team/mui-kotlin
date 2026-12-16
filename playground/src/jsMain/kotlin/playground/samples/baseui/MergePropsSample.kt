package playground.samples.baseui

import baseui.*
import js.objects.unsafeJso
import playground.shell.*
import playground.shell.Ref
import react.*
import react.dom.events.MouseEvent
import react.dom.events.NativeMouseEvent
import react.dom.html.ButtonHTMLAttributes
import react.dom.html.ReactHTML.button
import react.dom.html.ReactHTML.div
import web.aria.AriaLive
import web.aria.polite
import web.cssom.ClassName
import web.cssom.Display
import web.cssom.FlexWrap
import web.cssom.px
import web.dom.ElementId
import web.dom.document
import web.html.ButtonType
import web.html.HTMLButtonElement
import web.html.button

private typealias MergeButtonProps = ButtonHTMLAttributes<HTMLButtonElement>

private external interface ValueProps : Props {
    var onValue: (Int) -> Unit
}

private fun mergeInputChecks(): List<Check> {
    val a = unsafeJso<MergeButtonProps> {
        className = ClassName("a")
        disabled = true
    }
    val b = unsafeJso<MergeButtonProps> {
        className = ClassName("b")
        disabled = false
    }
    val absent: MergeButtonProps? = undefined
    val forwarded = mergeProps(a, b) { previous ->
        unsafeJso<MergeButtonProps> {
            +previous
            title = previous.className.toString()
        }
    }
    val first = MergePropsInput<MergeButtonProps> { empty ->
        unsafeJso<MergeButtonProps> { title = empty.title ?: "start" }
    }
    val replace = MergePropsInput<MergeButtonProps> { previous ->
        unsafeJso<MergeButtonProps> { title = "${previous.title}:${previous.className}" }
    }
    val fixed = mergeProps(first, MergePropsInput(a), undefined, replace, MergePropsInput(b))
    val mixed = mergePropsN(arrayOf(first, MergePropsInput(b), undefined, MergePropsInput(a), replace, MergePropsInput(b)))

    val calls = mutableListOf<String>()
    val left = unsafeJso<ValueProps> { onValue = { calls += "left$it" } }
    val right = unsafeJso<ValueProps> { onValue = { calls += "right$it" } }
    mergeProps(left, right).onValue(7)
    mergeProps(left) { unsafeJso<ValueProps> { onValue = { calls += "getter$it" } } }.onValue(8)

    return listOf(
        Check(
            "Two to five objects merge classes right to left",
            mergeProps(a, b).className.toString() == "b a" && mergeProps(a, b, a).className.toString() == "a b a" &&
                    mergeProps(a, b, a, b).className.toString() == "b a b a" &&
                    mergeProps(a, b, a, b, b).className.toString() == "b b a b a",
        ),
        Check(
            "mergeClassNames handles pairs and missing classes",
            mergeClassNames(a.className, b.className).toString() == "b a" &&
                    mergeClassNames(undefined, b.className) == b.className && mergeClassNames(undefined, undefined) == null,
        ),
        Check(
            "Missing inputs are skipped and a trailing getter can forward previous props",
            mergeProps(absent, undefined).disabled == null && mergeProps(undefined, b).disabled == false &&
                    forwarded.title == "b a" && forwarded.disabled == false &&
                    mergeProps(a, undefined, b) { it }.disabled == false &&
                    mergeProps(a, b, undefined, a) { it }.disabled == true,
        ),
        Check("First and middle getters replace the accumulated props", fixed.title == "start:a" && fixed.className == b.className),
        Check(
            "mergePropsN handles empty, single and long object arrays",
            mergePropsN(emptyArray<MergeButtonProps>()).disabled == null && mergePropsN(arrayOf(a)).disabled == true &&
                    mergePropsN(arrayOf(a, b, undefined, a, b, b)).className.toString() == "b b a b a",
        ),
        Check("Array getters see prior inputs and replace them", mixed.title == "start:a b" && mixed.className == b.className),
        Check("Value callbacks chain right to left until a getter replaces them", calls == listOf("right7", "left7", "getter8")),
    )
}

private enum class ClickMode(val id: String, val label: String) {
    Normal("normal", "Run both handlers"),
    Default("default", "preventDefault()"),
    BaseUI("base-ui", "preventBaseUIHandler()"),
}

private data class MergeClick(
    val mode: ClickMode,
    val order: String,
    val sameEvent: Boolean,
    val defaultPrevented: Boolean,
    val basePrevented: Boolean,
)

private fun useMergedButton(
    mode: ClickMode,
    report: (MergeClick) -> Unit,
    leftRef: react.Ref<HTMLButtonElement>? = null,
    rightRef: react.Ref<HTMLButtonElement>? = null,
): ReactElement<*> {
    var order = ""
    var sameEvent = false
    val defaults = unsafeJso<MergeButtonProps> {
        ref = leftRef
        type = ButtonType.button
        title = "Default title"
        className = ClassName("merge-props-internal")
        style = unsafeJso {
            padding = 4.px
            borderWidth = 1.px
        }
        onClick = { order += ">internal" }
    }
    val user = unsafeJso<MergeButtonProps> {
        ref = rightRef
        id = ElementId("merge-props-${mode.id}")
        title = mode.label
        children = ReactNode(mode.label)
        className = ClassName("merge-props-user")
        style = unsafeJso {
            padding = 8.px
            borderRadius = 6.px
        }
        onClick = { event ->
            order += "user"
            val enhanced = makeEventPreventable(event)
            val original: MouseEvent<HTMLButtonElement, NativeMouseEvent> = enhanced.asSyntheticEvent()
            sameEvent = original === event && enhanced.baseUIHandlerPrevented != true
            when (mode) {
                ClickMode.Normal -> Unit
                ClickMode.Default -> original.preventDefault()
                ClickMode.BaseUI -> enhanced.preventBaseUIHandler()
            }
        }
    }
    // A getter owns its handler chain. Forward once, then inspect the completed click.
    val merged = mergeProps(defaults, user) { previous ->
        unsafeJso<MergeButtonProps> {
            +previous
            onClick = { event ->
                order = ""
                previous.onClick?.invoke(event)
                val prevented = makeEventPreventable(event).baseUIHandlerPrevented == true
                report(MergeClick(mode, order, sameEvent, event.defaultPrevented, prevented))
            }
        }
    }
    return useRender(defaultTagName = button, props = merged)
}

val MergePropsSample: Sample = Sample(
    id = "merge-props",
    library = Libraries.BaseUi,
    title = "mergeProps",
    kind = Kind.Check,
    covers = listOf(
        "mergeProps with objects, trailing getters and MergePropsInput",
        "mergePropsN with object and mixed arrays, mergeClassNames",
        "useRender with merged props, styles, refs and click handlers",
        "makeEventPreventable, BaseUIEvent.asSyntheticEvent and preventBaseUIHandler",
    ),
    fileName = "MergePropsSample.kt",
    refs = listOf(Ref("Base UI mergeProps", "https://base-ui.com/react/utils/merge-props")),
    notes = "Try each button. The user handler runs first. Only preventBaseUIHandler() skips the internal handler.",
    content = FC<Props> {
        val left = useRef<HTMLButtonElement>()
        val right = useRef<HTMLButtonElement>()
        var lastClick by useState<MergeClick?>(null)
        var domChecks by useState<List<Check>?>(null)
        val report: (MergeClick) -> Unit = { lastClick = it }
        val normal = useMergedButton(ClickMode.Normal, report, left, right)
        val preventDefault = useMergedButton(ClickMode.Default, report)
        val preventBaseUI = useMergedButton(ClickMode.BaseUI, report)

        useEffectOnce {
            val node = right.current
            domChecks = listOf(
                Check(
                    "Only the rightmost ref attaches to the rendered button",
                    left.current == null && node != null && node == document.getElementById(ElementId("merge-props-normal")),
                ),
                Check(
                    "useRender forwards the winning title, children and ordered classes",
                    node?.title == ClickMode.Normal.label && node.textContent == ClickMode.Normal.label &&
                            node.getAttribute("class") == "merge-props-user merge-props-internal",
                ),
                Check(
                    "Styles keep unique fields and the rightmost padding",
                    node?.style?.padding == "8px" && node.style.borderWidth == "1px" && node.style.borderRadius == "6px",
                ),
            )
        }

        div {
            style = unsafeJso {
                display = Display.flex
                flexWrap = FlexWrap.wrap
                gap = 8.px
            }
            +normal
            +preventDefault
            +preventBaseUI
        }
        val click = lastClick
        StatusLine {
            id = "merge-props-status"
            ariaLive = AriaLive.polite
            fields = listOf(
                "mode" to (click?.mode?.id ?: "none"),
                "order" to (click?.order ?: "none"),
                "sameEvent" to click?.sameEvent,
                "defaultPrevented" to click?.defaultPrevented,
                "baseUIHandlerPrevented" to click?.basePrevented,
            )
        }
        CheckList {
            id = "merge-props-checks"
            checks = mergeInputChecks() + listOf(
                Check("The click keeps its original React event", click == null || click.sameEvent),
                Check(
                    "Only Base UI prevention skips the internal handler",
                    click == null || click.order == if (click.mode == ClickMode.BaseUI) "user" else "user>internal",
                ),
                Check(
                    "React and Base UI prevention flags are independent",
                    click == null || (click.defaultPrevented == (click.mode == ClickMode.Default) &&
                            click.basePrevented == (click.mode == ClickMode.BaseUI)),
                ),
            )
        }
        domChecks?.let {
            CheckList {
                id = "merge-props-dom-checks"
                checks = it
            }
        }
    },
)
