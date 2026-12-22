package karakum.mui

import java.io.File

// Base UI (`@base-ui/react`) — successor of the frozen `@mui/base`. Its `.d.ts` layout differs from
// every `@mui/*` package, so the traversal lives here instead of reusing the MUI directory scans.
//
// Layout, per module (e.g. `menu/`):
//   index.d.ts         `export * as Menu from "./index.parts.js"` + `export type *` of every part
//   index.parts.d.ts   the authoritative part list: `export { MenuPopup as Popup } from "./popup/MenuPopup.js"`
//   <kebab-part>/<PascalName>.d.ts        the part itself (props / state / event types)
//   <kebab-part>/<PascalName>Context.d.ts internal React context — not public API
//   <kebab-part>/<PascalName>DataAttributes.d.ts, …CssVars.d.ts   data-* / --css-var string constants
//   store/, utils/, use<Part>.d.ts        internal plumbing
//
// Driving generation off `index.parts.d.ts` rather than walking for `*.d.ts` is deliberate: a walk
// would also pick up Context / store / utils files plus a `.d.mts` twin of each. Metadata is generated
// separately from the DataAttributes / CssVariables namespace re-exports of the public index.d.ts.

/**
 * One entry of a module's `index.parts.d.ts`.
 *
 * `export { MenuPopup as Popup } from "./popup/MenuPopup.js"` →
 * alias `Popup`, declaredName `MenuPopup`, and the resolved `MenuPopup.d.ts`.
 */
internal data class BaseUiPart(
    /** Name inside the JS namespace object: `Menu.Popup` → `Popup`. */
    val alias: String,
    /** Name of the flat declaration the module actually exports: `MenuPopup`, `MenuPopupProps`, … */
    val declaredName: String,
    val file: File,
)

internal data class BaseUiModule(
    /** npm subpath and output package segment: `menu`, `number-field` → `numberField`. */
    val id: String,
    /**
     * Name of the namespace object the module exports (`Menu`), or `null` for a module that exports its
     * values directly. See [parseBaseUiNamespace].
     */
    val namespace: String?,
    val parts: List<BaseUiPart>,
    val functions: List<BaseUiPart> = emptyList(),
)

/**
 * Parses a module's `index.parts.d.ts` into its part list.
 *
 * Handles the three binding shapes present in 1.6.0:
 *  - renamed:  `export { MenuPopup as Popup } from "./popup/MenuPopup.js"`
 *  - verbatim: `export { Separator } from "../separator/Separator.js"` (shared part, note the `../`)
 *  - multiple: `export { MenuHandle as Handle, createMenuHandle as createHandle } from "./store/MenuHandle.js"`
 */
internal fun parseBaseUiParts(
    indexPartsFile: File,
    includeInternals: Boolean = false,
): List<BaseUiPart> {
    val moduleDir = indexPartsFile.parentFile

    return EXPORT_CLAUSE.findAll(indexPartsFile.readText())
        .filter { includeInternals || !it.groupValues[2].contains("/internals/") }
        .flatMap { match ->
            val (bindings, path) = match.destructured

            // "./popup/MenuPopup.js" → MenuPopup.d.ts next to it; "../separator/Separator.js" escapes
            // the module, which is how shared parts (Menu.Separator) are wired.
            val file = moduleDir.resolve(path.removeSuffix(".js") + ".d.ts").normalize()

            bindings.split(",")
                .map { it.trim() }
                .filter { it.isNotEmpty() }
                // `export { type Orientation } from "../internals/types.js"` (toolbar) re-exports a type,
                // not a part: it names no value, and its target is `internals/`, which is not generated.
                // Left in, its "alias" would be the two words `type Orientation` — not a Kotlin
                // identifier, and so not usable as a member name of the namespace object.
                .filter { !it.startsWith("type ") }
                .map { binding ->
                    val declaredName = binding.substringBefore(" as ").trim()
                    val alias = binding.substringAfter(" as ", declaredName).trim()
                    BaseUiPart(alias = alias, declaredName = declaredName, file = file)
                }
        }
        .toList()
}

private val EXPORT_CLAUSE = Regex("""export\s*\{([^}]*)}\s*from\s*"([^"]*)";""")

// Ignore comments and formatting, but keep token boundaries such as "readonly baseUIHandlerPrevented".
internal fun baseUiDeclarationTokens(source: String): List<String> =
    Regex("""/\*.*?\*/|//[^\r\n]*|'[^']*'|"[^"]*"|[\w$]+|\S""", RegexOption.DOT_MATCHES_ALL)
        .findAll(source).map { it.value }
        .filterNot { it.startsWith("/*") || it.startsWith("//") }
        .toList()

internal fun File.requireBaseUiDeclarations(vararg declarations: String) {
    val tokens = baseUiDeclarationTokens(readText())
    for (declaration in declarations) {
        val expected = baseUiDeclarationTokens(declaration)
        require(tokens.asSequence().windowed(expected.size).count { it == expected } == 1) {
            "Unsupported Base UI declaration in $name: ${declaration.trim()}"
        }
    }
}

// These components have a single Value parameter, which their props and callbacks can preserve without
// the deferred generic/conditional-type engine. FC<Props<*>> supports the standard React DSL
// specialization: RadioGroup<RadioGroupProps<String>> { ... }.
//
// Each maps to the parameter lists its props may declare; any other list fails generation, so an
// upstream change to the contract is noticed rather than erased. Radio's parameter is unconstrained.
// Toggle's `Value extends string` is emitted unbounded as well — Kotlin gains nothing from
// `Value : String`: String is final and seskar string unions are not its subtypes — and the bound is
// recorded in the component's documentation instead (see baseUiValueBound).
private val BASE_UI_VALUE_PARAMETERS = mapOf(
    "AccordionRoot" to setOf("Value = any"),
    "RadioRoot" to setOf("Value", "Value = any", "Value = unknown"),
    "RadioGroup" to setOf("Value", "Value = any", "Value = unknown"),
    "Toggle" to setOf("Value extends string", "Value extends string = string"),
    "ToggleGroup" to setOf("Value extends string", "Value extends string = string"),
    "NavigationMenuRoot" to setOf("Value = any"),
    // SelectRoot's two mode-specific carriers are emitted separately; the generated common
    // receiver keeps the same unconstrained item type for label/serialization/equality callbacks.
    "SelectRootCommon" to setOf("Value = unknown"),
)

private val BASE_UI_PAYLOAD_PARAMETERS = mapOf(
    "MenuRoot" to setOf("Payload = unknown"),
    "MenuTrigger" to setOf("Payload = unknown"),
    "TooltipRoot" to setOf("Payload = unknown"),
    "TooltipTrigger" to setOf("Payload = unknown"),
    "PreviewCardRoot" to setOf("Payload = unknown"),
    "PreviewCardTrigger" to setOf("Payload = unknown"),
    "PopoverRoot" to setOf("Payload = unknown"),
    "PopoverTrigger" to setOf("Payload = unknown"),
    "DialogRoot" to setOf("Payload = unknown"),
    "DialogTrigger" to setOf("Payload = unknown"),
    "AlertDialogRoot" to setOf("Payload = unknown"),
    "AlertDialogTrigger" to setOf("Payload = unknown"),
    "DrawerRoot" to setOf("Payload = unknown"),
    "DrawerTrigger" to setOf("Payload = unknown"),
)

private val BASE_UI_GENERIC_PARAMETERS = BASE_UI_VALUE_PARAMETERS + BASE_UI_PAYLOAD_PARAMETERS
private val BASE_UI_GENERIC_PARAMETER_NAMES =
    BASE_UI_VALUE_PARAMETERS.keys.associateWith { "Value" } +
            BASE_UI_PAYLOAD_PARAMETERS.keys.associateWith { "Payload" }

internal val BASE_UI_VALUE_COMPONENTS: Set<String> = BASE_UI_VALUE_PARAMETERS.keys
internal val BASE_UI_PAYLOAD_PROPS: Set<String> = BASE_UI_PAYLOAD_PARAMETERS.keys.mapTo(mutableSetOf()) { "${it}Props" }
private val BASE_UI_GENERIC_COMPONENTS: Set<String> = BASE_UI_GENERIC_PARAMETERS.keys

private fun requireBaseUiValueParameters(
    componentName: String,
    parameters: String,
) {
    require(parameters in BASE_UI_VALUE_PARAMETERS.getValue(componentName)) {
        "Unexpected Base UI value parameters on ${componentName}Props: $parameters"
    }
}

private fun requireBaseUiGenericParameters(
    componentName: String,
    parameters: String,
) {
    require(parameters in BASE_UI_GENERIC_PARAMETERS.getValue(componentName)) {
        "Unexpected Base UI type parameters on ${componentName}Props: $parameters"
    }
}

private fun baseUiComponentPropsType(componentName: String): String =
    componentName + "Props" + when {
        componentName == "ComboboxRoot" -> "<*, *>"
        componentName in BASE_UI_GENERIC_COMPONENTS || componentName in setOf("AutocompleteRoot", "SelectRoot", "Form") -> "<*>"
        else -> ""
    }

/**
 * Reads the name of the module's namespace object from its `index.d.ts`:
 *
 *     export * as Menu from "./index.parts.js";
 *
 * This namespace exports the component parts, even when `index.d.ts` also exposes metadata namespaces,
 * and is the public way to reach those parts at runtime — see [baseUiNamespaceObject].
 *
 * Read rather than derived from [BaseUiModule.id]: kebab-to-Pascal would give `OtpField` for
 * `otp-field`, whose namespace is actually `OTPField`. `null` for the modules that export their values
 * directly and have no namespace object — the 13 flat ones plus `csp-provider` / `direction-provider`,
 * which do have an `index.parts.d.ts`.
 */
internal fun parseBaseUiNamespace(
    indexFile: File,
): String? {
    if (!indexFile.exists())
        return null

    return NAMESPACE_EXPORT.find(indexFile.readText())
        ?.groupValues?.get(1)
}

