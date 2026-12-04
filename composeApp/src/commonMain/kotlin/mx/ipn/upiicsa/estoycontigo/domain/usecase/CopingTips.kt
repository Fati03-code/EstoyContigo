package mx.ipn.upiicsa.estoycontigo.domain.usecase

import mx.ipn.upiicsa.estoycontigo.domain.model.Emotion
import mx.ipn.upiicsa.estoycontigo.domain.model.MoodTag

/** Consejos breves (menos de 3 minutos) según cómo me siento y por qué. No sustituyen atención profesional. */
object CopingTips {

    private val difficult: Map<MoodTag, List<String>> = mapOf(
        MoodTag.EXAMENES to listOf(
            "Divide el temario en bloques de 25 minutos y empieza por el tema más corto.",
            "Antes de entrar al examen, haz 3 respiraciones lentas: inhala en 4 y exhala en 6.",
            "Recuerda: una calificación mide un examen, no lo que vales.",
        ),
        MoodTag.ENTREGAS to listOf(
            "Escribe la lista de pendientes y elige solo uno para los próximos 20 minutos.",
            "Pregunta a tu equipo o profesor por un avance parcial; pedir claridad es válido.",
            "Termina primero lo que vale más en la calificación.",
        ),
        MoodTag.CLASES to listOf(
            "Anota la duda que te preocupa y llévala a asesoría o al grupo.",
            "Entre clases, levántate, estira cuello y hombros 30 segundos.",
        ),
        MoodTag.TRANSPORTE to listOf(
            "Pon una canción tranquila y cuenta 5 cosas que ves por la ventana.",
            "Respira en cuadrado (4-4-4-4) mientras avanzas; nadie lo notará.",
            "Si el trayecto es largo, usa el tiempo para descansar los ojos, no para pendientes.",
        ),
        MoodTag.DINERO to listOf(
            "Escribe tus gastos fijos de la semana; ver el número reduce la incertidumbre.",
            "Pregunta en UPIICSA por becas y apoyos del IPN; muchos estudiantes los usan.",
        ),
        MoodTag.TRABAJO to listOf(
            "Separa un horario fijo para estudiar y otro para descansar, aunque sea corto.",
            "Habla con tus profesores si el horario laboral choca con entregas.",
        ),
        MoodTag.FAMILIA to listOf(
            "Pon en palabras lo que sientes con una frase: “Me siento… porque…”.",
            "Busca un espacio tranquilo 5 minutos antes de responder en una discusión.",
        ),
        MoodTag.AMISTADES to listOf(
            "Escríbele a alguien de confianza, aunque sea un mensaje corto.",
            "Está bien poner límites: tu bienestar también cuenta.",
        ),
        MoodTag.SUENO to listOf(
            "Hoy intenta dejar el celular 30 minutos antes de dormir.",
            "Una siesta de 15–20 minutos ayuda más que una de 2 horas.",
            "Evita café o bebidas energéticas después de las 5 pm.",
        ),
        MoodTag.SALUD to listOf(
            "Toma agua y come algo ligero; el cuerpo influye en cómo te sientes.",
            "Atención a la Salud de UPIICSA puede orientarte sin costo.",
        ),
        MoodTag.LOGRO to listOf(
            "Aunque el día sea difícil, reconoce lo que sí lograste.",
        ),
        MoodTag.SOLEDAD to listOf(
            "Escríbele hoy a una persona de confianza; un mensaje corto es suficiente.",
            "Orientación Juvenil de UPIICSA puede escucharte sin costo.",
            "Busca un espacio con otras personas, como la biblioteca o un club de la escuela.",
        ),
        MoodTag.RUTINA to listOf(
            "Agrega un detalle distinto a tu día: una canción nueva o un camino diferente.",
        ),
        MoodTag.OTRO to listOf(
            "Nombrar lo que sientes ayuda a regularlo: escríbelo en tu nota.",
            "Haz una pausa de respiración de 1 minuto en Micro-pausas.",
        ),
    )

    private val positive: Map<MoodTag, String> = mapOf(
        MoodTag.EXAMENES to "Anota qué te funcionó para estudiar; te servirá en el próximo examen.",
        MoodTag.ENTREGAS to "Celebra la entrega: date un descanso antes del siguiente pendiente.",
        MoodTag.TRANSPORTE to "Aprovecha el trayecto tranquilo para escuchar algo que disfrutes.",
        MoodTag.AMISTADES to "Agradece a esa persona; compartirlo multiplica el buen momento.",
        MoodTag.FAMILIA to "Guarda este momento en tu diario para recordarlo en días difíciles.",
        MoodTag.SUENO to "Dormir bien se nota: intenta repetir la misma hora hoy.",
        MoodTag.LOGRO to "Reconoce tu esfuerzo: escribe en tu nota qué hiciste para lograrlo.",
        MoodTag.CLASES to "Aprovecha la calma para repasar un tema que te cueste.",
        MoodTag.DESCANSO to "Mantén la misma hora para dormir; tu cuerpo lo agradece.",
        MoodTag.EJERCICIO to "Moverte ayuda a regular el estrés; intenta repetirlo esta semana.",
        MoodTag.TIEMPO_LIBRE to "Agenda otro rato para ti esta semana, aunque sean 15 minutos.",
        MoodTag.RUTINA to "La rutina también da estabilidad; nota algo pequeño que disfrutes hoy.",
    )

    private val generalPositive = listOf(
        "Toma 10 segundos para notar qué te hace sentir así.",
        "Guarda este registro: te recordará que los días buenos existen.",
    )

    private val generalDifficult = listOf(
        "Lo que sientes es válido y no tienes que resolverlo todo hoy.",
        "Una micro-pausa de 1 minuto puede bajar la tensión.",
    )

    private val generalNeutral = listOf(
        "Un día normal también cuenta: toma agua y estira la espalda 30 segundos.",
        "Piensa en algo sencillo que podrías disfrutar hoy, como una canción o una bebida caliente.",
    )

    const val CRISIS_TIP = "Si sientes que no puedes más, toca SOS: hay personas disponibles las 24 horas."

    fun tipsFor(emotion: Emotion, tags: Set<MoodTag>): List<String> {
        val ordered = tags.sortedBy { it.ordinal }
        val tips = if (emotion.isDifficult) {
            ordered.flatMap { difficult[it].orEmpty() }.ifEmpty { generalDifficult }
        } else if (emotion == Emotion.NEUTRAL) {
            ordered.flatMap { positive[it]?.let(::listOf) ?: difficult[it].orEmpty().take(2) }.ifEmpty { generalNeutral }
        } else {
            ordered.mapNotNull { positive[it] }.ifEmpty { generalPositive }
        }
        val limited = tips.distinct().take(5)
        return if (emotion == Emotion.MUY_MAL) listOf(CRISIS_TIP) + limited else limited
    }

    /** Tips de Leono para el día: combina los consejos de todos los registros de hoy, con el de crisis primero si aplica. */
    fun tipsForDay(entries: List<Pair<Emotion, Set<MoodTag>>>, limit: Int = 3): List<String> {
        val all = entries.flatMap { (e, tags) -> tipsFor(e, tags) }.distinct()
        return (all.filter { it == CRISIS_TIP } + all.filter { it != CRISIS_TIP }).take(limit)
    }
}
