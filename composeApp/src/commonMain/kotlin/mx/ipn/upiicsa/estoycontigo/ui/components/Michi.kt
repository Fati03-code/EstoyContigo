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
import estoycontigo.composeapp.generated.resources.michi
import mx.ipn.upiicsa.estoycontigo.domain.model.Emotion
import org.jetbrains.compose.resources.painterResource

enum class MichiMood { CALM, HAPPY, CARING, SLEEPY, CURIOUS }

fun Emotion?.toMichiMood(): MichiMood = when (this) {
    Emotion.ALEGRIA -> MichiMood.HAPPY
    Emotion.CALMA -> MichiMood.CALM
    Emotion.TRISTEZA, Emotion.ENOJO, Emotion.ANSIEDAD -> MichiMood.CARING
    Emotion.CANSANCIO -> MichiMood.SLEEPY
    null -> MichiMood.CURIOUS
}

/**
 * Michi, el gato siamés de EstoyContigo. Respira suavemente y su postura cambia con [mood];
 * [breathScale] permite sincronizarlo con los ejercicios de respiración.
 */
@Composable
fun Michi(
    modifier: Modifier = Modifier,
    size: Dp = 120.dp,
    mood: MichiMood = MichiMood.CALM,
    breathScale: Float? = null,
    description: String = "Michi, el gato de EstoyContigo",
) {
    val transition = rememberInfiniteTransition(label = "michi")
    val idleBreath by transition.animateFloat(
        initialValue = 0.985f, targetValue = 1.015f,
        animationSpec = infiniteRepeatable(
            tween(if (mood == MichiMood.SLEEPY) 3600 else 2600, easing = FastOutSlowInEasing),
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
        MichiMood.HAPPY -> 0f to (sway + 1f) * 0.02f
        MichiMood.CURIOUS -> 6f + sway * 2f to 0f
        MichiMood.CARING -> -4f + sway * 1.5f to 0f
        MichiMood.SLEEPY -> 0f to 0f
        MichiMood.CALM -> sway * 1f to 0f
    }
    Image(
        painter = painterResource(Res.drawable.michi),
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
