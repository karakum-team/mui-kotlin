// Automatically generated - do not modify!

@file:JsModule("@base-ui/react/toggle")

@file:Suppress(
    "VIRTUAL_MEMBER_HIDDEN",
    "VAR_TYPE_MISMATCH_ON_OVERRIDE",
)

package baseui

import react.FC

external interface ToggleProps<Value> :
    NativeButtonProps,
    BaseUiButtonProps {
    /**
     * Whether the toggle button is currently pressed.
     * This is the controlled counterpart of `defaultPressed`.
     */
    var pressed: Boolean?

    /**
     * Whether the toggle button is currently pressed.
     * This is the uncontrolled counterpart of `pressed`.
     * @default false
     */
    var defaultPressed: Boolean?

    /**
     * Whether the component should ignore user interaction.
     * @default false
     */
    var disabled: Boolean?

    /**
     * Callback fired when the pressed state is changed.
     */
    var onPressedChange: ((pressed: Boolean, eventDetails: ToggleChangeEventDetails) -> Unit)?

    /**
     * A unique string that identifies the toggle when used
     * inside a toggle group.
     */
    var value: Value?
}

external interface ToggleState {
    /**
     * Whether the toggle is currently pressed.
     */
    var pressed: Boolean

    /**
     * Whether the toggle should ignore user interaction.
     */
    var disabled: Boolean
}

external interface ToggleChangeEventDetails : BaseUIChangeEventDetails

/**
 * A two-state button that can be on or off.
 * Renders a `<button>` element.
 *
 * Documentation: [Base UI Toggle](https://base-ui.com/react/components/toggle)
 *
 * Upstream bounds `Value` by `string`; the Kotlin parameter of [ToggleProps] is unbounded.
 * Specialize it with a matching type: `Toggle<ToggleProps<String>> { … }`.
 */
external val Toggle: FC<ToggleProps<*>>
