package mx.ipn.upiicsa.estoycontigo.domain

import kotlinx.datetime.LocalDate
import mx.ipn.upiicsa.estoycontigo.data.prefs.decodeExams
import mx.ipn.upiicsa.estoycontigo.data.prefs.encodeExams
import mx.ipn.upiicsa.estoycontigo.domain.model.Emotion
import mx.ipn.upiicsa.estoycontigo.domain.model.ExamDate
import mx.ipn.upiicsa.estoycontigo.domain.model.MoodEntry
import mx.ipn.upiicsa.estoycontigo.domain.model.MoodTag
import mx.ipn.upiicsa.estoycontigo.domain.model.SyncState
import mx.ipn.upiicsa.estoycontigo.domain.usecase.ExamSchedule
import mx.ipn.upiicsa.estoycontigo.domain.usecase.WeeklySummary
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class ExamsAndWeeklyTest {
    private val today = LocalDate(2026, 12, 2)

    @Test
    fun examModeActivatesOnlyWithinWindow() {
        val exams = listOf(ExamDate("Cálculo", LocalDate(2026, 12, 9)))
        assertTrue(ExamSchedule.isAutoActive(exams, today))
        assertFalse(ExamSchedule.isAutoActive(exams, LocalDate(2026, 12, 1)))
        assertFalse(ExamSchedule.isAutoActive(exams, LocalDate(2026, 12, 10)))
        assertTrue(ExamSchedule.isActive(manual = true, exams = emptyList(), today = today))
        val soon = listOf(ExamDate("Química", LocalDate(2026, 12, 9), daysBefore = 3))
        assertFalse(ExamSchedule.isAutoActive(soon, today))
        assertTrue(ExamSchedule.isAutoActive(soon, LocalDate(2026, 12, 6)))
    }

    @Test
    fun reminderMentionsNextExam() {
        val exams = listOf(ExamDate("Física", LocalDate(2026, 12, 3)), ExamDate("Cálculo", LocalDate(2026, 12, 20)))
        assertEquals(
            "Tu examen de Física es mañana. Organiza tus pendientes y toca aquí para hacer una respiración antes de estudiar.",
            ExamSchedule.reminderText(exams, today, "Respira."),
        )
        assertEquals("Respira.", ExamSchedule.reminderText(exams.drop(1), today, "Respira."))
    }

    @Test
    fun examsSurviveEncoding() {
        val exams = listOf(ExamDate("Cálculo diferencial", LocalDate(2026, 12, 9)), ExamDate("Física", LocalDate(2027, 1, 15), daysBefore = 3))
        assertEquals(exams, decodeExams(encodeExams(exams)))
        assertEquals(listOf(ExamDate("Física", LocalDate(2027, 1, 15))), decodeExams("Física\u001F2027-01-15"))
        assertEquals(emptyList(), decodeExams(""))
    }

    @Test
    fun weeklySummaryCountsLastSevenDays() {
        // createdAt = día del mes de noviembre/diciembre codificado como yyyymmdd para la prueba.
        fun entry(ymd: Long, emotion: Emotion, tags: Set<MoodTag> = emptySet()) =
            MoodEntry("$ymd-$emotion", emotion, 3, "", tags, ymd, null, SyncState.SYNCED)
        val toDate = { ymd: Long -> LocalDate((ymd / 10000).toInt(), (ymd / 100 % 100).toInt(), (ymd % 100).toInt()) }
        val entries = listOf(
            entry(20261202, Emotion.MAL, setOf(MoodTag.OTRO)),
            entry(20261202, Emotion.MAL),
            entry(20261128, Emotion.BIEN, setOf(MoodTag.OTRO)),
            entry(20261120, Emotion.MUY_BIEN),
        )
        val summary = WeeklySummary.build(entries, today, toDate)
        assertEquals(3, summary.entries)
        assertEquals(2, summary.daysRegistered)
        assertEquals(Emotion.MAL, summary.mostFrequent)
        assertEquals(MoodTag.OTRO, summary.topReason)
        assertTrue(summary.message.startsWith("Registraste tu ánimo 2 de 7 días."))
        assertEquals(0, WeeklySummary.build(emptyList(), today, toDate).entries)
    }
}
