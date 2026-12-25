// Automatically generated - do not modify!

package mui.material

import js.reflect.unsafeCast
import kotlinx.js.JsPlainObject
import react.Props
import react.dom.events.SyntheticEvent
import seskar.js.JsRawValue
import seskar.js.JsValue
import web.cssom.ClassName

sealed /* union */
external interface AutocompleteChangeReason {
    companion object {
        @JsValue("createOption")
        val createOption: AutocompleteChangeReason

        @JsValue("selectOption")
        val selectOption: AutocompleteChangeReason

        @JsValue("removeOption")
        val removeOption: AutocompleteChangeReason

        @JsValue("clear")
        val clear: AutocompleteChangeReason

        @JsValue("blur")
        val blur: AutocompleteChangeReason
    }
}

sealed /* union */
external interface AutocompleteCloseReason {
    companion object {
        @JsValue("createOption")
        val createOption: AutocompleteCloseReason

        @JsValue("toggleInput")
        val toggleInput: AutocompleteCloseReason

        @JsValue("escape")
        val escape: AutocompleteCloseReason

        @JsValue("selectOption")
        val selectOption: AutocompleteCloseReason

        @JsValue("removeOption")
        val removeOption: AutocompleteCloseReason

        @JsValue("blur")
        val blur: AutocompleteCloseReason
    }
}

sealed /* union */
external interface AutocompleteHighlightChangeReason {
    companion object {
        @JsValue("keyboard")
        val keyboard: AutocompleteHighlightChangeReason

        @JsValue("mouse")
        val mouse: AutocompleteHighlightChangeReason

        @JsValue("touch")
        val touch: AutocompleteHighlightChangeReason
    }
}

sealed /* union */
external interface AutocompleteInputChangeReason {
    companion object {
        @JsValue("input")
        val input: AutocompleteInputChangeReason

        @JsValue("reset")
        val reset: AutocompleteInputChangeReason

        @JsValue("clear")
        val clear: AutocompleteInputChangeReason

        @JsValue("blur")
        val blur: AutocompleteInputChangeReason

        @JsValue("selectOption")
        val selectOption: AutocompleteInputChangeReason

        @JsValue("removeOption")
        val removeOption: AutocompleteInputChangeReason

        @JsValue("createOption")
        val createOption: AutocompleteInputChangeReason
    }
}

sealed /* union */
external interface AutocompleteBlurOnSelect {
    companion object {
        @JsValue("touch")
        val touch: AutocompleteBlurOnSelect

        @JsValue("mouse")
        val mouse: AutocompleteBlurOnSelect

        @JsRawValue("true")
        val `true`: AutocompleteBlurOnSelect

        @JsRawValue("false")
        val `false`: AutocompleteBlurOnSelect
    }
}

/**
 * A unique primitive selected by `getOptionValue`. Use a number or Boolean when free-solo mode
 * reserves strings for text entered by the user.
 */
sealed /* union */
external interface AutocompleteMappedValue

inline fun AutocompleteMappedValue(value: String): AutocompleteMappedValue = unsafeCast(value)
inline fun AutocompleteMappedValue(value: Int): AutocompleteMappedValue = unsafeCast(value)
inline fun AutocompleteMappedValue(value: Double): AutocompleteMappedValue = unsafeCast(value)
inline fun AutocompleteMappedValue(value: Boolean): AutocompleteMappedValue = unsafeCast(value)

sealed external interface AutocompleteRenderValueGetItemProps {
    /** Gets the props of the sole selected item in single-selection mode. */
    operator fun invoke(): AutocompleteRenderValueItemProps

    /** In multiple-selection mode, pass the selected item's index. */
    operator fun invoke(args: AutocompleteRenderValueItemPropsArgs): AutocompleteRenderValueItemProps
}

@JsPlainObject
external interface AutocompleteRenderValueItemPropsArgs {
    val index: Int?
}

/** The React `key` is provided in multiple-selection mode. */
external interface AutocompleteRenderValueItemProps : Props {
    val className: ClassName
    val disabled: Boolean

    @JsName("data-item-index")
    val dataItemIndex: Int
    val tabIndex: Int
    val onDelete: ((event: SyntheticEvent<*, *>) -> Unit)?
}
