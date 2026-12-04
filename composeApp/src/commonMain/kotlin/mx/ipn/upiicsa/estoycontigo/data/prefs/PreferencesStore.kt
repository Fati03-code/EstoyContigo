package mx.ipn.upiicsa.estoycontigo.data.prefs

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import kotlinx.datetime.LocalDate
import mx.ipn.upiicsa.estoycontigo.domain.model.ExamDate
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import mx.ipn.upiicsa.estoycontigo.domain.model.AuthSession
import mx.ipn.upiicsa.estoycontigo.domain.model.LocalAccount
import mx.ipn.upiicsa.estoycontigo.domain.model.ThemeMode
import mx.ipn.upiicsa.estoycontigo.domain.model.TrustedContact
import mx.ipn.upiicsa.estoycontigo.domain.model.UserSettings
import okio.Path.Companion.toPath

const val DATASTORE_FILE = "estoycontigo.preferences_pb"

const val DATA_STORE_FILE = "estoycontigo.preferences_pb"

fun createDataStore(producePath: () -> String): DataStore<Preferences> =
    PreferenceDataStoreFactory.createWithPath(produceFile = { producePath().toPath() })

/** Preferencias del usuario (DataStore). Nunca guarda contenido emocional. */
class PreferencesStore(private val dataStore: DataStore<Preferences>) {

    private object Keys {
        val onboardingDone = booleanPreferencesKey("onboarding_done")
        val disclaimerAccepted = booleanPreferencesKey("disclaimer_accepted")
        val accountStepDone = booleanPreferencesKey("account_step_done")
        val reminderEnabled = booleanPreferencesKey("reminder_enabled")
        val reminderHour = intPreferencesKey("reminder_hour")
        val reminderMinute = intPreferencesKey("reminder_minute")
        val examMode = booleanPreferencesKey("exam_mode")
        val shakeEnabled = booleanPreferencesKey("shake_enabled")
        val hapticsEnabled = booleanPreferencesKey("haptics_enabled")
        val themeMode = stringPreferencesKey("theme_mode")
        val trustedName = stringPreferencesKey("trusted_contact_name")
        val trustedPhone = stringPreferencesKey("trusted_contact_phone")
        val trustedList = stringPreferencesKey("trusted_contacts")
        val exams = stringPreferencesKey("exam_dates")
        val weeklySummary = booleanPreferencesKey("weekly_summary")
        val appLock = booleanPreferencesKey("app_lock")
        val ambientSound = stringPreferencesKey("ambient_sound")
        val missingEnabled = booleanPreferencesKey("missing_reminder_enabled")
        val missingHour = intPreferencesKey("missing_reminder_hour")
        val missingMinute = intPreferencesKey("missing_reminder_minute")
        val notificationPromptShown = booleanPreferencesKey("notification_prompt_shown")
        val lastSyncAt = longPreferencesKey("last_sync_at")
        val directorySeedVersion = intPreferencesKey("directory_seed_version")
        val userName = stringPreferencesKey("user_name")
        val userNameEmail = stringPreferencesKey("user_name_email")
        val loggedIn = booleanPreferencesKey("logged_in")
        val localEmail = stringPreferencesKey("local_email")
        val localPasswordHash = stringPreferencesKey("local_password_hash")
        val localPasswordSalt = stringPreferencesKey("local_password_salt")

        val authUid = stringPreferencesKey("auth_uid")
        val authEmail = stringPreferencesKey("auth_email")
        val authIdToken = stringPreferencesKey("auth_id_token")
        val authRefreshToken = stringPreferencesKey("auth_refresh_token")
        val authExpiresAt = longPreferencesKey("auth_expires_at")
    }