private val NAMESPACE_EXPORT = Regex("""export \* as (\w+) from "\./index\.parts\.js";""")

/**
 * Discovers the public modules of `@base-ui/react` from its `exports` map keys, which is also what
 * bounds what can be imported at runtime: the map has no wildcard entries, so only these subpaths
 * exist. The `internals` subpaths and type-only helpers are excluded — they are not public API.
 *
 * NB: no `/`-star glob in this KDoc — Kotlin nests block comments, so it would open one.
 */
internal fun baseUiModules(
    reactDir: File,
    include: Set<String>,
): List<BaseUiModule> =
    include.sorted()
        .mapNotNull { id ->
            val dir = reactDir.resolve(id)
            val indexParts = dir.resolve("index.parts.d.ts")

            val index = dir.resolve("index.d.ts")
            LOCAL_STARS[id]?.let { star ->
                return@mapNotNull BaseUiModule(id, null, emptyList(), parseBaseUiLocalStarExports(index, id, star))
            }
            val namespace = parseBaseUiNamespace(index)
            val menuFilter = if (id == "menu") {
                require(namespace == "Menu") { "Missing or unsupported Menu namespace export" }
                baseUiMenuFilterExport(indexParts, index)
            } else null
            if (!index.exists()) {
                println("Skipping Base UI module '$id': no index.d.ts")
                return@mapNotNull null
            }

            if (namespace != null)
                return@mapNotNull BaseUiModule(
                    id,
                    namespace,
                    (parseBaseUiParts(indexParts) + listOfNotNull(menuFilter)).filter { it.file.exists() },
                )

            val bindings = if (indexParts.exists())
                resolveOuterExportRenames(parseBaseUiParts(indexParts, includeInternals = true), index)
            else
                parseBaseUiParts(index, includeInternals = true)

            val inlineFunctions = baseUiFunctionNames(index.readText()).map { BaseUiPart(it, it, index) }
            val (functions, parts) = (bindings + inlineFunctions)
                .filter { it.file.exists() }
                .partition(::isBaseUiFunction)

            BaseUiModule(id, null, parts.filterNot { it.file.startsWith(reactDir.resolve("internals")) }, functions)
        }
        .filter { it.parts.isNotEmpty() || it.functions.isNotEmpty() }

private data class LocalStar(
    val target: String,
    val values: List<Pair<String, String>>,
    val internalTypes: List<String> = emptyList(),
)

private val LOCAL_STARS = mapOf(
    "use-render" to LocalStar(
        target = "useRender",
        values = listOf("function" to "useRender", "namespace" to "useRender"),
        internalTypes = listOf("ComponentRenderFn", "HTMLProps"),
    ),
    "merge-props" to LocalStar(
        target = "mergeProps",
        values = List(4) { "function" to "mergeProps" } + listOf(
            "function" to "mergePropsN",
            "function" to "makeEventPreventable",
            "function" to "mergeClassNames",
        ),
    ),
)

/** Check each entry point and all value declarations before collapsing overloads to named JS imports. */
private fun parseBaseUiLocalStarExports(indexFile: File, id: String, star: LocalStar): List<BaseUiPart> {
    require(indexFile.isFile) { "Missing Base UI $id entry point: $indexFile" }
    val comments = Regex("""/\*.*?\*/|//[^\n]*""", RegexOption.DOT_MATCHES_ALL)
    val content = comments.replace(indexFile.readText(), " ")
    val valueExport = Regex("""export\s+\*\s+from\s+["']\./${star.target}\.js["']\s*;""")
    val value = requireNotNull(valueExport.findAll(content).singleOrNull()) {
        "Missing or unsupported Base UI $id local value star export"
    }
    val remaining = content.removeRange(value.range).trim()
    if (star.internalTypes.isEmpty()) {
        require(remaining.isEmpty()) { "Unsupported Base UI $id entry point exports: $remaining" }
    } else {
        val typeExport = Regex("""export\s+type\s*\{([^}]*)}\s*from\s+["']\.\./internals/types\.js["']\s*;""")
        val types = requireNotNull(typeExport.matchEntire(remaining)) {
            "Missing or unsupported Base UI $id type-only exports: $remaining"
        }
        require(types.groupValues[1].split(',').map(String::trim).filter(String::isNotEmpty).sorted() == star.internalTypes) {
            "Unsupported Base UI $id type-only exports: ${types.groupValues[1]}"
        }
    }

    val file = indexFile.parentFile.resolve("${star.target}.d.ts")
    require(file.isFile) { "Missing Base UI $id value declaration: $file" }
    // The merge-props declaration ends with an empty module marker. Other re-exports are unsupported.
    val declaration = comments.replace(file.readText(), " ").replace(Regex("""\bexport\s*\{\s*}\s*;\s*$"""), "")
    val values = Regex("""\bexport\b(?:\s+declare)?(?:\s+(\w+)\s+([\w$]+))?""")
        .findAll(declaration).map { it.groupValues[1] to it.groupValues[2] }
        .filterNot { it.first == "type" || it.first == "interface" }.toList()
    require(values == star.values) { "Unsupported Base UI $id value exports: $values" }
    return values.filter { it.first == "function" }.map { it.second }.distinct().map { BaseUiPart(it, it, file) }
}

/**
 * Resolves outer export renames from a module's `index.d.ts` when the module exports its values
 * directly from `./index.parts.js` without a namespace object (e.g. `direction-provider`, where
 * `index.parts.d.ts` exports `DirectionProvider as Provider` and `index.d.ts` re-exports
 * `Provider as DirectionProvider`).
 */
internal fun resolveOuterExportRenames(
    parts: List<BaseUiPart>,
    indexFile: File,
): List<BaseUiPart> {
    val inner = parts.associateBy { it.alias }
    val indexParts = indexFile.resolveSibling("index.parts.d.ts")
    return parseBaseUiParts(indexFile, includeInternals = true).mapNotNull { outer ->
        if (outer.file == indexParts) inner[outer.declaredName]?.copy(alias = outer.alias) else outer
    }
}

/**
 * Extracts the JSDoc documentation comment preceding the declaration of [declaredName] in [file],
 * if present.
 */
internal fun extractComponentKDoc(
    file: File,
    declaredName: String,
): String? {
    if (!file.exists())
        return null

    val content = file.readText()
    val pattern = Regex("""(?m)^export\s+declare\s+(?:const|function)\s+$declaredName\b""")
    val start = pattern.find(content)?.range?.first ?: return null
    val prefix = content.take(start).trimEnd()
    if (!prefix.endsWith("*/")) return null
    val doc = prefix.substring(prefix.lastIndexOf("/*").coerceAtLeast(0))
    return doc.takeIf { it.startsWith("/**") }
}

/**
 * Generates the direct component export declaration for a part of a flat module (e.g. `Button`, `Separator`).
 */
internal fun baseUiDirectComponentDeclaration(
    part: BaseUiPart,
): String {
    val kdoc = extractComponentKDoc(part.file, part.declaredName)
        .withValueBoundNote(part)
    val doc = if (kdoc != null) "$kdoc\n" else ""
    return "${doc}external val ${part.alias}: react.FC<${baseUiComponentPropsType(part.declaredName)}>"
}

/**
 * The `extends` bound of the value parameter of a [BASE_UI_VALUE_COMPONENTS] component's props, or
 * `null` when the parameter is unconstrained, the props declare no parameter list, or the component is
 * not one of them:
 *
 *     export interface ToggleProps<Value extends string> extends NativeButtonProps, …
 *
 * Read from the same header that `substituteTypeParameterBounds` validates and strips the bound from,
 * and validated the same way, so the documented bound cannot drift from the one that was removed.
 */
internal fun baseUiValueBound(
    file: File,
    declaredName: String,
): String? {
    if (declaredName !in BASE_UI_VALUE_COMPONENTS || !file.exists())
        return null

    val parameters = Regex("""^export interface ${Regex.escape(declaredName)}Props<((?:[^<>]|<[^<>]*>)*)>""", RegexOption.MULTILINE)
        .find(file.readText())
        ?.groupValues?.get(1)
        ?: return null

    requireBaseUiValueParameters(declaredName, parameters)

    return if (" extends " in parameters)
        parameters.substringAfter(" extends ").substringBefore(" = ").trim()
    else
        null
}

// The props of a bounded value component keep an unbounded Kotlin parameter (see
// BASE_UI_VALUE_PARAMETERS); the upstream bound is recorded in the direct export's documentation.
// A namespace member carries no documentation of its own, which is why baseUiNamespaceObject rejects
// a bounded part.
private fun String?.withValueBoundNote(
    part: BaseUiPart,
): String? {
    val bound = baseUiValueBound(part.file, part.declaredName)
        ?: return this

    // The specialization the note suggests has to satisfy the bound it documents.
    val specialization = when (bound) {
        "string" -> "String"
        else -> error("No Kotlin specialization for the Base UI value bound '$bound' on ${part.declaredName}Props")
    }

    val note = " * Upstream bounds `Value` by `$bound`; the Kotlin parameter of [${part.declaredName}Props] is unbounded.\n" +
            " * Specialize it with a matching type: `${part.alias}<${part.declaredName}Props<$specialization>> { … }`."

    return if (this == null)
        "/**\n$note\n */"
    else
        removeSuffix("*/").trimEnd() + "\n *\n$note\n */"
}

internal data class BaseUiDirectExport(
    val part: BaseUiPart,
    val declaration: String,
)

/**
 * Resolves direct component exports for a module without a namespace object.
 * Returns the list of exposed component declarations, and reports diagnostics for omitted parts.
 */
