package karakum.mui

import java.io.File
import kotlin.io.path.createTempDirectory
import kotlin.test.*

class BaseUiUseRenderTest {
    @Test
    fun keepsTheParameterObjectInternalAndTheStateHierarchyPlain() = withDefinitions { directory ->
        val declarations = baseUiUseRenderDeclarations(directory)
        assertContains(declarations, "@JsPlainObject\nexternal interface UseRenderState")
        assertContains(declarations, "@JsPlainObject\ninternal external interface UseRenderParameters<S : UseRenderState>")
        val parameters = declarations.substringAfter("internal external interface UseRenderParameters")
        assertEquals(7, Regex("\\bval ").findAll(parameters).count())
        assertFalse("var " in parameters)
        for (property in listOf(
            "val defaultTagName: react.IntrinsicType<*>?",
            "val props: react.Props?",
            "val ref: UseRenderRef<*>?",
            "val state: S?",
            "val stateAttributesMapping: StateAttributesMapping?",
            "val enabled: Boolean?",
            "val render: UseRenderRenderProp<S>?",
        )) assertContains(parameters, property)
        assertContains(declarations, "inline fun UseRenderState(record: ReadonlyRecord<String, Any?>): UseRenderState =\nunsafeCast(record)")
        assertContains(declarations, "inline fun UseRenderProps(record: ReadonlyRecord<String, Any?>): react.Props =\nunsafeCast(record)")
        assertFalse("fun UseRenderElementProps(" in declarations)
    }

    @Test
    fun preservesBothRenderAndRefArmsAndTheTypeOnlyAliases() = withDefinitions { directory ->
        val declarations = baseUiUseRenderDeclarations(directory)
        assertContains(declarations, "typealias HTMLProps<E> = react.dom.html.HTMLAttributes<E>")
        assertContains(declarations, "typealias ComponentRenderFn<P, S> = (props: P, state: S) -> react.ReactElement<*>")
        assertContains(declarations, "sealed /* union */\nexternal interface RenderProp<in S, in P : react.Props>")
        assertContains(declarations, "inline fun RenderProp(element: react.ReactElement<*>): RenderProp<Any, react.Props> =\nunsafeCast(element)")
        assertContains(declarations, "inline fun <S, P : react.Props> RenderProp(noinline render: ComponentRenderFn<P, S>): RenderProp<S, P> =\nunsafeCast(render)")
        assertContains(declarations, "typealias UseRenderRenderProp<S> = RenderProp<S, HTMLProps<web.html.HTMLElement>>")
        assertContains(declarations, "external interface UseRenderComponentProps<S, P : react.Props> : react.Props {\n    var render: RenderProp<S, P>?\n}")
        assertContains(declarations, "sealed /* union */\nexternal interface UseRenderRef<in E : web.dom.Element>")
        for (type in listOf("react.Ref<E>", "js.array.ReadonlyArray<react.Ref<E>>"))
            assertContains(declarations, "inline fun <E : web.dom.Element> UseRenderRef(value: $type): UseRenderRef<E> =\nunsafeCast(value)")
        assertContains(declarations, "typealias StateAttributesMapping = ReadonlyRecord<String, (Any?) -> ReadonlyRecord<String, String>?>")
        assertFalse("dynamic" in declarations)
    }

    @Test
    fun requiresStateForTypedCallbacksAndRepresentsTheEnabledDependentResult() {
        val overloads = baseUiUseRenderOverloads()
        val functions = overloads.split(Regex("(?m)(?=^/\\*\\*)")).filter { "fun " in it }
        assertEquals(4, functions.size)
        for (function in functions) {
            val signature = function.substringBefore(" =\n")
            val body = function.substringAfter(" =\n")
            val withState = "<S : UseRenderState>" in signature
            val withEnabled = "enabled: Boolean," in signature
            val state = if (withState) "S" else "UseRenderState"
            assertContains(signature, "render: UseRenderRenderProp<$state>? = undefined,")
            assertContains(signature, "): react.ReactElement<*>${if (withEnabled) "?" else ""}")
            assertEquals(withState, "state: S," in signature)
            assertEquals(withState, "stateAttributesMapping: StateAttributesMapping? = undefined," in signature)
            assertFalse("state: S?" in signature)
            assertFalse("state: S =" in signature)
            assertFalse("enabled: Boolean =" in signature)
            assertEquals(withEnabled, "enabled = enabled," in body)
            assertEquals(withState, "state = state," in body)
            assertEquals(withState, "stateAttributesMapping = stateAttributesMapping," in body)
            assertEquals(!withEnabled, "checkNotNull(" in body)
            assertEquals(1, Regex("\\buseRender\\(").findAll(body).count())
            assertContains(body, "UseRenderParameters<$state>(")
            for ((name, type) in listOf(
                "defaultTagName" to "react.IntrinsicType<*>?",
                "props" to "react.Props?",
                "ref" to "UseRenderRef<*>?",
            )) {
                assertContains(signature, "$name: $type = undefined,")
                assertContains(body, "$name = $name,")
            }
            assertContains(body, "render = render,")
            assertFalse(Regex("\\b(if|when|return)\\b").containsMatchIn(body))
            assertFalse("= null" in signature)
        }
    }

