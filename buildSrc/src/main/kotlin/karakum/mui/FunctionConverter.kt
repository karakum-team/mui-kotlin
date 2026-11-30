package karakum.mui

private const val QUERY_INPUT_TYPE = "string | ((theme: Theme) => string)"
private const val TYPOGRAPHY_INPUT_TYPE = "TypographyVariantsOptions | ((palette: Palette) => TypographyVariantsOptions)"
private const val DEFAULT_FUNCTION_PREFIX = "export default function "

internal fun String.isUtilityFunctionName(): Boolean =
    startsWith("use") || startsWith("create") || this == "responsiveFontSizes"

internal fun findDefaultFunction(
    name: String,
    initialContent: String,
): String? {
    if (!name.isUtilityFunctionName())
        return null

    when (name) {
        "createTransitions",

        "useDropdown",
        "useAutocomplete",
            -> return null
    }

    val content = when (name) {
        "useSlider",
        "useBadge",
        "useButton",
        "useInput",
        "useMenu",
        "useMenuButton",
        "useMenuItem",
        "useSnackbar",
        "useSwitch",
        "useOption",
        "useTreeItem",
        "useTransitionTrigger",
        "useTransitionStateManager",
            -> initialContent.replace("export declare function $name", "$DEFAULT_FUNCTION_PREFIX$name")

        "useSelect",
        "useTab",
        "useTabPanel",
        "useTabsList",
            // @mui/system v9.5 declares its factory as a named function followed by a default export.
        "createTheme",
        "useThemeWithoutDefault",
            -> initialContent.replace("declare function $name", "$DEFAULT_FUNCTION_PREFIX$name")

        // MUI v6 useMediaQuery moved to `declare function useMediaQuery<T = Theme>` form.
        // In MUI v9 / @mui/system v9.5 it moved to `declare const useMediaQuery: <T = Theme>(...) => boolean;`.
        // Normalize back to the standard function shape so the existing `<Theme = unknown>` rewrite applies.
        "useMediaQuery",
            -> initialContent
            .replace(Regex("""declare (function|const) $name:?\s*"""), "$DEFAULT_FUNCTION_PREFIX$name")
            .replace("<T = Theme>", "<Theme = unknown>")
            .replace("(theme: T)", "(theme: Theme)")
            .replace(") => boolean", "): boolean")

        else
            -> initialContent
    }

    if (QUERY_INPUT_TYPE in content)
        return QUERY_INPUT_TYPE.splitToSequence(" | ")
            .map {
                val newContent = content.replace(QUERY_INPUT_TYPE, it)
                if ("Theme" !in it) {
                    newContent.replace("<Theme = unknown>", "")
                } else newContent
            }
            .mapNotNull { findDefaultFunction(name, it) }
            .joinToString("\n\n")

    if (name == "createTypography" && TYPOGRAPHY_INPUT_TYPE in content)
        return TYPOGRAPHY_INPUT_TYPE.splitToSequence(" | ")
            .mapNotNull { findDefaultFunction(name, content.replace(TYPOGRAPHY_INPUT_TYPE, it)) }
            .joinToString("\n\n")

    val splitContent = content.split(DEFAULT_FUNCTION_PREFIX)

    val before = splitContent.getOrNull(0) ?: return null
    val source = splitContent.getOrNull(1) ?: return null

    val comment = if (before.endsWith("**/\n")) {
        before.substringAfterLast("\n\n")
    } else ""

    var declaration = source
        .substringBefore(";")
        .replace(": Breakpoints,", ": mui.system.Breakpoints,")
        .replace(": Spacing,", ": mui.system.Spacing,")
        .replace("?: ThemeOptions", ": ThemeOptions? = definedExternally")
        .replace("?: SpacingOptions", ": SpacingOptions? = definedExternally")
        // Internal `createThemeWithVars` hook (`createUnarySpacing(this)`); omit from the public `createSpacing` signature.
        .replace(
            ", transform?: Spacing | ((abs: number | string) => number | number) | (() => undefined)",
            "",
        )
        .replace("...args: object[]", "vararg args: Any")
        .replace("(styles: any): never", "(styles: Any)")
        .replace("useTheme<T = Theme>", "<T : Theme> useTheme")
        .replace("responsiveFontSizes<T extends ResponsiveFontSizesTheme>", "<T : ResponsiveFontSizesTheme> responsiveFontSizes")
        // The `null` default only means "no theme": nullability is the caller's choice of `T`.
        .replace("useThemeWithoutDefault<T = null>", "<T> useThemeWithoutDefault")
        .replace("useSelect<OptionValue, Multiple extends boolean = false>", "<OptionValue, Multiple> useSelect")
        .replace("useOption<Value>", "<Value> useOption")
        .replace("useMediaQuery<Theme = unknown>", "<Theme : Any> useMediaQuery")
        .replace("?: T)", ": T? = definedExternally)")
        .replace("?: UseButtonParameters", ": UseButtonParameters? = definedExternally")
        .replace("?: UseMenuParameters", ": UseMenuParameters? = definedExternally")
        .replace("?: UseMenuButtonParameters", ": UseMenuButtonParameters? = definedExternally")
        .replace("?: UseMediaQueryOptions", ": UseMediaQueryOptions? = definedExternally")
        .replace("?: UseScrollTriggerOptions", ": UseScrollTriggerOptions? = definedExternally")
        .replace("?: UseInputParameters", ": UseInputParameters? = definedExternally")
        .replace("?: MotionOptions", ": MotionOptions? = definedExternally")
        .replace("?: ResponsiveFontSizesOptions", ": ResponsiveFontSizesOptions = definedExternally")
        .replace("?: UseSnackbarParameters", ": UseSnackbarParameters? = definedExternally")
        .replace(": boolean", ": Boolean")
        .replace(": string", ": String")
        .replace(": number", ": Number")
        .replace(": ((theme: Theme) => string)", ": (theme: Theme) -> String")
        .replace(
            ": ((palette: Palette) => TypographyVariantsOptions)",
            ": (palette: Palette) -> TypographyVariantsOptions",
        )

    if ("()" !in declaration && "(\n" !in declaration)
        declaration = declaration.replaceFirst("(", "(\n")
            .replace(", ", ",\n")

    return comment +
            "@JsName(\"default\")\n" +
            "external fun $declaration"
}
