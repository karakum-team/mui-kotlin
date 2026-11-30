package karakum.mui

import kotlin.io.path.createTempDirectory
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse

class BaseUiAlertDialogTest {
    @Test
    fun keepsTheRootOmitRemainderWithoutRestoringDismissalPolicy() {
        val directory = createTempDirectory("base-ui-alert-dialog-root-").toFile()
        try {
            val dialog = directory.resolve("DialogRoot.d.ts").apply { writeText(dialogRoot) }
            val alert = directory.resolve("AlertDialogRoot.d.ts").apply { writeText(alertRoot) }
            val aliases = buildBaseUiAliases(listOf(dialog, alert))
            val adapted = adaptBaseUiAlertDialogRoot(alertRoot, dialogRoot)
            for (name in listOf("open", "defaultOpen", "onOpenChangeComplete", "children", "triggerId", "defaultTriggerId", "futureProp")) {
                assertContains(adapted, "$name?:")
            }
            assertContains(adapted, "/** Kept with the inherited property. */")
            assertContains(adapted, "PayloadChildRenderFunction<Payload>")
            assertFalse("modal?:" in adapted)
            assertFalse("disablePointerDismissal?:" in adapted)
            assertFalse("extends Omit<" in adapted)
            assertEquals(1, Regex("""  onOpenChange\?:""").findAll(adapted).count())
            assertFalse(Regex("""\bDialogRoot\.ChangeEventDetails\) =>""").containsMatchIn(adapted))

            val body = convertDefinitions(
                definitionFile = alert,
                typesOnly = true,
                keepEmptyBodyParents = true,
                knownTypes = mapOf("React.RefObject<AlertDialogRootActions | null>" to "react.RefObject<AlertDialogRootActions>"),
                jsPlainObject = { it == "AlertDialogRootState" },
                preprocess = { adaptBaseUiContent(adaptBaseUiAlertDialogRoot(it, dialogRoot), aliases, emptyMap()) },
            ).main
            assertContains(body.replace(Regex("""\s+"""), " "), "external interface AlertDialogRootProps: react.PropsWithChildren")
            assertContains(body, "var open: Boolean?")
            assertContains(body, "var defaultOpen: Boolean?")
            assertContains(body, "var onOpenChangeComplete: ((open: Boolean)->Unit)?")
            assertContains(body, "var onOpenChange: ((open: Boolean, eventDetails: AlertDialogRootChangeEventDetails)->Unit)?")
            assertContains(body, "var actionsRef: react.RefObject<AlertDialogRootActions>?")
            assertContains(body, "var handle: Any? /* AlertDialogHandle<Payload> */")
            assertContains(body, "var children: react.ReactNode? /* React.ReactNode | PayloadChildRenderFunction<Payload> */")
            assertContains(body, "var triggerId: String?")
            assertContains(body, "var defaultTriggerId: String?")
            assertContains(body, "var futureProp: String?")
            assertContains(body, "@JsPlainObject\nexternal interface AlertDialogRootState")
            assertContains(body, "external interface AlertDialogRootChangeEventDetails: BaseUIChangeEventDetails")
            assertContains(body, "var preventUnmountOnClose: ()->Unit")
            assertFalse(Regex("""\bDialogRootProps\b""").containsMatchIn(body))
            assertFalse("var modal" in body)
            assertFalse("disablePointerDismissal" in body)
        } finally {
            directory.deleteRecursively()
        }
    }

    @Test
    fun refusesToLoseOrMisidentifyRootMembers() {
        assertFailsWith<IllegalArgumentException> {
            adaptBaseUiAlertDialogRoot(alertRoot, dialogRoot.replace("  modal?: boolean | 'trap-focus' | undefined;\n", ""))
        }
        assertFailsWith<IllegalArgumentException> {
            adaptBaseUiAlertDialogRoot(alertRoot, dialogRoot.replace("  futureProp?: string | undefined;", "  futureProp?: {\n    nested: string;\n  };"))
        }
        assertFailsWith<IllegalArgumentException> {
            adaptBaseUiAlertDialogRoot(alertRoot, dialogRoot.replace("  futureProp?: string | undefined;", "  open?: string | undefined;"))
        }
        assertFailsWith<IllegalArgumentException> {
            adaptBaseUiAlertDialogRoot(alertRoot.replace("'modal'", "'futureProp'"), dialogRoot)
        }
        assertFailsWith<IllegalArgumentException> {
            adaptBaseUiAlertDialogRoot(alertRoot.replace("AlertDialogRootProps", "OtherAlertDialogRootProps"), dialogRoot)
        }
        assertFailsWith<IllegalArgumentException> {
            adaptBaseUiAlertDialogRoot(alertRoot, dialogRoot.replace("DialogRootProps<Payload", "OtherDialogRootProps<Payload"))
        }
    }

