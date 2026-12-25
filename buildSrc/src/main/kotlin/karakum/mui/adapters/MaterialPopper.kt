package karakum.mui.adapters

import karakum.mui.BaseUiUtilityTypes
import karakum.mui.convertMembers

private const val MATERIAL_POPPER_PARENT = "extends Omit<BasePopperProps, 'direction'>"

private val SLOT_PROPS = Regex("""(?ms)^  slotProps\?: \{\n(.*?)^  \} \| undefined;""")
private val DEFAULT_TYPE_MAP = Regex(
    """(?m)^export interface PopperTypeMap<AdditionalProps = \{\}, RootComponentType extends React\.ElementType = 'div'> \{\n  props: PopperOwnProps & AdditionalProps;""",
)
private val TOOLTIP_PROPS = Regex("""(?ms)^export type PopperTooltipOwnProps = .*?^};$""")
private val ROOT_SLOT = mapOf(
    "SlotComponentProps<'div', PopperRootSlotPropsOverrides, PopperOwnerState>" to
            "mui.system.SlotComponentProps<react.dom.html.HTMLAttributes<web.html.HTMLDivElement>, PopperOwnerState>",
)
private val OWNER_STATE_TYPES = listOf(
    "null | VirtualElement | HTMLElement | (() => HTMLElement) | (() => VirtualElement)",
    "React.ReactNode | ((props: PopperChildrenProps) => React.ReactNode)",
).associateWith { "JsAny /* $it */" } + mapOf(
    "'ltr' | 'rtl'" to "mui.system.Direction",
    "Partial<OptionsGeneric<any>>" to "PopperPartialOptions",
)

/** Material's public Popper uses the default div instantiation of its own polymorphic BasePopper. */
internal class MaterialPopper(baseTypes: String) {
    private val source = baseTypes.replace("\r\n", "\n")
    private val slotProps = requireNotNull(SLOT_PROPS.find(source)) {
        "Unsupported Material PopperOwnProps.slotProps"
    }
    private val projection = BaseUiUtilityTypes(
        sources = listOf(source.replaceRange(slotProps.range, "  slotProps?: PopperSlotProps | undefined;")),
        aliases = mapOf("BasePopperProps" to "PopperOwnProps"),
    )

    fun projectProps(content: String): String {
        require(MATERIAL_POPPER_PARENT in content) { "Unsupported Material PopperProps parent" }
        require(DEFAULT_TYPE_MAP.containsMatchIn(source)) {
            "Unsupported Material BasePopper default props"
        }
        val withDomProps = content.replace(
            MATERIAL_POPPER_PARENT,
            "$MATERIAL_POPPER_PARENT, React.HTMLAttributes<HTMLDivElement>",
        )
        val projected = projection.project(withDomProps)
        require(projected != withDomProps) { "Could not project Material PopperProps" }
        return projected
    }

    fun supportingDeclarations(): String {
        // The root slot receives the inner PopperTooltip props. BasePopper consumes the portal
        // container, keepMounted and transition before passing these props to PopperTooltip.
        val tooltipProps = requireNotNull(TOOLTIP_PROPS.find(source)) {
            "Unsupported Material PopperTooltipOwnProps declaration"
        }.value
        val ownerState = projection.project(tooltipProps.replaceFirst("PopperTooltipOwnProps", "PopperOwnerState"))
        require(ROOT_SLOT.keys.single() in slotProps.groupValues[1]) { "Unsupported Material Popper root slot" }
        return listOf(
            "typealias PopperPlacementType = popper.core.Placement",
            plainObject("PopperChildrenProps", source.interfaceMembers("PopperChildrenProps")),
            plainObject("PopperTransitionProps", source.interfaceMembers("PopperTransitionProps")),
            plainObject("PopperSlots", source.interfaceMembers("PopperSlots")),
            plainObject("PopperSlotProps", slotProps.groupValues[1], ROOT_SLOT),
            "@OptIn(kotlin.js.ExperimentalWasmJsInterop::class)\n" +
                    plainObject("PopperOwnerState", ownerState.interfaceMembers("PopperOwnerState"), OWNER_STATE_TYPES),
            MATERIAL_POPPER_PARTIAL_OPTIONS,
            MATERIAL_POPPER_CHILDREN,
        ).joinToString("\n\n")
    }
}

private fun String.interfaceMembers(name: String): String {
    val body = substringAfter("export interface $name {\n", "").substringBefore("\n}", "")
    require(body.isNotBlank()) { "Unsupported Material $name declaration" }
    return body
}

private fun plainObject(name: String, members: String, knownTypes: Map<String, String> = emptyMap()): String =
    "@JsPlainObject\nexternal interface $name {\n" +
            convertMembers(members.trimEnd().removeSuffix(";"), knownTypes, readOnly = true) + "\n}"

// language=kotlin
private val MATERIAL_POPPER_PARTIAL_OPTIONS = """
/** Options available to the root slot before Popper.js applies defaults. */
@JsPlainObject
external interface PopperPartialOptions {
    val placement: popper.core.Placement?
    val modifiers: ReadonlyArray<popper.core.Modifier<*>>?
    val strategy: popper.core.PositioningStrategy?
    val onFirstUpdate: popper.core.UpdateCallback?
}
""".trimIndent()

// language=kotlin
private val MATERIAL_POPPER_CHILDREN = """
/**
 * Set the Popper render function. Use it as the only source of children in the builder.
 */
fun PopperProps.children(
    render: (props: PopperChildrenProps) -> react.ReactNode?,
) {
    children = unsafeCast(render)
}
""".trimIndent()
