// Automatically generated - do not modify!

package baseui

import kotlinx.js.JsPlainObject

/**
 * Use an object type for Data and pass the same type to Toast.useToastManager.
 * React context cannot check that both entry points agree.
 */
@JsPlainObject
external interface ToastManager<Data : Any> {
    @JsName(" subscribe")
    val subscribe: (listener: (data: ToastManagerEvent) -> Unit) -> () -> Unit

    val add: (options: ToastManagerAddOptions<Data>) -> String
    val close: ToastManagerClose
    val update: ToastManagerUpdate<Data>
    val promise: ToastManagerPromise<Data>
}

@JsPlainObject
external interface ToastManagerEvent {
    val action: CreateToastManagerAction

    /** The event payload depends on the action and can include control callbacks. */
    val options: Any
}
