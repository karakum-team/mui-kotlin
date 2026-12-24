package karakum.mui

import java.io.File
import kotlin.io.path.createTempDirectory
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertTrue

class BaseUiOffsetTest {
    @Test
    fun exposesTheCallbackAndItsReadOnlyPlacementData() = withPositioning { file ->
        val declarations = baseUiOffsetDeclarations(file)

        assertContains(declarations, "typealias OffsetFunction = (data: OffsetFunctionData) -> Double")
        assertContains(declarations, "@kotlinx.js.JsPlainObject\nexternal interface OffsetFunctionData {")
        assertContains(declarations, "@kotlinx.js.JsPlainObject\nexternal interface OffsetDimensions {")
        assertEquals(
            listOf(
                "val side: Side",
                "val align: Align",
                "val anchor: OffsetDimensions",
                "val positioner: OffsetDimensions",
                "val width: Double",
                "val height: Double",
            ),
            declarations.lineSequence().map(String::trim)
                .filter { it.startsWith("val ") || it.startsWith("var ") }.toList(),
        )
        assertTrue(runtimeDeclarations(declarations).isEmpty())
    }

    @Test
    fun keepsBothOffsetArmsOnTheSharedProps() = withPositioning { file ->
        val converted = convertDefinitions(
            definitionFile = file,
            typesOnly = true,
            keepEmptyBodyParents = true,
            collapseMemberValueObjects = true,
            nullableUndefined = true,
        )
        for (property in listOf("sideOffset", "alignOffset")) {
            assertContains(converted.main, "var $property: Any? /* number | OffsetFunction */")
        }
    }

    @Test
    fun rejectsDriftInTheCallbackOrEitherSharedProp() = withPositioning { file ->
        val source = file.readText()
        for ((pinned, changed) in listOf(
            "side: Side;" to "side?: Side;",
            "align: Align;" to "align: Side;",
            "  anchor: {" to "  reference: {",
            "  positioner: {" to "  positioner?: {",
            "    width: number;" to "    width: string;",
            "    height: number;" to "    height?: number;",
            "}) => number;" to "}) => void;",
            "sideOffset?: number | OffsetFunction | undefined;" to "sideOffset?: OffsetFunction | undefined;",
            "alignOffset?: number | OffsetFunction | undefined;" to "alignOffset?: number | undefined;",
        )) {
            require(pinned in source) { "Missing fixture text: $pinned" }
            file.writeText(source.replaceFirst(pinned, changed))
            assertFailsWith<IllegalArgumentException>(changed) {
                baseUiOffsetDeclarations(file)
            }
        }
    }

    @Test
    fun acceptsTheInstalledContractWhenAvailable() {
        val file = listOf("build/js", "../build/js")
            .map { File(it, "node_modules/@base-ui/react/internals/useAnchorPositioning.d.ts") }
            .firstOrNull(File::isFile) ?: return
        assertContains(baseUiOffsetDeclarations(file), "typealias OffsetFunction = (data: OffsetFunctionData) -> Double")
    }

    private fun withPositioning(test: (File) -> Unit) {
        val directory = createTempDirectory("base-ui-offset-").toFile()
        try {
            val file = directory.resolve("useAnchorPositioning.d.ts")
            file.writeText(OFFSET_FUNCTION.trimIndent() + "\n" + BASE_UI_SHARED_POSITIONING_PARAMETERS.trimIndent())
            test(file)
        } finally {
            directory.deleteRecursively()
        }
    }

    private companion object {
        // @base-ui/react 1.9.0, internals/useAnchorPositioning.d.ts.
        const val OFFSET_FUNCTION = """
            export type OffsetFunction = (data: {
              side: Side;
              align: Align;
              anchor: {
                width: number;
                height: number;
              };
              positioner: {
                width: number;
                height: number;
              };
            }) => number;
        """
    }
}
