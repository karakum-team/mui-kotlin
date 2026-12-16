package playground.samples.baseui

import baseui.*
import emotion.react.Global
import emotion.react.styles
import js.objects.unsafeJso
import playground.shell.*
import playground.shell.Ref
import react.*
import react.dom.html.ReactHTML.button
import react.dom.html.ReactHTML.div
import web.aria.AriaLive
import web.aria.polite
import web.cssom.*
import web.cssom.Auto.Companion.auto
import web.cssom.LineStyle.Companion.solid
import web.cssom.None.Companion.none
import web.cssom.Normal.Companion.normal
import web.dom.ElementId
import web.dom.document
import web.html.ButtonType
import web.html.button

// The generator's existing Partial<Omit<ToastObject<Data>, ...>> gap leaves UpdateOptions empty.
// Keep that workaround local; the manager's callable object/callback overloads are fully generated.
private external interface SampleToastUpdate : ToastManagerUpdateOptions<Any> {
    var title: ReactNode?
    var description: ReactNode?
}

private fun toastUpdate(titleText: String, previousTitle: ReactNode? = null): SampleToastUpdate =
    unsafeJso {
        title = titleText.unsafeCast<ReactNode>()
        description = previousTitle
    }

private const val anchoredToastId = "toast-anchored-notice"
private val myToastManager = Toast.createToastManager<Any>()

