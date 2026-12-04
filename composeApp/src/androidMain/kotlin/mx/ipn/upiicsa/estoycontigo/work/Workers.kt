package mx.ipn.upiicsa.estoycontigo.work

import mx.ipn.upiicsa.estoycontigo.domain.usecase.ExamSchedule
import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import mx.ipn.upiicsa.estoycontigo.data.prefs.PreferencesStore
import mx.ipn.upiicsa.estoycontigo.data.repository.MoodRepository
import mx.ipn.upiicsa.estoycontigo.ui.util.Dates
import mx.ipn.upiicsa.estoycontigo.data.sync.SyncManager
import mx.ipn.upiicsa.estoycontigo.data.sync.SyncResult

/** Sube los registros pendientes (naranja) cuando hay red; WorkManager reintenta con backoff exponencial. */
class SyncWorker(
    context: Context,
    params: WorkerParameters,
    private val syncManager: SyncManager,
) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result = when (syncManager.syncPending()) {
        is SyncResult.Success, is SyncResult.Skipped -> Result.success()
        is SyncResult.Partial -> if (runAttemptCount < 5) Result.retry() else Result.failure()
    }
}

class DailyReminderWorker(
    context: Context,
    params: WorkerParameters,
    private val prefs: PreferencesStore,
) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        if (prefs.currentSettings().reminderEnabled) Notifications.showDailyReminder(applicationContext)
        return Result.success()
    }
}

/** Avisa solo si la persona aún no registra su ánimo hoy. */
class MissingEntryWorker(
    context: Context,
    params: WorkerParameters,
    private val prefs: PreferencesStore,
    private val moods: MoodRepository,
) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        val settings = prefs.currentSettings()
        if (!settings.missingReminderEnabled || !settings.loggedIn) return Result.success()
        val registeredToday = moods.recent(1).firstOrNull()?.let { Dates.localDate(it.createdAt) == Dates.today() } == true
        if (!registeredToday) Notifications.showMissingEntry(applicationContext)
        return Result.success()
    }
}

class ExamModeWorker(
    context: Context,
    params: WorkerParameters,
    private val prefs: PreferencesStore,
) : CoroutineWorker(context, params) {
    override suspend fun doWork(): Result {
        val s = prefs.currentSettings()
        if (ExamSchedule.isActive(s.examMode, s.exams, Dates.today())) {
            Notifications.showExamTip(applicationContext, ExamSchedule.reminderText(s.exams, Dates.today(), EXAM_TIPS.random()))
        }
        return Result.success()
    }

    companion object {
        val EXAM_TIPS = listOf(
            "Antes de seguir estudiando, prueba un suspiro fisiológico: 60 segundos.",
            "Tu valor no depende de una calificación. ¿Una respiración cuadrada de 2 minutos?",
            "Entre clases: suelta hombros y mandíbula. Leono te guía en 90 segundos.",
            "¿Comiste y tomaste agua hoy? Cuidarte también es estudiar.",
            "Si el estrés se vuelve demasiado, Orientación Juvenil de UPIICSA puede escucharte.",
        )
    }
}
