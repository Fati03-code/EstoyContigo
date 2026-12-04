package mx.ipn.upiicsa.estoycontigo.work

import mx.ipn.upiicsa.estoycontigo.domain.model.ExamDate
import mx.ipn.upiicsa.estoycontigo.domain.usecase.ExamSchedule
import mx.ipn.upiicsa.estoycontigo.ui.util.Dates
import android.app.AlarmManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import mx.ipn.upiicsa.estoycontigo.platform.ReminderScheduler
import mx.ipn.upiicsa.estoycontigo.platform.SyncScheduler
import java.time.Duration
import java.time.LocalDateTime
import java.time.LocalTime
import java.util.concurrent.TimeUnit

class AndroidSyncScheduler(context: Context) : SyncScheduler {
    private val wm = WorkManager.getInstance(context)
    private val networkConstraint = Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build()

    override fun requestSync() {
        val request = OneTimeWorkRequestBuilder<SyncWorker>()
            .setConstraints(networkConstraint)
            .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 30, TimeUnit.SECONDS)
            .build()
        // APPEND_OR_REPLACE garantiza que un registro guardado durante una sincronización también se suba.
        wm.enqueueUniqueWork(SYNC_NOW, ExistingWorkPolicy.APPEND_OR_REPLACE, request)
    }

    override fun schedulePeriodic() {
        val request = PeriodicWorkRequestBuilder<SyncWorker>(6, TimeUnit.HOURS)
            .setConstraints(networkConstraint)
            .build()
        wm.enqueueUniquePeriodicWork(SYNC_PERIODIC, ExistingPeriodicWorkPolicy.KEEP, request)
    }

    override fun cancelAll() {
        wm.cancelUniqueWork(SYNC_NOW)
        wm.cancelUniqueWork(SYNC_PERIODIC)
    }

    companion object {
        const val SYNC_NOW = "sync_now"
        const val SYNC_PERIODIC = "sync_periodic"
    }
}

class AndroidReminderScheduler(private val context: Context) : ReminderScheduler {
    private val wm = WorkManager.getInstance(context)

    init {
        // Las versiones anteriores usaban trabajos periódicos de WorkManager; ahora son alarmas.
        listOf(DAILY, MISSING, EXAM).forEach(wm::cancelUniqueWork)
    }

    override fun scheduleDaily(hour: Int, minute: Int) = ReminderAlarms.schedule(context, ReminderKind.DAILY, hour, minute)

    override fun cancelDaily() = ReminderAlarms.cancel(context, ReminderKind.DAILY)

    override fun scheduleMissingEntry(hour: Int, minute: Int) = ReminderAlarms.schedule(context, ReminderKind.MISSING, hour, minute)

    override fun cancelMissingEntry() {
        ReminderAlarms.cancel(context, ReminderKind.MISSING)
        wm.cancelUniqueWork(MISSING_SOON)
    }

    override fun checkMissingSoon() {
        val request = OneTimeWorkRequestBuilder<MissingEntryWorker>()
            .setInitialDelay(1, TimeUnit.MINUTES)
            .build()
        wm.enqueueUniqueWork(MISSING_SOON, ExistingWorkPolicy.REPLACE, request)
    }

    override fun setExamMode(enabled: Boolean) {
        if (enabled) {
            ReminderAlarms.schedule(context, ReminderKind.EXAM, ReminderAlarms.EXAM_HOUR, ReminderAlarms.EXAM_MINUTE)
            // Primera pausa sugerida al activar el modo, para confirmar que los avisos llegan.
            Notifications.showExamTip(context, ExamModeWorker.EXAM_TIPS.random())
        } else {
            ReminderAlarms.cancel(context, ReminderKind.EXAM)
        }
    }

    override fun refreshExamReminders(manual: Boolean, exams: List<ExamDate>) {
        if (manual || ExamSchedule.upcoming(exams, Dates.today()).isNotEmpty()) ReminderAlarms.schedule(context, ReminderKind.EXAM, ReminderAlarms.EXAM_HOUR, ReminderAlarms.EXAM_MINUTE)
        else ReminderAlarms.cancel(context, ReminderKind.EXAM)
    }

    override fun setWeeklySummary(enabled: Boolean) {
        if (enabled) ReminderAlarms.schedule(context, ReminderKind.WEEKLY, ReminderAlarms.WEEKLY_HOUR, 0, java.time.DayOfWeek.SUNDAY)
        else ReminderAlarms.cancel(context, ReminderKind.WEEKLY)
    }

    override fun requestExactTiming() {
        if (Build.VERSION.SDK_INT < 31) return
        if (context.getSystemService(AlarmManager::class.java).canScheduleExactAlarms()) return
        context.startActivity(
            Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM, Uri.parse("package:${context.packageName}"))
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
        )
    }

    private fun delayUntil(hour: Int, minute: Int): Long {
        val now = LocalDateTime.now()
        var next = now.with(LocalTime.of(hour, minute))
        if (!next.isAfter(now)) next = next.plusDays(1)
        return Duration.between(now, next).toMillis()
    }

    companion object {
        const val DAILY = "daily_reminder"
        const val EXAM = "exam_mode"
        const val MISSING = "missing_entry"
        const val MISSING_SOON = "missing_entry_soon"
    }
}
