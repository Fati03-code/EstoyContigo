package mx.ipn.upiicsa.estoycontigo.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Event
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import mx.ipn.upiicsa.estoycontigo.domain.model.ExamDate
import mx.ipn.upiicsa.estoycontigo.domain.usecase.ExamSchedule
import mx.ipn.upiicsa.estoycontigo.platform.AppPermission
import mx.ipn.upiicsa.estoycontigo.platform.PermissionStatus
import mx.ipn.upiicsa.estoycontigo.platform.rememberPermissionRequester
import mx.ipn.upiicsa.estoycontigo.ui.components.Leono
import mx.ipn.upiicsa.estoycontigo.ui.components.PermissionRationaleDialog
import mx.ipn.upiicsa.estoycontigo.ui.components.SectionTitle
import mx.ipn.upiicsa.estoycontigo.ui.components.SelectableChipRow
import mx.ipn.upiicsa.estoycontigo.ui.util.Dates
import mx.ipn.upiicsa.estoycontigo.ui.viewmodel.SettingsViewModel
import org.koin.compose.viewmodel.koinViewModel

/** Fechas de exámenes: Leono avisa con la anticipación que elija el estudiante, junto con una respiración. */
@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ExamsScreen(onBack: () -> Unit, onSos: () -> Unit, vm: SettingsViewModel = koinViewModel()) {
    val s by vm.state.collectAsStateWithLifecycle()
    val message by vm.message.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    val settings = s.settings
    val today = Dates.today()
    var subject by rememberSaveable { mutableStateOf("") }
    var dateText by rememberSaveable { mutableStateOf<String?>(null) }
    var picking by rememberSaveable { mutableStateOf(false) }
    var planning by rememberSaveable { mutableStateOf(false) }
    var daysBefore by rememberSaveable { mutableIntStateOf(ExamDate.DEFAULT_DAYS_BEFORE) }
    val date = dateText?.let(LocalDate::parse)
    val upcoming = ExamSchedule.upcoming(settings.exams, today)

    var pendingAction by remember { mutableStateOf<(() -> Unit)?>(null) }
    var showNotifRationale by rememberSaveable { mutableStateOf(false) }
    val notifications = rememberPermissionRequester(AppPermission.NOTIFICATIONS) { granted ->
        if (granted) pendingAction?.invoke()
        pendingAction = null
    }
    fun withNotifications(action: () -> Unit) {
        if (notifications.status == PermissionStatus.GRANTED) action()
        else { pendingAction = action; showNotifRationale = true }
    }

    LaunchedEffect(message) {
        message?.let { snackbar.showSnackbar(it); vm.clearMessage() }
    }

    AppScreen(title = "Mis exámenes", onBack = onBack, onSos = onSos, snackbar = snackbar) { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).imePadding().verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                "Anota tus exámenes y Leono te recordará con anticipación, junto con una respiración para llegar con calma.",
                style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            ToggleRow("Modo época de exámenes (una pausa sugerida al día)", settings.examMode) { on ->
                if (on) withNotifications { vm.setExamMode(true) } else vm.setExamMode(false)
            }

            SectionTitle("Próximos exámenes")
            if (upcoming.isEmpty()) Text("Aún no tienes exámenes guardados.", style = MaterialTheme.typography.bodyMedium)
            upcoming.forEach { exam ->
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(exam.subject, style = MaterialTheme.typography.bodyLarge)
                        Text(
                            "${Dates.dayLabel(exam.date)} · ${ExamSchedule.countdown(exam, today)}",
                            style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Text(
                            "Aviso desde ${ExamSchedule.daysLabel(exam.daysBefore)} antes",
                            style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary,
                        )
                    }
                    IconButton(onClick = { vm.removeExam(exam) }) {
                        Icon(Icons.Outlined.DeleteOutline, "Quitar examen de ${exam.subject}")
                    }
                }
            }

            SectionTitle("Agregar examen")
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
                    daysBefore = ExamDate.DEFAULT_DAYS_BEFORE
                    planning = true
                }) { Text("Guardar") }
            }
        }
    }

    if (planning) {
        AlertDialog(
            onDismissRequest = { planning = false },
            icon = { Leono(size = 72.dp, animated = false, description = null) },
            title = { Text("Planifica con Leono") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        "Para evitar estrés y presión, te sugiero planificar tus tareas con tiempo. " +
                            "¿Con cuántos días de anticipación quieres que te recuerde tu examen?",
                    )
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        ExamDate.DAYS_BEFORE_OPTIONS.forEach { d ->
                            SelectableChipRow(ExamSchedule.daysLabel(d), selected = daysBefore == d, onClick = { daysBefore = d })
                        }
                    }
                    Text(
                        "Desde ese día recibirás un recordatorio diario con una técnica de respiración para que llegues preparado a tu examen.",
                        style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    planning = false
                    val d = date
                    if (d != null && vm.addExam(subject, d, daysBefore)) {
                        subject = ""; dateText = null
                        withNotifications { vm.refreshExamReminders() }
                    }
                }) { Text("Guardar recordatorio") }
            },
            dismissButton = { TextButton(onClick = { planning = false }) { Text("Cancelar") } },
        )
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

    if (showNotifRationale) {
        PermissionRationaleDialog(
            title = "Permitir notificaciones",
            text = "Para recordarte tus exámenes con anticipación. Puedes desactivarlo cuando quieras.",
            permanentlyDenied = notifications.status == PermissionStatus.PERMANENTLY_DENIED,
            onConfirm = { showNotifRationale = false; notifications.request() },
            onOpenSettings = { showNotifRationale = false; vm.actions.openAppSettings() },
            onDismiss = { showNotifRationale = false; pendingAction = null },
        )
    }
}

private fun utcDate(millis: Long): LocalDate =
    kotlin.time.Instant.fromEpochMilliseconds(millis).toLocalDateTime(TimeZone.UTC).date
