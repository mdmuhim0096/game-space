package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val GameShieldColorScheme = darkColorScheme(
    primary = CyberEmerald,
    onPrimary = CyberEmeraldDark,
    primaryContainer = CyberEmeraldContainer,
    onPrimaryContainer = CyberEmerald,
    secondary = ElectricCyan,
    onSecondary = ObsidianBg,
    secondaryContainer = ElectricCyanContainer,
    onSecondaryContainer = ElectricCyan,
    tertiary = TacticalAmber,
    onTertiary = ObsidianBg,
    tertiaryContainer = TacticalAmberContainer,
    onTertiaryContainer = TacticalAmber,
    error = ExitCrimson,
    onError = TextPrimary,
    errorContainer = ExitCrimsonContainer,
    onErrorContainer = ExitCrimson,
    background = ObsidianBg,
    onBackground = TextPrimary,
    surface = ObsidianSurface,
    onSurface = TextPrimary,
    surfaceVariant = ObsidianSurfaceHigh,
    onSurfaceVariant = TextSecondary,
    outline = ObsidianOutline,
    outlineVariant = ObsidianOutline
)

private val GameShieldShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun GameShieldTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = GameShieldColorScheme,
        typography = Typography,
        shapes = GameShieldShapes,
        content = content
    )
}
