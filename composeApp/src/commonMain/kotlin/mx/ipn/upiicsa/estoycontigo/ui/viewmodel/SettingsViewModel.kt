package mx.ipn.upiicsa.estoycontigo.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import mx.ipn.upiicsa.estoycontigo.data.prefs.PreferencesStore
import mx.ipn.upiicsa.estoycontigo.data.repository.AuthRepository
import mx.ipn.upiicsa.estoycontigo.data.repository.DirectoryRepository
import mx.ipn.upiicsa.estoycontigo.data.repository.MoodRepository
import mx.ipn.upiicsa.estoycontigo.data.sync.SyncManager
import mx.ipn.upiicsa.estoycontigo.domain.model.ThemeMode
import mx.ipn.upiicsa.estoycontigo.domain.model.UserSettings
import mx.ipn.upiicsa.estoycontigo.domain.usecase.CredentialsValidator
import mx.ipn.upiicsa.estoycontigo.platform.ExternalActions
import mx.ipn.upiicsa.estoycontigo.platform.AppLocker
import mx.ipn.upiicsa.estoycontigo.domain.model.ExamDate
import mx.ipn.upiicsa.estoycontigo.domain.usecase.ExamSchedule
import mx.ipn.upiicsa.estoycontigo.ui.util.Dates
import mx.ipn.upiicsa.estoycontigo.ui.util.AppLockState
import kotlinx.datetime.LocalDate
import mx.ipn.upiicsa.estoycontigo.platform.MotionSensor
import mx.ipn.upiicsa.estoycontigo.platform.ReminderScheduler
import mx.ipn.upiicsa.estoycontigo.domain.model.TrustedContact
import mx.ipn.upiicsa.estoycontigo.platform.SyncScheduler

data class SettingsUiState(
    val settings: UserSettings = UserSettings(),
    val email: String? = null,
    val cloudAvailable: Boolean = false,
    val accelerometerAvailable: Boolean = true,
    val pendingCount: Int = 0,
    val userName: String = "",
    val lockAvailable: Boolean = false,
)

