package mx.ipn.upiicsa.estoycontigo.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.outlined.KeyboardArrowRight
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import mx.ipn.upiicsa.estoycontigo.domain.model.Emotion
import mx.ipn.upiicsa.estoycontigo.ui.components.EmotionDot
import mx.ipn.upiicsa.estoycontigo.ui.components.InfoCard
import mx.ipn.upiicsa.estoycontigo.ui.components.SectionTitle
import mx.ipn.upiicsa.estoycontigo.ui.theme.AppTheme
import mx.ipn.upiicsa.estoycontigo.ui.theme.colors
import mx.ipn.upiicsa.estoycontigo.ui.util.Dates
import mx.ipn.upiicsa.estoycontigo.ui.viewmodel.CalendarDay
import mx.ipn.upiicsa.estoycontigo.ui.viewmodel.CalendarViewModel
import org.koin.compose.viewmodel.koinViewModel

private val weekHeaders = listOf("L", "M", "M", "J", "V", "S", "D")

@Composable
fun CalendarScreen(onMenu: () -> Unit, onSos: () -> Unit, vm: CalendarViewModel = koinViewModel()) {
    val s by vm.state.collectAsStateWithLifecycle()
    val today = Dates.today()
    AppScreen(title = "Calendario", onMenu = onMenu, onSos = onSos) { padding ->
        LazyColumn(
            Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                InfoCard {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = vm::previousMonth) {
                                Icon(Icons.AutoMirrored.Outlined.KeyboardArrowLeft, "Mes anterior")
                            }
                            Text(
                                "${Dates.monthNames[s.firstOfMonth.month.ordinal].replaceFirstChar { it.uppercase() }} ${s.firstOfMonth.year}",
                                style = MaterialTheme.typography.titleLarge,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.weight(1f),
                            )
                            IconButton(onClick = vm::nextMonth) {
                                Icon(Icons.AutoMirrored.Outlined.KeyboardArrowRight, "Mes siguiente")
                            }
                        }
                        Row(Modifier.fillMaxWidth()) {
                            weekHeaders.forEach { h ->
                                Text(h, style = MaterialTheme.typography.labelMedium, textAlign = TextAlign.Center,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(1f))
                            }
                        }
                        s.cells.chunked(7).forEach { week ->
                            Row(Modifier.fillMaxWidth()) {
                                (0 until 7).forEach { i ->
                                    Box(Modifier.weight(1f).aspectRatio(1f).padding(3.dp), contentAlignment = Alignment.Center) {
                                        week.getOrNull(i)?.let { day ->
                                            DayCircle(day, isToday = day.date == today, selected = s.selected?.date == day.date,
                                                onClick = { vm.select(day.date) })
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
            item { Legend() }
            s.selected?.let { day ->
                item { SectionTitle(Dates.dayLabel(day.date)) }
                if (day.entries.isEmpty()) {
                    item {
                        Text("Sin registros este día.", style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                items(day.entries, key = { it.id }) { EntryCard(it) }
            }
        }
    }
}

@Composable
private fun DayCircle(day: CalendarDay, isToday: Boolean, selected: Boolean, onClick: () -> Unit) {
    val dark = AppTheme.extra.isDark
    val c = day.main?.colors(dark)
    val outline = when {
        selected -> MaterialTheme.colorScheme.primary
        isToday -> MaterialTheme.colorScheme.outline
        else -> if (c == null) MaterialTheme.colorScheme.outlineVariant else Color.Transparent
    }
    Box(
        Modifier
            .fillMaxSize()
            .clip(CircleShape)
            .background(c?.base ?: Color.Transparent)
            .border(if (selected) 3.dp else 1.dp, outline, CircleShape)
            .clickable(role = Role.Button, onClick = onClick)
            .semantics(mergeDescendants = true) {
                contentDescription = "${day.date.day}: " + (day.main?.label ?: "sin registro") +
                    if (day.entries.size > 1) ", ${day.entries.size} registros" else ""
            },
        contentAlignment = Alignment.Center,
    ) {
        Text(
            "${day.date.day}",
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = if (isToday) FontWeight.Bold else FontWeight.Normal,
            color = c?.onContainer ?: MaterialTheme.colorScheme.onSurface,
        )
        if (day.entries.map { it.emotion }.distinct().size > 1) {
            Row(Modifier.align(Alignment.BottomCenter).padding(bottom = 3.dp), horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                day.entries.map { it.emotion }.distinct().take(3).forEach { e ->
                    Box(Modifier.size(5.dp).clip(CircleShape).background(e.colors(dark).onContainer))
                }
            }
        }
    }
}

@Composable
private fun Legend() {
    FlowRow(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Emotion.entries.forEach { e ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                EmotionDot(e, sizeDp = 14)
                Spacer(Modifier.width(4.dp))
                Text(e.label, style = MaterialTheme.typography.labelMedium)
            }
        }
    }
}
