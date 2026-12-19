package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val ColorTokenHighest = ObsidianCardElevated.copy(alpha = 0.95f)

private val TechVpnDarkColorScheme = darkColorScheme(
    primary = EmeraldPrimary,
    onPrimary = OnEmerald,
    primaryContainer = EmeraldDim,
    onPrimaryContainer = EmeraldBright,
    secondary = CyanUpload,
    onSecondary = OnEmerald,
    secondaryContainer = ObsidianCardElevated,
    onSecondaryContainer = TextPrimary,
    tertiary = VioletUnlimited,
    onTertiary = OnEmerald,
    background = ObsidianBg,
    onBackground = TextPrimary,
    surface = ObsidianSurface,
    onSurface = TextPrimary,
    surfaceVariant = ObsidianCard,
    onSurfaceVariant = TextSecondary,
    surfaceContainerLowest = ObsidianBg,
    surfaceContainerLow = ObsidianNavBg,
    surfaceContainer = ObsidianCard,
    surfaceContainerHigh = ObsidianCardElevated,
    surfaceContainerHighest = ColorTokenHighest,
    outline = ObsidianBorder,
    outlineVariant = ObsidianBorderStrong,
    error = CoralAlert,
    onError = OnEmerald
)

val TechVpnShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun TechVpnTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = TechVpnDarkColorScheme,
        typography = AppTypography,
        shapes = TechVpnShapes,
        content = content
    )
}
