// Automatically generated - do not modify!

@file:JsModule("@mui/material/Popper")

package mui.material

import js.array.ReadonlyArray
import mui.material.styles.Theme
import mui.system.PropsWithSx
import mui.system.SxProps
import popper.core.Instance
import popper.core.Modifier
import popper.core.Options
import popper.core.Placement
import react.*
import react.dom.html.HTMLAttributes
import web.dom.Element
import web.html.HTMLDivElement

external interface PopperProps :
    HTMLAttributes<HTMLDivElement>,
    PropsWithChildren,
    PropsWithSx {
    /**
     * An HTML element, [virtualElement](https://github.com/floating-ui/popper-docs/blob/main/docs/v2/virtual-elements.md),
     * or a function that returns either.
     * It's used to set the position of the popper.
     * The return value will passed as the reference object of the Popper instance.
     */
    var anchorEl: Any? /* null | VirtualElement | HTMLElement | (() => HTMLElement) | (() => VirtualElement) */

    /**
     * Popper render function or node.
     */
    override var children: ReactNode? /* React.ReactNode | ((props: PopperChildrenProps) => React.ReactNode) */

    /**
     * An HTML element or function that returns one.
     * The `container` will have the portal children appended to it.
     *
     * You can also provide a callback, which is called in a React layout effect.
     * This lets you set the container from a ref, and also makes server-side rendering possible.
     *
     * By default, it uses the body of the top-level document object,
     * so it's simply `document.body` most of the time.
     */
    var container: Element?

    /**
     * The `children` will be under the DOM hierarchy of the parent component.
     * @default false
     */
    var disablePortal: Boolean?

    /**
     * Always keep the children in the DOM.
     * This prop can be useful in SEO situation or
     * when you want to maximize the responsiveness of the Popper.
     * @default false
     */
    var keepMounted: Boolean?

    /**
     * Popper.js is based on a "plugin-like" architecture,
     * most of its features are fully encapsulated "modifiers".
     *
     * A modifier is a function that is called each time Popper.js needs to
     * compute the position of the popper.
     * For this reason, modifiers should be very performant to avoid bottlenecks.
     * To learn how to create a modifier, [read the modifiers documentation](https://github.com/floating-ui/popper-docs/blob/main/docs/v2/modifiers/index.md).
     */
    var modifiers: ReadonlyArray<Modifier<*>>?

    /**
     * If `true`, the component is shown.
     */
    var open: Boolean

    /**
     * Popper placement.
     * @default 'bottom'
     */
    var placement: Placement?

    /**
     * Options provided to the [`Popper.js`](https://github.com/floating-ui/popper-docs/blob/main/docs/v2/constructors.md#options) instance.
     * @default {}
     */
    var popperOptions: Options?

    /**
     * A ref that points to the used popper instance.
     */
    var popperRef: Ref<Instance>?

    /**
     * The props used for each slot inside the Popper.
     * @default {}
     */
    var slotProps: PopperSlotProps?

    /**
     * The components used for each slot inside the Popper.
     * Either a string to use a HTML element or a component.
     * @default {}
     */
    var slots: PopperSlots?

    /**
     * Help supporting a react-transition-group/Transition component.
     * @default false
     */
    var transition: Boolean?

    /**
     * The component used for the root node.
     * Either a string to use a HTML element or a component.
     */
    var component: ElementType<*>?

    /**
     * The system prop that allows defining system overrides as well as additional CSS styles.
     */
    override var sx: SxProps<Theme>?
}

/**
 *
 * Demos:
 *
 * - [Autocomplete](https://mui.com/material-ui/react-autocomplete/)
 * - [Menu](https://mui.com/material-ui/react-menu/)
 * - [Popper](https://mui.com/material-ui/react-popper/)
 *
 * API:
 *
 * - [Popper API](https://mui.com/material-ui/api/popper/)
 */
@JsName("default")
external val Popper: FC<PopperProps>
