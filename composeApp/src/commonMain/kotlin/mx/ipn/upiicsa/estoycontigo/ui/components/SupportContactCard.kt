package mx.ipn.upiicsa.estoycontigo.ui.components

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Call
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Public
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import mx.ipn.upiicsa.estoycontigo.domain.model.SupportService
import mx.ipn.upiicsa.estoycontigo.domain.model.dialNumber
import mx.ipn.upiicsa.estoycontigo.platform.ExternalActions

/** Contacto de apoyo psicológico de la escuela, con teléfono, correo y página siempre visibles. */
@Composable
fun SchoolSupportCard(service: SupportService, actions: ExternalActions, title: String = service.name) {
    InfoCard(container = MaterialTheme.colorScheme.primaryContainer) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onPrimaryContainer)
            Text(service.description, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onPrimaryContainer)
            service.phone?.let { p ->
                Text("Teléfono: ${formatPhone(p)}" + (service.phoneExtension?.let { " ext. $it" } ?: ""),
                    style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onPrimaryContainer)
            }
            service.email?.let {
                Text("Correo: $it", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onPrimaryContainer)
            }
            Text(service.schedule, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onPrimaryContainer)
            Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                service.dialNumber?.let { p ->
                    Button(onClick = { actions.dial(p) }, modifier = Modifier.heightIn(min = 48.dp)) {
                        Icon(Icons.Outlined.Call, null); Spacer(Modifier.width(6.dp)); Text("Llamar")
                    }
                }
                service.email?.let { mail ->
                    OutlinedButton(onClick = { actions.sendEmail(mail) }, modifier = Modifier.heightIn(min = 48.dp)) {
                        Icon(Icons.Outlined.Email, null); Spacer(Modifier.width(6.dp)); Text("Correo")
                    }
                }
                service.website?.let { url ->
                    OutlinedButton(onClick = { actions.openUrl(url) }, modifier = Modifier.heightIn(min = 48.dp)) {
                        Icon(Icons.Outlined.Public, null); Spacer(Modifier.width(6.dp)); Text("Página web")
                    }
                }
            }
        }
    }
}

/** "5556242000" -> "55 5624 2000"; otros formatos se muestran tal cual. */
fun formatPhone(digits: String): String =
    if (digits.length == 10 && digits.all { it.isDigit() }) {
        if (digits.startsWith("800")) "${digits.take(3)} ${digits.substring(3, 6)} ${digits.substring(6)}"
        else "${digits.take(2)} ${digits.substring(2, 6)} ${digits.substring(6)}"
    }
    else digits
