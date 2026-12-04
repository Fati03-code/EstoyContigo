package mx.ipn.upiicsa.estoycontigo.work

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import mx.ipn.upiicsa.estoycontigo.data.prefs.PreferencesStore
import mx.ipn.upiicsa.estoycontigo.data.repository.MoodRepository
import mx.ipn.upiicsa.estoycontigo.ui.util.Dates
import org.koin.core.component.KoinComponent
import org.koin.core.component.get
import java.time.DayOfWeek
import java.time.LocalDateTime
import java.time.temporal.TemporalAdjusters
import mx.ipn.upiicsa.estoycontigo.domain.usecase.ExamSchedule
import mx.ipn.upiicsa.estoycontigo.domain.usecase.WeeklySummary
import java.time.LocalTime
import java.time.ZoneId

/**
 * Avisos a una hora del día con AlarmManager: WorkManager no garantiza la hora y Android
 * puede atrasar los trabajos periódicos varias horas. Cada alarma se reprograma al sonar.
 */
enum class ReminderKind(val requestCode: Int) { DAILY(2001), MISSING(2002), EXAM(2003), WEEKLY(2004) }

object ReminderAlarms {
    const val EXAM_HOUR = 12
    const val EXAM_MINUTE = 30
    private const val EXTRA_KIND = "kind"

    const val WEEKLY_HOUR = 19

    fun schedule(context: Context, kind: ReminderKind, hour: Int, minute: Int, dayOfWeek: DayOfWeek? = null) {
        val am = context.getSystemService(AlarmManager::class.java)
        val now = LocalDateTime.now()
        var next = now.with(LocalTime.of(hour, minute))
        if (dayOfWeek != null) next = next.with(TemporalAdjusters.nextOrSame(dayOfWeek))
        if (!next.isAfter(now)) next = if (dayOfWeek != null) next.plusWeeks(1) else next.plusDays(1)
        val at = next.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
        val pi = pending(context, kind)
        if (Build.VERSION.SDK_INT < 31 || am.canScheduleExactAlarms()) {
            am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, at, pi)
        } else {
            am.setWindow(AlarmManager.RTC_WAKEUP, at, 5 * 60_000L, pi)
        }
    }

    fun cancel(context: Context, kind: ReminderKind) {
        context.getSystemService(AlarmManager::class.java).cancel(pending(context, kind))
    }

    /** Vuelve a programar todos los avisos activos (al iniciar la app, al reiniciar el teléfono o al cambiar la hora). */
    suspend fun rescheduleAll(context: Context, prefs: PreferencesStore) {
        val s = prefs.currentSettings()
        if (s.reminderEnabled) schedule(context, ReminderKind.DAILY, s.reminderHour, s.reminderMinute) else cancel(context, ReminderKind.DAILY)
        if (s.missingReminderEnabled) schedule(context, ReminderKind.MISSING, s.missingReminderHour, s.missingReminderMinute)
        else cancel(context, ReminderKind.MISSING)
        val examsAhead = ExamSchedule.upcoming(s.exams, Dates.today()).isNotEmpty()
        if (s.examMode || examsAhead) schedule(context, ReminderKind.EXAM, EXAM_HOUR, EXAM_MINUTE) else cancel(context, ReminderKind.EXAM)
        if (s.weeklySummary) schedule(context, ReminderKind.WEEKLY, WEEKLY_HOUR, 0, DayOfWeek.SUNDAY)
        else cancel(context, ReminderKind.WEEKLY)
    }

    private fun pending(context: Context, kind: ReminderKind): PendingIntent =
        PendingIntent.getBroadcast(
            context, kind.requestCode,
            Intent(context, ReminderAlarmReceiver::class.java).putExtra(EXTRA_KIND, kind.name),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

    internal fun kindOf(intent: Intent): ReminderKind? =
        intent.getStringExtra(EXTRA_KIND)?.let { k -> ReminderKind.entries.firstOrNull { it.name == k } }
}

private val receiverScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

class ReminderAlarmReceiver : BroadcastReceiver(), KoinComponent {
    override fun onReceive(context: Context, intent: Intent) {
        val kind = ReminderAlarms.kindOf(intent) ?: return
        val result = goAsync()
        receiverScope.launch {
            try {
                val prefs = get<PreferencesStore>()
                val s = prefs.currentSettings()
                when (kind) {
                    ReminderKind.DAILY -> if (s.reminderEnabled) Notifications.showDailyReminder(context)
                    ReminderKind.MISSING -> if (s.missingReminderEnabled && s.loggedIn) {
                        val registeredToday = get<MoodRepository>().recent(1).firstOrNull()
                            ?.let { Dates.localDate(it.createdAt) == Dates.today() } == true
                        if (!registeredToday) Notifications.showMissingEntry(context)
                    }
                    ReminderKind.EXAM -> if (ExamSchedule.isActive(s.examMode, s.exams, Dates.today())) {
                        Notifications.showExamTip(
                            context,
                            ExamSchedule.reminderText(s.exams, Dates.today(), ExamModeWorker.EXAM_TIPS.random()),
                        )
                    }
                    ReminderKind.WEEKLY -> if (s.weeklySummary && s.loggedIn) {
                        val summary = WeeklySummary.build(get<MoodRepository>().recent(200), Dates.today(), Dates::localDate)
                        Notifications.showWeeklySummary(context, summary.message)
                    }
                }
                ReminderAlarms.rescheduleAll(context, prefs)
            } finally {
                result.finish()
            }
        }
    }
}

/** Reprograma los avisos tras reiniciar el teléfono, actualizar la app o cambiar la hora del sistema. */
class ReminderRescheduleReceiver : BroadcastReceiver(), KoinComponent {
    override fun onReceive(context: Context, intent: Intent) {
        val result = goAsync()
        receiverScope.launch {
            try {
                ReminderAlarms.rescheduleAll(context, get())
            } finally {
                result.finish()
            }
        }
    }
}
