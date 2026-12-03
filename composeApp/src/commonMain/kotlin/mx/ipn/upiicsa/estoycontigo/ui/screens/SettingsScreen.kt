package mx.ipn.upiicsa.estoycontigo.ui.screens

import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Event
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.rememberDatePickerState
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import mx.ipn.upiicsa.estoycontigo.domain.model.ExamDate
import mx.ipn.upiicsa.estoycontigo.domain.usecase.ExamSchedule
import androidx.compose.material3.Icon
import androidx.compose.material.icons.Icons
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.ui.window.DialogProperties
import androidx.compose.material3.Checkbox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.IconButton
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberTimePickerState
import mx.ipn.upiicsa.estoycontigo.domain.model.TrustedContact
import mx.ipn.upiicsa.estoycontigo.ui.components.InfoCard
import mx.ipn.upiicsa.estoycontigo.ui.components.formatPhone
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import mx.ipn.upiicsa.estoycontigo.domain.model.ThemeMode
import mx.ipn.upiicsa.estoycontigo.platform.AppPermission
import mx.ipn.upiicsa.estoycontigo.platform.PermissionStatus
import mx.ipn.upiicsa.estoycontigo.platform.rememberPermissionRequester
import mx.ipn.upiicsa.estoycontigo.ui.components.PermissionRationaleDialog
import mx.ipn.upiicsa.estoycontigo.ui.components.SectionTitle
import mx.ipn.upiicsa.estoycontigo.ui.components.SelectableChipRow
import mx.ipn.upiicsa.estoycontigo.ui.theme.AppTheme
import mx.ipn.upiicsa.estoycontigo.ui.util.Dates
import mx.ipn.upiicsa.estoycontigo.ui.viewmodel.SettingsViewModel
import mx.ipn.upiicsa.estoycontigo.ui.viewmodel.SettingsUiState
import org.koin.compose.viewmodel.koinViewModel

private enum class TimeTarget { DAILY, MISSING }

