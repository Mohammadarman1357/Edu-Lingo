package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val EduLingoLightColorScheme = lightColorScheme(
    primary = FeatherGreen,
    onPrimary = PureWhite,
    primaryContainer = FeatherGreenTint,
    onPrimaryContainer = FeatherGreenDark,
    secondary = SkyBlue,
    onSecondary = PureWhite,
    secondaryContainer = SkyBlueTint,
    onSecondaryContainer = SkyBlueDark,
    tertiary = QuestPurple,
    onTertiary = PureWhite,
    tertiaryContainer = QuestPurpleTint,
    onTertiaryContainer = QuestPurple,
    background = PureWhite,
    onBackground = InkDark,
    surface = PureWhite,
    onSurface = InkDark,
    surfaceVariant = SoftSnow,
    onSurfaceVariant = InkMuted,
    outline = CardBorderLight,
    outlineVariant = DividerLight,
    error = CoralRed,
    onError = PureWhite,
    errorContainer = CoralRedTint,
    onErrorContainer = CoralRedDark
)

private val EduLingoDarkColorScheme = darkColorScheme(
    primary = FeatherGreen,
    onPrimary = PureWhite,
    primaryContainer = Color(0xFF1F3B12),
    onPrimaryContainer = FeatherGreenTint,
    secondary = SkyBlue,
    onSecondary = PureWhite,
    secondaryContainer = Color(0xFF0E344A),
    onSecondaryContainer = SkyBlueTint,
    tertiary = QuestPurpleLight,
    onTertiary = NightBg,
    tertiaryContainer = Color(0xFF33234F),
    onTertiaryContainer = QuestPurpleTint,
    background = NightBg,
    onBackground = NightTextPrimary,
    surface = NightSurface,
    onSurface = NightTextPrimary,
    surfaceVariant = NightSurfaceElevated,
    onSurfaceVariant = NightTextMuted,
    outline = NightBorder,
    outlineVariant = NightBorder,
    error = CoralRed,
    onError = PureWhite,
    errorContainer = Color(0xFF4B1A1D),
    onErrorContainer = CoralRedTint
)

private fun Color(argb: Long): androidx.compose.ui.graphics.Color =
    androidx.compose.ui.graphics.Color(argb)

val EduLingoShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

@Composable
fun EduLingoTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) EduLingoDarkColorScheme else EduLingoLightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = EduLingoShapes,
        content = content
    )
}
