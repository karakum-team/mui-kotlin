package karakum.mui

import java.io.File

/** The four fixed arities share one JavaScript function. Validate the whole set before emitting it. */
internal fun baseUiMergePropsDeclarations(typesDir: File): String {
    val source = typesDir.resolve("merge-props/mergeProps.d.ts").readText()
    require(mergePropsTokens(source) == mergePropsTokens(BASE_UI_MERGE_PROPS_CONTRACT)) {
        "Unsupported Base UI mergeProps contract: merge-props/mergeProps.d.ts"
    }
    typesDir.resolve("internals/types.d.ts").requireMergePropsDeclarations(
        "import type * as React from 'react';",
        """import type { BaseUIEvent, ComponentRenderFn, HTMLProps } from "../types/index.js";""",
        "export type { HTMLProps, BaseUIEvent, ComponentRenderFn };",
        """
        type WithPreventBaseUIHandler<T> = T extends ((event: infer E) => any)
          ? E extends React.SyntheticEvent<Element, Event> ? (event: BaseUIEvent<E>) => ReturnType<T> : T
          : T extends undefined ? undefined : T;
        """,
        "export type WithBaseUIEvent<T> = { [K in keyof T]: WithPreventBaseUIHandler<T[K]> };",
    )
    typesDir.resolve("types/index.d.ts").requireMergePropsDeclarations(
        "import type * as React from 'react';",
        """
        export type BaseUIEvent<E extends React.SyntheticEvent<Element, Event>> = E & {
          preventBaseUIHandler: () => void;
          readonly baseUIHandlerPrevented?: boolean | undefined;
        };
        """,
    )
    return BASE_UI_MERGE_PROPS_DECLARATIONS
}

// Ignore comments and formatting, but keep token boundaries such as "readonly baseUIHandlerPrevented".
private fun mergePropsTokens(source: String): List<String> =
    Regex("""/\*.*?\*/|//[^\r\n]*|'[^']*'|"[^"]*"|[\w$]+|\S""", RegexOption.DOT_MATCHES_ALL)
        .findAll(source).map { it.value }
        .filterNot { it.startsWith("/*") || it.startsWith("//") }
        .toList()

private fun File.requireMergePropsDeclarations(vararg declarations: String) {
    val tokens = mergePropsTokens(readText())
    for (declaration in declarations) {
        val expected = mergePropsTokens(declaration)
        require(tokens.asSequence().windowed(expected.size).count { it == expected } == 1) {
            "Unsupported Base UI mergeProps dependency in $name: ${declaration.trim()}"
        }
    }
}

private val BASE_UI_MERGE_PROPS_CONTRACT = """
import type * as React from 'react';
import type { BaseUIEvent, WithBaseUIEvent } from "../internals/types.js";
type ElementType = React.ElementType;
type PropsOf<T extends React.ElementType> = WithBaseUIEvent<React.ComponentPropsWithRef<T>>;
type InputProps<T extends React.ElementType> = PropsOf<T> | ((otherProps: PropsOf<T>) => PropsOf<T>) | undefined;
export declare function mergeProps<T extends ElementType>(a: InputProps<T>, b: InputProps<T>, c: InputProps<T>, d: InputProps<T>, e: InputProps<T>): PropsOf<T>;
export declare function mergeProps<T extends ElementType>(a: InputProps<T>, b: InputProps<T>, c: InputProps<T>, d: InputProps<T>): PropsOf<T>;
export declare function mergeProps<T extends ElementType>(a: InputProps<T>, b: InputProps<T>, c: InputProps<T>): PropsOf<T>;
export declare function mergeProps<T extends ElementType>(a: InputProps<T>, b: InputProps<T>): PropsOf<T>;
export declare function mergePropsN<T extends ElementType>(props: InputProps<T>[]): PropsOf<T>;
export declare function makeEventPreventable<T extends React.SyntheticEvent>(event: BaseUIEvent<T>): BaseUIEvent<T>;
export declare function mergeClassNames(ourClassName: string | undefined, theirClassName: string | undefined): string | undefined;
export {};
"""

