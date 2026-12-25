// Automatically generated - do not modify!

package mui.material

import js.array.ReadonlyArray
import js.reflect.unsafeCast
import kotlinx.js.JsPlainObject
import mui.system.SlotComponentProps
import popper.core.Instance
import popper.core.Modifier
import popper.core.Placement
import react.ElementType
import react.ReactNode
import react.Ref
import react.dom.html.HTMLAttributes
import web.html.HTMLDivElement

typealias PopperPlacementType = Placement

@JsPlainObject
external interface PopperChildrenProps {
    val placement: Placement

    val TransitionProps: PopperTransitionProps?
}

@JsPlainObject
external interface PopperTransitionProps {
    val `in`: Boolean

    val onEnter: () -> Unit

    val onExited: () -> Unit
}

@JsPlainObject
external interface PopperSlots {
    /**
     * The component that renders the root.
     * @default 'div'
     */
    val root: ElementType<*>?
}

@JsPlainObject
external interface PopperSlotProps {
    val root: SlotComponentProps<HTMLAttributes<HTMLDivElement>, PopperOwnerState>?
}

@OptIn(kotlin.js.ExperimentalWasmJsInterop::class)
@JsPlainObject
external interface PopperOwnerState {
    /**
     * An HTML element, [virtualElement](https://github.com/floating-ui/popper-docs/blob/main/docs/v2/virtual-elements.md),
     * or a function that returns either.
     * It's used to set the position of the popper.
     * The return value will passed as the reference object of the Popper instance.
     */
    val anchorEl: JsAny? /* null | VirtualElement | HTMLElement | (() => HTMLElement) | (() => VirtualElement) */

    /**
     * Popper render function or node.
     */
    val children: JsAny? /* React.ReactNode | ((props: PopperChildrenProps) => React.ReactNode) */

    /**
     * Direction of the text.
     * @default 'ltr'
     */
    val direction: mui.system.Direction?

    /**
     * The `children` will be under the DOM hierarchy of the parent component.
     * @default false
     */
    val disablePortal: Boolean?

    /**
     * Popper.js is based on a "plugin-like" architecture,
     * most of its features are fully encapsulated "modifiers".
     *
     * A modifier is a function that is called each time Popper.js needs to
     * compute the position of the popper.
     * For this reason, modifiers should be very performant to avoid bottlenecks.
     * To learn how to create a modifier, [read the modifiers documentation](https://github.com/floating-ui/popper-docs/blob/main/docs/v2/modifiers/index.md).
     */
    val modifiers: ReadonlyArray<Modifier<*>>?

    /**
     * If `true`, the component is shown.
     */
    val open: Boolean

    /**
     * Popper placement.
     * @default 'bottom'
     */
    val placement: Placement?

    /**
     * Options provided to the [`Popper.js`](https://github.com/floating-ui/popper-docs/blob/main/docs/v2/constructors.md#options) instance.
     * @default {}
     */
    val popperOptions: PopperPartialOptions?

    /**
     * A ref that points to the used popper instance.
     */
    val popperRef: Ref<Instance>?

    /**
     * The props used for each slot inside the Popper.
     * @default {}
     */
    val slotProps: PopperSlotProps?

    /**
     * The components used for each slot inside the Popper.
     * Either a string to use a HTML element or a component.
     * @default {}
     */
    val slots: PopperSlots?

    val TransitionProps: PopperTransitionProps?
}

/** Options available to the root slot before Popper.js applies defaults. */
@JsPlainObject
external interface PopperPartialOptions {
    val placement: Placement?
    val modifiers: ReadonlyArray<Modifier<*>>?
    val strategy: popper.core.PositioningStrategy?
    val onFirstUpdate: popper.core.UpdateCallback?
}

/**
 * Set the Popper render function. Use it as the only source of children in the builder.
 */
fun PopperProps.children(
    render: (props: PopperChildrenProps) -> ReactNode?,
) {
    children = unsafeCast(render)
}
