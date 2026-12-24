// Automatically generated - do not modify!

package baseui

external interface TabsIndicatorProps :
    BaseUiSpanProps {
    /**
     * Whether to render itself before React hydrates.
     * This minimizes the time that the indicator isn't visible after server-side rendering.
     * @default false
     */
    var renderBeforeHydration: Boolean?
}

external interface TabsIndicatorState : TabsRootState {
    /**
     * The active tab position.
     */
    var activeTabPosition: TabsTabPosition?

    /**
     * The active tab size.
     */
    var activeTabSize: TabsTabSize?

    /**
     * The component orientation.
     */
    override var orientation: Orientation
}
