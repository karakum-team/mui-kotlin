package playground.samples.baseui

import baseui.Accordion
import baseui.AccordionHeaderState
import baseui.AccordionItemState
import baseui.AccordionPanelState
import baseui.AccordionRootProps
import baseui.AccordionRootState
import baseui.AccordionTriggerState
import baseui.AccordionValue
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
import react.Key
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
import web.cssom.number
import web.cssom.pct
import web.cssom.px
import web.dom.ElementId
import web.dom.document
import web.html.ButtonType
import web.html.HTMLElement
import web.html.button

// The uncontrolled root and its status start with the same typed selection.
private val defaultAccordionExpanded: AccordionValue<String> = arrayOf("item-1")

private data class AccordionChange(
    val count: Int = 0,
    val reason: String = "-",
    val event: String = "-",
    val sum: Int = 0,
)

private data class AccordionItemChange(
    val count: Int = 0,
    val value: Int = 0,
    val open: Boolean = false,
    val reason: String = "-",
)

// Lowercase names keep Base UI from mistaking Kotlin render lambdas for React components.
private fun renderAccordionNumbers(
    props: HTMLAttributes<HTMLElement>,
    state: AccordionRootState<Int>,
): ReactElement<*> = div.create {
    +props
    title = "sum=${state.value.sum()}; selected=${state.value.joinToString(",").ifEmpty { "-" }}"
}

private fun renderAccordionItem(
    props: HTMLAttributes<HTMLElement>,
    state: AccordionItemState,
): ReactElement<*> = div.create {
    +props
    title = "selected=${state.value.joinToString(",").ifEmpty { "-" }}; disabled=${state.disabled}"
}

private fun renderAccordionPanel(
    props: HTMLAttributes<HTMLElement>,
    state: AccordionPanelState,
): ReactElement<*> = div.create {
    +props
    title = "open=${state.open}; selected=${state.value.joinToString(",").ifEmpty { "-" }}"
}

