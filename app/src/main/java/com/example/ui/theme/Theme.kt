package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val ShortFlowDarkColorScheme = darkColorScheme(
    primary = ElectricViolet,
    onPrimary = InkPrimary,
    primaryContainer = VioletContainer,
    onPrimaryContainer = SoftViolet,
    secondary = AcidLime,
    onSecondary = ObsidianCanvas,
    secondaryContainer = LimeContainer,
    onSecondaryContainer = AcidLime,
    tertiary = SignalCyan,
    onTertiary = ObsidianCanvas,
    tertiaryContainer = CyanContainer,
    onTertiaryContainer = SignalCyan,
    background = ObsidianCanvas,
    onBackground = InkPrimary,
    surface = CarbonSurface,
    onSurface = InkPrimary,
    surfaceVariant = CarbonElevated,
    onSurfaceVariant = InkSecondary,
    surfaceContainerLowest = ObsidianCanvas,
    surfaceContainerLow = CarbonSurface,
    surfaceContainer = CarbonElevated,
    surfaceContainerHigh = CarbonHighlight,
    surfaceContainerHighest = StudioOutline,
    outline = StudioOutline,
    outlineVariant = StudioOutlineStrong,
    error = SignalCoral,
    onError = InkPrimary,
    errorContainer = CoralContainer,
    onErrorContainer = SignalCoral
)

val ShortFlowShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(18.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

@Composable
fun ShortFlowTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = ShortFlowDarkColorScheme,
        typography = ShortFlowTypography,
        shapes = ShortFlowShapes,
        content = content
    )
}
