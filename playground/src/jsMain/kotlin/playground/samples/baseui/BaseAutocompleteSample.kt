package playground.samples.baseui

import baseui.*
import emotion.react.Global
import emotion.react.styles
import js.array.ReadonlyArray
import kotlinx.js.JsPlainObject
import playground.shell.*
import playground.shell.Ref
import react.*
import react.dom.html.ReactHTML.button
import react.dom.html.ReactHTML.div
import react.dom.html.ReactHTML.form
import react.dom.html.ReactHTML.label
import react.dom.html.ReactHTML.p
import react.dom.html.ReactHTML.section
import web.animations.awaitAnimationFrame
import web.aria.*
import web.cssom.*
import web.cssom.Auto.Companion.auto
import web.cssom.LineStyle.Companion.solid
import web.cssom.None.Companion.none
import web.dom.ElementId
import web.dom.document
import web.form.FormData
import web.html.*

private data class AcCity(val code: String, val name: String)

@JsPlainObject
private external interface AcRegion : AutocompleteGroupData<AcCity> {
    val title: String
}

private val acCities: ReadonlyArray<AcCity> = arrayOf(
    AcCity("oslo", "Oslo"), AcCity("london", "London"), AcCity("lisbon", "Lisbon"),
    AcCity("rome", "Rome"), AcCity("kyoto", "Kyoto"), AcCity("sydney", "Sydney"),
)
private val acRegions: ReadonlyArray<AcRegion> = arrayOf(
    AcRegion(items = acCities.take(4).toTypedArray(), title = "Europe"),
    AcRegion(items = acCities.drop(4).toTypedArray(), title = "Further away"),
)

private external interface AcOptionProps : Props {
    var city: AcCity
    var prefix: String
    var onPress: ((String) -> Unit)?
}

private val AcOption = FC<AcOptionProps> { props ->
    val city = props.city
    Autocomplete.Item {
        value = city
        disabled = city.code == "sydney"
        className { state ->
            ClassName("base-ac-item ${props.prefix}-item-${city.code} base-ac-highlight-${state.highlighted}")
        }
        onClick = { props.onPress?.invoke(city.name) }
        +city.name
        if (city.code == "sydney") +" · unavailable"
    }
}

private external interface AcPartsProps : Props {
    var prefix: String
    var labelText: String
    var grouped: Boolean
    var grid: Boolean?
    var inPage: Boolean?
    var closeAction: (() -> Unit)?
    var onPress: ((String) -> Unit)?
}

private val AcFlatStatus = FC<AcPartsProps> { props ->
    val items = Autocomplete.useFilteredItems<AcCity>()
    Autocomplete.Status {
        className = ClassName("base-ac-results")
        StatusLine {
            id = "${props.prefix}-results"
            fields = listOf("rows" to items.size, "source" to items.joinToString(",") { it.code })
        }
    }
}

private val AcGroupStatus = FC<AcPartsProps> { props ->
    val groups = Autocomplete.useFilteredItems<AcRegion>()
    Autocomplete.Status {
        className = ClassName("base-ac-results")
        StatusLine {
            id = "${props.prefix}-results"
            fields = listOf(
                "groups" to groups.size,
                "source" to groups.flatMap { it.items.toList() }.joinToString(",") { it.code },
            )
        }
    }
}

private val AcGrid = FC<AcPartsProps> { props ->
    val items = Autocomplete.useFilteredItems<AcCity>()
    for ((index, row) in items.toList().chunked(2).withIndex()) {
        Autocomplete.Row {
            key = Key(index.toString())
            className = ClassName("base-ac-row")
            for (city in row) AcOption {
                key = Key(city.code)
                this.city = city
                prefix = props.prefix
            }
        }
    }
}

