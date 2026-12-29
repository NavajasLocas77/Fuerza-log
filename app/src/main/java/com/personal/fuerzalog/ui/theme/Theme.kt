package com.personal.fuerzalog.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

val BgDeep = Color(0xFF0A0D12)
val SurfaceCard = Color(0xFF121720)
val SurfaceElevated = Color(0xFF1A2230)
val BorderSubtle = Color(0xFF263042)

val TextPrimary = Color(0xFFF1F5F9)
val TextSecondary = Color(0xFF94A3B8)
val TextMuted = Color(0xFF64748B)

val AccentCyan = Color(0xFF38BDF8)
val AccentGreen = Color(0xFF22C55E)
val AccentAmber = Color(0xFFF59E0B)
val AccentRed = Color(0xFFEF4444)
val AccentPurple = Color(0xFFA78BFA)

val SupersetColors = listOf(
    AccentCyan,
    AccentPurple,
    AccentAmber,
    AccentGreen,
    Color(0xFFF472B6),
    Color(0xFF2DD4BF)
)

fun supersetColor(group: Int?): Color? {
    if (group == null || group <= 0) return null
    return SupersetColors[(group - 1) % SupersetColors.size]
}

private val FuerzaLogDarkColorScheme = darkColorScheme(
    primary = AccentCyan,
    onPrimary = Color(0xFF06131E),
    primaryContainer = Color(0xFF0E3A54),
    onPrimaryContainer = TextPrimary,
    secondary = AccentGreen,
    onSecondary = Color(0xFF052210),
    secondaryContainer = Color(0xFF0D3820),
    onSecondaryContainer = TextPrimary,
    tertiary = AccentAmber,
    onTertiary = Color(0xFF261602),
    tertiaryContainer = Color(0xFF422806),
    onTertiaryContainer = TextPrimary,
    error = AccentRed,
    onError = Color(0xFF2B0606),
    errorContainer = Color(0xFF4A1010),
    onErrorContainer = TextPrimary,
    background = BgDeep,
    onBackground = TextPrimary,
    surface = BgDeep,
    onSurface = TextPrimary,
    surfaceVariant = SurfaceCard,
    onSurfaceVariant = TextSecondary,
    surfaceContainerLowest = BgDeep,
    surfaceContainerLow = SurfaceCard,
    surfaceContainer = SurfaceCard,
    surfaceContainerHigh = SurfaceElevated,
    surfaceContainerHighest = Color(0xFF232D3F),
    outline = BorderSubtle,
    outlineVariant = Color(0xFF1E2736)
)

private val FuerzaLogTypography = Typography(
    headlineLarge = TextStyle(
        fontSize = 28.sp,
        lineHeight = 34.sp,
        fontWeight = FontWeight.Bold,
        color = TextPrimary
    ),
    headlineMedium = TextStyle(
        fontSize = 22.sp,
        lineHeight = 28.sp,
        fontWeight = FontWeight.Bold,
        color = TextPrimary
    ),
    titleLarge = TextStyle(
        fontSize = 18.sp,
        lineHeight = 24.sp,
        fontWeight = FontWeight.SemiBold,
        color = TextPrimary
    ),
    titleMedium = TextStyle(
        fontSize = 16.sp,
        lineHeight = 22.sp,
        fontWeight = FontWeight.SemiBold,
        color = TextPrimary
    ),
    titleSmall = TextStyle(
        fontSize = 14.sp,
        lineHeight = 20.sp,
        fontWeight = FontWeight.SemiBold,
        color = TextPrimary
    ),
    bodyLarge = TextStyle(
        fontSize = 15.sp,
        lineHeight = 21.sp,
        fontWeight = FontWeight.Normal,
        color = TextPrimary
    ),
    bodyMedium = TextStyle(
        fontSize = 14.sp,
        lineHeight = 19.sp,
        fontWeight = FontWeight.Normal,
        color = TextSecondary
    ),
    bodySmall = TextStyle(
        fontSize = 12.sp,
        lineHeight = 16.sp,
        fontWeight = FontWeight.Normal,
        color = TextSecondary
    ),
    labelLarge = TextStyle(
        fontSize = 14.sp,
        lineHeight = 20.sp,
        fontWeight = FontWeight.SemiBold,
        color = TextPrimary
    ),
    labelMedium = TextStyle(
        fontSize = 12.sp,
        lineHeight = 16.sp,
        fontWeight = FontWeight.Medium,
        color = TextSecondary
    ),
    labelSmall = TextStyle(
        fontSize = 11.sp,
        lineHeight = 14.sp,
        fontWeight = FontWeight.Medium,
        color = TextMuted
    )
)

@Composable
fun FuerzaLogTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = FuerzaLogDarkColorScheme,
        typography = FuerzaLogTypography,
        content = content
    )
}