val ToastSample: Sample = Sample(
    id = "toast",
    library = Libraries.BaseUi,
    title = "Toast",
    kind = Kind.Check,
    covers = listOf(
        "Toast.Provider/Portal/Viewport/Root/Content/Title/Description/Close/Action/Arrow/Positioner (11 parts)",
        "Toast.createToastManager / Toast.useToastManager",
        "ToastManager.add / update (object and callback, manager and hook) / close(id)",
        "ToastObject.positionerProps.anchor / Positioner.toast / Root.toast",
        "className/style state helpers and positioning metadata",
    ),
    fileName = "ToastSample.kt",
    refs = listOf(
        Ref("Base UI Toast", "https://base-ui.com/react/components/toast"),
        Ref("docs/plans/base-ui.md", "https://github.com/karakum-team/mui-kotlin/blob/main/docs/plans/base-ui.md"),
    ),
    notes = "Show Toast adds a notification with four ways to update its title. Show anchored toast opens or refreshes " +
            "one notification beside its button. Confirm action records the ID and increments the counter. " +
            "Close via manager dismisses only the anchored toast.",
    content = FC<Props> {
        Global {
            styles {
                ".toast-controls, .toast-actions, .toast-updates" {
                    display = Display.flex
                    flexWrap = FlexWrap.wrap
                    gap = 8.px
                }
                ".toast-controls button, .toast-root button" {
                    padding = Padding(7.px, 10.px)
                    border = Border(1.px, solid, Color("#667085"))
                    borderRadius = 5.px
                    color = Color("#182230")
                    backgroundColor = NamedColor.white
                    cursor = Cursor.pointer
                }
                ".toast-controls button:disabled" {
                    color = Color("#475467")
                    backgroundColor = Color("#eaecf0")
                    cursor = Cursor.notAllowed
                }
                ".toast-controls button:focus-visible, .toast-root:focus-visible, .toast-root button:focus-visible" {
                    outline = Outline(3.px, solid, Color("#175cd3"))
                    outlineOffset = 3.px
                }
                ".toast-controls" {
                    paddingBottom = 170.px
                }
                ".toast-viewport" {
                    position = Position.fixed
                    inset = 0.px
                    zIndex = integer(1100)
                    pointerEvents = none
                }
                "#toast-stack" {
                    position = Position.absolute
                    bottom = 16.px
                    right = 16.px
                    width = 340.px
                    maxWidth = 90.vw
                    maxHeight = 60.vh
                    overflowY = auto
                    display = Display.flex
                    flexDirection = FlexDirection.column
                    gap = 12.px
                    padding = 4.px
                    pointerEvents = auto
                }
                "@media (max-width: 1040px)" {
                    "#toast-stack" {
                        left = 8.px
                        right = auto
                        width = 270.px
                    }
                }
                ".toast-root" {
                    fontFamily = FontFamily.sansSerif
                    fontSize = 14.px
                    position = Position.relative
                    boxSizing = BoxSizing.borderBox
                    flexShrink = number(0.0)
                    padding = 16.px
                    border = Border(1.px, solid, Color("#98a2b3"))
                    borderRadius = 8.px
                    color = Color("#182230")
                    backgroundColor = NamedColor.white
                    boxShadow = BoxShadow(0.px, 4.px, 12.px, Color("rgb(16 24 40 / 15%)"))
                }
                ".toast-root[data-limited]" { display = none }
                ".toast-title" {
                    margin = 0.px
                    fontSize = 16.px
                }
                ".toast-description" { margin = Margin(6.px, 0.px, 12.px) }
                ".toast-updates" { marginBottom = 8.px }
                ".toast-updates button" {
                    flexBasis = 120.px
                    flexGrow = number(1.0)
                    minWidth = 0.px
                    fontSize = 12.px
                    whiteSpace = normal
                }
                "#toast-positioner" {
                    width = 320.px
                    maxWidth = 90.vw
                    pointerEvents = auto
                }
                ".toast-arrow" {
                    width = 12.px
                    height = 12.px
                    backgroundColor = Color("#175cd3")
                    transform = rotate(45.deg)
                }
                ".toast-arrow[data-side='bottom']" { top = (-6).px }
                ".toast-arrow[data-side='top']" { bottom = (-6).px }
                ".toast-arrow[data-side='left']" { right = (-6).px }
                ".toast-arrow[data-side='right']" { left = (-6).px }
            }
        }

        CheckList {
            id = "toast-checks"
            val parts = listOf<Any?>(
                Toast.Provider, Toast.Portal, Toast.Viewport, Toast.Root, Toast.Content, Toast.Title,
                Toast.Description, Toast.Close, Toast.Action, Toast.Arrow, Toast.Positioner,
            )
            checks = listOf(
                Check("All eleven Toast parts are available", parts.all {
                    it != null && (jsTypeOf(it) == "function" || jsTypeOf(it) == "object")
                }),
                Check(
                    "Positioner and Arrow metadata names are preserved", listOf(
                        ToastPositionerDataAttributes.side, ToastPositionerDataAttributes.align,
                        ToastPositionerDataAttributes.anchorHidden, ToastArrowDataAttributes.uncentered,
                    ) == listOf("data-side", "data-align", "data-anchor-hidden", "data-uncentered")
                ),
                Check(
                    "Root metadata names are preserved", listOf(
                        ToastRootDataAttributes.type, ToastRootDataAttributes.limited,
                        ToastRootCssVariables.index, ToastRootCssVariables.offsetY,
                    ) == listOf("data-type", "data-limited", "--toast-index", "--toast-offset-y")
                ),
                Check(
                    "Anchor CSS variable names are preserved", listOf(
                        ToastPositionerCssVariables.anchorWidth, ToastPositionerCssVariables.anchorHeight,
                        ToastPositionerCssVariables.transformOrigin,
                    ) == listOf("--anchor-width", "--anchor-height", "--transform-origin")
                ),
            )
        }

        Toast.Provider {
            toastManager = myToastManager
            ToastDemo()
        }
    },
)

