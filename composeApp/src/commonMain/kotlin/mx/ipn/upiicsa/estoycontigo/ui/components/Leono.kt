package mx.ipn.upiicsa.estoycontigo.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import estoycontigo.composeapp.generated.resources.Res
import estoycontigo.composeapp.generated.resources.leono
import mx.ipn.upiicsa.estoycontigo.domain.model.Emotion
import org.jetbrains.compose.resources.painterResource

enum class LeonoMood { CALM, HAPPY, CARING, SLEEPY, CURIOUS }

fun Emotion?.toLeonoMood(): LeonoMood = when (this) {
    Emotion.ALEGRIA -> LeonoMood.HAPPY
    Emotion.CALMA -> LeonoMood.CALM
    Emotion.TRISTEZA, Emotion.ENOJO, Emotion.ANSIEDAD -> LeonoMood.CARING
    Emotion.CANSANCIO -> LeonoMood.SLEEPY
    null -> LeonoMood.CURIOUS
}

/**
 * Leono, el gato siamés de EstoyContigo. Respira suavemente y su postura cambia con [mood];
 * [breathScale] permite sincronizarlo con los ejercicios de respiración.
 */
@Composable
fun Leono(
    modifier: Modifier = Modifier,
    size: Dp = 120.dp,
    mood: LeonoMood = LeonoMood.CALM,
    breathScale: Float? = null,
    description: String = "Leono, el gato de EstoyContigo",
) {
    val transition = rememberInfiniteTransition(label = "leono")
    val idleBreath by transition.animateFloat(
        initialValue = 0.985f, targetValue = 1.015f,
        animationSpec = infiniteRepeatable(
            tween(if (mood == LeonoMood.SLEEPY) 3600 else 2600, easing = FastOutSlowInEasing),
            RepeatMode.Reverse,
        ),
        label = "breath",
    )
    val sway by transition.animateFloat(
        initialValue = -1f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1800, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "sway",
    )
    val (rotation, lift) = when (mood) {
        LeonoMood.HAPPY -> 0f to (sway + 1f) * 0.02f
        LeonoMood.CURIOUS -> 6f + sway * 2f to 0f
        LeonoMood.CARING -> -4f + sway * 1.5f to 0f
        LeonoMood.SLEEPY -> 0f to 0f
        LeonoMood.CALM -> sway * 1f to 0f
    }
    Image(
        painter = painterResource(Res.drawable.leono),
        contentDescription = description,
        modifier = modifier.size(size).graphicsLayer {
            val s = breathScale ?: idleBreath
            scaleX = s
            scaleY = s
            rotationZ = rotation
            translationY = -lift * this.size.height
            transformOrigin = TransformOrigin(0.5f, 0.95f)
        },
    )
}