    val settings: Flow<UserSettings> = dataStore.data.map { p ->
        UserSettings(
            onboardingDone = p[Keys.onboardingDone] ?: false,
            disclaimerAccepted = p[Keys.disclaimerAccepted] ?: false,
            accountStepDone = p[Keys.accountStepDone] ?: false,
            reminderEnabled = p[Keys.reminderEnabled] ?: false,
            reminderHour = p[Keys.reminderHour] ?: 20,
            reminderMinute = p[Keys.reminderMinute] ?: 0,
            examMode = p[Keys.examMode] ?: false,
            shakeEnabled = p[Keys.shakeEnabled] ?: true,
            hapticsEnabled = p[Keys.hapticsEnabled] ?: true,
            themeMode = ThemeMode.entries.firstOrNull { it.name == p[Keys.themeMode] } ?: ThemeMode.SYSTEM,
            missingReminderEnabled = p[Keys.missingEnabled] ?: false,
            missingReminderHour = p[Keys.missingHour] ?: 21,
            missingReminderMinute = p[Keys.missingMinute] ?: 0,
            notificationPromptShown = p[Keys.notificationPromptShown] ?: false,
            trustedContacts = p[Keys.trustedList]?.let(::decodeContacts) ?: legacyContact(p),
            exams = p[Keys.exams]?.let(::decodeExams) ?: emptyList(),
            weeklySummary = p[Keys.weeklySummary] ?: false,
            appLock = p[Keys.appLock] ?: false,
            ambientSound = p[Keys.ambientSound] ?: "",
            lastSyncAt = p[Keys.lastSyncAt] ?: 0L,
            userName = p[Keys.userName] ?: "",
            loggedIn = p[Keys.loggedIn] ?: !p[Keys.authUid].isNullOrBlank(),
        )
    }

    val session: Flow<AuthSession?> = dataStore.data.map { p ->
        val uid = p[Keys.authUid]
        val token = p[Keys.authIdToken]
        val refresh = p[Keys.authRefreshToken]
        if (uid.isNullOrBlank() || token.isNullOrBlank() || refresh.isNullOrBlank()) null
        else AuthSession(uid, p[Keys.authEmail], token, refresh, p[Keys.authExpiresAt] ?: 0L)
    }

    suspend fun currentSettings(): UserSettings = settings.first()
    suspend fun currentSession(): AuthSession? = session.first()

    suspend fun completeOnboarding() = dataStore.edit {
        it[Keys.onboardingDone] = true
        it[Keys.disclaimerAccepted] = true
    }

    suspend fun setAccountStepDone(done: Boolean) = dataStore.edit { it[Keys.accountStepDone] = done }
    suspend fun setReminder(enabled: Boolean, hour: Int, minute: Int) = dataStore.edit {
        it[Keys.reminderEnabled] = enabled
        it[Keys.reminderHour] = hour
        it[Keys.reminderMinute] = minute
    }
    suspend fun setExamMode(enabled: Boolean) = dataStore.edit { it[Keys.examMode] = enabled }
    suspend fun setShakeEnabled(enabled: Boolean) = dataStore.edit { it[Keys.shakeEnabled] = enabled }
    suspend fun setHapticsEnabled(enabled: Boolean) = dataStore.edit { it[Keys.hapticsEnabled] = enabled }
    suspend fun setThemeMode(mode: ThemeMode) = dataStore.edit { it[Keys.themeMode] = mode.name }
    suspend fun setMissingReminder(enabled: Boolean, hour: Int, minute: Int) = dataStore.edit {
        it[Keys.missingEnabled] = enabled
        it[Keys.missingHour] = hour
        it[Keys.missingMinute] = minute
    }
    suspend fun setNotificationPromptShown() = dataStore.edit { it[Keys.notificationPromptShown] = true }

    suspend fun setTrustedContacts(contacts: List<TrustedContact>) = dataStore.edit {
        it[Keys.trustedList] = encodeContacts(contacts)
        it.remove(Keys.trustedName)
        it.remove(Keys.trustedPhone)
    }

    suspend fun setExams(exams: List<ExamDate>) = dataStore.edit { it[Keys.exams] = encodeExams(exams) }
    suspend fun setWeeklySummary(enabled: Boolean) = dataStore.edit { it[Keys.weeklySummary] = enabled }
    suspend fun setAppLock(enabled: Boolean) = dataStore.edit { it[Keys.appLock] = enabled }
    suspend fun setAmbientSound(name: String) = dataStore.edit { it[Keys.ambientSound] = name }