private val ToastDemo = FC<Props> {
    val manager = Toast.useToastManager<Any>()
    var actions by useState(0)
    var lastAction by useState("none")
    var managerClosed by useState("none")
    var anchoredToast: ToastObject<Any>? = null
    for (item in manager.toasts) {
        if (item.positionerProps?.anchor != null) anchoredToast = item
    }

    StatusLine {
        id = "toast-status"
        ariaLive = AriaLive.polite
        fields = listOf(
            "count" to manager.toasts.size,
            "actions" to actions,
            "action" to lastAction,
            "managerClosed" to managerClosed,
        )
    }

    div {
        className = ClassName("toast-controls")
        button {
            id = ElementId("toast-show")
            type = ButtonType.button
            onClick = {
                myToastManager.add(unsafeJso<ToastManagerAddOptions<Props>> {
                    title = "Success".unsafeCast<ReactNode>()
                    description = "Your action was completed.".unsafeCast<ReactNode>()
                    this.type = "success"
                    timeout = 0
                })
            }
            +"Show Toast"
        }
        button {
            id = ElementId("toast-anchor")
            type = ButtonType.button
            onClick = { event ->
                myToastManager.add(unsafeJso<ToastManagerAddOptions<Props>> {
                    id = ElementId(anchoredToastId)
                    title = "Anchored notification".unsafeCast<ReactNode>()
                    description = "Confirm records this toast's ID in the status.".unsafeCast<ReactNode>()
                    this.type = "anchored"
                    timeout = 0
                    positionerProps = unsafeJso {
                        anchor = event.currentTarget
                        positionMethod = UseAnchorPositioningPositionMethod.fixed
                        side = Side.bottom
                        align = Align.center
                        sideOffset = 12
                        collisionPadding = 12
                    }
                })
            }
            +"Show anchored toast"
        }
        button {
            id = ElementId("toast-manager-close")
            type = ButtonType.button
            disabled = anchoredToast == null
            onClick = {
                myToastManager.close(anchoredToastId)
                managerClosed = anchoredToastId
            }
            +"Close via manager"
        }
    }

    Toast.Portal {
        container = document.body
        className { ClassName("toast-portal") }
        Toast.Viewport {
            className { ClassName("toast-viewport") }
            div {
                id = ElementId("toast-stack")
                for (item in manager.toasts) {
                    if (item.positionerProps?.anchor != null) continue
                    ToastNotice {
                        key = item.id.unsafeCast<Key>()
                        toastObject = item
                    }
                }
            }
            // The stable ID keeps a single anchored toast. Both parts need the same object.
            anchoredToast?.let { item ->
                Toast.Positioner {
                    id = ElementId("toast-positioner")
                    toast = item
                    className { state -> ClassName("toast-positioner toast-positioner--${state.side}") }
                    ToastNotice {
                        toastObject = item
                        onAction = { toastId ->
                            actions += 1
                            lastAction = toastId
                        }
                    }
                }
            }
        }
    }
}

private external interface ToastNoticeProps : Props {
    var toastObject: ToastObject<Any>
    var onAction: ((String) -> Unit)?
}

private val ToastNotice = FC<ToastNoticeProps> { props ->
    val manager = Toast.useToastManager<Any>()
    val toastObj = props.toastObject
    val toastId = toastObj.id.unsafeCast<String>()
    val anchored = toastObj.positionerProps?.anchor != null

    Toast.Root {
        id = ElementId(if (anchored) "toast-anchored-root" else "toast-root-$toastId")
        toast = toastObj
        className { ClassName("toast-root") }
        style { state ->
            unsafeJso<CSSProperties> {
                borderColor = Color(if (state.type == "anchored") "#175cd3" else "#98a2b3")
            }
        }
        if (anchored) {
            Toast.Arrow {
                id = ElementId("toast-arrow")
                className { state -> ClassName("toast-arrow toast-arrow--${state.side}") }
            }
        }
        Toast.Content {
            Toast.Title { className = ClassName("toast-title") }
            Toast.Description { className = ClassName("toast-description") }
            if (!anchored) {
                div {
                    className = ClassName("toast-updates")
                    button {
                        type = ButtonType.button
                        onClick = { myToastManager.update(toastId, toastUpdate("Manager object")) }
                        +"Update toast (object)"
                    }
                    button {
                        type = ButtonType.button
                        onClick = {
                            myToastManager.update(toastId) { previous ->
                                toastUpdate("Manager callback", previous.title)
                            }
                        }
                        +"Update toast (callback)"
                    }
                    button {
                        type = ButtonType.button
                        onClick = { manager.update(toastId, toastUpdate("Hook object")) }
                        +"Hook update (object)"
                    }
                    button {
                        type = ButtonType.button
                        onClick = {
                            manager.update(toastId) { previous ->
                                toastUpdate("Hook callback", previous.title)
                            }
                        }
                        +"Hook update (callback)"
                    }
                }
            }
            div {
                className = ClassName("toast-actions")
                if (anchored) {
                    Toast.Action {
                        id = ElementId("toast-action")
                        type = ButtonType.button
                        onClick = { props.onAction?.invoke(toastId) }
                        +"Confirm action"
                    }
                }
                Toast.Close {
                    type = ButtonType.button
                    className = ClassName("toast-close")
                    +"Close"
                }
            }
        }
    }
}