internal fun baseUiDirectExports(
    module: BaseUiModule,
    declaredTypes: Set<String>,
    reportDiagnostic: (String) -> Unit = ::println,
): List<BaseUiDirectExport> {
    if (module.namespace != null)
        return emptyList()

    val (components, nonComponents) = module.parts
        .distinctBy { it.alias }
        .sortedBy { it.alias }
        .partition { "${it.declaredName}Props" in declaredTypes }

    for (part in nonComponents)
        reportDiagnostic("Base UI ${module.id}: no generated ${part.declaredName}Props, '${part.alias}' not exposed")

    return components.map { part ->
        BaseUiDirectExport(
            part = part,
            declaration = baseUiDirectComponentDeclaration(part),
        )
    }
}

/**
 * Synthesizes the module's namespace object — the values that make the generated types renderable.
 *
 * `menu/index.d.ts` exports its parts as one object (`export * as Menu from "./index.parts.js"`), and
 * the package's `exports` map has no wildcard entry, so a part's own subpath
 * (`@base-ui/react/menu/popup/MenuPopup`) is not importable at all: `Menu.Popup` is the only way to
 * reach a part at runtime. The Kotlin counterpart is an `external object` in a file annotated
 * `@file:JsModule("@base-ui/react/menu")`.
 *
 * A part is exposed as `FC<…Props>` only when that props interface is in [declaredTypes] — i.e. it
 * actually reached the generated Kotlin. Validated namespace functions and classes are emitted
 * separately. List any remaining omissions in the object's documentation.
 *
 * Returns `null` for a module with no namespace object (see [parseBaseUiNamespace]).
 */
internal fun baseUiNamespaceObject(
    module: BaseUiModule,
    declaredTypes: Set<String>,
    reportDiagnostic: (String) -> Unit = ::println,
): String? {
    val namespace = module.namespace ?: return null

    // An alias becomes a property name of the object and so must appear once — defensively, since no
    // `index.parts.d.ts` in 1.6.0 lists one twice (a file can back two, but under different aliases:
    // `Menu.Handle` and `Menu.createHandle` both come from `MenuHandle.d.ts`). Sorted to keep the member
    // order independent of the order `index.parts.d.ts` happens to list the parts in.
    val (components, nonComponents) = module.parts
        .distinctBy { it.alias }
        .sortedBy { it.alias }
        .partition { "${it.declaredName}Props" in declaredTypes }

    val namespaceExports = when (module.id) {
        "menu" -> baseUiPopupExports(namespace) + BASE_UI_MENU_FILTER_NAMESPACE_EXPORTS
        in BASE_UI_POPUPS -> baseUiPopupExports(namespace)
        "combobox" -> BASE_UI_COMBOBOX_NAMESPACE_EXPORTS
        "autocomplete" -> BASE_UI_AUTOCOMPLETE_NAMESPACE_EXPORTS
        else -> emptyMap()
    }
    val namespaceMembers = if (namespaceExports.isNotEmpty()) {
        val exports = nonComponents.filter { it.alias in namespaceExports }
        require(exports.associate { it.alias to it.declaredName } == namespaceExports) {
            "Unsupported Base UI $namespace namespace exports: ${exports.map { it.alias to it.declaredName }}"
        }
        when (module.id) {
            "menu" -> baseUiPopupHandleMembers(namespace) + "\n" + baseUiMenuFilterNamespaceFunctions()
            in BASE_UI_POPUPS -> baseUiPopupHandleMembers(namespace)
            "combobox" -> baseUiComboboxNamespaceFunctions()
            "autocomplete" -> baseUiAutocompleteNamespaceFunctions()
            else -> error("Unsupported Base UI namespace: ${module.id}")
        }
    } else null
    val extraMembers = nonComponents.mapNotNull { BASE_UI_NAMESPACE_METHODS[it.alias] } + listOfNotNull(namespaceMembers)
    val unexposed = nonComponents.filter {
        it.alias !in BASE_UI_NAMESPACE_METHODS &&
                it.alias !in namespaceExports
    }

    // Each omission is logged as well as documented in the object: a part missing from an otherwise
    // plausible-looking namespace object is not visible in the generated output.
    for (part in unexposed)
        reportDiagnostic("Base UI $namespace: no generated ${part.declaredName}Props, '${part.alias}' not exposed")

    if (components.isEmpty()) {
        reportDiagnostic("Skipping Base UI namespace object '$namespace': no part has a generated props type")
        return null
    }

    val unexposedNote = if (unexposed.isEmpty()) "" else
        "\n *\n * Omitted, having no generated props type: " +
                unexposed.joinToString(", ") { "`${it.alias}`" } + "."

    // A member has no documentation of its own to record a bound in (see withValueBoundNote).
    for (part in components) {
        check(baseUiValueBound(part.file, part.declaredName) == null) {
            "Base UI $namespace.${part.alias}: a bounded value parameter cannot be documented on a namespace member"
        }
    }

    val members = components.joinToString("\n") { part ->
        "val ${part.alias}: react.FC<${baseUiComponentPropsType(part.declaredName)}>"
    } + (if (components.isNotEmpty() && extraMembers.isNotEmpty()) "\n\n" else "") + extraMembers.joinToString("\n")

    // Emitted without indentation, as every generated body is — `formatDeclarations` lays out the tree
    // afterwards.
    return """
/**
 * `export * as $namespace` from `@base-ui/react/${module.id}` — the module's component namespace.
 *
 * The package's `exports` map has no wildcard entry, so a part's own subpath is not importable: this
 * object is the only way to reach a part at runtime.$unexposedNote
 */
external object $namespace {
$members
}
""".trim()
}

private val BASE_UI_NAMESPACE_METHODS = mapOf(
    "createToastManager" to "fun <Data : Any> createToastManager(): ToastManager<Data>",
    "useToastManager" to "fun <Data : Any> useToastManager(): UseToastManagerReturnValue<Data>",
)

/**
 * Names of the `external interface` declarations in the given file bodies — the props and state types
 * that made it into Kotlin, which is what [baseUiNamespaceObject] checks a part against.
 *
 * Read off the emitted bodies rather than the `.d.ts`: a props type can be declared upstream and still
 * not be emitted (an unadapted `Omit<…> &` intersection has no Kotlin equivalent),
 * and a namespace member referring to a type that does not exist would not compile. The hand-written
 * bodies count too, so that a part whose props type is supplied as a stub is still exposed.
 */
internal fun baseUiDeclaredTypes(
    bodies: Iterable<String>,
): Set<String> =
    bodies.flatMapTo(mutableSetOf()) { body ->
        DECLARED_INTERFACE.findAll(body).map { it.groupValues[1] }
    }

// Generated bodies are emitted without indentation, so a declaration always starts its own line.
private val DECLARED_INTERFACE =
    Regex("""^(?:sealed )?external interface (\w+)""", RegexOption.MULTILINE)

/**
 * State-typed accessors for the three props Base UI puts on every element it renders, emitted into the
 * part's `.ext.kt`.
 *
 * `className`, `style` and `render` are `Any?` on the shared per-tag parents (`BaseUiDivProps` and its 16
 * siblings): each is a value-or-callback union over the *part's* state type, which a parent shared by 126
 * parts cannot name. The value arm needs nothing — `className = ClassName("popup")` assigns to `Any?`
 * as it is. The callback arm is what has no type-safe spelling otherwise, and is what these add:
 *
 *     Menu.Popup {
 *         className { state -> if (state.open) ClassName("open") else ClassName("closed") }
 *     }
 *
 * Emitted only for a part that renders an element — i.e. whose props extend one of the
 * [ELEMENT_PROPS_MARKER] interfaces — and only if its state type was generated. In `menu` that is 18 of
 * the 20 parts; `MenuRoot` and `MenuSubmenuRoot` render nothing and so have no such props to type.
 */
internal fun baseUiStateHelpers(
    componentName: String,
    body: String,
): String {
    val propsName = "${componentName}Props"
    val genericParameter = BASE_UI_GENERIC_PARAMETER_NAMES[componentName]
    val props = propsName + (genericParameter?.let { "<$it>" } ?: "")
    val typeParameters = genericParameter?.let { "<$it> " } ?: ""
    val declaredState = "${componentName}State"
    // AlertDialog omits only Dialog's handle; its button callback contract still uses the parent state.
    val state = when (componentName) {
        "AccordionRoot" -> "$declaredState<Value>"
        "AlertDialogTrigger" -> "DialogTriggerState"
        else -> declaredState
    }

    // No props declaration at all: the file holds no part props (`MenuHandle.d.ts`). Not worth a line of
    // log — unlike the two cases below, where a part that looks like it should get helpers does not.
    val parents = declarationParents(propsName, body, genericParameter)
        ?: return ""

    // The concrete marker, so that the documentation can point at the interface the prop is declared on.
    val marker = ELEMENT_PROPS_MARKER.find(parents)?.value
    if (marker == null) {
        // Parents come one per line at this point; collapsed so the log stays one line per part.
        val extends = parents.replace(WHITESPACE, " ").trim()
        println("Base UI: $props extends no BaseUi<Tag>Props ($extends), no state helpers")
        return ""
    }

    if (!DECLARED_INTERFACE.findAll(body).any { it.groupValues[1] == declaredState }) {
        println("Base UI: no generated $declaredState, no state helpers for $props")
        return ""
    }

    return """
/**
 * The state-dependent arm of `$props.className`, upstream
 * `string | ((state: $state) => string | undefined)`.
 *
 * The prop itself is `Any?`: it is inherited through [$marker] from a parent shared by every part that
 * renders this tag, which cannot name one part's state type. Assign a [web.cssom.ClassName] directly
 * when the class does not depend on state.
 */
fun $typeParameters$props.className(
block: (state: $state) -> web.cssom.ClassName?,
) {
className = block
}

/**
 * The state-dependent arm of `$props.style`, upstream
 * `CSSProperties | ((state: $state) => CSSProperties | undefined)`. See [$propsName.className].
 */
fun $typeParameters$props.style(
block: (state: $state) -> react.CSSProperties?,
) {
style = block
}

/**
 * The callback arm of `$props.render`, upstream
 * `ReactElement | ((props: HTMLProps, state: $state) => ReactElement)`.
 *
 * `props` are the ones Base UI expects on the element the callback returns; upstream types them as its
 * own `HTMLProps`, which is `HTMLAttributes<any> & { ref }`. Assign a [react.ReactElement] directly to
 * render a fixed element instead.
 *
 * Applying them is the callback's job — `useRenderElement` calls `render(props, state)` and takes the
 * result as it is, merging nothing, so a callback that ignores `props` drops `ref` and the `data-*`
 * state attributes with them. `+props` inside the element builder does it (`Object.assign` underneath):
 *
 *     render { props, _ -> hr.create { +props } }
 *
 * That copies `children` as well, so a builder using it must not also add children of its own: the
 * wrappers' `jsx` reports "Both `children` source options used" and keeps the builder's, dropping the
 * ones that came in through `props`.
 */
fun $typeParameters$props.render(
block: (props: react.dom.html.HTMLAttributes<web.html.HTMLElement>, state: $state) -> react.ReactElement<*>,
) {
render = block
}
""".trim()
}

