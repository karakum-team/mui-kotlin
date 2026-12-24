// Automatically generated - do not modify!

package baseui

import react.CSSProperties
import react.ReactElement
import react.dom.html.HTMLAttributes
import seskar.js.JsValue
import web.cssom.ClassName
import web.html.HTMLElement

sealed /* union */
external interface SliderRootChangeEventReason {
    companion object {
        @JsValue("input-change")
        val inputChange: SliderRootChangeEventReason

        @JsValue("track-press")
        val trackPress: SliderRootChangeEventReason

        @JsValue("drag")
        val drag: SliderRootChangeEventReason

        @JsValue("keyboard")
        val keyboard: SliderRootChangeEventReason

        @JsValue("none")
        val none: SliderRootChangeEventReason
    }
}

sealed /* union */
external interface SliderRootCommitEventReason {
    companion object {
        @JsValue("input-change")
        val inputChange: SliderRootCommitEventReason

        @JsValue("track-press")
        val trackPress: SliderRootCommitEventReason

        @JsValue("drag")
        val drag: SliderRootCommitEventReason

        @JsValue("keyboard")
        val keyboard: SliderRootCommitEventReason

        @JsValue("none")
        val none: SliderRootCommitEventReason
    }
}

sealed /* union */
external interface SliderRootThumbAlignment {
    companion object {
        @JsValue("center")
        val center: SliderRootThumbAlignment

        @JsValue("edge")
        val edge: SliderRootThumbAlignment

        @JsValue("edge-client-only")
        val edgeClientOnly: SliderRootThumbAlignment
    }
}

sealed /* union */
external interface SliderRootThumbCollisionBehavior {
    companion object {
        @JsValue("push")
        val push: SliderRootThumbCollisionBehavior

        @JsValue("swap")
        val swap: SliderRootThumbCollisionBehavior

        @JsValue("none")
        val none: SliderRootThumbCollisionBehavior
    }
}

/**
 * The state-dependent arm of `SliderRootCommonProps.className`, upstream
 * `string | ((state: SliderRootState) => string | undefined)`.
 *
 * The prop itself is `Any?`: it is inherited through [BaseUiDivProps] from a parent shared by every part that
 * renders this tag, which cannot name one part's state type. Assign a [ClassName] directly
 * when the class does not depend on state.
 */
fun SliderRootCommonProps.className(
    block: (state: SliderRootState) -> ClassName?,
) {
    className = block
}

/**
 * The state-dependent arm of `SliderRootCommonProps.style`, upstream
 * `CSSProperties | ((state: SliderRootState) => CSSProperties | undefined)`. See [SliderRootCommonProps.className].
 */
fun SliderRootCommonProps.style(
    block: (state: SliderRootState) -> CSSProperties?,
) {
    style = block
}

/**
 * The callback arm of `SliderRootCommonProps.render`, upstream
 * `ReactElement | ((props: HTMLProps, state: SliderRootState) => ReactElement)`.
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
fun SliderRootCommonProps.render(
    block: (props: HTMLAttributes<HTMLElement>, state: SliderRootState) -> ReactElement<*>,
) {
    render = block
}
