package karakum.mui

import java.io.File

internal data class ConversionResult(
    val main: String,
    val extensions: List<String>,
)

internal fun convertClasses(
    classesName: String,
    definitionFile: File,
    // Class-name keys of the OTHER classes interfaces the same pass emits, by interface name. Two jobs,
    // both needing exactly this data:
    //
    //  - the `extends` gate. MUI-X spells the three PickersTextField input variants as
    //    `export interface PickersOutlinedInputClasses extends PickersInputBaseClasses { notchedOutline }`
    //    — a bare identifier naming a sibling this pass also emits, so it can survive as a real Kotlin
    //    supertype and the child keeps the base's 15 class keys. x-tree-view's
    //    `extends Omit<TreeViewClasses, '…'>` is not a bare identifier and `TreeViewClasses` lives under
    //    `internals/`, outside this pass — that one is flattened instead, see [flattenOmittedParent].
    //    Opt-in prevents an unsupported parent from leaking into the classes declarations.
    //  - `override`. `PickersOutlinedInputClasses` RE-declares `notchedOutline`, which the base already
    //    has; without `override` Kotlin reports VIRTUAL_MEMBER_HIDDEN.
    //
    // A flat set per parent is exact: no generated `*Classes` interface declares a grandparent
    // (`PickersInputBaseClasses` itself has no `extends`), so there is nothing to close over transitively.
    siblings: Map<String, Set<String>> = emptyMap(),
): String {
    val content = definitionFile.readText()
        .replace("\r\n", "\n")

    val declaration = findClassesDeclaration(classesName, content) { it in siblings }
    val parent = declaration.parent

    // `extends Omit<Base, 'k' | …>` cannot be a Kotlin supertype, but every key it keeps names a class of the
    // runtime object — `generateUtilityClasses('MuiRichTreeView', ['root', 'item', …])` lists exactly them — so
    // the base's keys are flattened into the child rather than dropped along with the parent.
    val source = sequenceOf(
        declaration.omittedParent?.let { flattenOmittedParent(it, definitionFile, content, declaration.source) },
        declaration.source.takeIf { it.isNotEmpty() },
    ).filterNotNull().joinToString("\n")

    if (source.isEmpty()) {
        // A parent that passed the gate is a generated sibling, so it is kept even when the child adds
        // nothing of its own — there the inheritance IS the whole declaration.
        if (parent != null) {
            return "@JsPlainObject" +
                    "\n" +
                    "external interface $classesName : $parent\n" +
                    "\n" +
                    "external val ${classesName.replaceFirstChar(Char::lowercase)}: $classesName\n"
        }

        // An `extends` this pass could neither keep (not a sibling) nor flatten (not an `Omit<…>` of an
        // importable base) and no keys of its own: emit an empty marker so `classes` typing resolves.
        if ("export interface $classesName extends " in content) {
            return "@JsPlainObject" +
                    "\n" +
                    "external interface $classesName\n" +
                    "\n" +
                    "external val ${classesName.replaceFirstChar(Char::lowercase)}: $classesName\n"
        }
        check(classesName == "ContainerClasses" || classesName == "StackClasses")
        return "typealias $classesName = mui.system.$classesName"
    }

    val supertype = if (parent != null) " : $parent" else ""
    val inherited = parent?.let { siblings.getValue(it) }.orEmpty()

    return "@JsPlainObject" +
            "\n" +
            "external interface $classesName$supertype {\n${getClassesContent(source, inherited)}\n}\n" +
            "\n" +
            "external val ${classesName.replaceFirstChar(Char::lowercase)}: $classesName\n"
}

/**
 * The class-name keys `classesName` declares in its OWN body, read without converting anything.
 *
 * [convertClasses] needs this about a *potential supertype* before it writes the child: which keys the
 * parent owns is what decides which of the child's re-declarations need `override`. Built on the same
 * [classMemberName] normalization as the emit path so the two cannot disagree.
 */
internal fun classesMemberNames(
    classesName: String,
    definitionFile: File,
): Set<String> {
    val content = definitionFile.readText()
        .replace("\r\n", "\n")

    // Any parent is accepted here: the caller wants this interface's own keys, and whether the parent
    // survives into the emitted Kotlin is [convertClasses]' decision, not this one's.
    return classesEntries(findClassesDeclaration(classesName, content) { true }.source)
        .map { it.key }
        .toSet()
}

private class ClassesDeclaration(
    val parent: String?,
    val omittedParent: OmittedParent?,
    val source: String,
)

/** `extends Omit<Base, 'k' | …>`: the base interface's name and the keys the child does not take. */
private class OmittedParent(
    val base: String,
    val keys: Set<String>,
)

/**
 * `classesName`'s accepted parent (or null), the `Omit<…>` clause it extends (or null), and its declaration body
 * (or `""` when it has none).
 *
 * Only a bare identifier accepted by the caller survives as a parent. Extract the body independently:
 * rejecting `Omit<TreeViewClasses, '…'>` must not discard the child's own `itemLoader` class key.
 *
 * The body is cut at the end of the match rather than by rebuilding the header as a literal string. That
 * matters: the pattern tolerates whitespace the literal would not (`extends Y  {`, or the brace on the
 * next line), and reconstructing it would let a matched parent pair with an unfindable body — silently
 * emitting the child with none of its own keys.
 */
private fun findClassesDeclaration(
    classesName: String,
    content: String,
    acceptParent: (String) -> Boolean,
): ClassesDeclaration {
    val declaration = Regex("""export interface ${Regex.escape(classesName)}(?: extends ([^{]+?))?\s*\{(\}|\n)""")
        .find(content)

    val extends = declaration?.groupValues?.get(1)?.trim()?.takeIf { it.isNotEmpty() }

    val parent = extends
        ?.takeIf { it.matches(Regex("""\w+""")) && acceptParent(it) }

    val omittedParent = extends
        ?.let { OMIT_PARENT.matchEntire(it) }
        ?.let { match ->
            OmittedParent(
                base = match.groupValues[1],
                keys = OMITTED_KEY.findAll(match.groupValues[2]).map { it.groupValues[1] }.toSet(),
            )
        }

    // `X {}` is declared with nothing in it; after `X {\n` the body runs to the closing brace. Callers
    // distinguish "no such interface" from "no members" by the parent, not by the body, so both are
    // reported the same way.
    val source = declaration
        ?.takeIf { it.groupValues[2] == "\n" }
        ?.let { content.substring(it.range.last + 1) }
        ?.takeUnless { it.trimStart().startsWith("}") }
        .orEmpty()

    return ClassesDeclaration(parent, omittedParent, source)
}

private val OMIT_PARENT = Regex("""Omit<\s*(\w+)\s*,\s*((?:'[^']+'\s*\|?\s*)+)>""")
private val OMITTED_KEY = Regex("""'([^']+)'""")

/**
 * The member lines of the `Omit<…>` base that the child keeps: those neither omitted nor re-declared by the child
 * (the child's own line wins, as it does in TypeScript), each with its comment. The base is read where upstream
 * declares it, through the classes file's own `import type { Base } from "…"`.
 *
 * Fails rather than falls back: a base that cannot be found would otherwise silently shrink the child to its own
 * keys, which is precisely the gap this closes.
 */
private fun flattenOmittedParent(
    omitted: OmittedParent,
    definitionFile: File,
    content: String,
    childSource: String,
): String {
    val importPath = Regex("""import type \{([^}]*)\} from "([^"]+)";""")
        .findAll(content)
        .firstOrNull { match -> match.groupValues[1].split(",").any { it.trim() == omitted.base } }
        ?.groupValues?.get(2)
        ?: error("${definitionFile.path} extends Omit<${omitted.base}, …> but does not import ${omitted.base}")
    val baseFile = definitionFile.parentFile.resolve(importPath.removeSuffix(".js") + ".d.ts")
    check(baseFile.exists()) { "${omitted.base} was not found at ${baseFile.path}" }

    val baseContent = baseFile.readText().replace("\r\n", "\n")
    val base = findClassesDeclaration(omitted.base, baseContent) { true }
    check(base.source.isNotEmpty()) { "${omitted.base} in ${baseFile.path} declares no class keys" }

    val ownKeys = classesEntries(childSource).map { it.key }.toSet()

    return classesEntries(base.source)
        .filter { it.key !in omitted.keys && it.key !in ownKeys }
        .joinToString("\n") { it.lines }
}

private class ClassesEntry(
    val key: String,
    val lines: String,
)

/** The body's member declarations, each together with the comment lines directly above it. */
private fun classesEntries(
    source: String,
): List<ClassesEntry> {
    val entries = mutableListOf<ClassesEntry>()
    val pending = mutableListOf<String>()

    for (line in source.substringBefore("\n}\n").lines()) {
        val key = classMemberName(line.trim())
        if (key == null) {
            if (line.isNotBlank()) pending += line
        } else {
            entries += ClassesEntry(key, (pending + line).joinToString("\n"))
            pending.clear()
        }
    }

    return entries
}

internal fun convertInlineClasses(
    classesName: String,
    source: String,
): String {
    // v7 adds JSDoc inside inline `classes` object literals (e.g. TreeItemContent). Strip them so
    // only `name: string;` lines reach getClassesContent; otherwise the doc text leaks verbatim.
    val stripped = source
        .replace(Regex("""/\*\*.*?\*/""", RegexOption.DOT_MATCHES_ALL), "")
        .replace(Regex("""\n\s*\n"""), "\n")
    return "interface $classesName \n${getClassesContent(stripped)}"
}

private fun getClassesContent(
    source: String,
    // Member names the supertype already declares. MUI-X re-states some of them in the child
    // (`PickersOutlinedInputClasses` restates `notchedOutline`), and Kotlin needs an explicit `override`
    // there. Applied in both branches below so a quoted, dashed key cannot silently skip the rule.
    inherited: Set<String> = emptySet(),
): String = source
    .substringBefore("\n}\n")
    .trimIndent()
    .splitToSequence("\n")
    .map { line ->
        // Not a member declaration (JSDoc, blank line) — pass through verbatim.
        val name = classMemberName(line) ?: return@map line
        val modifier = if (name in inherited) "override " else ""
        val declared = line.removeSuffix(": string;").removeSuffix("?")
        if (declared.startsWith("'")) {
            "@JsName(\"${declared.removeSurrounding("'")}\")\n${modifier}val $name: ClassName"
        } else {
            "${modifier}val $name: ClassName"
        }
    }
    .joinToString("\n")

/**
 * The Kotlin member name a `name: string;` line yields, or null when the line is not a member
 * declaration at all. Quoted dashed keys (`'slideEnter-left': string;`) are camel-cased — the emit side
 * pairs that with a `@JsName` carrying the original.
 */
