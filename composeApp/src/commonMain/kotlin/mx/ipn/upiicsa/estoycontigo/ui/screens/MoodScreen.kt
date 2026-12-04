package mx.ipn.upiicsa.estoycontigo.ui.screens

import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.ui.semantics.stateDescription
import mx.ipn.upiicsa.estoycontigo.domain.model.Intensity
import androidx.compose.foundation.layout.Arrangement
import mx.ipn.upiicsa.estoycontigo.ui.theme.colors
import mx.ipn.upiicsa.estoycontigo.ui.components.EmotionFace
import mx.ipn.upiicsa.estoycontigo.domain.usecase.CopingTips
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.PhotoCamera
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import mx.ipn.upiicsa.estoycontigo.domain.model.Emotion
import mx.ipn.upiicsa.estoycontigo.domain.model.MoodTag
import mx.ipn.upiicsa.estoycontigo.domain.usecase.MoodValidator
import mx.ipn.upiicsa.estoycontigo.domain.usecase.RiskLevel
import mx.ipn.upiicsa.estoycontigo.platform.AppPermission
import mx.ipn.upiicsa.estoycontigo.platform.ExternalActions
import mx.ipn.upiicsa.estoycontigo.platform.PermissionStatus
import mx.ipn.upiicsa.estoycontigo.platform.photoModel
import mx.ipn.upiicsa.estoycontigo.platform.rememberCameraLauncher
import mx.ipn.upiicsa.estoycontigo.platform.rememberPermissionRequester
import mx.ipn.upiicsa.estoycontigo.ui.components.EmotionCard
import mx.ipn.upiicsa.estoycontigo.ui.components.InfoCard
import mx.ipn.upiicsa.estoycontigo.ui.components.Leono
import mx.ipn.upiicsa.estoycontigo.ui.components.LeonoMood
import mx.ipn.upiicsa.estoycontigo.ui.components.PermissionRationaleDialog
import mx.ipn.upiicsa.estoycontigo.ui.components.SectionTitle
import mx.ipn.upiicsa.estoycontigo.ui.components.SelectableChipRow
import mx.ipn.upiicsa.estoycontigo.ui.components.toLeonoMood
import mx.ipn.upiicsa.estoycontigo.ui.theme.AppTheme
import mx.ipn.upiicsa.estoycontigo.ui.viewmodel.MoodViewModel
import mx.ipn.upiicsa.estoycontigo.ui.viewmodel.SavedOutcome
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MoodScreen(
    onClose: () -> Unit,
    onOpenIntervention: (String) -> Unit,
    onCrisis: () -> Unit,
    onDirectory: () -> Unit,
    vm: MoodViewModel = koinViewModel(),
) {
    val s by vm.state.collectAsStateWithLifecycle()
    val actions = koinInject<ExternalActions>()
    var showCameraRationale by rememberSaveable { mutableStateOf(false) }
    val launchCamera = rememberCameraLauncher { path -> vm.setPhoto(path) }
    val cameraPermission = rememberPermissionRequester(AppPermission.CAMERA) { granted -> if (granted) launchCamera() }

    var showReasons by rememberSaveable { mutableStateOf(false) }

    val saved = s.saved
    if (saved != null) {
        SavedView(saved, onClose, onOpenIntervention, onCrisis, onDirectory)
        return
    }

    AppScreen(title = "¿Cómo te sientes?", onBack = onClose, onSos = onCrisis) { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Leono(size = 72.dp, mood = s.emotion.toLeonoMood())
                Spacer(Modifier.width(8.dp))
                Text("Elige cómo te sientes con Leono. Todas las respuestas son válidas.", style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Emotion.entries.chunked(3).forEach { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    row.forEach { e ->
                        EmotionCard(
                            e, selected = s.emotion == e,
                            onClick = { vm.selectEmotion(e); showReasons = true },
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
            s.errors[MoodValidator.FIELD_EMOTION]?.let {
                Text(it, color = MaterialTheme.colorScheme.error, modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite })
            }

            s.emotion?.let { emotion ->
                ReasonSummary(emotion, s.tags, s.otherReason, onEdit = { showReasons = true })
                s.errors[MoodValidator.FIELD_OTHER]?.let {
                    Text(it, color = MaterialTheme.colorScheme.error, modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite })
                }
                IntensitySlider(emotion, s.intensity, vm::setIntensity)
            }

            SectionTitle("Nota para ti (opcional)")
            OutlinedTextField(
                value = s.note, onValueChange = vm::setNote,
                placeholder = { Text("¿Qué pasó hoy? Escribe lo que necesites expresar.") },
                minLines = 3, modifier = Modifier.fillMaxWidth(),
                isError = s.errors.containsKey(MoodValidator.FIELD_NOTE),
                supportingText = { Text("${s.note.length}/${MoodValidator.NOTE_MAX_LENGTH}") },
            )

            SectionTitle("Foto del día (opcional)")
            if (s.photoPath != null) {
                Box {
                    AsyncImage(
                        model = photoModel(s.photoPath!!), contentDescription = "Foto adjunta al registro",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxWidth().height(200.dp).clip(MaterialTheme.shapes.large),
                    )
                    FilledTonalIconButton(onClick = vm::removePhoto, modifier = Modifier.align(Alignment.TopEnd).padding(8.dp)) {
                        Icon(Icons.Outlined.Close, "Quitar foto")
                    }
                }
            } else {
                OutlinedButton(
                    onClick = {
                        if (cameraPermission.status == PermissionStatus.GRANTED) launchCamera() else showCameraRationale = true
                    },
                    modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp),
                ) {
                    Icon(Icons.Outlined.PhotoCamera, null)
                    Spacer(Modifier.width(8.dp))
                    Text("Tomar foto: un cielo, tu café, algo que te dio paz")
                }
            }
            Text("La foto se guarda privada en tu teléfono y sin datos de ubicación.",
                style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)

            s.errors["general"]?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            Button(
                onClick = vm::save, enabled = !s.isSaving,
                modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp),
            ) { Text("Guardar registro") }
            Spacer(Modifier.height(24.dp))
        }
    }

    val selected = s.emotion
    if (showReasons && selected != null) {
        ReasonSheet(selected, s.tags, s.otherReason, onOtherChange = vm::setOtherReason, otherError = s.errors[MoodValidator.FIELD_OTHER], onToggle = vm::toggleTag, onDismiss = { showReasons = false }, onCrisis = onCrisis)
    }

    if (showCameraRationale) {
        PermissionRationaleDialog(
            title = "Usar la cámara",
            text = "Estoy Contigo usa la cámara solo cuando tú decides tomar una foto para tu diario. La foto no se comparte con nadie.",
            permanentlyDenied = cameraPermission.status == PermissionStatus.PERMANENTLY_DENIED,
            onConfirm = { showCameraRationale = false; cameraPermission.request() },
            onOpenSettings = { showCameraRationale = false; actions.openAppSettings() },
            onDismiss = { showCameraRationale = false },
        )
    }
}

