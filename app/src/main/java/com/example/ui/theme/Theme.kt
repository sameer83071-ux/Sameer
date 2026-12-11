package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val NaveenLightColorScheme = lightColorScheme(
    primary = ElectricBlue,
    onPrimary = PureWhite,
    primaryContainer = SkyBlueSoft,
    onPrimaryContainer = ObsidianBlack,
    secondary = ObsidianBlack,
    onSecondary = PureWhite,
    secondaryContainer = CoolMist,
    onSecondaryContainer = InkPrimary,
    tertiary = CobaltGlow,
    onTertiary = PureWhite,
    tertiaryContainer = IceBlueSurface,
    onTertiaryContainer = RoyalBlueDark,
    background = StudioSnow,
    onBackground = InkPrimary,
    surface = PureWhite,
    onSurface = InkPrimary,
    surfaceVariant = CoolMist,
    onSurfaceVariant = InkSecondary,
    outline = CrispDivider,
    outlineVariant = CrispDivider,
    error = CrimsonSale,
    onError = PureWhite,
    errorContainer = CrimsonContainer,
    onErrorContainer = CrimsonSale
)

private val NaveenDarkColorScheme = darkColorScheme(
    primary = CobaltGlow,
    onPrimary = PureWhite,
    primaryContainer = RoyalBlueDark,
    onPrimaryContainer = PureWhite,
    secondary = PureWhite,
    onSecondary = ObsidianBlack,
    secondaryContainer = DeepSlate,
    onSecondaryContainer = PureWhite,
    tertiary = ElectricBlue,
    onTertiary = PureWhite,
    background = ObsidianBlack,
    onBackground = PureWhite,
    surface = CarbonSurface,
    onSurface = PureWhite,
    surfaceVariant = DeepSlate,
    onSurfaceVariant = CrispDivider,
    outline = CharcoalBorder,
    outlineVariant = DeepSlate,
    error = CrimsonSale,
    onError = PureWhite,
    errorContainer = CrimsonContainer,
    onErrorContainer = CrimsonSale
)

@Composable
fun NaveenMobilesTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) NaveenDarkColorScheme else NaveenLightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