private fun classMemberName(
    line: String,
): String? {
    val declared = line.removeSuffix(": string;").removeSuffix("?")
    if (declared == line)
        return null

    if (!declared.startsWith("'"))
        return declared

    return declared.removeSurrounding("'")
        .split("-")
        .mapIndexed { i, s ->
            val part = if (i == 0) s else s.replaceFirstChar { it.uppercaseChar() }
            if (i == 0) part.dropWhile { !it.isLetter() && it != '_' } else part
        }
        .joinToString("")
}

internal fun convertDefinitions(
    definitionFile: File,
    // When true, emit only the type declarations (interfaces / type aliases) and skip component `val`s.
    // Used for type-only source files (e.g. MUI-X v9 `internals/…`, `validation/…`) generated solely to
    // restore inheritance — their `declare const X: Validator/Context/Memo<…>` would emit broken vals.
    typesOnly: Boolean = false,
    // Applied to the raw `.d.ts` text before any of the shared adaptation below. Used by the Base UI
    // target to flatten its `Component.Part.Props` namespace aliases, which no `@mui/*` package has —
    // keeping it a parameter avoids touching the MUI conversion path (45 `@mui` files also declare
    // namespaces, of a different shape).
    preprocess: ((String) -> String)? = null,
    // Whether an interface with an empty body keeps the parents it declares. Off for `@mui/*`, where
    // those parents are usually internal types that were never generated; on for Base UI, where they are
    // generated siblings and dropping them costs the declaration everything it has. See
    // [findAdditionalProps].
    keepEmptyBodyParents: Boolean = false,
    // See [kotlinType]. Threaded down to every member conversion this file drives.
    knownTypes: Map<String, String> = emptyMap(),
    // See [adaptRawContent].
    collapseMemberValueObjects: Boolean = false,
    // Base UI declares required properties whose value can be undefined; other targets keep their
    // existing optional-member policy. Applied to parsed properties, after literal-union extraction.
    nullableUndefined: Boolean = false,
    // Which of the file's interfaces are emitted with `@JsPlainObject`, by name. Opt-in per target because the
    // compiler plugin wants the whole closure annotated — every supertype and every subtype of an annotated
    // interface — and nothing that extends `react.Props` qualifies (it is not a marker interface). Only a closed
    // family without `Props` in it is therefore safe to annotate; see `generate` for the tree-view one.
    jsPlainObject: (String) -> Boolean = { false },
): ConversionResult {
    // MUI v6 sometimes uses `Component/index.d.ts` instead of `Component/Component.d.ts`.
    // Derive the component name from the parent directory in that case.
    val name = (if (definitionFile.name == "index.d.ts")
        definitionFile.parentFile.name
    else
        definitionFile.name.substringBefore("."))
        .removeSuffix("Props")

    val (content, defaultUnions) = definitionFile.readText()
        .replace("\r\n", "\n")
        // Ensure a trailing newline. Body extractors cut the last member at the `;\n}\n` boundary;
        // a file whose final interface ends with `;\n}` at EOF (no trailing newline — e.g. @mui/system
        // StackProps' StackOwnerState) would otherwise leak the closing brace into the members and
        // collapse them all into one `Any? /* … */`.
        .let { if (it.endsWith("\n")) it else "$it\n" }
        .let { preprocess?.invoke(it) ?: it }
        .let { source ->
            if (name != "SpeedDialAction") source else {
                source
                    .replace(
                        "StandardProps<Partial<TooltipProps>, 'children' | 'slots' | 'slotProps'>",
                        "StandardProps<Partial<SpeedDialActionTooltipProps>>",
                    ) + "\n" + speedDialActionTooltipProps(definitionFile)
            }
        }
        .adaptRawContent(collapseMemberValueObjects)
        .removeInlineClasses()
        .removeExtendsEmptyObject()
        .replace("(inProps: ", "(props: ")
        // v7 declares some components as `React.JSXElementConstructor<Props>` instead of the
        // v6 `React.ComponentType<Props>` (e.g. internal/SwitchBase). Normalize so findComponent's
        // ComponentType path matches; otherwise the `const1` prefix fallback mis-extracts the
        // comment and leaks the whole raw body into the output.
        .replace("React.JSXElementConstructor<", "React.ComponentType<")
        .replace(
            "interface PopperProps extends Omit<BasePopperProps, 'direction'>",
            "interface PopperProps extends BasePopperProps",
        )
        .replace(
            "StandardProps<Omit<PopoverProps, 'slots' | 'slotProps'>, 'children'>",
            "StandardProps<PopoverProps>",
        )
        .replace(
            "StandardProps<Omit<ModalProps, 'slots' | 'slotProps'>, 'children'>",
            "StandardProps<ModalProps>",
        )
        // MUI v6 multi-line `StandardProps<Foo, 'a' | 'b' | ...>` → collapse to `StandardProps<Foo>`
        // so existing single-arg ParentType.parseStandardProps logic can handle it.
        .replace(Regex("""StandardProps<\s*(\w+),[^<>]*>"""), "StandardProps<$1>")
        // MUI v6 wraps StandardProps in Omit for some components (Dialog, etc.) — unwrap.
        // `(?<!\w)` so we don't accidentally chew inside `DistributiveOmit<…>`.
        .replace(Regex("""(?<!\w)Omit<\s*(StandardProps<\w+>)\s*,[^<>]*>"""), "$1")
        // Both owner states omit the slots from their component's props but retain its required open flag.
        .replace(
            Regex("""export interface (Menu|Popover)OwnerState extends Omit<\1Props, 'slots' \| 'slotProps'> \{\}"""),
            "export interface $1OwnerState {\n  open: boolean;\n}",
        )
        // Generic Omit<SimpleType, 'a' | 'b'> → SimpleType (used in StepIcon's extends list).
        .replace(Regex("""(?<!\w)Omit<\s*(\w+)\s*,\s*'[^']+(?:'\s*\|\s*'[^']+)*'\s*>"""), "$1")
        // MUI v6 uses DistributiveOmit (from @mui/types) for some `extends` clauses.
        // Same semantic as Omit for our purposes — just unwrap to the first type arg.
        .replace(Regex("""DistributiveOmit<\s*(\w+)\s*,\s*'[^']+(?:'\s*\|\s*'[^']+)*'\s*>"""), "$1")
        // Pick<X, 'a' | 'b'> → X (we don't enforce key-narrowing in Kotlin).
        .replace(Regex("""Pick<\s*(\w+)\s*,\s*'[^']+(?:'\s*\|\s*'[^']+)*'\s*>"""), "$1")
        // Partial<X> in extends → X (TS optional-fields semantic is irrelevant for inheritance).
        // SCOPE to `extends ` and `,\s+` contexts only — `Partial<X>` inside member type signatures
        // is consumed by kotlinType()'s STANDARD_TYPE_MAP special-cases (e.g. `Partial<StandardInputProps>`).
        .replace(Regex("""(?<=\bextends )Partial<\s*(\w+(?:<[^<>]+>)?)\s*>"""), "$1")
        .replace(Regex("""(?<=,\s{4})Partial<\s*(\w+(?:<[^<>]+>)?)\s*>"""), "$1")
        // MUI v6 Menu / Popover do the inverse — `StandardProps<Omit<X, '...'>[, '...']>`.
        // Collapse to single-arg StandardProps<X>; parseStandardProps handles that form.
        .replace(Regex("""StandardProps<\s*Omit<\s*(\w+),[^<>]*>\s*(?:,[^<>]*)?>"""), "StandardProps<$1>")
        // MUI v6 declares per-component slot wiring as a TS type alias:
        //   `export type XxxSlotsAndSlotProps = CreateSlotsAndSlotProps<XxxSlots, { ...inline... }>;`
        // and then `extends ..., XxxSlotsAndSlotProps`. Convert the type alias to a real
        // interface so the generator emits `slots?: XxxSlots` and `slotProps?: ...` fields.
        .convertSlotsAndSlotPropsAliases(knownTypes)
        // AutocompleteOwnerState is a type alias `= AutocompleteProps<...>;` in the version
        // the generator processes (intersection body is absent). Convert it to an interface
        // so findAdditionalProps picks it up with the correct parent type.
        .replace(
            Regex("""export type AutocompleteOwnerState<[^>]+> = AutocompleteProps<[^>]+>;"""),
            "export interface AutocompleteOwnerState<Value> extends AutocompleteProps<Value> {\n" +
                    "  expanded: boolean;\n" +
                    "  focused: boolean;\n" +
                    "  hasClearIcon: boolean;\n" +
                    "  hasPopupIcon: boolean;\n" +
                    "  inputFocused: boolean;\n" +
                    "  popupOpen: boolean;\n" +
                    "}\n"
        )
        // Components that `Omit` their parent's `slots`/`slotProps` for their own (Dialog, Checkbox, …) keep
        // both parents; `adaptOwnSlotsAndSlotProps` re-declares the members to settle the diamond.
        // Strip the TextField variants' `TextFieldSlotsAndSlotProps<...>`: `adaptTextField` attaches the
        // de-generified alias to `BaseTextFieldProps`, which every variant already extends.
        .replace(Regex(""",\s+TextFieldSlotsAndSlotProps<[^<>]*>"""), "")
        // Some `Slots`/`SlotsAndSlotProps`-related interfaces are declared without `export`
        // (e.g. internal SwitchBaseSlots, OutlinedInputSlots). Normalize so findAdditionalProps
        // / convertSlotsAndSlotPropsAliases pick them up.
        .replace(Regex("""(\A|\n)interface (\w+Slots\b)"""), "$1export interface $2")
        // TS indexed access types used in function args (UsePaginationItem['page'] etc.)
        // — go through FunctionType.toFunctionType which doesn't look at TypeAlias.ALIAS_MAP,
        // so collapse here to the primitive type the alias would produce.
        .replace("UsePaginationItem['page']", "Number?")
        .replace("UsePaginationItem['selected']", "Boolean")
        .replace(
            "\ninterface ${name}OwnProps {\n",
            "\nexport interface ${name}OwnProps {\n",
        )
        .replace(
            "extends Omit<TypographyTypeMap['props'], 'classes'>",
            "extends TypographyProps",
        )
        .replace(
            "extends Omit<React.HTMLAttributes<HTMLDivElement>, 'contentEditable'>",
            "extends React.HTMLAttributes<HTMLDivElement>",
        )
        // MUI-X v9 `RichTreeViewSlotProps<R, Multiple>` is generic in source, but the wrapper widens its
        // generics away and references it param-less (`slotProps?: RichTreeViewSlotProps`). Strip the
        // params from both the declaration and the usage so they agree.
        .replace(
            "RichTreeViewSlotProps<R, Multiple>",
            "RichTreeViewSlotProps",
        )
        .replace(
            "RichTreeViewSlotProps<R extends {}, Multiple extends boolean | undefined>",
            "RichTreeViewSlotProps",
        )
        // MUI-X v9 `MuiEvent<T>` (from @mui/x-internals) just decorates the wrapped DOM event with a
        // `defaultMuiPrevented` flag — unwrap to the inner event so it converts to a normal handler.
        // (PickerDay `onClick?: (event: MuiEvent<React.MouseEvent<HTMLButtonElement>>) => void`.)
        .replace(
            "MuiEvent<React.MouseEvent<HTMLButtonElement>>",
            "React.MouseEvent<HTMLButtonElement>",
        )
        .let { findDefaultUnions(name, it) }

    val declarations = mutableListOf<String>()

    val propsName = "${name}Props"

    findProps(name, propsName, content, knownTypes, nullableUndefined)
        ?.also(declarations::add)

    findMapProps(name, propsName, content, knownTypes, nullableUndefined)
        ?.also(declarations::add)

    val additionalInterfaces = findAdditionalProps(propsName, content, keepEmptyBodyParents, knownTypes, jsPlainObject, nullableUndefined)
    val functionInterfaces = additionalInterfaces
        .filter { "interface Spacing " in it || "interface Spacing\n" in it || "interface Spacing:" in it }

    declarations += (additionalInterfaces - functionInterfaces)

    val fun0Declaration = "export default function $name<"

    val fun1Declaration = "export default function $name(props: $propsName): JSX.Element;"
    val fun2Declaration = "export default function $name(props: $propsName): React.JSX.Element;"

    val fun3Declaration = "declare function $name(props: $propsName): JSX.Element;"
    val fun4Declaration = "declare function $name(props: $propsName): React.JSX.Element;"

    val typeDeclaration = "declare const $name: React.ComponentType<$propsName>;"
    val const1Declaration = "declare const $name: "
    val const2Declaration = "export default _default"

    if (!typesOnly) {
        declarations += listOfNotNull(
            findComponent(name, propsName, fun0Declaration, content),
            findComponent(name, propsName, fun1Declaration, content),
            findComponent(name, propsName, fun2Declaration, content),
            findComponent(name, propsName, fun3Declaration, content),
            findComponent(name, propsName, fun4Declaration, content),
            // v7 declares function components as `declare const X: React.JSXElementConstructor<XProps>`
            // (normalized to `React.ComponentType<…>` above). These are function components — emit `FC`
            // (as v6 did), not `ComponentType`. No v7 component is natively declared `React.ComponentType`.
            findComponent(name, propsName, typeDeclaration, content, "FC"),
            findComponent(name, propsName, const1Declaration, content),
            findComponent(name, propsName, const2Declaration, content),
        ).take(1)

        declarations += listOfNotNull(
            findDefaultFunction(name, content)
        )
    }

    val enums = content.splitToSequence("export type ", "export declare type ")
        .drop(1)
        .map { it.substringBefore(";") }
        .mapNotNull { convertUnion(it) }
        .plus(defaultUnions)
        .toList()

    val mainContent = fixOverrides(
        name = name,
        content = declarations.joinToString("\n\n")
    )

    return ConversionResult(
        main = mainContent,
        extensions = enums + functionInterfaces,
    )
}

