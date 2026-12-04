package mx.ipn.upiicsa.estoycontigo.domain.usecase

import kotlinx.datetime.DatePeriod
import kotlinx.datetime.LocalDate
import kotlinx.datetime.minus
import mx.ipn.upiicsa.estoycontigo.domain.model.Emotion
import mx.ipn.upiicsa.estoycontigo.domain.model.MoodEntry
import mx.ipn.upiicsa.estoycontigo.domain.model.MoodTag

data class WeeklySummary(
    val daysRegistered: Int,
    val entries: Int,
    val mostFrequent: Emotion?,
    val topReason: MoodTag?,
) {
    val message: String
        get() = if (entries == 0) {
            "Esta semana no registraste tu ánimo. Leono te espera para empezar la próxima."
        } else buildString {
            append("Registraste tu ánimo $daysRegistered de 7 días.")
            mostFrequent?.let { append(" Tu estado más frecuente fue “${it.label}”.") }
            topReason?.let { append(" El motivo que más se repitió fue “${it.labelFor(mostFrequent ?: Emotion.NEUTRAL)}”.") }
            append(" Toca para ver tu semana en Mi diario.")
        }

    companion object {
        /** Resume los últimos 7 días (hoy incluido). [localDate] convierte la fecha de cada registro. */
        fun build(entries: List<MoodEntry>, today: LocalDate, localDate: (Long) -> LocalDate): WeeklySummary {
            val since = today.minus(DatePeriod(days = 6))
            val week = entries.filter { localDate(it.createdAt) in since..today }
            return WeeklySummary(
                daysRegistered = week.map { localDate(it.createdAt) }.distinct().size,
                entries = week.size,
                mostFrequent = week.groupingBy { it.emotion }.eachCount().maxByOrNull { it.value }?.key,
                topReason = week.flatMap { it.tags }.groupingBy { it }.eachCount().maxByOrNull { it.value }?.key,
            )
        }
    }
}
