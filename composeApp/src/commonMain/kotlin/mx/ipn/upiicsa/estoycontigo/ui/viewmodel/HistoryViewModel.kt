package mx.ipn.upiicsa.estoycontigo.ui.viewmodel

import mx.ipn.upiicsa.estoycontigo.ui.components.ChartPoint
import mx.ipn.upiicsa.estoycontigo.ui.components.wellbeing
import mx.ipn.upiicsa.estoycontigo.ui.components.emotionForLevel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.datetime.LocalDate
import mx.ipn.upiicsa.estoycontigo.data.prefs.PreferencesStore
import mx.ipn.upiicsa.estoycontigo.data.repository.AuthRepository
import mx.ipn.upiicsa.estoycontigo.data.repository.MoodRepository
import mx.ipn.upiicsa.estoycontigo.domain.model.Emotion
import mx.ipn.upiicsa.estoycontigo.domain.model.MoodEntry
import mx.ipn.upiicsa.estoycontigo.domain.model.MoodTag
import mx.ipn.upiicsa.estoycontigo.platform.ConnectivityMonitor
import mx.ipn.upiicsa.estoycontigo.platform.SyncScheduler
import mx.ipn.upiicsa.estoycontigo.ui.util.Dates

data class HistoryUiState(
    val groups: List<Pair<LocalDate, List<MoodEntry>>> = emptyList(),
    val pendingCount: Int = 0,
    val isOnline: Boolean = true,
    val signedIn: Boolean = false,
    val lastSyncAt: Long = 0,
    val emotionCounts30d: Map<Emotion, Int> = emptyMap(),
    val topTags30d: List<Pair<MoodTag, Int>> = emptyList(),
    val isLoaded: Boolean = false,
    val todayPoints: List<ChartPoint> = emptyList(),
    val trendPoints: List<ChartPoint> = emptyList(),
    val trendLabels: List<Pair<Float, String>> = emptyList(),
    val pattern: String? = null,
)

class HistoryViewModel(
    private val moods: MoodRepository,
    prefs: PreferencesStore,
    auth: AuthRepository,
    connectivity: ConnectivityMonitor,
    private val syncScheduler: SyncScheduler,
) : ViewModel() {

    val state: StateFlow<HistoryUiState> = combine(
        moods.entries, moods.pendingCount, connectivity.isOnline, auth.session, prefs.settings,
    ) { entries, pending, online, session, settings ->
        val since = Dates.lastDays(30).first()
        val recent = entries.filter { Dates.localDate(it.createdAt) >= since }
        val trend = trend(entries)
        HistoryUiState(
            groups = entries.groupBy { Dates.localDate(it.createdAt) }.toList(),
            pendingCount = pending,
            isOnline = online,
            signedIn = session != null,
            lastSyncAt = settings.lastSyncAt,
            emotionCounts30d = recent.groupingBy { it.emotion }.eachCount(),
            topTags30d = recent.flatMap { it.tags }.groupingBy { it }.eachCount().toList()
                .sortedByDescending { it.second }.take(3),
            isLoaded = true,
            todayPoints = todayPoints(entries),
            trendPoints = trend.points,
            trendLabels = trend.labels,
            pattern = patternText(recent),
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HistoryUiState())

    private class Trend(val points: List<ChartPoint>, val labels: List<Pair<Float, String>>)

    private fun todayPoints(entries: List<MoodEntry>): List<ChartPoint> {
        val today = Dates.today()
        return entries.filter { Dates.localDate(it.createdAt) == today }.map { e ->
            val (h, m) = Dates.time(e.createdAt).split(':').map { it.toInt() }
            ChartPoint((h * 60 + m) / 1440f, e.emotion.wellbeing.toFloat(), e.emotion)
        }
    }

    private fun trend(entries: List<MoodEntry>): Trend {
        val days = Dates.lastDays(14)
        val byDay = entries.groupBy { Dates.localDate(it.createdAt) }
        val step = 1f / (days.size - 1)
        val points = days.mapIndexedNotNull { i, d ->
            val list = byDay[d] ?: return@mapIndexedNotNull null
            val avg = list.map { it.emotion.wellbeing }.average().toFloat()
            ChartPoint(i * step, avg, emotionForLevel(avg))
        }
        val labels = days.mapIndexedNotNull { i, d -> if (i % 3 == 1 || i == days.lastIndex) i * step to (if (i == days.lastIndex) "Hoy" else "${d.day}") else null }
        return Trend(points, labels)
    }

    /** Frase breve que resume un patrón de los últimos 30 días (día de la semana más difícil). */
    private fun patternText(recent: List<MoodEntry>): String? {
        if (recent.size < 5) return "Con al menos 5 registros, Leono te mostrará tus patrones."
        val byWeekday = recent.groupBy { Dates.localDate(it.createdAt).dayOfWeek.ordinal }
            .mapValues { (_, l) -> l.map { it.emotion.wellbeing }.average() }
        val hardest = byWeekday.minByOrNull { it.value } ?: return null
        val best = byWeekday.maxByOrNull { it.value } ?: return null
        if (hardest.key == best.key) return null
        val names = listOf("lunes", "martes", "miércoles", "jueves", "viernes", "sábado", "domingo")
        return "En el último mes, tus días más difíciles suelen ser los ${names[hardest.key]} y los mejores, los ${names[best.key]}."
    }

    fun delete(id: String) = viewModelScope.launch { moods.delete(id) }

    fun syncNow() = syncScheduler.requestSync()
}
