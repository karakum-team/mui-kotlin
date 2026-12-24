// Automatically generated - do not modify!

package baseui

external interface TabsListProps :
    BaseUiDivProps {
    /**
     * Whether to automatically change the active tab on arrow key focus.
     * Otherwise, tabs will be activated using <kbd>Enter</kbd> or <kbd>Space</kbd> key press.
     * @default false
     */
    var activateOnFocus: Boolean?

    /**
     * Whether to loop keyboard focus back to the first item
     * when the end of the list is reached while using the arrow keys.
     * @default true
     */
    var loopFocus: Boolean?
}

external interface TabsListState : TabsRootState