private val BASE_UI_MERGE_PROPS_DECLARATIONS = """
/** A React props object or a getter. Wrap every present input when mixing objects and getters. */
sealed /* union */
external interface MergePropsInput<P : react.Props>

inline fun <P : react.Props> MergePropsInput(value: P): MergePropsInput<P> =
    unsafeCast(value)

/**
 * The getter replaces the accumulated props. A first getter receives a shared empty object.
 * Return a fresh object because later merges can mutate it. Use `+otherProps` to keep previous fields.
 * A getter that replaces handlers must chain them and check prevention itself.
 */
inline fun <P : react.Props> MergePropsInput(noinline getter: (otherProps: P) -> P): MergePropsInput<P> =
    unsafeCast(getter)

/** A view of the original React event after [makeEventPreventable] augments it in place. */
external interface BaseUIEvent<out E : react.dom.events.SyntheticEvent<*, *>> {
    /** Skip earlier merged handlers without preventing the browser's default action. */
    fun preventBaseUIHandler()

    val baseUIHandlerPrevented: Boolean?
}

/** Recover the same event with its original element and native event types. */
inline fun <E : react.dom.events.SyntheticEvent<*, *>> BaseUIEvent<E>.asSyntheticEvent(): E =
    unsafeCast(this)
""".trimIndent()

internal fun baseUiMergePropsFunction(name: String): String = when (name) {
    "mergeProps" -> """
        /**
         * Merge two to five inputs from left to right. Use [MergePropsInput] for getters in any position.
         * Each getter replaces the accumulated props. Use `undefined` to skip an input.
         * Later ordinary props, refs and conflicting style fields win. Base UI combines classes
         * and calls handlers from right to left. See [makeEventPreventable] for React events.
         */
        external fun <P : react.Props> mergeProps(
            a: MergePropsInput<P>?,
            b: MergePropsInput<P>?,
            c: MergePropsInput<P>? = definedExternally,
            d: MergePropsInput<P>? = definedExternally,
            e: MergePropsInput<P>? = definedExternally,
        ): P
    """

    "mergePropsN" -> """
        /**
         * Apply [mergeProps] to an array of objects and getters. An empty array returns a shared
         * empty object. Use optional fields in that case and treat the result as read-only.
         */
        external fun <P : react.Props> mergePropsN(props: js.array.ReadonlyArray<MergePropsInput<P>?>): P
    """

    "makeEventPreventable" -> """
        /**
         * Add [BaseUIEvent.preventBaseUIHandler] to the same React event and return a typed view.
         * Only React synthetic events support prevention. Ordinary callbacks still run in order.
         */
        external fun <E : react.dom.events.SyntheticEvent<*, *>> makeEventPreventable(event: E): BaseUIEvent<E>
    """

    "mergeClassNames" -> """
        /** Combine class names with [theirClassName] first. Use `undefined` for a missing class. */
        external fun mergeClassNames(
            ourClassName: web.cssom.ClassName?,
            theirClassName: web.cssom.ClassName?,
        ): web.cssom.ClassName?
    """

    else -> throw IllegalArgumentException("Unsupported Base UI merge-props function: $name")
}.trimIndent()

internal fun baseUiMergePropsOverloads(): String = buildList {
    add(
        """
        /**
         * Merge two to five React props objects. Later props, refs and conflicting style fields win.
         * Classes and handlers are combined from right to left. Use [makeEventPreventable] to skip
         * earlier handlers. Specify P when mixed inputs could infer a common supertype.
         * Use a typed absent value if every input is `undefined`.
         */
        fun <P : react.Props> mergeProps(
            a: P?,
            b: P?,
            c: P? = undefined,
            d: P? = undefined,
            e: P? = undefined,
        ): P =
            mergeProps(unsafeCast<MergePropsInput<P>>(a), unsafeCast(b), unsafeCast(c), unsafeCast(d), unsafeCast(e))
        """.trimIndent(),
    )
    // A trailing getter is convenient at every fixed arity. Other positions use the input union.
    for (count in 0..3) {
        val middle = ('b'..'d').take(count)
        val arguments = middle.joinToString("") { "unsafeCast($it), " }
        add(buildString {
            appendLine("/** [getter] replaces the merged props. Copy previous fields with `+previous` and chain replaced handlers yourself. */")
            appendLine("fun <P : react.Props> mergeProps(")
            appendLine("    a: P,")
            for (name in middle) appendLine("    $name: P?,")
            appendLine("    getter: (P) -> P,")
            appendLine("): P =")
            append("    mergeProps(MergePropsInput(a), ${arguments}MergePropsInput(getter))")
        })
    }
    add(
        """
        /** Merge any number of objects. For an empty array, specify its element type and treat the shared result as read-only. */
        fun <P : react.Props> mergePropsN(props: js.array.ReadonlyArray<P?>): P =
            mergePropsN(unsafeCast<js.array.ReadonlyArray<MergePropsInput<P>?>>(props))
        """.trimIndent(),
    )
}.joinToString("\n\n")
