// Automatically generated - do not modify!

package baseui

import js.array.ReadonlyArray
import js.reflect.unsafeCast
import react.Props

/**
 * Merge two to five React props objects. Later props, refs and conflicting style fields win.
 * Classes and handlers are combined from right to left. Use [makeEventPreventable] to skip
 * earlier handlers. Specify P when mixed inputs could infer a common supertype.
 * Use a typed absent value if every input is `undefined`.
 */
fun <P : Props> mergeProps(
    a: P?,
    b: P?,
    c: P? = undefined,
    d: P? = undefined,
    e: P? = undefined,
): P =
    mergeProps(unsafeCast<MergePropsInput<P>>(a), unsafeCast(b), unsafeCast(c), unsafeCast(d), unsafeCast(e))

/** [getter] replaces the merged props. Copy previous fields with `+previous` and chain replaced handlers yourself. */
fun <P : Props> mergeProps(
    a: P,
    getter: (P) -> P,
): P =
    mergeProps(MergePropsInput(a), MergePropsInput(getter))

/** [getter] replaces the merged props. Copy previous fields with `+previous` and chain replaced handlers yourself. */
fun <P : Props> mergeProps(
    a: P,
    b: P?,
    getter: (P) -> P,
): P =
    mergeProps(MergePropsInput(a), unsafeCast(b), MergePropsInput(getter))

/** [getter] replaces the merged props. Copy previous fields with `+previous` and chain replaced handlers yourself. */
fun <P : Props> mergeProps(
    a: P,
    b: P?,
    c: P?,
    getter: (P) -> P,
): P =
    mergeProps(MergePropsInput(a), unsafeCast(b), unsafeCast(c), MergePropsInput(getter))

/** [getter] replaces the merged props. Copy previous fields with `+previous` and chain replaced handlers yourself. */
fun <P : Props> mergeProps(
    a: P,
    b: P?,
    c: P?,
    d: P?,
    getter: (P) -> P,
): P =
    mergeProps(MergePropsInput(a), unsafeCast(b), unsafeCast(c), unsafeCast(d), MergePropsInput(getter))

/** Merge any number of objects. For an empty array, specify its element type and treat the shared result as read-only. */
fun <P : Props> mergePropsN(props: ReadonlyArray<P?>): P =
    mergePropsN(unsafeCast<ReadonlyArray<MergePropsInput<P>?>>(props))