/**
 * Type-safe setter for the value-formatting callback carried by the `children` prop of value parts.
 *
 * These callbacks are optional and nullable in upstream declarations, so generation widens the prop to
 * `Any?` when it cannot represent the `null | function` union. Keep the callback signatures scoped by
 * part: Slider receives arrays, Meter a scalar, and Progress nullable scalars.
 */
internal fun baseUiFormattingChildrenHelper(
    componentName: String,
): String {
    val parameters = BASE_UI_FORMATTING_CHILD_PARAMETERS[componentName] ?: return ""
    val props = "${componentName}Props"
    // Select accepts a plain node as well as a callback. Its inherited node prop remains useful;
    // the setter installs the function through that property's JS slot without widening all children.
    val result = if (componentName == "SelectValue") "react.ReactNode?" else "react.ReactNode"
    val assignment = if (componentName == "SelectValue") "block.unsafeCast<react.ReactNode>()" else "block"

    return """
/**
 * Sets the typed formatting callback arm of `$props.children`.
 * Assign `children = null` directly to use the default display.
 */
fun $props.children(
block: ($parameters) -> $result,
) {
children = $assignment
}
""".trim()
}

private val BASE_UI_FORMATTING_CHILD_PARAMETERS = mapOf(
    "SliderValue" to
            "formattedValues: js.array.ReadonlyArray<String>, values: js.array.ReadonlyArray<Double>",
    "MeterValue" to "formattedValue: String, value: Double",
    "ProgressValue" to "formattedValue: String?, value: Double?",
    // Upstream does not connect this formatter to a particular root or selection mode.
    "SelectValue" to "value: Any?",
)

/**
 * The `extends` list of a generated `external interface`, or `null` when it declares none.
 *
 * Matched against the body as the converter emits it, which is neither indented nor line-wrapped the way
 * the committed tree is — that is `formatDeclarations`' work and it runs later. Two consequences: the colon has no
 * space before it (`MenuPopupProps: `), and each parent sits on its own line, so the list has to be read
 * across newlines up to the opening brace.
 *
 * Matches a type parameter only for the explicitly supported generic props
 * ([BASE_UI_GENERIC_COMPONENTS]); their helper receivers preserve that same parameter. Other generic
 * declarations still require their own support.
 */
private fun declarationParents(
    name: String,
    body: String,
    genericParameter: String? = null,
): String? =
    Regex("""^(?:sealed )?external interface ${Regex.escape(name)}${genericParameter?.let { "<${Regex.escape(it)}>" } ?: ""}\s*:([\s\S]*?)(?=\s*\{|\s+(?:sealed )?external |\z)""", RegexOption.MULTILINE)
        .find(body)
        ?.groupValues?.get(1)
        // A parentless declaration is emitted with no body at all (`external interface MenuPortalState`),
        // in which case the match above would have run on to the next declaration's brace.
        ?.takeIf { "external " !in it && it.isNotBlank() }

// The interfaces that carry `className` / `style` / `render`: the per-tag parents from
// `BASE_UI_ELEMENT_PROPS` (`BaseUiDivProps`, `BaseUiSpanProps`, …) plus the hand-written stubs that
// extend one of them. `Ui`, not `UI`: `BaseUIChangeEventDetails` is a stub, not a marker, and must not
// match. Listed rather than resolved transitively — `declarationParents` reads one file's body, which
// does not contain the parents' own declarations.
private val ELEMENT_PROPS_MARKER = Regex("""\b(?:BaseUi\w+Props|FloatingPortalProps)\b""")

private val WHITESPACE = Regex("""\s+""")

/**
 * Rewrites `Component.Part`-style namespace references to the flat declarations they alias, then drops
 * the namespace blocks.
 *
 * Every part file ends with an alias layer over its own flat declarations:
 *
 *     export interface MenuPopupProps extends … {}
 *     export interface MenuPopupState {}
 *     export declare namespace MenuPopup {
 *       type Props = MenuPopupProps;
 *       type State = MenuPopupState;
 *     }
 *
 * The flat interfaces are the real declarations; the namespace only re-labels them. Kotlin has no
 * equivalent of a TS namespace, and Karakum's emulation of one via `external object` produces awkward
 * output — so the flat names are kept and every `MenuPopup.Props` reference is rewritten to
 * `MenuPopupProps`.
 *
 * The alias targets are read from the block itself rather than assumed to be `<NS><Member>`: that
 * concatenation holds for 568 of 584 aliases in 1.6.0, but hooks capitalize (`useRender.State` →
 * `UseRenderState`) and a few are genuine renames (`DrawerRoot.SnapPoint` → `DrawerSnapPoint`,
 * `OTPFieldRoot.ValidationType` → `OTPValidationType`, `AccordionRoot.Value` → `AccordionValue`).
 *
 * Only the target's leading identifier is substituted, dropping the alias' own type arguments, so that
 * type arguments from the use site survive: `type Props<Payload> = MenuRootProps<Payload>` turns
 * `MenuRoot.Props<Payload>` into `MenuRootProps<Payload>`, not `MenuRootProps<Payload><Payload>`.
 *
 * The alias map must be built across the whole module set ([buildBaseUiAliases]), not per file:
 * references cross file boundaries — `MenuSubmenuRoot.d.ts` extends `MenuRoot.Props`, whose namespace
 * block lives in `MenuRoot.d.ts`.
 */
/**
 * Whole-file adaptation of a Base UI `.d.ts` before the shared conversion runs: flattens namespace
 * aliases, and normalizes shapes the converter cannot parse (see the individual steps).
 */
internal fun adaptBaseUiContent(
    content: String,
    aliases: Map<String, String>,
    knownTypes: Map<String, String>,
): String =
    content
        .let(::adaptBaseUiMeterRootValueTypes)
        .let(::adaptBaseUiProgressRootValueTypes)
        .let(::adaptBaseUiOtpFieldLength)
        // Order matters: `dropCallSignatureInterfaces` scans `{\n` … `\n}` blocks, and once
        // `expandEmptyInterfaceBodies` has turned `{}` into `{\n}` that scan cannot terminate on the
        // empty body and runs on into the next declaration — deleting it if the span happens to contain
        // a call signature. `drawer/title/DrawerTitle.d.ts` and `.../DrawerDescription.d.ts` put
        // `export interface DrawerTitleState {}` directly before a callable interface and would lose
        // the State type silently.
        .dropCallSignatureInterfaces()
        .dropNonExportedInterfaces()
        .expandEmptyInterfaceBodies()
        .flattenBaseUiNamespaces(aliases)
        .substituteTypeParameterBounds(knownTypes)
        .replace("FilterDropdownRoot.ChangeEventReason", "'inputChange' | 'inputClear' | 'clearPress' | 'popupClose'")
        .replace("FilterDropdownRoot.ChangeEventDetails", "BaseUIChangeEventDetails")
        .interfaceStateAliases()
        .interfaceEventDetails()
        .replace(
            "export interface ToastRootState",
            "export type ToastRootSwipeDirection = 'up' | 'down' | 'left' | 'right';\nexport interface ToastRootState",
        )
        .replace(
            "swipeDirection: 'up' | 'down' | 'left' | 'right' | undefined;",
            "swipeDirection: ToastRootSwipeDirection | undefined;",
        )
        .replace(
            Regex("""swipeDirection\?:\s*'up'\s*\|\s*'down'\s*\|\s*'left'\s*\|\s*'right'\s*\|\s*\([^)]+\)\[\]\s*\|\s*undefined;"""),
            "swipeDirection?: ToastRootSwipeDirection | ReadonlyArray<ToastRootSwipeDirection> | undefined;",
        )
        .replace(
            Regex("""transitionStatus\?:\s*'starting'\s*\|\s*'ending'\s*\|\s*undefined;"""),
            "transitionStatus?: TransitionStatus | undefined;",
        )
        .resolveNamespaceStubs()
        .resolveComponentProps()
        .inlineForeignAliases()
        .arrowifyMethodSignatures()

/**
 * Recognizes only an outer `undefined` union on an already parsed Base UI property. Keep a trailing
 * `undefined` so [kotlinType] applies its existing function-paren unwrapping. Member conversion carries
 * the nullability itself, including an explicit outer `null`, so a grouped function is nullable once.
 */
internal fun normalizeBaseUiUndefinedType(type: String): String? {
    val arms = type.baseUiOuterUnionArms() ?: return null
    if ("undefined" !in arms) return null
    val values = arms.filter { it != "undefined" && it != "null" }
    if (values.isEmpty()) return null
    return "${values.joinToString(" | ")} | undefined"
}

