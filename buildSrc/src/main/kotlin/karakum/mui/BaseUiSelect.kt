package karakum.mui

/**
 * Select's conditional input/output aliases depend on the *value* of `multiple`, which a Kotlin
 * Boolean property cannot express. Keep upstream's common props and emit the two mode receivers
 * separately. Validate every member involved in that split before changing its spelling.
 */
internal fun adaptBaseUiSelectRoot(content: String, reasonParts: String): String {
    var result = content
    val declarations = listOf(
        "export declare function SelectRoot<Value, Multiple extends boolean | undefined = false>(props: SelectRoot.Props<Value, Multiple>): React.JSX.Element;",
        "type SelectInputValue<Value, Multiple extends boolean | undefined> = Multiple extends true ? readonly Value[] : Value;",
        "type SelectOutputValue<Value, Multiple extends boolean | undefined> = Multiple extends true ? Value[] : Value;",
        "type Props<Value, Multiple extends boolean | undefined = false> = SelectRootProps<Value, Multiple>;",
        "export type SelectRootChangeEventDetails = BaseUIChangeEventDetails<SelectRootChangeEventReason>;",
    )
    for (declaration in declarations)
        requireSelectDeclaration(result, declaration)

    val header = "export interface SelectRootProps<Value, Multiple extends boolean | undefined = false> {"
    requireSelectDeclaration(result, header)
    val root = Regex("(?m)^${Regex.escape(header)}\\n([\\s\\S]*?)^}").find(result)
        ?: error("Unsupported SelectRootProps body")
    val body = root.groupValues[1]
    for (declaration in SELECT_ROOT_TYPED_MEMBERS)
        requireSelectDeclaration(body, declaration)
    requireSelectDeclaration(
        result,
        "export type SelectRootOpenChangeEventDetails = SelectRootChangeEventDetails & {",
    )
    val openDetails = Regex("export type SelectRootOpenChangeEventDetails = SelectRootChangeEventDetails & \\{([\\s\\S]*?)\\n};")
        .find(result)?.groupValues?.get(1) ?: error("Unsupported SelectRootOpenChangeEventDetails")
    requireSelectDeclaration(openDetails, "preventUnmountOnClose: () => void;")

    var common = body
    for (name in listOf("multiple", "defaultValue", "value", "onValueChange")) {
        val member = Regex("(?m)^(?:  /\\*\\*(?:(?!\\*/)[\\s\\S])*\\*/\\n)?  $name\\??: [^\\n]+;\\n?")
        require(member.findAll(common).count() == 1) { "Unsupported SelectRootProps.$name" }
        common = member.replace(common, "")
    }
    result = result.replaceRange(root.range, "export interface SelectRootCommonProps<Value = unknown> {\n$common}")

    val reason = Regex("export type SelectRootChangeEventReason = ([^;]+);")
    require(reason.findAll(result).count() == 1) { "Missing SelectRootChangeEventReason" }
    return reason.replace(result) { match ->
        resolveBaseUiReasonAlias("SelectRootChangeEventReason", match.groupValues[1], reasonParts)
    }
}

private fun requireSelectDeclaration(content: String, declaration: String) {
    val first = content.indexOf(declaration)
    require(first >= 0 && content.lastIndexOf(declaration) == first) {
        "Unsupported Select declaration: $declaration"
    }
}

private val SELECT_ROOT_TYPED_MEMBERS = listOf(
    "multiple?: Multiple | undefined;",
    "defaultValue?: SelectInputValue<Value, Multiple> | null | undefined;",
    "value?: SelectInputValue<Value, Multiple> | null | undefined;",
    "onValueChange?: ((value: SelectOutputValue<Value, Multiple> | (Multiple extends true ? never : null), eventDetails: SelectRootChangeEventDetails) => void) | undefined;",
    "onOpenChange?: ((open: boolean, eventDetails: SelectRootOpenChangeEventDetails) => void) | undefined;",
    "onOpenChangeComplete?: ((open: boolean) => void) | undefined;",
    "itemToStringLabel?: ((itemValue: Value) => string) | undefined;",
    "itemToStringValue?: ((itemValue: Value) => string) | undefined;",
    "isItemEqualToValue?: ((itemValue: Value, value: Value) => boolean) | undefined;",
    "actionsRef?: React.RefObject<SelectRootActions | null> | undefined;",
    "items?: Record<string, React.ReactNode> | ReadonlyArray<{\n    label: React.ReactNode;\n    value: any;\n  }> | ReadonlyArray<Group<any>> | undefined;",
)

/** A reason-specific base keeps the public event union instead of the shared stub's String. */
internal fun adaptBaseUiSelectChangeEventDetails(content: String): String {
    val declaration = "export interface SelectRootChangeEventDetails extends BaseUIChangeEventDetails {"
    requireSelectDeclaration(content, declaration)
    return content.replace(declaration, declaration.replace("BaseUIChangeEventDetails", "SelectRootChangeEventBase"))
}

