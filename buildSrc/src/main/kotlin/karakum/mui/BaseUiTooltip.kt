package karakum.mui

import java.io.File

/** Resolve Tooltip's component-specific event reason literals from the shared upstream constants. */
internal fun resolveBaseUiTooltipReasons(content: String, reasonParts: String): String {
    val declaration = Regex("""export type TooltipRootChangeEventReason = ([^;]+);""")
    return declaration.replace(content) { match ->
        resolveBaseUiReasonAlias("TooltipRootChangeEventReason", match.groupValues[1], reasonParts)
    }
}

/** Use a reason-specific base because the shared event-details stub intentionally uses String. */
internal fun adaptBaseUiTooltipChangeEventDetails(content: String): String {
    val header = Regex(
        """export interface TooltipRootChangeEventDetails extends BaseUIChangeEventDetails(?:<[^>]+>)? \{""",
    )
    require(header.findAll(content).count() == 1) {
        "Unsupported TooltipRootChangeEventDetails declaration"
    }
    return header.replace(content, "export interface TooltipRootChangeEventDetails extends TooltipRootChangeEventBase {")
}

internal fun validateBaseUiTooltipPayload(root: File, trigger: File) {
    root.requireBaseUiDeclarations(
        "export declare const TooltipRoot: <Payload>(props: TooltipRoot.Props<Payload>) => React.JSX.Element;",
    )
    trigger.requireBaseUiDeclarations(
        "export declare const TooltipTrigger: TooltipTrigger;",
        "export interface TooltipTrigger { <Payload>(componentProps: TooltipTrigger.Props<Payload> & React.RefAttributes<HTMLElement>): React.JSX.Element; }",
        "export interface TooltipTriggerProps<Payload = unknown> extends BaseUIComponentProps<'button', TooltipTriggerState> {",
    )
}

internal val BASE_UI_TOOLTIP_KNOWN_TYPES = baseUiPopupKnownTypes("Tooltip") + mapOf(
    "React.RefObject<TooltipRootActions | null>" to "react.RefObject<TooltipRootActions>",
    "'none' | 'x' | 'y' | 'both'" to "TooltipTrackCursorAxis",
)

internal val BASE_UI_TOOLTIP_TRACK_CURSOR_AXIS =
    convertUnion("TooltipTrackCursorAxis = 'none' | 'x' | 'y' | 'both'")!!

internal val BASE_UI_TOOLTIP_CHANGE_EVENT_BASE = """
external interface TooltipRootChangeEventBase {
    var reason: TooltipRootChangeEventReason
    var event: web.events.Event
    var isCanceled: Boolean
    var isPropagationAllowed: Boolean
    var trigger: web.dom.Element?

    fun cancel()
    fun allowPropagation()
}
""".trimIndent()
