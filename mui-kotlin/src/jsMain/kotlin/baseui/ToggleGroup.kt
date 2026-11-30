// Automatically generated - do not modify!

@file:JsModule("@base-ui/react/toggle-group")

@file:Suppress(
    "VIRTUAL_MEMBER_HIDDEN",
    "VAR_TYPE_MISMATCH_ON_OVERRIDE",
)

package baseui

import js.array.ReadonlyArray
import react.FC

external interface ToggleGroupProps<Value> :
    BaseUiDivProps {
    /**
     * The pressed state of the toggle group represented by an array of
     * the values of all pressed toggle buttons.
     * This is the controlled counterpart of `defaultValue`.
     */
    var value: ReadonlyArray<Value>?

    /**
     * The pressed state of the toggle group represented by an array of
     * the values of all pressed toggle buttons.
     * This is the uncontrolled counterpart of `value`.
     */
    var defaultValue: ReadonlyArray<Value>?

    /**
     * Callback fired when the pressed states of the toggle group changes.
     */
    var onValueChange: ((groupValue: ReadonlyArray<Value>, eventDetails: ToggleGroupChangeEventDetails) -> Unit)?

    /**
     * Whether the toggle group should ignore user interaction.
     * @default false
     */
    var disabled: Boolean?

    /**
     * @default 'horizontal'
     */
    var orientation: Orientation?

    /**
     * Whether to loop keyboard focus back to the first item
     * when the end of the list is reached while using the arrow keys.
     * @default true
     */
    var loopFocus: Boolean?

    /**
     * When `false` only one item in the group can be pressed. If any item in
     * the group becomes pressed, the others will become unpressed.
     * When `true` multiple items can be pressed.
     * @default false
     */
    var multiple: Boolean?
}

external interface ToggleGroupState {
    /**
     * Whether the component should ignore user interaction.
     */
    var disabled: Boolean

    /**
     * When `false` only one item in the group can be pressed. If any item in
     * the group becomes pressed, the others will become unpressed.
     * When `true` multiple items can be pressed.
     * @default false
     */
    var multiple: Boolean

    /**
     * The orientation of the toggle group.
     */
    var orientation: Orientation
}

external interface ToggleGroupChangeEventDetails : BaseUIChangeEventDetails

/**
 * Provides a shared state to a series of toggle buttons.
 *
 * Documentation: [Base UI Toggle Group](https://base-ui.com/react/components/toggle-group)
 *
 * Upstream bounds `Value` by `string`; the Kotlin parameter of [ToggleGroupProps] is unbounded.
 * Specialize it with a matching type: `ToggleGroup<ToggleGroupProps<String>> { … }`.
 */
external val ToggleGroup: FC<ToggleGroupProps<*>>
