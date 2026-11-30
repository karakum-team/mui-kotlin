package karakum.mui.adapters

// Kotlin needs a named bound for the input theme. MUI also reads theme.breakpoints.values
// when it applies its default breakpoints, even though its TypeScript bound only declares typography.
private val responsiveFontSizesBound =
    Regex("""export default function responsiveFontSizes<T extends \{\s*(typography: TypographyVariants;)\s*}>""")

internal fun String.adaptResponsiveFontSizes(): String =
    replace(
        responsiveFontSizesBound,
        """
        export interface ResponsiveFontSizesTheme {
          $1
          breakpoints: SystemTheme['breakpoints'];
        }
        export default function responsiveFontSizes<T extends ResponsiveFontSizesTheme>
        """.trimIndent(),
    )
