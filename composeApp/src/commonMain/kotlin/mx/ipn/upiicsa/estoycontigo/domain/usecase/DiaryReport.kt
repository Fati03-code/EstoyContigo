package mx.ipn.upiicsa.estoycontigo.domain.usecase

import kotlinx.datetime.LocalDate
import mx.ipn.upiicsa.estoycontigo.domain.model.Intensity
import mx.ipn.upiicsa.estoycontigo.domain.model.MoodEntry
import mx.ipn.upiicsa.estoycontigo.domain.model.MoodTag

/** Contenido del diario para exportarlo (PDF en Android). No incluye fotos. */
data class DiaryReport(val title: String, val subtitle: String, val days: List<Day>) {
    data class Day(val label: String, val items: List<Item>)
    data class Item(val time: String, val headline: String, val reasons: String, val note: String)

    companion object {
        fun build(
            userName: String,
            entries: List<MoodEntry>,
            generatedOn: String,
            localDate: (Long) -> LocalDate,
            dayLabel: (LocalDate) -> String,
            time: (Long) -> String,
        ): DiaryReport = DiaryReport(
            title = "Mi diario · Estoy Contigo",
            subtitle = listOf(userName.trim(), "Generado el $generatedOn", "${entries.size} registros")
                .filter { it.isNotBlank() }.joinToString(" · "),
            days = entries.sortedByDescending { it.createdAt }.groupBy { localDate(it.createdAt) }.map { (date, list) ->
                Day(dayLabel(date), list.map { e ->
                    Item(
                        time = time(e.createdAt),
                        headline = "${e.emotion.label} · intensidad ${Intensity.label(e.intensity).lowercase()}",
                        reasons = e.tags.joinToString(", ") {
                            if (it == MoodTag.OTRO && e.otherReason.isNotBlank()) "Otra cosa: ${e.otherReason}" else it.labelFor(e.emotion)
                        },
                        note = e.note.trim(),
                    )
                })
            },
        )
    }
}
