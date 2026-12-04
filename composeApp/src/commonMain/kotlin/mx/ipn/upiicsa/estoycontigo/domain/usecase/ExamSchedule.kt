package mx.ipn.upiicsa.estoycontigo.domain.usecase

import kotlinx.datetime.LocalDate
import kotlinx.datetime.daysUntil
import mx.ipn.upiicsa.estoycontigo.domain.model.ExamDate

object ExamSchedule {
    fun upcoming(exams: List<ExamDate>, today: LocalDate): List<ExamDate> =
        exams.filter { it.date >= today }.sortedBy { it.date }

    fun isAutoActive(exams: List<ExamDate>, today: LocalDate): Boolean =
        exams.any { inWindow(it, today) }

    fun inWindow(exam: ExamDate, today: LocalDate): Boolean = today.daysUntil(exam.date) in 0..exam.daysBefore

    fun daysLabel(days: Int): String = if (days == 1) "1 día" else "$days días"

    fun isActive(manual: Boolean, exams: List<ExamDate>, today: LocalDate): Boolean =
        manual || isAutoActive(exams, today)

    fun countdown(exam: ExamDate, today: LocalDate): String = when (val d = today.daysUntil(exam.date)) {
        0 -> "hoy"
        1 -> "mañana"
        else -> "en $d días"
    }

    /** Texto del aviso diario: menciona el examen más próximo e invita a la respiración; sin examen cercano usa la pausa sugerida. */
    fun reminderText(exams: List<ExamDate>, today: LocalDate, tip: String): String {
        val next = upcoming(exams, today).firstOrNull { inWindow(it, today) } ?: return tip
        return "Tu examen de ${next.subject} es ${countdown(next, today)}. Organiza tus pendientes y toca aquí para hacer una respiración antes de estudiar."
    }
}
