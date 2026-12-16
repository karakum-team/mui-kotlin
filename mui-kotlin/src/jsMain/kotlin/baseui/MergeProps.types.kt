// Automatically generated - do not modify!

package baseui

import js.reflect.unsafeCast
import react.Props
import react.dom.events.SyntheticEvent

/** A React props object or a getter. Wrap every present input when mixing objects and getters. */
sealed /* union */
external interface MergePropsInput<P : Props>

inline fun <P : Props> MergePropsInput(value: P): MergePropsInput<P> =
    unsafeCast(value)

/**
 * The getter replaces the accumulated props. A first getter receives a shared empty object.
 * Return a fresh object because later merges can mutate it. Use `+otherProps` to keep previous fields.
 * A getter that replaces handlers must chain them and check prevention itself.
 */
inline fun <P : Props> MergePropsInput(noinline getter: (otherProps: P) -> P): MergePropsInput<P> =
    unsafeCast(getter)

/** A view of the original React event after [makeEventPreventable] augments it in place. */
external interface BaseUIEvent<out E : SyntheticEvent<*, *>> {
    /** Skip earlier merged handlers without preventing the browser's default action. */
    fun preventBaseUIHandler()

    val baseUIHandlerPrevented: Boolean?
}

/** Recover the same event with its original element and native event types. */
inline fun <E : SyntheticEvent<*, *>> BaseUIEvent<E>.asSyntheticEvent(): E =
    unsafeCast(this)
