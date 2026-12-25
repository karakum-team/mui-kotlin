package karakum.mui

import java.io.File
import kotlin.io.path.createTempDirectory
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class MaterialDependenciesTest {
    @Test
    fun installedMaterialGeneratesWithoutLegacyBaseReferences() {
        val modules = listOf(File("build/js/node_modules"), File("../build/js/node_modules"))
            .firstOrNull { it.resolve("@mui/material/package.json").isFile } ?: return
        val output = createTempDirectory("material-dependencies").toFile()
        try {
            val types = modules.resolve("@mui/material")
            with(RuntimeBindings(modules, output)) {
                generateMaterialDeclarations(types, output)
                generateStylesDeclarations(types.resolve("styles"), output)
                generateTransitionsDeclarations(output)
            }
            val material = output.resolve("mui/material")
            val expected = listOf("Autocomplete", "Popper", "Snackbar", "Stepper.ext", "styles/createTheme", "transitions/Stubs")
            for (name in expected) {
                assertTrue(material.resolve("$name.kt").isFile, "Missing $name.kt")
            }
            val legacy = Regex("""\bmui\.base\b|@mui/base\b""")
            for (file in material.walkTopDown().filter { it.extension == "kt" }) {
                assertFalse(legacy.containsMatchIn(file.readText()), "Legacy Base reference in ${file.name}")
            }
        } finally {
            output.deleteRecursively()
        }
    }

    @Test
    fun stepperExportsBothMaterialOrientations() {
        val root = createTempDirectory("material-orientation").toFile()
        try {
            val types = root.resolve("@mui/material")
            val stepper = types.resolve("Stepper/Stepper.d.ts")
            stepper.parentFile.mkdirs()
            stepper.writeText("export type Orientation = 'horizontal' | 'vertical';")
            val output = root.resolve("generated")
            RuntimeBindings(root, output).generateMaterialDeclarations(types, output)

            val material = output.resolve("mui/material")
            val union = material.resolve("Stepper.ext.kt").readText()
            assertContains(union, "sealed /* union */")
            assertContains(union, "external interface Orientation")
            assertContains(union, """@JsValue("horizontal")""")
            assertContains(union, """@JsValue("vertical")""")
            assertFalse(material.resolve("Orientation.kt").exists())
        } finally {
            root.deleteRecursively()
        }
    }

    @Test
    fun resolvesClickAwayListenerInTheDeclaringPackage() {
        // Both Snackbar modules use a local listener. A global FQN would silently
        // change the Material slot even though both interfaces have the same name.
        assertEquals("ClickAwayListenerProps", kotlinType("ClickAwayListenerProps"))
    }
}
