package playground.samples.baseui

import baseui.*
import emotion.react.Global
import emotion.react.styles
import js.array.ReadonlyArray
import kotlinx.js.JsPlainObject
import playground.shell.*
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
import playground.shell.Ref as SampleRef

private data class ComboCity(val code: String, val name: String)

@JsPlainObject
private external interface ComboRegion : ComboboxGroupData<ComboCity> {
    val label: String
}

private val comboCities: ReadonlyArray<ComboCity> = arrayOf(
    ComboCity("oslo", "Oslo"), ComboCity("berlin", "Berlin"), ComboCity("rome", "Rome"),
    ComboCity("lisbon", "Lisbon"), ComboCity("london", "London"), ComboCity("kyoto", "Kyoto"),
    ComboCity("seoul", "Seoul"), ComboCity("sydney", "Sydney"),
    ComboCity("vancouver", "Vancouver"), ComboCity("wellington", "Wellington"),
)
private val comboRegions: ReadonlyArray<ComboRegion> = arrayOf(
    ComboRegion(items = comboCities.take(5).toTypedArray(), label = "Europe"),
    ComboRegion(items = comboCities.drop(5).toTypedArray(), label = "Further away"),
)
private val comboKeys = CreateComboboxItemsOptions<ComboCity, String>(
    getValue = { it.code }, getLabel = { it.name },
)
private val comboByCode = Combobox.createItems(comboCities, comboKeys)
private val comboRegionsByCode = Combobox.createItems(comboRegions, comboKeys)
private val comboInitialCodes: ReadonlyArray<String> = arrayOf("oslo", "kyoto")

private fun ComboboxRootCommonProps<ComboCity, ComboCity>.cityValues() {
    itemToStringLabel = { it.name }
    itemToStringValue = { it.code }
    isItemEqualToValue = { item, selected -> item.code == selected.code }
}

private external interface ComboOptionProps : Props {
    var city: ComboCity
    var prefix: String
    var objects: Boolean
}

private val ComboOption = FC<ComboOptionProps> { props ->
    val city = props.city
    Combobox.Item {
        value = if (props.objects) city else city.code
        disabled = city.code == "sydney"
        className { state ->
            ClassName("combobox-item ${props.prefix}-item-${city.code} combobox-selected-${state.selected}")
        }
        Combobox.ItemIndicator {
            keepMounted = true
            className { state -> ClassName("combobox-indicator combobox-selected-${state.selected}") }
            +"✓"
        }
        +city.name
        if (city.code == "sydney") +" (unavailable)"
    }
}

private external interface ComboRowsProps : Props {
    var prefix: String
    var objects: Boolean
}

private val ComboGrid = FC<ComboRowsProps> { props ->
    // The hook returns source objects even though this root selects String keys.
    val rows = Combobox.useFilteredItems<ComboCity>()
    for ((index, cities) in rows.toList().chunked(2).withIndex()) {
        Combobox.Row {
            key = Key(index.toString())
            className = ClassName("combobox-row")
            for (city in cities) ComboOption {
                key = Key(city.code)
                this.city = city
                prefix = props.prefix
                objects = props.objects
            }
        }
    }
}

private val ComboFlatStatus = FC<ComboRowsProps> { props ->
    val rows = Combobox.useFilteredItems<ComboCity>()
    Combobox.Status {
        className = ClassName("combobox-results")
        StatusLine {
            id = "${props.prefix}-results"
            fields = listOf("rows" to rows.size, "source" to rows.joinToString(",") { it.code })
        }
    }
}

private val ComboGroupedStatus = FC<ComboRowsProps> { props ->
    val rows = Combobox.useFilteredItems<ComboRegion>()
    Combobox.Status {
        className = ClassName("combobox-results")
        StatusLine {
            id = "${props.prefix}-results"
            fields = listOf(
                "groups" to rows.size,
                "source" to rows.flatMap { it.items.toList() }.joinToString(",") { it.code },
            )
        }
    }
}

private external interface ComboPartsProps : Props {
    var prefix: String
    var labelText: String
    var objects: Boolean
    var multiple: Boolean
    var grouped: Boolean
    var grid: Boolean?
    var closeAction: (() -> Unit)?
}

