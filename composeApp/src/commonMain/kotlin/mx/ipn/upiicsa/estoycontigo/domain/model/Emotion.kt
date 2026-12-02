package mx.ipn.upiicsa.estoycontigo.domain.model

/** Cómo me siento hoy, en cinco niveles. [intensity] alimenta la detección de malestar sostenido. */
enum class Emotion(val label: String, val description: String, val isDifficult: Boolean, val intensity: Int) {
    MUY_BIEN("Muy bien", "Con energía, contento o orgulloso de algo", false, 1),
    BIEN("Bien", "Tranquilo, en paz, sin grandes pendientes", false, 2),
    NEUTRAL("Neutral", "Ni bien ni mal, un día habitual", false, 3),
    MAL("Mal", "Preocupado, cansado, triste o frustrado", true, 4),
    MUY_MAL("Muy mal", "Me siento abrumado y me está costando mucho", true, 5);

    companion object {
        private val legacy = mapOf(
            "ALEGRIA" to MUY_BIEN, "CALMA" to BIEN,
            "TRISTEZA" to MAL, "ENOJO" to MAL, "ANSIEDAD" to MAL, "CANSANCIO" to MAL,
        )

        fun fromKey(key: String): Emotion? = entries.firstOrNull { it.name == key } ?: legacy[key]
    }
}

enum class MoodTag(val label: String) {
    EXAMENES("Exámenes"),
    ENTREGAS("Entregas y proyectos"),
    CLASES("Clases"),
    TRANSPORTE("Transporte"),
    DINERO("Dinero"),
    TRABAJO("Trabajo"),
    FAMILIA("Familia"),
    AMISTADES("Amistades y pareja"),
    SUENO("Sueño"),
    SALUD("Salud"),
    LOGRO("Un logro"),
    OTRO("Otra cosa");

    companion object {
        fun parse(csv: String): Set<MoodTag> =
            csv.split(',').mapNotNull { k -> entries.firstOrNull { it.name == k.trim() } }.toSet()

        fun toCsv(tags: Set<MoodTag>): String = tags.sortedBy { it.ordinal }.joinToString(",") { it.name }
    }
}

object Intensity {
    const val MIN = 1
    const val MAX = 5
    fun label(value: Int): String = when (value) {
        1 -> "Muy leve"
        2 -> "Leve"
        3 -> "Moderada"
        4 -> "Intensa"
        else -> "Muy intensa"
    }
}
