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

private val LightColors = lightColorScheme(
    primary = CobaltPrimary,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE0E7FF),
    onPrimaryContainer = Color(0xFF142478),
    secondary = EmeraldMint,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFD1FAE5),
    onSecondaryContainer = Color(0xFF064E3B),
    tertiary = AmberGold,
    onTertiary = Color(0xFF2B1B00),
    tertiaryContainer = Color(0xFFFEF3C7),
    onTertiaryContainer = Color(0xFF78350F),
    error = CoralRose,
    onError = Color.White,
    errorContainer = Color(0xFFFFE4E6),
    onErrorContainer = Color(0xFF881337),
    background = PearlBackground,
    onBackground = InkDark,
    surface = CeramicSurface,
    onSurface = InkDark,
    surfaceVariant = CeramicSurfaceAlt,
    onSurfaceVariant = InkMutedLight,
    outline = OutlineLight,
    outlineVariant = SlateShadowLight,
)

private val DarkColors = darkColorScheme(
    primary = CobaltLight,
    onPrimary = Color(0xFF081448),
    primaryContainer = Color(0xFF1E3278),
    onPrimaryContainer = Color(0xFFDBE3FF),
    secondary = EmeraldMint,
    onSecondary = Color(0xFF002116),
    secondaryContainer = Color(0xFF0B4D38),
    onSecondaryContainer = Color(0xFFBDF7DF),
    tertiary = AmberGold,
    onTertiary = Color(0xFF2B1B00),
    tertiaryContainer = Color(0xFF5A3B06),
    onTertiaryContainer = Color(0xFFFFE29E),
    error = CoralRose,
    onError = Color(0xFF3A0011),
    errorContainer = Color(0xFF6B142C),
    onErrorContainer = Color(0xFFFFD8DF),
    background = ObsidianBackground,
    onBackground = PearlText,
    surface = SlateSurface,
    onSurface = PearlText,
    surfaceVariant = SlateSurfaceAlt,
    onSurfaceVariant = InkMutedDark,
    outline = OutlineDark,
    outlineVariant = SlateShadowDark,
)

val ArrowMindShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp),
)

enum class ThemeMode { LIGHT, DARK, SYSTEM }

@Composable
fun ArrowMindTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    content: @Composable () -> Unit,
) {
    val darkTheme = when (themeMode) {
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
    }
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = ArrowMindTypography,
        shapes = ArrowMindShapes,
        content = content,
    )
}
