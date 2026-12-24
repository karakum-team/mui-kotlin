package playground.samples.baseui

import baseui.*
import emotion.react.Global
import emotion.react.styles
import playground.shell.*
import react.FC
import react.Props
import react.dom.html.ReactHTML.div
import react.useState
import web.cssom.*
import web.cssom.LineStyle.Companion.solid
import web.cssom.None.Companion.none
import web.dom.ElementId

val ContextMenuSample: Sample = Sample(
    id = "context-menu",
    library = Libraries.BaseUi,
    title = "Context Menu",
    kind = Kind.Check,
    covers = listOf(
        "ContextMenu.Root/Trigger/Backdrop/Portal/Positioner/Popup/Arrow/Group/GroupLabel/Item/" +
            "CheckboxItem/CheckboxItemIndicator/LinkItem/RadioGroup/RadioItem/RadioItemIndicator/" +
            "SubmenuRoot/SubmenuTrigger/Separator (19 parts)",
        "ContextMenuRootProps controlled open and typed change reason union",
        "ContextMenuRootProps.onItemHighlighted",
        "ContextMenu.Positioner pointer defaults, side, align, numeric and callback offsets, arrowPadding",
        "Menu interaction states, checkbox/radio selection, separators, and nested submenu",
        "ContextMenu trigger, positioner, popup, item, and arrow metadata",
    ),
    fileName = "ContextMenuSample.kt",
    refs = listOf(Ref("Base UI Context Menu", "https://base-ui.com/react/components/context-menu")),
    notes = "Right-click or long-press the card to open the menu at the pointer. With room, More actions " +
            "opens a submenu 4 px past the inline end of its trigger. Try opening near an edge to see placement " +
            "adjust. Use the arrow keys to move through actions, Enter to activate, and " +
        "Escape to close. The status reports the latest action and change reason.",
    content = FC<Props> {
        val submenuGap: OffsetFunction = { data -> (data.anchor.width / 4.0).coerceAtMost(4.0) }
        var isOpen by useState(false)
        var lastAction by useState("-")
        var lastReason by useState("-")
        var lastHighlight by useState("-")
        var pinToTop by useState(false)
        var sortBy by useState("name")

        Global {
            styles {
                ".context-menu-work-area" {
                    position = Position.relative
                    display = Display.flex
                    flexDirection = FlexDirection.column
                    gap = 8.px
                    minHeight = 260.px
                    padding = 20.px
                    border = Border(1.px, solid, Color("#98a2b3"))
                    borderRadius = 10.px
                    backgroundColor = Color("#f8fafc")
                    color = Color("#182230")
                }
                ".context-menu-trigger" {
                    display = Display.block
                    padding = 14.px
                    border = Border(1.px, solid, Color("#667085"))
                    borderRadius = 8.px
                    backgroundColor = NamedColor.white
                    cursor = Cursor.default
                }
                ".context-menu-trigger--open" {
                    border = Border(2.px, solid, Color("#175cd3"))
                    backgroundColor = Color("#eff8ff")
                }
                ".context-menu-positioner" { zIndex = integer(1000) }
                ".context-menu-backdrop" {
                    position = Position.fixed
                    inset = 0.px
                    zIndex = integer(999)
                    backgroundColor = Color("rgb(16 24 40 / 8%)")
                }
                ".context-menu-popup" {
                    minWidth = 220.px
                    padding = 5.px
                    border = Border(1.px, solid, Color("#d0d5dd"))
                    borderRadius = 8.px
                    backgroundColor = NamedColor.white
                    color = Color("#182230")
                    boxShadow = BoxShadow(0.px, 8.px, 24.px, Color("rgb(16 24 40 / 18%)"))
                }
                ".context-menu-group-label" {
                    padding = 7.px
                    color = Color("#667085")
                }
                ".context-menu-item" {
                    display = Display.block
                    padding = 7.px
                    borderRadius = 4.px
                    cursor = Cursor.default
                }
                ".context-menu-item--highlighted" {
                    backgroundColor = Color("#eff8ff")
                    color = Color("#175cd3")
                }
                ".context-menu-item--checked" { color = Color("#067647") }
                ".context-menu-separator" {
                    height = 1.px
                    margin = 4.px
                    backgroundColor = Color("#eaecf0")
                }
                ".context-menu-indicator" {
                    display = Display.inlineBlock
                    width = 18.px
                }
                ".context-menu-arrow" {
                    pointerEvents = none
                    boxSizing = BoxSizing.borderBox
                    width = 6.px
                    height = 6.px
                    transform = rotate(45.deg)
                    backgroundColor = NamedColor.white
                    border = Border(1.px, solid, Color("#d0d5dd"))
                }
                ".context-menu-arrow[data-side=bottom]" { top = (-3).px }
                ".context-menu-arrow[data-side=top]" { bottom = (-3).px }
                ".context-menu-arrow[data-side=inline-end]" { insetInlineStart = (-3).px }
                ".context-menu-arrow[data-side=inline-start]" { insetInlineEnd = (-3).px }
            }
        }

        StatusLine {
            id = "context-menu-status"
            fields = listOf(
                "open" to isOpen,
                "action" to lastAction,
                "reason" to lastReason,
                "highlight" to lastHighlight,
                "pinToTop" to pinToTop,
                "sortBy" to sortBy,
            )
        }

        CheckList {
            id = "context-menu-checks"
            val parts = listOf<Any?>(
                ContextMenu.Root,
                ContextMenu.Trigger,
                ContextMenu.Backdrop,
                ContextMenu.Portal,
                ContextMenu.Positioner,
                ContextMenu.Popup,
                ContextMenu.Arrow,
                ContextMenu.Group,
                ContextMenu.GroupLabel,
                ContextMenu.Item,
                ContextMenu.CheckboxItem,
                ContextMenu.CheckboxItemIndicator,
                ContextMenu.LinkItem,
                ContextMenu.RadioGroup,
                ContextMenu.RadioItem,
                ContextMenu.RadioItemIndicator,
                ContextMenu.SubmenuRoot,
                ContextMenu.SubmenuTrigger,
                ContextMenu.Separator,
            )
            checks = listOf(
                Check("All 19 ContextMenu parts are available", parts.all {
                    it != null && (jsTypeOf(it) == "function" || jsTypeOf(it) == "object")
                }),
                Check("Trigger data attributes are exported", listOf(
                    ContextMenuTriggerDataAttributes.popupOpen,
                    ContextMenuTriggerDataAttributes.pressed,
                ).all { it.startsWith("data-") }),
                Check("Positioner data attributes and CSS variables are exported", listOf(
                    ContextMenuPositionerDataAttributes.side,
                    ContextMenuPositionerDataAttributes.align,
                    ContextMenuPositionerCssVariables.availableWidth,
                    ContextMenuPositionerCssVariables.transformOrigin,
                ).all { it.startsWith("data-") || it.startsWith("--") }),
                Check("Popup, item, and arrow metadata are exported", listOf(
                    ContextMenuPopupDataAttributes.instant,
                    ContextMenuItemDataAttributes.highlighted,
                    ContextMenuArrowDataAttributes.uncentered,
                ).all { it.startsWith("data-") }),
                Check("ContextMenu change reasons are exported", listOf(
                    ContextMenuRootChangeEventReason.triggerHover,
                    ContextMenuRootChangeEventReason.triggerFocus,
                    ContextMenuRootChangeEventReason.triggerPress,
                    ContextMenuRootChangeEventReason.outsidePress,
                    ContextMenuRootChangeEventReason.focusOut,
                    ContextMenuRootChangeEventReason.listNavigation,
                    ContextMenuRootChangeEventReason.escapeKey,
                    ContextMenuRootChangeEventReason.itemPress,
                    ContextMenuRootChangeEventReason.closePress,
                    ContextMenuRootChangeEventReason.siblingOpen,
                    ContextMenuRootChangeEventReason.cancelOpen,
                    ContextMenuRootChangeEventReason.imperativeAction,
                    ContextMenuRootChangeEventReason.none,
                ).map { it.toString() }.distinct().size == 13),
            )
        }

        div {
            id = ElementId("context-menu-work-area")
            className = ClassName("context-menu-work-area")
            +"Context actions"

            ContextMenu.Root {
                open = isOpen
                onItemHighlighted = { item, details ->
                    lastHighlight = "${item?.tagName ?: "none"}/${details.label ?: "none"}/${details.reason}"
                }
                onOpenChange = { nextOpen, eventDetails ->
                    isOpen = nextOpen
                    lastReason = eventDetails.reason.toString()
                }

                ContextMenu.Trigger {
                    id = ElementId("context-menu-trigger")
                    className { state ->
                        if (state.open) ClassName("context-menu-trigger context-menu-trigger--open")
                        else ClassName("context-menu-trigger")
                    }
                    +"Right-click or long-press this card"
                }

                ContextMenu.Portal {
                    keepMounted = true

                    ContextMenu.Backdrop {
                        className { state ->
                            if (state.open) ClassName("context-menu-backdrop context-menu-backdrop--open")
                            else ClassName("context-menu-backdrop")
                        }
                    }

                    ContextMenu.Positioner {
                        // Omit side and align to exercise the root's pointer-relative defaults.
                        collisionPadding = 12
                        className { state ->
                            ClassName("context-menu-positioner context-menu-positioner--${state.side}--${state.align}")
                        }

                        ContextMenu.Popup {
                            id = ElementId("context-menu-popup")
                            className { state ->
                                ClassName(if (state.open) "context-menu-popup context-menu-popup--open" else "context-menu-popup")
                            }

                            ContextMenu.Arrow {
                                className = ClassName("context-menu-arrow")
                            }

                            ContextMenu.Group {
                                ContextMenu.GroupLabel {
                                    id = ElementId("context-menu-group-label")
                                    className = ClassName("context-menu-group-label")
                                    +"Card actions"
                                }

                                ContextMenu.Item {
                                    id = ElementId("context-menu-open")
                                    className { state ->
                                        if (state.highlighted) ClassName("context-menu-item context-menu-item--highlighted")
                                        else ClassName("context-menu-item")
                                    }
                                    onClick = { lastAction = "open" }
                                    +"Open"
                                }

                                ContextMenu.Item {
                                    id = ElementId("context-menu-copy")
                                    className { state ->
                                        if (state.highlighted) ClassName("context-menu-item context-menu-item--highlighted")
                                        else ClassName("context-menu-item")
                                    }
                                    onClick = { lastAction = "copy-link" }
                                    +"Copy link"
                                }

                                ContextMenu.CheckboxItem {
                                    id = ElementId("context-menu-pin")
                                    checked = pinToTop
                                    onCheckedChange = { checked, _ ->
                                        pinToTop = checked
                                        lastAction = "pin"
                                    }
                                    className { state ->
                                        when {
                                            state.highlighted -> ClassName("context-menu-item context-menu-item--highlighted")
                                            state.checked -> ClassName("context-menu-item context-menu-item--checked")
                                            else -> ClassName("context-menu-item")
                                        }
                                    }
                                    ContextMenu.CheckboxItemIndicator {
                                        className = ClassName("context-menu-indicator")
                                        +"✓"
                                    }
                                    +"Pin to top"
                                }

                                ContextMenu.Separator {
                                    id = ElementId("context-menu-separator")
                                    className = ClassName("context-menu-separator")
                                }

                                ContextMenu.RadioGroup {
                                    value = sortBy
                                    onValueChange = { value, _ ->
                                        sortBy = value.toString()
                                        lastAction = "sort"
                                    }

                                    ContextMenu.GroupLabel {
                                        className = ClassName("context-menu-group-label")
                                        +"Sort by"
                                    }

                                    listOf("name", "modified").forEach { option ->
                                        ContextMenu.RadioItem {
                                            id = ElementId("context-menu-sort-$option")
                                            value = option
                                            className { state ->
                                                when {
                                                    state.highlighted -> ClassName("context-menu-item context-menu-item--highlighted")
                                                    state.checked -> ClassName("context-menu-item context-menu-item--checked")
                                                    else -> ClassName("context-menu-item")
                                                }
                                            }
                                            ContextMenu.RadioItemIndicator {
                                                className = ClassName("context-menu-indicator")
                                                +"●"
                                            }
                                            +option.replaceFirstChar(Char::uppercase)
                                        }
                                    }
                                }

                                ContextMenu.SubmenuRoot {
                                    ContextMenu.SubmenuTrigger {
                                        id = ElementId("context-menu-more")
                                        className { state ->
                                            when {
                                                state.open -> ClassName("context-menu-item context-menu-item--highlighted")
                                                state.highlighted -> ClassName("context-menu-item context-menu-item--highlighted")
                                                else -> ClassName("context-menu-item")
                                            }
                                        }
                                        +"More actions →"
                                    }

                                    ContextMenu.Portal {
                                        ContextMenu.Positioner {
                                            side = Side.inlineEnd
                                            align = Align.start
                                            sideOffset = submenuGap
                                            alignOffset = 0
                                            arrowPadding = 4.5
                                            className { state ->
                                                ClassName(
                                                    "context-menu-positioner context-menu-sub-positioner " +
                                                            "context-menu-positioner--${state.side}--${state.align}"
                                                )
                                            }

                                            ContextMenu.Popup {
                                                className = ClassName("context-menu-popup context-menu-sub-popup")
                                                ContextMenu.Arrow {
                                                    className = ClassName("context-menu-arrow")
                                                }
                                                ContextMenu.Item {
                                                    id = ElementId("context-menu-archive")
                                                    className { state ->
                                                        if (state.highlighted) ClassName("context-menu-item context-menu-item--highlighted")
                                                        else ClassName("context-menu-item")
                                                    }
                                                    onClick = { lastAction = "archive" }
                                                    +"Archive"
                                                }
                                                ContextMenu.Item {
                                                    id = ElementId("context-menu-delete")
                                                    className { state ->
                                                        if (state.highlighted) ClassName("context-menu-item context-menu-item--highlighted")
                                                        else ClassName("context-menu-item")
                                                    }
                                                    onClick = { lastAction = "delete" }
                                                    +"Delete"
                                                }
                                            }
                                        }
                                    }
                                }

                                ContextMenu.LinkItem {
                                    id = ElementId("context-menu-help")
                                    href = "#context-menu-help"
                                    className { state ->
                                        if (state.highlighted) ClassName("context-menu-item context-menu-item--highlighted")
                                        else ClassName("context-menu-item")
                                    }
                                    +"Help"
                                }
                            }
                        }
                    }
                }
            }
        }
    },
)
