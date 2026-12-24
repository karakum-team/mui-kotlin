package karakum.mui

import java.io.File
import kotlin.io.path.createTempDirectory
import kotlin.test.*

class BaseUiCollapsibleTest {
    @Test
    fun projectsOnlyTheThreeReadOnlyFieldsAndInheritsThemOnce() = withCollapsible { directory ->
        val root = convert(directory, ROOT)
        val header = "@JsPlainObject\nexternal interface CollapsibleRootState {"
        assertContains(root, header)
        val members = root.substringAfter(header).substringBefore('}').lineSequence()
            .map(String::trim).filter { it.startsWith("val ") || it.startsWith("var ") }
        assertEquals(
            listOf("val disabled: Boolean", "val open: Boolean", "val transitionStatus: TransitionStatus?"),
            members.sorted().toList(),
        )
        assertFalse("UseCollapsibleRootReturnValue" in root)
        for (path in listOf(TRIGGER, PANEL)) {
            val body = convert(directory, path)
            val name = directory.resolve(path).name.removeSuffix(".d.ts")
            assertTrue(body.trimEnd().endsWith("@JsPlainObject\nexternal interface ${name}State : CollapsibleRootState"), body)
            assertFalse("transitionStatus" in body)
        }
    }

    @Test
    fun preservesDomPropsAndPartSpecificHelperSignatures() = withCollapsible { directory ->
        val root = convert(directory, ROOT)
        for (prop in listOf("open", "defaultOpen", "disabled"))
            assertContains(root, "var $prop: Boolean?")
        assertContains(root, "var onOpenChange: ((open: Boolean, eventDetails: CollapsibleRootChangeEventDetails)->Unit)?")
        val panel = convert(directory, PANEL)
        assertContains(panel, "var hiddenUntilFound: Boolean?")
        assertContains(panel, "var keepMounted: Boolean?")

        val parts = mapOf(
            "CollapsibleRoot" to root,
            "CollapsiblePanel" to panel,
            "CollapsibleTrigger" to convert(directory, TRIGGER),
        )
        for ((name, body) in parts) {
            val parents = if (name == "CollapsibleTrigger") "NativeButtonProps,BaseUiButtonProps" else "BaseUiDivProps"
            assertContains(body.replace(Regex("""\s+"""), ""), "externalinterface${name}Props:$parents")
            assertEquals(1, Regex("@JsPlainObject").findAll(body).count(), name)
            val helpers = baseUiStateHelpers(name, body)
            for (property in listOf("className", "style", "render"))
                assertContains(helpers, "fun ${name}Props.$property(")
            assertContains(helpers, "block: (state: ${name}State) -> web.cssom.ClassName?,")
            assertContains(helpers, "block: (state: ${name}State) -> react.CSSProperties?,")
            assertContains(
                helpers,
                "block: (props: react.dom.html.HTMLAttributes<web.html.HTMLElement>, state: ${name}State) -> react.ReactElement<*>,",
            )
        }
    }

    @Test
    fun rejectsDriftInThePickOrSelectedHookReturnFields() = withCollapsible { directory ->
        drift(
            directory, ROOT,
            "./useCollapsibleRoot.js" to "./other.js",
            "Pick<UseCollapsibleRootReturnValue" to "Pick<UseCollapsibleRootParameters",
            "'open' | " to "",
            "'disabled'" to "'mounted'",
            "'transitionStatus'>" to "'transitionStatus' | 'mounted'>",
            "> {}" to "> { extra: boolean; }",
        )
        drift(
            directory, HOOK,
            "useTransitionStatus.js" to "other.js",
            "open: boolean;" to "open?: boolean;",
            // The same member on UseCollapsibleRootParameters must not satisfy the return-value check.
            "disabled: boolean;\n  mounted" to "mounted",
            "disabled: boolean;\n  mounted" to "disabled: string;\n  mounted",
            "disabled: boolean;\n  mounted" to "nested: { extra: boolean; disabled: boolean; };\n  mounted",
            "transitionStatus: TransitionStatus;" to "transitionStatus: TransitionStatus | null;",
        )
    }

