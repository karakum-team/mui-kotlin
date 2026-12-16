// Automatically generated - do not modify!

package baseui

import js.array.ReadonlyArray
import js.objects.ReadonlyRecord
import js.promise.PromiseResult
import js.reflect.unsafeCast
import kotlinx.js.JsPlainObject
import react.RefObject
import seskar.js.JsValue
import web.events.Event

/** Values collected from named fields. A caller's external interface may extend this record. */
typealias FormValues = ReadonlyRecord<String, Any?>

/** External errors keyed by the corresponding Field.Root name. */
typealias FormErrors = ReadonlyRecord<String, FormError>

/** One or more validation messages, preserving the JavaScript string or array. */
sealed /* union */
external interface FormError

inline fun FormError(value: String): FormError =
    unsafeCast(value)

inline fun FormError(value: ReadonlyArray<String>): FormError =
    unsafeCast(value)

/**
 * Return null for success, a message factory result for a synchronous error, or a Promise<FormError?>.
 * A pending asynchronous result does not block form submission.
 */
typealias FieldValidationResult = PromiseResult<FormError?>

inline fun FieldValidationResult(value: String): FieldValidationResult =
    PromiseResult(FormError(value))

inline fun FieldValidationResult(value: ReadonlyArray<String>): FieldValidationResult =
    PromiseResult(FormError(value))

/**
 * A native form with consolidated validation. Values describes the expected field names and values;
 * Kotlin cannot verify that the mounted fields match this interface. The default receiver is FormValues.
 */
external interface FormProps<Values : FormValues> : BaseUiFormProps {
    /** A Field.Root validationMode takes precedence. The default is onSubmit. */
    var validationMode: FormValidationMode?

    /** External errors keyed by Field.Root name; cleared when the corresponding field changes. */
    var errors: FormErrors?

    /** Called after synchronous validation succeeds, with the native submit default prevented. */
    var onFormSubmit: ((values: Values, details: FormSubmitEventDetails) -> Unit)?
    var actionsRef: RefObject<FormActions>?
}

external interface FormActions {
    /** Validate all fields, or only the named field. */
    fun validate(fieldName: String = definedExternally)
}

@JsPlainObject
external interface FormState

/** Generic submit details have no cancellation methods. */
@JsPlainObject
external interface FormSubmitEventDetails {
    val event: Event
    val reason: FormSubmitEventReason
}

sealed /* union */
external interface FormSubmitEventReason {
    companion object {
        @JsValue("none")
        val none: FormSubmitEventReason
    }
}

sealed /* union */
external interface FormValidationMode {
    companion object {
        @JsValue("onSubmit")
        val onSubmit: FormValidationMode

        @JsValue("onBlur")
        val onBlur: FormValidationMode

        @JsValue("onChange")
        val onChange: FormValidationMode
    }
}
