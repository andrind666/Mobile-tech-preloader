package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val DiagnosticDarkColorScheme = darkColorScheme(
    primary = ElectricBlueBright,
    onPrimary = TextPrimary,
    primaryContainer = ElectricBlueContainer,
    onPrimaryContainer = CyanAccent,
    secondary = CyanAccent,
    onSecondary = NavyVoid,
    secondaryContainer = CyanContainer,
    onSecondaryContainer = CyanAccent,
    tertiary = AccentTeal,
    onTertiary = NavyVoid,
    background = NavyBackground,
    onBackground = TextPrimary,
    surface = NavySurface,
    onSurface = TextPrimary,
    surfaceVariant = NavySurfaceElevated,
    onSurfaceVariant = TextSecondary,
    surfaceContainerLowest = NavyVoid,
    surfaceContainerLow = NavyBackground,
    surfaceContainer = NavySurface,
    surfaceContainerHigh = NavySurfaceElevated,
    surfaceContainerHighest = NavySurfaceHigh,
    outline = NavyOutline,
    outlineVariant = NavyOutlineSubtle,
    error = StatusIncompatible,
    onError = TextPrimary,
    errorContainer = StatusIncompatibleBg,
    onErrorContainer = StatusIncompatible
)

val DiagnosticShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(18.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

@Composable
fun MobileIcMasterTheme(
    content: @Composable () -> Unit
) {
    // Intentionally locked to the dark navy electronics diagnostic palette requested by the brief.
    MaterialTheme(
        colorScheme = DiagnosticDarkColorScheme,
        typography = AppTypography,
        shapes = DiagnosticShapes,
        content = content
    )
}
