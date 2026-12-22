package karakum.mui

import java.io.File

internal fun validateBaseUiAlertDialogPayload(root: File, trigger: File) {
    root.requireBaseUiDeclarations(
        "export declare function AlertDialogRoot<Payload>(props: AlertDialogRoot.Props<Payload>): React.JSX.Element;",
        "export interface AlertDialogRootProps<Payload = unknown> extends Omit<DialogRoot.Props<Payload>, 'modal' | 'disablePointerDismissal' | 'onOpenChange' | 'actionsRef' | 'handle'> {",
    )
    trigger.requireBaseUiDeclarations(
        "export declare const AlertDialogTrigger: AlertDialogTrigger;",
        "export interface AlertDialogTrigger { <Payload>(componentProps: AlertDialogTriggerProps<Payload>): React.JSX.Element; }",
        "export interface AlertDialogTriggerProps<Payload = unknown> extends Omit<DialogTriggerProps<Payload>, 'handle'> {",
        "export interface AlertDialogTriggerState extends DialogTriggerState {}",
    )
}

/**
 * AlertDialogRoot omits DialogRoot's dismissal policy and replaces three members. Inheriting the
 * generated DialogRootProps would restore the omitted policy. Copy its remaining upstream members
 * instead, keeping the adaptation local until the general utility-type work can model Omit.
 */
internal fun adaptBaseUiAlertDialogRoot(content: String, dialogRoot: String): String {
    val header = requireNotNull(ALERT_DIALOG_ROOT_HEADER.findAll(content).singleOrNull()) {
        "Unsupported AlertDialogRootProps declaration"
    }
    val omitted = header.groupValues[1].split('|').map { it.trim().removeSurrounding("'") }.toSet()
    require(omitted == setOf("modal", "disablePointerDismissal", "onOpenChange", "actionsRef", "handle")) {
        "Unexpected AlertDialogRootProps omitted members: $omitted"
    }

    val parent = requireNotNull(DIALOG_ROOT_PROPS.findAll(dialogRoot).singleOrNull()) {
        "Unsupported DialogRootProps declaration"
    }
    val inherited = inheritedDialogMembers("DialogRootProps", parent.groupValues[1], omitted)
    return content.replaceRange(header.range, "export interface AlertDialogRootProps<Payload = unknown> {\n$inherited")
}

/** Copy the Omit remainder so a Dialog parent cannot widen AlertDialog's writable handle. */
internal fun adaptBaseUiAlertDialogTrigger(content: String, dialogTrigger: String): String {
    val header = requireNotNull(ALERT_DIALOG_TRIGGER_HEADER.findAll(content).singleOrNull()) {
        "Unsupported AlertDialogTriggerProps parent"
    }
    val parent = requireNotNull(DIALOG_TRIGGER_PROPS.findAll(dialogTrigger).singleOrNull()) {
        "Unsupported DialogTriggerProps declaration"
    }
    val body = parent.groupValues[2]
    require(baseUiDeclarationTokens(body) == baseUiDeclarationTokens(DIALOG_TRIGGER_MEMBERS)) {
        "Unsupported DialogTriggerProps members"
    }
    val ownBody = content.substring(header.range.last + 1).substringBefore("\n}")
    require(baseUiDeclarationTokens(ownBody) == baseUiDeclarationTokens("handle?: AlertDialogHandle<Payload> | undefined;")) {
        "Unsupported AlertDialogTriggerProps members"
    }
    val inherited = inheritedDialogMembers("DialogTriggerProps", body, setOf("handle"))
    val replacement = "export interface AlertDialogTriggerProps<Payload = unknown> " +
            "extends ${parent.groupValues[1]} {\n$inherited"
    return content.replaceRange(header.range, replacement)
}

private fun inheritedDialogMembers(props: String, body: String, omitted: Set<String>): String {
    val members = DIALOG_PROP_MEMBER.findAll(body).toList()
    require(DIALOG_PROP_MEMBER.replace(body, "").isBlank()) { "Unsupported $props member" }
    val names = members.map { it.groupValues[1] }
    require(names.distinct().size == names.size && names.containsAll(omitted)) {
        "Missing or duplicate $props members: $names"
    }
    return members.filter { it.groupValues[1] !in omitted }.joinToString("") { it.value }
}

