package karakum.mui

import kotlin.io.path.createTempDirectory
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertFalse

class MaterialDependenciesTest {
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
