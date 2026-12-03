package mx.ipn.upiicsa.estoycontigo.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.ui.graphics.Path
import androidx.compose.material.icons.outlined.SelfImprovement
import androidx.compose.material3.OutlinedButton
import androidx.compose.foundation.clickable
import androidx.compose.ui.semantics.Role
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.material3.AlertDialog
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import kotlinx.coroutines.delay
import mx.ipn.upiicsa.estoycontigo.platform.AppPermission
import mx.ipn.upiicsa.estoycontigo.platform.PermissionStatus
import mx.ipn.upiicsa.estoycontigo.platform.rememberPermissionRequester
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.Vibration
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import mx.ipn.upiicsa.estoycontigo.ui.components.EmotionDot
import mx.ipn.upiicsa.estoycontigo.ui.components.InfoCard
import mx.ipn.upiicsa.estoycontigo.ui.components.SectionTitle
import mx.ipn.upiicsa.estoycontigo.ui.components.LeonoBody
import mx.ipn.upiicsa.estoycontigo.ui.components.LeonoScript
import mx.ipn.upiicsa.estoycontigo.ui.components.SyncBadge
import mx.ipn.upiicsa.estoycontigo.ui.theme.AppTheme
import mx.ipn.upiicsa.estoycontigo.ui.theme.colors
import mx.ipn.upiicsa.estoycontigo.ui.util.Dates
import mx.ipn.upiicsa.estoycontigo.ui.util.firstName
import mx.ipn.upiicsa.estoycontigo.ui.viewmodel.HomeViewModel
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun HomeScreen(
    onMenu: () -> Unit,
    onSos: () -> Unit,
    onRegister: () -> Unit,
    onHistory: () -> Unit,
    onDirectory: () -> Unit,
    onInterventions: () -> Unit,
    vm: HomeViewModel = koinViewModel(),
) {
    val s by vm.state.collectAsStateWithLifecycle()
    val dark = AppTheme.extra.isDark
    var leonoPlays by remember { mutableIntStateOf(0) }
    var askNotifications by remember { mutableStateOf(false) }
    val notifications = rememberPermissionRequester(AppPermission.NOTIFICATIONS) { granted ->
        vm.answerNotificationPrompt(granted)
    }
    AppScreen(title = "Estoy Contigo", onMenu = onMenu, onSos = onSos) { padding ->
        LazyColumn(
            Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item {
                val today = s.todayEntry
                val container = today?.emotion?.colors(dark)?.container ?: MaterialTheme.colorScheme.primaryContainer
                InfoCard(container = container) {
                  Column {
                    Row(verticalAlignment = Alignment.Top) {
                        LeonoBody(
                            height = 150.dp,
                            script = LeonoScript.WELCOME,
                            playKey = leonoPlays,
                            description = "Leono. Tócalo para verlo moverse",
                            modifier = Modifier.clickable(role = Role.Button) { leonoPlays++ },
                        )
                        Spacer(Modifier.width(4.dp))
                        val name = s.userName.firstName()
                        SpeechBubble(
                            if (name.isBlank()) Dates.greeting() else "${Dates.greeting()}, $name",
                            Modifier.weight(1f).padding(top = 12.dp),
                        )
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        Dates.longDate(),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        if (today == null) "¿Cómo te sientes hoy? Tomarte un minuto para notarlo ya es cuidarte."
                        else "Hoy registraste ${today.emotion.label.lowercase()}. Gracias por darte ese espacio.",
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    if (today != null) {
                        Spacer(Modifier.height(8.dp))
                        SyncBadge(today.syncState)
                    }
                  }
                }
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Button(onClick = onRegister, modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)) {
                        Icon(Icons.Outlined.Edit, null)
                        Spacer(Modifier.width(8.dp))
                        Text(if (s.todayEntry == null) "Registrar mi ánimo" else "Agregar otro registro")
                    }
                    OutlinedButton(onClick = onInterventions, modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)) {
                        Icon(Icons.Outlined.SelfImprovement, null)
                        Spacer(Modifier.width(8.dp))
                        Text("Pausas de 1 a 3 minutos")
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.Vibration, null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(Modifier.width(8.dp))
                        Text("Agita el teléfono para registrar tu ánimo rápidamente.",
                            style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }

            if (s.todayTips.isNotEmpty()) {
                item {
                    val c = s.todayEntry?.emotion?.colors(dark)
                    InfoCard(container = c?.container ?: MaterialTheme.colorScheme.secondaryContainer) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Outlined.Lightbulb, null, tint = c?.onContainer ?: MaterialTheme.colorScheme.onSecondaryContainer)
                                Spacer(Modifier.width(8.dp))
                                Text("Tips de Leono", style = MaterialTheme.typography.titleMedium,
                                    color = c?.onContainer ?: MaterialTheme.colorScheme.onSecondaryContainer)
                            }
                            s.todayTips.forEach { tip ->
                                Text("• $tip", style = MaterialTheme.typography.bodyMedium,
                                    color = c?.onContainer ?: MaterialTheme.colorScheme.onSecondaryContainer)
                            }
                        }
                    }
                }
            }

            if (s.sustainedDistress) {
                item {
                    InfoCard(container = MaterialTheme.colorScheme.tertiaryContainer) {
                        Column {
                            Text("Han sido días difíciles", style = MaterialTheme.typography.titleMedium)
                            Text("Hablar con alguien puede ayudar.", style = MaterialTheme.typography.bodyMedium)
                            Row {
                                TextButton(onClick = onDirectory) { Text("Ver apoyo") }
                                TextButton(onClick = onSos) { Text("Ayuda inmediata") }
                            }
                        }
                    }
                }
            }

            item {
                SectionTitle("Tus últimos 7 días", action = { TextButton(onClick = onHistory) { Text("Ver diario") } })
                InfoCard {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        s.week.forEach { d ->
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.semantics(mergeDescendants = true) {
                                    contentDescription = "${Dates.dayLabel(d.date)}: ${d.emotion?.label ?: "sin registro"}"
                                },
                            ) {
                                EmotionDot(d.emotion, sizeDp = 26)
                                Spacer(Modifier.height(6.dp))
                                Text(Dates.shortDay(d.date), style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                }
            }

            if (s.examMode) {
                item {
                    InfoCard(container = MaterialTheme.colorScheme.secondaryContainer) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Outlined.School, null)
                            Spacer(Modifier.width(12.dp))
                            Text("Modo exámenes: duerme, come y toma pausas cortas.", style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }
        }
    }

    LaunchedEffect(s.showNotificationPrompt) {
        if (s.showNotificationPrompt) { delay(1500); askNotifications = true }
    }
    if (askNotifications && s.showNotificationPrompt) {
        AlertDialog(
            onDismissRequest = { askNotifications = false; vm.answerNotificationPrompt(false) },
            title = { Text("¿Te aviso si no registras tu ánimo?") },
            text = { Text("Leono puede enviarte un aviso a las 21:00 solo los días en que aún no registres tu emoción. Puedes cambiar la hora en Ajustes.") },
            confirmButton = {
                TextButton(onClick = {
                    askNotifications = false
                    if (notifications.status == PermissionStatus.GRANTED) vm.answerNotificationPrompt(true) else notifications.request()
                }) { Text("Sí, avísame") }
            },
            dismissButton = {
                TextButton(onClick = { askNotifications = false; vm.answerNotificationPrompt(false) }) { Text("Ahora no") }
            },
        )
    }
}

/** Globo de conversación que sale de Leono, con la punta hacia su lado. */
@Composable
private fun SpeechBubble(text: String, modifier: Modifier = Modifier) {
    val color = MaterialTheme.colorScheme.surface
    Row(modifier, verticalAlignment = Alignment.Top) {
        Canvas(Modifier.padding(top = 18.dp).size(width = 10.dp, height = 16.dp)) {
            drawPath(Path().apply {
                moveTo(size.width, 0f); lineTo(0f, size.height / 2); lineTo(size.width, size.height); close()
            }, color)
        }
        Surface(color = color, shape = RoundedCornerShape(20.dp), shadowElevation = 1.dp) {
            Text(
                text,
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
            )
        }
    }
}
