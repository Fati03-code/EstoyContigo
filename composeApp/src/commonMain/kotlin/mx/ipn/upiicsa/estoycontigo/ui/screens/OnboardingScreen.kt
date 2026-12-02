package mx.ipn.upiicsa.estoycontigo.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.animation.core.animateFloat
import androidx.compose.foundation.background
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.width
import estoycontigo.composeapp.generated.resources.Res
import estoycontigo.composeapp.generated.resources.leono_privacidad
import org.jetbrains.compose.resources.painterResource
import androidx.compose.ui.unit.dp
import mx.ipn.upiicsa.estoycontigo.ui.components.InfoCard
import mx.ipn.upiicsa.estoycontigo.ui.components.Leono
import mx.ipn.upiicsa.estoycontigo.ui.components.LeonoMood
import mx.ipn.upiicsa.estoycontigo.ui.components.LeonoBody
import mx.ipn.upiicsa.estoycontigo.ui.components.LeonoScript
import mx.ipn.upiicsa.estoycontigo.ui.viewmodel.OnboardingViewModel
import org.koin.compose.viewmodel.koinViewModel

private enum class Art { BODY_LICK, HEAD, PADLOCK, HEAD_CALM }

private data class Page(val title: String, val body: String, val art: Art, val highlight: String? = null)

private val pages = listOf(
    Page(
        "Hola, soy Leono",
        "Te acompaño en los días buenos y en los difíciles: exámenes, entregas, el trayecto largo, el dinero o lo que estés viviendo.",
        Art.BODY_LICK,
    ),
    Page(
        "Pausas de 1 a 3 minutos",
        "Puedo apoyarte con respiraciones y pausas breves. Puedes hacerlas entre clases o en el metro, a tu ritmo.",
        Art.HEAD,
    ),
    Page(
        "Tu diario, solo tuyo",
        "Registra cómo te sientes en segundos. Todo se guarda primero en tu teléfono y funciona sin internet. Si quieres, puedes respaldarlo en tu cuenta.",
        Art.PADLOCK,
    ),
    Page(
        "Antes de empezar",
        "Es una herramienta de acompañamiento y autocuidado; no diagnostica ni da tratamiento. " +
            "Si estás en peligro, llama al 911 o a la Línea de la Vida 800 911 2000 (24 h, gratuita).",
        Art.HEAD_CALM,
        highlight = "Estoy Contigo no sustituye la atención profesional",
    ),
)

@Composable
private fun PageArt(art: Art) {
    when (art) {
        Art.BODY_LICK -> LeonoBody(height = 220.dp, script = LeonoScript.LICK_PAW)
        Art.HEAD -> Leono(size = 180.dp, mood = LeonoMood.BIEN)
        Art.PADLOCK -> {
            val breath by androidx.compose.animation.core.rememberInfiniteTransition(label = "lock").animateFloat(
                initialValue = 0.97f, targetValue = 1.03f,
                animationSpec = androidx.compose.animation.core.infiniteRepeatable(
                    androidx.compose.animation.core.tween(2200), androidx.compose.animation.core.RepeatMode.Reverse,
                ),
                label = "s",
            )
            Image(
                painterResource(Res.drawable.leono_privacidad), contentDescription = "Leono guiña un ojo junto a un candado",
                modifier = Modifier.width(250.dp).height(180.dp).graphicsLayer { scaleX = breath; scaleY = breath },
            )
        }
        Art.HEAD_CALM -> Leono(size = 140.dp, mood = LeonoMood.NEUTRAL)
    }
}

@Composable
fun OnboardingScreen(onFinish: () -> Unit, onCrisis: () -> Unit, vm: OnboardingViewModel = koinViewModel()) {
    var page by rememberSaveable { mutableIntStateOf(0) }
    var acceptedCare by rememberSaveable { mutableStateOf(false) }
    var acceptedPrivacy by rememberSaveable { mutableStateOf(false) }
    val isConsent = page == pages.size

    Column(
        Modifier.fillMaxSize().safeDrawingPadding().verticalScroll(rememberScrollState()).padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
            TextButton(onClick = onCrisis) { Text("¿Necesitas ayuda ahora?") }
        }
        Spacer(Modifier.height(12.dp))
        if (!isConsent) {
            val p = pages[page]
            Box(Modifier.height(230.dp), contentAlignment = Alignment.Center) { PageArt(p.art) }
            Spacer(Modifier.height(20.dp))
            Text(p.title, style = MaterialTheme.typography.headlineMedium, textAlign = TextAlign.Center,
                modifier = Modifier.semantics { heading() })
            Spacer(Modifier.height(12.dp))
            p.highlight?.let {
                InfoCard(container = MaterialTheme.colorScheme.tertiaryContainer) {
                    Text(it, style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
                }
                Spacer(Modifier.height(12.dp))
            }
            Text(p.body, style = MaterialTheme.typography.bodyLarge, textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
        } else {
            LeonoBody(height = 200.dp, script = LeonoScript.WINK_ONCE)
            Spacer(Modifier.height(16.dp))
            Text("Tu privacidad", style = MaterialTheme.typography.headlineMedium, modifier = Modifier.semantics { heading() })
            Spacer(Modifier.height(12.dp))
            InfoCard {
                Text(
                    "• Tus registros se guardan en tu teléfono y solo tú puedes leerlos.\n" +
                        "• La ubicación se usa solo en el momento y no se guarda.\n" +
                        "• No vendemos ni compartimos tu información.\n" +
                        "• Puedes borrar todo cuando quieras desde Ajustes.",
                    style = MaterialTheme.typography.bodyMedium,
                )
            }
            Spacer(Modifier.height(8.dp))
            ConsentRow("Entiendo que Estoy Contigo no sustituye la atención profesional.", acceptedCare) { acceptedCare = it }
            ConsentRow("Acepto el aviso de privacidad.", acceptedPrivacy) { acceptedPrivacy = it }
        }
        Spacer(Modifier.height(24.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            repeat(pages.size + 1) { i ->
                Box(
                    Modifier.size(if (i == page) 22.dp else 8.dp, 8.dp).clip(CircleShape)
                        .background(if (i == page) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant),
                )
            }
        }
        Spacer(Modifier.height(24.dp))
        if (!isConsent) {
            Button(onClick = { page++ }, modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)) { Text("Siguiente") }
        } else {
            Button(
                onClick = { vm.complete(onFinish) }, enabled = acceptedCare && acceptedPrivacy,
                modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp),
            ) { Text("Comenzar") }
        }
        if (page > 0) TextButton(onClick = { page-- }) { Text("Atrás") }
    }
}

@Composable
private fun ConsentRow(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        Modifier.fillMaxWidth().heightIn(min = 56.dp).toggleable(value = checked, role = Role.Checkbox, onValueChange = onChange),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Checkbox(checked = checked, onCheckedChange = null)
        Spacer(Modifier.size(8.dp))
        Text(label, style = MaterialTheme.typography.bodyMedium)
    }
}
