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
    DESCANSO("Descansé bien"),
    EJERCICIO("Actividad física"),
    TIEMPO_LIBRE("Tiempo para mí"),
    RUTINA("Un día de rutina"),
    SOLEDAD("Soledad"),
    OTRO("Otra cosa");

    /** Etiqueta adaptada al estado elegido; por ejemplo, "Exámenes" en un día muy bueno es "Me fue bien en un examen". */
    fun labelFor(emotion: Emotion): String = reasonLabels[emotion]?.get(this) ?: label

    companion object {
        private val reasonLabels: Map<Emotion, Map<MoodTag, String>> = mapOf(
            Emotion.MUY_BIEN to linkedMapOf(
                LOGRO to "Logré algo importante",
                EXAMENES to "Me fue bien en un examen",
                ENTREGAS to "Terminé una entrega",
                AMISTADES to "Buen momento con amistades o pareja",
                FAMILIA to "Buen momento en familia",
                EJERCICIO to "Hice ejercicio",
                TIEMPO_LIBRE to "Tuve tiempo para mí",
                OTRO to "Otra cosa",
            ),
            Emotion.BIEN to linkedMapOf(
                DESCANSO to "Descansé bien",
                CLASES to "Las clases fueron tranquilas",
                TRANSPORTE to "Un trayecto sin contratiempos",
                AMISTADES to "Convivencia con amistades",
                FAMILIA to "Todo bien en casa",
                TIEMPO_LIBRE to "Tuve un rato libre",
                OTRO to "Otra cosa",
            ),
            Emotion.NEUTRAL to linkedMapOf(
                RUTINA to "Un día de rutina",
                CLASES to "Clases como siempre",
                TRANSPORTE to "Trayecto largo",
                SUENO to "Algo de cansancio",
                TRABAJO to "Trabajo o pendientes",
                OTRO to "Otra cosa",
            ),
            Emotion.MAL to linkedMapOf(
                EXAMENES to "Exámenes",
                ENTREGAS to "Entregas y proyectos",
                CLASES to "Clases",
                TRANSPORTE to "Transporte",
                DINERO to "Dinero",
                TRABAJO to "Trabajo",
                FAMILIA to "Familia",
                AMISTADES to "Amistades y pareja",
                SUENO to "Sueño",
                SALUD to "Salud",
                OTRO to "Otra cosa",
            ),
            Emotion.MUY_MAL to linkedMapOf(
                SOLEDAD to "Me siento solo o sola",
                EXAMENES to "Reprobé o temo reprobar",
                ENTREGAS to "No puedo con todos los pendientes",
                FAMILIA to "Problemas en casa",
                AMISTADES to "Una ruptura o un conflicto",
                DINERO to "Problemas de dinero",
                SALUD to "Mi salud me preocupa",
                SUENO to "No he podido dormir",
                OTRO to "Otra cosa",
            ),
        )

        /** Motivos que se ofrecen para cada estado, en orden de presentación. */
        fun forEmotion(emotion: Emotion): List<MoodTag> = reasonLabels[emotion]?.keys?.toList() ?: entries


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
