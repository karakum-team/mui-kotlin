// Automatically generated - do not modify!

package baseui

import web.dom.Element
import web.events.Event

external interface PopoverRootChangeEventBase {
    var reason: PopoverRootChangeEventReason
    var event: Event
    var isCanceled: Boolean
    var isPropagationAllowed: Boolean
    var trigger: Element?

    fun cancel()
    fun allowPropagation()
}
