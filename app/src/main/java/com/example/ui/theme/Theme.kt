package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

enum class AppThemeMode {
    DARK, LIGHT, SYSTEM
}

private val ZugzwangDarkColorScheme = darkColorScheme(
    primary = BurnishedGold,
    onPrimary = Color(0xFF14110B),
    primaryContainer = Color(0xFF2E2616),
    onPrimaryContainer = Color(0xFFF3E2B8),
    secondary = AlabasterMuted,
    onSecondary = ObsidianBg,
    secondaryContainer = SlateElevated,
    onSecondaryContainer = IvoryText,
    tertiary = SageBest,
    onTertiary = Color(0xFF091A12),
    background = ObsidianBg,
    onBackground = IvoryText,
    surface = CharcoalSurface,
    onSurface = IvoryText,
    surfaceVariant = SlateCard,
    onSurfaceVariant = AlabasterMuted,
    outline = HairlineBorder,
    outlineVariant = Color(0xFF22252E),
    error = CrimsonBlunder,
    onError = Color.White
)

private val ZugzwangLightColorScheme = lightColorScheme(
    primary = BronzeAccent,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFEDE2C8),
    onPrimaryContainer = Color(0xFF2D2108),
    secondary = InkMuted,
    onSecondary = Color.White,
    secondaryContainer = ParchmentSurface,
    onSecondaryContainer = InkText,
    tertiary = Color(0xFF2E7A56),
    onTertiary = Color.White,
    background = ParchmentBg,
    onBackground = InkText,
    surface = ParchmentCard,
    onSurface = InkText,
    surfaceVariant = ParchmentSurface,
    onSurfaceVariant = InkMuted,
    outline = LightBorder,
    outlineVariant = Color(0xFFE4DED2),
    error = CrimsonBlunder,
    onError = Color.White
)

val ZugzwangShapes = Shapes(
    small = RoundedCornerShape(6.dp),
    medium = RoundedCornerShape(10.dp),
    large = RoundedCornerShape(14.dp),
    extraLarge = RoundedCornerShape(20.dp)
)

@Composable
fun ZugzwangTheme(
    themeMode: AppThemeMode = AppThemeMode.DARK,
    content: @Composable () -> Unit
) {
    val useDark = when (themeMode) {
        AppThemeMode.DARK -> true
        AppThemeMode.LIGHT -> false
        AppThemeMode.SYSTEM -> isSystemInDarkTheme()
    }
    MaterialTheme(
        colorScheme = if (useDark) ZugzwangDarkColorScheme else ZugzwangLightColorScheme,
        typography = ZugzwangTypography,
        shapes = ZugzwangShapes,
        content = content
    )
}