/** Split only the property's outer union, respecting function return-type precedence. */
private fun String.baseUiOuterUnionArms(): List<String>? {
    val type = trim()
    val arms = mutableListOf<String>()
    var depth = 0
    var quote: Char? = null
    var escaped = false
    var start = 0
    var outerParensEnd = -1
    for (i in type.indices) {
        val char = type[i]
        if (quote != null) {
            when {
                escaped -> escaped = false
                char == '\\' -> escaped = true
                char == quote -> quote = null
            }
            continue
        }
        when (char) {
            '\'', '"', '`' -> quote = char
            '<', '{', '(', '[' -> depth++
            '>', '}', ')', ']' -> {
                // The arrow in `(value: T) => R` does not close a type argument list.
                if (char == '>' && type.getOrNull(i - 1) == '=') continue
                if (--depth < 0) return null
                if (char == ')' && depth == 0) outerParensEnd = i
            }
            // `() => T | undefined` is a defined function with an optional result.
            '=' -> if (depth == 0 && type.getOrNull(i + 1) == '>') return null
            '|' -> if (depth == 0) {
                arms += type.substring(start, i).trim()
                start = i + 1
            }
        }
    }
    if (depth != 0 || quote != null) return null
    if (arms.isEmpty() && type.startsWith('(') && outerParensEnd == type.lastIndex)
        return type.substring(1, type.lastIndex).baseUiOuterUnionArms()
    arms += type.substring(start).trim()
    return arms
}

/** Synthetic upstream type name used only for MeterRoot's continuous value positions. */
internal const val BASE_UI_METER_ROOT_NUMBER = "MeterRootNumber"
internal val BASE_UI_METER_ROOT_NUMERIC_TYPES = mapOf(BASE_UI_METER_ROOT_NUMBER to "Double")
internal const val BASE_UI_PROGRESS_ROOT_NUMBER = "ProgressRootNumber"
internal val BASE_UI_PROGRESS_ROOT_NUMERIC_TYPES = mapOf(BASE_UI_PROGRESS_ROOT_NUMBER to "Double?")
internal const val BASE_UI_OTP_FIELD_LENGTH = "OTPFieldLength"

/**
 * Drawer exposes the internal `SwipeDirection` alias through the public types of its parts. Keep the
 * Kotlin union under Drawer’s public type name, but read its literal values from the pinned upstream
 * declarations so a changed direction set is reflected during generation.
 */
internal fun baseUiDrawerSwipeDirection(
    drawerRootContext: String,
    useSwipeDismiss: String,
): String {
    val drawerAlias = Regex("""export type DrawerSwipeDirection = (\w+);""")
        .find(drawerRootContext)
        ?.groupValues
        ?.get(1)
    require(drawerAlias == "SwipeDirection") {
        "Expected DrawerSwipeDirection to alias SwipeDirection, got $drawerAlias"
    }

    val values = Regex("""export type SwipeDirection = ([^;]+);""")
        .find(useSwipeDismiss)
        ?.groupValues
        ?.get(1)
        ?: error("Could not find SwipeDirection in useSwipeDismiss.d.ts")
    return convertUnion("DrawerSwipeDirection = $values")
        ?: error("Unsupported Drawer SwipeDirection declaration: $values")
}

internal val BASE_UI_DRAWER_KNOWN_TYPES = mapOf(
    "SwipeDirection" to "DrawerSwipeDirection",
    "DrawerSwipeDirection" to "DrawerSwipeDirection",
    // The pinned declaration permits both viewport fractions/pixels and CSS lengths.
    "DrawerSnapPoint" to "Any /* number | string */",
    "React.RefObject<DrawerRootActions | null>" to "react.RefObject<DrawerRootActions>",
)

internal val BASE_UI_POPOVER_KNOWN_TYPES = mapOf(
    "React.RefObject<PopoverRootActions | null>" to "react.RefObject<PopoverRootActions>",
)

internal val BASE_UI_OTP_FIELD_KNOWN_TYPES = mapOf(
    BASE_UI_OTP_FIELD_LENGTH to "Int",
    "React.HTMLAttributes<HTMLInputElement>['inputMode']" to "web.html.InputMode",
)

// Exact indexed accesses whose parent member is known. BaseUiDivProps inherits the div's currentTarget
// type; upstream WithBaseUIEvent additionally gives the event Base UI's prevention method and flag.
internal val BASE_UI_INDEXED_ACCESS_TYPES = mapOf(
    "BaseUiDivProps['onClick']" to
            "react.dom.events.EventHandler<BaseUIMouseEvent<web.html.HTMLDivElement>>",
    "React.AriaAttributes['aria-valuetext']" to "String",
)

/** Slot counts are integral; keep this adaptation local to OTP Field's root props and state. */
internal fun adaptBaseUiOtpFieldLength(content: String): String =
    OTP_FIELD_ROOT_INTERFACE.replace(content) { match ->
        match.value.replace("\n  length: number;", "\n  length: $BASE_UI_OTP_FIELD_LENGTH;")
    }

private val OTP_FIELD_ROOT_INTERFACE = Regex(
    """^export interface OTPFieldRoot(?:Props|State)\b[^\{]*\{[\s\S]*?^\}""",
    RegexOption.MULTILINE,
)

private val METER_ROOT_PROPS_DECLARATION = Regex(
    """export interface MeterRootProps\b[^\{]*\{[\s\S]*?\n\}"""
)

/**
 * Marks Meter's `value` property and `getAriaValueText` callback parameter as continuous values.
 *
 * The shared TypeScript converter intentionally leaves most `number` values as Kotlin `Number`; here,
 * both Meter positions can be fractional and should be `Double`. Replace only these exact members with
 * a target-local marker, which [BASE_UI_METER_ROOT_NUMBER] resolves in the Base UI known-type map.
 */
internal fun adaptBaseUiMeterRootValueTypes(
    content: String,
): String {
    if ("export interface MeterRootProps" !in content) return content

    val match = checkNotNull(METER_ROOT_PROPS_DECLARATION.find(content)) {
        "Unable to match the installed MeterRootProps declaration"
    }
    val props = match.value
    val propertyType = "value: number;"
    val callbackType = "getAriaValueText?: ((formattedValue: string, value: number) => string) | undefined;"

    fun replaceExactlyOnce(source: String, old: String, new: String): String {
        val count = Regex.escape(old).toRegex().findAll(source).count()
        check(count == 1) {
            "Expected one `$old` in MeterRootProps, found $count"
        }
        return source.replace(old, new)
    }

    val adaptedProps = replaceExactlyOnce(
        replaceExactlyOnce(props, propertyType, "value: $BASE_UI_METER_ROOT_NUMBER;"),
        callbackType,
        "getAriaValueText?: ((formattedValue: string, value: $BASE_UI_METER_ROOT_NUMBER) => string) | undefined;",
    )

    return content.replaceRange(match.range, adaptedProps)
}

private val PROGRESS_ROOT_PROPS_DECLARATION = Regex(
    """export interface ProgressRootProps\b[^\{]*\{[\s\S]*?\n\}"""
)

/**
 * Keeps Progress's nullable continuous value typed as `Double?` on the root and its accessibility callback.
 *
 * `value` is null in indeterminate mode, while determinate values can be fractional. The synthetic type
 * marker is replaced only inside `ProgressRootProps`; all other TypeScript `number | null` members retain
 * the shared converter's existing behavior.
 */
internal fun adaptBaseUiProgressRootValueTypes(
    content: String,
): String {
    if ("export interface ProgressRootProps" !in content) return content

    val match = checkNotNull(PROGRESS_ROOT_PROPS_DECLARATION.find(content)) {
        "Unable to match the installed ProgressRootProps declaration"
    }
    val props = match.value
    val propertyType = "value: number | null;"
    val callbackType = "getAriaValueText?: ((formattedValue: string, value: number | null) => string) | undefined;"

    fun replaceExactlyOnce(source: String, old: String, new: String): String {
        val count = Regex.escape(old).toRegex().findAll(source).count()
        check(count == 1) {
            "Expected one `$old` in ProgressRootProps, found $count"
        }
        return source.replace(old, new)
    }

    val adaptedProps = replaceExactlyOnce(
        replaceExactlyOnce(props, propertyType, "value: $BASE_UI_PROGRESS_ROOT_NUMBER;"),
        callbackType,
        "getAriaValueText?: ((formattedValue: string, value: $BASE_UI_PROGRESS_ROOT_NUMBER) => string) | undefined;",
    )

    return content.replaceRange(match.range, adaptedProps)
}

/**
 * 1.8 expresses NumberField's existing literal union through REASONS constants. Resolve only this
 * already-exposed alias from upstream, rather than hardcoding its values or changing every event API.
 * An unknown constant is an error: silently losing one arm would narrow the public union incorrectly.
 */
internal fun resolveBaseUiDirectionalReasons(content: String, reasonParts: String): String {
    val declaration = Regex("""export type DirectionalChangeReason = ([^;]+);""")
    return declaration.replace(content) { match ->
        resolveBaseUiReasonAlias("DirectionalChangeReason", match.groupValues[1], reasonParts)
    }
}

/** Resolve only OTP Field's public reason aliases, retaining the shared event-details contract. */
internal fun resolveBaseUiOtpFieldReasons(content: String, reasonParts: String): String {
    val declaration = Regex("""export type (OTPFieldRoot(?:Change|Invalid|Complete)EventReason) = ([^;]+);""")
    return declaration.replace(content) { match ->
        val (name, reason) = match.destructured
        resolveBaseUiReasonAlias(name, reason, reasonParts)
    }
}

internal fun resolveBaseUiReasonAlias(name: String, reason: String, reasonParts: String): String {
    val constants = Regex("""export declare const (\w+): ('[^']+');""")
        .findAll(reasonParts)
        .associate { it.groupValues[1] to it.groupValues[2] }
    val values = reason.split(" | ").map { arm ->
        if (arm.startsWith("'") && arm.endsWith("'")) arm
        else {
            require(arm.startsWith("typeof REASONS.")) { "Unsupported $name arm: $arm" }
            requireNotNull(constants[arm.removePrefix("typeof REASONS.")]) { "Unknown Base UI reason: $arm" }
        }
    }
    return "export type $name = ${values.joinToString(" | ")};"
}

