package karakum.mui

import java.io.File

/** Resolve PreviewCard's public change-reason alias from the pinned shared upstream constants. */
internal fun resolveBaseUiPreviewCardReasons(content: String, reasonParts: String): String {
    val declaration = Regex("""export type PreviewCardRootChangeEventReason = ([^;]+);""")
    val matches = declaration.findAll(content).toList()
    if (matches.isEmpty()) return content
    require(matches.size == 1) { "Expected one PreviewCardRootChangeEventReason declaration, found ${matches.size}" }
    return declaration.replace(content) { match ->
        resolveBaseUiReasonAlias("PreviewCardRootChangeEventReason", match.groupValues[1], reasonParts)
    }
}

/** Point the generated PreviewCard event details at the reason-specific base instead of the shared String stub. */
internal fun adaptBaseUiPreviewCardChangeEventDetails(content: String): String {
    val old = "export interface PreviewCardRootChangeEventDetails extends BaseUIChangeEventDetails {"
    require(content.countOccurrences(old) == 1) { "Unsupported PreviewCardRootChangeEventDetails declaration" }
    return content.replace(old, old.replace("BaseUIChangeEventDetails", "PreviewCardRootChangeEventBase"))
}

private fun String.countOccurrences(value: String): Int =
    windowed(value.length).count { it == value }

internal fun validateBaseUiPreviewCardPayload(root: File, trigger: File) {
    root.requireBaseUiDeclarations(
        "export declare const PreviewCardRoot: <Payload>(props: PreviewCardRoot.Props<Payload>) => React.JSX.Element;",
    )
    trigger.requireBaseUiDeclarations(
        "export declare const PreviewCardTrigger: PreviewCardTrigger;",
        "export interface PreviewCardTrigger { <Payload>(componentProps: PreviewCardTrigger.Props<Payload> & React.RefAttributes<HTMLElement>): React.JSX.Element; }",
        "export interface PreviewCardTriggerProps<Payload = unknown> extends BaseUIComponentProps<'a', PreviewCardTriggerState, React.ComponentPropsWithRef<'a'>> {",
    )
}

internal val BASE_UI_PREVIEW_CARD_KNOWN_TYPES = baseUiPopupKnownTypes("PreviewCard") + mapOf(
    "React.RefObject<PreviewCardRootActions | null>" to "react.RefObject<PreviewCardRootActions>",
)

internal val BASE_UI_PREVIEW_CARD_CHANGE_EVENT_BASE = """
external interface PreviewCardRootChangeEventBase {
    var reason: PreviewCardRootChangeEventReason
    var event: web.events.Event
    var isCanceled: Boolean
    var isPropagationAllowed: Boolean
    var trigger: web.dom.Element?

    fun cancel()
    fun allowPropagation()
}
""".trimIndent()
