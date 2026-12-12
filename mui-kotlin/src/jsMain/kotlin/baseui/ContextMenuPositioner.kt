// Automatically generated - do not modify!

@file:Suppress(
    "VIRTUAL_MEMBER_HIDDEN",
    "VAR_TYPE_MISMATCH_ON_OVERRIDE",
)

package baseui

external interface ContextMenuPositionerProps :
    MenuPositionerProps {
    /**
     * An element to position the popup against.
     * By default, root context menus are positioned at the pointer, and submenus are positioned
     * against their trigger.
     */
    var anchor: Any? /* MenuPositionerProps['anchor'] */

    /**
     * Which side of the anchor element to align the popup against.
     * May automatically change to avoid collisions.
     *
     * Submenus default to `'inline-end'`.
     * @default 'bottom'
     */
    var side: Any? /* MenuPositionerProps['side'] */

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
     * Defaults to `-5` for root context menus when `side` is not specified and `align` is not
     * `'center'`. Otherwise, it defaults to `0`.
     *
     * @example
     * ```jsx
     * <ContextMenu.Positioner
     *   sideOffset={({ side, anchor }) => {
     *     return side === 'top' || side === 'bottom' ? anchor.height : anchor.width;
     *   }}
     * />
     * ```
     */
    var sideOffset: Any? /* MenuPositionerProps['sideOffset'] */

    /**
     * How to align the popup relative to the specified side.
     * @default 'start'
     */
    var align: Any? /* MenuPositionerProps['align'] */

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
     * Defaults to `2` for root context menus when `side` is not specified and `align` is not
     * `'center'`. Otherwise, it defaults to `0`.
     *
     * @example
     * ```jsx
     * <ContextMenu.Positioner
     *   alignOffset={({ side, anchor }) => {
     *     return side === 'top' || side === 'bottom' ? anchor.width : anchor.height;
     *   }}
     * />
     * ```
     */
    var alignOffset: Any? /* MenuPositionerProps['alignOffset'] */

    /**
     * Minimum distance to maintain between the arrow and the edges of the popup.
     *
     * Root context menus always use `0`. Submenus default to `5`.
     */
    var arrowPadding: Any? /* MenuPositionerProps['arrowPadding'] */
}

external interface ContextMenuPositionerState : MenuPositionerState
