package com.personal.fuerzalog.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.personal.fuerzalog.domain.model.AppThemeMode

// Alias de compatibilidad para componentes existentes
val BgDeep = Color(0xFF000000)
val SurfaceCard = Color(0xFF121212)
val SurfaceElevated = Color(0xFF1C1A1C)
val BorderSubtle = Color(0xFF2B282B)

val AccentCyan = Color(0xFF00E4FF)
val AccentCrimson = Color(0xFFE30220)
val AccentCrimsonDense = Color(0xFFC0001A)
val AccentGold = Color(0xFFFFD700)
val AccentGreen = Color(0xFF22C55E)
val AccentAmber = Color(0xFFF59E0B)
val AccentRed = Color(0xFFEF4444)
val AccentPurple = Color(0xFFA78BFA)

val TextPrimary = Color(0xFFFFFFFF)
val TextSecondary = Color(0xFFB0B0B0)
val TextMuted = Color(0xFF7A7A7A)

val SupersetColors = listOf(
    AccentPurple,
    Color(0xFF00E4FF),
    AccentGold,
    AccentGreen
)

fun supersetColor(group: Int?): Color {
    if (group == null || group <= 0) return Color.Transparent
    return SupersetColors[(group - 1) % SupersetColors.size]
}

@Immutable
data class PersonaPalette(
    val mode: AppThemeMode,
    val background: Color,
    val card: Color,
    val elevated: Color,
    val border: Color,
    val primary: Color,
    val primaryDense: Color,
    val onPrimary: Color,
    val secondaryGold: Color,
    val onSecondaryGold: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val success: Color = AccentGreen,
    val warning: Color = AccentAmber,
    val error: Color = AccentRed,
    val superset: Color = AccentPurple,
    val hardShadow: Color = primary
)

val P5CrimsonPalette = PersonaPalette(
    mode = AppThemeMode.P5_CRIMSON,
    background = Color(0xFF000000),
    card = Color(0xFF121212),
    elevated = Color(0xFF1C1A1C),
    border = Color(0xFF2B282B),
    primary = Color(0xFFE30220),
    primaryDense = Color(0xFFC0001A),
    onPrimary = Color(0xFFFFFFFF),
    secondaryGold = Color(0xFFFFD700),
    onSecondaryGold = Color(0xFF000000),
    textPrimary = Color(0xFFFFFFFF),
    textSecondary = Color(0xFFB0B0B0),
    hardShadow = Color(0xFFE30220)
)

val P3CyanPalette = PersonaPalette(
    mode = AppThemeMode.P3_CYAN,
    background = Color(0xFF031927),
    card = Color(0xFF00284F),
    elevated = Color(0xFF003366),
    border = Color(0xFF0073B1),
    primary = Color(0xFF00E4FF),
    primaryDense = Color(0xFF00B8D4),
    onPrimary = Color(0xFF031927),
    secondaryGold = Color(0xFFFFCC00),
    onSecondaryGold = Color(0xFF031927),
    textPrimary = Color(0xFFFFFFFF),
    textSecondary = Color(0xFF9EC5DB),
    hardShadow = Color(0xFF00E4FF)
)

val LocalPersonaPalette = staticCompositionLocalOf { P5CrimsonPalette }

private val PersonaShapes = Shapes(
    extraSmall = RoundedCornerShape(2.dp),
    small = RoundedCornerShape(4.dp),
    medium = RoundedCornerShape(4.dp),
    large = RoundedCornerShape(6.dp),
    extraLarge = RoundedCornerShape(8.dp)
)

private fun PersonaPalette.toColorScheme() = darkColorScheme(
    primary = primary,
    onPrimary = onPrimary,
    primaryContainer = if (mode == AppThemeMode.P5_CRIMSON) Color(0xFF3A0009) else Color(0xFF003F5C),
    onPrimaryContainer = if (mode == AppThemeMode.P5_CRIMSON) Color(0xFFFFD9DD) else Color(0xFFC4F5FF),
    secondary = secondaryGold,
    onSecondary = onSecondaryGold,
    secondaryContainer = if (mode == AppThemeMode.P5_CRIMSON) Color(0xFF332B00) else Color(0xFF3A2F00),
    onSecondaryContainer = secondaryGold,
    tertiary = superset,
    onTertiary = Color(0xFF1E103D),
    background = background,
    onBackground = textPrimary,
    surface = background,
    onSurface = textPrimary,
    surfaceVariant = elevated,
    onSurfaceVariant = textSecondary,
    surfaceContainer = card,
    surfaceContainerHigh = elevated,
    outline = border,
    outlineVariant = border,
    error = error,
    onError = Color(0xFF1A0404)
)

@Composable
fun FuerzaLogTheme(
    themeMode: AppThemeMode = AppThemeMode.P5_CRIMSON,
    content: @Composable () -> Unit
) {
    val palette = if (themeMode == AppThemeMode.P3_CYAN) P3CyanPalette else P5CrimsonPalette
    val reduceMotion = rememberReduceMotion()
    val motion = androidx.compose.runtime.remember(themeMode, reduceMotion) {
        val base = if (themeMode == AppThemeMode.P3_CYAN) P3CyanMotion else P5CrimsonMotion
        base.copy(reduceMotion = reduceMotion)
    }
    CompositionLocalProvider(
        LocalPersonaPalette provides palette,
        LocalFuerzaMotion provides motion
    ) {
        MaterialTheme(
            colorScheme = palette.toColorScheme(),
            shapes = PersonaShapes,
            content = content
        )
    }
}