@Composable
fun SettingsScreen(
    onBack: () -> Unit,
    onPrivacy: () -> Unit,
    onAccount: () -> Unit,
    onSignedOut: () -> Unit,
    onDataDeleted: () -> Unit,
    vm: SettingsViewModel = koinViewModel(),
) {
    val s by vm.state.collectAsStateWithLifecycle()
    val message by vm.message.collectAsStateWithLifecycle()
    val busy by vm.busy.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    val settings = s.settings
    var pendingAction by remember { mutableStateOf<(() -> Unit)?>(null) }
    var showNotifRationale by rememberSaveable { mutableStateOf(false) }
    var showDelete by rememberSaveable { mutableStateOf(false) }
    var showSignOut by rememberSaveable { mutableStateOf(false) }
    var editingTime by rememberSaveable { mutableStateOf<TimeTarget?>(null) }

    val notifications = rememberPermissionRequester(AppPermission.NOTIFICATIONS) { granted ->
        if (granted) pendingAction?.invoke()
        pendingAction = null
    }
    fun withNotifications(action: () -> Unit) {
        if (notifications.status == PermissionStatus.GRANTED) action()
        else { pendingAction = action; showNotifRationale = true }
    }

    editingTime?.let { target ->
        val (h, m) = if (target == TimeTarget.DAILY) settings.reminderHour to settings.reminderMinute
        else settings.missingReminderHour to settings.missingReminderMinute
        TimePickerDialog(h, m, onDismiss = { editingTime = null }) { hour, minute ->
            if (target == TimeTarget.DAILY) vm.setReminder(true, hour, minute) else vm.setMissingReminder(true, hour, minute)
            editingTime = null
        }
    }

    LaunchedEffect(message) {
        message?.let { snackbar.showSnackbar(it); vm.clearMessage() }
    }

    AppScreen(title = "Ajustes", onBack = onBack, snackbar = snackbar) { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            SectionTitle("Recordatorios")
            ToggleRow("Recordatorio diario “¿Cómo te sientes hoy?”", settings.reminderEnabled) { on ->
                if (on) withNotifications { vm.setReminder(true) } else vm.setReminder(false)
            }
            if (settings.reminderEnabled) {
                TimeRow(settings.reminderHour, settings.reminderMinute) { editingTime = TimeTarget.DAILY }
            }
            ToggleRow("Avisarme si aún no registro mi emoción del día", settings.missingReminderEnabled) { on ->
                if (on) withNotifications { vm.setMissingReminder(true) } else vm.setMissingReminder(false)
            }
            if (settings.missingReminderEnabled) {
                TimeRow(settings.missingReminderHour, settings.missingReminderMinute) { editingTime = TimeTarget.MISSING }
            }
            ToggleRow("Modo época de exámenes (una pausa sugerida al día)", settings.examMode) { on ->
                if (on) withNotifications { vm.setExamMode(true) } else vm.setExamMode(false)
            }
            ToggleRow("Resumen semanal de Leono (domingos, 19:00)", settings.weeklySummary) { on ->
                if (on) withNotifications { vm.setWeeklySummary(true) } else vm.setWeeklySummary(false)
            }
            Text("Las notificaciones no muestran tus emociones en la pantalla de bloqueo.",
                style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)

            HorizontalDivider(Modifier.padding(vertical = 8.dp))
            SectionTitle("Mis exámenes")
            ExamsSection(settings.exams, onAdd = vm::addExam, onRemove = vm::removeExam)

            HorizontalDivider(Modifier.padding(vertical = 8.dp))
            SectionTitle("Seguridad")
            ToggleRow(
                if (s.lockAvailable) "Bloquear la app con huella o PIN" else "Bloquear con huella o PIN (configura un bloqueo de pantalla en tu teléfono)",
                settings.appLock, enabled = s.lockAvailable || settings.appLock,
            ) { vm.setAppLock(it) }

            HorizontalDivider(Modifier.padding(vertical = 8.dp))
            SectionTitle("Interacción")
            ToggleRow(
                if (s.accelerometerAvailable) "Agitar el teléfono para registrar mi ánimo" else "Agitar para registrar (sin acelerómetro)",
                settings.shakeEnabled && s.accelerometerAvailable, enabled = s.accelerometerAvailable,
            ) { vm.setShake(it) }
            ToggleRow("Vibración suave al cambiar de fase", settings.hapticsEnabled) { vm.setHaptics(it) }
            Text("Tema", style = MaterialTheme.typography.bodyLarge)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ThemeMode.entries.forEach { m -> SelectableChipRow(m.label, settings.themeMode == m, { vm.setTheme(m) }) }
            }

            HorizontalDivider(Modifier.padding(vertical = 8.dp))
            SectionTitle("Cuenta y datos")
            Text(
                "Sesión iniciada: ${s.userName}" + (s.email?.let { " ($it)" } ?: " (cuenta guardada solo en este teléfono)"),
                style = MaterialTheme.typography.bodyMedium,
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = { showSignOut = true }) { Text("Cerrar sesión") }
            }
            TextButton(onClick = onPrivacy) { Text("Aviso de privacidad") }
            OutlinedButton(
                onClick = { showDelete = true },
                colors = androidx.compose.material3.ButtonDefaults.outlinedButtonColors(contentColor = AppTheme.extra.crisis),
                modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp),
            ) { Text("Borrar todos mis datos") }
            Spacer(Modifier.height(32.dp))
        }
    }

    if (showNotifRationale) {
        PermissionRationaleDialog(
            title = "Permitir notificaciones",
            text = "Para enviarte un recordatorio amable al día. Puedes desactivarlo cuando quieras.",
            permanentlyDenied = notifications.status == PermissionStatus.PERMANENTLY_DENIED,
            onConfirm = { showNotifRationale = false; notifications.request() },
            onOpenSettings = { showNotifRationale = false; vm.actions.openAppSettings() },
            onDismiss = { showNotifRationale = false; pendingAction = null },
        )
    }
    if (busy) {
        AlertDialog(
            onDismissRequest = {},
            properties = DialogProperties(dismissOnBackPress = false, dismissOnClickOutside = false),
            title = { Text("Procesando tu solicitud") },
            text = {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    CircularProgressIndicator(Modifier.size(24.dp), strokeWidth = 2.dp)
                    Text("Espera un momento; no cierres la app.")
                }
            },
            confirmButton = {},
        )
    }
    if (showSignOut) {
        SignOutConfirmDialog(s, onDismiss = { showSignOut = false }) { wipe ->
            showSignOut = false
            vm.signOut(wipe, onDataDeleted, onSignedOut)
        }
    }
    if (showDelete) {
        var includeCloud by rememberSaveable { mutableStateOf(s.email != null) }
        AlertDialog(
            onDismissRequest = { showDelete = false },
            title = { Text("¿Borrar todos tus datos?") },
            text = {
                Column {
                    Text("Se eliminarán tus registros, fotos y ajustes de este teléfono. Esta acción no se puede deshacer.")
                    if (s.email != null) {
                        Row(
                            Modifier.padding(top = 8.dp).toggleable(includeCloud, role = Role.Checkbox) { includeCloud = it },
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Checkbox(includeCloud, null)
                            Text("También borrar mi cuenta y respaldo en la nube")
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showDelete = false; vm.deleteAllData(includeCloud, onDataDeleted) }) { Text("Borrar") }
            },
            dismissButton = { TextButton(onClick = { showDelete = false }) { Text("Cancelar") } },
        )
    }
}

