package com.eventia.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val EventiaDarkColorScheme = darkColorScheme(
    primary = NeonCoralPrimary,
    onPrimary = OnNeonCoral,
    primaryContainer = NeonCoralContainer,
    onPrimaryContainer = OnNeonCoralContainer,
    secondary = ElectricCyanSecondary,
    onSecondary = OnElectricCyan,
    secondaryContainer = ElectricCyanContainer,
    onSecondaryContainer = OnElectricCyanContainer,
    tertiary = AmberHighlightTertiary,
    onTertiary = OnAmberHighlight,
    tertiaryContainer = AmberContainerDark,
    onTertiaryContainer = OnAmberContainerDark,
    background = ObsidianBackground,
    onBackground = CrispWhiteText,
    surface = GraphiteSurface,
    onSurface = CrispWhiteText,
    surfaceVariant = GraphiteElevated,
    onSurfaceVariant = SlateMutedText,
    outline = SubtleBorderDark
)

@Composable
fun EventiaTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = EventiaDarkColorScheme,
        typography = Typography,
        content = content
    )
}