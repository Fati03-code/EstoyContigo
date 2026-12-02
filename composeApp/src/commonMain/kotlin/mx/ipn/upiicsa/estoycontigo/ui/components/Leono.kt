package mx.ipn.upiicsa.estoycontigo.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import estoycontigo.composeapp.generated.resources.Res
import estoycontigo.composeapp.generated.resources.leono
import mx.ipn.upiicsa.estoycontigo.domain.model.Emotion
import org.jetbrains.compose.resources.painterResource

/** Expresiones de Leono. Las cuatro primeras corresponden a Muy bien, Bien, Mal y Muy mal. */
enum class LeonoMood { HAPPY, CALM, CARING, STORMY, SLEEPY, CURIOUS }

fun Emotion?.toLeonoMood(): LeonoMood = when (this) {
    Emotion.MUY_BIEN -> LeonoMood.HAPPY
    Emotion.BIEN -> LeonoMood.CALM
    Emotion.MAL -> LeonoMood.CARING
    Emotion.MUY_MAL -> LeonoMood.STORMY
    null -> LeonoMood.CURIOUS
}

@Composable
fun Leono(
    modifier: Modifier = Modifier,
    size: Dp = 120.dp,
    mood: LeonoMood = LeonoMood.CALM,
    breathScale: Float? = null,
    animated: Boolean = true,
    description: String? = "Leono, el gato de EstoyContigo",
) {
    val transition = rememberInfiniteTransition(label = "leono")
    val idleBreath by transition.animateFloat(
        initialValue = 0.985f, targetValue = 1.015f,
        animationSpec = infiniteRepeatable(
            tween(if (mood == LeonoMood.SLEEPY || mood == LeonoMood.STORMY) 3600 else 2600, easing = FastOutSlowInEasing),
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
        LeonoMood.HAPPY -> 0f to (sw + 1f) * 0.03f
        LeonoMood.CURIOUS -> 6f + sw * 2f to 0f
        LeonoMood.CARING -> -5f + sw * 1.5f to 0f
        LeonoMood.STORMY -> -8f to 0f
        LeonoMood.SLEEPY -> 0f to 0f
        LeonoMood.CALM -> sw * 1f to 0f
    }
    Box(modifier.size(size)) {
        Image(
            painter = painterResource(Res.drawable.leono),
            contentDescription = description,
            modifier = Modifier.fillMaxSize().graphicsLayer {
                val s = breathScale ?: if (animated) idleBreath else 1f
                scaleX = s
                scaleY = s
                rotationZ = rotation
                translationY = -lift * this.size.height
                transformOrigin = TransformOrigin(0.5f, 0.95f)
            },
        )
        Canvas(Modifier.fillMaxSize()) { drawMoodAccent(mood, (sw + 1f) / 2f) }
    }
}

private val Sparkle = Color(0xFFFFC107)
private val Heart = Color(0xFFFF4F8B)
private val Tear = Color(0xFF2F8CFF)
private val CloudColor = Color(0xFF8E9AAF)

/** Detalles decorativos que cambian según el estado: brillos, lágrima o nubecita con lluvia. */
private fun DrawScope.drawMoodAccent(mood: LeonoMood, t: Float) {
    val w = size.width
    when (mood) {
        LeonoMood.HAPPY -> {
            sparkle(Offset(w * 0.12f, w * 0.22f), w * (0.06f + 0.02f * t), Sparkle)
            sparkle(Offset(w * 0.88f, w * 0.14f), w * (0.08f - 0.02f * t), Sparkle)
            heart(Offset(w * 0.86f, w * 0.42f), w * 0.07f, Heart)
        }
        LeonoMood.CALM -> sparkle(Offset(w * 0.86f, w * 0.18f), w * 0.05f, Sparkle)
        LeonoMood.CARING -> drop(Offset(w * 0.86f, w * (0.30f + 0.04f * t)), w * 0.06f, Tear)
        LeonoMood.STORMY -> {
            val c = Offset(w * 0.78f, w * 0.14f)
            drawCircle(CloudColor, w * 0.08f, c)
            drawCircle(CloudColor, w * 0.10f, c + Offset(w * 0.08f, w * 0.02f))
            drawCircle(CloudColor, w * 0.07f, c + Offset(-w * 0.08f, w * 0.04f))
            drawRect(CloudColor, c + Offset(-w * 0.08f, w * 0.02f), androidx.compose.ui.geometry.Size(w * 0.18f, w * 0.09f))
            for (i in 0..2) drop(Offset(c.x - w * 0.06f + i * w * 0.07f, c.y + w * (0.16f + 0.05f * ((t + i * 0.33f) % 1f))), w * 0.025f, Tear)
        }
        LeonoMood.SLEEPY, LeonoMood.CURIOUS -> Unit
    }
}

private fun DrawScope.sparkle(c: Offset, r: Float, color: Color) {
    val p = Path().apply {
        moveTo(c.x, c.y - r); quadraticTo(c.x, c.y, c.x + r, c.y)
        quadraticTo(c.x, c.y, c.x, c.y + r); quadraticTo(c.x, c.y, c.x - r, c.y)
        quadraticTo(c.x, c.y, c.x, c.y - r); close()
    }
    drawPath(p, color)
}

private fun DrawScope.heart(c: Offset, r: Float, color: Color) {
    drawCircle(color, r * 0.55f, c + Offset(-r * 0.45f, -r * 0.2f))
    drawCircle(color, r * 0.55f, c + Offset(r * 0.45f, -r * 0.2f))
    val p = Path().apply {
        moveTo(c.x - r, c.y - r * 0.05f); lineTo(c.x + r, c.y - r * 0.05f); lineTo(c.x, c.y + r); close()
    }
    drawPath(p, color)
}

private fun DrawScope.drop(c: Offset, r: Float, color: Color) {
    drawCircle(color, r, c)
    val p = Path().apply { moveTo(c.x - r * 0.95f, c.y - r * 0.3f); lineTo(c.x, c.y - r * 2.2f); lineTo(c.x + r * 0.95f, c.y - r * 0.3f); close() }
    drawPath(p, color)
}