internal val BASE_UI_SELECT_KNOWN_TYPES = mapOf(
    "React.RefObject<SelectRootActions | null>" to "react.RefObject<SelectRootActions>",
    "Side | 'none'" to "SelectSide",
    "Value" to "Value",
    // Both selected-value states are required TS `any`, which includes null when cleared.
    "any" to "Any?",
)

/** Build the extended state side from the same upstream literals as the shared Side union. */
internal fun baseUiSelectSide(anchorPositioning: String): String {
    val sides = Regex("(?m)^export type Side = ([^;]+);").findAll(anchorPositioning).toList()
    require(sides.size == 1) { "Expected one upstream Side declaration for SelectSide" }
    val union = sides.single().groupValues[1]
    require(union.split('|').all { Regex("'[^']+'").matches(it.trim()) }) { "Unsupported Select Side: $union" }
    return requireNotNull(convertUnion("SelectSide = $union | 'none'"))
}

internal val BASE_UI_SELECT_CHANGE_EVENT_BASE = """
external interface SelectRootChangeEventBase {
    var reason: SelectRootChangeEventReason
    var event: web.events.Event
    var isCanceled: Boolean
    var isPropagationAllowed: Boolean
    var trigger: web.dom.Element?

    fun cancel()
    fun allowPropagation()
}
""".trimIndent()

internal val BASE_UI_SELECT_ROOT_TYPES = """
/**
 * Common props accepted by the public [Select.Root] component reference.
 * Use [Select.Root] or [Select.MultipleRoot] with a value type to select a mode in the React DSL,
 * or [Select.createRoot] / [Select.createMultipleRoot] for standalone elements.
 */
sealed external interface SelectRootProps<Value> : SelectRootCommonProps<Value>

external interface SelectSingleRootProps<Value> : SelectRootCommonProps<Value> {
    var value: Value?
    var defaultValue: Value?
    var onValueChange: ((value: Value?, eventDetails: SelectRootChangeEventDetails) -> Unit)?
}

external interface SelectMultipleRootProps<Value> : SelectRootCommonProps<Value> {
    var value: js.array.ReadonlyArray<Value>?
    var defaultValue: js.array.ReadonlyArray<Value>?
    var onValueChange: ((value: js.array.ReadonlyArray<Value>, eventDetails: SelectRootChangeEventDetails) -> Unit)?
}

@PublishedApi
internal external interface SelectSingleRootInternalProps<Value> : SelectRootProps<Value>, SelectSingleRootProps<Value> {
    var multiple: Boolean
}

@PublishedApi
internal external interface SelectMultipleRootInternalProps<Value> : SelectRootProps<Value>, SelectMultipleRootProps<Value> {
    var multiple: Boolean
}

/** An item label entry. Upstream deliberately accepts any value, independently of the root's type. */
@JsPlainObject
external interface SelectRootItem {
    val label: react.ReactNode?
    val value: Any?
}

/** A group can carry additional fields; upstream reads its items as an array of arbitrary values. */
@JsPlainObject
external interface SelectRootItemGroup {
    val items: js.array.ReadonlyArray<Any?>
}
""".trimIndent()

internal val BASE_UI_SELECT_ROOT_HELPERS = """
/** Render single selection. The mode is written after [block], including any props spread. */
context(builder: react.ChildrenBuilder)
inline fun <Value> Select.Root(crossinline block: SelectSingleRootProps<Value>.() -> Unit) {
    with(builder) {
        Root<SelectSingleRootInternalProps<Value>> {
            block()
            multiple = false
        }
    }
}

/** Render multiple selection. The mode is written after [block], including any props spread. */
context(builder: react.ChildrenBuilder)
inline fun <Value> Select.MultipleRoot(crossinline block: SelectMultipleRootProps<Value>.() -> Unit) {
    with(builder) {
        Root<SelectMultipleRootInternalProps<Value>> {
            block()
            multiple = true
        }
    }
}

/** Create a standalone single-selection element with its mode fixed after [block]. */
fun <Value> Select.createRoot(
    block: SelectSingleRootProps<Value>.() -> Unit,
): react.ReactElement<out SelectSingleRootProps<Value>> =
    Root.create<SelectSingleRootInternalProps<Value>> {
        block()
        multiple = false
    }

/** Create a standalone multiple-selection element with its mode fixed after [block]. */
fun <Value> Select.createMultipleRoot(
    block: SelectMultipleRootProps<Value>.() -> Unit,
): react.ReactElement<out SelectMultipleRootProps<Value>> =
    Root.create<SelectMultipleRootInternalProps<Value>> {
        block()
        multiple = true
    }

/** Supply labels indexed by serialized values. */
fun <Value> SelectRootCommonProps<Value>.items(value: ReadonlyRecord<String, react.ReactNode>) {
    items = value
}

/** Supply a flat list of value/label entries. */
fun <Value> SelectRootCommonProps<Value>.items(value: js.array.ReadonlyArray<SelectRootItem>) {
    items = value
}

/** Supply groups of entries. Group metadata can be added through ordinary JS object properties. */
fun <Value> SelectRootCommonProps<Value>.groupedItems(value: js.array.ReadonlyArray<SelectRootItemGroup>) {
    items = value
}
""".trimIndent()
