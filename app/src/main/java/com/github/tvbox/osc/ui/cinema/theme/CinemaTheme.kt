package com.github.tvbox.osc.ui.cinema.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val CinemaDarkColorScheme = darkColorScheme(
    primary = CinemaTokens.Accent,
    onPrimary = CinemaTokens.OnGold,
    primaryContainer = CinemaTokens.GoldSoft,
    onPrimaryContainer = CinemaTokens.GoldBright,
    secondary = CinemaTokens.TextSecondary,
    onSecondary = CinemaTokens.Surface,
    secondaryContainer = CinemaTokens.SurfaceElevated,
    onSecondaryContainer = CinemaTokens.TextPrimary,
    tertiary = CinemaTokens.GoldBright,
    onTertiary = CinemaTokens.OnGold,
    background = CinemaTokens.Bg,
    onBackground = CinemaTokens.TextPrimary,
    surface = CinemaTokens.Surface,
    onSurface = CinemaTokens.TextPrimary,
    surfaceVariant = CinemaTokens.SurfaceElevated,
    onSurfaceVariant = CinemaTokens.TextSecondary,
    outline = CinemaTokens.CardBorder,
    outlineVariant = CinemaTokens.Divider,
    error = CinemaTokens.Danger,
    onError = CinemaTokens.TextPrimary,
    errorContainer = CinemaTokens.DangerSoft,
    onErrorContainer = CinemaTokens.Danger
)

private val CinemaTypography = Typography(
    headlineMedium = TextStyle(
        fontWeight = FontWeight.Bold,
        fontSize = 26.sp,
        lineHeight = 32.sp,
        letterSpacing = (-0.5).sp,
        color = CinemaTokens.TextPrimary
    ),
    headlineSmall = TextStyle(
        fontWeight = FontWeight.Bold,
        fontSize = 22.sp,
        lineHeight = 28.sp,
        letterSpacing = (-0.35).sp,
        color = CinemaTokens.TextPrimary
    ),
    titleLarge = TextStyle(
        fontWeight = FontWeight.Bold,
        fontSize = 18.sp,
        lineHeight = 24.sp,
        letterSpacing = (-0.2).sp,
        color = CinemaTokens.TextPrimary
    ),
    titleMedium = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 15.sp,
        lineHeight = 21.sp,
        color = CinemaTokens.TextPrimary
    ),
    titleSmall = TextStyle(
        fontWeight = FontWeight.Medium,
        fontSize = 13.sp,
        lineHeight = 18.sp,
        color = CinemaTokens.TextPrimary
    ),
    bodyMedium = TextStyle(
        fontWeight = FontWeight.Normal,
        fontSize = 13.sp,
        lineHeight = 19.sp,
        color = CinemaTokens.TextSecondary
    ),
    bodySmall = TextStyle(
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        color = CinemaTokens.TextSecondary
    ),
    labelMedium = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        color = CinemaTokens.TextPrimary
    ),
    labelSmall = TextStyle(
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 14.sp,
        color = CinemaTokens.TextSecondary
    )
)

private val CinemaShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun CinemaTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = CinemaDarkColorScheme,
        typography = CinemaTypography,
        shapes = CinemaShapes,
        content = content
    )
}
