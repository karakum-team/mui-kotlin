// Automatically generated - do not modify!

package baseui

external interface ProgressRootProps :
    BaseUiDivProps {
    /**
     * A string value that provides a user-friendly name for `aria-valuenow`, the current value of the progress bar.
     */
    override var ariaValueText: String?

    /**
     * Options to format the value.
     */
    var format: Any? /* Intl.NumberFormatOptions */

    /**
     * Accepts a function which returns a string value that provides a human-readable text alternative for the current value of the progress bar.
     */
    var getAriaValueText: ((formattedValue: String, value: Double?) -> String)?

    /**
     * The locale used by `Intl.NumberFormat` when formatting the value.
     * Defaults to the user's runtime locale.
     */
    var locale: Any? /* Intl.LocalesArgument */

    /**
     * The maximum value.
     * @default 100
     */
    var max: Double?

    /**
     * The minimum value.
     * @default 0
     */
    var min: Double?

    /**
     * The current value. The component is indeterminate when value is `null`.
     */
    var value: Double?
}

external interface ProgressRootState {
    /**
     * The current status.
     */
    var status: ProgressStatus
}
