package mx.ipn.upiicsa.estoycontigo.ui.viewmodel

import mx.ipn.upiicsa.estoycontigo.domain.usecase.CopingTips
import mx.ipn.upiicsa.estoycontigo.platform.ReminderScheduler
import kotlinx.coroutines.launch
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.datetime.LocalDate
import mx.ipn.upiicsa.estoycontigo.data.prefs.PreferencesStore
import mx.ipn.upiicsa.estoycontigo.data.repository.MoodRepository
import mx.ipn.upiicsa.estoycontigo.domain.model.Emotion
import mx.ipn.upiicsa.estoycontigo.domain.model.Intervention
import mx.ipn.upiicsa.estoycontigo.domain.model.MoodEntry
import mx.ipn.upiicsa.estoycontigo.domain.usecase.InterventionCatalog
import mx.ipn.upiicsa.estoycontigo.domain.usecase.RiskDetector
import mx.ipn.upiicsa.estoycontigo.ui.util.Dates

data class DaySummary(val date: LocalDate, val emotion: Emotion?)

data class HomeUiState(
    val todayEntry: MoodEntry? = null,
    val week: List<DaySummary> = emptyList(),
    val streakDays: Int = 0,
    val recommended: Intervention = InterventionCatalog.box,
    val sustainedDistress: Boolean = false,
    val examMode: Boolean = false,
    val totalEntries: Int = 0,
    val userName: String = "",
    val todayTips: List<String> = emptyList(),
    val showNotificationPrompt: Boolean = false,
)

class HomeViewModel(
    private val moods: MoodRepository,
    private val prefs: PreferencesStore,
    private val reminders: ReminderScheduler,
) : ViewModel() {

    init {
        viewModelScope.launch {
            val s = prefs.currentSettings()
            // En iOS la serie de avisos por fecha de examen es finita: se repone al abrir la app.
            if (s.exams.isNotEmpty()) reminders.refreshExamReminders(s.examMode, s.exams)
            if (s.missingReminderEnabled) {
                val registeredToday = registeredToday()
                reminders.refreshMissingEntry(s.missingReminderHour, s.missingReminderMinute, registeredToday)
                if (!registeredToday) reminders.checkMissingSoon()
            }
        }
    }

    val state: StateFlow<HomeUiState> = combine(moods.entries, prefs.settings) { entries, settings ->
        val today = Dates.today()
        val byDay = entries.groupBy { Dates.localDate(it.createdAt) }
        val todayEntries = byDay[today].orEmpty()
        val todayEntry = todayEntries.firstOrNull()
        HomeUiState(
            todayEntry = todayEntry,
            week = Dates.lastDays(7).map { d -> DaySummary(d, byDay[d]?.firstOrNull()?.emotion) },
            streakDays = streak(byDay.keys, today),
            recommended = InterventionCatalog.recommendedFor(todayEntry?.emotion),
            sustainedDistress = RiskDetector.hasSustainedDistress(entries.take(5)),
            examMode = settings.examMode,
            totalEntries = entries.size,
            userName = settings.userName,
            todayTips = CopingTips.tipsForDay(todayEntries.map { it.emotion to it.tags }),
            showNotificationPrompt = !settings.notificationPromptShown && !settings.missingReminderEnabled,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HomeUiState())

    /** Respuesta a la invitación de Inicio para recibir el aviso cuando falta el registro del día. */
    fun answerNotificationPrompt(accept: Boolean) = viewModelScope.launch {
        prefs.setNotificationPromptShown()
        if (accept) {
            val s = prefs.currentSettings()
            prefs.setMissingReminder(true, s.missingReminderHour, s.missingReminderMinute)
            reminders.scheduleMissingEntry(s.missingReminderHour, s.missingReminderMinute)
            if (!registeredToday()) reminders.checkMissingSoon()
        }
    }

    private suspend fun registeredToday(): Boolean =
        moods.recent(1).firstOrNull()?.let { Dates.localDate(it.createdAt) == Dates.today() } == true

    private fun streak(days: Set<LocalDate>, today: LocalDate): Int {
        val ordered = Dates.lastDays(60).reversed()
        val start = if (today in days) 0 else 1
        var count = 0
        for (d in ordered.drop(start)) if (d in days) count++ else break
        return count
    }
}