/**
 * SpeedDialAction inherits Tooltip's behavioral props while replacing Tooltip's `classes`, `children`,
 * `slots`, and `slotProps` with its own. Kotlin external interfaces cannot express that `Omit`, so emit a
 * sibling base interface containing the inherited tooltip props that remain valid for SpeedDialAction.
 */
private fun speedDialActionTooltipProps(definitionFile: File): String {
    val tooltipFile = definitionFile.parentFile.parentFile.resolve("Tooltip/Tooltip.d.ts")
    val source = tooltipFile.readText().replace("\r\n", "\n")
    val interfaceStart = source.indexOf("export interface TooltipProps")
    require(interfaceStart >= 0) { "TooltipProps was not found in ${tooltipFile.path}" }

    val bodyStart = source.indexOf('{', interfaceStart)
    require(bodyStart >= 0) { "TooltipProps body was not found in ${tooltipFile.path}" }

    var depth = 1
    var bodyEnd = bodyStart + 1
    while (bodyEnd < source.length && depth > 0) {
        when (source[bodyEnd]) {
            '{' -> depth++
            '}' -> depth--
        }
        bodyEnd++
    }
    require(depth == 0) { "TooltipProps body was not closed in ${tooltipFile.path}" }

    val propertyPattern = Regex("""^\s{2,}([A-Za-z_$][\w$]*)\??\s*:""")
    val members = source.substring(bodyStart + 1, bodyEnd - 1).lines()
        .mapNotNull { line ->
            val match = propertyPattern.find(line) ?: return@mapNotNull null
            val name = match.groupValues[1]
            if (name in setOf("children", "classes", "sx")) {
                null
            } else {
                val property = line.trim()
                val optionalProperty = if (property.substringBefore(':').endsWith('?')) {
                    property
                } else {
                    property.replaceFirst(Regex("""^([A-Za-z_$][\w$]*):"""), "$1?:")
                }
                "  $optionalProperty"
            }
        }

    return buildString {
        appendLine("export interface SpeedDialActionTooltipProps extends StandardProps<React.HTMLAttributes<HTMLDivElement>> {")
        appendLine(members.joinToString("\n"))
        appendLine("}")
    }
}

private fun String.removeInlineClasses(): String =
    removeInlineClasses("  classes?: ")

/**
 * MUI v6 declares per-component slot wiring as a TS type alias:
 * ```
 * export type XxxSlotsAndSlotProps = CreateSlotsAndSlotProps<XxxSlots, { ...inline-slotProps... }>;
 * ```
 * Convert each such alias into a real interface
 * ```
 * export interface XxxSlotsAndSlotProps { slots?: XxxSlots; slotProps?: any; }
 * ```
 * so the generator's findAdditionalProps emits `slots`/`slotProps` fields on every component that
 * extends this interface.
 */
private fun String.convertSlotsAndSlotPropsAliases(knownTypes: Map<String, String>): String {
    // v9 parameterizes many `XxxSlotsAndSlotProps<…>` aliases (e.g. ListItemText, CardHeader). Strip the
    // generic param block from the alias name and from `extends` references so the marker-based converter
    // below still recognizes `XxxSlotsAndSlotProps = CreateSlotsAndSlotProps<…>` and emits the named
    // interface; the params only fed `XxxProps<Param>` slot members, which collapse to `XxxProps` anyway.
    val deParametrized = stripSlotsAndSlotPropsTypeParams()
    // Some `XxxSlotsAndSlotProps` aliases are declared without `export ` (e.g. SwitchBase) —
    // normalize them so the export-prefix logic below catches both forms.
    val normalized = deParametrized.replace(
        Regex("""(\A|\n)type (\w+SlotsAndSlotProps\s*=\s*CreateSlotsAndSlotProps)"""),
        "$1export type $2"
    )
    return normalized.convertExportSlotsAndSlotPropsAliases(knownTypes)
}

// Remove the generic type-param block that v9 added after `XxxSlotsAndSlotProps` (both the alias
// declaration `XxxSlotsAndSlotProps<…> = …` and `extends XxxSlotsAndSlotProps<…>` references), while
// preserving the RHS `CreateSlotsAndSlotProps<…>` whose `<…>` carries the real slot definition.
//
// GUARD: only strip when every top-level param name ends with `TypographyComponent`. Those params only
// feed `TypographyProps<Param>` slot members, which the generator already collapses to `TypographyProps`
// (ListItemText, CardHeader). Aliases whose param is used meaningfully — e.g. TextField's
// `TextFieldSlotsAndSlotProps<InputPropsType>`, where the param is the `input` slot's element type —
// must keep their params, so they are left untouched.
private fun String.stripSlotsAndSlotPropsTypeParams(): String {
    val token = "SlotsAndSlotProps<"
    val sb = StringBuilder()
    var i = 0
    while (i < length) {
        val idx = indexOf(token, i)
        if (idx < 0) {
            sb.append(this, i, length)
            break
        }
        val ltPos = idx + token.length - 1 // index of '<'
        val nameEnd = idx + "SlotsAndSlotProps".length
        var wordStart = idx
        while (wordStart > 0 && (this[wordStart - 1].isLetterOrDigit() || this[wordStart - 1] == '_')) wordStart--
        // find balanced close of the `<…>` after the name
        var depth = 0
        var j = ltPos
        while (j < length) {
            when (this[j]) {
                '<' -> depth++
                '>' -> depth--
            }
            j++
            if (depth == 0) break
        }
        val isCreate = substring(wordStart, nameEnd) == "CreateSlotsAndSlotProps"
        val paramNames = topLevelCommaSplit(substring(ltPos + 1, j - 1))
            .map { it.trim().substringBefore(' ').substringBefore('=').trim() }
            .filter { it.isNotEmpty() }
        val onlyTypographyParams = paramNames.isNotEmpty() && paramNames.all { it.endsWith("TypographyComponent") }
        if (!isCreate && onlyTypographyParams) {
            sb.append(this, i, ltPos) // drop the `<…>` param block
        } else {
            sb.append(this, i, j) // keep as-is (RHS CreateSlotsAndSlotProps, or meaningful params)
        }
        i = j
    }
    return sb.toString()
}

// Split on top-level commas only (commas inside <…>, (…), {…} are ignored).
private fun topLevelCommaSplit(s: String): List<String> {
    val parts = mutableListOf<String>()
    var depth = 0
    var start = 0
    for (k in s.indices) {
        when (s[k]) {
            '<', '(', '{' -> depth++
            '>', ')', '}' -> depth--
            ',' -> if (depth == 0) {
                parts += s.substring(start, k)
                start = k + 1
            }
        }
    }
    parts += s.substring(start)
    return parts
}

