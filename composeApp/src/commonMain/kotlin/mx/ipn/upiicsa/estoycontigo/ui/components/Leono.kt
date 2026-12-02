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
import estoycontigo.composeapp.generated.resources.leono_bien
import estoycontigo.composeapp.generated.resources.leono_mal
import estoycontigo.composeapp.generated.resources.leono_muy_bien
import estoycontigo.composeapp.generated.resources.leono_muy_mal
import estoycontigo.composeapp.generated.resources.leono_neutral
import org.jetbrains.compose.resources.DrawableResource
import mx.ipn.upiicsa.estoycontigo.domain.model.Emotion
import org.jetbrains.compose.resources.painterResource

/** Expresiones de Leono, una por cada estado de ánimo (ilustraciones del equipo). */
enum class LeonoMood(val drawable: DrawableResource) {
    MUY_BIEN(Res.drawable.leono_muy_bien),
    BIEN(Res.drawable.leono_bien),
    NEUTRAL(Res.drawable.leono_neutral),
    MAL(Res.drawable.leono_mal),
    MUY_MAL(Res.drawable.leono_muy_mal),
}

fun Emotion?.toLeonoMood(): LeonoMood = when (this) {
    Emotion.MUY_BIEN -> LeonoMood.MUY_BIEN
    Emotion.BIEN -> LeonoMood.BIEN
    Emotion.NEUTRAL, null -> LeonoMood.NEUTRAL
    Emotion.MAL -> LeonoMood.MAL
    Emotion.MUY_MAL -> LeonoMood.MUY_MAL
}

@Composable
fun Leono(
    modifier: Modifier = Modifier,
    size: Dp = 120.dp,
    mood: LeonoMood = LeonoMood.BIEN,
    breathScale: Float? = null,
    animated: Boolean = true,
    description: String? = "Leono, el gato de EstoyContigo",
) {
    val transition = rememberInfiniteTransition(label = "leono")
    val idleBreath by transition.animateFloat(
        initialValue = 0.985f, targetValue = 1.015f,
        animationSpec = infiniteRepeatable(
            tween(if (mood == LeonoMood.MAL || mood == LeonoMood.MUY_MAL) 3600 else 2600, easing = FastOutSlowInEasing),
            RepeatMode.Reverse,
        ),
        label = "breath",
    )
    val sway by transition.animateFloat(
        initialValue = -1f, targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1800, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "sway",
    )
    val sw = if (animated) sway else 0f
    val (rotation, lift) = when (mood) {
        LeonoMood.MUY_BIEN -> sw * 3f to (sw + 1f) * 0.03f
        LeonoMood.BIEN -> sw * 1.5f to 0f
        LeonoMood.NEUTRAL -> sw * 0.8f to 0f
        LeonoMood.MAL -> -3f + sw * 0.8f to 0f
        LeonoMood.MUY_MAL -> -5f to 0f
    }
    Image(
        painter = painterResource(mood.drawable),
        contentDescription = description,
        modifier = modifier.size(size).graphicsLayer {
            val s = breathScale ?: if (animated) idleBreath else 1f
            scaleX = s
            scaleY = s
            rotationZ = rotation
            translationY = -lift * this.size.height
            transformOrigin = TransformOrigin(0.5f, 0.9f)
        },
    )
}