private val AcList = FC<AcPartsProps> { props ->
    Autocomplete.Empty {
        id = ElementId("${props.prefix}-empty")
        className = ClassName("base-ac-empty")
        +"No cities found. Try another spelling."
    }
    Autocomplete.List {
        id = ElementId("${props.prefix}-list")
        className = ClassName("base-ac-list")
        when {
            props.grid == true -> AcGrid { +props }
            props.grouped -> children { raw: Any?, index: Int ->
                // Collection renderers intentionally retain the upstream independent `any` boundary.
                val region = raw.unsafeCast<AcRegion>()
                Fragment.create {
                    key = Key(region.title)
                    if (index > 0) Autocomplete.Separator { className = ClassName("base-ac-separator") }
                    Autocomplete.Group {
                        items = region.items
                        Autocomplete.GroupLabel {
                            className = ClassName("base-ac-group-label")
                            +region.title
                        }
                        Autocomplete.Collection {
                            children { item: Any?, _: Int ->
                                AcOption.create {
                                    city = item.unsafeCast<AcCity>()
                                    key = Key(city.code)
                                    prefix = props.prefix
                                    onPress = props.onPress
                                }
                            }
                        }
                    }
                }
            }

            else -> children { raw: Any?, _: Int ->
                AcOption.create {
                    city = raw.unsafeCast<AcCity>()
                    key = Key(city.code)
                    prefix = props.prefix
                }
            }
        }
    }
}

private val AcParts = FC<AcPartsProps> { props ->
    label {
        htmlFor = ElementId("${props.prefix}-input")
        className = ClassName("base-ac-label")
        +props.labelText
    }
    Autocomplete.InputGroup {
        className = ClassName("base-ac-input-group")
        Autocomplete.Input {
            id = ElementId("${props.prefix}-input")
            className = ClassName("base-ac-input")
            placeholder = "Search cities…"
        }
        Autocomplete.Clear {
            id = ElementId("${props.prefix}-clear")
            className = ClassName("base-ac-icon-button")
            ariaLabel = "Clear ${props.labelText}"
            +"×"
        }
        if (props.inPage != true) Autocomplete.Trigger {
            id = ElementId("${props.prefix}-trigger")
            className { state -> ClassName("base-ac-icon-button base-ac-open-${state.open}") }
            ariaLabel = "Show ${props.labelText}"
            render { triggerProps, state ->
                button.create {
                    +triggerProps
                    title = "open=${state.open}, disabled=${state.disabled}"
                }
            }
            Autocomplete.Icon {
                className = ClassName("base-ac-icon")
                +"▾"
            }
        }
    }
    div {
        id = ElementId("${props.prefix}-display")
        className = ClassName("base-ac-display")
        Autocomplete.Value {
            children { text: String -> ReactNode("display=$text") }
        }
    }
    if (props.grouped) AcGroupStatus { +props } else AcFlatStatus { +props }
    if (props.inPage == true) {
        div {
            className = ClassName("base-ac-inline-list")
            AcList { +props }
        }
    } else Autocomplete.Portal {
        Autocomplete.Backdrop { className = ClassName("base-ac-backdrop") }
        Autocomplete.Positioner {
            className = ClassName("base-ac-positioner")
            side = Side.bottom
            align = Align.start
            sideOffset = 7
            Autocomplete.Popup {
                id = ElementId("${props.prefix}-popup")
                className { state -> ClassName("base-ac-popup base-ac-popup-open-${state.open}") }
                Autocomplete.Arrow { className = ClassName("base-ac-arrow") }
                AcList { +props }
                props.closeAction?.let { close ->
                    button {
                        id = ElementId("base-autocomplete-close")
                        type = ButtonType.button
                        className = ClassName("base-ac-popup-action")
                        onMouseDown = { it.preventDefault() }
                        onClick = { close() }
                        +"Close with actions"
                    }
                }
            }
        }
    }
}

