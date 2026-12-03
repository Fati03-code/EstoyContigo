package mx.ipn.upiicsa.estoycontigo.domain.usecase

import kotlinx.datetime.LocalDate
import kotlinx.datetime.daysUntil
import mx.ipn.upiicsa.estoycontigo.domain.model.ExamDate

object ExamSchedule {
    /** Días antes del examen en los que se activa el modo exámenes. */
    const val WINDOW_DAYS = 7

    fun upcoming(exams: List<ExamDate>, today: LocalDate): List<ExamDate> =
        exams.filter { it.date >= today }.sortedBy { it.date }

    fun isAutoActive(exams: List<ExamDate>, today: LocalDate): Boolean =
        exams.any { today.daysUntil(it.date) in 0..WINDOW_DAYS }

    fun isActive(manual: Boolean, exams: List<ExamDate>, today: LocalDate): Boolean =
        manual || isAutoActive(exams, today)

    fun countdown(exam: ExamDate, today: LocalDate): String = when (val d = today.daysUntil(exam.date)) {
        0 -> "hoy"
        1 -> "mañana"
        else -> "en $d días"
    }

    /** Texto del aviso diario: menciona el examen más próximo y agrega la pausa sugerida. */
    fun reminderText(exams: List<ExamDate>, today: LocalDate, tip: String): String {
        val next = upcoming(exams, today).firstOrNull { today.daysUntil(it.date) <= WINDOW_DAYS } ?: return tip
        return "Tu examen de ${next.subject} es ${countdown(next, today)}. $tip"
    }
}
