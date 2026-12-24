package playground.samples.baseui

import baseui.*
import emotion.react.Global
import emotion.react.styles
import js.intl.Sensitivity
import js.intl.accent
import js.intl.base
import js.objects.unsafeJso
import playground.shell.*
import playground.shell.Ref
import react.*
import react.dom.html.ReactHTML.button
import react.dom.html.ReactHTML.div
import react.dom.html.ReactHTML.hr
import react.dom.html.ReactHTML.input
import react.dom.html.ReactHTML.label
import react.dom.html.ReactHTML.span
import web.cssom.*
import web.cssom.LineStyle.Companion.solid
import web.dom.ElementId
import web.dom.document
import web.html.*

private data class MenuTrack(val triggerId: String, val title: String)
private data class MenuSong(val title: String)

private fun MenuPositionerState.placementClasses() =
    "bui-positioner--${side} bui-positioner--${align}"

private val menuSongs = listOf(MenuSong("Café"), MenuSong("Morning Café"))

private val menuTracks = listOf(
    MenuTrack("menu-track-dawn", "Dawn"),
    MenuTrack("menu-track-dusk", "Dusk"),
)

// Both arms of each value-or-callback prop appear at least once: the callback arm resolves to the extension
// function, the value arm to the inherited `Any?` property, and the sample would not compile if either broke.
//
// Class names are literal and `bui-`-prefixed so they can be asserted against in the DOM.
val MenuSample: Sample = Sample(
    id = "menu",
    library = Libraries.BaseUi,
    title = "Menu",
    kind = Kind.Check,
    covers = listOf(
        "Menu.Root/Trigger/Portal/Backdrop/Positioner/Popup/Arrow/Viewport/Item/CheckboxItem/" +
            "CheckboxItemIndicator/RadioGroup/RadioItem/RadioItemIndicator/Group/GroupLabel/LinkItem/" +
            "SubmenuRoot/SubmenuTrigger/Separator/FilterProvider/Input/List/Clear/Empty (25 parts)",
        "className/style/render state helpers",
        "value-or-callback props",
        "inferred div onClick events on Item/CheckboxItem/RadioItem/SubmenuTrigger",
        "preventBaseUIHandler/baseUIHandlerPrevented",
        "MenuRootProps and MenuSubmenuRootProps onItemHighlighted",
        "Menu.Positioner side/align overrides, root and submenu defaults, offsets and collisionPadding",
        "Menu.useFilter / MenuFilter / MenuFilterOptions, typed matching and provider substring/prefix modes",
        "Menu.Handle / createHandle / open / close / isOpen, detached triggers and typed payload children",
    ),
    fileName = "MenuSample.kt",
    refs = listOf(
        Ref("docs/plans/base-ui.md", "https://github.com/karakum-team/mui-kotlin/blob/main/docs/plans/base-ui.md"),
        Ref(
            "What only the sample can catch",
            "https://github.com/karakum-team/mui-kotlin/blob/main/docs/plans/base-ui.md#what-only-the-sample-can-catch",
        ),
        Ref("b8bce901", "https://github.com/karakum-team/mui-kotlin/commit/b8bce901"),
    ),
    notes = "All 25 Menu components run here, including the state-based `className`, `style` and `render` helpers. " +
            "Open Song with and without the offset and compare its left edge with the popup. " +
            "With room, Share opens at the inline end of its trigger and the track menu centers below its trigger. " +
            "Search for cafe to compare substring and prefix matching, including accented labels. " +
            "Shift-click Shuffle to prevent the toggle, then click normally to toggle it. " +
            "Switch between Dawn, Dusk and Playlist to see the active payload change or clear. " +
            "Open Dusk by ID, then queue it to close the shared menu through its handle.",
    content = FC<Props> {
        val submenuGap: OffsetFunction = { data -> (data.anchor.width / 4.0).coerceAtMost(4.0) }
        var shuffle by useState(true)
        var sortBy by useState("date")
        var lastAction by useState("-")
        var lastReason by useState("-")
        var clickTarget by useState("-")
        val menuActions = useRef<MenuRootActions>()
        val submenuActions = useRef<MenuRootActions>()
        var rootHighlight by useState("-")
        var submenuHighlight by useState("-")
        var shuffleClickPrevented by useState(false)
        var useAlignOffset by useState(true)
        var prefixFilter by useState(false)
        var filterReason by useState("-")
        var filterQuery by useState("")
        val menuAlignOffset = if (useAlignOffset) -4 else 0
        val matcher: MenuFilter = Menu.useFilter(
            MenuFilterOptions(locale = "en", sensitivity = Sensitivity.base, ignorePunctuation = true),
        )
        val defaultMatcher = Menu.useFilter()
        val swedishMatcher = Menu.useFilter(MenuFilterOptions(locale = "sv", sensitivity = Sensitivity.base))
        val accentMatcher = Menu.useFilter(MenuFilterOptions(locale = "en", sensitivity = Sensitivity.accent))
        val song = menuSongs.first()
        val (trackMenu) = useState { Menu.createHandle<MenuTrack>() }
        val (handleChecks) = useState {
            val direct: MenuHandle<MenuTrack> = Menu.Handle()
            listOf(
                Check("Menu.Handle and Menu.createHandle produce distinct handles", direct !== trackMenu),
                Check("Both handles start closed", !direct.isOpen && !trackMenu.isOpen),
            )
        }
        var trackReason by useState("none")
        var queued by useState("none")

        fun recordClick(action: String, target: HTMLDivElement) {
            lastAction = action
            clickTarget = target.tagName
        }

        Global {
            styles {
                ".bui-trigger" {
                    padding = 8.px
                    border = Border(1.px, solid, Color("#111111"))
                    backgroundColor = NamedColor.white
                    cursor = Cursor.pointer
                }
                ".bui-trigger--open" { backgroundColor = Color("#e6e6e6") }
                "#menu-track-controls" {
                    display = Display.flex
                    flexWrap = FlexWrap.wrap
                    gap = 8.px
                }

                ".bui-backdrop" {
                    position = Position.fixed
                    top = 0.px
                    left = 0.px
                    width = 100.pct
                    height = 100.pct
                    backgroundColor = rgb(0, 0, 0, 0.06)
                }

                ".bui-positioner" { zIndex = integer(1000) }
                "#menu-song-positioner > .bui-popup" {
                    // Override the viewport's inline absolute positioning on flip.
                    // Filtering resizes the list without updating the measured CSS variables.
                    position = important(Position.relative)
                }

                ".bui-popup" {
                    padding = 4.px
                    backgroundColor = NamedColor.white
                    color = Color("#111111")
                    border = Border(1.px, solid, Color("#111111"))
                    borderRadius = 8.px
                    boxShadow = BoxShadow(0.px, 6.px, 18.px, rgb(0, 0, 0, 0.18))
                }

                ".bui-arrow" {
                    width = 8.px
                    height = 8.px
                    backgroundColor = NamedColor.white
                    border = Border(1.px, solid, Color("#111111"))
                }

                ".bui-item" {
                    display = Display.block
                    padding = 8.px
                    borderRadius = 4.px
                    cursor = Cursor.default
                }
                ".bui-item--highlighted" {
                    backgroundColor = Color("#111111")
                    color = NamedColor.white
                }
                ".bui-item--checked" { color = Color("#0a7d00") }
                ".bui-item--submenu-open" { backgroundColor = Color("#e6e6e6") }
                ".bui-item--disabled" { color = Color("#999999") }

                ".bui-label" {
                    padding = 8.px
                    fontSize = 12.px
                    color = Color("#666666")
                }

                // Transparent rather than absent: the indicator that is kept mounted while unchecked has to
                // be hidden by the consumer's CSS, Base UI does not mark it.
                ".bui-indicator" {
                    display = Display.inlineBlock
                    width = 14.px
                    color = Color.transparent
                }
                ".bui-indicator--on" { color = Color("#0a7d00") }
            }
        }

        StatusLine {
            id = "menu-status"
            fields = listOf(
                "shuffle" to shuffle,
                "sortBy" to sortBy,
                "action" to lastAction,
                "reason" to lastReason,
                "clickTarget" to clickTarget,
                "actions" to "${menuActions.current != null}/${submenuActions.current != null}",
                "rootHighlight" to rootHighlight,
                "submenuHighlight" to submenuHighlight,
                "shuffleClickPrevented" to shuffleClickPrevented,
                "alignOffset" to menuAlignOffset,
            )
            className = ClassName("bui-status")
        }

        CheckList {
            id = "menu-filter-checks"
            checks = listOf(
                Check(
                    "Filter changes use public event reasons",
                    filterReason == "-" || filterReason in setOf(
                        MenuFilterProviderChangeEventReason.inputChange.toString(),
                        MenuFilterProviderChangeEventReason.inputClear.toString(),
                        MenuFilterProviderChangeEventReason.clearPress.toString(),
                        MenuFilterProviderChangeEventReason.popupClose.toString(),
                    ),
                ),
                Check("Menu.useFilter accepts omitted options", defaultMatcher.contains("Playlist", "list")),
                Check("Typed objects use a string converter", matcher.contains(song, "afe", MenuSong::title)),
                Check("contains matches inside labels", matcher.contains("Morning Café", "cafe")),
                Check(
                    "startsWith matches only prefixes",
                    matcher.startsWith(song, "cafe") { it.title } && !matcher.startsWith("Morning Café", "cafe"),
                ),
                Check("endsWith infers an independent item type", matcher.endsWith(42, "2") { it.toString() }),
                Check(
                    "Empty queries match",
                    matcher.contains(song, "", MenuSong::title) &&
                            matcher.startsWith("Song", "") && matcher.endsWith(42, "") { it.toString() },
                ),
                Check("Matchers preserve query whitespace", !matcher.contains(song, " cafe ", MenuSong::title)),
                Check(
                    "Locale selects English and Swedish collation",
                    matcher.startsWith("Åland", "a") && !swedishMatcher.startsWith("Åland", "a"),
                ),
                Check("Accent sensitivity is configurable", !accentMatcher.startsWith(song, "cafe", MenuSong::title)),
            )
        }

        StatusLine {
            id = "menu-filter-status"
            fields = listOf(
                "mode" to if (prefixFilter) "prefix" else "substring",
                "query" to filterQuery,
                "reason" to filterReason,
                "locale" to "en",
            )
        }

        div {
            label {
                input {
                    id = ElementId("menu-align-offset")
                    type = InputType.checkbox
                    checked = useAlignOffset
                    onChange = { useAlignOffset = it.currentTarget.checked }
                }
                +"Shift the menu 4 px left (alignOffset = -4)"
            }
        }

        div {
            label {
                input {
                    id = ElementId("menu-filter-prefix")
                    type = InputType.checkbox
                    checked = prefixFilter
                    onChange = { prefixFilter = it.currentTarget.checked }
                }
                +"Match only the start of labels"
            }
        }

        Menu.FilterProvider {
            locale = "en"
            value = filterQuery
            onValueChange = { value, details ->
                filterQuery = value
                filterReason = details.reason
            }
            // Omit filter for the provider's default substring search.
            if (prefixFilter) filter = matcher::startsWith
            Menu.Root {
                actionsRef = menuActions
                // Same as the default, and the only place in the repo where a generated seskar union is assigned
            // to a prop that gap 5 widened to `Any?` — proving those unions are still usable.
            orientation = MenuRootOrientation.vertical

            // Not modal, so the rest of the page stays inspectable while the menu is open.
            modal = false
            loopFocus = true
            highlightItemOnHover = true
            onItemHighlighted = { item, details ->
                rootHighlight = "${item?.tagName ?: "none"}/${details.label ?: "none"}/${details.reason}"
            }
            onOpenChange = { open, eventDetails ->
                lastReason = (if (open) "open:" else "close:") + eventDetails.reason
            }

            Menu.Trigger {
                className { state ->
                    if (state.open) ClassName("bui-trigger bui-trigger--open")
                    else ClassName("bui-trigger")
                }
                +"Song"
            }

            Menu.Portal {
                // Kept mounted so the closed-state class and style are observable in the DOM too, which is
                // what makes "the callback re-runs per state" provable rather than assumed. The default
                // unmounts the whole subtree while the menu is closed.
                keepMounted = true

                // 1.8 declares container directly on MenuPortalProps, no FloatingPortalProps stub needed.
                container = document.body

                // Callback arm on the Portal, now inherited through BaseUiDivProps.
                className { ClassName("bui-portal") }

                Menu.Backdrop {
                    className { state ->
                        if (state.open) ClassName("bui-backdrop bui-backdrop--open")
                        else ClassName("bui-backdrop")
                    }
                }

                Menu.Positioner {
                    id = ElementId("menu-song-positioner")
                    // Request an explicit placement for the offset comparison.
                    side = Side.bottom
                    align = Align.start
                    sideOffset = 8
                    alignOffset = menuAlignOffset
                    collisionPadding = 12
                    arrowPadding = 6
                    sticky = true

                    // The same two values read back off the state, which is how the positioner reports
                    // where it actually landed — flip `side` above and the class name follows.
                    className { state ->
                        ClassName("bui-positioner ${state.placementClasses()}")
                    }

                    Menu.Popup {
                        className { state ->
                            if (state.open) ClassName("bui-popup bui-popup--open")
                            else ClassName("bui-popup bui-popup--closed")
                        }
                        style { state ->
                            unsafeJso<CSSProperties> {
                                minWidth = if (state.open) 16.rem else 8.rem
                            }
                        }

                        Menu.Arrow {
                            className { state -> ClassName("bui-arrow bui-arrow--${state.side}") }
                        }

                        // The viewport wraps the popup's content — it is the transition container, not a
                        // sibling of the items. Mounting it also switches the positioner to its
                        // `adaptiveOrigin` middleware, so it is not a neutral addition.
                        Menu.Viewport {
                            render { props, state ->
                                div.create {
                                    +props
                                    title = "direction=${state.activationDirection ?: "unset"} instant=${state.instant ?: "unset"}"
                                }
                            }
                            className { state ->
                                if (state.transitioning) ClassName("bui-viewport bui-viewport--transitioning")
                                else ClassName("bui-viewport")
                            }

                            Menu.Input {
                                id = ElementId("bui-filter-input")
                                className = ClassName("bui-item")
                                placeholder = "Filter items…"
                            }
                            Menu.Clear {
                                id = ElementId("bui-filter-clear")
                                className = ClassName("bui-item")
                                +"Clear"
                            }
                            Menu.List {
                                    className = ClassName("bui-group")

                                    Menu.Item {
                                        className { state ->
                                            if (state.highlighted) ClassName("bui-item bui-item--highlighted")
                                            else ClassName("bui-item")
                                        }
                                        onClick = { event ->
                                            recordClick("add-to-library", event.currentTarget)
                                        }
                                        +"Add to Library"
                                    }

                                    for (item in menuSongs) {
                                        Menu.Item {
                                            key = Key(item.title)
                                            className { state ->
                                                if (state.highlighted) ClassName("bui-item bui-item--highlighted")
                                                else ClassName("bui-item")
                                            }
                                            onClick = { event -> recordClick(item.title, event.currentTarget) }
                                            +item.title
                                        }
                                    }

                            // `render` with the props applied. No children in this builder: `+props` already
                            // carries them, which is what the helper's KDoc warns about.
                            Menu.Item {
                                className { ClassName("bui-item") }
                                onClick = { event -> recordClick("rendered-item", event.currentTarget) }
                                render { props, state ->
                                    span.create {
                                        +props
                                        title = if (state.highlighted) "highlighted" else "idle"
                                    }
                                }
                                +"Rendered item (props applied)"
                            }

                            Menu.LinkItem {
                                className { state ->
                                    if (state.highlighted) ClassName("bui-item bui-item--highlighted")
                                    else ClassName("bui-item")
                                }
                                href = "#link-item"
                                +"Open documentation"
                            }

                            // `render` swapping the element with the props applied: the separator keeps its
                            // `role="separator"` and `aria-orientation`.
                            if (filterQuery.isBlank()) Menu.Separator {
                                orientation = Orientation.horizontal
                                render { props, _ -> hr.create { +props } }
                            }

                            Menu.Group {
                                // Value arm: `MenuGroupState` is empty, so there is nothing to branch on.
                                className = ClassName("bui-group")

                                Menu.GroupLabel {
                                    // The element arm of `render`, which Base UI *does* merge into — unlike
                                    // the callback arm below.
                                    render = span.create { +"Playback" }
                                }
                                Menu.Item {
                                    className { state ->
                                        if (state.highlighted) ClassName("bui-item bui-item--highlighted")
                                        else ClassName("bui-item")
                                    }
                                    onClick = { event -> recordClick("play-next", event.currentTarget) }
                                    +"Play Next"
                                }
                                Menu.Item {
                                    className { state ->
                                        if (state.disabled) ClassName("bui-item bui-item--disabled")
                                        else ClassName("bui-item")
                                    }
                                    disabled = true
                                    +"Play Last (disabled)"
                                }
                            }

                            // The same shape with the props dropped — no role, no aria-orientation, nothing
                            // but the class the callback set. This is the caveat in the helper's KDoc,
                            // rendered.
                            if (filterQuery.isBlank()) Menu.Separator {
                                render { _, _ -> hr.create { className = ClassName("bui-sep-unmerged") } }
                            }

                            Menu.CheckboxItem {
                                className { state ->
                                    if (state.checked) ClassName("bui-item bui-item--checked")
                                    else ClassName("bui-item")
                                }
                                checked = shuffle
                                onCheckedChange = { value, _ -> shuffle = value }
                                onClick = { event ->
                                    if (event.shiftKey) event.preventBaseUIHandler()
                                    val prevented = event.baseUIHandlerPrevented ?: false
                                    shuffleClickPrevented = prevented
                                    recordClick(
                                        if (prevented) "shuffle-prevented" else "shuffle-toggle",
                                        event.currentTarget,
                                    )
                                }

                                Menu.CheckboxItemIndicator {
                                    // Kept mounted so the unchecked state is observable; `.bui-indicator`
                                    // hides it. The radio indicators below are left at the default, which
                                    // unmounts them instead.
                                    keepMounted = true
                                    className { state ->
                                        if (state.checked) ClassName("bui-indicator bui-indicator--on")
                                        else ClassName("bui-indicator")
                                    }
                                    +"x"
                                }
                                +"Shuffle"
                            }

                            Menu.RadioGroup {
                                value = sortBy
                                onValueChange = { value, _ -> sortBy = value.toString() }

                                className { ClassName("bui-radio-group") }

                                Menu.GroupLabel {
                                    className = ClassName("bui-label")
                                    +"Sort by"
                                }

                                Menu.RadioItem {
                                    className { state ->
                                        if (state.checked) ClassName("bui-item bui-item--checked")
                                        else ClassName("bui-item")
                                    }
                                    value = "date"
                                    onClick = { event ->
                                        recordClick("sort-date", event.currentTarget)
                                    }
                                    Menu.RadioItemIndicator {
                                        className { ClassName("bui-indicator bui-indicator--on") }
                                        +"o"
                                    }
                                    +"date"
                                }

                                Menu.RadioItem {
                                    className { state ->
                                        if (state.checked) ClassName("bui-item bui-item--checked")
                                        else ClassName("bui-item")
                                    }
                                    value = "title"
                                    onClick = { event ->
                                        recordClick("sort-title", event.currentTarget)
                                    }
                                    Menu.RadioItemIndicator {
                                        className { ClassName("bui-indicator bui-indicator--on") }
                                        +"o"
                                    }
                                    +"title"
                                }
                            }

                            Menu.SubmenuRoot {
                                actionsRef = submenuActions
                                onItemHighlighted = { item, details ->
                                    submenuHighlight = "${item?.tagName ?: "none"}/${details.label ?: "none"}/${details.reason}"
                                }
                                Menu.SubmenuTrigger {
                                    onClick = { event ->
                                        recordClick("share", event.currentTarget)
                                    }
                                    className { state ->
                                        when {
                                            state.open -> ClassName("bui-item bui-item--submenu-open")
                                            state.highlighted -> ClassName("bui-item bui-item--highlighted")
                                            else -> ClassName("bui-item")
                                        }
                                    }
                                    +"Share >"
                                }

                                Menu.Portal {
                                    // Value arm, and the default `keepMounted = false`: this subtree is not
                                    // in the DOM until the submenu opens.
                                    className = ClassName("bui-portal bui-portal--sub")

                                    Menu.Positioner {
                                        // Omit side and align for the submenu defaults (inline-end, start).
                                        // The callback arm of `sideOffset`, upstream `number |
                                        // OffsetFunction`. The union has no Kotlin spelling, so the prop is
                                        // `Any?` and both arms assign: the parent menu passes a plain
                                        // number, this one a function. If it were not called the submenu
                                        // would sit flush against its parent.
                                        sideOffset = submenuGap

                                        className { state ->
                                            ClassName("bui-positioner bui-subpositioner ${state.placementClasses()}")
                                        }

                                        Menu.Popup {
                                            className { state ->
                                                if (state.open) ClassName("bui-popup bui-subpopup bui-popup--open")
                                                else ClassName("bui-popup bui-subpopup bui-popup--closed")
                                            }

                                            Menu.Item {
                                                className { ClassName("bui-item") }
                                                onClick = { event -> recordClick("share-copy-link", event.currentTarget) }
                                                +"Copy link"
                                            }
                                            Menu.Item {
                                                className { ClassName("bui-item") }
                                                onClick = { event -> recordClick("share-email", event.currentTarget) }
                                                +"Email"
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        Menu.Empty {
                            id = ElementId("bui-filter-empty")
                            className = ClassName("bui-item")
                            +"No items found"
                        }
                    }
                }
            }
        }
            }
        }

        CheckList {
            id = "menu-handle-checks"
            checks = handleChecks
        }

        Menu.Root<MenuRootProps<MenuTrack>> {
            handle = trackMenu
            modal = false
            onOpenChange = { _, details -> trackReason = details.reason }
            children { args ->
                val trackTitle = args.payload?.title
                val queueTarget = trackTitle ?: "playlist"
                Fragment.create {
                    StatusLine {
                        id = "menu-track-status"
                        fields = listOf(
                            "isOpen" to trackMenu.isOpen,
                            "payload" to (trackTitle ?: "none"),
                            "reason" to trackReason,
                            "queued" to queued,
                        )
                    }
                    Menu.Portal {
                        Menu.Positioner {
                            // Omit side and align for the ordinary root defaults (bottom, center).
                            id = ElementId("menu-track-positioner")
                            className { state -> ClassName("bui-positioner ${state.placementClasses()}") }
                            sideOffset = 6
                            Menu.Popup {
                                id = ElementId("menu-track-popup")
                                className = ClassName("bui-popup")
                                Menu.Item {
                                    id = ElementId("menu-track-queue")
                                    className { state ->
                                        ClassName(if (state.highlighted) "bui-item bui-item--highlighted" else "bui-item")
                                    }
                                    closeOnClick = false
                                    onClick = {
                                        queued = queueTarget
                                        trackMenu.close()
                                    }
                                    +"Queue $queueTarget"
                                }
                            }
                        }
                    }
                }
            }
        }

        div {
            id = ElementId("menu-track-controls")
            for (track in menuTracks) {
                Menu.Trigger<MenuTriggerProps<MenuTrack>> {
                    key = Key(track.triggerId)
                    id = ElementId(track.triggerId)
                    handle = trackMenu
                    payload = track
                    className { state ->
                        ClassName(if (state.open) "bui-trigger bui-trigger--open" else "bui-trigger")
                    }
                    +track.title
                }
            }
            Menu.Trigger<MenuTriggerProps<MenuTrack>> {
                id = ElementId("menu-track-playlist")
                handle = trackMenu
                className = ClassName("bui-trigger")
                +"Playlist"
            }
            button {
                id = ElementId("menu-track-open")
                type = ButtonType.button
                val target = menuTracks.last()
                onClick = { trackMenu.open(target.triggerId) }
                +"Open ${target.title} by ID"
            }
        }
    },
)
