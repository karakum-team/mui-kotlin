package playground.samples.baseui

import baseui.Align
import baseui.NavigationMenu
import baseui.NavigationMenuArrowDataAttributes
import baseui.NavigationMenuBackdropDataAttributes
import baseui.NavigationMenuContentDataAttributes
import baseui.NavigationMenuIconDataAttributes
import baseui.NavigationMenuLinkDataAttributes
import baseui.NavigationMenuPopupCssVariables
import baseui.NavigationMenuPopupDataAttributes
import baseui.NavigationMenuPositionerCssVariables
import baseui.NavigationMenuPositionerDataAttributes
import baseui.NavigationMenuRootActions
import baseui.NavigationMenuRootChangeEventReason
import baseui.NavigationMenuRootProps
import baseui.NavigationMenuTriggerDataAttributes
import baseui.Side
import baseui.className
import emotion.react.Global
import emotion.react.styles
import playground.shell.Check
import playground.shell.CheckList
import playground.shell.Kind
import playground.shell.Libraries
import playground.shell.Ref
import playground.shell.Sample
import playground.shell.StatusLine
import react.FC
import react.Props
import react.dom.html.ReactHTML.button
import react.dom.html.ReactHTML.div
import react.dom.html.ReactHTML.p
import react.useRef
import react.useState
import web.cssom.*
import web.cssom.LineStyle.Companion.solid
import web.cssom.NamedColor.Companion.white
import web.dom.ElementId
import web.html.ButtonType
import web.html.button