@Composable
private fun TimeRow(hour: Int, minute: Int, onEdit: () -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Icon(Icons.Outlined.Schedule, null, tint = MaterialTheme.colorScheme.primary)
        Spacer(Modifier.width(8.dp))
        Text("Hora: ${Dates.hhmm(hour, minute)}", style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
        TextButton(onClick = onEdit, modifier = Modifier.heightIn(min = 48.dp)) { Text("Cambiar hora") }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TimePickerDialog(hour: Int, minute: Int, onDismiss: () -> Unit, onConfirm: (Int, Int) -> Unit) {
    val state = rememberTimePickerState(initialHour = hour, initialMinute = minute, is24Hour = true)
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Elige la hora") },
        text = { TimePicker(state = state) },
        confirmButton = { TextButton(onClick = { onConfirm(state.hour, state.minute) }) { Text("Guardar") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } },
    )
}

@Composable
private fun ToggleRow(label: String, checked: Boolean, enabled: Boolean = true, onChange: (Boolean) -> Unit) {
    Row(
        Modifier.fillMaxWidth().heightIn(min = 56.dp).toggleable(checked, enabled = enabled, role = Role.Switch, onValueChange = onChange),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f).padding(end = 12.dp))
        Switch(checked = checked, onCheckedChange = null, enabled = enabled)
    }
}

