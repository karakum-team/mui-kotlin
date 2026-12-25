// Automatically generated - do not modify!

@file:JsModule("@mui/material/Autocomplete")

package mui.material

import js.array.ReadonlyArray
import kotlinx.js.JsPlainObject
import mui.material.styles.Theme
import mui.system.PropsWithSx
import mui.system.StandardProps
import mui.system.SxProps
import mui.system.Union
import react.*
import react.dom.events.SyntheticEvent
import react.dom.html.HTMLAttributes
import web.dom.ElementId
import web.html.HTMLDivElement
import web.html.HTMLElement
import web.html.HTMLLIElement

external interface AutocompleteProps<Value> :
    UseAutocompleteProps<Value>,
    StandardProps,
    HTMLAttributes<HTMLDivElement>,
    PropsWithSx {
    /**
     * Override or extend the styles applied to the component.
     */
    var classes: AutocompleteClasses?

    /**
     * The icon to display in place of the default clear icon.
     * @default <ClearIcon fontSize="small" />
     */
    var clearIcon: ReactNode?

    /**
     * Override the default text for the *clear* icon button.
     *
     * For localization purposes, you can use the provided [translations](https://mui.com/material-ui/guides/localization/).
     * @default 'Clear'
     */
    var clearText: String?

    /**
     * Override the default text for the *close popup* icon button.
     *
     * For localization purposes, you can use the provided [translations](https://mui.com/material-ui/guides/localization/).
     * @default 'Close'
     */
    var closeText: String?

    /**
     * If `true`, the component is disabled.
     * @default false
     */
    override var disabled: Boolean?

    /**
     * If `true`, the `Popper` content will be under the DOM hierarchy of the parent component.
     * @default false
     */
    var disablePortal: Boolean?

    /**
     * Force the visibility display of the popup icon.
     * @default 'auto'
     */
    var forcePopupIcon: Any? /* true | false | 'auto' */

    /**
     * If `true`, the input takes up the full width of its container.
     *
     * `Autocomplete` treats `undefined` and `false` differently.
     * If `undefined`, the inner input takes up the full width of its container.
     * If `false`, the inner input is restricted to its intrinsic width.
     * @default false
     */
    var fullWidth: Boolean?

    /**
     * The label to display when the tags are truncated (`limitTags`).
     *
     * @param {number} more The number of truncated tags.
     * @returns {ReactNode}
     * @default (more) => `+${more}`
     */
    var getLimitTagsText: ((more: Int) -> ReactNode)?

    /**
     * If `true`, the component is in a loading state.
     * This shows the `loadingText` in place of suggestions (only if there are no suggestions to show, for example `options` are empty).
     * @default false
     */
    var loading: Boolean?

    /**
     * Text to display when in a loading state.
     *
     * For localization purposes, you can use the provided [translations](https://mui.com/material-ui/guides/localization/).
     * @default 'Loading…'
     */
    var loadingText: ReactNode?

    /**
     * The maximum number of tags that will be visible when not focused.
     * Set `-1` to disable the limit.
     * @default -1
     */
    var limitTags: Int?

    /**
     * Text to display when there are no options.
     *
     * For localization purposes, you can use the provided [translations](https://mui.com/material-ui/guides/localization/).
     * @default 'No options'
     */
    var noOptionsText: ReactNode?

    /**
     * Callback fired when a key is pressed.
     * Set `event.defaultMuiPrevented` to `true` to skip the default keyboard handling of the component.
     * @param {React.KeyboardEvent} event The event source of the callback.
     */
    override var onKeyDown: ((event: react.dom.events.KeyboardEvent<HTMLDivElement>) -> Unit)?

    /**
     * Override the default text for the *open popup* icon button.
     *
     * For localization purposes, you can use the provided [translations](https://mui.com/material-ui/guides/localization/).
     * @default 'Open'
     */
    var openText: String?

    /**
     * The icon to display in place of the default popup icon.
     * @default <ArrowDropDownIcon />
     */
    var popupIcon: ReactNode?

    /**
     * If `true`, the component becomes readonly. It is also supported for multiple tags where the tag cannot be deleted.
     * @default false
     */
    override var readOnly: Boolean?

    /**
     * Render the group.
     *
     * @param {AutocompleteRenderGroupParams} params The group to render.
     * @returns {ReactNode}
     */
    var renderGroup: ((params: AutocompleteRenderGroupParams) -> ReactNode)?

    /**
     * Render the input.
     *
     * **Note:** The `renderInput` prop must return a `TextField` component or a compatible custom component
     * that correctly forwards `InputProps.ref` and spreads `inputProps`. This ensures proper integration
     * with the Autocomplete's internal logic (e.g., focus management and keyboard navigation).
     *
     * Avoid using components like `DatePicker` or `Select` directly, as they may not forward the required props,
     * leading to runtime errors or unexpected behavior.
     *
     * @param {object} params
     * @returns {ReactNode}
     */
    var renderInput: (params: AutocompleteRenderInputParams) -> ReactNode

    /**
     * Render the option, use `getOptionLabel` by default.
     *
     * @param {object} props The props to apply on the li element.
     * @param {Value} option The option to render.
     * @param {object} state The state of each option.
     * @param {object} ownerState The state of the Autocomplete component.
     * @returns {ReactNode}
     */
    var renderOption: ((props: HTMLAttributes<HTMLLIElement>, option: Value, state: AutocompleteRenderOptionState, ownerState: AutocompleteOwnerState<Value>) -> ReactNode)?

    /**
     * Renders the selected value(s) as rich content in the input for both single and multiple selections.
     *
     * @param {AutocompleteRenderValue<Value|MappedValue, Multiple, FreeSolo>} value The `value` provided to the component.
     * When `getOptionValue` is provided, this contains mapped values.
     * @param {function} getItemProps The value item props.
     * @param {object} ownerState The state of the Autocomplete component.
     * @returns {ReactNode}
     */
    var renderValue: ((value: Any, getItemProps: AutocompleteRenderValueGetItemProps, ownerState: AutocompleteOwnerState<Value>) -> ReactNode)?

    /**
     * The size of the component.
     * @default 'medium'
     */
    var size: BaseSize?

    /**
     * The system prop that allows defining system overrides as well as additional CSS styles.
     */
    override var sx: SxProps<Theme>?
}

