package karakum.mui

import kotlin.test.Test
import kotlin.test.assertEquals

class MaterialDependenciesTest {
    @Test
    fun resolvesClickAwayListenerInTheDeclaringPackage() {
        // Both Snackbar modules use a local listener. A global FQN would silently
        // change the Material slot even though both interfaces have the same name.
        assertEquals("ClickAwayListenerProps", kotlinType("ClickAwayListenerProps"))
    }
}
