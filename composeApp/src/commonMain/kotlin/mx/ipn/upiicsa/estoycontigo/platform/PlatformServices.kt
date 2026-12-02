package mx.ipn.upiicsa.estoycontigo.platform

import kotlinx.coroutines.flow.Flow
import mx.ipn.upiicsa.estoycontigo.domain.model.GeoPoint

/** Guarda fotos comprimidas en el almacenamiento privado de la app. */
interface PhotoStorage {
    suspend fun readBytes(path: String): ByteArray?
    suspend fun save(fileName: String, bytes: ByteArray): String
    suspend fun delete(path: String)
    suspend fun deleteAll()
}

/** Acelerómetro: agitar para registrar y nivel de movimiento durante la respiración. */
interface MotionSensor {
    val isAvailable: Boolean
    fun shakes(): Flow<Unit>
    /** Magnitud de movimiento (m/s² sin gravedad), suavizada. */
    fun movement(): Flow<Float>
}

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