    @Test
    fun refusesToSkipAnUnsupportedMemberBetweenTwoDocumentationComments() {
        val source = dialogRoot.replace(
            "  onOpenChangeComplete?: ((open: boolean) => void) | undefined;",
            """
              onOpenChangeComplete?: (
                open: boolean
              ) => void;
              /** The following property must not swallow the preceding member. */
            """.trimIndent().prependIndent("  ").trimEnd(),
        )
        val failure = assertFailsWith<IllegalArgumentException> { adaptBaseUiAlertDialogRoot(alertRoot, source) }
        assertEquals("Unsupported DialogRootProps member", failure.message)
    }

    @Test
    fun inheritsTriggerPropsReadonlyStateAndTheExistingDialogHelpers() {
        val directory = createTempDirectory("base-ui-alert-dialog-trigger-").toFile()
        try {
            val definition = directory.resolve("AlertDialogTrigger.d.ts").apply {
                writeText(
                    """
                    export interface AlertDialogTriggerProps<Payload = unknown> extends Omit<DialogTriggerProps<Payload>, 'handle'> {
                      handle?: AlertDialogHandle<Payload> | undefined;
                    }
                    export interface AlertDialogTriggerState extends DialogTriggerState {}
                    export interface UnrelatedProps<Payload = unknown> extends Omit<DialogTriggerProps<Payload>, 'handle'> {}
                    """.trimIndent()
                )
            }
            val adapted = adaptBaseUiAlertDialogTrigger(definition.readText())
            assertContains(adapted, "UnrelatedProps<Payload = unknown> extends Omit<DialogTriggerProps<Payload>, 'handle'>")
            val body = convertDefinitions(
                definitionFile = definition,
                typesOnly = true,
                keepEmptyBodyParents = true,
                jsPlainObject = { it == "AlertDialogTriggerState" },
                preprocess = { adaptBaseUiContent(adaptBaseUiAlertDialogTrigger(it), emptyMap(), emptyMap()) },
            ).main
            assertContains(body.replace(Regex("""\s+"""), " "), "external interface AlertDialogTriggerProps: DialogTriggerProps")
            assertContains(body, "var handle: Any? /* AlertDialogHandle<Payload> */")
            assertContains(body, "@JsPlainObject\nexternal interface AlertDialogTriggerState : DialogTriggerState")
            // Alert's state has no additional fields. The inherited Dialog helpers retain all state
            // members and avoid introducing a second callback overload for the same property.
            val helpers = baseUiStateHelpers("DialogTrigger", """
                external interface DialogTriggerProps: NativeButtonProps,
                BaseUiButtonProps {
                }
                external interface DialogTriggerState {
                val disabled: Boolean
                val open: Boolean
                }
            """.trimIndent())
            for (property in listOf("className", "style", "render")) {
                assertContains(helpers, "fun DialogTriggerProps.$property(")
            }
            assertContains(helpers, "state: DialogTriggerState")
            assertEquals("", baseUiStateHelpers("AlertDialogTrigger", body))
            assertFailsWith<IllegalArgumentException> {
                adaptBaseUiAlertDialogTrigger(definition.readText().replace("AlertDialogTriggerProps", "OtherAlertDialogTriggerProps"))
            }
        } finally {
            directory.deleteRecursively()
        }
    }

