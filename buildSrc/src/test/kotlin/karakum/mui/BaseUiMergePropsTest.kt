package karakum.mui

import java.io.File
import kotlin.io.path.createTempDirectory
import kotlin.test.*

class BaseUiMergePropsTest {
    @Test
    fun preservesObjectsGettersAndSyntheticEventsWithoutWrappingThem() = withDefinitions { directory ->
        val types = baseUiMergePropsDeclarations(directory)
        assertContains(types, "sealed /* union */\nexternal interface MergePropsInput<P : react.Props>")
        assertContains(types, "inline fun <P : react.Props> MergePropsInput(value: P): MergePropsInput<P> =\n    unsafeCast(value)")
        assertContains(
            types,
            "inline fun <P : react.Props> MergePropsInput(noinline getter: (otherProps: P) -> P): MergePropsInput<P> =\n    unsafeCast(getter)",
        )
        assertContains(types, "external interface BaseUIEvent<out E : react.dom.events.SyntheticEvent<*, *>>")
        assertContains(types, "fun preventBaseUIHandler()")
        assertContains(types, "val baseUIHandlerPrevented: Boolean?")
        assertContains(types, "inline fun <E : react.dom.events.SyntheticEvent<*, *>> BaseUIEvent<E>.asSyntheticEvent(): E =\n    unsafeCast(this)")
        assertFalse("@JsPlainObject" in types)
        assertTrue(runtimeDeclarations(types).isEmpty())
    }

    @Test
    fun keepsTwoRequiredPositionsAndOneArrayArgument() {
        val fixed = baseUiMergePropsFunction("mergeProps")
        val objects = baseUiMergePropsOverloads()
        assertContains(fixed, "external fun <P : react.Props> mergeProps(")
        assertContains(objects, "fun <P : react.Props> mergeProps(")
        for (name in 'a'..'e') {
            val required = name < 'c'
            assertContains(fixed, "$name: MergePropsInput<P>?" + if (required) "," else " = definedExternally,")
            assertContains(objects, "$name: P?" + if (required) "," else " = undefined,")
        }
        assertContains(objects, "mergeProps(unsafeCast<MergePropsInput<P>>(a), unsafeCast(b), unsafeCast(c), unsafeCast(d), unsafeCast(e))")
        assertContains(
            baseUiMergePropsFunction("mergePropsN"),
            "external fun <P : react.Props> mergePropsN(props: js.array.ReadonlyArray<MergePropsInput<P>?>): P",
        )
        assertContains(objects, "fun <P : react.Props> mergePropsN(props: js.array.ReadonlyArray<P?>): P")
        assertContains(objects, "mergePropsN(unsafeCast<js.array.ReadonlyArray<MergePropsInput<P>?>>(props))")
    }

    @Test
    fun forwardsEachTrailingGetterAfterANonNullObjectAndTheOptionalInputsInOrder() {
        val helpers = baseUiMergePropsOverloads().replace(Regex("\\s+"), " ")
        assertEquals(4, Regex("getter:").findAll(helpers).count())
        for (names in listOf("", "b", "bc", "bcd")) {
            val parameters = names.map { "$it: P?, " }.joinToString("")
            val arguments = names.map { "unsafeCast($it), " }.joinToString("")
            assertContains(
                helpers,
                "fun <P : react.Props> mergeProps( a: P, ${parameters}getter: (P) -> P, ): P = " +
                        "mergeProps(MergePropsInput(a), ${arguments}MergePropsInput(getter))",
            )
        }
    }

    @Test
    fun usesConcreteClassNamesAndPreservesTheEventSubtype() {
        val classes = baseUiMergePropsFunction("mergeClassNames")
        assertContains(classes, "ourClassName: web.cssom.ClassName?,")
        assertContains(classes, "theirClassName: web.cssom.ClassName?,")
        assertContains(classes, "): web.cssom.ClassName?")
        assertContains(
            baseUiMergePropsFunction("makeEventPreventable"),
            "external fun <E : react.dom.events.SyntheticEvent<*, *>> makeEventPreventable(event: E): BaseUIEvent<E>",
        )
        assertFailsWith<IllegalArgumentException> { baseUiMergePropsFunction("extra") }
    }

    @Test
    fun rejectsMissingDuplicateAndChangedOverloadsAsASet() = withDefinitions { directory ->
        val file = directory.resolve(MERGE_PROPS)
        val source = file.readText()
        val overloads = source.lines().filter { "function mergeProps<" in it }
        assertEquals(4, overloads.size)
        for (overload in overloads) {
            for (replacement in listOf("", "$overload\n$overload", overload.replace("b: InputProps<T>", "b: PropsOf<T>"))) {
                file.writeText(source.replace(overload, replacement))
                assertFailsWith<IllegalArgumentException>(overload) { baseUiMergePropsDeclarations(directory) }
            }
        }
        file.writeText(source.replace("a:", "/** Documentation only. */\n a :"))
        assertNotNull(baseUiMergePropsDeclarations(directory))
    }

