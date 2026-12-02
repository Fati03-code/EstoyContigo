package mx.ipn.upiicsa.estoycontigo.ui.screens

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
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.SelfImprovement
import androidx.compose.material.icons.outlined.Vibration
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
    onInterventions: () -> Unit,
    onHistory: () -> Unit,
    onDirectory: () -> Unit,
    vm: HomeViewModel = koinViewModel(),
) {
    val s by vm.state.collectAsStateWithLifecycle()
    val dark = AppTheme.extra.isDark
    AppScreen(title = "EstoyContigo", onMenu = onMenu, onSos = onSos) { padding ->
        LazyColumn(
            Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item {
                val today = s.todayEntry
                val container = today?.emotion?.colors(dark)?.container ?: MaterialTheme.colorScheme.primaryContainer
                InfoCard(container = container) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        LeonoBody(height = 150.dp, script = LeonoScript.WELCOME)
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            val name = s.userName.firstName()
                            Text(
                                if (name.isBlank()) Dates.greeting() else "${Dates.greeting()}, $name",
                                style = MaterialTheme.typography.headlineSmall,
                            )
                            Spacer(Modifier.height(4.dp))
                            Text(
                                if (today == null) "Soy Leono. ¿Cómo te sientes hoy? Tomarte un minuto para notarlo ya es cuidarte."
                                else "Hoy registraste ${today.emotion.label.lowercase()}. Gracias por darte ese espacio.",
                                style = MaterialTheme.typography.bodyMedium,
                            )
                            if (today != null) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    SyncBadge(today.syncState)
                                    TextButton(onClick = onRegister) { Text("Agregar otro") }
                                }
                            }
                        }
                    }
                }
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (s.todayEntry == null) {
                        Button(onClick = onRegister, modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)) {
                            Icon(Icons.Outlined.Edit, null)
                            Spacer(Modifier.width(8.dp))
                            Text("Registrar mi ánimo")
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedButton(onClick = onInterventions, modifier = Modifier.weight(1f).heightIn(min = 48.dp)) {
                            Icon(Icons.Outlined.SelfImprovement, null); Spacer(Modifier.width(6.dp)); Text("Pausas")
                        }
                        OutlinedButton(onClick = onDirectory, modifier = Modifier.weight(1f).heightIn(min = 48.dp)) {
                            Icon(Icons.Outlined.LocationOn, null); Spacer(Modifier.width(6.dp)); Text("Apoyo")
                        }
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.Vibration, null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(Modifier.width(8.dp))
                        Text("Agita el teléfono para registrar tu ánimo rápidamente.",
                            style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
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
}
