package mx.ipn.upiicsa.estoycontigo.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.withContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import mx.ipn.upiicsa.estoycontigo.data.prefs.PreferencesStore
import mx.ipn.upiicsa.estoycontigo.data.repository.AuthRepository
import mx.ipn.upiicsa.estoycontigo.data.repository.DirectoryRepository
import mx.ipn.upiicsa.estoycontigo.data.repository.MoodRepository
import mx.ipn.upiicsa.estoycontigo.data.sync.SyncManager
import mx.ipn.upiicsa.estoycontigo.domain.usecase.CredentialsValidator
import mx.ipn.upiicsa.estoycontigo.domain.usecase.ValidationResult
import mx.ipn.upiicsa.estoycontigo.platform.ReminderScheduler
import mx.ipn.upiicsa.estoycontigo.platform.SyncScheduler

class OnboardingViewModel(private val prefs: PreferencesStore) : ViewModel() {
    fun complete(onDone: () -> Unit) {
        viewModelScope.launch {
            prefs.completeOnboarding()
            onDone()
        }
    }
}

data class AuthUiState(
    val isSignUp: Boolean = true,
    val name: String = "",
    val email: String = "",
    val password: String = "",
    val nameError: String? = null,
    val emailError: String? = null,
    val passwordError: String? = null,
    val message: String? = null,
    val isLoading: Boolean = false,
    val cloudAvailable: Boolean = true,
    val loggedIn: Boolean = false,
    val userName: String = "",
    val signedInEmail: String? = null,
)

class AuthViewModel(
    private val auth: AuthRepository,
    private val prefs: PreferencesStore,
    private val sync: SyncManager,
    private val syncScheduler: SyncScheduler,
    private val moods: MoodRepository,
    private val directory: DirectoryRepository,
    private val reminders: ReminderScheduler,
) : ViewModel() {
    private val _state = MutableStateFlow(AuthUiState(cloudAvailable = auth.isCloudAvailable))
    val state: StateFlow<AuthUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            if (!auth.isCloudAvailable && auth.hasLocalAccount()) _state.update { it.copy(isSignUp = false) }
        }
        viewModelScope.launch {
            combine(prefs.settings, auth.session) { settings, session -> Triple(settings.loggedIn, settings.userName, session?.email) }
                .collect { (loggedIn, name, email) ->
                    _state.update { it.copy(loggedIn = loggedIn, userName = name, signedInEmail = email) }
                }
        }
    }

    fun onName(v: String) = _state.update { it.copy(name = v, nameError = null, message = null) }
    fun onEmail(v: String) = _state.update { it.copy(email = v, emailError = null, message = null) }
    fun onPassword(v: String) = _state.update { it.copy(password = v, passwordError = null, message = null) }
    fun toggleMode() = _state.update {
        it.copy(isSignUp = !it.isSignUp, message = null, nameError = null, emailError = null, passwordError = null)
    }

    fun submit(onSuccess: () -> Unit) {
        val s = _state.value
        val validation = CredentialsValidator.validate(s.email, s.password, s.isSignUp, s.name)
        if (validation is ValidationResult.Invalid) {
            _state.update {
                it.copy(
                    nameError = validation.errors[CredentialsValidator.FIELD_NAME],
                    emailError = validation.errors[CredentialsValidator.FIELD_EMAIL],
                    passwordError = validation.errors[CredentialsValidator.FIELD_PASSWORD],
                )
            }
            return
        }
        _state.update { it.copy(isLoading = true, message = null) }
        viewModelScope.launch {
            val result = if (s.isSignUp) auth.signUp(s.name, s.email, s.password) else auth.signIn(s.email, s.password)
            result.onSuccess {
                prefs.setAccountStepDone(true)
                if (auth.isCloudAvailable) {
                    // Al iniciar sesión, Inicio reemplaza esta pantalla; la restauración no debe cancelarse.
                    withContext(NonCancellable) { runCatching { sync.restoreFromCloud() } }
                    syncScheduler.requestSync()
                }
                _state.update { it.copy(isLoading = false, password = "") }
                onSuccess()
            }.onFailure { e ->
                _state.update { it.copy(isLoading = false, message = e.message) }
            }
        }
    }

    fun resetPassword() {
        val email = _state.value.email
        if (CredentialsValidator.validate(email, "xxxxxxxx", false) is ValidationResult.Invalid) {
            _state.update { it.copy(emailError = "Escribe tu correo para enviarte el enlace.") }
            return
        }
        viewModelScope.launch {
            val r = auth.sendPasswordReset(email)
            _state.update {
                it.copy(message = r.fold({ "Te enviamos un correo para restablecer tu contraseña." }, { e -> e.message }))
            }
        }
    }

    /** Cuenta local sin recuperación: la única salida es borrar los datos del teléfono y empezar de nuevo. */
    fun resetLocalAccount(onDone: () -> Unit) = viewModelScope.launch(NonCancellable) {
        syncScheduler.cancelAll()
        reminders.cancelDaily()
        reminders.cancelMissingEntry()
        reminders.setExamMode(false)
        moods.deleteAllLocal()
        prefs.clearAll()
        directory.ensureSeeded()
        onDone()
    }
}
