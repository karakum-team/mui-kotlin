package karakum.mui

import java.io.File

/** The public Kotlin overloads encode the hook's state and enabled-dependent return contract. */
internal fun baseUiUseRenderDeclarations(typesDir: File): String {
    val hook = typesDir.resolve("use-render/useRender.d.ts").readText()
    require(canonicalUseRenderSource(hook) == canonicalUseRenderSource(BASE_UI_USE_RENDER_CONTRACT)) {
        "Unsupported Base UI useRender contract: use-render/useRender.d.ts"
    }
    val internalTypes = typesDir.resolve("internals/types.d.ts").readText()
    requireUseRenderDeclaration(internalTypes, "import type { BaseUIEvent, ComponentRenderFn, HTMLProps } from \"../types/index.js\";")
    requireUseRenderDeclaration(internalTypes, "export type { HTMLProps, BaseUIEvent, ComponentRenderFn };")

    val publicTypes = typesDir.resolve("types/index.d.ts").readText()
    requireUseRenderDeclaration(
        publicTypes,
        "export type HTMLProps<T = any> = React.HTMLAttributes<T> & { ref?: React.Ref<T> | undefined; };",
    )
    requireUseRenderDeclaration(
        publicTypes,
        "export type ComponentRenderFn<Props, State> = (props: Props, state: State) => React.ReactElement<unknown>;",
    )
    requireUseRenderDeclaration(
        typesDir.resolve("internals/getStateAttributesProps.d.ts").readText(),
        "export type StateAttributesMapping<State> = { [Property in keyof State]?: (state: State[Property]) => Record<string, string> | null };",
    )

    val parameters = BASE_UI_USE_RENDER_PARAMETERS.joinToString("\n") { "    val ${it.name}: ${it.type}" }
    return "$BASE_UI_USE_RENDER_DECLARATIONS\n\n@JsPlainObject\ninternal external interface UseRenderParameters<S : UseRenderState> {\n$parameters\n}"
}

/** Generate all four overloads from the same seven-property JS parameter contract. */
internal fun baseUiUseRenderOverloads(): String = listOf(
    false to false, false to true, true to false, true to true,
).joinToString("\n\n") { (withState, withEnabled) ->
    val state = if (withState) "S" else "UseRenderState"
    val arguments = buildList {
        if (withState) add("state: S,")
        if (withEnabled) add("enabled: Boolean,")
        for ((name, type) in BASE_UI_USE_RENDER_PARAMETERS) {
            if (name == "state" || name == "enabled" || name == "stateAttributesMapping" && !withState) continue
            add("$name: ${type.replace("<S>", "<$state>")} = undefined,")
        }
    }.joinToString("\n") { "    $it" }
    val forwarded = BASE_UI_USE_RENDER_PARAMETERS.filter {
        when (it.name) {
            "state", "stateAttributesMapping" -> withState
            "enabled" -> withEnabled
            else -> true
        }
    }.joinToString("\n") { "        ${it.name} = ${it.name}," }
    val call = "useRender(\n    UseRenderParameters<$state>(\n$forwarded\n    ),\n)"
    val body = if (withEnabled) call else "checkNotNull(\n${call.prependIndent("    ")},\n)"
    val parameters = if (withState) "<S : UseRenderState> " else ""
    val documentation = if (withEnabled) {
        """
        /**
         * Render conditionally, returning null when [enabled] is false. The hook always runs.
         * Even an explicit true selects this nullable overload; omit enabled for an unconditional element.
         */
        """.trimIndent()
    } else {
        "/** Render an element unconditionally. Omitted arguments retain Base UI's defaults. */"
    }
    "$documentation\nfun ${parameters}useRender(\n$arguments\n): react.ReactElement<*>${if (withEnabled) "?" else ""} =\n${body.prependIndent("    ")}"
}

private data class UseRenderParameter(val name: String, val type: String)

private val BASE_UI_USE_RENDER_PARAMETERS = listOf(
    UseRenderParameter("defaultTagName", "react.IntrinsicType<*>?"),
    UseRenderParameter("props", "react.Props?"),
    UseRenderParameter("ref", "UseRenderRef<*>?"),
    UseRenderParameter("state", "S?"),
    UseRenderParameter("stateAttributesMapping", "StateAttributesMapping?"),
    UseRenderParameter("enabled", "Boolean?"),
    UseRenderParameter("render", "UseRenderRenderProp<S>?"),
)

private fun canonicalUseRenderSource(content: String): String = content
    .replace(Regex("/\\*[\\s\\S]*?\\*/"), "")
    .replace(Regex("\\s+"), "")

private fun requireUseRenderDeclaration(content: String, declaration: String) {
    val expected = Regex.escape(canonicalUseRenderSource(declaration))
    require(Regex("(?<![A-Za-z0-9_$])$expected").findAll(canonicalUseRenderSource(content)).count() == 1) {
        "Unsupported Base UI useRender dependency: $declaration"
    }
}

