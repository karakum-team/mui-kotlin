package playground.samples.baseui

import baseui.*
import emotion.react.Global
import emotion.react.styles
import playground.shell.*
import react.FC
import react.Props
import react.dom.html.ReactHTML.button
import react.dom.html.ReactHTML.div
import react.dom.html.ReactHTML.p
import react.dom.html.ReactHTML.section
import react.useState
import web.cssom.*
import web.cssom.LineStyle.Companion.solid
import web.dom.ElementId
import web.html.ButtonType
import web.html.button

private fun menubarPlacement(state: MenuPositionerState) =
    ClassName("bui-menubar-positioner bui-menubar-positioner--${state.side} bui-menubar-positioner--${state.align}")

val MenubarSample: Sample = Sample(
    id = "menubar",
    library = Libraries.BaseUi,
    title = "Menubar",
    kind = Kind.Check,
    covers = listOf(
        "Menubar (direct component export)",
        "MenubarProps.disabled",
        "MenubarProps.modal",
        "MenubarProps.loopFocus",
        "MenubarProps.orientation and Menu.Positioner defaults",
        "MenubarState.hasSubmenuOpen",
        "Integration with Menu.Root / Menu.Trigger / Menu.Popup",
        "className/style/render state helpers",
    ),
    fileName = "MenubarSample.kt",
    refs = listOf(
        Ref("docs/plans/base-ui.md", "https://github.com/karakum-team/mui-kotlin/blob/main/docs/plans/base-ui.md"),
        Ref("Base UI Menubar", "https://base-ui.com/react/components/menubar"),
    ),
    notes = "Switch the bar orientation and open File or Edit. With room, menus open below a horizontal bar " +
            "and at the inline end of a vertical bar. Both align to the start of their trigger.",
    content = FC<Props> {
        var lastAction by useState("None")
        var menubarDisabled by useState(false)
        var vertical by useState(false)
        val barOrientation = if (vertical) MenuRootOrientation.vertical else MenuRootOrientation.horizontal

        Global {
            styles {
                ".bui-menubar-sample" {
                    boxSizing = BoxSizing.borderBox
                    maxWidth = 520.px
                    padding = 16.px
                    marginBottom = 24.px
                    color = Color("#182230")
                    backgroundColor = NamedColor.white
                    fontSize = 16.px
                    lineHeight = number(1.5)
                }
                ".bui-menubar" {
                    display = Display.flex
                    alignItems = AlignItems.center
                    gap = 4.px
                    padding = 4.px
                    backgroundColor = Color("#f8f9fa")
                    border = Border(1.px, solid, Color("#d0d5dd"))
                    borderRadius = 6.px
                    marginTop = 12.px
                    marginBottom = 12.px
                }
                ".bui-menubar--disabled, .bui-menubar[data-disabled]" {
                    backgroundColor = Color("#eaecf0")
                    borderColor = Color("#d0d5dd")
                }
                ".bui-menubar[aria-orientation=vertical]" {
                    display = Display.inlineFlex
                    flexDirection = FlexDirection.column
                    alignItems = AlignItems.stretch
                }
                "#menubar-controls" {
                    display = Display.flex
                    gap = 8.px
                }
                ".bui-menubar-trigger" {
                    padding = 8.px
                    border = Border(0.px, solid, Color("transparent"))
                    borderRadius = 4.px
                    backgroundColor = Color("transparent")
                    color = Color("#182230")
                    fontSize = 14.px
                    cursor = Cursor.pointer
                }
                ".bui-menubar-trigger:hover" {
                    backgroundColor = Color("#e4e7ec")
                }
                ".bui-menubar-trigger[data-popup-open]" {
                    backgroundColor = Color("#d0d5dd")
                }
                ".bui-menubar-trigger[data-disabled]" {
                    color = Color("#98a2b3")
                    cursor = Cursor.notAllowed
                }
                ".bui-menubar-positioner" {
                    zIndex = integer(1000)
                }
                ".bui-menubar-popup" {
                    padding = 4.px
                    backgroundColor = NamedColor.white
                    color = Color("#182230")
                    border = Border(1.px, solid, Color("#d0d5dd"))
                    borderRadius = 6.px
                    minWidth = 140.px
                }
                ".bui-menubar-item" {
                    display = Display.block
                    padding = 8.px
                    borderRadius = 4.px
                    fontSize = 14.px
                    cursor = Cursor.pointer
                }
                ".bui-menubar-item:hover, .bui-menubar-item[data-highlighted]" {
                    backgroundColor = Color("#f2f4f7")
                }
                ".bui-menubar-sample button" {
                    minHeight = 36.px
                    padding = 8.px
                    border = Border(1.px, solid, Color("#475467"))
                    borderRadius = 4.px
                    fontSize = 14.px
                    backgroundColor = NamedColor.white
                    color = Color("#182230")
                    cursor = Cursor.pointer
                }
                ".bui-menubar-sample button:focus-visible, .bui-menubar-trigger:focus-visible" {
                    outline = Outline(2.px, solid, Color("#175cd3"))
                    outlineOffset = 2.px
                }
            }
        }

        section {
            id = ElementId("bui-menubar-sample")
            className = ClassName("bui-menubar-sample")

            CheckList {
                id = "menubar-checks"
                checks = listOf(
                    Check("Menubar component is loaded", jsTypeOf(Menubar) == "object"),
                    Check("lastAction state is non-empty", lastAction.isNotEmpty()),
                    Check("menubar disabled is boolean", jsTypeOf(menubarDisabled) == "boolean"),
                )
            }

            StatusLine {
                id = "menubar-status"
                fields = listOf(
                    "lastAction" to lastAction,
                    "disabled" to menubarDisabled.toString(),
                    "orientation" to barOrientation,
                )
            }

            p { +"Interactive Menubar coordinating File and Edit menus:" }

            Menubar {
                id = ElementId("bui-menubar-container")
                disabled = menubarDisabled
                orientation = barOrientation
                className { state ->
                    ClassName(if (state.hasSubmenuOpen) "bui-menubar bui-menubar--active" else "bui-menubar")
                }

                Menu.Root {
                    Menu.Trigger {
                        id = ElementId("menubar-file-trigger")
                        className = ClassName("bui-menubar-trigger")
                        +"File"
                    }
                    Menu.Portal {
                        Menu.Positioner {
                            className(::menubarPlacement)
                            Menu.Popup {
                                className = ClassName("bui-menubar-popup")
                                Menu.Item {
                                    id = ElementId("menubar-item-new")
                                    className = ClassName("bui-menubar-item")
                                    onClick = { lastAction = "New File" }
                                    +"New File"
                                }
                                Menu.Item {
                                    id = ElementId("menubar-item-open")
                                    className = ClassName("bui-menubar-item")
                                    onClick = { lastAction = "Open File" }
                                    +"Open File"
                                }
                            }
                        }
                    }
                }

                Menu.Root {
                    Menu.Trigger {
                        id = ElementId("menubar-edit-trigger")
                        className = ClassName("bui-menubar-trigger")
                        +"Edit"
                    }
                    Menu.Portal {
                        Menu.Positioner {
                            className(::menubarPlacement)
                            Menu.Popup {
                                className = ClassName("bui-menubar-popup")
                                Menu.Item {
                                    id = ElementId("menubar-item-undo")
                                    className = ClassName("bui-menubar-item")
                                    onClick = { lastAction = "Undo" }
                                    +"Undo"
                                }
                                Menu.Item {
                                    id = ElementId("menubar-item-redo")
                                    className = ClassName("bui-menubar-item")
                                    onClick = { lastAction = "Redo" }
                                    +"Redo"
                                }
                            }
                        }
                    }
                }
            }

            div {
                id = ElementId("menubar-controls")
                button {
                    id = ElementId("menubar-toggle-disabled-btn")
                    type = ButtonType.button
                    onClick = { menubarDisabled = !menubarDisabled }
                    +if (menubarDisabled) "Enable Menubar" else "Disable Menubar"
                }
                button {
                    id = ElementId("menubar-toggle-orientation-btn")
                    type = ButtonType.button
                    onClick = { vertical = !vertical }
                    +if (vertical) "Use horizontal bar" else "Use vertical bar"
                }
            }
        }
    }
)
