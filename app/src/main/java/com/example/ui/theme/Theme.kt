package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.data.model.ThemeMode

@Immutable
data class GlassPalette(
    val isDark: Boolean,
    val backgroundTop: Color,
    val backgroundMid: Color,
    val backgroundBottom: Color,
    val orbPrimary: Color,
    val orbSecondary: Color,
    val orbAccent: Color,
    val cardFill: Color,
    val cardFillElevated: Color,
    val cardBorder: Color,
    val cardHighlight: Color,
    val navBarFill: Color,
    val navBarBorder: Color,
    val success: Color,
    val warning: Color,
    val danger: Color,
    val violet: Color,
    val gold: Color,
    val cyan: Color
)

private val DarkGlassPalette = GlassPalette(
    isDark = true,
    backgroundTop = Color(0xFF060B18),
    backgroundMid = Color(0xFF0B1429),
    backgroundBottom = Color(0xFF091020),
    orbPrimary = Color(0x363B82F6),
    orbSecondary = Color(0x2822D3EE),
    orbAccent = Color(0x24F59E0B),
    cardFill = Color(0xB814213D),
    cardFillElevated = Color(0xCC1B2B4B),
    cardBorder = Color(0x3D94A3B8),
    cardHighlight = Color(0x26FFFFFF),
    navBarFill = Color(0xE60E182E),
    navBarBorder = Color(0x4760A5FA),
    success = Color(0xFF34D399),
    warning = Color(0xFFFBBF24),
    danger = Color(0xFFF87171),
    violet = Color(0xFFA78BFA),
    gold = Color(0xFFFBBF24),
    cyan = Color(0xFF22D3EE)
)

private val LightGlassPalette = GlassPalette(
    isDark = false,
    backgroundTop = Color(0xFFEAF1FB),
    backgroundMid = Color(0xFFF4F7FC),
    backgroundBottom = Color(0xFFEBF2FC),
    orbPrimary = Color(0x2E2563EB),
    orbSecondary = Color(0x2406B6D4),
    orbAccent = Color(0x22F59E0B),
    cardFill = Color(0xD9FFFFFF),
    cardFillElevated = Color(0xEBFFFFFF),
    cardBorder = Color(0x66FFFFFF),
    cardHighlight = Color(0xA6FFFFFF),
    navBarFill = Color(0xEBF8FBFF),
    navBarBorder = Color(0x401D4ED8),
    success = Color(0xFF059669),
    warning = Color(0xFFD97706),
    danger = Color(0xFFDC2626),
    violet = Color(0xFF7C3AED),
    gold = Color(0xFFD97706),
    cyan = Color(0xFF0891B2)
)

val LocalGlassPalette = staticCompositionLocalOf { DarkGlassPalette }

private val DarkColorScheme = darkColorScheme(
    primary = ElectricAzure,
    onPrimary = DeepNavyVoid,
    primaryContainer = Color(0xFF1A3668),
    onPrimaryContainer = Color(0xFFDBEAFE),
    secondary = GlacialCyan,
    onSecondary = DeepNavyVoid,
    secondaryContainer = Color(0xFF0E3A47),
    onSecondaryContainer = Color(0xFFCFFAFE),
    tertiary = WarmAmberGlow,
    onTertiary = DeepNavyVoid,
    tertiaryContainer = Color(0xFF4A320A),
    onTertiaryContainer = Color(0xFFFEF3C7),
    background = DeepNavyVoid,
    onBackground = SnowWhite,
    surface = MidnightIndigo,
    onSurface = SnowWhite,
    surfaceVariant = SlateGlassDark,
    onSurfaceVariant = MistSilver,
    outline = Color(0xFF334155),
    error = CoralAlert,
    onError = Color.White
)

private val LightColorScheme = lightColorScheme(
    primary = PrimaryRoyalBlue,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFDBEAFE),
    onPrimaryContainer = Color(0xFF1E3A8A),
    secondary = SecondaryOceanCyan,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFCFFAFE),
    onSecondaryContainer = Color(0xFF155E75),
    tertiary = TertiaryGoldDeep,
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFFEF3C7),
    onTertiaryContainer = Color(0xFF78350F),
    background = PorcelainMist,
    onBackground = InkDeepNavy,
    surface = FrostSurfaceLight,
    onSurface = InkDeepNavy,
    surfaceVariant = SoftSkyTint,
    onSurfaceVariant = InkSlateMuted,
    outline = Color(0xFFCBD5E1),
    error = Color(0xFFDC2626),
    onError = Color.White
)

private val AppShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(26.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun SscCglUltimateTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    fontScale: Float = 1.0f,
    content: @Composable () -> Unit
) {
    val isDark = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.DARK -> true
        ThemeMode.LIGHT -> false
    }
    val colorScheme = if (isDark) DarkColorScheme else LightColorScheme
    val glassPalette = if (isDark) DarkGlassPalette else LightGlassPalette

    CompositionLocalProvider(LocalGlassPalette provides glassPalette) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = buildAppTypography(fontScale),
            shapes = AppShapes,
            content = content
        )
    }
}