class SettingsViewModel(
    private val prefs: PreferencesStore,
    private val reminders: ReminderScheduler,
    private val auth: AuthRepository,
    private val moods: MoodRepository,
    private val directory: DirectoryRepository,
    private val sync: SyncManager,
    private val syncScheduler: SyncScheduler,
    motion: MotionSensor,
    val actions: ExternalActions,
    private val locker: AppLocker,
    private val lockState: AppLockState,
) : ViewModel() {

    val state: StateFlow<SettingsUiState> = combine(prefs.settings, auth.session, moods.pendingCount) { s, session, pending ->
        SettingsUiState(s, session?.email, auth.isCloudAvailable, motion.isAvailable, pending, s.userName, locker.isAvailable)
    }.stateIn(viewModelScope, SharingStarted.Eagerly, SettingsUiState())

    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message.asStateFlow()
    fun clearMessage() { _message.value = null }

    /** Mientras se borra, la pantalla queda bloqueada para que no se creen registros que luego se eliminarían. */
    private val _busy = MutableStateFlow(false)
    val busy: StateFlow<Boolean> = _busy.asStateFlow()

    fun setReminder(enabled: Boolean, hour: Int = state.value.settings.reminderHour, minute: Int = state.value.settings.reminderMinute) {
        viewModelScope.launch {
            prefs.setReminder(enabled, hour, minute)
            if (enabled) {
                reminders.scheduleDaily(hour, minute)
                reminders.requestExactTiming()
            } else {
                reminders.cancelDaily()
            }
        }
    }

    fun setExamMode(enabled: Boolean) = viewModelScope.launch {
        prefs.setExamMode(enabled)
        reminders.setExamMode(enabled)
        reminders.refreshExamReminders(enabled, state.value.settings.exams)
        if (enabled) reminders.requestExactTiming()
    }

    fun setMissingReminder(
        enabled: Boolean,
        hour: Int = state.value.settings.missingReminderHour,
        minute: Int = state.value.settings.missingReminderMinute,
    ) = viewModelScope.launch {
        prefs.setMissingReminder(enabled, hour, minute)
        if (enabled) {
            reminders.scheduleMissingEntry(hour, minute)
            reminders.requestExactTiming()
        } else {
            reminders.cancelMissingEntry()
        }
    }

    /** Devuelve false si falta la materia; si se guarda, la pantalla limpia el formulario. */
    fun addExam(subject: String, date: LocalDate, daysBefore: Int = ExamDate.DEFAULT_DAYS_BEFORE): Boolean {
        if (subject.isBlank()) return false
        viewModelScope.launch {
            val exams = (state.value.settings.exams + ExamDate(subject.trim(), date, daysBefore)).sortedBy { it.date }
            saveExams(exams)
            _message.value = "Examen guardado. Leono te recordará ${ExamSchedule.daysLabel(daysBefore)} antes."
        }
        return true
    }

    fun refreshExamReminders() = viewModelScope.launch {
        reminders.refreshExamReminders(state.value.settings.examMode, state.value.settings.exams)
    }

    fun removeExam(exam: ExamDate) = viewModelScope.launch { saveExams(state.value.settings.exams - exam) }

    private suspend fun saveExams(exams: List<ExamDate>) {
        prefs.setExams(exams)
        reminders.refreshExamReminders(state.value.settings.examMode, exams)
    }

    fun setWeeklySummary(enabled: Boolean) = viewModelScope.launch {
        prefs.setWeeklySummary(enabled)
        reminders.setWeeklySummary(enabled)
    }

    /** Para activar o quitar el bloqueo se pide la huella o el PIN del teléfono. */
    fun setAppLock(enabled: Boolean) = viewModelScope.launch {
        if (!locker.isAvailable) {
            _message.value = "Configura un bloqueo de pantalla en tu teléfono para usar esta opción."
            return@launch
        }
        lockState.authenticating = true
        val ok = try { locker.authenticate() } finally { lockState.authenticating = false }
        if (ok) {
            lockState.locked.value = false
            prefs.setAppLock(enabled)
            _message.value = if (enabled) "La app pedirá tu huella o PIN al abrirse." else "Bloqueo desactivado."
        }
    }

    fun setShake(enabled: Boolean) = viewModelScope.launch { prefs.setShakeEnabled(enabled) }
    fun setHaptics(enabled: Boolean) = viewModelScope.launch { prefs.setHapticsEnabled(enabled) }
    fun setTheme(mode: ThemeMode) = viewModelScope.launch { prefs.setThemeMode(mode) }

    /** Devuelve false si el teléfono no es válido; si se guarda, la pantalla limpia el formulario. */
    fun addTrustedContact(name: String, phone: String): Boolean {
        if (phone.isBlank() || !CredentialsValidator.isValidPhone(phone)) return false
        val contact = TrustedContact(name.trim(), phone.filter { it.isDigit() || it == '+' })
        viewModelScope.launch {
            prefs.setTrustedContacts(state.value.settings.trustedContacts.filterNot { it.phone == contact.phone } + contact)
            _message.value = "Contacto de confianza guardado"
        }
        return true
    }

    fun removeTrustedContact(contact: TrustedContact) = viewModelScope.launch {
        prefs.setTrustedContacts(state.value.settings.trustedContacts - contact)
    }

    // NonCancellable: salir de Ajustes no debe dejar el cierre o el borrado a medias.
    /** En un teléfono compartido, [wipeLocal] evita que la siguiente cuenta vea o respalde este diario. */
    fun signOut(wipeLocal: Boolean, onWiped: () -> Unit, onSignedOut: () -> Unit) = viewModelScope.launch(NonCancellable) {
        if (!wipeLocal) {
            auth.signOut()
            _message.value = "Sesión cerrada. Tus registros siguen en este teléfono."
            onSignedOut()
            return@launch
        }
        _busy.value = true
        try {
            signOutAndWipe(onWiped)
        } finally {
            _busy.value = false
        }
    }

    private suspend fun signOutAndWipe(onWiped: () -> Unit) {
        if (auth.isCloudAvailable) runCatching { sync.syncPending() }
        val pending = moods.pendingCount.first()
        if (auth.isCloudAvailable && pending > 0) {
            _message.value = "No se pudieron respaldar $pending cambio(s). Conéctate a internet y vuelve a intentarlo, " +
                "o usa \"Borrar mis datos\" si no necesitas la copia."
            return
        }
        auth.signOut()
        wipeLocalData()
        _message.value = "Sesión cerrada y datos de este teléfono borrados."
        onWiped()
    }

    /** Derecho de cancelación: borra registros, fotos y preferencias (y la cuenta en la nube si se pide). */
    fun deleteAllData(includeCloud: Boolean, onDone: () -> Unit) = viewModelScope.launch(NonCancellable) {
        _busy.value = true
        try {
            deleteAll(includeCloud, onDone)
        } finally {
            _busy.value = false
        }
    }

    private suspend fun deleteAll(includeCloud: Boolean, onDone: () -> Unit) {
        var cloudOk = true
        if (includeCloud && auth.isCloudAvailable) {
            cloudOk = runCatching { sync.deleteAllRemote() }.getOrDefault(false)
        }
        wipeLocalData()
        _message.value = if (cloudOk) "Se eliminaron todos tus datos." else
            "Se borraron los datos del teléfono. No se pudo borrar la nube: revisa tu conexión e inténtalo de nuevo."
        onDone()
    }

    private suspend fun wipeLocalData() {
        syncScheduler.cancelAll()
        reminders.cancelDaily()
        reminders.cancelMissingEntry()
        reminders.setExamMode(false)
        reminders.refreshExamReminders(false, emptyList())
        reminders.setWeeklySummary(false)
        moods.deleteAllLocal()
        prefs.clearAll()
        directory.ensureSeeded()
    }
}