private fun String.convertExportSlotsAndSlotPropsAliases(knownTypes: Map<String, String>): String {
    val prefix = "export type "
    val marker = "SlotsAndSlotProps = CreateSlotsAndSlotProps<"

    val result = StringBuilder()
    var cursor = 0
    var searchFrom = 0
    while (searchFrom < length) {
        val typeStart = indexOf(prefix, searchFrom).takeIf { it >= 0 } ?: break
        val nameStart = typeStart + prefix.length
        val nameEnd = indexOf(marker, nameStart)
        val declarationEnd = indexOf(';', nameStart).takeIf { it >= 0 }
        val componentName = if (nameEnd >= 0) substring(nameStart, nameEnd) else ""
        // `export type` may introduce unrelated unions before a slots alias. Only accept the marker
        // when the text from the declaration name to the marker is a single identifier and no prior
        // semicolon ended that declaration; otherwise continue searching from this `export type`.
        if (nameEnd < 0 || (declarationEnd != null && declarationEnd < nameEnd) ||
            !componentName.matches(Regex("\\w+"))
        ) {
            searchFrom = nameStart
            continue
        }
        val interfaceName = componentName
        // Position right after `CreateSlotsAndSlotProps<` — find balanced `>` close.
        val ltOpen = nameEnd + marker.length
        var depth = 1
        var i = ltOpen
        while (i < length && depth > 0) {
            when (this[i]) {
                '<' -> depth++
                '>' -> depth--
            }
            if (depth == 0) break
            i++
        }
        if (depth != 0) {
            result.append(this, cursor, length)
            return result.toString()
        }
        val gtClose = i
        // Inside `<...>` we expect `XxxSlots,\n   {...inline...}`. Extract slot interface name
        // (before first top-level comma); inline `{ ... }` second arg gives us per-slot members.
        val inside = substring(ltOpen, gtClose)
        val topComma = run {
            var bracketDepth = 0
            var commaIdx = -1
            for (j in inside.indices) {
                when (inside[j]) {
                    '<', '{', '(' -> bracketDepth++
                    '>', '}', ')' -> bracketDepth--
                    ',' -> if (bracketDepth == 0) {
                        commaIdx = j
                        break
                    }
                }
            }
            commaIdx
        }
        val slotInterface = (if (topComma >= 0) inside.substring(0, topComma) else inside).trim()
        val secondArgRaw = if (topComma >= 0) inside.substring(topComma + 1).trim() else ""
        // Parse the inline `{ ... }` for per-slot members. Falls back to empty list if shape isn't
        // a simple object literal — we then emit `slotProps?: any` as before.
        val slotMembers: List<Pair<String, String>> = if (secondArgRaw.startsWith("{")) {
            var bd = 1
            var closeIdx = -1
            for (j in 1 until secondArgRaw.length) {
                when (secondArgRaw[j]) {
                    '{' -> bd++
                    '}' -> {
                        bd--; if (bd == 0) {
                            closeIdx = j; break
                        }
                    }
                }
            }
            if (closeIdx > 0) parseInlineSlotProps(secondArgRaw.substring(1, closeIdx))
            else emptyList()
        } else emptyList()
        // Consume the rest of the declaration up to `;\n` — handles plain
        // `;\n` AND intersection tails like ` & { slots?: …; slotProps?: … };`.
        var endOfDecl = gtClose + 1
        var bDepth = 0
        var lDepth = 0
        while (endOfDecl < length) {
            when (this[endOfDecl]) {
                '<' -> lDepth++
                '>' -> lDepth--
                '{' -> bDepth++
                '}' -> bDepth--
                ';' -> if (bDepth == 0 && lDepth == 0) {
                    endOfDecl++
                    break
                }
            }
            endOfDecl++
        }
        if (endOfDecl < length && this[endOfDecl] == '\n') endOfDecl++

        result.append(this, cursor, typeStart)

        // Emit per-slot XxxSlotProps interface (when we managed to parse the inline shape).
        // TS-type goes into a JSDoc comment above the field (preserves info without nesting).
        // Try to map the inner SlotProps<RootComponent, …> to a concrete type when RootComponent
        // matches one of our recognized forms (string-literal tag, typeof X, React.ElementType<X>).
        val slotPropsTypeName: String = if (slotMembers.isNotEmpty()) {
            val slotPropsInterfaceName = "${interfaceName}SlotProps"
            result.append("export interface ").append(slotPropsInterfaceName).append(" {\n")
            for ((memberName, tsType) in slotMembers) {
                if (tsType.isNotEmpty()) {
                    val safe = tsType.replace("*/", "*\\/").lineSequence().joinToString(" ") { it.trim() }
                    result.append("  /** TS: ").append(safe).append(" */\n")
                }
                val mapped = mapSlotPropsToKotlin(tsType, knownTypes)
                result.append("  ").append(memberName).append("?: ").append(mapped ?: "any").append(";\n")
            }
            result.append("}\n")
            slotPropsInterfaceName
        } else "any"

        result.append("export interface ")
            .append(interfaceName)
            .append("SlotsAndSlotProps {\n  slots?: ")
            .append(slotInterface)
            .append(";\n  slotProps?: ")
            .append(slotPropsTypeName)
            .append(";\n}\n")
        cursor = endOfDecl
        searchFrom = cursor
    }
    if (cursor < length) result.append(this, cursor, length)
    return result.toString()
}

/**
 * Converts `export type XxxOwnerState<T1, T2, ...> = XxxProps<T1, T2, ...> & { ... };` to
 * `export interface XxxOwnerState<T1> extends XxxProps<T1> { unique_fields }`.
 *
 * Fields are filtered to keep only those unique to OwnerState:
 *  - fields already declared in any same-file interface are dropped (they're inherited)
 *  - fields whose type references generic params beyond the first (T2, T3, ...) are dropped
 *    because we simplify to a single-param interface
 */
private fun String.buildInterfaceFieldNames(): Set<String> {
    val names = mutableSetOf<String>()
    val content = this
    val delimiters = listOf("export interface ", "interface ")
    var searchFrom = 0

    while (searchFrom < content.length) {
        val (startPos, delimLen) = delimiters
            .mapNotNull { d ->
                val p = content.indexOf(d, searchFrom).takeIf { it >= 0 } ?: return@mapNotNull null
                p to d.length
            }
            .minByOrNull { it.first } ?: break

        // Find opening brace (skip generic params and extends clause at depth 0)
        var bracePos = -1
        var depth = 0
        for (i in startPos + delimLen until content.length) {
            when (content[i]) {
                '<', '(' -> depth++
                '>', ')' -> depth--
                '{' -> if (depth == 0) {
                    bracePos = i; break
                }
            }
        }
        if (bracePos < 0) break

        // Find matching closing brace
        var closePos = -1
        var closeDepth = 1
        for (i in bracePos + 1 until content.length) {
            when (content[i]) {
                '{' -> closeDepth++
                '}' -> if (--closeDepth == 0) {
                    closePos = i; break
                }
            }
        }
        if (closePos < 0) break

        // Extract direct members: exactly 2-space indent (depth 1 within body)
        val body = content.substring(bracePos + 1, closePos)
        for (line in body.lines()) {
            if (line.length < 3 || line[0] != ' ' || line[1] != ' ' || line[2] == ' ') continue
            val trimmed = line.trimStart()
            if (trimmed.isEmpty() || trimmed.startsWith("/")) continue
            val fieldName = trimmed
                .substringBefore("?:")
                .substringBefore(": ")
                .substringBefore("(")
                .trim()
            if (fieldName.isNotEmpty() && fieldName.all { c -> c.isLetterOrDigit() || c == '_' }) {
                names.add(fieldName)
            }
        }

        searchFrom = closePos + 1
    }
    return names
}

private fun String.convertIntersectionAliases(): String {
    if (" & {\n" !in this) return this

    val existingFieldNames = buildInterfaceFieldNames()
    val result = StringBuilder()
    var cursor = 0

    while (cursor < length) {
        val typeStart = indexOf("export type ", cursor).takeIf { it >= 0 } ?: break
        val lineEnd = indexOf('\n', typeStart).takeIf { it >= 0 } ?: break
        val firstLine = substring(typeStart + "export type ".length, lineEnd)

        // Must be: Name<params> = Base<params> & {  (line ends with " & {")
        if (!firstLine.endsWith(" & {") || " = " !in firstLine) {
            result.append(this, cursor, typeStart + "export type ".length)
            cursor = typeStart + "export type ".length
            continue
        }

        // Find " = " at angle-bracket depth 0 — generic param defaults like
        // `ChipComponent extends React.ElementType = Default` also contain " = " inside the
        // type param list, so a plain indexOf would find the wrong occurrence.
        val eqIdx = run {
            var depth = 0
            var found = -1
            for (i in 0 until firstLine.length - 2) {
                when (firstLine[i]) {
                    '<' -> depth++
                    '>' -> depth--
                }
                if (depth == 0 && firstLine.startsWith(" = ", i)) {
                    found = i; break
                }
            }
            found
        }
        if (eqIdx < 0) {
            result.append(this, cursor, typeStart + "export type ".length)
            cursor = typeStart + "export type ".length
            continue
        }
        val nameWithParams = firstLine.substring(0, eqIdx).trim()
        val baseTypeDecl = firstLine.substring(eqIdx + 3).removeSuffix(" & {").trim()

        val simpleName = nameWithParams.substringBefore("<")
        val allParams = if ("<" in nameWithParams) {
            nameWithParams.substringAfter("<").substringBeforeLast(">")
                .split(",")
                .map { it.trim().substringBefore(" ").substringBefore("=").trim() }
                .filter { it.isNotEmpty() }
        } else emptyList()

        if (allParams.isEmpty()) {
            result.append(this, cursor, typeStart + "export type ".length)
            cursor = typeStart + "export type ".length
            continue
        }

        val firstParam = allParams.first()
        val otherParams = allParams.drop(1).toSet()
        val baseTypeName = baseTypeDecl.substringBefore("<")

        val bodyStart = lineEnd + 1
        val bodyEnd = indexOf("\n};", bodyStart).takeIf { it >= 0 } ?: run {
            result.append(this, cursor, typeStart + "export type ".length)
            cursor = typeStart + "export type ".length
            return@run -1
        }
        if (bodyEnd < 0) continue

        val body = substring(bodyStart, bodyEnd)
        val filteredLines = body.lines().filter { line ->
            val trimmed = line.trimStart()
            if (trimmed.isEmpty()) return@filter false
            val fieldName = trimmed
                .substringBefore("?:")
                .substringBefore(": ")
                .substringBefore("(")
                .trim()
            if (fieldName in existingFieldNames) return@filter false
            if (otherParams.isNotEmpty()) {
                val fieldType = if (": " in trimmed) trimmed.substringAfter(": ") else ""
                if (otherParams.any { param ->
                        Regex("(?<![A-Za-z0-9_])${Regex.escape(param)}(?![A-Za-z0-9_])").containsMatchIn(fieldType)
                    }) return@filter false
            }
            true
        }

        if (filteredLines.isEmpty()) {
            result.append(this, cursor, typeStart)
            cursor = bodyEnd + "\n};".length
            continue
        }

        result.append(this, cursor, typeStart)
        result.append("export interface $simpleName<$firstParam> extends $baseTypeName<$firstParam> {\n")
        result.append(filteredLines.joinToString("\n"))
        result.append("\n}")
        cursor = bodyEnd + "\n};".length
    }

    if (cursor < length) result.append(this, cursor)
    return result.toString()
}

