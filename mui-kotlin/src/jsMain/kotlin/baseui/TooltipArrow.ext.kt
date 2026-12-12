// Automatically generated - do not modify!

package baseui

import react.CSSProperties
import react.ReactElement
import react.dom.html.HTMLAttributes
import seskar.js.JsValue
import web.cssom.ClassName
import web.html.HTMLElement

sealed /* union */
external interface TooltipArrowInstant {
    companion object {
        @JsValue("delay")
        val delay: TooltipArrowInstant

        @JsValue("dismiss")
        val dismiss: TooltipArrowInstant

        @JsValue("focus")
        val focus: TooltipArrowInstant
    }
}

/**
 * The state-dependent arm of `TooltipArrowProps.className`, upstream
 * `string | ((state: TooltipArrowState) => string | undefined)`.
 *
 * The prop itself is `Any?`: it is inherited through [BaseUiDivProps] from a parent shared by every part that
 * renders this tag, which cannot name one part's state type. Assign a [ClassName] directly
 * when the class does not depend on state.
 */
fun TooltipArrowProps.className(
    block: (state: TooltipArrowState) -> ClassName?,
) {
    className = block
}

/**
 * The state-dependent arm of `TooltipArrowProps.style`, upstream
 * `CSSProperties | ((state: TooltipArrowState) => CSSProperties | undefined)`. See [TooltipArrowProps.className].
 */
fun TooltipArrowProps.style(
    block: (state: TooltipArrowState) -> CSSProperties?,
) {
    style = block
}

/**
 * The callback arm of `TooltipArrowProps.render`, upstream
 * `ReactElement | ((props: HTMLProps, state: TooltipArrowState) => ReactElement)`.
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
fun TooltipArrowProps.render(
    block: (props: HTMLAttributes<HTMLElement>, state: TooltipArrowState) -> ReactElement<*>,
) {
    render = block
}
