package mx.ipn.upiicsa.estoycontigo.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import mx.ipn.upiicsa.estoycontigo.ui.components.InfoCard
import mx.ipn.upiicsa.estoycontigo.ui.components.Leono
import mx.ipn.upiicsa.estoycontigo.ui.components.LeonoMood
import mx.ipn.upiicsa.estoycontigo.ui.theme.AppTheme
import mx.ipn.upiicsa.estoycontigo.ui.util.firstName
import mx.ipn.upiicsa.estoycontigo.ui.viewmodel.AuthViewModel
import org.koin.compose.viewmodel.koinViewModel

/** Inicio de sesión obligatorio (o "Mi cuenta" si ya hay sesión). La sesión dura hasta que se cierra. */
@Composable
fun AccountScreen(
    canGoBack: Boolean,
    onBack: () -> Unit,
    onDone: () -> Unit,
    onCrisis: () -> Unit,
    onReset: () -> Unit,
    vm: AuthViewModel = koinViewModel(),
) {
    val s by vm.state.collectAsStateWithLifecycle()
    var showPassword by rememberSaveable { mutableStateOf(false) }
    var showReset by rememberSaveable { mutableStateOf(false) }
    val title = when {
        s.loggedIn -> "Mi cuenta"
        s.isSignUp -> "Crear cuenta"
        else -> "Iniciar sesión"
    }

    AppScreen(title = title, onBack = if (canGoBack) onBack else null) { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(horizontal = 24.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Leono(size = 110.dp, mood = if (s.loggedIn) LeonoMood.MUY_BIEN else LeonoMood.BIEN)
            if (s.loggedIn) {
                Text("Hola, ${s.userName.firstName()}", style = MaterialTheme.typography.headlineSmall)
                Text(
                    s.signedInEmail?.let { "Tus registros se respaldan de forma privada en la cuenta $it." }
                        ?: "Tu cuenta y tus registros se guardan solo en este teléfono.",
                    style = MaterialTheme.typography.bodyMedium, textAlign = TextAlign.Center,
                )
                Text("Puedes cerrar sesión desde Ajustes.", style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
                Button(onClick = onDone, modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)) { Text("Continuar") }
                return@Column
            }
            Text(
                if (s.isSignUp) "Soy Leono. Crea tu cuenta para que tu diario quede protegido y pueda saludarte por tu nombre."
                else "Soy Leono. Inicia sesión para continuar.",
                style = MaterialTheme.typography.bodyMedium, textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            if (!s.cloudAvailable) {
                InfoCard(container = MaterialTheme.colorScheme.secondaryContainer) {
                    Text("En esta versión la cuenta se guarda solo en este teléfono. La sesión permanece abierta hasta que la cierres.",
                        style = MaterialTheme.typography.bodyMedium)
                }
            }
            if (s.isSignUp) {
                OutlinedTextField(
                    value = s.name, onValueChange = vm::onName,
                    label = { Text("Nombre") }, singleLine = true,
                    isError = s.nameError != null,
                    supportingText = { Text(s.nameError ?: "Así te saludará Leono") },
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words, imeAction = ImeAction.Next),
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            OutlinedTextField(
                value = s.email, onValueChange = vm::onEmail,
                label = { Text("Correo") }, singleLine = true,
                isError = s.emailError != null,
                supportingText = s.emailError?.let { { Text(it) } },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Next),
                modifier = Modifier.fillMaxWidth(),
            )
            OutlinedTextField(
                value = s.password, onValueChange = vm::onPassword,
                label = { Text("Contraseña") }, singleLine = true,
                isError = s.passwordError != null,
                supportingText = { Text(s.passwordError ?: if (s.isSignUp) "Mínimo 8 caracteres" else "") },
                visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                trailingIcon = {
                    IconButton(onClick = { showPassword = !showPassword }) {
                        Icon(
                            if (showPassword) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                            if (showPassword) "Ocultar contraseña" else "Mostrar contraseña",
                        )
                    }
                },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { vm.submit(onDone) }),
                modifier = Modifier.fillMaxWidth(),
            )
            s.message?.let {
                Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite })
            }
            Button(
                onClick = { vm.submit(onDone) }, enabled = !s.isLoading,
                modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp),
            ) {
                if (s.isLoading) CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp)
                else Text(if (s.isSignUp) "Crear cuenta" else "Iniciar sesión")
            }
            TextButton(onClick = vm::toggleMode) {
                Text(if (s.isSignUp) "Ya tengo cuenta: iniciar sesión" else "No tengo cuenta: crear una")
            }
            if (!s.isSignUp) {
                TextButton(onClick = { if (s.cloudAvailable) vm.resetPassword() else showReset = true }) {
                    Text("Olvidé mi contraseña")
                }
            }
            Spacer(Modifier.height(4.dp))
            OutlinedButton(
                onClick = onCrisis,
                colors = ButtonDefaults.outlinedButtonColors(contentColor = AppTheme.extra.crisis),
                modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp),
            ) { Text("¿Necesitas ayuda ahora? (SOS)") }
        }
    }

    if (showReset) {
        AlertDialog(
            onDismissRequest = { showReset = false },
            title = { Text("Recuperar el acceso") },
            text = {
                Text("La cuenta de este teléfono no tiene copia en la nube, por lo que la contraseña no se puede recuperar. " +
                    "Puedes borrar los datos de este teléfono y crear una cuenta nueva. Tus registros anteriores se eliminarán.")
            },
            confirmButton = {
                TextButton(onClick = { showReset = false; vm.resetLocalAccount(onReset) }) {
                    Text("Borrar datos y empezar de nuevo", color = AppTheme.extra.crisis)
                }
            },
            dismissButton = { TextButton(onClick = { showReset = false }) { Text("Cancelar") } },
        )
    }
}
