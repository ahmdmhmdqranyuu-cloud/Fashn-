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

private val LightColorScheme = lightColorScheme(
    primary = BrandOrange,
    onPrimary = BeigeOnAccent,
    primaryContainer = BrandOrangeSoft,
    onPrimaryContainer = BrandOrangeDeep,
    secondary = BrandOrangeBright,
    onSecondary = BeigeOnAccent,
    secondaryContainer = WarmSurfaceVariant,
    onSecondaryContainer = TextPrimary,
    tertiary = SuccessGreen,
    onTertiary = BeigeOnAccent,
    tertiaryContainer = SuccessGreenSoft,
    onTertiaryContainer = SuccessGreen,
    background = WarmBackground,
    onBackground = TextPrimary,
    surface = WarmSurface,
    onSurface = TextPrimary,
    surfaceVariant = WarmSurfaceVariant,
    onSurfaceVariant = TextSecondary,
    outline = WarmOutline,
    outlineVariant = WarmOutline.copy(alpha = 0.65f),
    error = BadgeRed,
    onError = BeigeOnAccent
)

private val DarkColorScheme = darkColorScheme(
    primary = BrandOrangeBright,
    onPrimary = Color(0xFF281000),
    primaryContainer = Color(0xFF5A2500),
    onPrimaryContainer = BrandOrangeSoft,
    secondary = BrandGoldAccent,
    onSecondary = Color(0xFF2A1900),
    secondaryContainer = DarkSurfaceVariant,
    onSecondaryContainer = DarkTextPrimary,
    tertiary = Color(0xFF58D197),
    onTertiary = Color(0xFF002112),
    background = DarkBackground,
    onBackground = DarkTextPrimary,
    surface = DarkSurface,
    onSurface = DarkTextPrimary,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkTextSecondary,
    outline = DarkOutline,
    error = Color(0xFFFF7A6E),
    onError = Color(0xFF3A0000)
)

val AppShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun AlfashnStoreTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    // Keep crisp warm daylight cream look by default to faithfully match the brand design;
    // still supports darkTheme if toggled in Account settings.
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypography,
        shapes = AppShapes,
        content = content
    )
}
