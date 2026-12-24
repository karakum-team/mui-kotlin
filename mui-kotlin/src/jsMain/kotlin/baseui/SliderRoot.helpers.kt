// Automatically generated - do not modify!

package baseui

import react.ReactElement
import react.create

/** Base UI chooses the mode from the controlled value, or the initial default when uncontrolled. */
@PublishedApi
internal fun SliderRangeRootProps.requireRangeValue() {
    val initial: Any? = if (value === kotlin.js.undefined) defaultValue else value
    require(initial is Array<*>) { "Slider.RangeRoot requires an array value or defaultValue" }
}

/** Set value or defaultValue to an array with one value per thumb. Change the React key when switching Slider modes. */
context(builder: react.ChildrenBuilder)
inline fun Slider.RangeRoot(crossinline block: SliderRangeRootProps.() -> Unit) {
    with(builder) {
        Root<SliderRangeRootInternalProps> {
            block()
            requireRangeValue()
        }
    }
}

/** Create a range element with the same initialization check as [Slider.RangeRoot]. Change the React key when switching modes. */
fun Slider.createRangeRoot(
    block: SliderRangeRootProps.() -> Unit,
): ReactElement<out SliderRangeRootProps> =
    Root.create<SliderRangeRootInternalProps> {
        block()
        requireRangeValue()
    }
