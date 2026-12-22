package karakum.mui

import java.io.File

internal fun validateBaseUiPopoverPayload(root: File, trigger: File) {
    root.requireBaseUiDeclarations(
        "export declare function PopoverRoot<Payload = unknown>(props: PopoverRoot.Props<Payload>): React.JSX.Element;",
    )
    trigger.requireBaseUiDeclarations(
        "export declare const PopoverTrigger: PopoverTrigger;",
        "export interface PopoverTrigger { <Payload>(componentProps: PopoverTriggerProps<Payload> & React.RefAttributes<HTMLElement>): React.JSX.Element; }",
        POPOVER_TRIGGER_PROPS_HEADER,
    )
}

private const val POPOVER_TRIGGER_PROPS_HEADER = "export type PopoverTriggerProps<Payload = unknown> = " +
        "NativeButtonProps & BaseUIComponentProps<'button', PopoverTriggerState> & {"

/**
 * PopoverTriggerProps is the only Popover component props declaration written as an intersection
 * type alias. The generator handles its interface equivalent, so normalize that pinned upstream
 * shape locally while retaining every native button and Popover-specific member.
 */
internal fun adaptBaseUiPopoverTrigger(content: String): String {
    val header = POPOVER_TRIGGER_PROPS_HEADER
    val start = content.indexOf(header)
    require(start >= 0 && content.indexOf(header, start + header.length) < 0) {
        "Unsupported PopoverTriggerProps declaration"
    }

    val bodyStart = start + header.length
    val end = content.indexOf("\n};", bodyStart)
    require(end >= 0) { "Unterminated PopoverTriggerProps declaration" }

    val body = content.substring(bodyStart, end)
    val expectedMembers = listOf("nativeButton", "handle", "payload", "id", "openOnHover", "delay", "closeDelay")
    val actualMembers = Regex("(?m)^  (\\w+)\\??:").findAll(body).map { it.groupValues[1] }.toList()
    require(actualMembers == expectedMembers) {
        "Unexpected PopoverTriggerProps members: $actualMembers"
    }

    val replacement = "export interface PopoverTriggerProps<Payload = unknown> " +
            "extends NativeButtonProps, BaseUIComponentProps<'button', PopoverTriggerState> {$body\n}"
    return content.replaceRange(start, end + "\n};".length, replacement)
}

/** Resolve Popover's component-specific event reason literals from the shared upstream constants. */
internal fun resolveBaseUiPopoverReasons(content: String, reasonParts: String): String {
    val declaration = Regex("""export type PopoverRootChangeEventReason = ([^;]+);""")
    return declaration.replace(content) { match ->
        resolveBaseUiReasonAlias("PopoverRootChangeEventReason", match.groupValues[1], reasonParts)
    }
}

/** Use a reason-specific base because the shared event-details stub intentionally uses String. */
internal fun adaptBaseUiPopoverChangeEventDetails(content: String): String {
    val old = "export interface PopoverRootChangeEventDetails extends BaseUIChangeEventDetails {"
    require(content.countOccurrences(old) == 1) { "Unsupported PopoverRootChangeEventDetails declaration" }
    return content.replace(old, old.replace("BaseUIChangeEventDetails", "PopoverRootChangeEventBase"))
}

private fun String.countOccurrences(value: String): Int =
    windowed(value.length).count { it == value }

internal val BASE_UI_POPOVER_CHANGE_EVENT_BASE = """
external interface PopoverRootChangeEventBase {
    var reason: PopoverRootChangeEventReason
    var event: web.events.Event
    var isCanceled: Boolean
    var isPropagationAllowed: Boolean
    var trigger: web.dom.Element?

    fun cancel()
    fun allowPropagation()
}
""".trimIndent()