    @Test
    fun rejectsChangesToAliasesOtherFunctionsAndTheUnderlyingEventTypes() = withDefinitions { directory ->
        fun reject(path: String, vararg changes: Pair<String, String>) {
            val file = directory.resolve(path)
            val source = file.readText()
            for ((before, after) in changes) {
                require(before in source)
                file.writeText(source.replace(before, after))
                assertFailsWith<IllegalArgumentException>("$path: $before") { baseUiMergePropsDeclarations(directory) }
            }
            file.writeText(source)
        }
        reject(
            MERGE_PROPS,
            "../internals/types.js" to "../other/types.js",
            "ElementType = React.ElementType" to "ElementType = string",
            "React.ComponentPropsWithRef" to "React.ComponentPropsWithoutRef",
            "otherProps: PropsOf<T>" to "otherProps: Partial<PropsOf<T>>",
            "=> PropsOf<T>) | undefined" to "=> PropsOf<T>)",
            "props: InputProps<T>[]" to "props: PropsOf<T>[]",
            "(event: BaseUIEvent<T>): BaseUIEvent<T>" to "(event: T): T",
            "theirClassName: string | undefined" to "theirClassName: string",
            "): string | undefined" to "): string",
        )
        reject(
            INTERNAL_TYPES,
            "../types/index.js" to "../types/other.js",
            "HTMLProps, BaseUIEvent, ComponentRenderFn" to "HTMLProps, ComponentRenderFn",
            "React.SyntheticEvent<Element, Event>" to "React.MouseEvent<Element>",
            "ReturnType<T>" to "void",
            "WithPreventBaseUIHandler<T[K]>" to "T[K]",
        )
        reject(
            PUBLIC_TYPES,
            "React.SyntheticEvent<Element, Event>" to "React.SyntheticEvent<Element>",
            "E & {" to "{",
            "preventBaseUIHandler: () => void" to "preventBaseUIHandler?: () => void",
            "readonly baseUIHandlerPrevented?" to "readonlybaseUIHandlerPrevented?",
            "boolean | undefined" to "boolean",
        )
    }

    private fun withDefinitions(block: (File) -> Unit) {
        val directory = createTempDirectory("base-ui-merge-props-test-").toFile()
        fun source(path: String, content: String) {
            val file = directory.resolve(path)
            file.parentFile.mkdirs()
            file.writeText("import type * as React from 'react';\n" + content.trimIndent())
        }
        try {
            val overloads = (5 downTo 2).joinToString("\n") { arity ->
                val parameters = ('a'..'e').take(arity).joinToString { "$it: InputProps<T>" }
                "export declare function mergeProps<T extends ElementType>($parameters): PropsOf<T>;"
            }
            source(
                MERGE_PROPS, """
                import type { BaseUIEvent, WithBaseUIEvent } from "../internals/types.js";
                type ElementType = React.ElementType;
                type PropsOf<T extends React.ElementType> = WithBaseUIEvent<React.ComponentPropsWithRef<T>>;
                type InputProps<T extends React.ElementType> = PropsOf<T> | ((otherProps: PropsOf<T>) => PropsOf<T>) | undefined;
                $overloads
                export declare function mergePropsN<T extends ElementType>(props: InputProps<T>[]): PropsOf<T>;
                export declare function makeEventPreventable<T extends React.SyntheticEvent>(event: BaseUIEvent<T>): BaseUIEvent<T>;
                export declare function mergeClassNames(ourClassName: string | undefined, theirClassName: string | undefined): string | undefined;
                export {};
            """
            )
            source(
                INTERNAL_TYPES, """
                import type { BaseUIEvent, ComponentRenderFn, HTMLProps } from "../types/index.js";
                export type { HTMLProps, BaseUIEvent, ComponentRenderFn };
                type WithPreventBaseUIHandler<T> = T extends ((event: infer E) => any)
                  ? E extends React.SyntheticEvent<Element, Event> ? (event: BaseUIEvent<E>) => ReturnType<T> : T
                  : T extends undefined ? undefined : T;
                export type WithBaseUIEvent<T> = { [K in keyof T]: WithPreventBaseUIHandler<T[K]> };
            """
            )
            source(
                PUBLIC_TYPES, """
                export type BaseUIEvent<E extends React.SyntheticEvent<Element, Event>> = E & {
                    preventBaseUIHandler: () => void;
                    readonly baseUIHandlerPrevented?: boolean | undefined;
                };
            """
            )
            block(directory)
        } finally {
            directory.deleteRecursively()
        }
    }

    private companion object {
        const val MERGE_PROPS = "merge-props/mergeProps.d.ts"
        const val INTERNAL_TYPES = "internals/types.d.ts"
        const val PUBLIC_TYPES = "types/index.d.ts"
    }
}
