package playground.samples.baseui

import baseui.*
import emotion.react.Global
import emotion.react.styles
import js.errors.JsError
import js.errors.JsErrorLike
import js.errors.toJsErrorOrNull
import js.objects.Object
import js.objects.unsafeJso
import js.promise.Promise
import js.promise.PromiseWithResolvers
import playground.shell.*
import playground.shell.Ref
import react.*
import react.dom.html.ReactHTML.button
import react.dom.html.ReactHTML.div
import web.aria.AriaLive
import web.aria.polite
import web.cssom.*
import web.cssom.LineStyle.Companion.solid
import web.cssom.None.Companion.none
import web.cssom.Normal.Companion.normal
import web.dom.ElementId
import web.html.ButtonType
import web.html.HTMLDivElement
import web.html.button
import web.scroll.ScrollIntoViewOptions
import web.scroll.ScrollLogicalPosition
import web.scroll.nearest

private data class ToastData(val source: String, val callbacks: Int = 0)
private data class SaveReceipt(val file: String)

private fun titleUpdate(title: String) =
    ToastManagerUpdateOptions<ToastData>(title = ReactNode(title))

private fun callbackUpdate(title: String, previous: ToastObject<ToastData>) =
    ToastManagerUpdateOptions(
        title = ReactNode(title),
        description = previous.title,
        data = previous.data?.let { it.copy(callbacks = it.callbacks + 1) },
    )

private fun JsErrorLike?.saveError(): String =
    toJsErrorOrNull()?.message ?: "Save failed"

private const val anchoredToastId = "toast-anchored-notice"
private const val anchorSpace = 180
private val myToastManager = Toast.createToastManager<ToastData>()

val ToastSample: Sample = Sample(
    id = "toast",
    library = Libraries.BaseUi,
    title = "Toast",
    kind = Kind.Check,
    covers = listOf(
        "Toast.Provider/Portal/Viewport/Root/Content/Title/Description/Close/Action/Arrow/Positioner (11 parts)",
        "Toast.createToastManager / Toast.useToastManager",
        "ToastManager.add / update (object and callback, manager and hook) / close(id) / close()",
        "ToastObject.data and typed promise loading, success and error handlers via manager and hook",
        "ToastObject.positionerProps.anchor / Positioner.toast / Root.toast",
        "className/style state helpers and positioning metadata",
    ),
    fileName = "ToastSample.kt",
    refs = listOf(
        Ref("Base UI Toast", "https://base-ui.com/react/components/toast"),
        Ref("docs/plans/base-ui.md", "https://github.com/karakum-team/mui-kotlin/blob/main/docs/plans/base-ui.md"),
    ),
    notes = "Show Toast offers four updates. Callbacks count changes and show the previous title. " +
            "Start a manager or hook promise, then resolve or reject it. Closing a pending toast leaves the result " +
            "visible without reopening it. Show anchored toast opens or refreshes one notification. " +
            "Confirm action records its ID. Close via manager dismisses only that toast.",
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
                ".toast-controls" { marginTop = 8.px }
                "#toast-status, .toast-data" { overflowWrap = OverflowWrap.anywhere }
                ".toast-data" {
                    fontSize = 12.px
                    margin = Margin(0.px, 0.px, 8.px)
                }
                "#toast-stack" {
                    display = Display.flex
                    alignItems = AlignItems.flexStart
                    flexWrap = FlexWrap.wrap
                    gap = 12.px
                    marginTop = 12.px
                }
                "#toast-anchor" { scrollMarginBottom = anchorSpace.px }
                ".toast-viewport:has(#toast-positioner)" { paddingTop = anchorSpace.px }
                "#toast-stack .toast-root" {
                    width = 340.px
                    maxWidth = 100.pct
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
                    zIndex = integer(1100)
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
            val operations = with(myToastManager) { listOf<Any?>(subscribe, add, update, close, promise) }
            val patch = titleUpdate("Updated")
            checks = listOf(
                Check("All eleven Toast parts are available", parts.all {
                    it != null && (jsTypeOf(it) == "function" || jsTypeOf(it) == "object")
                }),
                Check("The manager exposes all five functions", operations.all { jsTypeOf(it) == "function" }),
                Check(
                    "A title-only update contains just the title key",
                    Object.keys(patch).size == 1 && Object.hasOwn(patch, "title"),
                ),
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
            timeout = 0
            limit = 6
            ToastDemo()
        }
    },
)