/**
 * Map a single TS slot type like `SlotProps<'input', Overrides, OwnerState>` to a TS-form
 * RootComponent type that the rest of the generator (`STANDARD_TYPE_MAP` + identifier resolution)
 * can then turn into Kotlin. Returns null when the form isn't recognized — caller falls back to `any`.
 *
 * Handled patterns (both `SlotProps<…>` and `SlotComponentProps<…>`):
 *   - String-literal tag: `SlotProps<'input', …>` → `React.InputHTMLAttributes<HTMLInputElement>`
 *   - `typeof X`:         `SlotProps<typeof Modal, …>` → `ModalProps`
 *   - `React.ElementType<X>`: `SlotProps<React.ElementType<SwitchBaseProps>, …>` → `SwitchBaseProps`
 */
private fun mapSlotPropsToKotlin(tsType: String, knownTypes: Map<String, String>): String? {
    if (tsType.isEmpty()) return null

    // Menu and Popover put a standalone line comment before the first SlotComponentProps argument.
    val normalized = tsType.lineSequence()
        .map { it.trim() }
        .filter { it.isNotEmpty() && !it.startsWith("//") }
        .joinToString(" ")
        .replace("< ", "<")

    // Preserve the TS key for the member converter when the target maps the full slot type.
    if (normalized in knownTypes) return normalized

    Regex("""^Slot(?:Component)?Props<\s*'(\w+)'\s*,""").find(normalized)?.let { m ->
        return TAG_TO_HTML_ATTRS_TS[m.groupValues[1]]
    }
    Regex("""^Slot(?:Component)?Props<\s*typeof\s+(\w+)\s*,""").find(normalized)?.let { m ->
        return "${m.groupValues[1]}Props"
    }
    // Also accepts an indexed access (`React.ElementType<InputBaseProps['inputProps']>`, TextField's
    // `htmlInput` slot) — the member type then resolves through `TypeAlias.kt::ALIAS_MAP`.
    Regex("""^Slot(?:Component)?Props<\s*React\.ElementType<(\w+(?:\['\w+'])?)>\s*,""").find(normalized)?.let { m ->
        return m.groupValues[1]
    }
    // Pattern 4: nested-generic ElementType, common in PaginationItem:
    //   SlotProps<React.ElementType<React.HTMLProps<X>>, …> → React.HTMLAttributes<X>
    //   (HTMLProps and HTMLAttributes are semantically equivalent in MUI usage.)
    Regex("""^Slot(?:Component)?Props<\s*React\.ElementType<React\.HTMLProps<(\w+)>>""").find(normalized)?.let { m ->
        return "React.HTMLAttributes<${m.groupValues[1]}>"
    }
    // Pattern 5a: bare React.ElementType with intersection — first identifier is the inheritable props type.
    //   SlotProps<React.ElementType, TransitionProps & Overrides, OwnerState> → TransitionProps
    //   Used by Tooltip.transition slot.
    Regex("""^Slot(?:Component)?Props<\s*React\.ElementType\s*,\s*(\w+)\s*&\s*\w+""").find(normalized)?.let { m ->
        return m.groupValues[1]
    }
    // Pattern 5b: bare React.ElementType without intersection — fall back to generic HTMLAttributes<HTMLElement>.
    //   SlotProps<React.ElementType, Overrides, OwnerState> → React.HTMLAttributes<HTMLElement>
    Regex("""^Slot(?:Component)?Props<\s*React\.ElementType\s*,""").find(normalized)?.let {
        return "React.HTMLAttributes<HTMLElement>"
    }
    // Pattern 6: React.ElementType<Partial<X>> — Partial is just optionality, drop it and use X directly.
    //   SlotProps<React.ElementType<Partial<IconButtonProps>>, …> → IconButtonProps
    //   Used by Autocomplete.clearIndicator/.popupIndicator/.popper.
    Regex("""^Slot(?:Component)?Props<\s*React\.ElementType<Partial<(\w+)>>""").find(normalized)?.let { m ->
        return m.groupValues[1]
    }
    return null
}

/** TS-form tag → React HTMLAttributes variant. The TS strings are matched in STANDARD_TYPE_MAP. */
private val TAG_TO_HTML_ATTRS_TS = mapOf(
    "input" to "React.InputHTMLAttributes<HTMLInputElement>",
    "div" to "React.HTMLAttributes<HTMLDivElement>",
    "span" to "React.HTMLAttributes<HTMLSpanElement>",
    "button" to "React.ButtonHTMLAttributes<HTMLButtonElement>",
    "a" to "React.AnchorHTMLAttributes<HTMLAnchorElement>",
    "label" to "React.LabelHTMLAttributes<HTMLLabelElement>",
    "li" to "React.LiHTMLAttributes<HTMLLIElement>",
    "fieldset" to "React.FieldsetHTMLAttributes<HTMLFieldSetElement>",
    "form" to "React.FormHTMLAttributes<HTMLFormElement>",
    "img" to "React.ImgHTMLAttributes<HTMLImageElement>",
)

/** Parse the inline `{ root: SlotProps<…>; input: …; }` second arg of `CreateSlotsAndSlotProps`. */
private fun parseInlineSlotProps(inline: String): List<Pair<String, String>> {
    val out = mutableListOf<Pair<String, String>>()
    var i = 0
    while (i < inline.length) {
        // skip whitespace
        while (i < inline.length && inline[i].isWhitespace()) i++
        if (i >= inline.length) break
        // skip JSDoc / block comment
        if (i < inline.length - 1 && inline[i] == '/' && inline[i + 1] == '*') {
            val end = inline.indexOf("*/", i + 2)
            if (end < 0) break
            i = end + 2
            continue
        }
        // read identifier name
        val nameStart = i
        while (i < inline.length && (inline[i].isLetterOrDigit() || inline[i] == '_')) i++
        if (i == nameStart) {
            i++
            continue
        }
        val name = inline.substring(nameStart, i)
        // optional `?`
        if (i < inline.length && inline[i] == '?') i++
        // expect `:`
        if (i >= inline.length || inline[i] != ':') continue
        i++
        // read type up to top-level `;`
        val typeStart = i
        var depth = 0
        while (i < inline.length) {
            when (inline[i]) {
                '<', '{', '(' -> depth++
                '>', '}', ')' -> depth--
                ';' -> if (depth == 0) break
            }
            i++
        }
        val tsType = inline.substring(typeStart, i).trim()
        out += name to tsType
        if (i < inline.length && inline[i] == ';') i++
    }
    return out
}

private fun String.removeExtendsEmptyObject(): String {
    // TODO: Probably need to replace not only for `TValue` but for all others
    return replace(
        "<TValue extends {}>",
        "<TValue>",
    )
}

private fun String.removeInlineClasses(
    trigger: String,
): String {
    if (trigger !in this)
        return this

    val parts = split(trigger)
    if (parts.size != 2)
        return this

    val (s, e) = parts

    val type = when {
        e.startsWith("Partial<BadgeClasses> & {")
            -> "BadgeClasses"

        e.startsWith("Partial<ButtonClasses> & {")
            -> "mui.material.ButtonClasses"

        e.startsWith("{")
            -> "unknown"

        else -> return this
    }

    return s + "  classes?: $type;" + e.substringAfter("};")
}

private fun findProps(
    name: String,
    propsName: String,
    content: String,
    knownTypes: Map<String, String>,
    nullableUndefined: Boolean,
): String? {
    when (name) {
        "TextField",
            -> return "typealias $propsName = BaseTextFieldProps"

        "DateField",
        "StaticDatePicker",
        "StaticDateTimePicker",
        "StaticTimePicker",
            -> return props(propsName)
    }

    val propsContent = sequenceOf(" ", "<", "\n")
        .flatMap {
            sequenceOf(
                content.substringAfter("export default interface $propsName$it", ""),
                content.substringAfter("export interface $propsName$it", ""),
            )
        }
        .singleOrNull { it.isNotEmpty() }
        ?: return null

    val propsDeclaration = when {
        propsContent.contains("TDate") && propsContent.contains("TView") && propsContent.contains("TEnableAccessibleFieldDOMStructure")
            -> "$propsName<TDate, TView, TEnableAccessibleFieldDOMStructure>"

        propsContent.contains("TDate") && propsContent.contains("TView")
            -> "$propsName<TDate, TView>"

        propsContent.contains("TDate") && propsContent.contains("TLocale")
            -> "$propsName<TDate, TLocale>"

        propsContent.contains("TDate") && propsContent.contains("TEnableAccessibleFieldDOMStructure")
            -> "$propsName<TDate, TEnableAccessibleFieldDOMStructure>"

        propsContent.startsWith("TDate>") || propsContent.startsWith("TDate extends ")
            -> "$propsName<TDate>"

        propsContent.startsWith("TValue>") || propsContent.startsWith("TValue extends ")
            -> "$propsName<TValue>"

        propsContent.startsWith("OptionValue>") || propsContent.startsWith("OptionValue extends ")
            -> "$propsName<OptionValue>"

        propsContent.startsWith("TOption>") || propsContent.startsWith("TOption extends ")
            -> "$propsName<TOption>"

        propsContent.startsWith("T = unknown>")
            -> "$propsName<T>"

        propsContent.startsWith("Value = unknown>")
            -> "$propsName<Value>"

        // Keep the payload parameter on the Base UI roots and triggers registered in BaseUi.kt.
        propsName in BASE_UI_PAYLOAD_PROPS &&
                propsContent.startsWith("Payload = unknown>") &&
                knownTypes["Payload"] == "Payload"
            -> "$propsName<Payload>"

        propsName == "AutocompleteProps"
            -> "$propsName<Value>"

        // `RichTreeViewProps<R extends TreeViewValidItem<R>, Multiple extends boolean | undefined>`: `R` is the
        // item model — `items`, `getItemId`, `getItemChildren`, … all speak it, so it is kept (`Multiple` is
        // folded into the `TreeViewSelectionValue` carrier instead, see TREE_VIEW_SELECTION_VALUE).
        propsName == "RichTreeViewProps"
            -> "$propsName<R : Any>"

        else -> propsName
    }

    val parentType = findParentType(
        content.substringBefore(propsContent).substringAfterLast("\n") + propsContent,
    )

    val source = propsContent
        .substringAfter("{\n")

    val membersContent = source
        .takeIf { !it.startsWith("}\n") }
        ?.substringBefore(";\n}")
        ?: ""

    val body = if (source.startsWith("}"))
        ""
    else
        fixTransitionOverrides(
            parentType,
            convertMembers(membersContent, knownTypes, nullableUndefined = nullableUndefined),
        )

    val declaration = props(
        propsName = propsDeclaration,
        parentType = parentType,
        hasChildren = CHILDREN in body,
        hasClassName = CLASS_NAME in body,
        hasSx = SX in body,
    )
    return if (body.isBlank()) declaration else "$declaration {\n$body\n}"
}

