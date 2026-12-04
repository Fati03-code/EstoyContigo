package mx.ipn.upiicsa.estoycontigo.ui.screens

import mx.ipn.upiicsa.estoycontigo.domain.model.Intensity
import mx.ipn.upiicsa.estoycontigo.ui.components.MoodChart
import mx.ipn.upiicsa.estoycontigo.ui.components.SelectableChipRow
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.background
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.PictureAsPdf
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import mx.ipn.upiicsa.estoycontigo.domain.usecase.WeeklySummary
import mx.ipn.upiicsa.estoycontigo.ui.components.toLeonoMood
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Sync
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import mx.ipn.upiicsa.estoycontigo.domain.model.Emotion
import mx.ipn.upiicsa.estoycontigo.domain.model.MoodEntry
import mx.ipn.upiicsa.estoycontigo.platform.photoModel
import mx.ipn.upiicsa.estoycontigo.ui.components.EmotionFace
import mx.ipn.upiicsa.estoycontigo.ui.components.InfoCard
import mx.ipn.upiicsa.estoycontigo.ui.components.Leono
import mx.ipn.upiicsa.estoycontigo.ui.components.LeonoMood
import mx.ipn.upiicsa.estoycontigo.ui.components.SectionTitle
import mx.ipn.upiicsa.estoycontigo.ui.components.SyncBadge
import mx.ipn.upiicsa.estoycontigo.ui.theme.AppTheme
import mx.ipn.upiicsa.estoycontigo.ui.theme.colors
import mx.ipn.upiicsa.estoycontigo.ui.util.Dates
import mx.ipn.upiicsa.estoycontigo.ui.viewmodel.HistoryUiState
import mx.ipn.upiicsa.estoycontigo.ui.viewmodel.HistoryViewModel
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun HistoryScreen(
    onMenu: () -> Unit,
    onSos: () -> Unit,
    onRegister: () -> Unit,
    onAccount: () -> Unit,
    vm: HistoryViewModel = koinViewModel(),
) {
    val s by vm.state.collectAsStateWithLifecycle()
    val message by vm.message.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    var toDelete by rememberSaveable { mutableStateOf<String?>(null) }
    LaunchedEffect(message) { message?.let { snackbar.showSnackbar(it); vm.clearMessage() } }

    AppScreen(
        title = "Mi diario", onMenu = onMenu, onSos = onSos, snackbar = snackbar,
        floatingActionButton = {
            ExtendedFloatingActionButton(onClick = onRegister, icon = { Icon(Icons.Outlined.Add, null) }, text = { Text("Registrar") })
        },
    ) { padding ->
        LazyColumn(
            Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            s.selectedDate?.let { date ->
                item {
                    InfoCard(container = MaterialTheme.colorScheme.secondaryContainer) {
                      Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Outlined.CalendarMonth, null)
                            Spacer(Modifier.width(8.dp))
                            Text("Registros del ${Dates.dayLabel(date).lowercase()}", style = MaterialTheme.typography.titleSmall,
                                modifier = Modifier.weight(1f))
                            TextButton(onClick = vm::clearDate) { Text("Ver todo") }
                        }
                        if (s.groups.isEmpty()) Text("No registraste tu ánimo ese día.", style = MaterialTheme.typography.bodyMedium)
                      }
                    }
                }
            }
            if (s.selectedDate == null) {
                item { SyncCard(s, onSync = vm::syncNow, onAccount = onAccount) }
                s.weekly?.let { w -> if (s.groups.isNotEmpty()) item { WeeklyCard(w) } }
            }
            if (s.isLoaded && s.groups.isNotEmpty() && s.selectedDate == null) {
                item { PatternCard(s) }
            }
            if (s.isLoaded && s.groups.isNotEmpty()) {
                item {
                    OutlinedButton(onClick = vm::exportPdf, enabled = !s.exporting, modifier = Modifier.fillMaxWidth()) {
                        Icon(Icons.Outlined.PictureAsPdf, null)
                        Spacer(Modifier.width(8.dp))
                        Text(if (s.exporting) "Generando PDF…" else if (s.selectedDate == null) "Exportar mi diario a PDF" else "Exportar este día a PDF")
                    }
                }
            }
            if (s.isLoaded && s.groups.isEmpty() && s.selectedDate == null) {
                item {
                    Column(Modifier.fillMaxWidth().padding(top = 32.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Leono(size = 140.dp, mood = LeonoMood.NEUTRAL)
                        Spacer(Modifier.height(12.dp))
                        Text("Tu diario está vacío", style = MaterialTheme.typography.titleLarge)
                        Text("Tu primer registro toma menos de un minuto.", textAlign = TextAlign.Center,
                            color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
            if (s.emotionCounts30d.isNotEmpty() && s.selectedDate == null) {
                item { MonthSummary(s) }
            }
            s.groups.forEach { (date, entries) ->
                item(key = "h-$date") { SectionTitle(Dates.dayLabel(date)) }
                items(entries, key = { it.id }) { entry -> EntryCard(entry, onDelete = { toDelete = entry.id }) }
            }
        }
    }

    toDelete?.let { id ->
        AlertDialog(
            onDismissRequest = { toDelete = null },
            title = { Text("¿Eliminar registro?") },
            text = { Text("Se borrará de este teléfono y, si estaba respaldado, también de la nube.") },
            confirmButton = { TextButton(onClick = { vm.delete(id); toDelete = null }) { Text("Eliminar") } },
            dismissButton = { TextButton(onClick = { toDelete = null }) { Text("Cancelar") } },
        )
    }
}

@Composable
private fun WeeklyCard(w: WeeklySummary) {
    InfoCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Leono(size = 56.dp, mood = w.mostFrequent.toLeonoMood())
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text("Tu semana con Leono", style = MaterialTheme.typography.titleMedium)
                Text(w.message.removeSuffix(" Toca para ver tu semana en Mi diario."), style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}

@Composable
private fun PatternCard(s: HistoryUiState) {
    var showToday by rememberSaveable { mutableStateOf(s.todayPoints.isNotEmpty()) }
    InfoCard {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Tus patrones de ánimo", style = MaterialTheme.typography.titleMedium)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                SelectableChipRow("Hoy", showToday, { showToday = true })
                SelectableChipRow("Últimos 14 días", !showToday, { showToday = false })
            }
            if (showToday) {
                if (s.todayPoints.isEmpty()) {
                    Text("Aún no tienes registros hoy.", style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                } else {
                    MoodChart(
                        s.todayPoints,
                        xLabels = listOf(0f to "0 h", 0.25f to "6 h", 0.5f to "12 h", 0.75f to "18 h", 1f to "24 h"),
                        description = "Gráfica de tus registros de hoy: " +
                            s.todayPoints.joinToString { it.emotion.label.lowercase() },
                    )
                }
            } else {
                MoodChart(
                    s.trendPoints,
                    xLabels = s.trendLabels,
                    description = "Gráfica de tu ánimo promedio de los últimos 14 días",
                )
            }
            s.pattern?.let { Text(it, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant) }
        }
    }
}

@Composable
private fun SyncCard(s: HistoryUiState, onSync: () -> Unit, onAccount: () -> Unit) {
    val pending = s.pendingCount > 0
    InfoCard(container = (if (pending) AppTheme.extra.pending else AppTheme.extra.synced).copy(alpha = 0.10f)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(
                    when {
                        !s.signedIn -> "Guardado solo en este teléfono"
                        pending && !s.isOnline -> "${s.pendingCount} pendiente(s): se subirán al reconectar"
                        pending -> "${s.pendingCount} pendiente(s) de respaldar"
                        else -> "Todo respaldado"
                    },
                    style = MaterialTheme.typography.titleSmall,
                )
                Text(
                    when {
                        !s.signedIn -> "Tu diario se guarda solo en este teléfono; el respaldo en la nube no está activo."
                        s.lastSyncAt > 0 -> "Último respaldo: ${Dates.dayLabel(Dates.localDate(s.lastSyncAt))} ${Dates.time(s.lastSyncAt)}"
                        else -> "Naranja = en tu teléfono · Verde = respaldado"
                    },
                    style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            if (!s.signedIn) TextButton(onClick = onAccount) { Text("Respaldar") }
            else if (pending && s.isOnline) IconButton(onClick = onSync) { Icon(Icons.Outlined.Sync, "Sincronizar ahora") }
        }
    }
}

@Composable
private fun MonthSummary(s: HistoryUiState) {
    val total = s.emotionCounts30d.values.sum().coerceAtLeast(1)
    val dark = AppTheme.extra.isDark
    InfoCard {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Últimos 30 días", style = MaterialTheme.typography.titleMedium)
            Emotion.entries.filter { (s.emotionCounts30d[it] ?: 0) > 0 }.forEach { e ->
                val count = s.emotionCounts30d[e] ?: 0
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(e.label, Modifier.width(92.dp), style = MaterialTheme.typography.bodyMedium)
                    LinearProgressIndicator(
                        progress = { count.toFloat() / total },
                        color = e.colors(dark).base, trackColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                        modifier = Modifier.weight(1f).height(10.dp).clip(CircleShape),
                    )
                    Text("  $count", style = MaterialTheme.typography.labelLarge)
                }
            }
            if (s.topTags30d.isNotEmpty()) {
                Text(
                    "Lo que más se repite: " + s.topTags30d.joinToString { it.first.label.lowercase() },
                    style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
internal fun EntryCard(entry: MoodEntry, onDelete: (() -> Unit)? = null) {
    val c = entry.emotion.colors(AppTheme.extra.isDark)
    InfoCard {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                EmotionFace(entry.emotion, size = 40)
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(entry.emotion.label, style = MaterialTheme.typography.titleMedium)
                    Text("${Dates.time(entry.createdAt)} · Intensidad ${Intensity.label(entry.intensity).lowercase()}",
                        style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                SyncBadge(entry.syncState, compact = false)
                if (onDelete != null) IconButton(onClick = onDelete) { Icon(Icons.Outlined.DeleteOutline, "Eliminar registro de ${entry.emotion.label}") }
            }
            if (entry.tags.isNotEmpty()) {
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    entry.tags.take(3).forEach { t ->
                        Text(t.labelFor(entry.emotion), style = MaterialTheme.typography.labelMedium, color = c.onContainer,
                            modifier = Modifier.clip(CircleShape).background(c.container).padding(horizontal = 10.dp, vertical = 4.dp))
                    }
                    if (entry.tags.size > 3) Text("+${entry.tags.size - 3}", style = MaterialTheme.typography.labelMedium)
                }
            }
            if (entry.otherReason.isNotBlank()) {
                Spacer(Modifier.height(6.dp))
                Text("Otra cosa: ${entry.otherReason}", style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            if (entry.note.isNotBlank()) {
                Spacer(Modifier.height(8.dp))
                Text(entry.note, style = MaterialTheme.typography.bodyMedium)
            }
            entry.photoPath?.let {
                Spacer(Modifier.height(8.dp))
                AsyncImage(
                    model = photoModel(it), contentDescription = "Foto del registro",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxWidth().height(160.dp).clip(MaterialTheme.shapes.medium),
                )
            }
        }
    }
}
