package karakum.mui

import groovy.json.JsonSlurper
import java.io.File

/** Check public value exports against discovery before missing declarations can disappear from the generated API. */
internal fun validateBaseUiPublicExports(typesDir: File, modules: List<BaseUiModule>) {
    val root = typesDir.canonicalFile
    val manifest = JsonSlurper().parse(root.resolve("package.json")) as? Map<*, *>
    val exports = requireNotNull(manifest?.get("exports") as? Map<*, *>) { "Missing Base UI package exports map" }
    val publicModules = exports.keys.filterIsInstance<String>().filter { it.startsWith("./") }
        .map { it.removePrefix("./") }
        .filter { !it.startsWith("internals/") && it !in setOf("package.json", "types") }
        .toSet()
    val ids = modules.mapTo(mutableSetOf()) { it.id }
    require(ids.size == modules.size && ids == publicModules) {
        "Base UI public modules differ from discovery. Missing ${publicModules - ids}, unexpected ${ids - publicModules}"
    }
    if ("./types" in exports) {
        require(root.resolve("types/index.d.ts").baseUiExportHeaders().all { it.firstOrNull() in TYPE_EXPORTS }) {
            "Base UI types subpath has value exports"
        }
    }

    val targetValues = mutableMapOf<File, Set<String>>()
    for (module in modules) {
        // baseUiModules validates the complete local star declarations and their export lists.
        if (module.id in VALIDATED_LOCAL_STAR_MODULES) continue

        val index = root.resolve("${module.id}/index.d.ts")
        val partsIndex = index.resolveSibling("index.parts.d.ts")
        val outer = index.indexExports(root, allowNamespace = true)
        require(outer.namespace == module.namespace) {
            "Base UI ${module.id} namespace differs from discovery. Declared ${outer.namespace}, discovered ${module.namespace}"
        }
        val inner = if (outer.namespace != null || outer.parts.any { it.file == partsIndex })
            partsIndex.indexExports(root, allowNamespace = false).parts
        else emptyList()
        require(inner.distinctBy { it.alias }.size == inner.size) { "Duplicate Base UI exports in $partsIndex" }

        val expected = if (outer.namespace != null) {
            require(outer.parts.isEmpty()) { "Unsupported Base UI direct values beside ${outer.namespace}: ${outer.parts.map { it.alias }}" }
            inner
        } else outer.parts.map { part ->
            if (part.file != partsIndex) part
            else requireNotNull(inner.singleOrNull { it.alias == part.declaredName }) {
                "Missing Base UI export ${part.declaredName} for ${module.id}.${part.alias}"
            }.copy(alias = part.alias)
        }

        for (part in expected) {
            val declared = targetValues.getOrPut(part.file) {
                part.file.baseUiExportHeaders().mapNotNull { header ->
                    val binding = header.withoutDeclare()
                    binding.getOrNull(1)?.takeIf { binding[0] in VALUE_DECLARATIONS }
                }.toSet()
            }
            require(part.declaredName in declared) {
                "Base UI ${module.id}.${part.alias} targets missing or unsupported value ${part.declaredName} in ${part.file.relativeTo(root)}"
            }
        }

        val discovered = (module.parts + module.functions).map { it.copy(file = it.file.canonicalFile) }
        require(expected.distinctBy { it.alias }.size == expected.size && discovered.size == expected.size &&
                discovered.toSet() == expected.toSet()) {
            "Base UI ${module.id} values differ from discovery. " +
                "Missing ${expected.toSet() - discovered.toSet()}, unexpected ${discovered.toSet() - expected.toSet()}"
        }
    }
}

private val VALIDATED_LOCAL_STAR_MODULES = setOf("merge-props", "use-render")
private val TYPE_EXPORTS = setOf("type", "interface")
private val VALUE_DECLARATIONS = setOf("function", "const", "class", "let", "var", "enum")
private val METADATA_NAMESPACE = Regex("""\w+(?:DataAttributes|CssVariables|CssVars)""")
private val NAMED_VALUE = Regex("""(type )?(\w+)(?: as (\w+))?""")

