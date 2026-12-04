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

/** Paleta suave y cálida; los tonos de texto mantienen contraste AA sobre sus fondos. */
object Palette {
    val Sage = Color(0xFF2F7A70)
    val SageLight = Color(0xFFCFE8E3)
    val Cream = Color(0xFFFBF8F3)
    val Sand = Color(0xFFF2EBE1)
    val Ink = Color(0xFF2F3E36)
    val Clay = Color(0xFFA85A42)
    val Pending = Color(0xFFC98A4B)
    val Synced = Color(0xFF5A9673)
    val CrisisRed = Color(0xFFB44B3F)

    val NightBg = Color(0xFF171D1B)
    val NightSurface = Color(0xFF222A27)
    val NightSage = Color(0xFF8DCFC4)
}

@Immutable
data class EmotionColors(val base: Color, val container: Color, val onContainer: Color)

fun Emotion.colors(dark: Boolean): EmotionColors = when (this) {
    Emotion.MUY_BIEN -> if (dark) EmotionColors(Color(0xFFE6C672), Color(0xFF473B1C), Color(0xFFF5E8C6))
    else EmotionColors(Color(0xFFF0CB6E), Color(0xFFFBF1D6), Color(0xFF574313))
    Emotion.BIEN -> if (dark) EmotionColors(Color(0xFF93CDA8), Color(0xFF23402E), Color(0xFFD6EEDD))
    else EmotionColors(Color(0xFF8CC7A2), Color(0xFFE1F2E7), Color(0xFF214A31))
    Emotion.NEUTRAL -> if (dark) EmotionColors(Color(0xFF98CFD6), Color(0xFF213E42), Color(0xFFD7EDF0))
    else EmotionColors(Color(0xFF94CCD4), Color(0xFFE1F1F3), Color(0xFF214A50))
    Emotion.MAL -> if (dark) EmotionColors(Color(0xFFA3BCE2), Color(0xFF253650), Color(0xFFDDE6F4))
    else EmotionColors(Color(0xFF9DB7E0), Color(0xFFE5ECF7), Color(0xFF243D62))
    Emotion.MUY_MAL -> if (dark) EmotionColors(Color(0xFFC2ADDE), Color(0xFF382D4C), Color(0xFFEAE2F4))
    else EmotionColors(Color(0xFFBBA5DA), Color(0xFFEEE8F6), Color(0xFF3E2D5A))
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
    onPrimaryContainer = Color(0xFF103A34),
    secondary = Color(0xFF6B5E9E),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFE9E4F4),
    onSecondaryContainer = Color(0xFF2C234D),
    tertiary = Palette.Clay,
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFF6E0D8),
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
    primaryContainer = Color(0xFF2A524C),
    onPrimaryContainer = Color(0xFFCFE8E3),
    secondary = Color(0xFFCBC1E8),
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
