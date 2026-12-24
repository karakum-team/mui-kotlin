// Automatically generated - do not modify!

package baseui

external interface MeterRootProps :
    BaseUiDivProps {
    /**
     * A string value that provides a user-friendly name for `aria-valuenow`, the current value of the meter.
     */
    override var ariaValueText: String?

    /**
     * Options to format the value.
     */
    var format: Any? /* Intl.NumberFormatOptions */

    /**
     * A function that returns a string value that provides a human-readable text alternative for `aria-valuenow`, the current value of the meter.
     */
    var getAriaValueText: ((formattedValue: String, value: Double) -> String)?

    /**
     * The locale used by `Intl.NumberFormat` when formatting the value.
     * Defaults to the user's runtime locale.
     */
    var locale: Any? /* Intl.LocalesArgument */

    /**
     * The maximum value
     * @default 100
     */
    var max: Double?

    /**
     * The minimum value
     * @default 0
     */
    var min: Double?

    /**
     * The current value.
     */
    var value: Double
}

external interface MeterRootState