val NavigationMenuSample: Sample = Sample(
    id = "navigation-menu",
    library = Libraries.BaseUi,
    title = "Navigation Menu",
    kind = Kind.Check,
    covers = listOf(
        "NavigationMenu.Root/List/Item/Content/Trigger/Icon/Link/Portal/Positioner/Viewport/Backdrop/Popup/Arrow (13 parts)",
        "NavigationMenuRootProps<Value>: controlled value / onValueChange / actionsRef / orientation",
        "NavigationMenuRootChangeEventReason and the typed change event details",
        "Positioner side / align / offsets / collision props and root/list coordination",
        "state helpers, data-attribute groups, and positioner/popup CSS variables",
    ),
    fileName = "NavigationMenuSample.kt",
    refs = listOf(Ref("Base UI Navigation Menu", "https://base-ui.com/react/components/navigation-menu")),
    notes = "Use Tab and the arrow keys to move through the horizontal triggers. Activate a trigger to " +
        "open its content in the shared viewport; Escape or the root action closes it and reports the reason.",
    content = FC<Props> {
        val actions = useRef<NavigationMenuRootActions>()
        var activeValue by useState<String?>(null)
        var lastReason by useState("none")
        var lastCompletion by useState("none")

        Global {
            styles {
                ".navigation-menu-sample" {
                    maxWidth = 660.px
                    padding = 20.px
                    border = Border(1.px, solid, Color("#d0d5dd"))
                    borderRadius = 10.px
                    color = Color("#182230")
                    backgroundColor = white
                }
                ".navigation-menu-list" {
                    display = Display.flex
                    gap = 8.px
                    padding = 0.px
                    margin = 0.px
                }
                ".navigation-menu-trigger, .navigation-menu-link" {
                    display = Display.inlineFlex
                    alignItems = AlignItems.center
                    gap = 8.px
                    padding = Padding(9.px, 12.px)
                    border = Border(1.px, solid, Color("#98a2b3"))
                    borderRadius = 6.px
                    color = Color("#182230")
                    backgroundColor = white
                    cursor = Cursor.pointer
                }
                ".navigation-menu-trigger[data-popup-open], .navigation-menu-link[data-active]" {
                    backgroundColor = Color("#eff8ff")
                    borderColor = Color("#84caff")
                }
                "#navigation-menu-backdrop" {
                    position = Position.fixed
                    inset = 0.px
                    zIndex = integer(1000)
                    backgroundColor = Color("rgb(15 23 42 / 10%)")
                }
                "#navigation-menu-positioner" { zIndex = integer(1001) }
                "#navigation-menu-popup" {
                    boxSizing = BoxSizing.borderBox
                    width = 460.px
                    padding = 12.px
                    border = Border(1.px, solid, Color("#d0d5dd"))
                    borderRadius = 10.px
                    color = Color("#182230")
                    backgroundColor = white
                    boxShadow = BoxShadow(0.px, 12.px, 28.px, Color("rgb(16 24 40 / 18%)"))
                }
                "#navigation-menu-viewport" {
                    overflow = Overflow.hidden
                    minHeight = 120.px
                }
                ".navigation-menu-content" {
                    display = Display.flex
                    gap = 10.px
                    padding = 16.px
                }
                ".navigation-menu-card" {
                    display = Display.block
                    width = 180.px
                    minHeight = 72.px
                    padding = 12.px
                    border = Border(1.px, solid, Color("#eaecf0"))
                    borderRadius = 8.px
                    color = Color("#344054")
                    backgroundColor = Color("#f9fafb")
                }
                ".navigation-menu-actions" {
                    display = Display.flex
                    justifyContent = JustifyContent.flexEnd
                    gap = 8.px
                    marginTop = 16.px
                }
            }
        }

        CheckList {
            id = "navigation-menu-checks"
            val parts = listOf<Any?>(
                NavigationMenu.Root,
                NavigationMenu.List,
                NavigationMenu.Item,
                NavigationMenu.Content,
                NavigationMenu.Trigger,
                NavigationMenu.Icon,
                NavigationMenu.Link,
                NavigationMenu.Portal,
                NavigationMenu.Positioner,
                NavigationMenu.Viewport,
                NavigationMenu.Backdrop,
                NavigationMenu.Popup,
                NavigationMenu.Arrow,
            )
            checks = listOf(
                Check("All 13 NavigationMenu parts are available", parts.all {
                    it != null && (jsTypeOf(it) == "function" || jsTypeOf(it) == "object")
                }),
                Check("Trigger popup-open attribute is exported", NavigationMenuTriggerDataAttributes.popupOpen == "data-popup-open"),
                Check("Content activation-direction attribute is exported", NavigationMenuContentDataAttributes.activationDirection == "data-activation-direction"),
                Check("Positioner side and Popup open attributes are exported", listOf(
                    NavigationMenuPositionerDataAttributes.side,
                    NavigationMenuPopupDataAttributes.open,
                ).all { it.startsWith("data-") }),
                Check("Part data-attribute groups are exported", listOf(
                    NavigationMenuBackdropDataAttributes.open,
                    NavigationMenuArrowDataAttributes.uncentered,
                    NavigationMenuLinkDataAttributes.active,
                    NavigationMenuIconDataAttributes.popupOpen,
                ).all { it.startsWith("data-") }),
                Check("Positioner and Popup CSS variables are exported", listOf(
                    NavigationMenuPositionerCssVariables.transformOrigin,
                    NavigationMenuPositionerCssVariables.anchorWidth,
                    NavigationMenuPopupCssVariables.popupWidth,
                    NavigationMenuPopupCssVariables.popupHeight,
                ).all { it.startsWith("--") }),
                Check("NavigationMenu change reasons are exported", listOf(
                    NavigationMenuRootChangeEventReason.triggerPress,
                    NavigationMenuRootChangeEventReason.triggerHover,
                    NavigationMenuRootChangeEventReason.outsidePress,
                    NavigationMenuRootChangeEventReason.listNavigation,
                    NavigationMenuRootChangeEventReason.focusOut,
                    NavigationMenuRootChangeEventReason.escapeKey,
                    NavigationMenuRootChangeEventReason.linkPress,
                    NavigationMenuRootChangeEventReason.imperativeAction,
                    NavigationMenuRootChangeEventReason.none,
                ).map { it.toString() }.distinct().size == 9),
            )
        }

        StatusLine {
            id = "navigation-menu-status"
            fields = listOf(
                "value" to (activeValue ?: "none"),
                "reason" to lastReason,
                "open" to (activeValue != null).toString(),
                "complete" to lastCompletion,
            )
        }

        div {
            id = ElementId("navigation-menu-sample")
            className = ClassName("navigation-menu-sample")
            p { +"Tab to the list, then use the arrow keys or activate a trigger." }

            NavigationMenu.Root<NavigationMenuRootProps<String>> {
                value = activeValue
                actionsRef = actions
                delay = 120
                closeDelay = 100
                onValueChange = { value, eventDetails ->
                    activeValue = value
                    lastReason = eventDetails.reason.toString()
                }
                onOpenChangeComplete = { open -> lastCompletion = if (open) "open" else "closed" }
                className { state ->
                    val mode = if (state.open) "navigation-menu-root navigation-menu-root--open" else "navigation-menu-root"
                    ClassName(mode)
                }

                NavigationMenu.List {
                    id = ElementId("navigation-menu-list")
                    className = ClassName("navigation-menu-list")
                    NavigationMenu.Item {
                        value = "products"
                        NavigationMenu.Trigger {
                            id = ElementId("navigation-menu-trigger-products")
                            type = ButtonType.button
                            className { state ->
                                ClassName(if (state.open) "navigation-menu-trigger navigation-menu-trigger--open" else "navigation-menu-trigger")
                            }
                            +"Products"
                            NavigationMenu.Icon {
                                id = ElementId("navigation-menu-icon-products")
                                className { state ->
                                    ClassName(if (state.open) "navigation-menu-icon navigation-menu-icon--open" else "navigation-menu-icon")
                                }
                                +"⌄"
                            }
                        }
                        NavigationMenu.Content {
                            id = ElementId("navigation-menu-content-products")
                            className { state ->
                                ClassName("navigation-menu-content navigation-menu-content--${state.activationDirection ?: "none"}")
                            }
                            NavigationMenu.Link {
                                id = ElementId("navigation-menu-link-overview")
                                href = "https://base-ui.com/react/components/navigation-menu"
                                active = true
                                closeOnClick = true
                                className { state ->
                                    ClassName(if (state.active) "navigation-menu-link navigation-menu-link--active" else "navigation-menu-link")
                                }
                                +"Overview"
                            }
                            div {
                                id = ElementId("navigation-menu-product-card")
                                className = ClassName("navigation-menu-card")
                                +"Browse product guides and release notes."
                            }
                        }
                    }
                    NavigationMenu.Item {
                        value = "resources"
                        NavigationMenu.Trigger {
                            id = ElementId("navigation-menu-trigger-resources")
                            type = ButtonType.button
                            className { state ->
                                ClassName(if (state.open) "navigation-menu-trigger navigation-menu-trigger--open" else "navigation-menu-trigger")
                            }
                            +"Resources"
                            NavigationMenu.Icon {
                                id = ElementId("navigation-menu-icon-resources")
                                className { state ->
                                    ClassName(if (state.open) "navigation-menu-icon navigation-menu-icon--open" else "navigation-menu-icon")
                                }
                                +"⌄"
                            }
                        }
                        NavigationMenu.Content {
                            id = ElementId("navigation-menu-content-resources")
                            className { state ->
                                ClassName("navigation-menu-content navigation-menu-content--${state.activationDirection ?: "none"}")
                            }
                            NavigationMenu.Link {
                                id = ElementId("navigation-menu-link-guides")
                                href = "https://base-ui.com/react/components/navigation-menu#examples"
                                className = ClassName("navigation-menu-link")
                                +"Guides"
                            }
                            div {
                                id = ElementId("navigation-menu-resources-card")
                                className = ClassName("navigation-menu-card")
                                +"Explore API references and examples."
                            }
                        }
                    }
                }

                NavigationMenu.Portal {
                    NavigationMenu.Backdrop {
                        id = ElementId("navigation-menu-backdrop")
                        className { state ->
                            ClassName(if (state.open) "navigation-menu-backdrop navigation-menu-backdrop--open" else "navigation-menu-backdrop")
                        }
                    }
                    NavigationMenu.Positioner {
                        id = ElementId("navigation-menu-positioner")
                        side = Side.bottom
                        align = Align.start
                        sideOffset = 8
                        collisionPadding = 12
                        className { state ->
                            ClassName("navigation-menu-positioner navigation-menu-positioner--${state.side}--${state.align}")
                        }
                        NavigationMenu.Popup {
                            id = ElementId("navigation-menu-popup")
                            className { state ->
                                ClassName("navigation-menu-popup navigation-menu-popup--${state.transitionStatus}")
                            }
                            NavigationMenu.Arrow {
                                id = ElementId("navigation-menu-arrow")
                                className { state ->
                                    ClassName("navigation-menu-arrow navigation-menu-arrow--${state.side}")
                                }
                            }
                            NavigationMenu.Viewport {
                                id = ElementId("navigation-menu-viewport")
                                className = ClassName("navigation-menu-viewport")
                            }
                        }
                    }
                }
            }

            div {
                className = ClassName("navigation-menu-actions")
                button {
                    id = ElementId("navigation-menu-action-close")
                    type = ButtonType.button
                    onClick = { actions.current?.close() }
                    +"Close with root action"
                }
            }
        }
    },
)
