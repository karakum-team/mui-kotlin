// Automatically generated - do not modify!

package baseui

import react.IntrinsicType
import react.Props
import react.ReactElement

/** Render an element unconditionally. Omitted arguments retain Base UI's defaults. */
fun useRender(
    defaultTagName: IntrinsicType<*>? = undefined,
    props: Props? = undefined,
    ref: UseRenderRef<*>? = undefined,
    render: UseRenderRenderProp<UseRenderState>? = undefined,
): ReactElement<*> =
    checkNotNull(
        useRender(
            UseRenderParameters<UseRenderState>(
                defaultTagName = defaultTagName,
                props = props,
                ref = ref,
                render = render,
            ),
        ),
    )

/**
 * Render conditionally, returning null when [enabled] is false. The hook always runs.
 * Even an explicit true selects this nullable overload; omit enabled for an unconditional element.
 */
fun useRender(
    enabled: Boolean,
    defaultTagName: IntrinsicType<*>? = undefined,
    props: Props? = undefined,
    ref: UseRenderRef<*>? = undefined,
    render: UseRenderRenderProp<UseRenderState>? = undefined,
): ReactElement<*>? =
    useRender(
        UseRenderParameters<UseRenderState>(
            defaultTagName = defaultTagName,
            props = props,
            ref = ref,
            enabled = enabled,
            render = render,
        ),
    )

/** Render an element unconditionally. Omitted arguments retain Base UI's defaults. */
fun <S : UseRenderState> useRender(
    state: S,
    defaultTagName: IntrinsicType<*>? = undefined,
    props: Props? = undefined,
    ref: UseRenderRef<*>? = undefined,
    stateAttributesMapping: StateAttributesMapping? = undefined,
    render: UseRenderRenderProp<S>? = undefined,
): ReactElement<*> =
    checkNotNull(
        useRender(
            UseRenderParameters<S>(
                defaultTagName = defaultTagName,
                props = props,
                ref = ref,
                state = state,
                stateAttributesMapping = stateAttributesMapping,
                render = render,
            ),
        ),
    )

/**
 * Render conditionally, returning null when [enabled] is false. The hook always runs.
 * Even an explicit true selects this nullable overload; omit enabled for an unconditional element.
 */
fun <S : UseRenderState> useRender(
    state: S,
    enabled: Boolean,
    defaultTagName: IntrinsicType<*>? = undefined,
    props: Props? = undefined,
    ref: UseRenderRef<*>? = undefined,
    stateAttributesMapping: StateAttributesMapping? = undefined,
    render: UseRenderRenderProp<S>? = undefined,
): ReactElement<*>? =
    useRender(
        UseRenderParameters<S>(
            defaultTagName = defaultTagName,
            props = props,
            ref = ref,
            state = state,
            stateAttributesMapping = stateAttributesMapping,
            enabled = enabled,
            render = render,
        ),
    )
