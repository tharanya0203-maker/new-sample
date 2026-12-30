package com.foodprep.readiness.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val ColorErrorDark = androidx.compose.ui.graphics.Color(0xFF5A100A)

private val LightColors = lightColorScheme(
    primary = ForestGreen,
    onPrimary = CrispWhite,
    primaryContainer = FreshGreenContainer,
    onPrimaryContainer = ForestGreenDeep,
    secondary = FreshGreen,
    onSecondary = CrispWhite,
    secondaryContainer = FreshGreenSoft,
    onSecondaryContainer = ForestGreen,
    tertiary = AlpineTeal,
    onTertiary = CrispWhite,
    tertiaryContainer = AlpineTealSoft,
    onTertiaryContainer = ForestGreenDeep,
    error = TerracottaAlert,
    onError = CrispWhite,
    errorContainer = TerracottaSoft,
    onErrorContainer = ColorErrorDark,
    background = WarmCream,
    onBackground = PineInk,
    surface = WarmCream,
    onSurface = PineInk,
    surfaceVariant = WarmCreamLow,
    onSurfaceVariant = SageMuted,
    surfaceContainerLowest = CrispWhite,
    surfaceContainerLow = WarmCreamLow,
    surfaceContainer = WarmCreamContainer,
    surfaceContainerHigh = WarmCreamContainer,
    surfaceContainerHighest = WarmCreamBorder,
    outline = SageOutline,
    outlineVariant = WarmCreamBorder
)

private val DarkColors = darkColorScheme(
    primary = DarkFreshPrimary,
    onPrimary = ForestGreenDeep,
    primaryContainer = DarkFreshContainer,
    onPrimaryContainer = FreshGreenContainer,
    secondary = FreshGreenBright,
    onSecondary = ForestGreenDeep,
    secondaryContainer = DarkForestHigh,
    onSecondaryContainer = DarkCreamText,
    tertiary = androidx.compose.ui.graphics.Color(0xFF7FD5DD),
    onTertiary = androidx.compose.ui.graphics.Color(0xFF00363C),
    tertiaryContainer = androidx.compose.ui.graphics.Color(0xFF004F57),
    onTertiaryContainer = AlpineTealSoft,
    error = androidx.compose.ui.graphics.Color(0xFFFFB4AA),
    onError = androidx.compose.ui.graphics.Color(0xFF690F09),
    errorContainer = androidx.compose.ui.graphics.Color(0xFF8C1F17),
    onErrorContainer = TerracottaSoft,
    background = DarkForestBg,
    onBackground = DarkCreamText,
    surface = DarkForestBg,
    onSurface = DarkCreamText,
    surfaceVariant = DarkForestSurface,
    onSurfaceVariant = DarkSageText,
    surfaceContainerLowest = DarkForestCard,
    surfaceContainerLow = DarkForestSurface,
    surfaceContainer = DarkForestHigh,
    surfaceContainerHigh = DarkForestHigh,
    surfaceContainerHighest = DarkForestBorder,
    outline = DarkSageText,
    outlineVariant = DarkForestBorder
)

@Composable
fun FoodPrepTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColors else LightColors

    MaterialTheme(
        colorScheme = colorScheme,
        typography = FoodPrepTypography,
        content = content
    )
}
