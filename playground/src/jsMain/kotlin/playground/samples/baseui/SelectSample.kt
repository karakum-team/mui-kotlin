package playground.samples.baseui

import baseui.*
import emotion.react.Global
import emotion.react.styles
import js.array.ReadonlyArray
import js.objects.ReadonlyRecord
import js.objects.recordOf
import js.objects.unsafeJso
import playground.shell.*
import playground.shell.Ref
import react.*
import react.dom.html.ReactHTML.button
import react.dom.html.ReactHTML.div
import react.dom.html.ReactHTML.form
import react.dom.html.ReactHTML.p
import react.dom.html.ReactHTML.section
import web.animations.awaitAnimationFrame
import web.aria.AriaLive
import web.aria.polite
import web.cssom.*
import web.cssom.Auto.Companion.auto
import web.cssom.LineStyle.Companion.solid
import web.cssom.None.Companion.none
import web.dom.ElementId
import web.dom.document
import web.form.FormData
import web.html.ButtonType
import web.html.HTMLFormElement
import web.html.button
import web.html.submit

private data class SelectCity(val code: String, val name: String)

private val selectCities = listOf(
    SelectCity("oslo", "Oslo"), SelectCity("berlin", "Berlin"), SelectCity("rome", "Rome"),
    SelectCity("lisbon", "Lisbon"), SelectCity("london", "London"), SelectCity("kyoto", "Kyoto"),
    SelectCity("seoul", "Seoul"), SelectCity("sydney", "Sydney"),
    SelectCity("vancouver", "Vancouver"), SelectCity("wellington", "Wellington"),
)
private val selectCityLabels: ReadonlyRecord<String, ReactNode> = recordOf(
    *selectCities.map { it.code to ReactNode(it.name) }.toTypedArray(),
)
private val selectDefaultCities: ReadonlyArray<String> = arrayOf("oslo", "kyoto")

private fun SelectRootCommonProps<SelectCity>.cityValues() {
    itemToStringLabel = { it.name }
    itemToStringValue = { it.code }
    isItemEqualToValue = { item, selected -> item.code == selected.code }
}

private external interface SelectPartsProps : Props {
    var prefix: String
    var labelText: String
    var objectValues: Boolean
    var multiple: Boolean
    var formatValues: Boolean?
}

// Every root uses the same composition; only the Root receiver chooses the value type and mode.
private val SelectParts = FC<SelectPartsProps> { props ->
    val prefix = props.prefix
    Select.Label {
        className = ClassName("select-label")
        +props.labelText
    }
    Select.Trigger {
        id = ElementId("$prefix-trigger")
        className { state -> ClassName("select-trigger select-trigger-open-${state.open}") }
        style { state -> unsafeJso<CSSProperties> { opacity = number(if (state.disabled) 0.6 else 1.0) } }
        render { triggerProps, state ->
            button.create {
                +triggerProps
                title = "open=${state.open}, placeholder=${state.placeholder}"
            }
        }
        Select.Value {
            id = ElementId("$prefix-value")
            placeholder = ReactNode("Choose a city…")
            className { state -> ClassName("select-value select-placeholder-${state.placeholder}") }
            if (props.formatValues == true) {
                children { raw: Any? ->
                    // This root passes a String array to the upstream `any` formatter.
                    val codes = raw?.unsafeCast<ReadonlyArray<String>>() ?: emptyArray()
                    ReactNode(if (codes.isEmpty()) "No cities" else codes.joinToString(" + ") { code ->
                        selectCities.first { it.code == code }.name
                    })
                }
            }
        }
        Select.Icon {
            className { state -> ClassName("select-icon select-icon-open-${state.open}") }
            +"▾"
        }
    }
    Select.Portal {
        Select.Backdrop {
            id = ElementId("$prefix-backdrop")
            className { state -> ClassName("select-backdrop select-backdrop-open-${state.open}") }
        }
        Select.Positioner {
            id = ElementId("$prefix-positioner")
            className { state -> ClassName("select-positioner select-side-${state.side}") }
            side = Side.bottom
            align = Align.start
            sideOffset = 8
            alignItemWithTrigger = false
            Select.Popup {
                id = ElementId("$prefix-popup")
                className { state -> ClassName("select-popup select-popup-open-${state.open}") }
                Select.Arrow { className = ClassName("select-arrow") }
                Select.ScrollUpArrow {
                    id = ElementId("$prefix-scroll-up")
                    keepMounted = true
                    className = ClassName("select-scroll select-scroll-up")
                    +"▲"
                }
                Select.List {
                    id = ElementId("$prefix-list")
                    className = ClassName("select-list")
                    if (!props.multiple) {
                        Select.Item {
                            value = null
                            className = ClassName("select-item $prefix-empty")
                            Select.ItemText { +"No city" }
                        }
                    }
                    for ((groupIndex, cities) in selectCities.chunked(5).withIndex()) {
                        if (groupIndex > 0) Select.Separator { className = ClassName("select-separator") }
                        Select.Group {
                            key = Key(groupIndex.toString())
                            Select.GroupLabel {
                                className = ClassName("select-group-label")
                                +if (groupIndex == 0) "Europe" else "Further away"
                            }
                            for (city in cities) {
                                Select.Item {
                                    key = Key(city.code)
                                    value = if (props.objectValues) city else city.code
                                    label = city.name
                                    disabled = city.code == "sydney"
                                    className { state ->
                                        ClassName("select-item $prefix-item-${city.code} select-selected-${state.selected}")
                                    }
                                    Select.ItemIndicator {
                                        keepMounted = true
                                        className { state ->
                                            ClassName("select-indicator select-indicator-selected-${state.selected}")
                                        }
                                        +"✓"
                                    }
                                    Select.ItemText { +if (city.code == "sydney") "Sydney (unavailable)" else city.name }
                                }
                            }
                        }
                    }
                }
                Select.ScrollDownArrow {
                    id = ElementId("$prefix-scroll-down")
                    keepMounted = true
                    className = ClassName("select-scroll select-scroll-down")
                    +"▼"
                }
            }
        }
    }
}

