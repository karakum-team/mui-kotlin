// Automatically generated - do not modify!

package baseui

import react.Ref
import react.dom.events.FocusEventHandler
import react.dom.events.KeyboardEventHandler
import web.html.HTMLInputElement

external interface SliderThumbProps :
    BaseUiDivProps {
    /**
     * Whether the thumb should ignore user interaction.
     * @default false
     */
    var disabled: Boolean?

    /**
     * A string value forwarded to the [`aria-valuetext`](https://developer.mozilla.org/en-US/docs/Web/Accessibility/ARIA/Reference/Attributes/aria-valuetext) attribute of the `input`.
     * Ignored when `getAriaValueText` is provided.
     */
    override var ariaValueText: String?

    /**
     * A function which returns a string value for the [`aria-label`](https://developer.mozilla.org/en-US/docs/Web/Accessibility/ARIA/Reference/Attributes/aria-label) attribute of the `input`.
     */
    var getAriaLabel: ((index: Int) -> String)?

    /**
     * A function which returns a string value for the [`aria-valuetext`](https://developer.mozilla.org/en-US/docs/Web/Accessibility/ARIA/Reference/Attributes/aria-valuetext) attribute of the `input`.
     * This is important for screen reader users.
     */
    var getAriaValueText: ((formattedValue: String, value: Double, index: Int) -> String)?

    /**
     * The index of the thumb which corresponds to the index of its value in the
     * `value` or `defaultValue` array.
     * This prop is required to support server-side rendering for range sliders
     * with multiple thumbs.
     * @example
     * ```tsx
     * <Slider.Root value={[10, 20]}>
     *   <Slider.Thumb index={0} />
     *   <Slider.Thumb index={1} />
     * </Slider.Root>
     * ```
     */
    var index: Int?

    /**
     * A ref to access the nested input element.
     */
    var inputRef: Ref<HTMLInputElement>?

    /**
     * A blur handler forwarded to the `input`.
     */
    @Suppress("VAR_TYPE_MISMATCH_ON_OVERRIDE")
    override var onBlur: FocusEventHandler<HTMLInputElement>?

    /**
     * A focus handler forwarded to the `input`.
     */
    @Suppress("VAR_TYPE_MISMATCH_ON_OVERRIDE")
    override var onFocus: FocusEventHandler<HTMLInputElement>?

    /**
     * A keydown handler forwarded to the `input`.
     */
    @Suppress("VAR_TYPE_MISMATCH_ON_OVERRIDE")
    override var onKeyDown: KeyboardEventHandler<HTMLInputElement>?

    /**
     * Optional tab index attribute forwarded to the `input`.
     */
    override var tabIndex: Int?
}

external interface ThumbMetadata {
    var inputId: String?
}

external interface SliderThumbState : SliderRootState
