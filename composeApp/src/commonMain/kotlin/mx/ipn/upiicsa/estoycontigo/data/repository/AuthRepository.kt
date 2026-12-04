package mx.ipn.upiicsa.estoycontigo.data.repository

import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import mx.ipn.upiicsa.estoycontigo.config.FirebaseConfig
import mx.ipn.upiicsa.estoycontigo.data.prefs.PreferencesStore
import mx.ipn.upiicsa.estoycontigo.data.remote.FirebaseAuthApi
import mx.ipn.upiicsa.estoycontigo.data.remote.RemoteException
import mx.ipn.upiicsa.estoycontigo.data.remote.authErrorToSpanish
import mx.ipn.upiicsa.estoycontigo.data.security.PasswordHasher
import mx.ipn.upiicsa.estoycontigo.domain.model.AuthSession
import mx.ipn.upiicsa.estoycontigo.domain.model.LocalAccount
import mx.ipn.upiicsa.estoycontigo.platform.nowMillis

/**
 * Inicio de sesión obligatorio. Con Firebase configurado usa Firebase Auth; si no, una cuenta
 * guardada solo en este teléfono (contraseña con hash y sal). La sesión dura hasta que se cierra.
 */
class AuthRepository(
    private val api: FirebaseAuthApi,
    private val prefs: PreferencesStore,
    private val config: FirebaseConfig,
) {
    private val refreshMutex = Mutex()

    val isCloudAvailable: Boolean get() = config.isConfigured
    val session: Flow<AuthSession?> = prefs.session

    suspend fun hasLocalAccount(): Boolean = prefs.localAccount() != null

    suspend fun signIn(email: String, password: String): Result<String> {
        val mail = email.trim()
        if (!config.isConfigured) {
            val account = prefs.localAccount()
            return when {
                account == null -> failure("No hay una cuenta en este teléfono. Crea una para continuar.")
                !account.email.equals(mail, ignoreCase = true) ||
                    !PasswordHasher.verify(password, account.salt, account.passwordHash) ->
                    failure("El correo o la contraseña no son correctos.")
                else -> {
                    prefs.setLoggedIn(true)
                    Result.success(account.name)
                }
            }
        }
        return runCloud {
            val r = api.signIn(mail, password)
            prefs.saveSession(AuthSession(r.localId, r.email ?: mail, r.idToken, r.refreshToken, expiry(r.expiresIn)))
            val remoteName = r.displayName?.trim().orEmpty()
            val owner = prefs.userNameEmail()
            // El nombre del teléfono solo se reutiliza si es de esta misma cuenta.
            val localName = prefs.currentSettings().userName.trim()
                .takeIf { owner == null || owner.equals(mail, ignoreCase = true) }.orEmpty()
            val name = remoteName.ifBlank { localName.ifBlank { mail.substringBefore('@') } }
            prefs.setLoggedIn(true, name)
            prefs.setUserNameEmail(mail)
            if (remoteName.isBlank() && localName.isNotBlank()) runCatching { api.updateDisplayName(r.idToken, localName) }
            name
        }
    }

    suspend fun signUp(name: String, email: String, password: String): Result<String> {
        val mail = email.trim()
        val cleanName = name.trim()
        if (!config.isConfigured) {
            val existing = prefs.localAccount()
            if (existing != null) {
                return failure("Ya existe una cuenta en este teléfono. Inicia sesión con ella o borra los datos del teléfono para empezar de nuevo.")
            }
            val salt = PasswordHasher.newSalt()
            prefs.saveLocalAccount(LocalAccount(cleanName, mail, PasswordHasher.hash(password, salt), salt))
            prefs.setLoggedIn(true, cleanName)
            return Result.success(cleanName)
        }
        return runCloud {
            val r = api.signUp(mail, password)
            prefs.saveSession(AuthSession(r.localId, r.email ?: mail, r.idToken, r.refreshToken, expiry(r.expiresIn)))
            // La sesión queda completa antes de las llamadas de red: si el estudiante
            // cierra sesión mientras terminan, no se vuelve a abrir el diario.
            prefs.setLoggedIn(true, cleanName)
            prefs.setUserNameEmail(mail)
            runCatching { api.updateDisplayName(r.idToken, cleanName) }
            runCatching { api.sendEmailVerification(r.idToken) }
            cleanName
        }
    }

    suspend fun sendPasswordReset(email: String): Result<Unit> = runCatching { api.sendPasswordReset(email.trim()) }
        .recoverCatching { throw IllegalStateException(authErrorToSpanish(it.message ?: "")) }

    /** Devuelve un ID token vigente, refrescándolo si está por expirar. */
    suspend fun validSession(): AuthSession? = refreshMutex.withLock {
        val current = prefs.currentSession() ?: return null
        if (current.expiresAtMillis - nowMillis() > 60_000) return current
        return try {
            val r = api.refresh(current.refreshToken)
            current.copy(idToken = r.idToken, refreshToken = r.refreshToken, expiresAtMillis = expiry(r.expiresIn))
                .also { prefs.saveSession(it) }
        } catch (e: RemoteException) {
            if (e.code in 400..403) {
                // Credenciales revocadas: se pide iniciar sesión de nuevo para reanudar el respaldo.
                prefs.clearSession()
                prefs.setLoggedIn(false)
            }
            null
        } catch (_: Exception) {
            null
        }
    }

    suspend fun deleteRemoteAccount(idToken: String) = api.deleteAccount(idToken)

    suspend fun signOut() = refreshMutex.withLock {
        prefs.clearSession()
        prefs.setLoggedIn(false)
    }

    private fun <T> failure(message: String): Result<T> = Result.failure(IllegalStateException(message))

    // Al guardar la sesión, la app navega a Inicio y cancela la pantalla de cuenta;
    // la operación debe terminar para no perder el nombre del estudiante.
    private suspend fun <T> runCloud(block: suspend () -> T): Result<T> =
        try {
            Result.success(withContext(NonCancellable) { block() })
        } catch (e: RemoteException) {
            Result.failure(IllegalStateException(authErrorToSpanish(e.message)))
        } catch (e: Exception) {
            Result.failure(IllegalStateException(authErrorToSpanish(e.message ?: "")))
        }

    private fun expiry(expiresIn: String) = nowMillis() + (expiresIn.toLongOrNull() ?: 3600L) * 1000
}
