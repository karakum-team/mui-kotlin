// Automatically generated - do not modify!

package baseui

import react.dom.events.MouseEvent
import react.dom.events.NativeMouseEvent
import web.dom.Element

/**
 * A React mouse event augmented by Base UI's `WithBaseUIEvent` mapped type.
 * A plain React mouse handler can be assigned to a Base UI prop. A handler that requires these extra
 * members must be called by Base UI, which adds them to the event at runtime.
 */
external interface BaseUIMouseEvent<out T : Element> :
    MouseEvent<T, NativeMouseEvent> {
    /** Prevents Base UI's internal handler from running after the current handler. */
    fun preventBaseUIHandler()

    /** Whether [preventBaseUIHandler] has been called on this event. */
    val baseUIHandlerPrevented: Boolean?
}
