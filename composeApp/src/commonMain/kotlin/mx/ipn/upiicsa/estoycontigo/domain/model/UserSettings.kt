package mx.ipn.upiicsa.estoycontigo.domain.model

enum class ThemeMode(val label: String) { SYSTEM("Sistema"), LIGHT("Claro"), DARK("Oscuro") }

data class UserSettings(
    val onboardingDone: Boolean = false,
    val disclaimerAccepted: Boolean = false,
    val accountStepDone: Boolean = false,
    val reminderEnabled: Boolean = false,
    val reminderHour: Int = 20,
    val reminderMinute: Int = 0,
    val examMode: Boolean = false,
    val shakeEnabled: Boolean = true,
    val hapticsEnabled: Boolean = true,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val missingReminderEnabled: Boolean = false,
    val missingReminderHour: Int = 21,
    val missingReminderMinute: Int = 0,
    val notificationPromptShown: Boolean = false,
    val trustedContacts: List<TrustedContact> = emptyList(),
    val exams: List<ExamDate> = emptyList(),
    val weeklySummary: Boolean = false,
    val appLock: Boolean = false,
    val ambientSound: String = "",
    val lastSyncAt: Long = 0L,
    val userName: String = "",
    val loggedIn: Boolean = false,
)

data class TrustedContact(val name: String, val phone: String)

/** Cuenta guardada solo en el teléfono cuando la nube no está configurada. */
data class LocalAccount(val name: String, val email: String, val passwordHash: String, val salt: String)

data class AuthSession(
    val uid: String,
    val email: String?,
    val idToken: String,
    val refreshToken: String,
    val expiresAtMillis: Long,
)