val BaseAutocompleteSample: Sample = Sample(
    id = "base-autocomplete",
    library = Libraries.BaseUi,
    title = "Autocomplete",
    kind = Kind.Check,
    covers = listOf(
        "All 21 components, both hooks, state helpers and typed Value renderer",
        "Flat/grouped Root and createRoot, public FC and standard React creation",
        "list / both / inline / none modes, inline preview versus typed query",
        "Controlled grouped external filtering, disabled item/root, static grid and in-page list",
        "Typed text/open/highlight events, cancellation, form submission and popup actions",
    ),
    fileName = "BaseAutocompleteSample.kt",
    refs = listOf(Ref("Base UI Autocomplete", "https://base-ui.com/react/components/autocomplete")),
    notes = "Type ‘L’ in Both, then use the arrow keys to preview a city while the query stays unchanged. " +
            "Enter commits the text. Escape closes the popup. List filters groups externally and submits on item press. " +
            "Try Left and Right in the Inline grid. None records clicks on the static list. Sydney is disabled. " +
            "Block Rome tests cancellation in Both. Choose Hold close, open Both and click Close with actions. " +
            "Finish close removes the popup.",
    content = FC<Props> {
        var query by useState("")
        var listQuery by useState("")
        var inlineQuery by useState("")
        var noneQuery by useState("")
        var bothOpen by useState(false)
        var holdClose by useState(false)
        var closingHeld by useState(false)
        var blockRome by useState(false)
        var cancelled by useState(0)
        var pressed by useState("-")
        var valueEvent by useState("-")
        var openEvent by useState("-")
        var highlightEvent by useState("-")
        var eventCount by useState(0)
        var submissions by useState(0)
        var snapshot by useState("not-submitted")
        var domChecks by useState<List<Check>?>(null)
        val actions = useRef<AutocompleteRootActions>()
        val formRef = useRef<HTMLFormElement>(null)
        val matcher = Autocomplete.useFilter(AutocompleteFilterOptions())
        val matchingRegions: ReadonlyArray<AcRegion> = useMemo(listQuery, matcher) {
            acRegions.mapNotNull { region ->
                val matches = region.items.filter { matcher.contains(it, listQuery) { item -> item.name } }.toTypedArray()
                if (matches.isEmpty()) null else AcRegion(items = matches, title = region.title)
            }.toTypedArray()
        }
        val rootComponent: FC<AutocompleteRootProps<*>> = Autocomplete.Root
        val commonElement = rootComponent.create()
        val groupedElement = rootComponent.create<AutocompleteGroupedRootProps<AcCity, AcRegion>> { items = acRegions }

        fun recordValue(source: String, text: String, details: AutocompleteRootChangeEventDetails) {
            valueEvent = "$source:$text/${details.reason}/${details.event.type}/canceled=${details.isCanceled}"
            eventCount += 1
        }

        useEffect(query, listQuery, inlineQuery, noneQuery, bothOpen, closingHeld, eventCount, pressed) {
            awaitAnimationFrame()
            val data = formRef.current?.let { FormData(it) }
            val prefixes = listOf("both", "list", "inline", "none")
            fun input(mode: String) = document.getElementById(ElementId("base-autocomplete-$mode-input"))
                ?.unsafeCast<HTMLInputElement>()

            val matchingBoth = acCities.filter { matcher.contains(it, query.trim()) { city -> city.name } }
            val expectedBoth = matchingBoth.joinToString(",") { it.code }
            val expectedGroups = matchingRegions.flatMap { it.items.toList() }.joinToString(",") { it.code }
            fun text(id: String) = document.getElementById(ElementId(id))?.textContent?.removeSuffix("\u2060")
            domChecks = listOf(
                Check("Form fields serialize each displayed string", prefixes.all { mode ->
                    data?.get("base-autocomplete-$mode")?.toString() == input(mode)?.value
                }),
                Check("Value's String renderer follows the displayed input, including previews", prefixes.all { mode ->
                    text("base-autocomplete-$mode-display") == "display=${input(mode)?.value}"
                }),
                Check(
                    "Both filters by the query while the input can preview a highlight",
                    text("base-autocomplete-both-results") == "rows=${matchingBoth.size} source=$expectedBoth"
                ),
                Check(
                    "Grouped useFilteredItems preserves externally filtered source groups",
                    text("base-autocomplete-list-results") == "groups=${matchingRegions.size} source=$expectedGroups"
                ),
                Check(
                    "Inline mode keeps its six source objects despite the query",
                    text("base-autocomplete-inline-results") == "rows=6 source=oslo,london,lisbon,rome,kyoto,sydney"
                ),
                Check(
                    "None mode keeps both in-page groups despite the query",
                    text("base-autocomplete-none-results") == "groups=2 source=oslo,london,lisbon,rome,kyoto,sydney"
                ),
                Check(
                    "The controlled open state reaches the input",
                    input("both")?.getAttribute("aria-expanded") == bothOpen.toString()
                ),
                Check(
                    "Sydney remains disabled in the mounted in-page list",
                    document.querySelector(".base-autocomplete-none-item-sydney")?.hasAttribute("data-disabled") == true
                ),
                Check(
                    "The public FC's disabled input is excluded from form submission",
                    document.getElementById(ElementId("base-autocomplete-disabled-input"))
                        ?.unsafeCast<HTMLInputElement>()?.disabled == true && data?.has("base-autocomplete-disabled") == false
                ),
            )
        }

        Global {
            styles {
                ".base-ac-sample" {
                    maxWidth = 740.px
                    color = Color("#182230")
                }
                ".base-ac-cards" {
                    display = Display.flex
                    flexWrap = FlexWrap.wrap
                    gap = 18.px
                }
                ".base-ac-card" {
                    width = 350.px
                    maxWidth = 100.pct
                }
                ".base-ac-label" {
                    display = Display.block
                    marginBottom = 7.px
                    fontWeight = FontWeight.bold
                    fontSize = 14.px
                }
                ".base-ac-input-group" {
                    display = Display.flex
                    alignItems = AlignItems.center
                    padding = 4.px
                    border = Border(1.px, solid, Color("#98a2b3"))
                    borderRadius = 8.px
                    backgroundColor = NamedColor.white
                }
                ".base-ac-input-group:focus-within" {
                    outline = Outline(2.px, solid, Color("#175cd3"))
                    outlineOffset = 2.px
                }
                ".base-ac-input" {
                    boxSizing = BoxSizing.borderBox
                    width = 100.pct
                    minWidth = 50.px
                    minHeight = 32.px
                    padding = 6.px
                    border = none
                    outline = none
                    backgroundColor = Color("transparent")
                    color = Color("#182230")
                    fontSize = 14.px
                }
                ".base-ac-icon-button" {
                    display = Display.flex
                    alignItems = AlignItems.center
                    justifyContent = JustifyContent.center
                    flexShrink = number(0.0)
                    width = 30.px
                    height = 30.px
                    border = none
                    borderRadius = 5.px
                    backgroundColor = Color("transparent")
                    color = Color("#475467")
                    cursor = Cursor.pointer
                }
                ".base-ac-open-true .base-ac-icon" { transform = rotate(180.deg) }
                ".base-ac-display" {
                    marginTop = 6.px
                    fontSize = 12.px
                    color = Color("#475467")
                    overflowWrap = OverflowWrap.anywhere
                }
                ".base-ac-results .pg-status" {
                    marginTop = 4.px
                    marginBottom = 10.px
                    fontSize = 11.px
                    overflowWrap = OverflowWrap.anywhere
                }
                ".base-ac-backdrop" {
                    position = Position.fixed
                    inset = 0.px
                    zIndex = integer(1000)
                    pointerEvents = none
                }
                ".base-ac-positioner" { zIndex = integer(1001) }
                ".base-ac-popup" {
                    boxSizing = BoxSizing.borderBox
                    width = 350.px
                    maxWidth = 90.vw
                    padding = 6.px
                    border = Border(1.px, solid, Color("#d0d5dd"))
                    borderRadius = 9.px
                    backgroundColor = NamedColor.white
                    color = Color("#182230")
                    fontFamily = FontFamily.sansSerif
                    boxShadow = BoxShadow(0.px, 8.px, 24.px, Color("rgb(16 24 40 / 18%)"))
                }
                ".base-ac-popup-open-false" {
                    opacity = number(0.4)
                    pointerEvents = none
                }
                ".base-ac-arrow" {
                    width = 10.px
                    height = 10.px
                    backgroundColor = NamedColor.white
                    transform = rotate(45.deg)
                }
                ".base-ac-arrow[data-side=bottom]" {
                    top = (-6).px
                    borderTop = Border(1.px, solid, Color("#d0d5dd"))
                    borderLeft = Border(1.px, solid, Color("#d0d5dd"))
                }
                ".base-ac-arrow[data-side=top]" {
                    bottom = (-6).px
                    borderBottom = Border(1.px, solid, Color("#d0d5dd"))
                    borderRight = Border(1.px, solid, Color("#d0d5dd"))
                }
                ".base-ac-list" {
                    maxHeight = 230.px
                    overflowY = auto
                    outline = none
                }
                ".base-ac-item" {
                    padding = Padding(8.px, 10.px)
                    borderRadius = 5.px
                    fontSize = 14.px
                    cursor = Cursor.pointer
                }
                ".base-ac-highlight-true" {
                    backgroundColor = Color("#eaf2ff")
                    color = Color("#1849a9")
                }
                ".base-ac-item[data-disabled]" {
                    color = Color("#98a2b3")
                    cursor = Cursor.default
                }
                ".base-ac-group-label" {
                    padding = Padding(6.px, 10.px)
                    fontSize = 11.px
                    fontWeight = FontWeight.bold
                    color = Color("#667085")
                }
                ".base-ac-separator" {
                    height = 1.px
                    margin = Margin(4.px, 8.px)
                    backgroundColor = Color("#eaecf0")
                }
                ".base-ac-row" {
                    display = Display.flex
                    gap = 4.px
                }
                ".base-ac-row .base-ac-item" {
                    flexGrow = number(1.0)
                    flexBasis = 0.px
                    minWidth = 0.px
                }
                ".base-ac-empty:not(:empty)" {
                    padding = 12.px
                    fontSize = 13.px
                    color = Color("#667085")
                }
                ".base-ac-inline-list" {
                    padding = 4.px
                    border = Border(1.px, solid, Color("#eaecf0"))
                    borderRadius = 8.px
                }
                ".base-ac-inline-list .base-ac-list" { maxHeight = 250.px }
                ".base-ac-inline-list .base-ac-item" { padding = Padding(5.px, 10.px) }
                ".base-ac-actions" {
                    display = Display.flex
                    flexWrap = FlexWrap.wrap
                    gap = 8.px
                    marginTop = 16.px
                }
                ".base-ac-actions button, .base-ac-popup-action" {
                    padding = Padding(7.px, 10.px)
                    border = Border(1.px, solid, Color("#d0d5dd"))
                    borderRadius = 6.px
                    backgroundColor = NamedColor.white
                    color = Color("#344054")
                    cursor = Cursor.pointer
                }
                ".base-ac-popup-action" {
                    width = 100.pct
                    marginTop = 6.px
                    fontSize = 12.px
                }
                ".base-ac-disabled" {
                    marginTop = 14.px
                    maxWidth = 350.px
                }
                ".base-ac-disabled .base-ac-input" {
                    border = Border(1.px, solid, Color("#eaecf0"))
                    borderRadius = 6.px
                    color = Color("#98a2b3")
                }
                ".base-ac-status" {
                    fontSize = 12.px
                    overflowWrap = OverflowWrap.anywhere
                }
            }
        }
        CheckList {
            id = "base-autocomplete-api-checks"
            checks = listOf(
                Check(
                    "All 21 namespace components have runtime exports", listOf<Any?>(
                        Autocomplete.Root, Autocomplete.Value, Autocomplete.Trigger, Autocomplete.Input,
                        Autocomplete.InputGroup, Autocomplete.Icon, Autocomplete.Clear, Autocomplete.List,
                        Autocomplete.Status, Autocomplete.Portal, Autocomplete.Backdrop, Autocomplete.Positioner,
                        Autocomplete.Popup, Autocomplete.Arrow, Autocomplete.Group, Autocomplete.GroupLabel,
                        Autocomplete.Item, Autocomplete.Row, Autocomplete.Collection, Autocomplete.Empty,
                        Autocomplete.Separator,
                    ).all { it != null && (jsTypeOf(it) == "function" || jsTypeOf(it) == "object") }),
                Check(
                    "The public FC creates common and explicitly grouped props",
                    commonElement.type == rootComponent && groupedElement.type == rootComponent
                ),
                Check(
                    "useFilter matches object labels with contains, startsWith and endsWith",
                    matcher.contains(acCities[0], "SL") { it.name } &&
                            matcher.startsWith(acCities[1], "lon") { it.name } &&
                            matcher.endsWith(acCities[4], "OTO") { it.name }),
            )
        }
        section {
            className = ClassName("base-ac-sample")
            p { +"Try the same city in each mode. Compare the text in the input with the query recorded below." }
            form {
                id = ElementId("base-autocomplete-form")
                ref = formRef
                onSubmit = { event ->
                    event.preventDefault()
                    val data = FormData(event.currentTarget)
                    submissions += 1
                    snapshot = listOf("both", "list", "inline", "none").joinToString("; ") { mode ->
                        "$mode=[${data.get("base-autocomplete-$mode")}]"
                    }
                }
                div {
                    className = ClassName("base-ac-cards")
                    div {
                        className = ClassName("base-ac-card")
                        Autocomplete.Root<AcCity> {
                            name = "base-autocomplete-both"
                            items = acCities
                            value = query
                            mode = AutocompleteRootMode.both
                            autoHighlight = AutocompleteRootAutoHighlight.always
                            open = bothOpen
                            actionsRef = actions
                            itemToStringValue = { it.name }
                            filter = { city, text, label -> matcher.contains(city, text, label ?: { it.name }) }
                            keepHighlight = true
                            openOnInputClick = true
                            limit = 6
                            onValueChange = { next: String, details: AutocompleteRootChangeEventDetails ->
                                if (blockRome && next == "Rome") {
                                    details.cancel()
                                    cancelled += 1
                                }
                                if (!details.isCanceled) query = next
                                recordValue("both", next, details)
                            }
                            onOpenChange = { next: Boolean, details: AutocompleteRootOpenChangeEventDetails ->
                                bothOpen = next
                                openEvent = "both:$next/${details.reason}/${details.event.type}"
                                if (next) closingHeld = false
                                if (!next && holdClose) {
                                    details.preventUnmountOnClose()
                                    closingHeld = true
                                }
                                eventCount += 1
                            }
                            onItemHighlighted = { city: AcCity?, details: AutocompleteRootHighlightEventDetails ->
                                highlightEvent = "both:${city?.code ?: "null"}/${details.reason}/index=${details.index}/${details.event.type}"
                                eventCount += 1
                            }
                            AcParts {
                                prefix = "base-autocomplete-both"
                                labelText = "Both · controlled query + preview"
                                grouped = false
                                closeAction = { actions.current?.close() }
                            }
                        }
                    }
                    div {
                        className = ClassName("base-ac-card")
                        Autocomplete.Root<AcCity, AcRegion> {
                            name = "base-autocomplete-list"
                            items = acRegions
                            filteredItems = matchingRegions
                            filter = null
                            value = listQuery
                            mode = AutocompleteRootMode.list
                            autoHighlight = AutocompleteRootAutoHighlight.`true`
                            itemToStringValue = { it.name }
                            submitOnItemClick = true
                            onValueChange = { next: String, details: AutocompleteRootChangeEventDetails ->
                                listQuery = next
                                recordValue("list", next, details)
                            }
                            onItemHighlighted = { city: AcCity?, details: AutocompleteRootHighlightEventDetails ->
                                highlightEvent = "list:${city?.code ?: "null"}/${details.reason}/index=${details.index}"
                                eventCount += 1
                            }
                            AcParts {
                                prefix = "base-autocomplete-list"
                                labelText = "List · external grouped filter + submit"
                                grouped = true
                            }
                        }
                    }
                    div {
                        className = ClassName("base-ac-card")
                        +Autocomplete.createRoot<AcCity> {
                            name = "base-autocomplete-inline"
                            items = acCities
                            defaultValue = ""
                            mode = AutocompleteRootMode.inline
                            autoHighlight = AutocompleteRootAutoHighlight.`false`
                            itemToStringValue = { it.name }
                            grid = true
                            onValueChange = { next: String, details: AutocompleteRootChangeEventDetails ->
                                inlineQuery = next
                                recordValue("inline", next, details)
                            }
                            onItemHighlighted = { city: AcCity?, details: AutocompleteRootHighlightEventDetails ->
                                highlightEvent = "inline:${city?.code ?: "null"}/${details.reason}/index=${details.index}"
                                eventCount += 1
                            }
                            AcParts {
                                prefix = "base-autocomplete-inline"
                                labelText = "Inline · static grid, preview on keys"
                                grouped = false
                                grid = true
                            }
                        }
                    }
                    div {
                        className = ClassName("base-ac-card")
                        +Autocomplete.createRoot<AcCity, AcRegion> {
                            name = "base-autocomplete-none"
                            items = acRegions
                            defaultValue = ""
                            mode = AutocompleteRootMode.none
                            inline = true
                            open = true
                            itemToStringValue = { it.name }
                            highlightItemOnHover = false
                            onValueChange = { next: String, details: AutocompleteRootChangeEventDetails ->
                                noneQuery = next
                                recordValue("none", next, details)
                            }
                            AcParts {
                                prefix = "base-autocomplete-none"
                                labelText = "None · static in-page suggestions"
                                grouped = true
                                inPage = true
                                onPress = { pressed = it }
                            }
                        }
                    }
                }
                div {
                    className = ClassName("base-ac-disabled")
                    +rootComponent.create<AutocompleteFlatRootProps<AcCity>> {
                        items = acCities
                        name = "base-autocomplete-disabled"
                        defaultValue = "Sydney"
                        disabled = true
                        label {
                            htmlFor = ElementId("base-autocomplete-disabled-input")
                            className = ClassName("base-ac-label")
                            +"Disabled · standard FC creation"
                        }
                        Autocomplete.Input {
                            id = ElementId("base-autocomplete-disabled-input")
                            className = ClassName("base-ac-input")
                        }
                    }
                }
                div {
                    className = ClassName("base-ac-actions")
                    button {
                        id = ElementId("base-autocomplete-block-rome")
                        type = ButtonType.button
                        onClick = { blockRome = !blockRome }
                        +if (blockRome) "Allow Rome" else "Block Rome"
                    }
                    button {
                        id = ElementId("base-autocomplete-hold-close")
                        type = ButtonType.button
                        ariaPressed = if (holdClose) AriaPressed.`true` else AriaPressed.`false`
                        onClick = {
                            holdClose = !holdClose
                            if (!holdClose && closingHeld) {
                                actions.current?.unmount()
                                closingHeld = false
                            }
                        }
                        +if (holdClose) "Release close" else "Hold close"
                    }
                    button {
                        id = ElementId("base-autocomplete-finish-close")
                        type = ButtonType.button
                        disabled = !closingHeld
                        onClick = {
                            actions.current?.unmount()
                            closingHeld = false
                        }
                        +"Finish close"
                    }
                    button {
                        id = ElementId("base-autocomplete-submit")
                        type = ButtonType.submit
                        +"Inspect form"
                    }
                }
            }
            StatusLine {
                id = "base-autocomplete-status"
                className = ClassName("base-ac-status")
                ariaLive = AriaLive.polite
                fields = listOf(
                    "query" to query, "listQuery" to listQuery, "inlineQuery" to inlineQuery, "noneQuery" to noneQuery,
                    "open" to bothOpen, "blockRome" to blockRome, "cancelled" to cancelled,
                    "holdClose" to holdClose, "closingHeld" to closingHeld, "pressed" to pressed
                )
            }
            StatusLine {
                id = "base-autocomplete-events"
                className = ClassName("base-ac-status")
                fields = listOf("value" to valueEvent, "open" to openEvent, "highlight" to highlightEvent)
            }
            StatusLine {
                id = "base-autocomplete-form-status"
                className = ClassName("base-ac-status")
                fields = listOf("submissions" to submissions, "form" to snapshot)
            }
        }
        domChecks?.let { committed ->
            CheckList {
                id = "base-autocomplete-dom-checks"
                checks = committed
            }
        }
    },
)
