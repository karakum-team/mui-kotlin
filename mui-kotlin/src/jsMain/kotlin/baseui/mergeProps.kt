// Automatically generated - do not modify!

@file:JsModule("@base-ui/react/merge-props")

package baseui

import js.array.ReadonlyArray
import react.Props
import react.dom.events.SyntheticEvent
import web.cssom.ClassName

/**
 * Merge two to five inputs from left to right. Use [MergePropsInput] for getters in any position.
 * Each getter replaces the accumulated props. Use `undefined` to skip an input.
 * Later ordinary props, refs and conflicting style fields win. Base UI combines classes
 * and calls handlers from right to left. See [makeEventPreventable] for React events.
 */
external fun <P : Props> mergeProps(
    a: MergePropsInput<P>?,
    b: MergePropsInput<P>?,
    c: MergePropsInput<P>? = definedExternally,
    d: MergePropsInput<P>? = definedExternally,
    e: MergePropsInput<P>? = definedExternally,
): P

/**
 * Apply [mergeProps] to an array of objects and getters. An empty array returns a shared
 * empty object. Use optional fields in that case and treat the result as read-only.
 */
external fun <P : Props> mergePropsN(props: ReadonlyArray<MergePropsInput<P>?>): P

/**
 * Add [BaseUIEvent.preventBaseUIHandler] to the same React event and return a typed view.
 * Only React synthetic events support prevention. Ordinary callbacks still run in order.
 */
external fun <E : SyntheticEvent<*, *>> makeEventPreventable(event: E): BaseUIEvent<E>

/** Combine class names with [theirClassName] first. Use `undefined` for a missing class. */
external fun mergeClassNames(
    ourClassName: ClassName?,
    theirClassName: ClassName?,
): ClassName?