external interface AutocompleteOwnerState<Value> : AutocompleteProps<Value> {
    var expanded: Boolean

    var focused: Boolean

    var hasClearIcon: Boolean

    var hasPopupIcon: Boolean

    var inputFocused: Boolean

    var popupOpen: Boolean
}

@JsPlainObject
external interface AutocompleteRenderOptionState {
    val inputValue: String

    val index: Int

    val selected: Boolean
}

external interface AutocompleteRenderGroupParams : PropsWithChildren {
    override var key: Key? /* Key */

    var group: String

    override var children: ReactNode?
}

external interface AutocompleteRenderInputParams : Props {
    var id: ElementId?

    var disabled: Boolean

    var fullWidth: Boolean

    var size: Union /* 'small' */

    var slotProps: SlotProps

    interface SlotProps {
        var inputLabel: Props? /* ReturnType<ReturnType<typeof useAutocomplete>['getInputLabelProps']> */
        var input: Any?
        var htmlInput: Props? /* ReturnType<ReturnType<typeof useAutocomplete>['getInputProps']> */
    }
}

external interface AutocompleteSlots {
    /**
     * The component that renders the root.
     * @default 'div'
     */
    var root: ElementType<*>

    /**
     * The component used to render the selected values when `multiple` is `true`.
     * @default Chip
     */
    var chip: ComponentType<ChipProps>

    /**
     * The component used to render the clear indicator element.
     * @default IconButton
     */
    var clearIndicator: ComponentType<*>

    /**
     * The component used to render the popup indicator element.
     * @default IconButton
     */
    var popupIndicator: ComponentType<*>

    /**
     * The component used to render the listbox.
     * @default 'ul'
     */
    var listbox: ComponentType<*>

    /**
     * The component used to render the status message container.
     * @default 'div'
     */
    var status: ElementType<*>

    /**
     * The component used to render the body of the popup.
     * @default Paper
     */
    var paper: ComponentType<*>

    /**
     * The component used to position the popup.
     * @default Popper
     */
    var popper: ComponentType<*>
}

