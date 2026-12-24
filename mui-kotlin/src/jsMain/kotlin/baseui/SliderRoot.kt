// Automatically generated - do not modify!

package baseui

import js.array.ReadonlyArray
import web.dom.Element
import web.events.Event

/** Common DOM, positioning and state props for both Slider modes. */
external interface SliderRootCommonProps :
    BaseUiDivProps {
    @Deprecated("Choose SliderSingleRootProps or Slider.RangeRoot", level = DeprecationLevel.ERROR)
    override var defaultValue: Any?

    /**
     * Whether the slider should ignore user interaction.
     * @default false
     */
    var disabled: Boolean?

    /**
     * Options to format the value.
     */
    var format: js.intl.NumberFormatOptions?

    /**
     * The locale used by `Intl.NumberFormat` when formatting the value.
     * Defaults to the user's runtime locale.
     */
    var locale: Any? /* Intl.LocalesArgument */

    /**
     * The maximum allowed value of the slider.
     * Should not be equal to min.
     * @default 100
     */
    var max: Double?

    /**
     * The minimum allowed value of the slider.
     * Should not be equal to max.
     * @default 0
     */
    var min: Double?

    /**
     * The minimum steps between values in a range slider.
     * @default 0
     */
    var minStepsBetweenValues: Int?

    /**
     * Identifies the field when a form is submitted.
     */
    var name: String?

    /**
     * Identifies the form that owns the slider inputs.
     * Useful when the slider is rendered outside the form.
     */
    var form: String?

    /**
     * The component orientation.
     * @default 'horizontal'
     */
    var orientation: Orientation?

    /**
     * The granularity with which the slider can step through values. (A "discrete" slider.)
     * The `min` prop serves as the origin for the valid values.
     * We recommend (max - min) to be evenly divisible by the step.
     * @default 1
     */
    var step: Double?

    /**
     * The granularity with which the slider can step through values when using Page Up/Page Down or Shift + Arrow Up/Arrow Down.
     * @default 10
     */
    var largeStep: Double?

    /**
     * How the thumb(s) are aligned relative to `Slider.Control` when the value is at `min` or `max`:
     * - `center`: The center of the thumb is aligned with the control edge
     * - `edge`: The thumb is inset within the control such that its edge is aligned with the control edge
     * - `edge-client-only`: Same as `edge` but renders after React hydration on the client, reducing bundle size in return
     * @default 'center'
     */
    var thumbAlignment: SliderRootThumbAlignment?

    /**
     * Controls how thumbs behave when they collide during pointer interactions.
     *
     * - `'push'` (default): Thumbs push each other without restoring their previous positions when dragged back.
     * - `'swap'`: Thumbs swap places when dragged past each other.
     * - `'none'`: Thumbs cannot move past each other; excess movement is ignored.
     *
     * @default 'push'
     */
    var thumbCollisionBehavior: SliderRootThumbCollisionBehavior?
}

external interface SliderRootState : FieldRootState {
    /**
     * The index of the active thumb.
     */
    var activeThumbIndex: Int

    /**
     * Whether the component should ignore user interaction.
     */
    override var disabled: Boolean

    /**
     * Whether the thumb is currently being dragged.
     */
    var dragging: Boolean

    /**
     * The maximum value.
     */
    var max: Double

    /**
     * The minimum value.
     */
    var min: Double

    /**
     * The minimum steps between values in a range slider.
     * @default 0
     */
    var minStepsBetweenValues: Int

    /**
     * The component orientation.
     */
    var orientation: Orientation

    /**
     * The step increment of the slider when incrementing or decrementing. It will snap
     * to multiples of this value. Decimal values are supported.
     * @default 1
     */
    var step: Double

    /**
     * The raw number value of the slider.
     */
    var values: ReadonlyArray<Double>
}

