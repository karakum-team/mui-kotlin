package karakum.mui

// Base UI overrides the intrinsic attribute set for a rendered element. Only match an
// interface's own members and its actual parents. A state and its props share a file,
// often with identically named properties and completely different supertypes.
private val baseUiInterface = Regex(
    """(?m)^external interface (\w+)(?:<[^>\n]+>)?\s*:\s*([\w.]+(?:\s*,\s*[\w.]+)*)\s*\{\n([\s\S]*?)^}""",
)
private val baseUiMember = Regex(
    """(?m)^([ \t]*)(?:@JsName\("aria-(?:valuetext|roledescription)"\)\n[ \t]*)?(?:override )?((?:var|val) (\w+): [^\n]*)""",
)

private val htmlMembers = setOf(
    "id", "defaultValue", "defaultChecked", "inputMode", "tabIndex", "children",
    "ariaValueText", "ariaRoleDescription", "onClick", "onFocus", "onBlur", "onKeyDown",
)
private val parentMembers = mapOf(
    "BaseUiButtonProps" to setOf("disabled", "value"),
    "BaseUiInputProps" to setOf("disabled", "value"),
    "BaseUiLiProps" to setOf("value"),
    "NativeButtonProps" to setOf("nativeButton"),
    "FieldRootState" to setOf("disabled", "dirty", "filled", "focused", "touched", "valid"),
    "ToolbarRootState" to setOf("disabled"),
    "ScrollAreaRootState" to setOf("scrolling"),
    "SeparatorProps" to setOf("orientation"),
    "TabsRootState" to setOf("orientation"),
    "UseAnchorPositioningSharedParameters" to setOf("disableAnchorTracking", "collisionAvoidance"),
)

// Mutable external properties are invariant. Restrict the exception to the known
// refinements: generic or constrained values, formatting children, Base UI's augmented
// event, the Thumb's input target and the required internal positioning parameter.
private val narrowedMembers = mapOf(
    "defaultValue" to setOf(
        "AccordionRootProps", "CheckboxGroupProps", "NavigationMenuRootProps", "NumberFieldRootProps",
        "OTPFieldRootProps", "RadioGroupProps", "ToggleGroupProps",
    ),
    "value" to setOf("ToggleProps"),
    "children" to setOf("MeterValueProps", "ProgressValueProps", "SliderValueProps"),
    "onClick" to setOf(
        "AutocompleteItemProps", "ComboboxItemProps", "MenuCheckboxItemProps",
        "MenuItemProps", "MenuRadioItemProps", "MenuSubmenuTriggerProps",
    ),
    "onFocus" to setOf("SliderThumbProps"),
    "onBlur" to setOf("SliderThumbProps"),
    "onKeyDown" to setOf("SliderThumbProps"),
    "disableAnchorTracking" to setOf("UseAnchorPositioningParameters"),
)

internal fun applyBaseUiOverrides(content: String): String =
    baseUiInterface.replace(content) { declaration ->
        val (owner, parents, body) = declaration.destructured
        val inherited = buildSet {
            for (parent in parents.split(',').map { it.trim() }) {
                if (parent.startsWith("BaseUi") && parent.endsWith("Props")) addAll(htmlMembers)
                addAll(parentMembers[parent].orEmpty())
            }
        }
        val updated = baseUiMember.replace(body) { member ->
            val (indent, property, name) = member.destructured
            if (name !in inherited) member.value
            else buildString {
                val diagnostics = buildList {
                    if (owner in narrowedMembers[name].orEmpty()) add("VAR_TYPE_MISMATCH_ON_OVERRIDE")
                    // The DOM parent omits these. A part may supply its own replacement.
                    if (name == "defaultValue" || name == "defaultChecked") add("OVERRIDE_DEPRECATION")
                }
                if (diagnostics.isNotEmpty()) {
                    append(indent)
                    appendLine(diagnostics.joinToString(", ", "@Suppress(", ")") { "\"$it\"" })
                }
                // An override inherits @JsName from the wrapper parent.
                append("${indent}override $property")
            }
        }
        declaration.value.removeSuffix("$body}") + updated + "}"
    }