external interface UseAutocompleteProps<Value> : Props {
    /**
     * @internal The prefix of the state class name, temporary for Joy UI
     * @default 'Mui'
     */
    var unstable_classNamePrefix: String?

    /**
     * @internal
     * Temporary for Joy UI because the parent listbox is the document object
     * TODO v6: Normalize the logic and remove this param.
     */
    var unstable_isActiveElementInListbox: ((listbox: RefObject<HTMLElement>) -> Boolean)?

    /**
     * If `true`, the portion of the selected suggestion that the user hasn't typed,
     * known as the completion string, appears inline after the input cursor in the textbox.
     * The inline completion string is visually highlighted and has a selected state.
     * @default false
     */
    var autoComplete: Boolean?

    /**
     * If `true`, the first option is automatically highlighted.
     * @default false
     */
    var autoHighlight: Boolean?

    /**
     * If `true`, the value is updated when the input loses focus under one of these conditions:
     *
     * - An option highlighted via keyboard navigation or `autoHighlight` is selected.
     *   Hover and touch highlights are ignored.
     * - Otherwise, in `freeSolo` mode, the typed text becomes the value.
     * @default false
     */
    var autoSelect: Boolean?

    /**
     * Control if the input should be blurred when an option is selected:
     *
     * - `false` the input is not blurred.
     * - `true` the input is always blurred.
     * - `touch` the input is blurred after a touch event.
     * - `mouse` the input is blurred after a mouse event.
     * @default false
     */
    var blurOnSelect: AutocompleteBlurOnSelect?

    /**
     * If `true`, the input's text is cleared on blur if no value is selected.
     *
     * Set it to `true` if you want to help the user enter a new value.
     * Set it to `false` if you want to help the user resume their search.
     * @default !props.freeSolo
     */
    var clearOnBlur: Boolean?

    /**
     * If `true`, clear all values when the user presses escape and the popup is closed.
     * @default false
     */
    var clearOnEscape: Boolean?

    /**
     * The component name that is using this hook. Used for warnings.
     */
    var componentName: String?

    /**
     * The default value. Use when the component is not controlled.
     * @default props.multiple ? [] : null
     */
    var defaultValue: Any?

    /**
     * If `true`, the input can't be cleared.
     * @default false
     */
    var disableClearable: Boolean?

    /**
     * If `true`, the popup won't close when a value is selected.
     * @default false
     */
    var disableCloseOnSelect: Boolean?

    /**
     * If `true`, the component is disabled.
     * @default false
     */
    var disabled: Boolean?

    /**
     * If `true`, will allow focus on disabled items.
     * @default false
     */
    var disabledItemsFocusable: Boolean?

    /**
     * If `true`, the list box in the popup will not wrap focus.
     * @default false
     */
    var disableListWrap: Boolean?

    /**
     * A function that determines the filtered options to be rendered on search.
     *
     * @default createFilterOptions()
     * @param {Value[]} options The options to render.
     * @param {object} state The state of the component.
     * @returns {Value[]}
     */
    var filterOptions: ((options: ReadonlyArray<Value>, state: FilterOptionsState<Value>) -> ReadonlyArray<Value>)?

    /**
     * If `true`, hide the selected options from the list box.
     * @default false
     */
    var filterSelectedOptions: Boolean?

    /**
     * If `true`, the Autocomplete is free solo, meaning that the user input is not bound to provided options.
     * @default false
     */
    var freeSolo: Boolean?

    /**
     * Used to determine the disabled state for a given option.
     *
     * @param {Value} option The option to test.
     * @template Value The option shape. Will be the same shape as an item of the options.
     * @returns {boolean}
     */
    var getOptionDisabled: ((option: Value) -> Boolean)?

    /**
     * Used to determine the key for a given option.
     * This can be useful when the labels of options are not unique (since labels are used as keys by default).
     *
     * @param {Value} option The option to get the key for.
     * @returns {string | number}
     */
    var getOptionKey: ((option: Value) -> Any /* String | Number */)?

    /**
     * Used to determine the selected value for a given option.
     *
     * When provided, the `value`, `defaultValue`, and `onChange` value use the returned type instead
     * of the option type. The returned value must be a unique, non-null primitive.
     * When `freeSolo` is enabled, it must not return a string because strings are reserved for
     * free-solo values.
     *
     * @param {Value} option The option to get the value for.
     * @returns {MappedValue}
     */
    var getOptionValue: ((option: Value) -> AutocompleteMappedValue)?

    /**
     * Used to determine the string value for a given option.
     * It's used to fill the input (and the list box options if `renderOption` is not provided).
     *
     * If used in free solo mode, it must accept both the type of the options and a string.
     *
     * @param {Value|string} option
     * @returns {string}
     * @default (option) => option.label ?? option
     */
    var getOptionLabel: ((option: Value) -> String)?

    /**
     * If provided, the options will be grouped under the returned string.
     * The groupBy value is also used as the text for group headings when `renderGroup` is not provided.
     *
     * @param {Value} option The Autocomplete option.
     * @returns {string}
     */
    var groupBy: ((option: Value) -> String)?

    /**
     * If `true`, the component handles the "Home" and "End" keys when the popup is open.
     * It should move focus to the first option and last option, respectively.
     * @default !props.freeSolo
     */
    var handleHomeEndKeys: Boolean?

    /**
     * This prop is used to help implement the accessibility logic.
     * If you don't provide an id it will fall back to a randomly generated one.
     */
    var id: ElementId?

    /**
     * If `true`, the highlight can move to the input.
     * @default false
     */
    var includeInputInList: Boolean?

    /**
     * The input value.
     */
    var inputValue: String?

    /**
     * Used to determine if the option represents the given value.
     * Uses strict equality against the option by default, or against the value returned by
     * `getOptionValue` when that prop is provided.
     * ⚠️ Both arguments need to be handled, an option can only match with one value.
     *
     * @param {Value} option The option to test.
     * @param {Value|MappedValue|string} value The selected value to test against. When `getOptionValue` is
     * provided, this is the value returned by `getOptionValue` (or a free-solo string).
     * @returns {boolean}
     * The selection can be an original option, a mapped primitive or free-solo text.
     */
    var isOptionEqualToValue: ((option: Value, value: Any?) -> Boolean)?

    /**
     * If `true`, `value` must be an array and the menu will support multiple selections.
     * @default false
     */
    var multiple: Boolean?

    /**
     * Callback fired when the value changes.
     *
     * @param {React.SyntheticEvent} event The event source of the callback.
     * @param {Value|MappedValue|Array<Value|MappedValue>} value The new selected value of the component. When `getOptionValue` is
     * provided, this contains the value(s) returned by `getOptionValue`.
     * @param {string} reason One of "createOption", "selectOption", "removeOption", "blur" or "clear".
     * @param {string} [details]
     */
    var onChange: ((event: SyntheticEvent<*, *>, value: Any?, reason: AutocompleteChangeReason, details: AutocompleteChangeDetails<Value>?) -> Unit)?

    /**
     * Callback fired when the popup requests to be closed.
     * Use in controlled mode (see open).
     *
     * @param {React.SyntheticEvent} event The event source of the callback.
     * @param {string} reason Can be: `"toggleInput"`, `"escape"`, `"selectOption"`, `"removeOption"`, `"createOption"`, `"blur"`.
     */
    var onClose: ((event: SyntheticEvent<*, *>, reason: AutocompleteCloseReason) -> Unit)?

    /**
     * Callback fired when the highlight option changes.
     *
     * @param {React.SyntheticEvent} event The event source of the callback.
     * @param {Value} option The highlighted option.
     * @param {string} reason Can be: `"keyboard"`, `"mouse"`, `"touch"`.
     */
    var onHighlightChange: ((event: SyntheticEvent<*, *>, option: Value?, reason: AutocompleteHighlightChangeReason) -> Unit)?

    /**
     * Callback fired when the input value changes.
     *
     * @param {React.SyntheticEvent | null} event The event source of the callback, or `null` when the input value is reset programmatically.
     * @param {string} value The new value of the text input.
     * @param {string} reason Can be: `"input"` (user input), `"reset"` (programmatic change), `"clear"`, `"blur"`, `"selectOption"`, `"removeOption"`, `"createOption"`
     */
    var onInputChange: ((event: SyntheticEvent<*, *>?, value: String, reason: AutocompleteInputChangeReason) -> Unit)?

    /**
     * Callback fired when the popup requests to be opened.
     * Use in controlled mode (see open).
     *
     * @param {React.SyntheticEvent} event The event source of the callback.
     */
    var onOpen: ((event: SyntheticEvent<*, *>) -> Unit)?

    /**
     * If `true`, the component is shown.
     */
    var open: Boolean?

    /**
     * If `true`, the popup will open on input focus.
     * @default false
     */
    var openOnFocus: Boolean?

    /**
     * A list of options that will be shown in the Autocomplete.
     */
    var options: ReadonlyArray<Value>

    /**
     * If `true`, the component becomes readonly. It is also supported for multiple tags where the tag cannot be deleted.
     * @default false
     */
    var readOnly: Boolean?

    /**
     * If `true`, clears an option highlighted by mouse movement when the mouse leaves the listbox.
     * This behavior will be enabled by default in the next major version.
     * @default false
     */
    var resetHighlightOnMouseLeave: Boolean?

    /**
     * If `true`, the input's text is selected on focus.
     * It helps the user clear the selected value.
     * @default !props.freeSolo
     */
    var selectOnFocus: Boolean?

    /**
     * The value of the autocomplete.
     *
     * Without `getOptionValue`, the value must have reference equality with the option in order to
     * be selected. When `getOptionValue` is provided, its returned value is used instead.
     * You can customize the equality behavior with the `isOptionEqualToValue` prop.
     */
    var value: Any?
}

@JsPlainObject
external interface FilterOptionsState<Value> {
    val inputValue: String

    val getOptionLabel: (option: Value) -> String
}

@JsPlainObject
external interface AutocompleteChangeDetails<Value> {
    val option: Value
}

/**
 *
 * Demos:
 *
 * - [Autocomplete](https://mui.com/material-ui/react-autocomplete/)
 *
 * API:
 *
 * - [Autocomplete API](https://mui.com/material-ui/api/autocomplete/)
 */
@JsName("default")
external val Autocomplete: FC<AutocompleteProps<*>>
