package mx.ipn.upiicsa.estoycontigo.ui.components

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import estoycontigo.composeapp.generated.resources.Res
import estoycontigo.composeapp.generated.resources.leono_bien
import estoycontigo.composeapp.generated.resources.leono_body_lick
import estoycontigo.composeapp.generated.resources.leono_body_scratch
import estoycontigo.composeapp.generated.resources.leono_body_sit
import estoycontigo.composeapp.generated.resources.leono_body_wink
import estoycontigo.composeapp.generated.resources.leono_mal
import estoycontigo.composeapp.generated.resources.leono_muy_bien
import estoycontigo.composeapp.generated.resources.leono_muy_mal
import estoycontigo.composeapp.generated.resources.leono_neutral
import kotlinx.coroutines.delay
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
    description: String? = "Leono, el gato de Estoy Contigo",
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

/** Poses de Leono de cuerpo completo (sentado); se alternan con un fundido para animarlo. */
enum class LeonoPose(val drawable: DrawableResource) {
    SIT(Res.drawable.leono_body_sit),
    LICK(Res.drawable.leono_body_lick),
    SCRATCH(Res.drawable.leono_body_scratch),
    WINK(Res.drawable.leono_body_wink),
}

/** Secuencias de poses: cada paso es (pose, duración en ms). Todas terminan con Leono sentado. */
enum class LeonoScript(val steps: List<Pair<LeonoPose, Long>>, val loopPauseMs: Long?) {
    /** Se lame la patita y vuelve a sentarse; se repite tras una pausa. */
    LICK_PAW(listOf(LeonoPose.SIT to 900L, LeonoPose.LICK to 1600L), loopPauseMs = 4000L),
    /** Se lame la patita y, 3 segundos después, se rasca una oreja. Queda sentado. */
    WELCOME(listOf(LeonoPose.SIT to 700L, LeonoPose.LICK to 1600L, LeonoPose.SIT to 3000L, LeonoPose.SCRATCH to 1600L), loopPauseMs = null),
    /** Un solo guiño. */
    WINK_ONCE(listOf(LeonoPose.SIT to 900L, LeonoPose.WINK to 900L), loopPauseMs = null),
}

private const val BODY_ASPECT = 0.81f

@Composable
fun LeonoBody(
    height: Dp,
    script: LeonoScript,
    modifier: Modifier = Modifier,
    description: String? = "Leono, el gato de Estoy Contigo",
    /** Cambiar este valor repite la animación (por ejemplo, al tocar a Leono). */
    playKey: Int = 0,
) {
    var pose by remember { mutableStateOf(LeonoPose.SIT) }
    LaunchedEffect(script, playKey) {
        do {
            script.steps.forEach { (p, ms) -> pose = p; delay(ms) }
            pose = LeonoPose.SIT
            script.loopPauseMs?.let { delay(it) }
        } while (script.loopPauseMs != null)
    }
    val breath by rememberInfiniteTransition(label = "leonoBody").animateFloat(
        initialValue = 0.99f, targetValue = 1.01f,
        animationSpec = infiniteRepeatable(tween(2600, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "breath",
    )
    // Se cargan todas las poses desde el inicio para que el cambio no parpadee.
    val painters = LeonoPose.entries.associateWith { painterResource(it.drawable) }
    Crossfade(
        targetState = pose,
        animationSpec = tween(280),
        label = "pose",
        modifier = modifier.height(height).width(height * BODY_ASPECT).graphicsLayer {
            scaleY = breath
            transformOrigin = TransformOrigin(0.5f, 1f)
        },
    ) { p ->
        Image(painter = painters.getValue(p), contentDescription = description, modifier = Modifier.size(height * BODY_ASPECT, height))
    }
}
