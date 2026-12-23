// Automatically generated - do not modify!

package baseui

import js.array.ReadonlyArray
import js.errors.JsErrorLike
import kotlinx.js.JsPlainObject
import react.ReactNode
import react.RefObject
import react.dom.html.ButtonHTMLAttributes
import web.html.HTMLButtonElement
import web.html.HTMLElement

@JsPlainObject
external interface ToastObject<out Data : Any> {
    /**
     * The unique identifier for the toast.
     */
    val id: String

    /**
     * The ref for the toast.
     */
    val ref: RefObject<HTMLElement>?

    /**
     * The title of the toast.
     */
    val title: ReactNode?

    /**
     * The type of the toast. Used to conditionally style the toast,
     * including conditionally rendering elements based on the type.
     */
    val type: String?

    /**
     * The description of the toast.
     */
    val description: ReactNode?

    /**
     * The amount of time (in ms) before the toast is auto dismissed.
     * A value of `0` will prevent the toast from being dismissed automatically.
     * @default 5000
     */
    val timeout: Int?

    /**
     * The priority of the toast.
     * - `low` - The toast will be announced politely.
     * - `high` - The toast will be announced urgently.
     * @default 'low'
     */
    val priority: UseToastManagerPriority?

    /**
     * The transition status of the toast.
     */
    val transitionStatus: ToastTransitionStatus?

    /**
     * A counter that increments whenever the toast is updated or upserted.
     */
    val updateKey: Int?

    /**
     * Determines if the toast was limited because the toast limit was exceeded.
     */
    val limited: Boolean?

    /**
     * The height of the toast.
     */
    val height: Double?

    /**
     * Callback function to be called when the toast is closed.
     */
    val onClose: (() -> Unit)?

    /**
     * Callback function to be called when the toast is removed from the list after any animations are complete when closed.
     */
    val onRemove: (() -> Unit)?

    /**
     * The props for the action button.
     * The Kotlin button attributes also expose ref, which ComponentPropsWithoutRef excludes.
     */
    val actionProps: ButtonHTMLAttributes<HTMLButtonElement>?

    /**
     * The props forwarded to the toast positioner element when rendering anchored toasts.
     */
    val positionerProps: ToastManagerPositionerProps?

    /**
     * Custom data for the toast.
     */
    val data: Data?
}

@JsPlainObject
external interface ToastManagerAddOptions<out Data : Any> {
    /**
     * The unique identifier for the toast. Adding a toast with an existing ID
     * updates it in place and refreshes its auto-dismiss timer.
     */
    val id: String?

    /**
     * The title of the toast.
     */
    val title: ReactNode?

    /**
     * The type of the toast. Used to conditionally style the toast,
     * including conditionally rendering elements based on the type.
     */
    val type: String?

    /**
     * The description of the toast.
     */
    val description: ReactNode?

    /**
     * The amount of time (in ms) before the toast is auto dismissed.
     * A value of `0` will prevent the toast from being dismissed automatically.
     * @default 5000
     */
    val timeout: Int?

    /**
     * The priority of the toast.
     * - `low` - The toast will be announced politely.
     * - `high` - The toast will be announced urgently.
     * @default 'low'
     */
    val priority: UseToastManagerPriority?

    /**
     * The transition status of the toast.
     */
    val transitionStatus: ToastTransitionStatus?

    /**
     * Callback function to be called when the toast is closed.
     */
    val onClose: (() -> Unit)?

    /**
     * Callback function to be called when the toast is removed from the list after any animations are complete when closed.
     */
    val onRemove: (() -> Unit)?

    /**
     * The props for the action button.
     * The Kotlin button attributes also expose ref, which ComponentPropsWithoutRef excludes.
     */
    val actionProps: ButtonHTMLAttributes<HTMLButtonElement>?

    /**
     * The props forwarded to the toast positioner element when rendering anchored toasts.
     */
    val positionerProps: ToastManagerPositionerProps?

    /**
     * Custom data for the toast.
     */
    val data: Data?
}

@JsPlainObject
external interface ToastManagerUpdateOptions<out Data : Any> {
    /**
     * The title of the toast.
     */
    val title: ReactNode?

    /**
     * The type of the toast. Used to conditionally style the toast,
     * including conditionally rendering elements based on the type.
     */
    val type: String?

    /**
     * The description of the toast.
     */
    val description: ReactNode?

    /**
     * The amount of time (in ms) before the toast is auto dismissed.
     * A value of `0` will prevent the toast from being dismissed automatically.
     * @default 5000
     */
    val timeout: Int?

    /**
     * The priority of the toast.
     * - `low` - The toast will be announced politely.
     * - `high` - The toast will be announced urgently.
     * @default 'low'
     */
    val priority: UseToastManagerPriority?

    /**
     * Callback function to be called when the toast is closed.
     */
    val onClose: (() -> Unit)?

    /**
     * Callback function to be called when the toast is removed from the list after any animations are complete when closed.
     */
    val onRemove: (() -> Unit)?

    /**
     * The props for the action button.
     * The Kotlin button attributes also expose ref, which ComponentPropsWithoutRef excludes.
     */
    val actionProps: ButtonHTMLAttributes<HTMLButtonElement>?

    /**
     * The props forwarded to the toast positioner element when rendering anchored toasts.
     */
    val positionerProps: ToastManagerPositionerProps?

    /**
     * Custom data for the toast.
     */
    val data: Data?
}

/** Use the same Data type as the manager connected to the surrounding Toast.Provider. */
@JsPlainObject
external interface UseToastManagerReturnValue<Data : Any> {
    val toasts: ReadonlyArray<ToastObject<Data>>

    val add: (options: ToastManagerAddOptions<Data>) -> String
    val close: ToastManagerClose
    val update: ToastManagerUpdate<Data>
    val promise: ToastManagerPromise<Data>
}

@JsPlainObject
external interface ToastManagerPromiseOptions<in Value, out Data : Any> {
    val loading: ToastMessage<Data>
    val success: ToastPromiseHandler<Value, Data>
    val error: ToastPromiseHandler<JsErrorLike?, Data>
}
