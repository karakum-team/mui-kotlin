package karakum.mui

import java.io.File
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertFalse

class BaseUiFunctionTypeTest {
    @Test
    fun convertsEachParameterAndTheResultIndependently() {
        val source = """
            change?: ((value: T extends number ? number : T, details: ChangeDetails) => void) | undefined;
            validate: (value: string, options?: number | null) => string | boolean
        """.trimIndent()

        val body = convertMembers(source, nullableUndefined = true)
        assertContains(body, "var change: ((value: Any? /* T extends number ? number : T */, details: ChangeDetails)->Unit)?")
        assertContains(body, "var validate: (value: String, options: Number?)->Any? /* string | boolean */")
    }

    @Test
    fun respectsTheDelimitersInNestedCallbacksAndTheirTypes() {
        val source = """
            result?: ((mapper?: (item: { tag: 'a,b | c)'; pair: [string, number]; }, details: Details) => boolean | undefined,
                handlers: ReadonlyArray<(value: HTMLElement | undefined) => string>) => Promise<(() => Status) | undefined>) | undefined
        """.trimIndent()
        val body = convertMembers(source, knownTypes = mapOf("Status" to "Status?"), nullableUndefined = true)

        assertEquals(
            "var result: ((mapper: ((item: Any? /* { tag: 'a,b | c)'; pair: [string, number]; } */, " +
                "details: Details)->Boolean?)?, handlers: ReadonlyArray<(value: web.html.HTMLElement?)->String>)->Promise<(()" +
                "->Status?)?>)?",
            body,
        )
    }

    @Test
    fun widensOnlyAnUnsupportedNestedSignatureAndEscapesMarkers() {
        val source = """
            nested: (callback: <T>(item: T) => T, value: string, bad: Registry["x */ , | )"]) => void;
            unknownArity: (...input: string[]) => void
        """.trimIndent()
        val body = convertMembers(source, nullableUndefined = true)

        assertContains(
            body,
            "var nested: (callback: Any? /* <T>(item: T) => T */, value: String, bad: Any? /* Registry[\"x * / , | )\"] */)->Unit",
        )
        assertContains(body, "var unknownArity: Any? /* (...input: string[]) => void */")
    }

    @Test
    fun convertsSingleLineInlineEventMembers() {
        val file = kotlin.io.path.createTempDirectory("base-ui-event").toFile().resolve("Part.d.ts")
        try {
            file.writeText("export type PartEventDetails = BaseUIHighlightEventDetails<Reason, { label: string | undefined; enabled: boolean }>;")
            val body = convertDefinitions(
                definitionFile = file,
                typesOnly = true,
                nullableUndefined = true,
                preprocess = { adaptBaseUiContent(it, emptyMap(), emptyMap()) },
            ).main
            assertContains(body, "external interface PartEventDetails: BaseUIHighlightEventDetails {")
            assertContains(body, "var label: String?")
            assertContains(body, "var enabled: Boolean")
        } finally {
            file.parentFile.deleteRecursively()
        }
    }

    @Test
    fun convertsThePinnedMenuAndCollapsibleCallbacksWhenDependenciesArePresent() {
        val directory = listOf(File("build/js/node_modules/@base-ui/react"), File("../build/js/node_modules/@base-ui/react"))
            .firstOrNull(File::isDirectory) ?: return
        val menu = directory.resolve("menu/root/MenuRoot.d.ts")
        val submenu = directory.resolve("menu/submenu-root/MenuSubmenuRoot.d.ts")
        val contextMenu = directory.resolve("context-menu/root/ContextMenuRoot.d.ts")
        val collapsible = directory.resolve("collapsible/root/useCollapsibleRoot.d.ts")
        val aliases = buildBaseUiAliases(listOf(menu, submenu, contextMenu, collapsible))
        val knownTypes = BASE_UI_MENU_KNOWN_TYPES + ("TransitionStatus" to "TransitionStatus?")
        val menuSource = menu.readText()

        fun convert(file: File, adapt: (String) -> String = { it }) = convertDefinitions(
            definitionFile = file,
            typesOnly = true,
            keepEmptyBodyParents = true,
            collapseMemberValueObjects = true,
            nullableUndefined = true,
            knownTypes = knownTypes,
            preprocess = { adaptBaseUiContent(adapt(it), aliases, knownTypes) },
        ).main

        val menuBody = convert(menu)
        assertContains(menuBody, "external interface MenuRootHighlightEventDetails: BaseUIHighlightEventDetails {")
        assertContains(menuBody, "var label: String?")
        val bodies = listOf(
            menuBody,
            convert(submenu) { adaptBaseUiMenuSubmenuRoot(it, menuSource) },
            convert(contextMenu) { adaptBaseUiContextMenuRoot(it, menuSource) },
        )
        for (body in bodies) {
            assertContains(
                body,
                "var onItemHighlighted: ((highlightedItem: web.html.HTMLElement?, eventDetails: MenuRootHighlightEventDetails)->Unit)?",
            )
            assertFalse("var onItemHighlighted: Any" in body)
        }

        assertContains(convert(collapsible), "var handleTrigger: (event: react.dom.events.UIEvent<*, *>)->Unit")
    }
}
