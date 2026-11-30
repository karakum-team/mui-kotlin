// Automatically generated - do not modify!

@file:JsModule("@base-ui/react/direction-provider")

@file:Suppress(
    "VIRTUAL_MEMBER_HIDDEN",
    "VAR_TYPE_MISMATCH_ON_OVERRIDE",
)

package baseui

import kotlinx.js.JsPlainObject
import react.FC
import react.PropsWithChildren
import react.ReactNode

external interface DirectionProviderProps : PropsWithChildren {
    override var children: ReactNode?

    /**
     * The reading direction of the text
     * @default 'ltr'
     */
    var direction: TextDirection?
}

@JsPlainObject
external interface DirectionProviderState

/**
 * Enables RTL behavior for Base UI components.
 *
 * Documentation: [Base UI Direction Provider](https://base-ui.com/react/utils/direction-provider)
 */
external val DirectionProvider: FC<DirectionProviderProps>
