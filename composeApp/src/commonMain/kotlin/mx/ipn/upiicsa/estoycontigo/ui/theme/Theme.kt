package mx.ipn.upiicsa.estoycontigo.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import mx.ipn.upiicsa.estoycontigo.domain.model.Emotion
import mx.ipn.upiicsa.estoycontigo.domain.model.ThemeMode

/** Paleta viva y cálida; los tonos de texto mantienen contraste AA sobre sus fondos. */
object Palette {
    val Sage = Color(0xFF00796B)
    val SageLight = Color(0xFFB2F0E6)
    val Cream = Color(0xFFFFF8EF)
    val Sand = Color(0xFFFFEBD6)
    val Ink = Color(0xFF2F3E36)
    val Clay = Color(0xFFD84A2E)
    val Pending = Color(0xFFD9893B)
    val Synced = Color(0xFF4F9A6B)
    val CrisisRed = Color(0xFFB44B3F)

    val NightBg = Color(0xFF171D1B)
    val NightSurface = Color(0xFF222A27)
    val NightSage = Color(0xFF4FD8C4)
}

@Immutable
data class EmotionColors(val base: Color, val container: Color, val onContainer: Color)

fun Emotion.colors(dark: Boolean): EmotionColors = when (this) {
    Emotion.MUY_BIEN -> if (dark) EmotionColors(Color(0xFFFFCA28), Color(0xFF4D3B00), Color(0xFFFFECB3))
    else EmotionColors(Color(0xFFFFB300), Color(0xFFFFF0C2), Color(0xFF5C3D00))
    Emotion.BIEN -> if (dark) EmotionColors(Color(0xFF5BE08F), Color(0xFF0F4228), Color(0xFFC8F7DA))
    else EmotionColors(Color(0xFF22B460), Color(0xFFD3F8E2), Color(0xFF0B4D2A))
    Emotion.NEUTRAL -> if (dark) EmotionColors(Color(0xFF4DD9EC), Color(0xFF00363F), Color(0xFFC9F4FB))
    else EmotionColors(Color(0xFF00B8D4), Color(0xFFD4F7FD), Color(0xFF004B57))
    Emotion.MAL -> if (dark) EmotionColors(Color(0xFF7DB2FF), Color(0xFF113161), Color(0xFFD6E6FF))
    else EmotionColors(Color(0xFF2F7BF5), Color(0xFFDCE9FF), Color(0xFF0B3270))
    Emotion.MUY_MAL -> if (dark) EmotionColors(Color(0xFFC79BFF), Color(0xFF3B1763), Color(0xFFEEDDFF))
    else EmotionColors(Color(0xFF8E44D6), Color(0xFFF1E1FF), Color(0xFF3E1066))
}

@Immutable
data class ExtraColors(val pending: Color, val synced: Color, val crisis: Color, val onCrisis: Color, val isDark: Boolean)

val LocalExtraColors = staticCompositionLocalOf {
    ExtraColors(Palette.Pending, Palette.Synced, Palette.CrisisRed, Color.White, false)
}

private val LightColors = lightColorScheme(
    primary = Palette.Sage,
    onPrimary = Color.White,
    primaryContainer = Palette.SageLight,
    onPrimaryContainer = Color(0xFF00382F),
    secondary = Color(0xFF6A3FD9),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFE9DDFF),
    onSecondaryContainer = Color(0xFF2A0F6B),
    tertiary = Palette.Clay,
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFFFDBD0),
    onTertiaryContainer = Color(0xFF4E2418),
    background = Palette.Cream,
    onBackground = Palette.Ink,
    surface = Palette.Cream,
    onSurface = Palette.Ink,
    surfaceVariant = Palette.Sand,
    onSurfaceVariant = Color(0xFF55605A),
    surfaceContainerLowest = Color.White,
    surfaceContainerLow = Color(0xFFFCF9F5),
    surfaceContainer = Color(0xFFF4EEE6),
    surfaceContainerHigh = Color(0xFFEFE8DE),
    surfaceContainerHighest = Color(0xFFE9E1D6),
    outline = Color(0xFF85908A),
    outlineVariant = Color(0xFFD6D0C6),
    error = Color(0xFFB3261E),
)

private val DarkColors = darkColorScheme(
    primary = Palette.NightSage,
    onPrimary = Color(0xFF0F2A1D),
    primaryContainer = Color(0xFF005047),
    onPrimaryContainer = Color(0xFFB2F0E6),
    secondary = Color(0xFFCDB8FF),
    onSecondary = Color(0xFF2F2640),
    secondaryContainer = Color(0xFF453B55),
    onSecondaryContainer = Color(0xFFEAE3F1),
    tertiary = Color(0xFFFFB59F),
    onTertiary = Color(0xFF4E2418),
    tertiaryContainer = Color(0xFF6A3A2D),
    onTertiaryContainer = Color(0xFFF6DDD5),
    background = Palette.NightBg,
    onBackground = Color(0xFFE3E7E4),
    surface = Palette.NightBg,
    onSurface = Color(0xFFE3E7E4),
    surfaceVariant = Color(0xFF39423E),
    onSurfaceVariant = Color(0xFFBEC8C2),
    surfaceContainerLowest = Color(0xFF121715),
    surfaceContainerLow = Color(0xFF1C2320),
    surfaceContainer = Palette.NightSurface,
    surfaceContainerHigh = Color(0xFF2B3430),
    surfaceContainerHighest = Color(0xFF353F3B),
    outline = Color(0xFF89938D),
    outlineVariant = Color(0xFF3F4945),
)

private val AppTypography = Typography().let { t ->
    t.copy(
        displaySmall = t.displaySmall.copy(fontWeight = FontWeight.SemiBold),
        headlineMedium = t.headlineMedium.copy(fontWeight = FontWeight.SemiBold, fontSize = 26.sp),
        headlineSmall = t.headlineSmall.copy(fontWeight = FontWeight.SemiBold),
        titleLarge = t.titleLarge.copy(fontWeight = FontWeight.SemiBold),
        titleMedium = t.titleMedium.copy(fontWeight = FontWeight.SemiBold),
        bodyLarge = t.bodyLarge.copy(lineHeight = 24.sp),
        bodyMedium = t.bodyMedium.copy(lineHeight = 21.sp),
        labelLarge = TextStyle(fontWeight = FontWeight.SemiBold, fontSize = 15.sp, letterSpacing = 0.2.sp),
    )
}

private val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp),
)

@Composable
fun EstoyContigoTheme(mode: ThemeMode = ThemeMode.SYSTEM, content: @Composable () -> Unit) {
    val dark = when (mode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }
    val extra = if (dark) ExtraColors(Color(0xFFF0A65E), Color(0xFF7CC59A), Color(0xFFE07A6E), Color(0xFF2B0B07), true)
    else ExtraColors(Palette.Pending, Palette.Synced, Palette.CrisisRed, Color.White, false)
    CompositionLocalProvider(LocalExtraColors provides extra) {
        MaterialTheme(
            colorScheme = if (dark) DarkColors else LightColors,
            typography = AppTypography,
            shapes = AppShapes,
            content = content,
        )
    }
}

object AppTheme {
    val extra: ExtraColors @Composable get() = LocalExtraColors.current
}
