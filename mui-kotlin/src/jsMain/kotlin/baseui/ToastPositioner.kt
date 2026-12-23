// Automatically generated - do not modify!

@file:Suppress(
    "VIRTUAL_MEMBER_HIDDEN",
    "VAR_TYPE_MISMATCH_ON_OVERRIDE",
)

package baseui

import kotlinx.js.JsPlainObject
import web.dom.Element

external interface ToastPositionerProps :
    ToastPositionerSharedProps {
    /**
     * The toast object associated with the positioner.
     */
    var toast: ToastObject<*>
}

@JsPlainObject
external interface ToastPositionerState {
    /**
     * The side of the anchor the component is placed on.
     */
    val side: Side

    /**
     * The alignment of the component relative to the anchor.
     */
    val align: Align

    /**
     * Whether the anchor element is hidden.
     */
    val anchorHidden: Boolean
}

external interface ToastPositionerSharedProps :
    BaseUiDivProps {
    /**
     * An element to position the toast against.
     */
    var anchor: Element?

    /**
     * Determines which CSS `position` property to use.
     * @default 'absolute'
     */
    var positionMethod: UseAnchorPositioningPositionMethod?

    /**
     * Which side of the anchor element to align the toast against.
     * May automatically change to avoid collisions.
     * @default 'top'
     */
    var side: Side?

    /**
     * Distance between the anchor and the popup in pixels.
     * Also accepts a function that returns the distance to read the dimensions of the anchor
     * and positioner elements, along with its side and alignment.
     *
     * The function takes a `data` object parameter with the following properties:
     * - `data.anchor`: the dimensions of the anchor element with properties `width` and `height`.
     * - `data.positioner`: the dimensions of the positioner element with properties `width` and `height`.
     * - `data.side`: which side of the anchor element the positioner is aligned against.
     * - `data.align`: how the positioner is aligned relative to the specified side.
     *
     * @example
     * ```jsx
     * <Positioner
     *   sideOffset={({ side, align, anchor, positioner }) => {
     *     return side === 'top' || side === 'bottom'
     *       ? anchor.height
     *       : anchor.width;
     *   }}
     * />
     * ```
     *
     * @default 0
     */
    var sideOffset: Any? /* number | OffsetFunction */

    /**
     * How to align the popup relative to the specified side.
     * @default 'center'
     */
    var align: Align?

    /**
     * Additional offset along the alignment axis in pixels.
     * Also accepts a function that returns the offset to read the dimensions of the anchor
     * and positioner elements, along with its side and alignment.
     *
     * The function takes a `data` object parameter with the following properties:
     * - `data.anchor`: the dimensions of the anchor element with properties `width` and `height`.
     * - `data.positioner`: the dimensions of the positioner element with properties `width` and `height`.
     * - `data.side`: which side of the anchor element the positioner is aligned against.
     * - `data.align`: how the positioner is aligned relative to the specified side.
     *
     * @example
     * ```jsx
     * <Positioner
     *   alignOffset={({ side, align, anchor, positioner }) => {
     *     return side === 'top' || side === 'bottom'
     *       ? anchor.width
     *       : anchor.height;
     *   }}
     * />
     * ```
     *
     * @default 0
     */
    var alignOffset: Any? /* number | OffsetFunction */

    /**
     * An element or a rectangle that delimits the area that the popup is confined to.
     * @default 'clipping-ancestors'
     */
    var collisionBoundary: Any? /* Boundary */

    /**
     * Additional space to maintain from the edge of the collision boundary.
     * @default 5
     */
    var collisionPadding: Any? /* number | Partial<SideObject> */

    /**
     * Whether to maintain the popup in the viewport after
     * the anchor element was scrolled out of view.
     * @default false
     */
    var sticky: Boolean?

    /**
     * Minimum distance to maintain between the arrow and the edges of the popup.
     *
     * Use it to prevent the arrow element from hanging out of the rounded corners of a popup.
     * @default 5
     */
    var arrowPadding: Double?

    /**
     * Whether to disable the popup from tracking any layout shift of its positioning anchor.
     * @default false
     */
    var disableAnchorTracking: Boolean?

    /**
     * Determines how to handle collisions when positioning the popup.
     *
     * `side` controls overflow on the preferred placement axis (`top`/`bottom` or `left`/`right`):
     * - `'flip'`: keep the requested side when it fits; otherwise try the opposite side
     *   (`top` and `bottom`, or `left` and `right`).
     * - `'shift'`: never change side; keep the requested side and move the popup within
     *   the clipping boundary so it stays visible.
     * - `'none'`: do not correct side-axis overflow.
     *
     * `align` controls overflow on the alignment axis (`start`/`center`/`end`):
     * - `'flip'`: keep side, but swap `start` and `end` when the requested alignment overflows.
     * - `'shift'`: keep side and requested alignment, then nudge the popup along the
     *   alignment axis to fit.
     * - `'none'`: do not correct alignment-axis overflow.
     *
     * `fallbackAxisSide` controls fallback behavior on the perpendicular axis when the
     * preferred axis cannot fit:
     * - `'start'`: allow perpendicular fallback and try the logical start side first
     *   (`top` before `bottom`, or `left` before `right` in LTR).
     * - `'end'`: allow perpendicular fallback and try the logical end side first
     *   (`bottom` before `top`, or `right` before `left` in LTR).
     * - `'none'`: do not fallback to the perpendicular axis.
     *
     * When `side` is `'shift'`, explicitly setting `align` only supports `'shift'` or `'none'`.
     * If `align` is omitted, it defaults to `'flip'`.
     *
     * @example
     * ```jsx
     * <Positioner
     *   collisionAvoidance={{
     *     side: 'shift',
     *     align: 'shift',
     *     fallbackAxisSide: 'none',
     *   }}
     * />
     * ```
     *
     */
    var collisionAvoidance: Any? /* CollisionAvoidance */
}

external interface ToastManagerPositionerProps : ToastPositionerSharedProps
