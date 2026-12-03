package mx.ipn.upiicsa.estoycontigo.domain.model

import kotlinx.datetime.LocalDate

/** Examen anotado por el estudiante; activa el modo exámenes de forma automática. */
data class ExamDate(val subject: String, val date: LocalDate)