    @Test
    fun rejectsUpstreamHookParameterAliasAndConditionalReturnDrift() = withDefinitions { directory ->
        val file = directory.resolve("use-render/useRender.d.ts")
        for ((old, replacement) in listOf(
            "State extends Record<string, unknown>" to "State extends object",
            "RenderedElementType extends Element" to "RenderedElementType extends HTMLElement",
            "Enabled extends boolean | undefined = undefined" to "Enabled extends boolean | undefined = true",
            "params: useRender.Parameters<State, RenderedElementType, Enabled>" to "params: unknown",
            "ComponentRenderFn<React.HTMLAttributes<any>, State>" to "ComponentRenderFn<React.SVGAttributes<any>, State>",
            "React.ComponentPropsWithRef<ElementType>" to "React.ComponentPropsWithoutRef<ElementType>",
            "render?: React.ReactElement | ComponentRenderFn<RenderFunctionProps, State> | undefined" to "render?: React.ReactElement | undefined",
            "React.Ref<RenderedElementType>[]" to "React.RefObject<RenderedElementType>[]",
            "state?: State | undefined" to "state: State",
            "stateAttributesMapping?: StateAttributesMapping<State>" to "stateAttributesMapping?: Record<string, unknown>",
            "props?: Record<string, unknown>" to "props?: React.HTMLAttributes<HTMLElement>",
            "enabled?: Enabled | undefined" to "enabled?: boolean | undefined",
            "keyof React.JSX.IntrinsicElements" to "string",
            "Enabled extends false ? null : React.ReactElement" to "Enabled extends true ? React.ReactElement : null",
            "export interface UseRenderState {}" to "export interface UseRenderState { active: boolean; }",
            "type State = UseRenderState" to "type State = Record<string, unknown>",
            "type ReturnValue<Enabled extends boolean | undefined> = UseRenderReturnValue<Enabled>" to "type ReturnValue<Enabled extends boolean | undefined> = React.ReactElement",
            "defaultTagName?: keyof React.JSX.IntrinsicElements | undefined;" to "defaultTagName?: keyof React.JSX.IntrinsicElements | undefined; added?: boolean;",
        )) {
            require(old in hook)
            file.writeText(hook.replace(old, replacement))
            assertFailsWith<IllegalArgumentException>(replacement) { baseUiUseRenderDeclarations(directory) }
        }
        file.writeText("$hook\nexport declare function useRender(params: unknown): React.ReactElement;")
        assertFailsWith<IllegalArgumentException> { baseUiUseRenderDeclarations(directory) }
        file.writeText(hook.replace("state?:", "/** Changed documentation. */\n state ?:"))
        assertNotNull(baseUiUseRenderDeclarations(directory))
    }

    @Test
    fun rejectsDriftInTheResolvedTypeAliasesAndStateAttributeMapping() = withDefinitions { directory ->
        for ((path, changes) in listOf(
            "types/index.d.ts" to listOf(
                "ref?: React.Ref<T> | undefined" to "ref?: React.RefObject<T> | undefined",
                "React.HTMLAttributes<T>" to "React.HTMLAttributes<HTMLElement>",
                "React.ReactElement<unknown>" to "React.ReactNode",
                "state: State" to "state: unknown",
            ),
            "internals/types.d.ts" to listOf(
                "../types/index.js" to "../types/other.js",
                "export type { HTMLProps, BaseUIEvent, ComponentRenderFn };" to "export type { HTMLProps, BaseUIEvent };",
            ),
            "internals/getStateAttributesProps.d.ts" to listOf(
                "Record<string, string> | null" to "Record<string, number> | null",
                "Record<string, string> | null" to "Record<string, string>",
                "state: State[Property]" to "state: State",
                "[Property in keyof State]?" to "[Property in keyof State]",
            ),
        )) {
            val file = directory.resolve(path)
            val original = file.readText()
            for ((old, replacement) in changes) {
                require(old in original)
                file.writeText(original.replace(old, replacement))
                assertFailsWith<IllegalArgumentException>("$path: $replacement") { baseUiUseRenderDeclarations(directory) }
            }
            file.writeText(original)
        }
    }

    @Test
    fun acceptsTheInstalledPackage() {
        val directory = listOf(File("build/js/node_modules/@base-ui/react"), File("../build/js/node_modules/@base-ui/react"))
            .firstOrNull(File::isDirectory) ?: return
        assertContains(baseUiUseRenderDeclarations(directory), "UseRenderParameters<S : UseRenderState>")
    }

    private fun withDefinitions(block: (File) -> Unit) {
        val directory = createTempDirectory("base-ui-use-render-test-").toFile()
        try {
            for ((path, source) in mapOf(
                "use-render/useRender.d.ts" to hook,
                "internals/types.d.ts" to """
                    import type { BaseUIEvent, ComponentRenderFn, HTMLProps } from "../types/index.js";
                    export type { HTMLProps, BaseUIEvent, ComponentRenderFn };
                """.trimIndent(),
                "types/index.d.ts" to """
                    export type HTMLProps<T = any> = React.HTMLAttributes<T> & {
                      ref?: React.Ref<T> | undefined;
                    };
                    export type ComponentRenderFn<Props, State> = (props: Props, state: State) => React.ReactElement<unknown>;
                """.trimIndent(),
                "internals/getStateAttributesProps.d.ts" to "export type StateAttributesMapping<State> = { [Property in keyof State]?: (state: State[Property]) => Record<string, string> | null };",
            )) directory.resolve(path).apply { parentFile.mkdirs(); writeText(source) }
            block(directory)
        } finally {
            directory.deleteRecursively()
        }
    }

    private companion object {
        val hook = """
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
    }
}