/**
 * Removes a top-level `interface` that upstream does not export.
 *
 * The converter already declines to emit one, so this changes no output directly — what it changes is
 * that the *earlier* passes stop seeing it. `findDefaultUnions` builds a sealed type for every member
 * whose name is in `UnionFinder.UNION_PROPERTIES`, and it runs over the whole file: the non-exported
 * `SideFlipMode.align?: 'flip' | 'shift' | 'none'` in `utils/useAnchorPositioning.d.ts` produced a
 * `useAnchorPositioningAlign` union that nothing could ever refer to, because the interface holding its
 * only use was then dropped. A dead declaration in the public API is worse than a missing one — it is
 * also named after the file rather than the interface, since the union is named for the component.
 *
 * Two such interfaces exist in the generated set, both in `utils/useAnchorPositioning.d.ts`. (A third,
 * `slider/utils/getPushedThumbValues.d.ts`, is not reached at all — `index.parts.d.ts` does not list it.)
 */
private fun String.dropNonExportedInterfaces(): String =
    NON_EXPORTED_INTERFACE.replace(this, "")

// Anchored at column 0 on both ends: Base UI indents members by two spaces, so a nested object literal's
// closing brace cannot end the match. Non-greedy, so the first line-initial `}` closes the block.
//
// The `{}` alternative is not redundant. It is the same hazard documented above `dropCallSignatureInterfaces`
// — an empty body written on one line has no line-initial `}`, so a non-greedy scan would run on and take
// the *next* declaration's brace, deleting it silently. This pass runs before `expandEmptyInterfaceBodies`,
// so nothing else guards it. 1.6.0 has no such interface; the alternative is what keeps that from mattering.
private val NON_EXPORTED_INTERFACE = Regex(
    """^interface \w+[^{]*\{(?:}|.*?^})\n?""",
    setOf(RegexOption.MULTILINE, RegexOption.DOT_MATCHES_ALL),
)

/**
 * Replaces a type imported from a package we do not generate with the definition it stands for.
 *
 * Such a name ordinarily widens to `Any?` with itself recorded in a marker, which is fine — that is what
 * `Middleware`, `FloatingContext` and `VirtualElement` get. `Padding` is the exception: it ends with one
 * of `KotlinType.kt`'s `KNOWN_TYPE_SUFFIXES` (seeded with the capitalized `UNION_PROPERTIES`, and `padding`
 * is one of those), so `kotlinType` claims to know it and emits the bare name — which resolves to
 * nothing in `baseui` and fails to compile. Substituting `@floating-ui/utils`' own definition both fixes
 * that and says more than the name would have.
 *
 * The same accident is what `substituteTypeParameterBounds` handles for type *parameters*; this is its
 * counterpart for imported names.
 */
private fun String.inlineForeignAliases(): String =
    FOREIGN_ALIASES.entries.fold(this) { content, (name, definition) ->
        Regex("""(?<![\w.])${Regex.escape(name)}(?![\w])""").replace(content, definition)
    }

private val FOREIGN_ALIASES = mapOf(
    // `@floating-ui/utils`: `number | Prettify<Partial<SideObject>>`, reached through
    // `UseAnchorPositioningSharedParameters.collisionPadding`.
    "Padding" to "number | Partial<SideObject>",
)

/**
 * Replaces a member whose type *is* one of its declaration's own type parameters with what upstream
 * bounds that parameter to.
 *
 * The converter drops type parameters from the declaration it emits (docs/plans/base-ui.md gap 4), which
 * leaves every member that mentioned one referring to a name that is no longer declared. That is
 * ordinarily harmless: an unknown name widens to `Any?` with the TypeScript recorded beside it.
 * It stops being harmless when
 * the name happens to be one [isKnownTypeName] answers for — `Value` is `Autocomplete`'s value parameter
 * in the MUI target and `SliderRootProps<Value extends number | readonly number[]>`'s in Base UI — and
 * the member then resolves against a type from the other package. Only those names are substituted, so
 * the rewrite touches exactly the declarations that would otherwise fail to compile.
 *
 * The replacement is the `extends` bound, or the parameter's own default when it declares no bound
 * (`Value = any`). Either is what the parameter meant at that position anyway, and says more than its
 * name would have: `value: Any?` with `number | readonly number[]` recorded beside it.
 *
 * Explicitly supported value- and payload-generic props are the exception: their parameter is kept,
 * not substituted. The header is normalized to `<T = unknown>`, the generic shape the converter already
 * preserves, so `RadioGroupProps<Value>` keeps `value: Value?` and popup triggers keep their
 * `payload: Payload?`. A `string` bound (`ToggleProps<Value extends string>`) is
 * dropped from the header the same way and recorded in
 * the component's documentation instead ([baseUiValueBound]). `readonly Value[]` as a whole member type
 * (`ToggleGroupProps.value`) is rewritten to `Value[]`, which the shared conversion already emits as
 * `ReadonlyArray<Value>`; the callback's `Value[]` needs nothing. A parameter list outside the
 * component's entry in [BASE_UI_GENERIC_PARAMETERS] fails generation instead of being erased silently.
 *
 * Deliberately limited to the whole-member-type position. A parameter also appears inside larger
 * expressions — in `slider`, `(value: Value extends number ? number : Value, …) => void` — and those
 * have no Kotlin form whatever the parameter resolves to, so they are widened whole either way.
 * Substituting there would only replace upstream's own text in the marker with
 * `number | readonly number[] extends number ? …`.
 */
private fun String.substituteTypeParameterBounds(
    knownTypes: Map<String, String>,
): String =
    GENERIC_INTERFACE.replace(this) { match ->
        val (header, parameters, body) = match.destructured

        // Supported generic props keep their declared parameter instead of substituting it with the
        // shared converter's unrelated package types. Callers specialize FC<Props<*>> through React DSL.
        val interfaceName = header.substringAfterLast(' ')
        val componentName = interfaceName.removeSuffix("Props")
        if (interfaceName == "AccordionRootState") {
            require(parameters == "Value = any") { "Unexpected AccordionRootState parameters: $parameters" }
            return@replace match.value
        }
        if (componentName in BASE_UI_GENERIC_COMPONENTS) {
            requireBaseUiGenericParameters(componentName, parameters)
            val parameterName = BASE_UI_GENERIC_PARAMETER_NAMES.getValue(componentName)
            // Normalize to the generic shape already supported by findProps, leaving the shared
            // converter alone. Value bounds remain documented separately for Toggle.
            val normalizedBody = if (componentName in BASE_UI_VALUE_COMPONENTS)
                body.replace(READONLY_VALUE_ARRAY_MEMBER, "Value[]")
            else
                body
            return@replace "$header<$parameterName = unknown>$normalizedBody"
        }

        val substitutions = parameters.depthAwareSplitOnComma()
            .mapNotNull { parameter ->
                // `Value extends number | readonly number[] = number | readonly number[]` — the name comes
                // before both clauses, either of which may be absent.
                val name = parameter.substringBefore(" extends ").substringBefore(" = ").trim()
                if (name.isEmpty() || !isKnownTypeName(name, knownTypes))
                    return@mapNotNull null

                val bound = if (" extends " in parameter) parameter.substringAfter(" extends ").substringBefore(" = ").trim() else ""
                val default = if (" = " in parameter) parameter.substringAfter(" = ").trim() else ""

                when (val replacement = bound.ifEmpty { default }) {
                    // Neither clause: nothing to put in its place, and the member will resolve to the
                    // other package's type. No such parameter exists in 1.6.0 — logged rather than
                    // handled, since the failure is a compile error whose cause is not obvious.
                    "" -> {
                        println("Base UI: ${header.substringAfterLast(' ')} type parameter '$name' has no bound to substitute")
                        null
                    }

                    else -> name to replacement
                }
            }

        if (substitutions.isEmpty()) return@replace match.value

        val substituted = substitutions.fold(body) { acc, (name, replacement) ->
            acc.replace(wholeMemberType(name), replacement)
        }

        "$header<$parameters>$substituted"
    }

// The parameter as a whole member type: `defaultValue?: Value | undefined;`. Anchored on the `: ` that
// opens the type and on the `;` that closes the member, so an occurrence anywhere else — a function
// parameter, a type argument, an arm of a conditional — is left alone.
private fun wholeMemberType(name: String): Regex =
    Regex("""(?<=: )${Regex.escape(name)}(?=(?: \| undefined)?;)""")

// `value?: readonly Value[] | undefined;` — anchored like wholeMemberType, so a `readonly Value[]` inside a
// function type or a larger union is left alone.
private val READONLY_VALUE_ARRAY_MEMBER =
    Regex("""(?<=: )readonly Value\[](?=(?: \| undefined)?;)""")

// `export interface X<params> …body…\n}` — the body runs to the first line-initial `}`, which is where
// every declaration in these files ends (`expandEmptyInterfaceBodies` has already given the empty ones
// a body of their own by this point).
private val GENERIC_INTERFACE = Regex(
    """^(export interface \w+)<((?:[^<>]|<[^<>]*>)*)>(.*?\n})""",
    setOf(RegexOption.MULTILINE, RegexOption.DOT_MATCHES_ALL),
)

private fun String.depthAwareSplitOnComma(): List<String> =
    depthAwareSplit(',')
        .map { it.trim() }
        .filter { it.isNotEmpty() }

/**
 * Rewrites references to an interface declared *inside* a namespace to the hand-written stub standing in
 * for it.
 *
 * [flattenBaseUiNamespaces] resolves the `type Props = MenuPopupProps` members of a namespace, which is
 * every namespace in the part files. A handful of namespaces elsewhere in the package instead declare
 * their member as an `interface` with a body — there is no flat declaration to redirect to, because the
 * namespace member *is* the declaration:
 *
 *     export declare namespace FloatingPortal {
 *       interface Props<TState> extends BaseUIComponentProps<'div', TState> {
 *         container?: UseFloatingPortalNodeProps['container'] | undefined;
 *       }
 *     }
 *
 * Left alone, `MenuPortalProps extends FloatingPortal.Props<MenuPortalState>` loses its parent entirely:
 * a dotted name is not an identifier, so `ParentType.isAcceptableParent` drops it and the props end up
 * extending nothing but `react.Props` — no `children`, no `className`, no div attributes. All of those
 * come from `BaseUIComponentProps<'div', …>`, which the stub extends in the one form Kotlin can express.
 *
 * The use-site type argument is dropped, as [EVENT_DETAILS_ALIAS] and [resolveComponentProps] also do:
 * it only parameterizes the state type, the stubs are not generic, and [flattenBaseUiNamespaces] would
 * otherwise preserve it and produce `FloatingPortalProps<MenuPortalState>`.
 */
