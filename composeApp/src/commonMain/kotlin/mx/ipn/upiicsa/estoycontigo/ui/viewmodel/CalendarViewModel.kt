package mx.ipn.upiicsa.estoycontigo.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.datetime.DatePeriod
import kotlinx.datetime.LocalDate
import kotlinx.datetime.minus
import kotlinx.datetime.plus
import mx.ipn.upiicsa.estoycontigo.data.repository.MoodRepository
import mx.ipn.upiicsa.estoycontigo.domain.model.Emotion
import mx.ipn.upiicsa.estoycontigo.domain.model.MoodEntry
import mx.ipn.upiicsa.estoycontigo.ui.util.Dates

data class CalendarDay(val date: LocalDate, val entries: List<MoodEntry>) {
    /** Emoción más frecuente del día; en empate, la más reciente. */
    val main: Emotion? = entries.groupingBy { it.emotion }.eachCount().maxByOrNull { (e, n) ->
        n * 1000 - entries.indexOfFirst { it.emotion == e }
    }?.key
}

data class CalendarUiState(
    val firstOfMonth: LocalDate = Dates.today().let { LocalDate(it.year, it.month, 1) },
    /** Celdas del mes, con null para los huecos antes del día 1 (la semana empieza en lunes). */
    val cells: List<CalendarDay?> = emptyList(),
    val monthCounts: Map<Emotion, Int> = emptyMap(),
)

class CalendarViewModel(moods: MoodRepository) : ViewModel() {
    private val month = MutableStateFlow(Dates.today().let { LocalDate(it.year, it.month, 1) })

    val state: StateFlow<CalendarUiState> = combine(moods.entries, month) { entries, first ->
        val byDay = entries.groupBy { Dates.localDate(it.createdAt) }
        val last = first.plus(DatePeriod(months = 1)).minus(DatePeriod(days = 1))
        val days = (1..last.day).map { d -> LocalDate(first.year, first.month, d).let { CalendarDay(it, byDay[it].orEmpty()) } }
        CalendarUiState(
            firstOfMonth = first,
            cells = List(first.dayOfWeek.ordinal) { null } + days,
            monthCounts = days.flatMap { it.entries }.groupingBy { it.emotion }.eachCount(),
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), CalendarUiState())

    fun previousMonth() = shift(-1)
    fun nextMonth() = shift(1)

    private fun shift(months: Int) {
        val target = month.value.plus(DatePeriod(months = months))
        month.value = target
    }
}
