package karakum.mui

import java.io.File
import kotlin.io.path.createTempDirectory
import kotlin.test.*

class BaseUiUseRenderExportTest {
    @Test
    fun followsTheUseRenderValueStarWithoutImportingItsTypeOnlyExports() = withPackage { dir ->
        val source = dir.resolve("use-render/useRender.d.ts")
        dir.source("merge-props/index.d.ts", """export * from "./mergeProps.js";""")
        dir.source("merge-props/mergeProps.d.ts", "export declare function mergeProps(): unknown;")
        val modules = baseUiModules(dir, setOf("use-render", "merge-props"))
        val module = modules.single()
        assertEquals("use-render", module.id)
        assertNull(module.namespace)
        assertEquals(emptyList(), module.parts)
        assertEquals(listOf(BaseUiPart("useRender", "useRender", source)), module.functions)

        val declaration = baseUiFunctionDeclaration(module.functions.single(), module.id, emptyMap(), emptyMap())
        assertContains(declaration, "Renders a Base UI element.")
        assertContains(declaration, "internal external fun useRender(params: UseRenderParameters<*>): react.ReactElement<*>?")
        assertEquals(listOf("useRender"), runtimeDeclarations(declaration).map { it.name })
    }

    @Test
    fun rejectsMissingRenamedTypeOnlyOrAdditionalEntryExports() = withPackage { dir ->
        val indexFile = dir.resolve("use-render/index.d.ts")
        for (replacement in listOf(
            index.replace("export *", "export type *"),
            index.replace("./useRender.js", "./renamed.js"),
            index.replace("export type {", "export {"),
            index.replace("HTMLProps", "OtherProps"),
            index.replace("../internals/types.js", "../internals/other.js"),
            index + "\nexport * from \"./other.js\";",
            index + "\nexport { extra } from \"./useRender.js\";",
            index + "\nexport type { Extra } from \"./useRender.js\";",
        )) {
            indexFile.writeText(replacement)
            assertFailsWith<IllegalArgumentException>(replacement) { baseUiModules(dir, setOf("use-render")) }
        }
        indexFile.delete()
        assertFailsWith<IllegalArgumentException> { baseUiModules(dir, setOf("use-render")) }
    }

    @Test
    fun rejectsAdditionalOrOverloadedRuntimeValuesAndAMissingStarTarget() = withPackage { dir ->
        val source = dir.resolve("use-render/useRender.d.ts")
        for (replacement in listOf(
            declaration + "\nexport declare const extra: unknown;",
            declaration + "\nexport declare function useRender(): unknown;",
            declaration + "\nexport { extra } from \"./other.js\";",
            declaration.replace("function useRender", "function renamed"),
        )) {
            source.writeText(replacement)
            assertFailsWith<IllegalArgumentException>(replacement) { baseUiModules(dir, setOf("use-render")) }
        }
        source.delete()
        assertFailsWith<IllegalArgumentException> { baseUiModules(dir, setOf("use-render")) }
    }

    @Test
    fun verifiesExactlyOneInternalNamedImportAlongsideThePublicKotlinOverloads() = withPackage { dir ->
        val module = baseUiModules(dir, setOf("use-render")).single()
        val binding = baseUiFunctionDeclaration(module.functions.single(), module.id, emptyMap(), emptyMap())
        val source = listOf(
            "@file:JsModule(\"@base-ui/react/use-render\")",
            "package baseui",
            binding,
            "fun useRender(): react.ReactElement<*> = checkNotNull(useRender(UseRenderParameters()))",
            "fun useRender(enabled: Boolean): react.ReactElement<*>? = useRender(UseRenderParameters(enabled = enabled))",
        ).joinToString("\n\n")
        val runtime = runtimeDeclarations(source).single()
        assertEquals("useRender", runtime.name)
        assertNull(runtime.jsName)
        assertEquals(emptyList(), runtime.members)
        val resolved = renderRuntimeFiles(source, listOf(ResolvedRuntimeBinding("@base-ui/react/use-render", "useRender")))
        assertEquals(listOf(source), resolved)
        assertFalse("@JsName" in resolved.single())
        assertContains(resolved.single(), "internal external fun useRender(params:")

        val rebound = renderRuntimeBindings(source, listOf(ResolvedRuntimeBinding("@base-ui/react/use-render", "renamed")))
        assertContains(rebound, "@JsName(\"renamed\")\ninternal external fun useRender(params:")
        assertEquals("renamed", runtimeDeclarations(rebound).single().jsName)
    }

    @Test
    fun discoversOnlyTheNamedHookFromTheInstalledPackage() {
        val reactDir = listOf(File("build/js/node_modules/@base-ui/react"), File("../build/js/node_modules/@base-ui/react"))
            .firstOrNull(File::isDirectory) ?: return
        val module = baseUiModules(reactDir, setOf("use-render", "merge-props")).single()
        assertEquals("use-render", module.id)
        assertEquals(emptyList(), module.parts)
        assertEquals(listOf("useRender"), module.functions.map { it.alias })
        val declaration = baseUiFunctionDeclaration(module.functions.single(), module.id, emptyMap(), emptyMap())
        assertEquals(listOf("useRender"), runtimeDeclarations(declaration).map { it.name })
    }

    private fun withPackage(test: (File) -> Unit) {
        val dir = createTempDirectory("base-ui-use-render-exports-").toFile()
        try {
            dir.source("use-render/index.d.ts", index)
            dir.source("use-render/useRender.d.ts", declaration)
            test(dir)
        } finally {
            dir.deleteRecursively()
        }
    }

    private fun File.source(path: String, content: String): File = resolve(path).apply {
        parentFile.mkdirs()
        writeText(content.trimIndent())
    }

    private companion object {
        val index = """
            export * from "./useRender.js";
            export type { HTMLProps, ComponentRenderFn } from "../internals/types.js";
        """.trimIndent()

        val declaration = """
            /** Renders a Base UI element. */
            export declare function useRender<State>(params: useRender.Parameters<State>): useRender.ReturnValue;
            export interface UseRenderParameters<State> {}
            export declare namespace useRender {
              type Parameters<State> = UseRenderParameters<State>;
              type ReturnValue = React.ReactElement;
            }
        """.trimIndent()
    }
}
