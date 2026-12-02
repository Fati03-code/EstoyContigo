package mx.ipn.upiicsa.estoycontigo.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import mx.ipn.upiicsa.estoycontigo.domain.model.Emotion
import mx.ipn.upiicsa.estoycontigo.ui.theme.AppTheme
import mx.ipn.upiicsa.estoycontigo.ui.theme.colors

/** Leono sobre un círculo del color del estado (decorativo: el texto acompaña siempre a la imagen). */
@Composable
fun EmotionFace(emotion: Emotion, modifier: Modifier = Modifier, size: Int = 40, animated: Boolean = false) {
    val c = emotion.colors(AppTheme.extra.isDark)
    Box(modifier.size(size.dp).background(c.base, CircleShape), contentAlignment = Alignment.Center) {
        Leono(size = (size * 0.92f).dp, mood = emotion.toLeonoMood(), animated = animated, description = null)
    }
}