    private fun legacyContact(p: Preferences): List<TrustedContact> {
        val phone = p[Keys.trustedPhone].orEmpty()
        return if (phone.isBlank()) emptyList() else listOf(TrustedContact(p[Keys.trustedName].orEmpty(), phone))
    }
    suspend fun setLastSyncAt(millis: Long) = dataStore.edit { it[Keys.lastSyncAt] = millis }

    suspend fun directorySeedVersion(): Int = dataStore.data.first()[Keys.directorySeedVersion] ?: 0
    suspend fun setDirectorySeedVersion(v: Int) = dataStore.edit { it[Keys.directorySeedVersion] = v }

    suspend fun localAccount(): LocalAccount? {
        val p = dataStore.data.first()
        val email = p[Keys.localEmail] ?: return null
        val hash = p[Keys.localPasswordHash] ?: return null
        val salt = p[Keys.localPasswordSalt] ?: return null
        return LocalAccount(p[Keys.userName] ?: "", email, hash, salt)
    }

    suspend fun saveLocalAccount(account: LocalAccount) = dataStore.edit {
        it[Keys.userName] = account.name
        it[Keys.localEmail] = account.email
        it[Keys.localPasswordHash] = account.passwordHash
        it[Keys.localPasswordSalt] = account.salt
    }

    suspend fun setLoggedIn(loggedIn: Boolean, userName: String? = null) = dataStore.edit {
        it[Keys.loggedIn] = loggedIn
        if (userName != null) it[Keys.userName] = userName
    }

    /** Correo de la cuenta en la nube a la que pertenece el nombre guardado; null si se desconoce. */
    suspend fun userNameEmail(): String? = dataStore.data.first()[Keys.userNameEmail]
    suspend fun setUserNameEmail(email: String) = dataStore.edit { it[Keys.userNameEmail] = email }

    suspend fun saveSession(session: AuthSession) = dataStore.edit {
        it[Keys.authUid] = session.uid
        session.email?.let { email -> it[Keys.authEmail] = email } ?: it.remove(Keys.authEmail)
        it[Keys.authIdToken] = session.idToken
        it[Keys.authRefreshToken] = session.refreshToken
        it[Keys.authExpiresAt] = session.expiresAtMillis
    }

    suspend fun clearSession() = dataStore.edit {
        it.remove(Keys.authUid)
        it.remove(Keys.authEmail)
        it.remove(Keys.authIdToken)
        it.remove(Keys.authRefreshToken)
        it.remove(Keys.authExpiresAt)
    }

    suspend fun clearAll() = dataStore.edit { it.clear() }
}

private const val FIELD_SEP = '\u001F'
private const val ROW_SEP = '\u001E'

internal fun encodeContacts(contacts: List<TrustedContact>): String =
    contacts.joinToString(ROW_SEP.toString()) { "${it.name.replace(FIELD_SEP, ' ').replace(ROW_SEP, ' ')}$FIELD_SEP${it.phone}" }

internal fun decodeContacts(raw: String): List<TrustedContact> =
    raw.split(ROW_SEP).mapNotNull { row ->
        val parts = row.split(FIELD_SEP)
        if (parts.size == 2 && parts[1].isNotBlank()) TrustedContact(parts[0], parts[1]) else null
    }

internal fun encodeExams(exams: List<ExamDate>): String =
    exams.joinToString(ROW_SEP.toString()) { "${it.subject.replace(FIELD_SEP, ' ').replace(ROW_SEP, ' ')}$FIELD_SEP${it.date}$FIELD_SEP${it.daysBefore}" }

internal fun decodeExams(raw: String): List<ExamDate> =
    raw.split(ROW_SEP).mapNotNull { row ->
        val parts = row.split(FIELD_SEP)
        if (parts.size !in 2..3) return@mapNotNull null
        runCatching {
            ExamDate(parts[0], LocalDate.parse(parts[1]), parts.getOrNull(2)?.toInt() ?: ExamDate.DEFAULT_DAYS_BEFORE)
        }.getOrNull()
    }
