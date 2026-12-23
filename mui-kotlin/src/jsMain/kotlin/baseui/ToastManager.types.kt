// Automatically generated - do not modify!

package baseui

import js.promise.Promise
import js.reflect.unsafeCast
import seskar.js.JsValue

sealed external interface ToastManagerClose {
    /** Close all toasts. */
    operator fun invoke()
    operator fun invoke(id: String)
}

/** An ID can refer to any toast in the manager. An updater therefore reads the manager's full Data type. */
sealed external interface ToastManagerUpdate<Data : Any> {
    operator fun invoke(id: String, updates: ToastManagerUpdateOptions<Data>)
    operator fun invoke(id: String, updates: (prevToast: ToastObject<Data>) -> ToastManagerUpdateOptions<Data>)
}

/**
 * Show a loading toast and update it on settlement. The returned promise still rejects on failure.
 * Without a subscribed Provider, an external manager returns the original promise and skips the handlers.
 */
sealed external interface ToastManagerPromise<Data : Any> {
    operator fun <Value> invoke(
        promise: Promise<Value>,
        options: ToastManagerPromiseOptions<Value, Data>,
    ): Promise<Value>
}

/** A static message or a synchronous function of the result or rejection reason. */
sealed /* union */
external interface ToastPromiseHandler<in Input, out Data : Any>

inline fun <Input, Data : Any> ToastPromiseHandler(
    noinline block: (Input) -> ToastMessage<Data>,
): ToastPromiseHandler<Input, Data> =
    unsafeCast(block)

/** A description or an update object, usable in all three promise phases. */
sealed /* union */
external interface ToastMessage<out Data : Any> : ToastPromiseHandler<Any?, Data>

inline fun ToastMessage(value: String): ToastMessage<Nothing> =
    unsafeCast(value)

inline fun <Data : Any> ToastMessage(value: ToastManagerUpdateOptions<Data>): ToastMessage<Data> =
    unsafeCast(value)

sealed /* union */
external interface ToastTransitionStatus {
    companion object {
        @JsValue("starting")
        val starting: ToastTransitionStatus

        @JsValue("ending")
        val ending: ToastTransitionStatus
    }
}