    @Test
    fun rejectsChangedParentsAndAdditionalOrIncompatibleChildMembers() = withCollapsible { directory ->
        for (path in listOf(TRIGGER, PANEL)) {
            drift(
                directory, path,
                "../root/CollapsibleRoot.js" to "../root/other.js",
                "extends CollapsibleRootState" to "extends UseCollapsibleRootReturnValue",
                "extends CollapsibleRootState {" to "extends CollapsibleRootState { extra: boolean;",
            )
        }
        drift(
            directory, PANEL,
            "useTransitionStatus.js" to "other.js",
            "transitionStatus: TransitionStatus;" to "",
            "transitionStatus: TransitionStatus;" to "transitionStatus?: TransitionStatus;",
            "transitionStatus: TransitionStatus;" to "transitionStatus: string;",
        )
    }

    @Test
    fun rejectsMissingOrReboundExports() = withCollapsible { directory ->
        drift(directory, INDEX, "export * as Collapsible " to "export * as Other ")
        for (part in listOf("Root", "Trigger", "Panel")) {
            drift(directory, INDEX, "export type * from \"./${part.lowercase()}/Collapsible$part.js\";" to "")
            drift(directory, PARTS, "Collapsible$part as $part" to "Collapsible$part as Other")
        }
    }

    @Test
    fun keepsTheInternalHookIndependentOfThePublicState() = withCollapsible { directory ->
        val file = directory.resolve(HOOK)
        val source = file.readText()
        assertEquals(source, adaptBaseUiCollapsiblePart(source, "useCollapsibleRoot"))
        assertContains(convert(directory, HOOK), "var handleTrigger: (event: react.dom.events.UIEvent<*, *>)->Unit")
        val expected = convert(directory, ROOT)
        file.writeText(source.replace("mounted: boolean;", "mounted: boolean | undefined;"))
        validateBaseUiCollapsible(directory)
        assertEquals(expected, convert(directory, ROOT))
    }

    @Test
    fun acceptsTheInstalledPinnedContractsWhenDependenciesArePresent() {
        val directory = listOf(File("build/js/node_modules/@base-ui/react"), File("../build/js/node_modules/@base-ui/react"))
            .firstOrNull(File::isDirectory) ?: return
        validateBaseUiCollapsible(directory)
        assertContains(convert(directory, ROOT), "val transitionStatus: TransitionStatus?")
        assertFalse("transitionStatus" in convert(directory, PANEL))
    }

    private fun convert(directory: File, path: String): String {
        val file = directory.resolve(path)
        val name = file.name.removeSuffix(".d.ts")
        val aliases = buildBaseUiAliases(listOf(ROOT, TRIGGER, PANEL).map(directory::resolve))
        val knownTypes = mapOf("TransitionStatus" to "TransitionStatus?")
        return convertDefinitions(
            definitionFile = file,
            typesOnly = true,
            keepEmptyBodyParents = true,
            collapseMemberValueObjects = true,
            nullableUndefined = true,
            knownTypes = knownTypes,
            jsPlainObject = { it in setOf("CollapsibleRootState", "CollapsibleTriggerState", "CollapsiblePanelState") },
            preprocess = { adaptBaseUiContent(adaptBaseUiCollapsiblePart(it, name), aliases, knownTypes) },
        ).main
    }

    private fun drift(directory: File, path: String, vararg changes: Pair<String, String>) {
        val file = directory.resolve(path)
        val original = file.readText()
        for ((before, after) in changes) {
            require(before in original) { "Missing fixture text: $before" }
            file.writeText(original.replaceFirst(before, after))
            assertFailsWith<IllegalArgumentException>("$path: $before -> $after") {
                validateBaseUiCollapsible(directory)
            }
        }
        file.writeText(original)
    }

