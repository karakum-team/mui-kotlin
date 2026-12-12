// Automatically generated - do not modify!

package baseui

import react.CSSProperties
import react.ReactElement
import react.dom.html.HTMLAttributes
import seskar.js.JsValue
import web.cssom.ClassName
import web.html.HTMLElement

sealed /* union */
external interface TooltipPopupInstant {
    companion object {
        @JsValue("delay")
        val delay: TooltipPopupInstant

        @JsValue("focus")
        val focus: TooltipPopupInstant

        @JsValue("dismiss")
        val dismiss: TooltipPopupInstant
    }
}

/**
 * The state-dependent arm of `TooltipPopupProps.className`, upstream
 * `string | ((state: TooltipPopupState) => string | undefined)`.
 *
 * The prop itself is `Any?`: it is inherited through [BaseUiDivProps] from a parent shared by every part that
 * renders this tag, which cannot name one part's state type. Assign a [ClassName] directly
 * when the class does not depend on state.
 */
fun TooltipPopupProps.className(
    block: (state: TooltipPopupState) -> ClassName?,
) {
    className = block
}

/**
 * The state-dependent arm of `TooltipPopupProps.style`, upstream
 * `CSSProperties | ((state: TooltipPopupState) => CSSProperties | undefined)`. See [TooltipPopupProps.className].
 */
fun TooltipPopupProps.style(
    block: (state: TooltipPopupState) -> CSSProperties?,
) {
    style = block
}

/**
 * The callback arm of `TooltipPopupProps.render`, upstream
 * `ReactElement | ((props: HTMLProps, state: TooltipPopupState) => ReactElement)`.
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
fun TooltipPopupProps.render(
    block: (props: HTMLAttributes<HTMLElement>, state: TooltipPopupState) -> ReactElement<*>,
) {
    render = block
}