private val ToastDemo = FC<Props> {
    val manager = Toast.useToastManager<ToastData>()
    val portalContainer = useRef<HTMLDivElement>()
    var actions by useState(0)
    var lastAction by useState("none")
    var managerClosed by useState("none")
    var pending by useState<PromiseWithResolvers<SaveReceipt>?>(null)
    var source by useState("none")
    var result by useState("none")
    var anchoredToast: ToastObject<ToastData>? = null
    for (item in manager.toasts) {
        if (item.positionerProps?.anchor != null) anchoredToast = item
    }

    // Keep the reserved space visible so a bottom-edge trigger doesn't flip the toast over the controls.
    val anchorElement = anchoredToast?.positionerProps?.anchor
    useLayoutEffect(anchorElement, anchoredToast?.updateKey, actions) {
        anchorElement?.scrollIntoView(ScrollIntoViewOptions(block = ScrollLogicalPosition.nearest))
    }

    fun startSave(origin: String, track: ToastManagerPromise<ToastData>) {
        val task = Promise.withResolvers<SaveReceipt>()
        pending = task
        source = origin
        result = "pending"
        val returned: Promise<SaveReceipt> = track(
            task.promise,
            ToastManagerPromiseOptions(
                loading = ToastMessage(ToastManagerUpdateOptions(
                    title = ReactNode("Save report"),
                    description = ReactNode("Saving…"),
                    data = ToastData(origin),
                )),
                success = ToastPromiseHandler { receipt -> ToastMessage("Saved ${receipt.file}") },
                error = ToastPromiseHandler { reason -> ToastMessage(reason.saveError()) },
            ),
        )
        // A dismissed toast stays closed, but the caller still receives the result or rejection.
        returned.then(
            onFulfilled = { receipt ->
                result = receipt.file
                pending = null
            },
            onRejected = { reason ->
                result = "rejected-${reason.saveError()}"
                pending = null
            },
        )
    }

    StatusLine {
        id = "toast-status"
        ariaLive = AriaLive.polite
        fields = listOf(
            "count" to manager.toasts.size,
            "actions" to actions,
            "action" to lastAction,
            "managerClosed" to managerClosed,
            "promise" to source,
            "result" to result,
        )
    }

    div {
        className = ClassName("toast-controls")
        button {
            id = ElementId("toast-manager-promise")
            type = ButtonType.button
            disabled = pending != null
            onClick = { startSave("manager", myToastManager.promise) }
            +"Start manager promise"
        }
        button {
            id = ElementId("toast-hook-promise")
            type = ButtonType.button
            disabled = pending != null
            onClick = { startSave("hook", manager.promise) }
            +"Start hook promise"
        }
        button {
            id = ElementId("toast-resolve")
            type = ButtonType.button
            disabled = pending == null
            onClick = { pending?.resolve(SaveReceipt("report.pdf")) }
            +"Resolve"
        }
        button {
            id = ElementId("toast-reject")
            type = ButtonType.button
            disabled = pending == null
            onClick = { pending?.reject(JsError("Offline")) }
            +"Reject"
        }
    }
    div {
        className = ClassName("toast-controls")
        button {
            id = ElementId("toast-show")
            type = ButtonType.button
            onClick = {
                myToastManager.add(ToastManagerAddOptions(
                    title = ReactNode("Success"),
                    description = ReactNode("Your action was completed."),
                    type = "success",
                    timeout = 0,
                    data = ToastData("manual"),
                ))
            }
            +"Show Toast"
        }
        button {
            id = ElementId("toast-close-all")
            type = ButtonType.button
            disabled = manager.toasts.size == 0
            onClick = { manager.close() }
            +"Close all"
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
        button {
            id = ElementId("toast-anchor")
            type = ButtonType.button
            onClick = { event ->
                myToastManager.add(ToastManagerAddOptions<ToastData>(
                    id = anchoredToastId,
                    title = ReactNode("Anchored notification"),
                    description = ReactNode("Confirm records this toast's ID in the status."),
                    type = "anchored",
                    positionerProps = unsafeJso<ToastManagerPositionerProps> {
                        anchor = event.currentTarget
                        positionMethod = UseAnchorPositioningPositionMethod.fixed
                        side = Side.bottom
                        align = Align.center
                        sideOffset = 12
                        collisionPadding = 12
                    },
                ))
            }
            +"Show anchored toast"
        }
    }

    // Keep the stack in the sample's flow so it cannot obscure controls on the aggregate page.
    div { ref = portalContainer }
    Toast.Portal {
        container = portalContainer
        className { ClassName("toast-portal") }
        Toast.Viewport {
            className { ClassName("toast-viewport") }
            div {
                id = ElementId("toast-stack")
                for (item in manager.toasts) {
                    if (item.positionerProps?.anchor != null) continue
                    ToastNotice {
                        key = Key(item.id)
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
    var toastObject: ToastObject<ToastData>
    var onAction: ((String) -> Unit)?
}

private val ToastNotice = FC<ToastNoticeProps> { props ->
    val manager = Toast.useToastManager<ToastData>()
    val toastObj = props.toastObject
    val toastId = toastObj.id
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
            toastObj.data?.let { data ->
                StatusLine {
                    id = "toast-data-$toastId"
                    className = ClassName("toast-data")
                    fields = listOf(
                        "source" to data.source,
                        "callbacks" to data.callbacks,
                        "updates" to toastObj.updateKey,
                    )
                }
            }
            if (toastObj.data?.source == "manual") {
                div {
                    className = ClassName("toast-updates")
                    button {
                        type = ButtonType.button
                        onClick = { myToastManager.update(toastId, titleUpdate("Manager object")) }
                        +"Update toast (object)"
                    }
                    button {
                        type = ButtonType.button
                        onClick = {
                            myToastManager.update(toastId) { previous ->
                                callbackUpdate("Manager callback", previous)
                            }
                        }
                        +"Update toast (callback)"
                    }
                    button {
                        type = ButtonType.button
                        onClick = { manager.update(toastId, titleUpdate("Hook object")) }
                        +"Hook update (object)"
                    }
                    button {
                        type = ButtonType.button
                        onClick = {
                            manager.update(toastId) { previous ->
                                callbackUpdate("Hook callback", previous)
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