private fun String.resolveNamespaceStubs(): String =
    NAMESPACE_STUBS.entries.fold(this) { content, (reference, stub) ->
        stubReference(reference).replace(content, stub)
    }

// One level of nesting is tolerated in the argument list, as `COMPONENT_PROPS` does: the next entry due
// here is `AriaCombobox.Props` (Combobox and Autocomplete validate and compose this parent in their
// root adapters). The lookbehind keeps a longer dotted
// path from being rewritten through its tail (no such path exists in 1.6.0, but the table is meant to
// grow), and the lookahead keeps `FloatingPortal.PropsSomething` from matching.
private fun stubReference(reference: String): Regex =
    Regex(
        """(?<![A-Za-z0-9_.])""" + Regex.escape(reference) +
                """(?:<(?:[^<>]|<[^<>]*>)*>)?(?![A-Za-z0-9_])"""
    )

// `<Namespace>.<Member>` → the stub in `BASE_UI_STUBS` that replaces it.
private val NAMESPACE_STUBS = mapOf(
    "FloatingPortal.Props" to "FloatingPortalProps",
)

/**
 * Hand-written stub declarations that no emitted code refers to.
 *
 * A rewrite that stops matching is otherwise invisible: its stub stays in the tree even though no
 * generated declaration reaches it. This includes the targets of [NAMESPACE_STUBS], whose lost
 * references can silently discard a parent and its props. Comments and the declaration's own name
 * do not count as references; parents and members in another stub do.
 */
internal fun unusedBaseUiStubs(
    bodies: Iterable<String>,
    stubBody: String,
): List<String> {
    val stubs = BASE_UI_NON_CODE.replace(stubBody, " ")
    val declaredStubs = baseUiDeclaredTypes(listOf(stubs))
    val referenced = (bodies + stubs).flatMapTo(mutableSetOf()) { body ->
        val code = DECLARED_INTERFACE.replace(BASE_UI_NON_CODE.replace(body, " ")) { match ->
            match.value.removeSuffix(match.groupValues[1])
        }

        BASE_UI_IDENTIFIER.findAll(code).map { it.value }
    }

    return declaredStubs.filter { it !in referenced }
}

// The emitted declarations contain no nested block comments. Literal text, including annotation
// arguments, cannot establish that a stub is used as a type either.
private val BASE_UI_NON_CODE = Regex(
    """/\*.*?\*/|//[^\r\n]*|"{3}.*?"{3}|"(?:\\.|[^"\\])*"|'(?:\\.|[^'\\])*'""",
    RegexOption.DOT_MATCHES_ALL,
)
private val BASE_UI_IDENTIFIER = Regex("""[A-Za-z_][A-Za-z0-9_]*""")

/**
 * Parents named by the generated declarations that no generated declaration provides.
 *
 * `findParentType` accepts any bare identifier, so a parent whose declaration was never emitted is kept
 * and the tree stops compiling against a name that does not exist. The cause is never local to the
 * error: `SliderRootState extends FieldRootState` failed because `field` was not in `BASE_UI_MODULES`,
 * which is not something the Kotlin compiler can say. [declaredTypes] is already collected for the
 * namespace objects, so checking against it costs a pass over the bodies.
 *
 * In 1.6.0 the module set that would trip this was `combobox` / `autocomplete`, whose
 * `AriaComboboxState` lives in a file `index.parts.d.ts` does not list. Combobox now validates that
 * dependency in its root adapter; other missing parents need a selected dependency or adapter.
 *
 * Qualified names are skipped: they are the `react.` / `web.` / `mui.` types the converter emits
 * directly, and nothing here declares them.
 */
internal fun unresolvedParents(
    bodies: Iterable<String>,
    declaredTypes: Set<String>,
): List<String> =
    bodies.flatMap { body ->
        // Declarations are emitted unindented and back to back, so each one runs to the next. A parent
        // list ends at the body brace, or at the end of the declaration when there is no body at all —
        // which is the shape this check most needs to see.
        body.split(Regex("""^(?=(?:sealed )?external interface )""", RegexOption.MULTILINE))
            .mapNotNull { declaration ->
                declaration
                    .substringBefore("{")
                    .substringBefore("\n@") // A bodyless interface may be followed by an annotated state.
                    .substringAfter(':', "")
                    .takeIf { it.isNotBlank() }
            }
            .flatMap { parents ->
                parents.depthAwareSplit(',')
                    .map { it.trim().substringBefore('<') }
                    .filter { it.isNotEmpty() && '.' !in it && it !in declaredTypes }
            }
    }.distinct().sorted()

/**
 * `export interface MenuGroupLabelProps extends BaseUIComponentProps<'div', MenuGroupLabelState> {}`
 * → same declaration with the body on its own lines.
 *
 * The shared member extractor cuts bodies at `{\n` … `\n}` boundaries. A single-line `{}` body leaves
 * it unterminated, so it swallows the following declaration as a bogus member — `MenuGroupLabelProps`
 * came out holding a `var extends BaseUIComponentProps<'div', …> {}` member and the real
 * `MenuGroupLabelState` was consumed.
 */
private fun String.expandEmptyInterfaceBodies(): String =
    EMPTY_INTERFACE_BODY.replace(this) { it.groupValues[1] + "{\n}" }

private val EMPTY_INTERFACE_BODY = Regex("""^(export interface [^\n{]*)\{}$""", RegexOption.MULTILINE)

/**
 * Drops `export interface <Part> { <Payload>(props: …): React.JSX.Element }` — a callable interface
 * used as the component's own type (`export declare const MenuTrigger: MenuTrigger;`).
 *
 * Kotlin has no equivalent of a call-signature member, and the interface carries no props: it is the
 * component value's type, which is emitted as `FC<…Props>` in the module's namespace object instead.
 * Left in place, the converter emits `var <Payload>(componentProps: …)` — not valid Kotlin.
 */
private fun String.dropCallSignatureInterfaces(): String =
    INTERFACE_BLOCK.replace(this) { match ->
        val body = match.groupValues[2]
        if (CALL_SIGNATURE.containsMatchIn(body)) "" else match.value
    }

private val INTERFACE_BLOCK = Regex("""^export interface (\w+) \{\n(.*?)\n}\n""", setOf(RegexOption.MULTILINE, RegexOption.DOT_MATCHES_ALL))

// A member that is a call signature: `(props: X): Y;` or `<T>(props: X): Y;`
private val CALL_SIGNATURE = Regex("""^\s*(?:<[^>]*>)?\([^\n]*\):""", RegexOption.MULTILINE)

/**
 * Turns a part's state type into an interface when upstream declares it as an alias of another part's:
 *
 *     export type SliderLabelState = SliderRoot.State;
 *
 * The converter emits nothing for a bare type alias, so `SliderLabelState` did not exist — and with it
 * missing, [baseUiStateHelpers] found no state type and `Slider.Label` silently lost its
 * `className` / `style` / `render` helpers. Every other part declares its state as an interface, which
 * is why this only surfaced with the second module.
 *
 * Modelled as inheritance rather than a Kotlin `typealias`, which is what [interfaceEventDetails] does
 * with the identical shape one alias over. A subtype is not the same type, but nothing here depends on
 * the distinction: the state object only ever arrives as a callback parameter, and its members are what
 * that callback reads.
 *
 * Scoped to the `State`-to-`State` shape, both sides being the names of part declarations. The two
 * occurrences in 1.6.0 are `SliderLabel` and `SelectLabel`; the target is usually in another file, so
 * there is nothing local to check it against beyond the name.
 */
private fun String.interfaceStateAliases(): String =
    STATE_ALIAS.replace(this) { match ->
        val (name, target) = match.destructured

        "export interface $name extends $target {\n}\n"
    }

private val STATE_ALIAS = Regex("""^export type (\w+State) = (\w+State);\n""", RegexOption.MULTILINE)

/**
 * Turns the `…EventDetails` type aliases into interfaces, which is what the converter can emit.
 *
 * Runs after [flattenBaseUiNamespaces], so the right-hand side is already a flat name. Three shapes
 * occur, and all become an interface extending the aliased type:
 *
 *     export type MenuRootChangeEventDetails = BaseUIChangeEventDetails<MenuRootChangeEventReason> & {
 *       preventUnmountOnClose(): void;
 *     };
 *     export type MenuRadioGroupChangeEventDetails = MenuRootChangeEventDetails;
 *     export type SliderRootCommitEventDetails = BaseUIGenericEventDetails<SliderRootCommitEventReason>;
 *
 * As TS type aliases none of them are emitted: the first is an intersection, and the two
 * `BaseUI*EventDetails` bases are conditional types over a mapped reason→event table that cannot be
 * translated at all (they are provided as hand-written stubs instead). Modelling them as inheritance
 * keeps `reason` / `event` / `cancel()` reachable, which is the whole point of the type at a call site.
 *
 * The alias name is matched on the `EventDetails` suffix alone. It used to require `Change` or
 * `Highlight` before it, which silently dropped the whole declaration for the other four kinds the
 * package uses — `Commit` (`slider`, `number-field`), `Submit` (`form`), `Invalid` and `Complete`
 * (`otp-field`) — leaving the handler that takes one pointing at a type that was never emitted.
 *
 * The base's *first* type argument is dropped: it names the reason union, which parameterizes nothing
 * the stub declares. A *second* argument is not a parameterization at all but a bag of extra fields that
 * upstream intersects in (`BaseUIChangeEventDetails<Reason, CustomProperties>`), so it becomes a second
 * parent — otherwise `SliderRootChangeEventDetails` loses `activeThumbIndex` and the
 * `SliderRootChangeEventCustomProperties` that carries it is generated with nothing referring to it.
 */