private fun findMapProps(
    name: String,
    propsName: String,
    content: String,
    knownTypes: Map<String, String>,
    nullableUndefined: Boolean,
): String? {
    val propsContent = sequenceOf(
        content.substringAfter("export interface ${name}TypeMap<", "")
            .substringBefore("\n}\n"),
        content.substringAfter("export type ${name}TypeMap<", "")
            .substringBefore("\n}>;\n"),
    ).firstOrNull { it.isNotEmpty() }
        ?: return null

    var intrinsicType = propsContent
        .substringBefore(" {\n")
        .let { str ->
            sequenceOf(
                // todo remove when mui migrates on DefaultComponent generic in all places
                str.substringAfter(" D extends React.ElementType = '", ""),
                // v7 collapses the TypeMap header to one line; when the default-component generic is
                // the FIRST param it sits right after `<` with no leading space (Modal/Slider). Match
                // the (distinctive, multi-word) param name without requiring a leading space so the
                // intrinsic element — and thus `HTMLAttributes<…>` — is not dropped.
                str.substringAfter("DefaultComponent extends React.ElementType = '", ""),
                str.substringAfter("RootComponent extends React.ElementType = '", ""),
            ).maxByOrNull { it.length }!!
        }

        .substringBefore("'", "")

    if (intrinsicType.isEmpty()) {
        intrinsicType = propsContent
            .substringBefore(" {\n")
            .substringAfter("RootComponentType extends React.ElementType = '", "")
            .substringBefore("'", "")
    }

    if (name == "AppBar")
        intrinsicType = "div"

    if (name == "Tab")
        intrinsicType = "button"

    val parentType: String? = when {
        "${name}BaseProps & {" in propsContent || "props: AdditionalProps & ${name}BaseProps;" in propsContent
            -> {
            val baseType = "${name}BaseProps"

            if (baseType == "LinkBaseProps") {
                // TODO: Also we need to provide `baseType` here too
                //  Details: But now we skip `baseType`(`LinkBaseProps`) of `LinkProps` because in truth `LinkBaseProps` = `TypographyOwnProps` but there are some inheritance problem  with this type
                INTRINSIC_TYPE_MAP[intrinsicType]
            } else {
                // The root element's attributes come from `OverrideProps<XxxTypeMap, D>` — the default
                // component's props minus the own ones — which this TypeMap-based path does not see.
                // Without them material/system `Grid` and system `Stack` had no `id`/`className`/`style`.
                val intrinsicProps = if (name.startsWith("List")) {
                    "react.dom.html.HTMLAttributes<web.html.HTMLElement>"
                } else INTRINSIC_TYPE_MAP[intrinsicType]

                sequenceOf(baseType, intrinsicProps)
                    .filterNotNull()
                    .joinToString(",\n", "\n")
            }
        }

        "props: ${name}OwnProps & AdditionalProps;" in propsContent
            -> {
            val intrinsicProps = when (propsName) {
                "InputProps" -> "react.dom.html.HTMLAttributes<web.html.HTMLInputElement>"
                else -> INTRINSIC_TYPE_MAP[intrinsicType]
            }

            sequenceOf("${name}OwnProps", intrinsicProps)
                .joinToString(",\n", "\n")
        }

        "props: AdditionalProps & ${name}OwnProps" in propsContent || "props: AdditionalProps &\n    ${name}OwnProps" in propsContent
            -> {
            val intrinsicProps = INTRINSIC_TYPE_MAP[intrinsicType]

            sequenceOf(
                "mui.material.ButtonProps".takeIf { name == "LoadingButton" },
                "${name}OwnProps",
                // v7 wires slots/slotProps into the TypeMap props intersection
                // (`props: AdditionalProps & XxxOwnProps & XxxSlotsAndSlotProps`) rather than via the
                // OwnProps `extends`. Carry the generated `XxxSlotsAndSlotProps` interface as a parent so
                // `slots`/`slotProps` are exposed (e.g. Chip). The interface is emitted by
                // convertSlotsAndSlotPropsAliases; skip when it was dropped to avoid a Modal/Popover diamond.
                "${name}SlotsAndSlotProps".takeIf { "& ${name}SlotsAndSlotProps" in propsContent },
                intrinsicProps,
            ).filterNotNull().joinToString(",\n", "\n")
        }

        "DistributiveOmit<PaperOwnProps" in propsContent
            -> "PaperOwnProps"

        "${name}TypeMap<{" in propsContent
            -> "mui.base.${name}Props"

        else -> INTRINSIC_TYPE_MAP[intrinsicType]
    }

    val membersContent = propsContent
        .let { str ->
            sequenceOf(
                // todo remove when mui migrates on AdditionalProps generic in all places
                str.substringAfter("props: P", ""),
                str.substringAfter("props: AdditionalProps", ""),
            ).maxByOrNull { it.length }!!
        }
        .substringAfter(" & {\n", "")
        .let { str ->
            sequenceOf(
                str.substringBefore(";\n    } &", ""),
                str.substringBefore(";\n    };", ""),
                str.substringBefore(";\n  } &", ""),
                str.substringBefore(";\n  };", ""),
            ).maxByOrNull { it.length }!!
        }

    val hasComponent = ": OverridableComponent<" in content
            || "&\n  OverridableComponent<" in content
            // Slider exposes polymorphism via a type alias (`type SliderComponent = OverridableComponent<…>`)
            // and `declare const Slider: SliderType`, so the `: OverridableComponent<` form never appears.
            || "= OverridableComponent<" in content
            // ButtonBase-derived components are polymorphic too (`<Button component={…}>`); v7 declares
            // them `declare const X: ExtendButtonBase<XTypeMap>`. Without this they lose `PropsWithComponent`
            // (their `… & { component?: React.ElementType }` signal is stripped by dropInlineIntersections).
            || ": ExtendButtonBase<" in content
            // List-derived components (MenuList) are declared `declare const X: ExtendList<XTypeMap>`.
            || ": ExtendList<" in content
            || "& {\n  component?: React.ElementType;\n};" in content

    return if (membersContent.isNotEmpty()) {
        val body = convertMembers(membersContent, knownTypes, nullableUndefined = nullableUndefined)
        val declaration = props(
            propsName = propsName,
            parentType = parentType,
            hasChildren = CHILDREN in body,
            hasClassName = CLASS_NAME in body,
            hasSx = SX in body,
            hasComponent = hasComponent,
        )
        if (body.isBlank()) declaration else "$declaration {\n$body\n}"
    } else {
        props(
            propsName = propsName,
            parentType = if (propsName == "TabListProps") "mui.material.TabsProps" else parentType,
            hasComponent = hasComponent,
        )
    }
}

private val EXCLUDED_PREFIXES = setOf(
    "Map",
    "Overrides",

    // TEMP
    "Header",
)

// Empty-body `@mui/*` interfaces that keep the parents they declare, because those parents are generated and the
// inheritance is the whole declaration: `UseTreeItemContentSlotOwnProps extends
// UseTreeItemContentSlotPropsFromUseTreeItem` (upstream as is) and `UseTreeItemLabelInputSlotOwnProps extends
// TreeItemLabelInputProps` (written that way by `adaptUseTreeItemAugmentations`, adapters/treeview/UseTreeItem.kt).
private val KEEP_EMPTY_BODY_PARENTS = setOf(
    "UseTreeItemContentSlotOwnProps",
    "UseTreeItemLabelInputSlotOwnProps",
)