private val BASE_UI_USE_RENDER_CONTRACT = """
import type * as React from 'react';
import type { ComponentRenderFn, HTMLProps } from "../internals/types.js";
import type { StateAttributesMapping } from "../internals/getStateAttributesProps.js";
export declare function useRender<State extends Record<string, unknown>, RenderedElementType extends Element, Enabled extends boolean | undefined = undefined>(params: useRender.Parameters<State, RenderedElementType, Enabled>): useRender.ReturnValue<Enabled>;
export type UseRenderRenderProp<State = Record<string, unknown>> = React.ReactElement | ComponentRenderFn<React.HTMLAttributes<any>, State>;
export type UseRenderElementProps<ElementType extends React.ElementType> = React.ComponentPropsWithRef<ElementType>;
export type UseRenderComponentProps<ElementType extends React.ElementType, State = {}, RenderFunctionProps = HTMLProps> = React.ComponentPropsWithRef<ElementType> & {
  render?: React.ReactElement | ComponentRenderFn<RenderFunctionProps, State> | undefined;
};
export interface UseRenderParameters<State, RenderedElementType extends Element, Enabled extends boolean | undefined> {
  render?: UseRenderRenderProp<State> | undefined;
  ref?: React.Ref<RenderedElementType> | React.Ref<RenderedElementType>[] | undefined;
  state?: State | undefined;
  stateAttributesMapping?: StateAttributesMapping<State> | undefined;
  props?: Record<string, unknown> | undefined;
  enabled?: Enabled | undefined;
  defaultTagName?: keyof React.JSX.IntrinsicElements | undefined;
}
export type UseRenderReturnValue<Enabled extends boolean | undefined> = Enabled extends false ? null : React.ReactElement;
export interface UseRenderState {}
export declare namespace useRender {
  type State = UseRenderState;
  type RenderProp<TState = Record<string, unknown>> = UseRenderRenderProp<TState>;
  type ElementProps<ElementType extends React.ElementType> = UseRenderElementProps<ElementType>;
  type ComponentProps<ElementType extends React.ElementType, TState = {}, RenderFunctionProps = HTMLProps> = UseRenderComponentProps<ElementType, TState, RenderFunctionProps>;
  type Parameters<TState, RenderedElementType extends Element, Enabled extends boolean | undefined> = UseRenderParameters<TState, RenderedElementType, Enabled>;
  type ReturnValue<Enabled extends boolean | undefined> = UseRenderReturnValue<Enabled>;
}
""".trimIndent()

private val BASE_UI_USE_RENDER_DECLARATIONS = """
/** HTML element props, including the ref supplied to a render callback. */
typealias HTMLProps<E> = react.dom.html.HTMLAttributes<E>

/** A render callback owns its result and must forward the supplied props, ref and children. */
typealias ComponentRenderFn<P, S> = (props: P, state: S) -> react.ReactElement<*>

/**
 * Custom data-attribute mappings. Each callback receives one state property's value.
 * Return null to suppress its attribute. Kotlin cannot correlate string keys with state fields.
 */
typealias StateAttributesMapping = ReadonlyRecord<String, (Any?) -> ReadonlyRecord<String, String>?>

/** Consumer state interfaces must also use JsPlainObject and read-only properties. */
@JsPlainObject
external interface UseRenderState

/** Preserve a JavaScript dictionary as state without inferring named fields. */
inline fun UseRenderState(record: ReadonlyRecord<String, Any?>): UseRenderState =
unsafeCast(record)

/** Preserve a JavaScript dictionary as React props. Concrete React props may be passed directly. */
inline fun UseRenderProps(record: ReadonlyRecord<String, Any?>): react.Props =
unsafeCast(record)

/** A fixed element is cloned with merged props; a callback forwards the supplied props itself. */
sealed /* union */
external interface RenderProp<in S, in P : react.Props>

inline fun RenderProp(element: react.ReactElement<*>): RenderProp<Any, react.Props> =
unsafeCast(element)

inline fun <S, P : react.Props> RenderProp(noinline render: ComponentRenderFn<P, S>): RenderProp<S, P> =
unsafeCast(render)

typealias UseRenderRenderProp<S> = RenderProp<S, HTMLProps<web.html.HTMLElement>>

/** Compose this render mixin with the desired concrete React props interface. */
external interface UseRenderComponentProps<S, P : react.Props> : react.Props {
    var render: RenderProp<S, P>?
}

/** The caller must keep the actual rendered element compatible with its ref target. */
sealed /* union */
external interface UseRenderRef<in E : web.dom.Element>

inline fun <E : web.dom.Element> UseRenderRef(value: react.Ref<E>): UseRenderRef<E> =
unsafeCast(value)

inline fun <E : web.dom.Element> UseRenderRef(value: js.array.ReadonlyArray<react.Ref<E>>): UseRenderRef<E> =
unsafeCast(value)
""".trimIndent()
