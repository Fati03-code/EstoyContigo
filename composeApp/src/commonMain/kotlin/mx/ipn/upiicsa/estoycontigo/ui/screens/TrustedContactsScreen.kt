package mx.ipn.upiicsa.estoycontigo.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import mx.ipn.upiicsa.estoycontigo.domain.usecase.CredentialsValidator
import mx.ipn.upiicsa.estoycontigo.domain.model.TrustedContact
import mx.ipn.upiicsa.estoycontigo.ui.components.InfoCard
import mx.ipn.upiicsa.estoycontigo.ui.components.SectionTitle
import mx.ipn.upiicsa.estoycontigo.ui.components.formatPhone
import mx.ipn.upiicsa.estoycontigo.ui.viewmodel.SettingsViewModel
import org.koin.compose.viewmodel.koinViewModel

/** Directorio de personas de confianza del estudiante; aparecen en SOS para llamarles con un toque. */
@Composable
fun TrustedContactsScreen(onBack: () -> Unit, vm: SettingsViewModel = koinViewModel()) {
    val s by vm.state.collectAsStateWithLifecycle()
    val contacts = s.settings.trustedContacts
    var name by rememberSaveable { mutableStateOf("") }
    var phone by rememberSaveable { mutableStateOf("") }
    var phoneError by rememberSaveable { mutableStateOf(false) }

    AppScreen(title = "Directorio de confianza", onBack = onBack) { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).imePadding().verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text("Personas a las que puedes llamar cuando lo necesites. Aparecen en SOS y se guardan solo en tu teléfono.",
                style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            SectionTitle("Mis contactos")
            if (contacts.isEmpty()) {
                Text("Aún no tienes contactos guardados.", style = MaterialTheme.typography.bodyMedium)
            }
            contacts.forEach { contact ->
                TrustedContactRow(contact, onRemove = { vm.removeTrustedContact(contact) })
            }
            HorizontalDivider(Modifier.padding(vertical = 8.dp))
            SectionTitle(if (contacts.isEmpty()) "Agregar contacto" else "Agregar otro contacto")
            OutlinedTextField(name, { name = it }, label = { Text("Nombre") }, singleLine = true, modifier = Modifier.fillMaxWidth())
            OutlinedTextField(
                phone, { phone = it.trim().removePrefix("+52").filter(Char::isDigit).take(CredentialsValidator.PHONE_DIGITS); phoneError = false },
                label = { Text("Teléfono (10 dígitos)") }, singleLine = true,
                isError = phoneError,
                supportingText = {
                    val missing = CredentialsValidator.PHONE_DIGITS - phone.length
                    Text(when {
                        phoneError -> "El teléfono debe tener 10 dígitos"
                        phone.isEmpty() -> "Escribe los 10 dígitos, sin espacios"
                        missing > 0 -> if (missing == 1) "Falta 1 dígito" else "Faltan $missing dígitos"
                        else -> "Teléfono completo"
                    })
                },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone), modifier = Modifier.fillMaxWidth(),
            )
            Button(onClick = {
                if (vm.addTrustedContact(name, phone)) {
                    name = ""
                    phone = ""
                } else {
                    phoneError = true
                }
            }) { Text("Guardar contacto") }
        }
    }
}

@Composable
internal fun TrustedContactRow(contact: TrustedContact, onRemove: () -> Unit) {
    InfoCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Outlined.Person, null, tint = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(contact.name.ifBlank { "Contacto de confianza" }, style = MaterialTheme.typography.titleSmall)
                Text(formatPhone(contact.phone), style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            IconButton(onClick = onRemove) { Icon(Icons.Outlined.DeleteOutline, "Eliminar ${contact.name}") }
        }
    }
}