private fun findAdditionalProps(
    propsName: String,
    content: String,
    keepEmptyBodyParents: Boolean = false,
    knownTypes: Map<String, String> = emptyMap(),
    // See [convertDefinitions].
    jsPlainObject: (String) -> Boolean = { false },
    nullableUndefined: Boolean = false,
): List<String> {
    val plainObjectAnnotation = { interfaceName: String -> if (jsPlainObject(interfaceName)) "@JsPlainObject\n" else "" }

    var delimiters = arrayOf("export interface ", "export default interface ")
    if ("interface BaseTheme" in content)
        delimiters += "interface "

    val bodies = content.splitToSequence(*delimiters)
        .drop(1)
        .toList()

    if (bodies.isEmpty())
        return emptyList()

    return bodies.mapNotNull { body ->
        val interfaceName = body.substringBefore(" ")
            .substringBefore("=")
            .substringBefore("\n")
            .substringBefore("<")

        // x-tree-view spells the bags `useTreeItem` builds for its slots `UseTreeItem<Slot>SlotPropsFromUseTreeItem`;
        // they are spread onto the slot element, so they are props bags like any `*Props`, and the
        // `UseTreeItem<Slot>SlotOwnProps` that extend them stay `react.Props`-based through them.
        val propsLike = interfaceName.endsWith("Props") || interfaceName.endsWith("PropsFromUseTreeItem")
        // TODO: check
        if (propsLike && interfaceName == propsName && interfaceName != "UseButtonProps")
            return@mapNotNull null

        // Empty interfaces like `export interface Typography {}` or
        // `export interface XxxOwnerState\n  extends PartiallyRequired<...> {}` (MUI v6)
        // — drop extends clause we can't parse, emit plain empty external interface.
        // Find the body-opening `{` outside any generic `<...>` clause to ignore default-value
        // braces like `<AdditionalProps = {}>`.
        run {
            var ltDepth = 0
            var bodyBrace = -1
            for (i in body.indices) {
                when (body[i]) {
                    '<' -> ltDepth++
                    '>' -> ltDepth--
                    '{' -> if (ltDepth == 0) {
                        bodyBrace = i; break
                    }
                }
            }
            if (bodyBrace > 0) {
                val afterBrace = body.substring(bodyBrace + 1).trimStart()
                if (afterBrace.startsWith("}")) {
                    // Preserve TS type parameters so generic usages (e.g. `DatePickerSlots<TDate>`)
                    // still resolve. Strip `extends X` bounds — we just need the param names.
                    val afterName = body.substring(interfaceName.length)
                    val typeParams = if (afterName.startsWith("<")) {
                        var d = 0
                        var end = -1
                        for (i in afterName.indices) {
                            when (afterName[i]) {
                                '<' -> d++
                                '>' -> {
                                    d--; if (d == 0) {
                                        end = i; break
                                    }
                                }
                            }
                        }
                        if (end > 0) {
                            afterName.substring(1, end)
                                .split(",")
                                .map { it.trim().substringBefore(" ").substringBefore("=").trim() }
                                .filter { it.isNotEmpty() }
                                .joinToString(", ", "<", ">")
                        } else ""
                    } else ""
                    // Empty `*Overrides` interfaces (CheckboxPropsSizeOverrides, AlertCloseButtonSlotPropsOverrides,
                    // etc.) are TS declaration-merging hooks for theme extensions. They have no runtime
                    // meaning in Kotlin — drop them.
                    if (interfaceName.endsWith("Overrides"))
                        return@mapNotNull null
                    // An empty-body interface's `extends` is intentionally dropped here: in `@mui/*` its
                    // parents are usually internal/non-generated (DigitalClockOnlyProps,
                    // BaseDatePickerSlots, …) and keeping them yields unresolved references. A props-like
                    // interface still needs a `react.Props` base so any `FC<…Props>` built on it satisfies
                    // the `P : Props` bound.
                    // EXCEPTIONS: `keepEmptyBodyParents` for the whole Base UI target, the names in
                    // KEEP_EMPTY_BODY_PARENTS, plus a whitelisted v9 aggregator whose parents ARE generated but
                    // rejected as parents elsewhere (`ExportedValidateDateProps extends DayValidationProps, …`
                    // from internals/models/validation) — all keep their real inheritance.
                    val base = when {
                        // The 4 validation parents are generated (internals/models/validation.d.ts → validation.kt)
                        // and carry minDate/maxDate/shouldDisable*; keep this aggregate's inheritance.
                        interfaceName == "ExportedValidateDateProps"
                            -> ":\nDayValidationProps,\nMonthValidationProps,\nYearValidationProps,\nBaseDateValidationProps"

                        // Material `Shape extends SystemShape {}` (createThemeFoundation.d.ts): the parent is the
                        // generated `mui.system.Shape`, and it is the whole surface (`borderRadius`).
                        "extends SystemShape {}" in body
                            -> " : mui.system.Shape"

                        "extends SystemShapeOptions {}" in body
                            -> " : mui.system.ShapeOptions"

                        // Base UI: the declared parent is a generated sibling, so it is read off the
                        // source like a non-empty interface's would be. What it restores is the whole of
                        // the declaration — `SliderControlState extends SliderRootState {}` has no members
                        // of its own, so without the parent the state a `className { state -> … }` helper
                        // closes over is empty. 39 of the package's 67 `<Part>State` declarations have
                        // this shape. It also covers the event-details interfaces `interfaceEventDetails`
                        // (BaseUi.kt) produces from a verbatim alias, which name a *specific* parent
                        // (`MenuCheckboxItemChangeEventDetails` aliases `MenuRoot.ChangeEventDetails`, not
                        // the shared base) — reading it means they keep `preventUnmountOnClose`.
                        keepEmptyBodyParents || interfaceName in KEEP_EMPTY_BODY_PARENTS
                            -> findParentType(body)
                            ?.let { " : $it" }
                            ?: if (propsLike) " : react.Props" else ""

                        interfaceName.endsWith("Props") -> " : react.Props"
                        else -> ""
                    }
                    return@mapNotNull plainObjectAnnotation(interfaceName) + "external interface $interfaceName$typeParams$base"
                }
            }
        }

        if (interfaceName == "ValueLabelProps" || interfaceName == "UseButtonProps")
            return@mapNotNull null

        if (interfaceName == "ExtendableDateType")
            return@mapNotNull null

        if (!propsLike && EXCLUDED_PREFIXES.any { interfaceName.endsWith(it) })
            return@mapNotNull null

        val parentType = findParentType(body)

        val membersContent = when (interfaceName) {
            "ListItemButtonOwnProps",

            "InputBaseComponentProps",
            "CustomSystemProps",

            "CalendarPickerSlotsComponent",
            "CalendarPickerSlotsComponentsProps",

            "ClockPickerSlotsComponent",
            "ClockPickerSlotsComponentsProps",

            "DatePickerSlotsComponent",
            "DatePickerSlotsComponentsProps",

            "DateTimePickerSlotsComponent",
            "DateTimePickerSlotsComponentsProps",

            "DesktopDatePickerSlotsComponent",
            "DesktopDatePickerSlotsComponentsProps",

            "DesktopDateTimePickerSlotsComponent",
            "DesktopDateTimePickerSlotsComponentsProps",

            "DesktopTimePickerSlotsComponent",
            "DesktopTimePickerSlotsComponentsProps",

            "MobileDatePickerSlotsComponent",
            "MobileDatePickerSlotsComponentsProps",

            "MobileDateTimePickerSlotsComponent",
            "MobileDateTimePickerSlotsComponentsProps",

            "MobileTimePickerSlotsComponent",
            "MobileTimePickerSlotsComponentsProps",

            "StaticDatePickerSlotsComponent",
            "StaticDatePickerSlotsComponentsProps",

            "StaticDateTimePickerSlotsComponent",
            "StaticDateTimePickerSlotsComponentsProps",

            "StaticTimePickerSlotsComponents",
            "StaticTimePickerSlotsComponentsProps",

            "TimePickerSlotsComponent",
            "TimePickerSlotsComponentsProps",
                -> ""

            "Spacing",
                -> return@mapNotNull convertSpacing(
                name = interfaceName,
                body = body.substringAfter("{\n")
                    .substringBefore("\n}\n")
                    .trimIndent()
            )

            "MixinsOptions",
                -> body.substringAfter("{\n")
                .substringBefore("\n}\n")

            else
                -> body.substringAfter("{\n")
                .substringBefore(";\n}\n")
        }

        val isPlainObject = jsPlainObject(interfaceName)
        var propsBody = when {
            interfaceName.endsWith("Actions")
                -> convertMethods(membersContent)

            interfaceName == "IUtils"
                -> convertDateUtils(membersContent)

            else -> convertMembers(membersContent, knownTypes, readOnly = isPlainObject, nullableUndefined = nullableUndefined)
        }

        when (interfaceName) {
            "RichTreeViewPropsBase",
                -> propsBody = propsBody.replace("override var sx:", "var sx:")
            "CssVarsTheme" -> propsBody = propsBody
                .replace("val typography:", "override val typography:")
                .replace("val breakpoints:", "override val breakpoints:")
        }

        propsBody = fixTransitionOverrides(parentType, propsBody)

        if (parentType != null && ("mui.system.Theme" in parentType || "BaseTheme" in parentType)) {
            propsBody = sequenceOf(
                "mixins",
                "components",
                "slots",
                "palette",
                "shadows",
                "transitions",
                "typography",
                "zIndex",
            ).fold(propsBody) { acc, propName ->
                val modifier = if (isPlainObject) "val" else "var"
                acc.replace("$modifier $propName:", "override $modifier $propName:")
            }
        }

        val hasChildren = CHILDREN in propsBody
        var declaration = when {
            propsLike || hasChildren
                -> props(
                propsName = interfaceName,
                parentType = parentType,
                hasChildren = hasChildren,
                hasClassName = CLASS_NAME in propsBody,
                hasSx = SX in propsBody,
            )

            interfaceName.endsWith("Params") || interfaceName == "UsePaginationItem"
                -> props(interfaceName, parentType, hasChildren = false)

            else -> "external interface $interfaceName" +
                    if (parentType != null) ": $parentType" else ""
        }

        when (interfaceName) {
            "AccordionRootState" -> {
                require(body.startsWith("AccordionRootState<Value = any>") &&
                        knownTypes["AccordionValue<Value>"] == "AccordionValue<Value>") {
                    "Unsupported AccordionRootState parameters"
                }
                declaration += "<out Value>"
            }

            // Select splits its main root props into a generated common receiver and sealed
            // mode-specific carriers. The common receiver is an additional interface in that file.
            "SelectRootCommonProps",
                -> {
                require(body.startsWith("SelectRootCommonProps<Value = unknown>")) {
                    "Unsupported SelectRootCommonProps parameters"
                }
                declaration = declaration.replaceFirst(":", "<Value>:")
            }

            "UseAutocompleteProps",
                -> declaration = declaration.replaceFirst(":", "<Value>:")

            "SelectOption",
            "SelectOptionDefinition",
            "UseOptionParameters",
            "AutocompleteChangeDetails",
            "AutocompleteGroupedOption",
            "UseAutocompleteRenderedOption",
            "UseAutocompleteReturnValue",
            "CreateFilterOptionsConfig",
            "FilterOptionsState",
                -> declaration += "<Value>"

            "AutocompleteOwnerState",
                -> declaration = declaration.replaceFirst(":", "<Value>:")

            "BrowserAutofillAction",
                -> declaration += "<OptionValue>"

            "UseSelectSingleParameters",
            "UseSelectMultiParameters",
            "UseSelectSingleResult",
            "UseSelectMultiResult",
                -> declaration += "<TValue>"

            // v9 declares `MultiSectionDigitalClockOption<TSectionValue extends number | string>` — keep
            // the real param name (TSectionValue ∈ KNOWN_TYPES) so `value`/callbacks stay typed, not Any.
            "MultiSectionDigitalClockOption",
                -> declaration += "<TSectionValue>"

            "ToastObject",
            "ToastManager",
            "ToastManagerAddOptions",
            "ToastManagerUpdateOptions",
            "UseToastManagerReturnValue",
                -> declaration = if (":" in declaration) declaration.replaceFirst(":", "<Data>:") else declaration + "<Data>"

            "ToastManagerPromiseOptions",
                -> declaration = if (":" in declaration) declaration.replaceFirst(":", "<Value, Data>:") else declaration + "<Value, Data>"

            "ListState",
                -> declaration += "<ItemValue>"

            "SelectInternalState",
                -> declaration = declaration.replaceFirst(
                "SelectInternalState",
                "SelectInternalState<OptionValue>"
            )

            "UseListParameters",
                -> declaration += "<ItemValue, State, CustomAction, CustomActionContext>"

            "UseSelectParameters",
                -> declaration += "<OptionValue, Multiple>"

            "UseSelectReturnValue",
                -> declaration += "<Value, Multiple>"

            "SelectOwnerState",
                -> declaration = declaration.replaceFirst(
                "SelectOwnerState",
                "SelectOwnerState<TValue> : SelectOwnProps<TValue>"
            )

            "OptionOwnProps",
            "SelectOwnProps",
                -> declaration = declaration.replaceFirst(":", "<OptionValue>:")

            "OptionProps",
                -> declaration = declaration.replaceFirst(":", "<TValue>: OptionProps<TValue>")

            "SelectProps",
                -> declaration = declaration.replaceFirst(":", "<TValue>: SelectProps<TValue>")

            // NB: v9 made DateCalendarSlots non-generic (TDate removed) — no longer add `<TDate>`.
            "DatePickerSlots",
            "DateTimePickerSlots",
            "DesktopDatePickerSlots",
            "DesktopDateTimePickerSlots",
            "DesktopTimePickerSlots",
            "MobileDatePickerSlots",
            "TimePickerSlots",
                -> declaration += "<TDate>"

            "MobileDateTimePickerSlots",
            "MobileTimePickerSlots",
                -> declaration += "<TDate, TView>"

            "ExportedClockPickerProps",
            "ExportedMonthPickerProps",
            "ExportedYearPickerProps",
            "BaseDateRangePickerProps",
                // NB: v9 made DateCalendarSlotProps / ExportedDateCalendarProps / PickersCalendarHeaderSlotProps
                // non-generic (TDate removed) — no longer inject `<TDate>`.
                -> declaration = declaration.replaceFirst(":", "<TDate>:")

            "DatePickerSlotProps",
            "DateTimePickerSlotProps",
            "DesktopDatePickerSlotProps",
            "DesktopDateTimePickerSlotProps",
            "DesktopTimePickerSlotProps",
            "MobileDatePickerSlotProps",
            "TimePickerSlotProps",
                -> declaration = declaration.replaceFirst(":", "<TDate, TEnableAccessibleFieldDOMStructure>:")

            "MobileDateTimePickerSlotProps",
            "MobileTimePickerSlotProps",
                -> declaration = declaration.replaceFirst(":", "<TDate, TView, TEnableAccessibleFieldDOMStructure>:")

            "DateIOFormats",
                -> declaration += "<TLibFormatToken: Any>"

            "IUtils",
                -> declaration += "<TDate, TLocale>"

            "UseSelectResult",
                -> declaration = declaration.replaceFirst("UseSelectResult", "UseSelectResult<TValue>")

            "UseListboxParameters",
                -> declaration = declaration.replaceFirst("UseListboxParameters", "UseListboxParameters<TOption>")

            "ListboxState",
                -> declaration = declaration.replaceFirst("ListboxState", "ListboxState<TOption>")
        }

        val annotations = plainObjectAnnotation(interfaceName) + when (interfaceName) {
            "SliderValueLabelProps" -> "@Suppress(\"VIRTUAL_MEMBER_HIDDEN\")\n"
            else -> ""
        }

        val formattedBody = if (propsBody.isBlank()) "" else " {\n$propsBody\n}"
        if (interfaceName == "SliderControlProps") {
            println("SliderControlProps propsBody: '${propsBody}'")
            println("SliderControlProps formattedBody: '${formattedBody}'")
        }
        annotations + declaration + formattedBody
    }
}