    private fun withCollapsible(test: (File) -> Unit) {
        val directory = createTempDirectory("base-ui-collapsible-").toFile()
        try {
            for ((path, source) in fixtures) {
                directory.resolve(path).apply {
                    parentFile.mkdirs()
                    writeText(source.trimIndent())
                }
            }
            validateBaseUiCollapsible(directory)
            test(directory)
        } finally {
            directory.deleteRecursively()
        }
    }

    private companion object {
        const val INDEX = "collapsible/index.d.ts"
        const val PARTS = "collapsible/index.parts.d.ts"
        const val ROOT = "collapsible/root/CollapsibleRoot.d.ts"
        const val HOOK = "collapsible/root/useCollapsibleRoot.d.ts"
        const val TRIGGER = "collapsible/trigger/CollapsibleTrigger.d.ts"
        const val PANEL = "collapsible/panel/CollapsiblePanel.d.ts"

        // @base-ui/react 1.9.0 with unrelated exports and hook fields removed.
        val fixtures = mapOf(
            INDEX to """
                export * as Collapsible from "./index.parts.js";
                export type * from "./root/CollapsibleRoot.js";
                export type * from "./trigger/CollapsibleTrigger.js";
                export type * from "./panel/CollapsiblePanel.js";
            """,
            PARTS to """
                export { CollapsibleRoot as Root } from "./root/CollapsibleRoot.js";
                export { CollapsibleTrigger as Trigger } from "./trigger/CollapsibleTrigger.js";
                export { CollapsiblePanel as Panel } from "./panel/CollapsiblePanel.js";
            """,
            ROOT to """
                import type { UseCollapsibleRootReturnValue } from "./useCollapsibleRoot.js";
                export interface CollapsibleRootState extends Pick<UseCollapsibleRootReturnValue, 'open' | 'disabled' | 'transitionStatus'> {}
                export interface CollapsibleRootProps extends BaseUIComponentProps<'div', CollapsibleRootState> {
                  open?: boolean | undefined;
                  defaultOpen?: boolean | undefined;
                  onOpenChange?: ((open: boolean, eventDetails: CollapsibleRootChangeEventDetails) => void) | undefined;
                  disabled?: boolean | undefined;
                }
                export type CollapsibleRootChangeEventDetails = BaseUIChangeEventDetails<CollapsibleRootChangeEventReason>;
            """,
            HOOK to """
                import type { TransitionStatus } from "../../internals/useTransitionStatus.js";
                export interface UseCollapsibleRootParameters {
                  open?: boolean | undefined;
                  disabled: boolean;
                }
                export interface UseCollapsibleRootReturnValue {
                  disabled: boolean;
                  mounted: boolean;
                  open: boolean;
                  handleTrigger: (event: React.MouseEvent | React.KeyboardEvent) => void;
                  setOpen: (open: boolean) => void;
                  transitionStatus: TransitionStatus;
                }
            """,
            TRIGGER to """
                import type { CollapsibleRootState } from "../root/CollapsibleRoot.js";
                export interface CollapsibleTriggerState extends CollapsibleRootState {}
                export interface CollapsibleTriggerProps extends NativeButtonProps, BaseUIComponentProps<'button', CollapsibleTriggerState> {}
            """,
            PANEL to """
                import type { CollapsibleRootState } from "../root/CollapsibleRoot.js";
                import type { TransitionStatus } from "../../internals/useTransitionStatus.js";
                export interface CollapsiblePanelState extends CollapsibleRootState {
                  /** The transition status of the component. */
                  transitionStatus: TransitionStatus;
                }
                export interface CollapsiblePanelProps extends BaseUIComponentProps<'div', CollapsiblePanelState> {
                  hiddenUntilFound?: boolean | undefined;
                  keepMounted?: boolean | undefined;
                }
            """,
        )
    }
}
