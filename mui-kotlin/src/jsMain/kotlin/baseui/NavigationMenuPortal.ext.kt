// Automatically generated - do not modify!

package baseui

import react.CSSProperties
import react.ReactElement
import react.dom.html.HTMLAttributes
import web.cssom.ClassName
import web.html.HTMLElement

/**
 * The state-dependent arm of `NavigationMenuPortalProps.className`, upstream
 * `string | ((state: NavigationMenuPortalState) => string | undefined)`.
 *
 * The prop itself is `Any?`: it is inherited through [BaseUiDivProps] from a parent shared by every part that
 * renders this tag, which cannot name one part's state type. Assign a [ClassName] directly
 * when the class does not depend on state.
 */
fun NavigationMenuPortalProps.className(
    block: (state: NavigationMenuPortalState) -> ClassName?,
) {
    className = block
}

/**
 * The state-dependent arm of `NavigationMenuPortalProps.style`, upstream
 * `CSSProperties | ((state: NavigationMenuPortalState) => CSSProperties | undefined)`. See [NavigationMenuPortalProps.className].
 */
fun NavigationMenuPortalProps.style(
    block: (state: NavigationMenuPortalState) -> CSSProperties?,
) {
    style = block
}

/**
 * The callback arm of `NavigationMenuPortalProps.render`, upstream
 * `ReactElement | ((props: HTMLProps, state: NavigationMenuPortalState) => ReactElement)`.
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
fun NavigationMenuPortalProps.render(
    block: (props: HTMLAttributes<HTMLElement>, state: NavigationMenuPortalState) -> ReactElement<*>,
) {
    render = block
}