private fun props(
    propsName: String,
    parentType: String? = null,
    hasChildren: Boolean = false,
    hasClassName: Boolean = false,
    hasSx: Boolean = false,
    hasComponent: Boolean = false,
): String {
    val baseInterfaces = mutableListOf<String>()
    if (hasChildren)
        baseInterfaces += "react.PropsWithChildren"
    if (hasClassName)
        baseInterfaces += "react.PropsWithClassName"
    if (hasSx)
        baseInterfaces += "mui.system.PropsWithSx"
    if (hasComponent)
        baseInterfaces += "mui.types.PropsWithComponent"

    if (propsName == "InputOwnProps")
        baseInterfaces += "InputBaseProps"

    if (propsName in setOf("FormLabelProps", "InputLabelProps"))
        baseInterfaces += "FormLabelOwnProps"

    if (propsName == "ModalProps" && hasClassName)
        baseInterfaces += "mui.base.ModalProps"

    if (propsName == "AppBarProps" || propsName == "AccordionProps")
        baseInterfaces += "PaperProps"


    if (
    // TODO: Commented props has conflicts by intrinsic types
        propsName in setOf(
//            "AccordionSummaryProps",
            "BottomNavigationActionProps",
            "CardActionAreaProps",
            "IconButtonProps",
            "FabProps",
//            "ListItemProps",
//            "ListItemButtonProps",
//            "MenuItemProps",
            "StepButtonProps",
//            "TabProps",
//            "TableSortLabelProps",
            "ToggleButtonProps",
        )
    ) {
        baseInterfaces += "ButtonBaseProps"
    }

    if (propsName == "PopperProps" && hasSx)
        baseInterfaces += "mui.base.PopperProps"

    if (propsName == "StepProps")
        baseInterfaces += "mui.system.StandardProps"

    if (propsName == "StepperProps")
        baseInterfaces += listOf("mui.system.StandardProps", "PaperProps")

    if (propsName == "InputLabelOwnProps")
        baseInterfaces += "react.PropsWithChildren"

    if (propsName == "AlertProps")
        baseInterfaces += "AlertSlots"

    baseInterfaces
        .tryToAddInheritanceInterfaces(propsName)

    val parentTypes = when {
        parentType == null
            -> if (baseInterfaces.size > 1) {
            baseInterfaces.distinct().joinToString(",\n", "\n")
        } else baseInterfaces.firstOrNull() ?: "react.Props"

        baseInterfaces.isNotEmpty()
            -> {
            // Dedupe: parentType may already contain entries that tryToAddInheritanceInterfaces
            // re-adds (e.g. Card's CardOwnProps already extends PaperOwnProps in v6).
            val existingTokens = parentType.removePrefix("\n")
                .split(",")
                .map { it.trim() }
                .toSet()
            sequenceOf(parentType.removePrefix("\n"))
                .plus(baseInterfaces.filter { it !in existingTokens })
                .joinToString(",\n", "\n")
        }

        "\n" in parentType
            -> parentType

        else -> "\n" + parentType
    }

    return "external interface $propsName: $parentTypes"
}

// TODO: This is a WA for inheritance error. Try to avoid somehow...
//  `Types of inherited var-properties do not match:
//  public abstract var classes: AppBarClasses? defined in mui.material.AppBarProps,
//  public abstract var classes: PaperClasses? defined in mui.material.PaperProps`
private fun MutableList<String>.tryToAddInheritanceInterfaces(
    propsName: String,
) {
    if (propsName == "AppBarOwnProps")
        this += "PaperProps"

    if (propsName == "BottomNavigationActionOwnProps")
        this += "ButtonBaseProps"

    if (propsName == "CardActionAreaOwnProps")
        this += "ButtonBaseProps"

    if (propsName == "CardOwnProps")
        this += "PaperOwnProps"

    if (propsName == "CardHeaderOwnProps")
        this += INTRINSIC_TYPE_MAP.getValue("div")

    if (propsName == "ChipOwnProps")
        this += INTRINSIC_TYPE_MAP.getValue("div")

    if (propsName == "FabOwnProps")
        this += "ButtonBaseProps"

    if (propsName == "IconButtonOwnProps")
        this += "ButtonBaseProps"

    if (propsName == "InputLabelOwnProps")
        this += "FormLabelOwnProps"

    if (propsName == "MenuItemOwnProps")
        this += INTRINSIC_TYPE_MAP.getValue("li")

    if (propsName == "StepButtonOwnProps")
        this += "ButtonBaseProps"

    if (propsName == "StepperOwnProps")
        this += "PaperProps"

    if (propsName == "SvgIconOwnProps")
        this += INTRINSIC_TYPE_MAP.getValue("svg")

    if (propsName == "TabOwnProps")
        this += INTRINSIC_TYPE_MAP.getValue("button")

    if (propsName == "ToggleButtonOwnProps")
        this += "ButtonBaseProps"
}

private fun findComponent(
    name: String,
    propsName: String,
    declaration: String,
    content: String,
    type: String = "FC",
): String? {
    if (declaration !in content)
        return null

    if (name.isUtilityFunctionName() || name.startsWith("z"))
        return null

    var comment = content.substringBefore("\n$declaration")
    comment = when {
        "\n\n" in comment
            -> comment.substringAfterLast("\n\n")

        ";\n/**" in comment
            -> comment.substringAfterLast(";\n")

        "}\n/**" in comment
            -> comment.substringAfterLast("}\n")

        else -> comment.substringAfterLast("};\n")
    }

    if (comment.startsWith("export "))
        comment = comment
            .substringAfterLast(";\n")
            .substringAfterLast("}\n")

    // The `substringAfterLast(...)` chain above returns the ENTIRE prefix when its delimiter is
    // absent (e.g. v7 internal/SwitchBase, whose `declare const` has no preceding JSDoc and whose
    // body has no `};\n`/`\n\n` marker). Guard against dumping the whole raw body as a "comment":
    // a real doc comment is a trailing JSDoc block.
    if (!comment.trimEnd().endsWith("*/"))
        comment = ""

    if (name == "PickersActionBar")
        comment = ""

    val typeParameter = when {
        name == "LoadingButton" -> "mui.material.ButtonProps"

        else -> when (propsName) {
            "CalendarPickerProps",
            "ClockPickerProps",
            "DateRangePickerProps",
            "DateRangePickerDayProps",
            "MonthPickerProps",
            "PickersDayProps",
            "YearPickerProps",

            "AutocompleteProps",
            "SelectProps",
            "RichTreeViewProps",

            "MultiSelectProps",
            "OptionProps",
            "DateTimeFieldProps",
                -> "$propsName<*>"

            // NB: MUI-X v9 removed the `TDate` generic from most picker props (they now use the global
            // `PickerValidDate`), so they are non-generic and fall through to `else -> propsName`:
            // DatePickerProps / TimePickerProps / DateTimePickerProps, Desktop*/Mobile* variants,
            // LocalizationProviderProps, MonthCalendarProps, YearCalendarProps, DigitalClockProps,
            // MultiSectionDigitalClockProps, TimeClockProps, PickersCalendarHeaderProps.

            else -> propsName
        }
    }

    val jsNameDefault = optionalJsNameDefaultAnnotation(content)

    return "$comment\n" +
            jsNameDefault +
            "external val $name: react.$type<$typeParameter>"
}

private fun optionalJsNameDefaultAnnotation(
    content: String,
): String =
    if ("export default" in content || "export { default " in content) {
        "@JsName(\"default\")\n"
    } else {
        ""
    }
