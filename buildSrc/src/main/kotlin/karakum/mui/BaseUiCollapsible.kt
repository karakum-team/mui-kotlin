package karakum.mui

import java.io.File

private const val ROOT_STATE =
    "export interface CollapsibleRootState extends Pick<UseCollapsibleRootReturnValue, 'open' | 'disabled' | 'transitionStatus'> {}"
private const val PANEL_STATE =
    "export interface CollapsiblePanelState extends CollapsibleRootState { transitionStatus: TransitionStatus; }"
private const val ROOT_IMPORT = """import type { CollapsibleRootState } from "../root/CollapsibleRoot.js";"""
private const val STATUS_IMPORT = """import type { TransitionStatus } from "../../internals/useTransitionStatus.js";"""

private val ROOT_MEMBERS = listOf("open: boolean;", "disabled: boolean;", "transitionStatus: TransitionStatus;")

internal fun validateBaseUiCollapsible(typesDir: File) {
    val collapsible = typesDir.resolve("collapsible")
    val index = collapsible.resolve("index.d.ts")
    val parts = collapsible.resolve("index.parts.d.ts")
    index.requireBaseUiDeclarations("""export * as Collapsible from "./index.parts.js";""")
    for (part in listOf("Root", "Trigger", "Panel")) {
        val path = "./${part.lowercase()}/Collapsible$part.js"
        index.requireBaseUiDeclarations("""export type * from "$path";""")
        parts.requireBaseUiDeclarations("""export { Collapsible$part as $part } from "$path";""")
    }
    collapsible.resolve("root/CollapsibleRoot.d.ts").requireBaseUiDeclarations(
        """import type { UseCollapsibleRootReturnValue } from "./useCollapsibleRoot.js";""",
        ROOT_STATE,
    )
    collapsible.resolve("trigger/CollapsibleTrigger.d.ts").requireBaseUiDeclarations(
        ROOT_IMPORT,
        "export interface CollapsibleTriggerState extends CollapsibleRootState {}",
    )
    collapsible.resolve("panel/CollapsiblePanel.d.ts").requireBaseUiDeclarations(ROOT_IMPORT, STATUS_IMPORT, PANEL_STATE)

    // Check the selected members only in the return value. Parameters also declares disabled.
    val hook = collapsible.resolve("root/useCollapsibleRoot.d.ts")
    val header = "export interface UseCollapsibleRootReturnValue {"
    hook.requireBaseUiDeclarations(STATUS_IMPORT, header)
    val tokens = baseUiDeclarationTokens(hook.readText())
    val prefix = baseUiDeclarationTokens(header)
    val start = tokens.windowed(prefix.size).indexOfFirst { it == prefix } + prefix.size
    val members = buildList {
        add(";") // Require a member boundary even when the selected field comes first.
        var depth = 1
        for (token in tokens.drop(start)) {
            when (token) {
                "{" -> depth++
                "}" -> if (--depth == 0) break
            }
            if (depth == 1) add(token)
        }
        require(depth == 0) { "Unclosed UseCollapsibleRootReturnValue declaration" }
    }
    for (member in ROOT_MEMBERS) {
        val expected = baseUiDeclarationTokens("; $member")
        require(members.windowed(expected.size).count { it == expected } == 1) {
            "Unsupported UseCollapsibleRootReturnValue member: $member"
        }
    }
}

/** Project the checked Pick before parent conversion and inherit Panel's identical property once. */
internal fun adaptBaseUiCollapsiblePart(content: String, declaredName: String): String {
    val (expected, replacement) = when (declaredName) {
        "CollapsibleRoot" -> ROOT_STATE to
                "export interface CollapsibleRootState {\n  ${ROOT_MEMBERS.joinToString("\n  ")}\n}"
        "CollapsiblePanel" -> PANEL_STATE to "export interface CollapsiblePanelState extends CollapsibleRootState {}"
        else -> return content
    }
    val pattern = Regex("""^export interface ${declaredName}State\b[^{}]*\{[^{}]*}""", RegexOption.MULTILINE)
    val state = pattern.findAll(content).singleOrNull()
    require(state != null && baseUiDeclarationTokens(state.value) == baseUiDeclarationTokens(expected)) {
        "Unsupported ${declaredName}State declaration"
    }
    return content.replaceRange(state.range, replacement)
}
