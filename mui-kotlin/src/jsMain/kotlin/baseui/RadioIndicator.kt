// Automatically generated - do not modify!

@file:Suppress(
    "VIRTUAL_MEMBER_HIDDEN",
    "VAR_TYPE_MISMATCH_ON_OVERRIDE",
)

package baseui

external interface RadioIndicatorProps :
    BaseUiSpanProps {
    /**
     * Whether to keep the HTML element in the DOM when the radio button is inactive.
     * @default false
     */
    var keepMounted: Boolean?
}

external interface RadioIndicatorState : RadioRootState {
    /**
     * The transition status of the component.
     */
    var transitionStatus: TransitionStatus?
}