/** Keep the public shared-part aliases and root actions alias, without duplicating Dialog types. */
internal fun baseUiAlertDialogTypeAliases(
    module: BaseUiModule,
    declaredTypes: Set<String>,
    aliases: Map<String, String>,
): String {
    require(module.id == "alert-dialog")
    val root = module.parts.single { it.declaredName == "AlertDialogRoot" }.file
    val index = root.parentFile.parentFile.resolve("index.d.ts")
    val exports = ALERT_DIALOG_TYPE_EXPORT.findAll(index.readText()).flatMap { export ->
        val source = index.parentFile.resolve(export.groupValues[2].removeSuffix(".js") + ".d.ts").normalize()
        require(module.parts.any { it.file == source }) { "AlertDialog alias source is not a shared part: $source" }
        export.groupValues[1].split(',').map { binding ->
            val match = requireNotNull(ALERT_DIALOG_TYPE_BINDING.matchEntire(binding.trim())) {
                "Unsupported AlertDialog type export: $binding"
            }
            match.groupValues[2] to match.groupValues[1]
        }
    }.toList()
    val actions = requireNotNull(ALERT_DIALOG_ACTIONS_ALIAS.find(root.readText())) {
        "Missing AlertDialogRootActions alias"
    }
    val actionTarget = actions.groupValues[1].let { aliases[it] ?: it }
    val all = exports + ("AlertDialogRootActions" to actionTarget)
    require(all.map { it.first }.distinct().size == all.size) { "Duplicate AlertDialog type aliases" }
    return all.joinToString("\n\n") { (name, target) ->
        require(target in declaredTypes && name !in declaredTypes) { "Invalid AlertDialog alias: $name = $target" }
        "typealias $name = $target"
    }
}

private val ALERT_DIALOG_ROOT_HEADER = Regex(
    """^export interface AlertDialogRootProps<Payload = unknown> extends Omit<DialogRoot\.Props<Payload>, ([^\n]+)> \{\n""",
    RegexOption.MULTILINE,
)
private val ALERT_DIALOG_TRIGGER_HEADER = Regex(
    """^export interface AlertDialogTriggerProps<Payload = unknown> extends Omit<DialogTriggerProps<Payload>, 'handle'> \{\n""",
    RegexOption.MULTILINE,
)
private val DIALOG_TRIGGER_PROPS = Regex(
    """^export interface DialogTriggerProps<Payload = unknown> extends (NativeButtonProps, BaseUIComponentProps<'button', DialogTriggerState>) \{\n([\s\S]*?)^}""",
    RegexOption.MULTILINE,
)
private const val DIALOG_TRIGGER_MEMBERS = """
handle?: DialogHandle<Payload> | undefined;
payload?: Payload | undefined;
id?: string | undefined;
"""
private val DIALOG_ROOT_PROPS = Regex(
    """^export interface DialogRootProps<Payload = unknown> \{\n([\s\S]*?)^}""",
    RegexOption.MULTILINE,
)
// Every current props member occupies one line, preceded by an optional JSDoc block. Refuse an
// unfamiliar member shape rather than silently losing it while selecting the Omit remainder.
private val DIALOG_PROP_MEMBER = Regex(
    """^(?:  /\*\*(?:(?!\*/)[\s\S])*\*/\n)?  (\w+)\??: [^\n]+;\n?""",
    RegexOption.MULTILINE,
)
private val ALERT_DIALOG_TYPE_EXPORT = Regex("""^export type \{([^}]+)} from "([^"]+)";""", RegexOption.MULTILINE)
private val ALERT_DIALOG_TYPE_BINDING = Regex("""(\w+) as (\w+)""")
private val ALERT_DIALOG_ACTIONS_ALIAS = Regex("""^export type AlertDialogRootActions = ([\w.]+);$""", RegexOption.MULTILINE)