private val ComboParts = FC<ComboPartsProps> { props ->
    val prefix = props.prefix
    // Combobox.Label names the trigger only when the search input lives in the popup.
    val searchInPopup = props.grouped && !props.multiple
    if (searchInPopup) Combobox.Label {
        className = ClassName("combobox-label")
        +props.labelText
    } else label {
        htmlFor = ElementId("$prefix-input")
        className = ClassName("combobox-label")
        +props.labelText
    }
    Combobox.InputGroup {
        className { state -> ClassName("combobox-input-group combobox-focused-${state.focused}") }
        if (props.multiple) {
            Combobox.Chips {
                className = ClassName("combobox-chips")
                Combobox.Value {
                    children { raw: Any? ->
                        // Value's upstream `any` boundary is independent of the typed root.
                        val codes = raw?.unsafeCast<ReadonlyArray<String>>() ?: emptyArray()
                        Fragment.create {
                            for (code in codes) {
                                val city = comboCities.first { it.code == code }
                                Combobox.Chip {
                                    key = Key(city.code)
                                    className = ClassName("combobox-chip $prefix-chip")
                                    +city.name
                                    Combobox.ChipRemove {
                                        className = ClassName("combobox-chip-remove")
                                        ariaLabel = "Remove ${city.name}"
                                        +"×"
                                    }
                                }
                            }
                        }
                    }
                }
                Combobox.Input {
                    id = ElementId("$prefix-input")
                    className = ClassName("combobox-input")
                    placeholder = "Add a city…"
                }
            }
        } else if (!searchInPopup) {
            Combobox.Input {
                id = ElementId("$prefix-input")
                className = ClassName("combobox-input")
                placeholder = "Search destinations…"
            }
        }
        Combobox.Clear {
            id = ElementId("$prefix-clear")
            className = ClassName("combobox-clear")
            ariaLabel = "Clear ${props.labelText}"
            +"×"
        }
        Combobox.Trigger {
            id = ElementId("$prefix-trigger")
            val variant = if (searchInPopup) "combobox-picker" else "combobox-trigger"
            className { state -> ClassName("$variant combobox-open-${state.open}") }
            if (searchInPopup) {
                Combobox.Value { placeholder = ReactNode("Choose a city…") }
            } else {
                ariaLabel = "Show ${props.labelText}"
            }
            Combobox.Icon {
                className = ClassName("combobox-icon")
                +"▾"
            }
        }
    }
    if (!props.multiple && !searchInPopup) div {
        className = ClassName("combobox-selection")
        +"Selection: "
        Combobox.Value { placeholder = ReactNode("None") }
    }
    if (props.grouped) ComboGroupedStatus {
        this.prefix = prefix
        objects = props.objects
    } else ComboFlatStatus {
        this.prefix = prefix
        objects = props.objects
    }
    Combobox.Portal {
        Combobox.Backdrop { className = ClassName("combobox-backdrop") }
        Combobox.Positioner {
            className = ClassName("combobox-positioner")
            side = Side.bottom
            align = Align.start
            sideOffset = 8
            Combobox.Popup {
                id = ElementId("$prefix-popup")
                className { state -> ClassName("combobox-popup combobox-popup-open-${state.open}") }
                Combobox.Arrow { className = ClassName("combobox-arrow") }
                if (searchInPopup) Combobox.Input {
                    id = ElementId("$prefix-input")
                    className = ClassName("combobox-input combobox-popup-input")
                    ariaLabel = "Filter grouped cities"
                    placeholder = "Search destinations…"
                }
                Combobox.Empty {
                    id = ElementId("$prefix-empty")
                    className = ClassName("combobox-empty")
                    +"No destinations found. Try another spelling."
                }
                Combobox.List {
                    id = ElementId("$prefix-list")
                    className = ClassName("combobox-list")
                    when {
                        props.grid == true -> ComboGrid {
                            this.prefix = prefix
                            objects = props.objects
                        }

                        props.grouped -> children { raw: Any?, index: Int ->
                            // List and Collection callbacks receive source groups/cities, never projected IDs.
                            val group = raw.unsafeCast<ComboRegion>()
                            Fragment.create {
                                key = Key(group.label)
                                if (index > 0) Combobox.Separator { className = ClassName("combobox-separator") }
                                Combobox.Group {
                                    items = group.items
                                    Combobox.GroupLabel {
                                        className = ClassName("combobox-group-label")
                                        +group.label
                                    }
                                    Combobox.Collection {
                                        children { item: Any?, _: Int ->
                                            ComboOption.create {
                                                city = item.unsafeCast<ComboCity>()
                                                key = Key(city.code)
                                                this.prefix = prefix
                                                objects = props.objects
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        else -> children { raw: Any?, _: Int ->
                            ComboOption.create {
                                city = raw.unsafeCast<ComboCity>()
                                key = Key(city.code)
                                this.prefix = prefix
                                objects = props.objects
                            }
                        }
                    }
                }
                props.closeAction?.let { close ->
                    button {
                        id = ElementId("combobox-close")
                        type = ButtonType.button
                        className = ClassName("combobox-popup-action")
                        onMouseDown = { it.preventDefault() }
                        onClick = { close() }
                        +"Close with actions"
                    }
                }
            }
        }
    }
}

val ComboboxSample: Sample = Sample(
    id = "combobox",
    library = Libraries.BaseUi,
    title = "Combobox",
    kind = Kind.Check,
    covers = listOf(
        "All 26 parts, List, Collection and Value callback children, state helpers",
        "Root / MultipleRoot, createRoot / createMultipleRoot, plain and grouped City objects",
        "createItems projected String keys, grouped external filtering and useFilter matchers",
        "useFilteredItems source rows, chips, disabled items, grid keyboard navigation",
        "Controlled selection/input/open, uncontrolled defaults, equality, form serialization",
        "Typed value/input/open/highlight events, cancellation, actions.close / unmount",
    ),
    fileName = "ComboboxSample.kt",
    refs = listOf(SampleRef("Base UI Combobox", "https://base-ui.com/react/components/combobox")),
    notes = "Type to filter. Use ArrowDown/Up, Home/End, Enter and Escape. The grid also accepts Left/Right. " +
            "Hover to highlight. Sydney is disabled. Use Allow Rome to enable that destination. " +
            "Remove chips with × or keyboard Backspace. The grouped projected example filters source objects externally. " +
            "Hold closing popup demonstrates preventUnmountOnClose. Finish close calls unmount. Inspect form values " +
            "after selections or clears. Controlled object selection starts from a copy and compares by city code.",
    content = FC<Props> {
        var city by useState<ComboCity?>(ComboCity("oslo", "Oslo"))
        var codes by useState(comboInitialCodes)
        var defaultCity by useState<ComboCity?>(comboCities[5])
        var defaultCodes by useState<ReadonlyArray<String>>(arrayOf("berlin"))
        var query by useState("Oslo")
        var externalQuery by useState("")
        var singleOpen by useState(false)
        var blockRome by useState(true)
        var holdClosing by useState(false)
        var closingHeld by useState(false)
        var cancelled by useState(0)
        var valueEvent by useState("-")
        var inputEvent by useState("-")
        var openEvent by useState("-")
        var highlightEvent by useState("-")
        var eventCount by useState(0)
        var snapshot by useState("not-submitted")
        var domChecks by useState<List<Check>?>(null)
        val actions = useRef<ComboboxRootActions>()
        val formRef = useRef<HTMLFormElement>(null)
        val matcher = Combobox.useFilter(ComboboxFilterOptions(multiple = true, value = codes))
        val matchingRegions: ReadonlyArray<ComboRegion> = useMemo(externalQuery, matcher) {
            comboRegions.mapNotNull { region ->
                val matches = region.items.filter { matcher.contains(it, externalQuery) { item -> item.name } }.toTypedArray()
                if (matches.isEmpty()) null else ComboRegion(items = matches, label = region.label)
            }.toTypedArray()
        }
        val rootComponent: FC<ComboboxRootProps<*, *>> = Combobox.Root
        val commonElement = rootComponent.create()
        val typedCommonElement = rootComponent.create<ComboboxRootProps<ComboCity, String>> { disabled = true }

        fun accept(source: String, next: String, addsRome: Boolean, details: ComboboxRootChangeEventDetails): Boolean {
            valueEvent = "$source:$next/${details.reason}/${details.event.type}"
            eventCount += 1
            if (blockRome && addsRome) {
                details.cancel()
                cancelled += 1
            }
            return !details.isCanceled
        }

        useEffect(city, codes, defaultCity, defaultCodes, query, externalQuery, singleOpen, closingHeld, eventCount) {
            awaitAnimationFrame()
            val data = formRef.current?.let { FormData(it) }
            val input = document.getElementById(ElementId("combobox-single-input"))?.unsafeCast<HTMLInputElement>()
            val selected = city?.let { document.querySelector(".combobox-single-item-${it.code}") }
            val externalCodes = matchingRegions.flatMap { it.items.toList() }.joinToString(",") { it.code }
            domChecks = listOf(
                Check(
                    "Controlled object and projected values serialize to city codes",
                    data?.get("combobox-city")?.toString() == city?.code.orEmpty() &&
                            data.getAll("combobox-codes").map { it.toString() }.toSet() == codes.toSet()
                ),
                Check(
                    "Both factory values serialize defaults and subsequent selections",
                    data?.get("combobox-default-city")?.toString() == defaultCity?.code.orEmpty() &&
                            data.getAll("combobox-default-codes").map { it.toString() }.toSet() == defaultCodes.toSet()
                ),
                Check(
                    "Input and expanded state follow the controlled string and boolean",
                    input?.value == query && input.getAttribute("aria-expanded") == singleOpen.toString()
                ),
                Check(
                    "Copied object selection is matched by code when its item is visible",
                    !singleOpen || selected == null || selected.getAttribute("aria-selected") == "true"
                ),
                Check(
                    "Projected chips reflect the selected keys",
                    document.querySelectorAll(".combobox-projected-chip").length == codes.size
                ),
                // Base UI briefly appends a word joiner to trigger the initial live-region announcement.
                Check(
                    "Grouped useFilteredItems returns the externally filtered source rows",
                    document.getElementById(ElementId("combobox-projected-results"))?.textContent?.removeSuffix("\u2060") ==
                            "groups=${matchingRegions.size} source=$externalCodes"
                ),
                Check(
                    "The disabled destination remains disabled whenever the single popup is open",
                    !singleOpen || document.querySelector(".combobox-single-item-sydney")?.hasAttribute("data-disabled") != false
                ),
            )
        }

        Global {
            styles {
                ".combobox-sample" {
                    maxWidth = 850.px
                    color = Color("#182230")
                }
                ".combobox-controls" {
                    display = Display.flex
                    flexWrap = FlexWrap.wrap
                    gap = 20.px
                }
                ".combobox-card" {
                    width = 390.px
                    maxWidth = 100.pct
                    marginBottom = 12.px
                }
                ".combobox-label" {
                    display = Display.block
                    marginBottom = 8.px
                    fontWeight = FontWeight.bold
                }
                ".combobox-input-group" {
                    display = Display.flex
                    alignItems = AlignItems.center
                    gap = 4.px
                    minHeight = 46.px
                    padding = 6.px
                    border = Border(1.px, solid, Color("#98a2b3"))
                    borderRadius = 8.px
                    backgroundColor = NamedColor.white
                }
                ".combobox-input-group:focus-within" {
                    outline = Outline(2.px, solid, Color("#175cd3"))
                    outlineOffset = 2.px
                }
                ".combobox-input" {
                    boxSizing = BoxSizing.borderBox
                    width = 100.pct
                    minWidth = 70.px
                    minHeight = 32.px
                    padding = 4.px
                    border = none
                    outline = none
                    backgroundColor = Color("transparent")
                    color = Color("#182230")
                    fontSize = 14.px
                }
                ".combobox-trigger, .combobox-clear, .combobox-chip-remove" {
                    display = Display.flex
                    alignItems = AlignItems.center
                    justifyContent = JustifyContent.center
                    flexShrink = number(0.0)
                    width = 32.px
                    height = 32.px
                    border = none
                    borderRadius = 4.px
                    backgroundColor = Color("transparent")
                    color = Color("#475467")
                    cursor = Cursor.pointer
                }
                ".combobox-open-true .combobox-icon" { transform = rotate(180.deg) }
                ".combobox-picker" {
                    display = Display.flex
                    justifyContent = JustifyContent.spaceBetween
                    alignItems = AlignItems.center
                    flexGrow = number(1.0)
                    padding = 8.px
                    border = none
                    backgroundColor = NamedColor.white
                    color = Color("#182230")
                    cursor = Cursor.pointer
                }
                ".combobox-popup-input" { borderBottom = Border(1.px, solid, Color("#d0d5dd")) }
                ".combobox-popup-input:focus-visible" { outline = Outline(2.px, solid, Color("#175cd3")) }
                ".combobox-chips" {
                    display = Display.flex
                    flexGrow = number(1.0)
                    flexWrap = FlexWrap.wrap
                    gap = 4.px
                    minWidth = 0.px
                }
                ".combobox-chips .combobox-input" {
                    flexGrow = number(1.0)
                    flexBasis = 80.px
                    width = 80.px
                }
                ".combobox-chip" {
                    display = Display.flex
                    alignItems = AlignItems.center
                    paddingLeft = 8.px
                    borderRadius = 5.px
                    backgroundColor = Color("#eaf2ff")
                    color = Color("#1849a9")
                    fontSize = 13.px
                }
                ".combobox-chip-remove" {
                    width = 28.px
                    height = 28.px
                    color = Color("#1849a9")
                }
                ".combobox-selection" {
                    marginTop = 8.px
                    fontSize = 13.px
                    color = Color("#475467")
                }
                ".combobox-results .pg-status" {
                    marginTop = 6.px
                    fontSize = 11.px
                    overflowWrap = OverflowWrap.anywhere
                }
                ".combobox-backdrop" {
                    position = Position.fixed
                    inset = 0.px
                    zIndex = integer(1000)
                    pointerEvents = none
                }
                ".combobox-positioner" { zIndex = integer(1001) }
                ".combobox-popup" {
                    boxSizing = BoxSizing.borderBox
                    width = 390.px
                    maxWidth = 90.vw
                    padding = 6.px
                    border = Border(1.px, solid, Color("#d0d5dd"))
                    borderRadius = 9.px
                    color = Color("#182230")
                    backgroundColor = NamedColor.white
                    fontFamily = FontFamily.sansSerif
                    boxShadow = BoxShadow(0.px, 8.px, 24.px, Color("rgb(16 24 40 / 18%)"))
                }
                ".combobox-popup-open-false" {
                    opacity = number(0.45)
                    pointerEvents = none
                }
                ".combobox-list" {
                    maxHeight = 260.px
                    overflowY = auto
                    outline = none
                }
                ".combobox-item" {
                    display = Display.flex
                    alignItems = AlignItems.center
                    gap = 8.px
                    minHeight = 38.px
                    padding = 8.px
                    borderRadius = 4.px
                    cursor = Cursor.pointer
                    fontSize = 14.px
                }
                ".combobox-item[data-highlighted]" {
                    backgroundColor = Color("#dbeafe")
                    outline = Outline(1.px, solid, Color("#175cd3"))
                    outlineOffset = (-1).px
                }
                ".combobox-item[data-disabled]" {
                    color = Color("#98a2b3")
                    cursor = Cursor.notAllowed
                }
                ".combobox-indicator" {
                    width = 16.px
                    color = Color("#175cd3")
                }
                ".combobox-indicator.combobox-selected-false" { opacity = number(0.0) }
                ".combobox-group-label" {
                    padding = 8.px
                    fontSize = 12.px
                    fontWeight = FontWeight.bold
                    color = Color("#667085")
                }
                ".combobox-separator" {
                    height = 1.px
                    margin = 4.px
                    backgroundColor = Color("#eaecf0")
                }
                ".combobox-row" { display = Display.flex }
                ".combobox-row .combobox-item" {
                    flexGrow = number(1.0)
                    flexBasis = 0.px
                    minWidth = 0.px
                }
                ".combobox-empty:not(:empty)" {
                    padding = 12.px
                    color = Color("#667085")
                    fontSize = 14.px
                }
                ".combobox-arrow" {
                    width = 10.px
                    height = 10.px
                    transform = rotate(45.deg)
                    backgroundColor = NamedColor.white
                }
                ".combobox-arrow[data-side=bottom]" {
                    top = (-6).px
                    borderTop = Border(1.px, solid, Color("#d0d5dd"))
                    borderLeft = Border(1.px, solid, Color("#d0d5dd"))
                }
                ".combobox-arrow[data-side=top]" {
                    bottom = (-6).px
                    borderBottom = Border(1.px, solid, Color("#d0d5dd"))
                    borderRight = Border(1.px, solid, Color("#d0d5dd"))
                }
                ".combobox-actions" {
                    display = Display.flex
                    flexWrap = FlexWrap.wrap
                    gap = 8.px
                    marginBottom = 12.px
                }
                ".combobox-actions button" {
                    minHeight = 40.px
                    padding = 8.px
                }
                ".combobox-popup-action" {
                    width = 100.pct
                    minHeight = 36.px
                    marginTop = 6.px
                }
                ".combobox-sample button:focus-visible, .combobox-chip:focus-visible" {
                    outline = Outline(2.px, solid, Color("#175cd3"))
                    outlineOffset = 2.px
                }
                ".combobox-status" { overflowWrap = OverflowWrap.anywhere }
            }
        }

        CheckList {
            id = "combobox-api-checks"
            checks = listOf(
                Check(
                    "All 26 runtime parts are available", listOf<Any?>(
                        Combobox.Root, Combobox.Label, Combobox.Value, Combobox.Input, Combobox.InputGroup,
                        Combobox.Trigger, Combobox.List, Combobox.Status, Combobox.Portal, Combobox.Backdrop,
                        Combobox.Positioner, Combobox.Popup, Combobox.Arrow, Combobox.Icon, Combobox.Group,
                        Combobox.GroupLabel, Combobox.Item, Combobox.ItemIndicator, Combobox.Chips, Combobox.Chip,
                        Combobox.ChipRemove, Combobox.Row, Combobox.Collection, Combobox.Empty, Combobox.Clear,
                        Combobox.Separator,
                    ).all { it != null && (jsTypeOf(it) == "function" || jsTypeOf(it) == "object") }),
                Check(
                    "Public FC creates common-only props at both call sites",
                    commonElement.type == rootComponent && typedCommonElement.type == rootComponent
                ),
                Check(
                    "useFilter contains, startsWith and endsWith match source objects",
                    matcher.contains(comboCities[0], "SL") { it.name } &&
                            matcher.startsWith(comboCities[1], "ber") { it.name } &&
                            matcher.endsWith(comboCities[5], "OTO") { it.name }),
                Check(
                    "Disabled Sydney is never selected", city?.code != "sydney" && "sydney" !in codes &&
                            defaultCity?.code != "sydney" && "sydney" !in defaultCodes
                ),
            )
        }
        section {
            className = ClassName("combobox-sample")
            p { +"Search for one city, add stops to your trip, or explore the two-column grid." }
            form {
                id = ElementId("combobox-form")
                ref = formRef
                onSubmit = { event ->
                    event.preventDefault()
                    val data = FormData(event.currentTarget)
                    snapshot = listOf("combobox-city", "combobox-codes", "combobox-default-city", "combobox-default-codes")
                        .joinToString("; ") { name -> "$name=[${data.getAll(name).joinToString(",")}]" }
                }
                div {
                    className = ClassName("combobox-controls")
                    div {
                        className = ClassName("combobox-card")
                        Combobox.Root<ComboCity> {
                            name = "combobox-city"
                            items = comboCities
                            value = city
                            inputValue = query
                            open = singleOpen
                            actionsRef = actions
                            cityValues()
                            autoHighlight = true
                            autoComplete = "off"
                            limit = 10
                            onValueChange = { next, details ->
                                if (accept("single", next?.code ?: "null", next?.code == "rome", details)) city = next
                            }
                            onInputValueChange = { next: String, details ->
                                query = next
                                inputEvent = "single:$next/${details.reason}/itemPress=${details.isItemPress}"
                                eventCount += 1
                            }
                            onOpenChange = { next, details ->
                                singleOpen = next
                                openEvent = "single:$next/${details.reason}/${details.event.type}"
                                if (next) closingHeld = false
                                if (!next && holdClosing) {
                                    details.preventUnmountOnClose()
                                    closingHeld = true
                                }
                                eventCount += 1
                            }
                            onItemHighlighted = { next, details ->
                                highlightEvent = "single:${next?.code ?: "null"}/${details.reason}/index=${details.index}/${details.event.type}"
                            }
                            ComboParts {
                                prefix = "combobox-single"
                                labelText = "One city · controlled objects"
                                objects = true
                                multiple = false
                                grouped = false
                                closeAction = { actions.current?.close() }
                            }
                        }
                    }
                    div {
                        className = ClassName("combobox-card")
                        Combobox.MultipleRoot<ComboCity, String, _> {
                            name = "combobox-codes"
                            items = comboRegionsByCode
                            filteredItems = matchingRegions
                            filter = null
                            value = codes
                            inputValue = externalQuery
                            onInputValueChange = { next, details ->
                                externalQuery = next
                                inputEvent = "projected:$next/${details.reason}/itemPress=${details.isItemPress}"
                                eventCount += 1
                            }
                            onValueChange = { next, details ->
                                if (accept("projected", next.joinToString(",").ifEmpty { "[]" }, "rome" in next && "rome" !in codes, details)) codes = next
                            }
                            onItemHighlighted = { next, details ->
                                highlightEvent = "projected:${next ?: "null"}/${details.reason}/index=${details.index}/${details.event.type}"
                            }
                            ComboParts {
                                prefix = "combobox-projected"
                                labelText = "Trip stops · grouped IDs, external filter"
                                objects = false
                                multiple = true
                                grouped = true
                            }
                        }
                    }
                    div {
                        className = ClassName("combobox-card")
                        +Combobox.createRoot<ComboCity, ComboRegion> {
                            name = "combobox-default-city"
                            items = comboRegions
                            defaultValue = comboCities[5]
                            cityValues()
                            filter = { item, text, label -> matcher.contains(item, text, label ?: { it.name }) }
                            onValueChange = { next, details ->
                                if (accept("factory-single", next?.code ?: "null", next?.code == "rome", details)) defaultCity = next
                            }
                            ComboParts {
                                prefix = "combobox-factory-single"
                                labelText = "One city · grouped factory"
                                objects = true
                                multiple = false
                                grouped = true
                            }
                        }
                    }
                    div {
                        className = ClassName("combobox-card")
                        +Combobox.createMultipleRoot<ComboCity, String, _> {
                            name = "combobox-default-codes"
                            items = comboByCode
                            defaultValue = arrayOf("berlin")
                            grid = true
                            onValueChange = { next, details ->
                                if (accept("factory-multiple", next.joinToString(",").ifEmpty { "[]" }, "rome" in next && "rome" !in defaultCodes, details)) defaultCodes = next
                            }
                            onItemHighlighted = { next, details ->
                                highlightEvent = "grid:${next ?: "null"}/${details.reason}/index=${details.index}/${details.event.type}"
                            }
                            ComboParts {
                                prefix = "combobox-factory-multiple"
                                labelText = "More stops · projected grid factory"
                                objects = false
                                multiple = true
                                grouped = false
                                grid = true
                            }
                        }
                    }
                }
                div {
                    className = ClassName("combobox-actions")
                    button {
                        id = ElementId("combobox-block-rome")
                        type = ButtonType.button
                        onClick = { blockRome = !blockRome }
                        +if (blockRome) "Allow Rome" else "Block Rome"
                    }
                    button {
                        id = ElementId("combobox-hold-close")
                        type = ButtonType.button
                        ariaPressed = if (holdClosing) AriaPressed.`true` else AriaPressed.`false`
                        onClick = {
                            holdClosing = !holdClosing
                            if (!holdClosing && closingHeld) {
                                actions.current?.unmount()
                                closingHeld = false
                            }
                        }
                        +if (holdClosing) "Release closing popup" else "Hold closing popup"
                    }
                    button {
                        id = ElementId("combobox-finish-close")
                        type = ButtonType.button
                        disabled = !closingHeld
                        onClick = {
                            actions.current?.unmount()
                            closingHeld = false
                        }
                        +"Finish close"
                    }
                    button {
                        id = ElementId("combobox-submit")
                        type = ButtonType.submit
                        +"Inspect form values"
                    }
                }
            }
            StatusLine {
                id = "combobox-status"
                className = ClassName("combobox-status")
                ariaLive = AriaLive.polite
                fields = listOf(
                    "single" to (city?.code ?: "null"), "codes" to codes.joinToString(",").ifEmpty { "[]" },
                    "factorySingle" to (defaultCity?.code ?: "null"), "factoryCodes" to defaultCodes.joinToString(",").ifEmpty { "[]" },
                    "query" to query, "externalQuery" to externalQuery, "singleOpen" to singleOpen,
                    "blockRome" to blockRome, "cancelled" to cancelled, "holdClosing" to holdClosing, "closingHeld" to closingHeld,
                )
            }
            StatusLine {
                id = "combobox-events"
                className = ClassName("combobox-status")
                fields = listOf("value" to valueEvent, "input" to inputEvent, "open" to openEvent, "highlight" to highlightEvent)
            }
            StatusLine {
                id = "combobox-form-status"
                className = ClassName("combobox-status")
                fields = listOf("form" to snapshot)
            }
        }
        domChecks?.let { committed ->
            CheckList {
                id = "combobox-dom-checks"
                checks = committed
            }
        }
    },
)
