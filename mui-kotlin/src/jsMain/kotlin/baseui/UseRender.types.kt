// Automatically generated - do not modify!

package baseui

import js.array.ReadonlyArray
import js.objects.ReadonlyRecord
import js.reflect.unsafeCast
import kotlinx.js.JsPlainObject
import react.IntrinsicType
import react.Props
import react.ReactElement
import react.Ref
import react.dom.html.HTMLAttributes
import web.dom.Element
import web.html.HTMLElement

/** HTML element props, including the ref supplied to a render callback. */
typealias HTMLProps<E> = HTMLAttributes<E>

/** A render callback owns its result and must forward the supplied props, ref and children. */
typealias ComponentRenderFn<P, S> = (props: P, state: S) -> ReactElement<*>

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
inline fun UseRenderProps(record: ReadonlyRecord<String, Any?>): Props =
    unsafeCast(record)

/** A fixed element is cloned with merged props; a callback forwards the supplied props itself. */
sealed /* union */
external interface RenderProp<in S, in P : Props>

inline fun RenderProp(element: ReactElement<*>): RenderProp<Any, Props> =
    unsafeCast(element)

inline fun <S, P : Props> RenderProp(noinline render: ComponentRenderFn<P, S>): RenderProp<S, P> =
    unsafeCast(render)

typealias UseRenderRenderProp<S> = RenderProp<S, HTMLProps<HTMLElement>>

/** Compose this render mixin with the desired concrete React props interface. */
external interface UseRenderComponentProps<S, P : Props> : Props {
    var render: RenderProp<S, P>?
}

/** The caller must keep the actual rendered element compatible with its ref target. */
sealed /* union */
external interface UseRenderRef<in E : Element>

inline fun <E : Element> UseRenderRef(value: Ref<E>): UseRenderRef<E> =
    unsafeCast(value)

inline fun <E : Element> UseRenderRef(value: ReadonlyArray<Ref<E>>): UseRenderRef<E> =
    unsafeCast(value)

@JsPlainObject
internal external interface UseRenderParameters<S : UseRenderState> {
    val defaultTagName: IntrinsicType<*>?
    val props: Props?
    val ref: UseRenderRef<*>?
    val state: S?
    val stateAttributesMapping: StateAttributesMapping?
    val enabled: Boolean?
    val render: UseRenderRenderProp<S>?
}