@Composable
private fun SavedView(
    saved: SavedOutcome,
    onClose: () -> Unit,
    onOpenIntervention: (String) -> Unit,
    onCrisis: () -> Unit,
    onDirectory: () -> Unit,
) {
    AppScreen(title = "Registro guardado", onBack = onClose, onSos = onCrisis) { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).verticalScroll(rememberScrollState()).padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            when (saved.risk) {
                RiskLevel.POSSIBLE_CRISIS -> {
                    Leono(size = 120.dp, mood = LeonoMood.BIEN)
                    InfoCard(container = AppTheme.extra.crisis.copy(alpha = 0.12f)) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Gracias por confiarlo. No estás sola ni solo.", style = MaterialTheme.typography.titleLarge)
                            Text(
                                "Lo que escribiste suena muy doloroso. Hablar ahora con una persona puede ayudarte. " +
                                    "Las líneas son gratuitas, confidenciales y atienden las 24 horas.",
                                style = MaterialTheme.typography.bodyLarge,
                            )
                        }
                    }
                    Button(onClick = onCrisis, modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp)) {
                        Text("Hablar con alguien ahora")
                    }
                    OutlinedButton(onClick = { onOpenIntervention("suspiro") }, modifier = Modifier.fillMaxWidth()) {
                        Text("Primero respirar 1 minuto con Leono")
                    }
                }
                RiskLevel.SUSTAINED_DISTRESS -> {
                    Leono(size = 120.dp, mood = LeonoMood.BIEN)
                    Text("Han sido días difíciles", style = MaterialTheme.typography.headlineSmall, textAlign = TextAlign.Center)
                    Text(
                        "Notamos varios registros difíciles seguidos. Pedir apoyo es una muestra de fuerza: " +
                            "Orientación Juvenil de UPIICSA ofrece atención psicológica gratuita para estudiantes.",
                        style = MaterialTheme.typography.bodyLarge, textAlign = TextAlign.Center,
                    )
                    Button(onClick = onDirectory, modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)) { Text("Ver opciones de apoyo") }
                    OutlinedButton(onClick = { onOpenIntervention(saved.recommended.id) }, modifier = Modifier.fillMaxWidth()) {
                        Text("${saved.recommended.title} · ${saved.recommended.durationLabel}")
                    }
                }
                RiskLevel.NONE -> {
                    Leono(size = 140.dp, mood = saved.emotion.toLeonoMood())
                    Text(when {
                        saved.emotion.isDifficult -> "Gracias por darte este momento"
                        saved.emotion == Emotion.NEUTRAL -> "Gracias por registrarlo"
                        else -> "Gracias por compartirlo"
                    },
                        style = MaterialTheme.typography.headlineSmall)
                    Text(
                        if (saved.emotion.isDifficult) "Nombrar lo que sientes ayuda a regularlo. ¿Te gustaría hacer una pausa breve?"
                        else if (saved.emotion == Emotion.NEUTRAL) "Registrar también los días normales te ayuda a ver tus patrones."
                        else "Guardar los momentos buenos también ayuda en los días difíciles.",
                        style = MaterialTheme.typography.bodyLarge, textAlign = TextAlign.Center,
                    )
                    if (saved.tips.isNotEmpty()) TipsCard(saved.emotion, saved.tips)
                    Button(onClick = { onOpenIntervention(saved.recommended.id) }, modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)) {
                        Text("${saved.recommended.title} · ${saved.recommended.durationLabel}")
                    }
                }
            }
            TextButton(onClick = onClose) { Text("Volver al inicio") }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ReasonSummary(emotion: Emotion, tags: Set<MoodTag>, otherReason: String, onEdit: () -> Unit) {
    val c = emotion.colors(AppTheme.extra.isDark)
    InfoCard(container = c.container, onClick = onEdit) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Te sientes ${emotion.label.lowercase()}", style = MaterialTheme.typography.titleMedium, color = c.onContainer)
            Text(
                if (tags.isEmpty()) "Toca aquí para elegir por qué y ver consejos de Leono."
                else "Por: " + tags.sortedBy { it.ordinal }.joinToString { if (it == MoodTag.OTRO && otherReason.isNotBlank()) otherReason.trim() else it.labelFor(emotion).lowercase() },
                style = MaterialTheme.typography.bodyMedium, color = c.onContainer,
            )
            Text("Cambiar motivo y ver consejos", style = MaterialTheme.typography.labelLarge, color = c.onContainer)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun IntensitySlider(emotion: Emotion, value: Int, onChange: (Int) -> Unit) {
    val c = emotion.colors(AppTheme.extra.isDark)
    InfoCard {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Intensidad", style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                Text(Intensity.label(value), style = MaterialTheme.typography.labelLarge, color = c.onContainer)
            }
            Slider(
                value = value.toFloat(),
                onValueChange = { onChange(kotlin.math.round(it).toInt()) },
                valueRange = Intensity.MIN.toFloat()..Intensity.MAX.toFloat(),
                steps = Intensity.MAX - Intensity.MIN - 1,
                colors = SliderDefaults.colors(thumbColor = c.base, activeTrackColor = c.base),
                modifier = Modifier.semantics { stateDescription = "Intensidad ${Intensity.label(value).lowercase()}" },
            )
            Row {
                Text("Leve", style = MaterialTheme.typography.labelSmall, modifier = Modifier.weight(1f),
                    color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text("Muy intensa", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun ReasonSheet(
    emotion: Emotion,
    tags: Set<MoodTag>,
    otherReason: String,
    onOtherChange: (String) -> Unit,
    otherError: String?,
    onToggle: (MoodTag) -> Unit,
    onDismiss: () -> Unit,
    onCrisis: () -> Unit,
) {
    val c = emotion.colors(AppTheme.extra.isDark)
    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)) {
        Column(
            Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 20.dp).padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                EmotionFace(emotion, size = 64, animated = true)
                Spacer(Modifier.width(12.dp))
                Column {
                    Text(emotion.label, style = MaterialTheme.typography.titleLarge, color = c.base)
                    Text("¿Por qué te sientes así? Puedes elegir varias.", style = MaterialTheme.typography.bodyMedium)
                }
            }
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                MoodTag.forEmotion(emotion).forEach { tag ->
                    SelectableChipRow(tag.labelFor(emotion), selected = tag in tags, onClick = { onToggle(tag) })
                }
            }
            if (MoodTag.OTRO in tags) {
                OutlinedTextField(
                    value = otherReason, onValueChange = onOtherChange,
                    label = { Text("¿Qué otra cosa?") },
                    placeholder = { Text("Escríbelo con tus palabras") },
                    isError = otherError != null,
                    supportingText = { Text(otherError ?: "${otherReason.length}/${MoodValidator.OTHER_MAX_LENGTH}") },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            TipsCard(emotion, CopingTips.tipsFor(emotion, tags))
            OutlinedButton(
                onClick = { onDismiss(); onCrisis() },
                colors = ButtonDefaults.outlinedButtonColors(contentColor = AppTheme.extra.crisis),
                modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp),
            ) {
                Text(if (emotion == Emotion.MUY_MAL) "Hablar con alguien ahora (SOS)" else "Necesito ayuda ahora (SOS)")
            }
            Button(onClick = onDismiss, modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)) { Text("Listo") }
        }
    }
}

@Composable
private fun TipsCard(emotion: Emotion, tips: List<String>) {
    val c = emotion.colors(AppTheme.extra.isDark)
    InfoCard(container = c.container, modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(when {
                emotion.isDifficult -> "Consejos de Leono para ahora"
                emotion == Emotion.NEUTRAL -> "Ideas de Leono para tu día"
                else -> "Para cuidar este buen momento"
            },
                style = MaterialTheme.typography.titleMedium, color = c.onContainer)
            tips.forEach { tip -> Text("• $tip", style = MaterialTheme.typography.bodyMedium, color = c.onContainer) }
        }
    }
}
