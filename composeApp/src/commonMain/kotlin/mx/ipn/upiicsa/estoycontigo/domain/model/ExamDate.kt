package mx.ipn.upiicsa.estoycontigo.domain.model

import kotlinx.datetime.LocalDate

/** Examen anotado por el estudiante; Leono avisa desde [daysBefore] días antes de la fecha. */
data class ExamDate(val subject: String, val date: LocalDate, val daysBefore: Int = DEFAULT_DAYS_BEFORE) {
    companion object {
        const val DEFAULT_DAYS_BEFORE = 7
        val DAYS_BEFORE_OPTIONS = listOf(1, 3, 5, 7, 14)
    }
}
