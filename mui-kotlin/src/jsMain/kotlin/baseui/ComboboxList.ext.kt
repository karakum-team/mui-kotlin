// Automatically generated - do not modify!

package baseui

import js.reflect.unsafeCast
import react.CSSProperties
import react.ReactElement
import react.ReactNode
import react.dom.html.HTMLAttributes
import web.cssom.ClassName
import web.html.HTMLElement

/**
 * The state-dependent arm of `ComboboxListProps.className`, upstream
 * `string | ((state: ComboboxListState) => string | undefined)`.
 *
 * The prop itself is `Any?`: it is inherited through [BaseUiDivProps] from a parent shared by every part that
 * renders this tag, which cannot name one part's state type. Assign a [ClassName] directly
 * when the class does not depend on state.
 */
fun ComboboxListProps.className(
    block: (state: ComboboxListState) -> ClassName?,
) {
    className = block
}

/**
 * The state-dependent arm of `ComboboxListProps.style`, upstream
 * `CSSProperties | ((state: ComboboxListState) => CSSProperties | undefined)`. See [ComboboxListProps.className].
 */
fun ComboboxListProps.style(
    block: (state: ComboboxListState) -> CSSProperties?,
) {
    style = block
}

/**
 * The callback arm of `ComboboxListProps.render`, upstream
 * `ReactElement | ((props: HTMLProps, state: ComboboxListState) => ReactElement)`.
 *
 * `props` are the ones Base UI expects on the element the callback returns; upstream types them as its
 * own `HTMLProps`, which is `HTMLAttributes<any> & { ref }`. Assign a [ReactElement] directly to
 * render a fixed element instead.
 *
 * Applying them is the callback's job — `useRenderElement` calls `render(props, state)` and takes the
 * result as it is, merging nothing, so a callback that ignores `props` drops `ref` and the `data-*`
 * state attributes with them. `+props` inside the element builder does it (`Object.assign` underneath):
 *
 *     render { props, _ -> hr.create { +props } }
 *
 * That copies `children` as well, so a builder using it must not also add children of its own: the
 * wrappers' `jsx` reports "Both `children` source options used" and keeps the builder's, dropping the
 * ones that came in through `props`.
 */
fun ComboboxListProps.render(
    block: (props: HTMLAttributes<HTMLElement>, state: ComboboxListState) -> ReactElement<*>,
) {
    render = block
}

/**
 * Sets the callback arm of `ComboboxListProps.children`.
 * The item is a source row (an item or group), including when a collection projects selection values.
 */
fun ComboboxListProps.children(
    block: (item: Any?, index: Int) -> ReactNode?,
) {
    children = unsafeCast<ReactNode>(block)
}