    @Test
    fun derivesPublicSharedPartAndActionsAliasesWithoutDuplicatingTypes() {
        val directory = createTempDirectory("base-ui-alert-dialog-aliases-").toFile()
        try {
            val moduleDirectory = directory.resolve("alert-dialog").apply { mkdirs() }
            val root = moduleDirectory.resolve("root/AlertDialogRoot.d.ts").apply {
                parentFile.mkdirs()
                writeText(alertRoot)
            }
            val sharedNames = listOf("Backdrop", "Close", "Description", "Popup", "Portal", "Title", "Viewport")
            val shared = sharedNames.map { name ->
                BaseUiPart(name, "Dialog$name", directory.resolve("dialog/$name.d.ts"))
            }
            moduleDirectory.resolve("index.d.ts").writeText(shared.joinToString("\n") { part ->
                "export type { ${part.declaredName}Props as AlertDialog${part.alias}Props, " +
                    "${part.declaredName}State as AlertDialog${part.alias}State } from \"../dialog/${part.alias}.js\";"
            })
            val module = BaseUiModule("alert-dialog", "AlertDialog", listOf(BaseUiPart("Root", "AlertDialogRoot", root)) + shared)
            val declared = shared.flatMap { listOf("${it.declaredName}Props", "${it.declaredName}State") }.toSet() + "DialogRootActions"
            val aliases = baseUiAlertDialogTypeAliases(module, declared, mapOf("DialogRoot.Actions" to "DialogRootActions"))
            assertEquals(15, aliases.lines().count { it.startsWith("typealias ") })
            for (name in sharedNames) {
                for (suffix in listOf("Props", "State")) {
                    assertContains(aliases, "typealias AlertDialog$name$suffix = Dialog$name$suffix")
                }
            }
            assertContains(aliases, "typealias AlertDialogRootActions = DialogRootActions")
            assertFailsWith<IllegalArgumentException> {
                baseUiAlertDialogTypeAliases(module, declared - "DialogPopupProps", mapOf("DialogRoot.Actions" to "DialogRootActions"))
            }
            assertFailsWith<IllegalArgumentException> {
                baseUiAlertDialogTypeAliases(module, declared + "AlertDialogPopupProps", mapOf("DialogRoot.Actions" to "DialogRootActions"))
            }
        } finally {
            directory.deleteRecursively()
        }
    }

    // Relevant 1.9.0 shapes; futureProp checks that new retained parent fields are not silently lost.
    private val dialogRoot = """
        export interface DialogRootProps<Payload = unknown> {
          open?: boolean | undefined;
          defaultOpen?: boolean | undefined;
          modal?: boolean | 'trap-focus' | undefined;
          onOpenChange?: ((open: boolean, eventDetails: DialogRoot.ChangeEventDetails) => void) | undefined;
          /** Kept with the inherited property. */
          onOpenChangeComplete?: ((open: boolean) => void) | undefined;
          disablePointerDismissal?: boolean | undefined;
          actionsRef?: React.RefObject<DialogRoot.Actions | null> | undefined;
          handle?: DialogHandle<Payload> | undefined;
          children?: React.ReactNode | PayloadChildRenderFunction<Payload>;
          triggerId?: string | null | undefined;
          defaultTriggerId?: string | null | undefined;
          futureProp?: string | undefined;
        }
        export declare namespace DialogRoot {
          type Actions = DialogRootActions;
          type ChangeEventDetails = DialogRootChangeEventDetails;
        }
    """.trimIndent()

    private val alertRoot = """
        export interface AlertDialogRootState {}
        export interface AlertDialogRootProps<Payload = unknown> extends Omit<DialogRoot.Props<Payload>, 'modal' | 'disablePointerDismissal' | 'onOpenChange' | 'actionsRef' | 'handle'> {
          onOpenChange?: ((open: boolean, eventDetails: AlertDialogRoot.ChangeEventDetails) => void) | undefined;
          actionsRef?: React.RefObject<AlertDialogRoot.Actions | null> | undefined;
          handle?: AlertDialogHandle<Payload> | undefined;
        }
        export type AlertDialogRootActions = DialogRoot.Actions;
        export type AlertDialogRootChangeEventDetails = BaseUIChangeEventDetails<AlertDialogRoot.ChangeEventReason> & {
          preventUnmountOnClose: () => void;
        };
        export declare namespace AlertDialogRoot {
          type Actions = AlertDialogRootActions;
          type ChangeEventDetails = AlertDialogRootChangeEventDetails;
        }
    """.trimIndent()
}