@Composable
fun SignOutConfirmDialog(s: SettingsUiState, onDismiss: () -> Unit, onConfirm: (wipeLocal: Boolean) -> Unit) {
    var wipeLocal by rememberSaveable { mutableStateOf(s.cloudAvailable) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Cerrar sesión") },
        text = {
            Column {
                Text(
                    if (s.cloudAvailable) "Si otra persona usa este teléfono, borra tus registros, fotos y ajustes para que no los vea ni se guarden en su cuenta."
                    else "Tus registros quedarán protegidos con tu contraseña. Si marcas la casilla, se borrarán tus registros, fotos y la cuenta de este teléfono; no existe copia en la nube.",
                )
                Row(
                    Modifier.padding(top = 8.dp).toggleable(wipeLocal, role = Role.Checkbox) { wipeLocal = it },
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Checkbox(wipeLocal, null)
                    Text("Borrar también mis datos de este teléfono")
                }
                if (s.cloudAvailable && wipeLocal && s.pendingCount > 0) {
                    Text(
                        "Primero respaldaremos ${s.pendingCount} cambio(s) pendiente(s). Si no hay internet, la sesión seguirá abierta y no se borrará nada.",
                        style = MaterialTheme.typography.bodySmall,
                        color = AppTheme.extra.crisis,
                        modifier = Modifier.padding(top = 8.dp),
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(wipeLocal) }) { Text("Cerrar sesión") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } },
    )
}

/** Cierre de sesión desde el menú lateral: confirma, muestra el progreso y el resultado. */
@Composable
fun DrawerSignOut(
    show: Boolean,
    onDismiss: () -> Unit,
    onSignedOut: () -> Unit,
    onDataDeleted: () -> Unit,
    vm: SettingsViewModel = koinViewModel(),
) {
    val s by vm.state.collectAsStateWithLifecycle()
    val busy by vm.busy.collectAsStateWithLifecycle()
    val message by vm.message.collectAsStateWithLifecycle()
    if (show) {
        SignOutConfirmDialog(s, onDismiss = onDismiss) { wipe ->
            onDismiss()
            vm.signOut(wipe, onDataDeleted, onSignedOut)
        }
    }
    if (busy) {
        AlertDialog(
            onDismissRequest = {},
            properties = DialogProperties(dismissOnBackPress = false, dismissOnClickOutside = false),
            title = { Text("Cerrando sesión") },
            text = { CircularProgressIndicator(Modifier.size(24.dp), strokeWidth = 2.dp) },
            confirmButton = {},
        )
    }
    message?.let { m ->
        AlertDialog(
            onDismissRequest = vm::clearMessage,
            text = { Text(m) },
            confirmButton = { TextButton(onClick = vm::clearMessage) { Text("Aceptar") } },
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ExamsSection(exams: List<ExamDate>, onAdd: (String, LocalDate) -> Boolean, onRemove: (ExamDate) -> Unit) {
    val today = Dates.today()
    var subject by rememberSaveable { mutableStateOf("") }
    var dateText by rememberSaveable { mutableStateOf<String?>(null) }
    var picking by rememberSaveable { mutableStateOf(false) }
    val date = dateText?.let(LocalDate::parse)
    val upcoming = ExamSchedule.upcoming(exams, today)

    Text(
        if (ExamSchedule.isAutoActive(exams, today)) "El modo exámenes está activo por tus próximos exámenes."
        else "El modo exámenes se activa solo ${ExamSchedule.WINDOW_DAYS} días antes de cada examen.",
        style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    upcoming.forEach { exam ->
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(exam.subject, style = MaterialTheme.typography.bodyLarge)
                Text("${Dates.dayLabel(exam.date)} · ${ExamSchedule.countdown(exam, today)}",
                    style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            IconButton(onClick = { onRemove(exam) }) { Icon(Icons.Outlined.DeleteOutline, "Quitar examen de ${exam.subject}") }
        }
    }
    OutlinedTextField(
        value = subject, onValueChange = { subject = it.take(40) },
        label = { Text("Materia") }, singleLine = true, modifier = Modifier.fillMaxWidth(),
    )
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
        OutlinedButton(onClick = { picking = true }) {
            Icon(Icons.Outlined.Event, null)
            Spacer(Modifier.width(8.dp))
            Text(date?.let(Dates::dayLabel) ?: "Elegir fecha")
        }
        Button(enabled = subject.isNotBlank() && date != null, onClick = {
            if (date != null && onAdd(subject, date)) { subject = ""; dateText = null }
        }) { Text("Guardar") }
    }
    if (picking) {
        val state = rememberDatePickerState(
            selectableDates = object : SelectableDates {
                override fun isSelectableDate(utcTimeMillis: Long): Boolean = utcDate(utcTimeMillis) >= today
            },
        )
        DatePickerDialog(
            onDismissRequest = { picking = false },
            confirmButton = {
                TextButton(onClick = {
                    state.selectedDateMillis?.let { dateText = utcDate(it).toString() }
                    picking = false
                }) { Text("Aceptar") }
            },
            dismissButton = { TextButton(onClick = { picking = false }) { Text("Cancelar") } },
        ) { DatePicker(state = state) }
    }
}

private fun utcDate(millis: Long): LocalDate = kotlin.time.Instant.fromEpochMilliseconds(millis).toLocalDateTime(TimeZone.UTC).date
