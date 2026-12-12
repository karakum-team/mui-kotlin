// Automatically generated - do not modify!

@file:Suppress(
    "VIRTUAL_MEMBER_HIDDEN",
    "VAR_TYPE_MISMATCH_ON_OVERRIDE",
)

package baseui

import kotlinx.js.JsPlainObject

external interface PreviewCardTriggerProps<Payload> :
    BaseUiAProps {
    /**
     * A handle to associate the trigger with a preview card.
     */
    var handle: Any? /* PreviewCardHandle<Payload> */

    /**
     * A payload to pass to the preview card when it is opened.
     */
    var payload: Payload?

    /**
     * How long to wait before the preview card opens. Specified in milliseconds.
     * @default 600
     */
    var delay: Int?

    /**
     * How long to wait before closing the preview card. Specified in milliseconds.
     * @default 300
     */
    var closeDelay: Int?
}

@JsPlainObject
external interface PreviewCardTriggerState {
    /**
     * Whether the preview card is currently open and was opened by this trigger.
     */
    val open: Boolean
}
