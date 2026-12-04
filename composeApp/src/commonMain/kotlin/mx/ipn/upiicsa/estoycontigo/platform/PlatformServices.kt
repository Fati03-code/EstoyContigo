package mx.ipn.upiicsa.estoycontigo.platform

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import mx.ipn.upiicsa.estoycontigo.domain.model.GeoPoint
import mx.ipn.upiicsa.estoycontigo.domain.usecase.DiaryReport
import mx.ipn.upiicsa.estoycontigo.domain.model.ExamDate

/** Guarda fotos comprimidas en el almacenamiento privado de la app. */
interface PhotoStorage {
    suspend fun readBytes(path: String): ByteArray?
    suspend fun save(fileName: String, bytes: ByteArray): String
    suspend fun delete(path: String)
    suspend fun deleteAll()
    /** Bytes de la foto para el respaldo, reducidos si es necesario para no pasar de [maxBytes]. */
    suspend fun readForBackup(path: String, maxBytes: Int): ByteArray? = readBytes(path)
}

/** Acelerómetro: agitar para registrar y nivel de movimiento durante la respiración. */
interface MotionSensor {
    val isAvailable: Boolean
    fun shakes(): Flow<Unit>
    /** Magnitud de movimiento (m/s² sin gravedad), suavizada. */
    fun movement(): Flow<Float>
    /** Movimiento y orientación: permite saber si el teléfono está quieto sobre una superficie plana. */
    fun readings(): Flow<MotionReading> = movement().map { MotionReading(it, flat = false) }
}

/** [movement] en m/s² sin gravedad; [flat] es verdadero si la pantalla mira hacia arriba o abajo. */
data class MotionReading(val movement: Float, val flat: Boolean)

interface LocationProvider {
    suspend fun currentLocation(): GeoPoint?
}

interface ReminderScheduler {
    fun scheduleDaily(hour: Int, minute: Int)
    fun cancelDaily()
    /** Aviso diario a la hora elegida, solo si ese día aún no hay registro de ánimo. */
    fun scheduleMissingEntry(hour: Int, minute: Int)
    fun cancelMissingEntry()
    /** Para plataformas que no pueden revisar el diario al momento del aviso (iOS): omite hoy si ya hay registro. */
    fun refreshMissingEntry(hour: Int, minute: Int, registeredToday: Boolean) = Unit
    /** Revisa en un minuto si falta el registro de hoy y, si falta, avisa. */
    fun checkMissingSoon()
    fun setExamMode(enabled: Boolean)
    /** Pide al sistema permiso para avisos a la hora exacta, si hace falta. */
    fun requestExactTiming() = Unit
    /** Reprograma los avisos de exámenes sin mostrar uno inmediato (al cambiar las fechas o el modo manual). */
    fun refreshExamReminders(manual: Boolean, exams: List<ExamDate>) = Unit
    /** Resumen semanal de Leono, los domingos a las 19:00. */
    fun setWeeklySummary(enabled: Boolean) = Unit
}

/** Bloqueo de la app con la huella, el rostro o el PIN/patrón del teléfono. */
interface AppLocker {
    val isAvailable: Boolean
    suspend fun authenticate(): Boolean
}

/** Exporta el diario (PDF en Android) y abre el menú para compartirlo. */
interface DiaryExporter {
    suspend fun share(report: DiaryReport): Boolean
}

/** Sonido ambiental en bucle durante la respiración. */
interface AmbientSound {
    fun play(name: String, bytes: ByteArray)
    fun stop()
}

interface SyncScheduler {
    /** Pide sincronizar en cuanto haya red (WorkManager en Android, NWPathMonitor en iOS). */
    fun requestSync()
    fun schedulePeriodic()
    fun cancelAll()
}

interface ConnectivityMonitor {
    val isOnline: Flow<Boolean>
}

interface ExternalActions {
    fun dial(phone: String)
    fun openWhatsApp(phone: String)
    fun sendEmail(email: String)
    fun openMap(latitude: Double, longitude: Double, label: String)
    fun openUrl(url: String)
    fun openAppSettings()
}

interface Haptics {
    fun tick()
}

fun nowMillis(): Long = kotlin.time.Clock.System.now().toEpochMilliseconds()