external interface SliderSingleRootProps :
    SliderRootProps {
    /**
     * The uncontrolled value of the slider when it's initially rendered.
     *
     * To render a controlled slider, use the `value` prop instead.
     */
    @Suppress("VAR_TYPE_MISMATCH_ON_OVERRIDE", "OVERRIDE_DEPRECATION")
    override var defaultValue: Double?

    /**
     * The value of the slider.
     * For range sliders, provide an array with one value per thumb.
     */
    var value: Double?

    /**
     * Callback function that is fired when the slider's value changed.
     * Receives the new value as the first argument; the originating event is
     * available as `eventDetails.event`. The value is also reflected on
     * `eventDetails.event.target.value` for form integration.
     *
     * The `eventDetails.reason` indicates what triggered the change:
     *
     * - `'input-change'` when the hidden range input emits a change event (for example, via form integration)
     * - `'track-press'` when the control track is pressed
     * - `'drag'` while dragging a thumb
     * - `'keyboard'` for keyboard input
     * - `'none'` when the change is triggered without a specific interaction
     */
    var onValueChange: ((value: Double, eventDetails: SliderRootChangeEventDetails) -> Unit)?

    /**
     * Callback function that is fired when a value change is committed.
     * Does not fire if the value did not change, or if the change was canceled.
     * **Warning**: This is a generic event, not a change event.
     *
     * The `eventDetails.reason` indicates what triggered the commit:
     *
     * - `'drag'` while dragging a thumb
     * - `'track-press'` when the control track is pressed
     * - `'keyboard'` for keyboard input
     * - `'input-change'` when the hidden range input emits a change event (for example, via form integration)
     * - `'none'` when the commit occurs without a specific interaction
     */
    var onValueCommitted: ((value: Double, eventDetails: SliderRootCommitEventDetails) -> Unit)?
}

/** Supply an array value or default through [Slider.RangeRoot] or [Slider.createRangeRoot]. */
external interface SliderRangeRootProps : SliderRootCommonProps {
    /**
     * The uncontrolled value of the slider when it's initially rendered.
     *
     * To render a controlled slider, use the `value` prop instead.
     */
    @Suppress("VAR_TYPE_MISMATCH_ON_OVERRIDE", "OVERRIDE_DEPRECATION")
    override var defaultValue: ReadonlyArray<Double>?

    /**
     * The value of the slider.
     * For range sliders, provide an array with one value per thumb.
     */
    var value: ReadonlyArray<Double>?

    /**
     * Callback function that is fired when the slider's value changed.
     * Receives the new value as the first argument; the originating event is
     * available as `eventDetails.event`. The value is also reflected on
     * `eventDetails.event.target.value` for form integration.
     *
     * The `eventDetails.reason` indicates what triggered the change:
     *
     * - `'input-change'` when the hidden range input emits a change event (for example, via form integration)
     * - `'track-press'` when the control track is pressed
     * - `'drag'` while dragging a thumb
     * - `'keyboard'` for keyboard input
     * - `'none'` when the change is triggered without a specific interaction
     */
    var onValueChange: ((value: ReadonlyArray<Double>, eventDetails: SliderRootChangeEventDetails) -> Unit)?

    /**
     * Callback function that is fired when a value change is committed.
     * Does not fire if the value did not change, or if the change was canceled.
     * **Warning**: This is a generic event, not a change event.
     *
     * The `eventDetails.reason` indicates what triggered the commit:
     *
     * - `'drag'` while dragging a thumb
     * - `'track-press'` when the control track is pressed
     * - `'keyboard'` for keyboard input
     * - `'input-change'` when the hidden range input emits a change event (for example, via form integration)
     * - `'none'` when the commit occurs without a specific interaction
     */
    var onValueCommitted: ((value: ReadonlyArray<Double>, eventDetails: SliderRootCommitEventDetails) -> Unit)?
}

external interface SliderRootChangeEventCustomProperties {
    /**
     * The index of the active thumb at the time of the change.
     */
    var activeThumbIndex: Int
}

external interface SliderRootChangeEventDetails : SliderRootChangeEventCustomProperties {
    var reason: SliderRootChangeEventReason

    var event: Event

    fun cancel()

    fun allowPropagation()

    var isCanceled: Boolean

    var isPropagationAllowed: Boolean

    var trigger: Element?
}

external interface SliderRootCommitEventDetails {
    var reason: SliderRootCommitEventReason

    var event: Event
}

/** Use `Slider.Root<SliderSingleRootProps>` for a scalar or [Slider.RangeRoot] for an array. */
sealed external interface SliderRootProps : SliderRootCommonProps

@PublishedApi
internal external interface SliderRangeRootInternalProps : SliderRootProps, SliderRangeRootProps
