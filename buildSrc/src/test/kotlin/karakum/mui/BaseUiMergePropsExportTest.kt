package karakum.mui

import java.io.File
import kotlin.io.path.createTempDirectory
import kotlin.test.*

class BaseUiMergePropsExportTest {
    @Test
    fun collapsesOnlyTheFourFixedAritiesToOneNamedImport() = withPackage { dir ->
        val module = baseUiModules(dir, setOf("merge-props")).single()
        val source = dir.resolve("merge-props/mergeProps.d.ts")
        assertEquals("merge-props", module.id)
        assertNull(module.namespace)
        assertEquals(emptyList(), module.parts)
        assertEquals(names.map { BaseUiPart(it, it, source) }, module.functions)

        val bindings = module.functions.joinToString("\n\n") {
            baseUiFunctionDeclaration(it, module.id, emptyMap(), emptyMap())
        }
        val path = "@base-ui/react/merge-props"
        val file = "@file:JsModule(\"$path\")\n\npackage baseui\n\n$bindings\n"
        val runtime = runtimeDeclarations(file)
        assertEquals(names, runtime.map { it.name })
        assertTrue(runtime.all { it.jsName == null && it.members.isEmpty() })
        assertEquals(listOf(file), renderRuntimeFiles(file, names.map { ResolvedRuntimeBinding(path, it) }))
        assertTrue(runtimeDeclarations(baseUiMergePropsOverloads()).isEmpty())
    }

    @Test
    fun rejectsMissingRenamedTypeOnlyAndAdditionalEntryExports() = withPackage { dir ->
        val entry = dir.resolve("merge-props/index.d.ts")
        for (replacement in listOf(
            index.replace("export *", "export type *"),
            index.replace("./mergeProps.js", "./useRender.js"),
            index.replace("./mergeProps.js", "../mergeProps.js"),
            index + index,
            index + """export { extra } from "./other.js";""",
            index + """export type { HTMLProps, ComponentRenderFn } from "../internals/types.js";""",
        )) {
            entry.writeText(replacement)
            assertFailsWith<IllegalArgumentException>(replacement) { baseUiModules(dir, setOf("merge-props")) }
        }
        entry.delete()
        assertFailsWith<IllegalArgumentException> { baseUiModules(dir, setOf("merge-props")) }
    }

    @Test
    fun rejectsChangesToTheExportSetBeforeDeduplicatingOverloads() = withPackage { dir ->
        val source = dir.resolve("merge-props/mergeProps.d.ts")
        for (replacement in listOf(
            declaration.substringAfter('\n'),
            declaration.substringBefore('\n') + "\n" + declaration,
            declaration.replace("mergePropsN", "renamed"),
            declaration.replace("export {};", "export declare function mergePropsN(): unknown;"),
            declaration.replace("export {};", "export declare const extra: unknown;"),
            declaration.replace("export {};", "export default mergeProps;"),
            declaration.replace("export {};", "export { extra } from \"./other.js\";"),
        )) {
            source.writeText(replacement)
            assertFailsWith<IllegalArgumentException>(replacement) { baseUiModules(dir, setOf("merge-props")) }
        }
        source.delete()
        assertFailsWith<IllegalArgumentException> { baseUiModules(dir, setOf("merge-props")) }
    }

    @Test
    fun keepsTheInstalledStarExportsSeparateFromEachOtherAndTheirTypes() {
        val reactDir = listOf(File("build/js/node_modules/@base-ui/react"), File("../build/js/node_modules/@base-ui/react"))
            .firstOrNull(File::isDirectory) ?: return
        val modules = baseUiModules(reactDir, setOf("merge-props", "use-render"))
        val runtime = modules.associate { module ->
            module.id to module.functions.flatMap {
                runtimeDeclarations(baseUiFunctionDeclaration(it, module.id, emptyMap(), emptyMap())).map { it.name }
            }
        }
        assertEquals(mapOf("merge-props" to names, "use-render" to listOf("useRender")), runtime)
        assertTrue(runtimeDeclarations(baseUiMergePropsDeclarations(reactDir)).isEmpty())
    }

    private fun withPackage(test: (File) -> Unit) {
        val dir = createTempDirectory("base-ui-merge-props-exports-").toFile()
        try {
            val module = dir.resolve("merge-props").also { it.mkdirs() }
            module.resolve("index.d.ts").writeText(index)
            module.resolve("mergeProps.d.ts").writeText(declaration)
            test(dir)
        } finally {
            dir.deleteRecursively()
        }
    }

    private companion object {
        val names = listOf("mergeProps", "mergePropsN", "makeEventPreventable", "mergeClassNames")
        const val index = """export * from "./mergeProps.js";"""
        val declaration = """
            export declare function mergeProps(a: P, b: P, c: P, d: P, e: P): P;
            export declare function mergeProps(a: P, b: P, c: P, d: P): P;
            export declare function mergeProps(a: P, b: P, c: P): P;
            export declare function mergeProps(a: P, b: P): P;
            export declare function mergePropsN(props: P[]): P;
            export declare function makeEventPreventable(event: E): E;
            export declare function mergeClassNames(a: string, b: string): string;
            export {};
        """.trimIndent()
    }
}
