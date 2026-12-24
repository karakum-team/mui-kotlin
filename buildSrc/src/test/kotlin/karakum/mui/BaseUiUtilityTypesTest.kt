package karakum.mui

import kotlin.io.path.createTempDirectory
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals
import kotlin.test.assertFalse

class BaseUiUtilityTypesTest {
    @Test
    fun bindsTypeArgumentsWithoutReplacingQualifiedNames() {
        val source = """
            export interface Bag<Value> {
              selected: Widget.Value;
              own: Value;
              callback: (values: ReadonlyArray<Value>) => void;
            }
        """.trimIndent()
        val resolver = BaseUiUtilityTypes(listOf(source), emptyMap())
        val result = resolver.project("export interface View extends Partial<Bag<string>> {}")
        assertContains(result, "selected?: Widget.Value;")
        assertContains(result, "own?: string;")
        assertContains(result, "callback?: (values: ReadonlyArray<string>) => void;")
        val nested = "export interface Factory<Value> { create: new <Value>() => Box<Value>; }"
        val use = "export interface Result extends Partial<Factory<string>> {}"
        assertEquals(use, BaseUiUtilityTypes(listOf(nested), emptyMap()).project(use))
    }

    @Test
    fun preservesTheIdExclusionOnIntrinsicDivProps() {
        val declaration = "export interface LabelProps extends Omit<BaseUIComponentProps<'div', LabelState>, 'id'> {}\n"
        val adapted = adaptBaseUiContent(declaration, emptyMap(), emptyMap())
        assertContains(adapted, "interface LabelProps extends BaseUiDivWithoutIdProps")
    }

    @Test
    fun projectsNestedUtilitiesAcrossFilesAndKeepsAnExplicitRedeclaration() {
        val options = """
            export interface Defaults {
              /** This documentation belongs to the parent. */
              label: string;
              enabled: boolean;
              skipped: number;
            }
            export interface Options<Value> extends Defaults {
              value: Value;
              /** Documentation for the retained callback. */
              callback: (value: Value) => void;
              readonly version: string;
            }
            export type Visible<Item> = Pick<Options<Item>, "label" | 'enabled' | 'value' | 'callback'>;
        """.trimIndent()
        val source = """
            export interface ViewProps extends react.Props, Partial<Omit<Visible<string>, 'label'>> {
              /** Own label. */
              label: string;
            }
        """.trimIndent()
        val projected = BaseUiUtilityTypes(listOf(options), emptyMap()).project(source)

        assertEquals(
            """
                export interface ViewProps extends react.Props {
                  enabled?: boolean;
                  value?: string;
                  /** Documentation for the retained callback. */
                  callback?: (value: string) => void;
                  /** Own label. */
                  label: string;
                }
            """.trimIndent(),
            projected,
        )
        val kotlin = convert(source, listOf(options))
        assertContains(kotlin, "var enabled: Boolean?")
        assertContains(kotlin, "var value: String?")
        assertContains(kotlin, "var callback: ((value: String)->Unit)?")
        assertContains(kotlin, "var label: String")
        assertFalse("var skipped:" in kotlin)
    }

    @Test
    fun projectsAUtilityAliasWithInlineMembersAndQuotedKeys() {
        val source = """
            export type Options = Omit<Partial<{
              "item-id": string;
              hidden: boolean;
              untouched?: boolean;
              select: ((query: string) => string | null) | undefined;
            }>, 'hidden'> & { readonlyMarker: number; };
        """.trimIndent()
        val kotlin = convert(source, jsPlainObject = true)
        assertContains(kotlin, "@JsPlainObject")
        assertContains(kotlin, "external interface Options")
        assertContains(kotlin, "@JsName(\"item-id\")")
        assertContains(kotlin, "val itemId: String?")
        assertContains(kotlin, "val untouched: Boolean?")
        assertContains(kotlin, "val select: ((query: String)->String?)?")
        assertContains(kotlin, "val readonlyMarker: Number")
        assertFalse("val hidden:" in kotlin)
    }

    @Test
    fun resolvesQualifiedAliasesAndKeepsOwnMembersFromAnOmittedParent() {
        val options = """
            export interface Parent<Label = string> {
              label: Label;
              enabled: boolean;
              hint: string;
            }
        """.trimIndent()
        val source = """
            export interface ViewProps extends Omit<Partial<Widget.Props>, 'enabled'> {
              /** Own hint. */
              hint: boolean;
            }
        """.trimIndent()
        val projected = BaseUiUtilityTypes(listOf(options), mapOf("Widget.Props" to "Parent")).project(source)
        assertEquals(
            """
                export interface ViewProps {
                  label?: string;
                  /** Own hint. */
                  hint: boolean;
                }
            """.trimIndent(),
            projected,
        )
    }

    @Test
    fun retainsOpaqueAndAmbiguousShapesWithoutMakingAPartialProjection() {
        val known = """
            export interface Known { value: string; }
            export interface Cycle extends Cycle {}
            export interface ReadOnly { readonly enabled: boolean; }
            export interface Ambiguous { first: boolean; }
            export interface Ambiguous { second: boolean; }
        """.trimIndent()
        val source = """
            export interface MissingKey extends Pick<Known, 'missing'> {}
            export interface Mapped extends Omit<Known, keyof Source> {}
            export interface Dom extends Omit<BaseUIComponentProps<'div', State>, 'id'>, Partial<Known> {}
            export interface Cyclic extends Partial<Cycle> {}
            export interface Conflicting extends Pick<Ambiguous, 'first'> {}
            export type ReadOnlyView = Partial<ReadOnly>;
        """.trimIndent()

        assertEquals(source, BaseUiUtilityTypes(listOf(known), emptyMap()).project(source))
    }

    @Test
    fun preservesTheValidatedPositionerInheritance() {
        val source = """
            export interface Shared {
              side?: string;
              gap?: number;
            }
            export interface TooltipPositionerProps extends Omit<Shared, 'side'> {
              side?: string;
            }
        """.trimIndent()

        assertEquals(source, BaseUiUtilityTypes(emptyList(), emptyMap()).project(source))
    }

    @Test
    fun leavesTheSharedMuiConverterUnchanged() {
        val source = """
            export interface OtherProps extends Omit<ParentProps, 'privateValue'> {
              value?: string;
            }
        """.trimIndent()
        val kotlin = convert(source, baseUi = false)
        assertContains(kotlin, "ParentProps")
        assertContains(kotlin, "var value: String?")
    }

    private fun convert(
        source: String,
        references: List<String> = emptyList(),
        baseUi: Boolean = true,
        jsPlainObject: Boolean = false,
    ): String {
        val directory = createTempDirectory("base-ui-utility-types-test-").toFile()
        try {
            val file = directory.resolve("View.d.ts").apply { writeText(source) }
            val utilityTypes = BaseUiUtilityTypes(references, emptyMap())
            return convertDefinitions(
                definitionFile = file,
                typesOnly = true,
                keepEmptyBodyParents = baseUi,
                nullableUndefined = baseUi,
                jsPlainObject = { jsPlainObject },
                preprocess = if (baseUi) ({
                    adaptBaseUiContent(utilityTypes.project(it), emptyMap(), emptyMap())
                }) else null,
            ).main
        } finally {
            directory.deleteRecursively()
        }
    }
}