private fun String.interfaceEventDetails(): String =
    EVENT_DETAILS_ALIAS.replace(this) { match ->
        val (name, base, typeArguments, members) = match.destructured

        val second = typeArguments.depthAwareSplitOnComma().getOrNull(1)
        val customProperties = when {
            second == null -> null

            // Assumed to be available because it is either declared in this file or imported from another.
            // (e.g. `ChangeEventCustomProperties` is imported from `../utils/types.js`).
            // `combobox` passes an inline object literal instead (`BaseUIGenericEventDetails<Reason, { … }>`),
            // which has no Kotlin form and no name to extend.
            !second.contains("{") -> second

            else -> {
                println("Base UI: $name drops the extra properties of $base<…, $second>")
                null
            }
        }

        val parents = listOfNotNull(base, customProperties).joinToString(", ")

        // The closing brace must start its own line: the shared member extractor cuts bodies at the
        // `\n}` boundary, and a brace trailing the last member makes it run on into whatever follows.
        "export interface $name extends $parents {${members.trimEnd()}\n}\n"
    }

// `export type XEventDetails = Base<args>[ & { members }];` — the arguments are captured rather than
// skipped so the second one can be kept (see above); one level of nesting is tolerated in them, as
// `COMPONENT_PROPS` does.
private val EVENT_DETAILS_ALIAS = Regex(
    """^export type (\w+EventDetails) = (\w+)(?:<((?:[^<>]|<[^<>]*>)*)>)?(?: & \{(.*?)\n})?;\n""",
    setOf(RegexOption.MULTILINE, RegexOption.DOT_MATCHES_ALL),
)

/**
 * Rewrites `BaseUIComponentProps<'div', MenuPopupState>` to the per-tag `BaseUiDivProps` marker
 * interface (see `BASE_UI_ELEMENT_PROPS` in `Generator.kt`).
 *
 * Upstream, `BaseUIComponentProps` is a type-level computation that cannot be translated:
 *
 *     Omit<WithBaseUIEvent<React.ComponentPropsWithRef<ElementType>>,
 *          'className' | 'color' | 'defaultValue' | 'defaultChecked' | 'style'>
 *       & { className?, render?, style? }
 *
 * — a mapped type over a tag-indexed attribute table. Only 17 tags are ever passed, so each one gets a
 * hand-written Kotlin interface extending the matching `react.dom.html.*HTMLAttributes` and adding
 * `render`. Left unresolved, the parent is silently dropped and every part loses its DOM attributes.
 *
 * The state type argument is discarded: it only parameterizes the `className` / `style` / `render`
 * callbacks, which are typed per part by the generated `.ext.kt` helpers instead.
 */
private fun String.resolveComponentProps(): String =
    COMPONENT_PROPS.replace(this) { match ->
        val tag = match.groupValues[1]
        "BaseUi" + tag.replaceFirstChar(Char::uppercase) + "Props"
    }

// `BaseUIComponentProps<'div', State>` / `<'div', State<T>>` / `<'div', State, RenderProps>`, and the
// union-of-tags form `<'h1' | 'h2' | … , State>` used by `Popover.Title`. Resolve the heading union to
// the first tag as a deterministic props marker; all heading tags share the HTMLHeadingElement
// attribute surface. This does not select the runtime default: Popover.Title renders an h2 by default.
// The alternation tolerates one level of nesting in the trailing arguments.
private val COMPONENT_PROPS =
    Regex("""BaseUIComponentProps<'([a-z0-9]+)'(?:\s*\|\s*'[a-z0-9]+')*\s*,\s*(?:[^<>]|<[^<>]*>)*>""")

/**
 * `preventUnmountOnClose(): void;` → `preventUnmountOnClose: () => void;`
 *
 * The shared member converter understands arrow-typed properties (`unmount: () => void`) but not TS
 * method signatures, which it turns into `var preventUnmountOnClose(): Any?`. Base UI uses the method
 * form in its event-details and actions types.
 */
private fun String.arrowifyMethodSignatures(): String =
    METHOD_SIGNATURE.replace(this) { match ->
        val (indent, name, params, returnType) = match.destructured
        "$indent$name: ($params) => $returnType;"
    }

private val METHOD_SIGNATURE =
    Regex("""^(\s+)(\w+)\(([^)]*)\): ([\w.<>\[\]| ]+);$""", RegexOption.MULTILINE)

private fun String.flattenBaseUiNamespaces(
    aliases: Map<String, String>,
): String {
    var result = NAMESPACE_BLOCK.replace(this, "")

    // Longest first: `Menu.Root.Props` must not be partially rewritten by a `Menu.Root` entry.
    for ((reference, target) in aliases.entries.sortedByDescending { it.key.length }) {
        result = result.replace(
            Regex(Regex.escape(reference) + "(?![A-Za-z0-9_])"),
            Regex.escapeReplacement(target),
        )
    }

    return result
}

/**
 * Collects `<Namespace>.<Member>` → flat-declaration aliases from every given `.d.ts`, so that
 * cross-file references resolve. See [flattenBaseUiNamespaces].
 */
internal fun buildBaseUiAliases(
    files: Iterable<File>,
    modules: Iterable<BaseUiModule> = emptyList(),
): Map<String, String> {
    val aliases = mutableMapOf<String, String>()

    for (file in files) {
        // Base UI ships its `.d.ts` without a trailing newline, and the namespace block is the last
        // declaration in the file — `NAMESPACE_BLOCK` needs the closing `}` to be newline-terminated,
        // so add it here as `convertDefinitions` does for the conversion pass.
        val content = file.readText()
            .replace("\r\n", "\n")
            .let { if (it.endsWith("\n")) it else "$it\n" }

        for (block in NAMESPACE_BLOCK.findAll(content)) {
            val (namespace, body) = block.destructured

            for (alias in NAMESPACE_ALIAS.findAll(body)) {
                val (member, target) = alias.destructured
                aliases["$namespace.$member"] = target
            }
        }
    }

    // Two-level namespace references across modules: `Field.Control.Props` (used by `input`),
    // `Menu.Root.Props` (used by `context-menu`), etc.
    // Maps `$namespace.${part.alias}.$member` -> target for every member discovered above.
    for (module in modules) {
        val namespace = module.namespace ?: continue
        for (part in module.parts) {
            val prefix = "${part.declaredName}."
            for ((key, target) in aliases.filterKeys { it.startsWith(prefix) }) {
                val member = key.removePrefix(prefix)
                aliases["$namespace.${part.alias}.$member"] = target
            }
        }
    }

    return aliases
}

private val NAMESPACE_BLOCK = Regex("""export declare namespace (\w+) \{\n(.*?)\n}\n""", RegexOption.DOT_MATCHES_ALL)

// `type Props<Payload = unknown> = MenuRootProps<Payload>;` → member `Props`, target `MenuRootProps`.
// The target is captured without its own type arguments (see flattenBaseUiNamespaces).
// The optional `<…>` is the alias' own parameter list, which may carry defaults containing `=`
// (`type Props<Payload = unknown> = …`), so it is matched up to its closing angle bracket — tolerating
// one level of nesting, as `GENERIC_INTERFACE` and `EVENT_DETAILS_ALIAS` do. Without that,
// `form`'s `type Props<FormValues extends Record<string, any> = Record<string, any>> = FormProps<…>`
// stops at the inner `>` and maps `Form.Props` to `Record`, which is worse than not mapping it: an
// unresolved dotted name is dropped by `isAcceptableParent`, whereas `Record` passes as an identifier.
//
// `(?:^|\n)`, not `\n`: `NAMESPACE_BLOCK` captures the body starting *at* its first member, so anchoring
// on a preceding newline dropped that member from every block — `MenuPopup.Props` and `MenuRoot.State`
// among them. Nothing referred to a first member until `slider`, whose `SliderLabelProps` is declared
// against `SliderLabel.State`.
private val NAMESPACE_ALIAS =
    Regex("""(?:^|\n)\s*type (\w+)(?:<(?:[^<>]|<[^<>]*>)*>)?\s*=\s*([A-Za-z0-9_.]+)""")

/**
 * Scans Base UI `.d.ts` files for exported type aliases and string-literal unions so that per-part
 * unions (`export type MenuRootOrientation = 'horizontal' | 'vertical'`) and simple aliases
 * (`export type TabsRootOrientation = BaseOrientation`) resolve as known Kotlin types instead of
 * widening to `Any? /* … */`. See gap 5 follow-up and gap 8.
 */
internal fun harvestBaseUiExportedTypes(
    files: Iterable<File>,
): Map<String, String> {
    val knownTypes = mutableMapOf<String, String>()
    val exportTypeRegex = Regex("""export (?:declare )?type (\w+)\s*=\s*([^;]+);""")

    for (file in files) {
        val content = file.readText()
        for (match in exportTypeRegex.findAll(content)) {
            val (name, rhsRaw) = match.destructured
            val rhs = rhsRaw.trim()
            when {
                // String literal union: e.g. `'idle' | 'loading' | 'loaded' | 'error'`
                rhs.startsWith("'") && rhs.endsWith("'") && !rhs.contains("\n") -> {
                    knownTypes[name] = if (rhs.contains("undefined")) "$name?" else name
                }
                // Alias to BaseOrientation / Orientation
                rhs == "BaseOrientation" || rhs == "Orientation" -> {
                    knownTypes[name] = "Orientation"
                }
                // Alias to any | null
                rhs == "any | null" -> {
                    knownTypes[name] = "Any?"
                }
            }
        }
    }

    return knownTypes
}