val SelectSample: Sample = Sample(
    id = "select",
    library = Libraries.BaseUi,
    title = "Select",
    kind = Kind.Check,
    covers = listOf(
        "All 19 Select parts, grouped options, scrolling, disabled option and state helpers",
        "Root<City> / MultipleRoot<City>, nullable single and ReadonlyArray<City> callbacks",
        "createRoot<String> / createMultipleRoot<String>, defaultValue and form serialization",
        "SelectRootCommonProps, object equality, itemToStringLabel / itemToStringValue",
        "SelectRootChangeEventDetails.cancel and SelectRootOpenChangeEventDetails",
        "Public Root FC / common-props .create, items record helper and Value.children callback",
    ),
    fileName = "SelectSample.kt",
    refs = listOf(Ref("Base UI Select", "https://base-ui.com/react/components/select")),
    notes = "The controlled City values start as copies of the option objects; equality compares city codes. " +
            "Rome is blocked through the typed value event's cancel() until unlocked. Clear uses null for one city " +
            "and an empty array for several. The factory examples are uncontrolled and start from defaultValue. " +
            "Use Tab, Space/Enter, arrows, Home/End, typeahead and Escape; Sydney is disabled. Hover the popup's " +
            "scroll arrows to reach later cities. Inspect form values before and after selection or clearing.",
    content = FC<Props> {
        var city by useState<SelectCity?>(SelectCity("oslo", "Oslo"))
        var cities by useState<ReadonlyArray<SelectCity>>(arrayOf(SelectCity("kyoto", "Kyoto")))
        var defaultCity by useState<String?>("kyoto")
        var defaultCities by useState(selectDefaultCities)
        var singleOpen by useState(false)
        var blockRome by useState(true)
        var cancelled by useState(0)
        var valueEvent by useState("-")
        var openEvent by useState("-")
        var openChanges by useState(0)
        var snapshot by useState("not-submitted")
        var domChecks by useState<List<Check>?>(null)
        val formRef = useRef<HTMLFormElement>(null)

        val rootComponent: FC<SelectRootProps<*>> = Select.Root
        val commonElement = rootComponent.create()
        val typedCommonElement = rootComponent.create<SelectRootProps<String>> { disabled = true }

        fun acceptChange(source: String, codes: String, addsRome: Boolean, details: SelectRootChangeEventDetails): Boolean {
            valueEvent = "$source:$codes/${details.reason}/${details.event.type}"
            if (blockRome && addsRome) {
                details.cancel()
                cancelled += 1
            }
            return !details.isCanceled
        }

        fun recordOpen(source: String, next: Boolean, details: SelectRootOpenChangeEventDetails) {
            openEvent = "$source:$next/${details.reason}/${details.event.type}"
            openChanges += 1
        }

        useEffect(city, cities, defaultCity, defaultCities, singleOpen, openChanges, cancelled) {
            // The root's event can precede the trigger update and the portal's own React commit.
            awaitAnimationFrame()
            val data = formRef.current?.let { FormData(it) }
            val singleTrigger = document.getElementById(ElementId("select-single-trigger"))
            val selectedOption = city?.let { document.querySelector(".select-single-item-${it.code}") }
            domChecks = listOf(
                Check(
                    "Single form value serializes the City code or the cleared empty string",
                    data?.get("select-city")?.toString() == city?.code.orEmpty()
                ),
                Check(
                    "Multiple form entries serialize exactly the selected City codes",
                    data?.getAll("select-cities")?.map { it.toString() }?.toSet() == cities.map { it.code }.toSet()
                ),
                Check(
                    "Uncontrolled form values follow defaultValue and subsequent callbacks",
                    data?.get("select-default-city")?.toString() == defaultCity.orEmpty() &&
                            data.getAll("select-default-cities").map { it.toString() }.toSet() == defaultCities.toSet()
                ),
                Check(
                    "Single trigger reflects controlled open state and formatted object label",
                    singleTrigger?.getAttribute("aria-expanded") == singleOpen.toString() &&
                            document.getElementById(ElementId("select-single-value"))?.textContent == (city?.name ?: "Choose a city…")
                ),
                Check(
                    "Opening the single popup matches copied City values by code",
                    !singleOpen || city == null || selectedOption?.getAttribute("aria-selected") == "true"
                ),
                Check(
                    "An open list keeps Sydney disabled and renders grouped, scrollable content",
                    !singleOpen || (document.querySelector(".select-single-item-sydney[data-disabled]") != null &&
                            document.getElementById(ElementId("select-single-list"))?.querySelectorAll("[role=group]")?.length == 2 &&
                            document.getElementById(ElementId("select-single-scroll-down")) != null)
                ),
            )
        }

        Global {
            styles {
                ".select-sample" {
                    maxWidth = 720.px
                    color = Color("#182230")
                }
                ".select-controls" {
                    display = Display.flex
                    flexWrap = FlexWrap.wrap
                    gap = 16.px
                }
                ".select-card" {
                    width = 300.px
                    marginBottom = 12.px
                }
                ".select-label" {
                    display = Display.block
                    marginBottom = 6.px
                    fontWeight = FontWeight.bold
                }
                ".select-trigger" {
                    display = Display.flex
                    alignItems = AlignItems.center
                    justifyContent = JustifyContent.spaceBetween
                    gap = 12.px
                    width = 100.pct
                    minHeight = 42.px
                    padding = 10.px
                    border = Border(1.px, solid, Color("#98a2b3"))
                    borderRadius = 6.px
                    color = Color("#182230")
                    backgroundColor = NamedColor.white
                    cursor = Cursor.pointer
                }
                ".select-placeholder-true" { color = Color("#667085") }
                ".select-icon-open-true" { transform = rotate(180.deg) }
                ".select-backdrop" {
                    position = Position.fixed
                    inset = 0.px
                    zIndex = integer(1000)
                    backgroundColor = Color("rgb(15 23 42 / 10%)")
                }
                ".select-positioner" { zIndex = integer(1001) }
                ".select-popup" {
                    position = Position.relative
                    boxSizing = BoxSizing.borderBox
                    width = 300.px
                    fontFamily = FontFamily.sansSerif
                    paddingTop = 22.px
                    paddingBottom = 22.px
                    border = Border(1.px, solid, Color("#d0d5dd"))
                    borderRadius = 8.px
                    color = Color("#182230")
                    backgroundColor = NamedColor.white
                    boxShadow = BoxShadow(0.px, 8.px, 24.px, Color("rgb(16 24 40 / 18%)"))
                }
                ".select-list" {
                    maxHeight = 224.px
                    overflowY = auto
                    padding = 4.px
                }
                ".select-item" {
                    display = Display.flex
                    alignItems = AlignItems.center
                    gap = 8.px
                    minHeight = 38.px
                    paddingLeft = 8.px
                    paddingRight = 8.px
                    borderRadius = 4.px
                    cursor = Cursor.pointer
                }
                ".select-item[data-highlighted]" {
                    backgroundColor = Color("#dbeafe")
                    outline = Outline(1.px, solid, Color("#175cd3"))
                }
                ".select-item[data-disabled]" {
                    color = Color("#98a2b3")
                    cursor = Cursor.notAllowed
                }
                ".select-indicator" {
                    width = 16.px
                    color = Color("#175cd3")
                }
                ".select-indicator-selected-false" { opacity = number(0.0) }
                ".select-group-label" {
                    padding = 8.px
                    fontSize = 12.px
                    fontWeight = FontWeight.bold
                    color = Color("#667085")
                }
                ".select-separator" {
                    height = 1.px
                    margin = 4.px
                    backgroundColor = Color("#eaecf0")
                }
                ".select-scroll" {
                    left = 0.px
                    right = 0.px
                    height = 22.px
                    textAlign = TextAlign.center
                    color = Color("#175cd3")
                    backgroundColor = NamedColor.white
                }
                ".select-scroll-up" {
                    top = 0.px
                    borderRadius = 8.px
                }
                ".select-scroll-down" {
                    bottom = 0.px
                    borderRadius = 8.px
                }
                ".select-scroll:not([data-visible])" {
                    opacity = number(0.0)
                    pointerEvents = none
                }
                ".select-arrow" {
                    width = 10.px
                    height = 10.px
                    transform = rotate(45.deg)
                    backgroundColor = NamedColor.white
                }
                ".select-arrow[data-side=bottom]" {
                    top = (-5).px
                    borderTop = Border(1.px, solid, Color("#d0d5dd"))
                    borderLeft = Border(1.px, solid, Color("#d0d5dd"))
                }
                ".select-arrow[data-side=top]" {
                    bottom = (-5).px
                    borderBottom = Border(1.px, solid, Color("#d0d5dd"))
                    borderRight = Border(1.px, solid, Color("#d0d5dd"))
                }
                ".select-sample button:focus-visible" {
                    outline = Outline(3.px, solid, Color("#175cd3"))
                    outlineOffset = 2.px
                }
                ".select-actions" {
                    display = Display.flex
                    flexWrap = FlexWrap.wrap
                    gap = 8.px
                    marginBottom = 12.px
                }
                ".select-actions button" {
                    minHeight = 40.px
                    padding = 8.px
                }
                ".select-status" { overflowWrap = OverflowWrap.anywhere }
            }
        }

        CheckList {
            id = "select-api-checks"
            checks = listOf(
                Check(
                    "All 19 public Select runtime parts are available", listOf<Any?>(
                        Select.Root, Select.Label, Select.Trigger, Select.Value, Select.Icon, Select.Portal,
                        Select.Backdrop, Select.Positioner, Select.Popup, Select.List, Select.Item,
                        Select.ItemIndicator, Select.ItemText, Select.Arrow, Select.ScrollDownArrow,
                        Select.ScrollUpArrow, Select.Group, Select.GroupLabel, Select.Separator,
                    ).all { it != null && (jsTypeOf(it) == "function" || jsTypeOf(it) == "object") }),
                Check(
                    "Public FC supports both common-props create call sites",
                    commonElement.type == rootComponent && typedCommonElement.type == rootComponent
                ),
                Check("Disabled Sydney is never selected", city?.code != "sydney" && cities.none { it.code == "sydney" } &&
                        defaultCity != "sydney" && "sydney" !in defaultCities),
            )
        }
        section {
            className = ClassName("select-sample")
            p { +"Select destinations with the mouse or keyboard. Use Allow Rome to enable that destination. Sydney is unavailable." }
            form {
                ref = formRef
                id = ElementId("select-form")
                onSubmit = { event ->
                    event.preventDefault()
                    val data = FormData(event.currentTarget)
                    snapshot = listOf("select-city", "select-cities", "select-default-city", "select-default-cities")
                        .joinToString("; ") { name -> "$name=[${data.getAll(name).joinToString(",")}]" }
                }
                div {
                    className = ClassName("select-controls")
                    div {
                        className = ClassName("select-card")
                        Select.Root<SelectCity> {
                            name = "select-city"
                            value = city
                            open = singleOpen
                            cityValues()
                            onValueChange = { next, details: SelectRootChangeEventDetails ->
                                val code = next?.code
                                if (acceptChange("single", code ?: "null", code == "rome", details)) city = next
                            }
                            onOpenChange = { next, details: SelectRootOpenChangeEventDetails ->
                                singleOpen = next
                                recordOpen("single", next, details)
                            }
                            SelectParts {
                                prefix = "select-single"
                                labelText = "One city · controlled objects"
                                objectValues = true
                                multiple = false
                            }
                        }
                    }
                    div {
                        className = ClassName("select-card")
                        Select.MultipleRoot<SelectCity> {
                            name = "select-cities"
                            value = cities
                            cityValues()
                            onValueChange = { next: ReadonlyArray<SelectCity>, details: SelectRootChangeEventDetails ->
                                val addsRome = next.any { it.code == "rome" } && cities.none { it.code == "rome" }
                                val codes = next.joinToString(",") { it.code }.ifEmpty { "[]" }
                                if (acceptChange("multiple", codes, addsRome, details)) cities = next
                            }
                            onOpenChange = { next, details -> recordOpen("multiple", next, details) }
                            SelectParts {
                                prefix = "select-multiple"
                                labelText = "Several cities · controlled objects"
                                objectValues = true
                                multiple = true
                            }
                        }
                    }
                    div {
                        className = ClassName("select-card")
                        +Select.createRoot<String> {
                            name = "select-default-city"
                            defaultValue = "kyoto"
                            items(selectCityLabels)
                            onValueChange = { next: String?, details: SelectRootChangeEventDetails ->
                                if (acceptChange("default-single", next ?: "null", next == "rome", details)) {
                                    defaultCity = next
                                }
                            }
                            onOpenChange = { next, details -> recordOpen("default-single", next, details) }
                            SelectParts {
                                prefix = "select-default-single"
                                labelText = "One city · uncontrolled factory"
                                objectValues = false
                                multiple = false
                            }
                        }
                    }
                    div {
                        className = ClassName("select-card")
                        +Select.createMultipleRoot<String> {
                            name = "select-default-cities"
                            defaultValue = selectDefaultCities
                            onValueChange = { next: ReadonlyArray<String>, details: SelectRootChangeEventDetails ->
                                val addsRome = "rome" in next && "rome" !in defaultCities
                                val codes = next.joinToString(",").ifEmpty { "[]" }
                                if (acceptChange("default-multiple", codes, addsRome, details)) defaultCities = next
                            }
                            onOpenChange = { next, details -> recordOpen("default-multiple", next, details) }
                            SelectParts {
                                prefix = "select-default-multiple"
                                labelText = "Several cities · uncontrolled factory"
                                objectValues = false
                                multiple = true
                                formatValues = true
                            }
                        }
                    }
                }
                div {
                    className = ClassName("select-actions")
                    button {
                        id = ElementId("select-clear")
                        type = ButtonType.button
                        onClick = {
                            city = null
                            cities = emptyArray()
                        }
                        +"Clear controlled values"
                    }
                    button {
                        id = ElementId("select-block-rome")
                        type = ButtonType.button
                        onClick = { blockRome = !blockRome }
                        +if (blockRome) "Allow Rome" else "Block Rome"
                    }
                    button {
                        id = ElementId("select-submit")
                        type = ButtonType.submit
                        +"Inspect form values"
                    }
                }
            }
            StatusLine {
                id = "select-status"
                className = ClassName("select-status")
                ariaLive = AriaLive.polite
                fields = listOf(
                    "single" to (city?.code ?: "null"), "multiple" to cities.joinToString(",") { it.code }.ifEmpty { "[]" },
                    "defaultSingle" to (defaultCity ?: "null"), "defaultMultiple" to defaultCities.joinToString(",").ifEmpty { "[]" },
                    "singleOpen" to singleOpen, "blockRome" to blockRome, "cancelled" to cancelled,
                    "valueEvent" to valueEvent, "openEvent" to openEvent,
                )
            }
            StatusLine {
                id = "select-form-status"
                className = ClassName("select-status")
                fields = listOf("form" to snapshot)
            }
        }
        domChecks?.let { committedChecks ->
            CheckList {
                id = "select-dom-checks"
                checks = committedChecks
            }
        }
    },
)