private fun List<String>.withoutDeclare(): List<String> = if (firstOrNull() == "declare") drop(1) else this

private data class BaseUiIndexExports(val namespace: String?, val parts: List<BaseUiPart>)

private fun File.indexExports(root: File, allowNamespace: Boolean): BaseUiIndexExports {
    var namespace: String? = null
    val parts = mutableListOf<BaseUiPart>()
    for (header in baseUiExportHeaders()) {
        val text = header.joinToString(" ")
        when (header.firstOrNull()) {
            in TYPE_EXPORTS -> Unit
            "*" -> {
                val alias = header.getOrNull(2)
                require(allowNamespace && header.getOrNull(1) == "as" && alias != null && header.getOrNull(3) == "from") {
                    "Unsupported Base UI star re-export in $name: $text"
                }
                if (METADATA_NAMESPACE.matches(alias)) continue // Checked by baseUiMetadata.
                val target = header.getOrNull(4)?.unquoteExportPath()
                require(target == "./index.parts.js" && namespace == null) {
                    "Unsupported Base UI namespace export in $name: $text"
                }
                namespace = alias
            }
            "{" -> {
                val close = header.indexOf("}")
                require(close > 0) { "Unsupported Base UI export in $name: $text" }
                val bindings = header.subList(1, close).joinToString(" ").split(',').map(String::trim)
                    .filter(String::isNotEmpty).map { binding ->
                        requireNotNull(NAMED_VALUE.matchEntire(binding)) { "Unsupported Base UI binding in $name: $binding" }
                    }.filter { it.groupValues[1].isEmpty() }
                if (bindings.isEmpty()) continue
                val target = header.getOrNull(close + 2)?.unquoteExportPath()
                require(header.getOrNull(close + 1) == "from" && target != null &&
                        (target.startsWith("./") || target.startsWith("../")) && target.endsWith(".js")) {
                    "Unsupported Base UI value re-export in $name: $text"
                }
                val file = parentFile.resolve(target.removeSuffix(".js") + ".d.ts").canonicalFile
                require(file.startsWith(root) && file.isFile) { "Missing or external Base UI export target $target in $this" }
                for (binding in bindings) {
                    val (_, declared, alias) = binding.destructured
                    parts += BaseUiPart(alias.ifEmpty { declared }, declared, file)
                }
            }
            else -> {
                val binding = header.withoutDeclare()
                val declared = binding.getOrNull(1)
                // useMediaQuery merges its function with a type namespace of the same name.
                if (allowNamespace && binding.firstOrNull() == "namespace" && parts.any { it.alias == declared && it.file == this })
                    continue
                require(allowNamespace && declared != null && binding.firstOrNull() in VALUE_DECLARATIONS) {
                    "Unsupported Base UI value export in $name: $text"
                }
                val part = BaseUiPart(declared, declared, this)
                if (part !in parts) parts += part // Overloads share one runtime binding.
            }
        }
    }
    return BaseUiIndexExports(namespace, parts)
}

private fun String.unquoteExportPath(): String? =
    if (length > 1 && first() == last() && first() in setOf('"', '\'')) substring(1, lastIndex) else null

/** Reuse the declaration lexer to keep comments, imports and type bodies out of the export inventory. */
internal fun File.baseUiExportHeaders(): List<List<String>> {
    require(isFile) { "Missing Base UI declaration index $this" }
    val tokens = baseUiDeclarationTokens(readText())
    val positions = buildList {
        var depth = 0
        for ((index, token) in tokens.withIndex()) {
            when (token) {
                "{" -> depth++
                "}" -> depth--
                "export" -> if (depth == 0) add(index)
            }
        }
    }
    return positions.mapIndexed { index, start ->
        tokens.subList(start + 1, positions.getOrElse(index + 1) { tokens.size })
    }
}