val AccordionSample: Sample = Sample(
    id = "accordion",
    library = Libraries.BaseUi,
    title = "Accordion",
    kind = Kind.Check,
    covers = listOf(
        "Accordion.Root/Item/Header/Trigger/Panel (5 parts)",
        "AccordionValue<String> uncontrolled / AccordionValue<Int> controlled multiple",
        "typed onValueChange and Root className/style/render state helpers",
        "Item disabled/onOpenChange and inherited state on all four child parts",
        "Panel keepMounted / hiddenUntilFound",
    ),
    fileName = "AccordionSample.kt",
    refs = listOf(
        Ref("docs/plans/base-ui.md", "https://github.com/karakum-team/mui-kotlin/blob/main/docs/plans/base-ui.md"),
        Ref("Base UI Accordion", "https://base-ui.com/react/components/accordion"),
    ),
    notes = "Checks compare callbacks and state helpers with the committed DOM. Numeric panels remain mounted, " +
        "and Section 1 supports the browser's Find command.",
    content = FC<Props> {
        var expandedItems by useState(defaultAccordionExpanded)
        val (singleChange, setSingleChange) = useState(AccordionChange())
        var numbers by useState<AccordionValue<Int>>(arrayOf(2))
        val (multipleChange, setMultipleChange) = useState(AccordionChange())
        val (itemChange, setItemChange) = useState(AccordionItemChange())
        var multipleDisabled by useState(false)
        var domChecks by useState<List<Check>?>(null)

        useEffect(expandedItems, numbers, multipleDisabled, singleChange, multipleChange, itemChange) {
            val singleRoot = document.getElementById(ElementId("accordion-single"))
            val multipleRoot = document.getElementById(ElementId("accordion-multiple"))
            val selection = numbers.joinToString(",").ifEmpty { "-" }
            domChecks = listOf(
                Check(
                    "Uncontrolled String selection agrees with trigger ARIA and Root state",
                    expandedItems.size <= 1 &&
                        expandedItems.all { it in setOf("item-1", "item-2") } &&
                        singleRoot?.matches(".accordion-single-count-${expandedItems.size}") == true &&
                        (1..2).all { item ->
                            val open = "item-$item" in expandedItems
                            val trigger = document.getElementById(ElementId("accordion-single-trigger-$item"))
                            trigger?.getAttribute("aria-expanded") == open.toString() &&
                                (!open || document.getElementById(ElementId("accordion-single-panel-$item")) != null)
                        },
                ),
                Check(
                    "String callback reads change details after interaction",
                    singleChange.count == 0 || (singleChange.reason != "-" && singleChange.event != "-"),
                ),
                Check(
                    "Controlled Int selection reaches all three Root state helpers",
                    numbers.all { it == 1 || it == 2 } && numbers.distinct().size == numbers.size &&
                        multipleRoot?.matches(".accordion-multiple-count-${numbers.size}.accordion-disabled-$multipleDisabled") == true &&
                        multipleRoot.getAttribute("title") == "sum=${numbers.sum()}; selected=$selection" &&
                        multipleRoot.style.opacity == if (numbers.isEmpty()) "0.8" else "1",
                ),
                Check(
                    "Item, Header and Trigger helpers inherit the whole selection",
                    (1..3).all { item ->
                        val open = item in numbers
                        val disabled = multipleDisabled || item == 3
                        val row = document.getElementById(ElementId("accordion-multiple-item-$item"))
                        val trigger = document.getElementById(ElementId("accordion-multiple-trigger-$item"))
                        row?.getAttribute("title") == "selected=$selection; disabled=$disabled" &&
                            row.matches(".accordion-item-open-$open") &&
                            row.querySelector(".accordion-header-open-$open") != null &&
                            trigger?.matches(".accordion-trigger-open-$open") == true &&
                            trigger.getAttribute("aria-expanded") == open.toString() &&
                            trigger.matches(":disabled") == disabled
                    },
                ),
                Check(
                    "Panel persistence and state helpers retain all numeric panels",
                    (1..3).all { item ->
                        val open = item in numbers
                        val panel = document.getElementById(ElementId("accordion-multiple-panel-$item"))
                        panel?.getAttribute("role") == "region" &&
                            panel.getAttribute("title") == "open=$open; selected=$selection" &&
                            panel.matches(".accordion-panel-open-$open")
                    },
                ),
                Check(
                    "Typed numeric callback and Item onOpenChange agree",
                    itemChange.count == multipleChange.count &&
                        (multipleChange.count == 0 || (
                            multipleChange.sum == numbers.sum() && multipleChange.event != "-" &&
                                multipleChange.reason == itemChange.reason &&
                                (itemChange.value in numbers) == itemChange.open
                            )),
                ),
            )
        }

        Global {
            styles {
                ".accordion-sample" { color = Color("#182230"); maxWidth = 720.px }
                ".accordion-examples" { display = Display.flex; flexWrap = FlexWrap.wrap; gap = 20.px }
                ".accordion-example" { width = 320.px; maxWidth = 100.pct }
                ".accordion-label" { fontWeight = FontWeight.bold }
                ".bui-accordion-root" {
                    display = Display.flex
                    flexDirection = FlexDirection.column
                    boxSizing = BoxSizing.borderBox
                    width = 100.pct
                    border = Border(1.px, solid, Color("#d0d5dd"))
                    borderRadius = 6.px
                    backgroundColor = NamedColor.white
                }
                ".bui-accordion-item + .bui-accordion-item" { borderTop = Border(1.px, solid, Color("#eaecf0")) }
                ".bui-accordion-header" { margin = 0.px }
                ".bui-accordion-trigger" {
                    display = Display.flex
                    width = 100.pct
                    padding = 12.px
                    fontSize = 14.px
                    color = Color("#182230")
                    backgroundColor = Color("transparent")
                    border = Border(0.px, solid, Color("transparent"))
                    cursor = Cursor.pointer
                }
                ".bui-accordion-trigger[data-panel-open]" { fontWeight = FontWeight.bold; backgroundColor = Color("#eff8ff") }
                ".bui-accordion-trigger:disabled" { color = Color("#667085"); cursor = Cursor.notAllowed }
                ".bui-accordion-panel" { backgroundColor = Color("#f8f9fa") }
                ".accordion-panel-content" { padding = 12.px }
                ".accordion-sample button:focus-visible" { outline = Outline(2.px, solid, Color("#175cd3")); outlineOffset = 2.px }
                ".accordion-control" { marginTop = 12.px; minHeight = 36.px; padding = 8.px }
            }
        }

        section {
            className = ClassName("accordion-sample")
            p { +"Click a trigger, or Tab to it and press Enter or Space. Section 3 is unavailable." }
            div {
                className = ClassName("accordion-examples")
                div {
                    className = ClassName("accordion-example")
                    p { id = ElementId("accordion-single-label"); className = ClassName("accordion-label"); +"One String value · uncontrolled" }
                    Accordion.Root<AccordionRootProps<String>> {
                        id = ElementId("accordion-single")
                        ariaLabelledBy = ElementId("accordion-single-label")
                        defaultValue = defaultAccordionExpanded
                        className { state: AccordionRootState<String> ->
                            ClassName("bui-accordion-root accordion-single-count-${state.value.size}")
                        }
                        onValueChange = { next, details ->
                            expandedItems = next
                            setSingleChange { previous ->
                                AccordionChange(previous.count + 1, details.reason, details.event.type.toString())
                            }
                        }
                        for (item in 1..2) {
                            Accordion.Item {
                                key = Key(item)
                                className = ClassName("bui-accordion-item")
                                value = "item-$item"
                                Accordion.Header {
                                    className = ClassName("bui-accordion-header")
                                    Accordion.Trigger {
                                        id = ElementId("accordion-single-trigger-$item")
                                        className = ClassName("bui-accordion-trigger")
                                        +"Trigger $item"
                                    }
                                }
                                Accordion.Panel {
                                    id = ElementId("accordion-single-panel-$item")
                                    className = ClassName("bui-accordion-panel")
                                    div { className = ClassName("accordion-panel-content"); +"Content $item" }
                                }
                            }
                        }
                    }
                    StatusLine {
                        id = "accordion-status"
                        fields = listOf(
                            "expanded" to expandedItems.joinToString(",").ifEmpty { "-" },
                            "reason" to singleChange.reason,
                            "changes" to singleChange.count,
                            "event" to singleChange.event,
                        )
                    }
                }
                div {
                    className = ClassName("accordion-example")
                    p { id = ElementId("accordion-multiple-label"); className = ClassName("accordion-label"); +"Multiple Int values · controlled" }
                    Accordion.Root<AccordionRootProps<Int>> {
                        id = ElementId("accordion-multiple")
                        ariaLabelledBy = ElementId("accordion-multiple-label")
                        multiple = true
                        value = numbers
                        disabled = multipleDisabled
                        className { state: AccordionRootState<Int> ->
                            ClassName("bui-accordion-root accordion-multiple-count-${state.value.size} accordion-disabled-${state.disabled}")
                        }
                        style { state: AccordionRootState<Int> ->
                            unsafeJso<CSSProperties> { opacity = number(if (state.value.isEmpty()) 0.8 else 1.0) }
                        }
                        render(::renderAccordionNumbers)
                        onValueChange = { next, details ->
                            numbers = next
                            setMultipleChange { previous ->
                                AccordionChange(previous.count + 1, details.reason, details.event.type.toString(), next.sum())
                            }
                        }
                        for (item in 1..3) {
                            Accordion.Item {
                                key = Key(item)
                                id = ElementId("accordion-multiple-item-$item")
                                value = item
                                disabled = item == 3
                                onOpenChange = { open, details ->
                                    setItemChange { previous ->
                                        AccordionItemChange(previous.count + 1, item, open, details.reason)
                                    }
                                }
                                className { state: AccordionItemState ->
                                    ClassName("bui-accordion-item accordion-item-open-${state.open}")
                                }
                                render(::renderAccordionItem)
                                Accordion.Header {
                                    className { state: AccordionHeaderState ->
                                        ClassName("bui-accordion-header accordion-header-open-${state.open}")
                                    }
                                    Accordion.Trigger {
                                        id = ElementId("accordion-multiple-trigger-$item")
                                        className { state: AccordionTriggerState ->
                                            ClassName("bui-accordion-trigger accordion-trigger-open-${state.open}")
                                        }
                                        +if (item == 3) "Section 3 · unavailable" else "Section $item"
                                    }
                                }
                                Accordion.Panel {
                                    id = ElementId("accordion-multiple-panel-$item")
                                    if (item == 1) hiddenUntilFound = true else keepMounted = true
                                    className { state: AccordionPanelState ->
                                        ClassName("bui-accordion-panel accordion-panel-open-${state.open}")
                                    }
                                    render(::renderAccordionPanel)
                                    div {
                                        className = ClassName("accordion-panel-content")
                                        +"Content $item · numeric item value $item"
                                    }
                                }
                            }
                        }
                    }
                    button {
                        id = ElementId("accordion-toggle-disabled")
                        className = ClassName("accordion-control")
                        type = ButtonType.button
                        onClick = { multipleDisabled = !multipleDisabled }
                        +if (multipleDisabled) "Enable numeric accordion" else "Disable numeric accordion"
                    }
                    StatusLine {
                        id = "accordion-multiple-status"
                        fields = listOf(
                            "expanded" to numbers.joinToString(",").ifEmpty { "-" },
                            "sum" to numbers.sum(),
                            "changes" to multipleChange.count,
                            "reason" to multipleChange.reason,
                            "event" to multipleChange.event,
                            "item" to if (itemChange.count == 0) "-" else "${itemChange.value}:${itemChange.open}",
                            "disabled" to multipleDisabled,
                        )
                    }
                }
            }
        }

        domChecks?.let { committedChecks ->
            CheckList { id = "accordion-checks"; checks = committedChecks }
        }
    },
)
