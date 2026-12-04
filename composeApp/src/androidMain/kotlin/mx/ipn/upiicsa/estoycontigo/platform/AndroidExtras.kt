package mx.ipn.upiicsa.estoycontigo.platform

import android.content.Context
import android.content.Intent
import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.media.MediaPlayer
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricManager.Authenticators.BIOMETRIC_WEAK
import androidx.biometric.BiometricManager.Authenticators.DEVICE_CREDENTIAL
import androidx.biometric.BiometricPrompt
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.fragment.app.FragmentActivity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import mx.ipn.upiicsa.estoycontigo.domain.usecase.DiaryReport
import java.io.File
import java.lang.ref.WeakReference
import kotlin.coroutines.resume

/** La actividad visible, necesaria para mostrar el diálogo de huella o PIN. */
object CurrentActivity {
    private var ref: WeakReference<FragmentActivity>? = null
    var activity: FragmentActivity?
        get() = ref?.get()
        set(value) { ref = value?.let(::WeakReference) }
}

class AndroidAppLocker(private val context: Context) : AppLocker {
    private val authenticators = BIOMETRIC_WEAK or DEVICE_CREDENTIAL

    override val isAvailable: Boolean
        get() = BiometricManager.from(context).canAuthenticate(authenticators) == BiometricManager.BIOMETRIC_SUCCESS

    override suspend fun authenticate(): Boolean {
        val activity = CurrentActivity.activity ?: return false
        return suspendCancellableCoroutine { cont ->
            val prompt = BiometricPrompt(activity, ContextCompat.getMainExecutor(activity),
                object : BiometricPrompt.AuthenticationCallback() {
                    override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                        if (cont.isActive) cont.resume(true)
                    }
                    override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                        if (cont.isActive) cont.resume(false)
                    }
                })
            val info = BiometricPrompt.PromptInfo.Builder()
                .setTitle("Estoy Contigo")
                .setSubtitle("Confirma que eres tú para abrir tu diario")
                .setAllowedAuthenticators(authenticators)
                .build()
            prompt.authenticate(info)
            cont.invokeOnCancellation { prompt.cancelAuthentication() }
        }
    }
}

/** Genera un PDF tamaño carta en la caché privada y abre el menú de compartir. */
class AndroidDiaryExporter(private val context: Context) : DiaryExporter {
    override suspend fun share(report: DiaryReport): Boolean {
        val file = withContext(Dispatchers.IO) { render(report) } ?: return false
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val send = Intent(Intent.ACTION_SEND).setType("application/pdf")
            .putExtra(Intent.EXTRA_STREAM, uri)
            .putExtra(Intent.EXTRA_SUBJECT, report.title)
            .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        context.startActivity(
            Intent.createChooser(send, "Compartir mi diario").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_GRANT_READ_URI_PERMISSION),
        )
        return true
    }

    private fun render(report: DiaryReport): File? = runCatching {
        val width = 612; val height = 792; val margin = 48f
        val doc = PdfDocument()
        val title = Paint().apply { textSize = 20f; typeface = Typeface.DEFAULT_BOLD; isAntiAlias = true; color = 0xFF2E4A3F.toInt() }
        val heading = Paint().apply { textSize = 14f; typeface = Typeface.DEFAULT_BOLD; isAntiAlias = true }
        val body = Paint().apply { textSize = 11f; isAntiAlias = true }
        val muted = Paint(body).apply { color = 0xFF5F6B66.toInt() }
        var pageNo = 0
        var page: PdfDocument.Page? = null
        var y = 0f
        fun newPage() {
            page?.let(doc::finishPage)
            pageNo++
            page = doc.startPage(PdfDocument.PageInfo.Builder(width, height, pageNo).create())
            y = margin
            page!!.canvas.drawText("Estoy Contigo · página $pageNo", margin, height - 24f, muted)
        }
        fun line(text: String, paint: Paint, gap: Float = 4f) {
            wrap(text, paint, width - 2 * margin).forEach { l ->
                if (y + paint.textSize > height - 48f) newPage()
                y += paint.textSize
                page!!.canvas.drawText(l, margin, y, paint)
                y += gap
            }
        }
        newPage()
        line(report.title, title, 8f)
        line(report.subtitle, muted, 6f)
        line("Este documento contiene información personal. Compártelo solo con quien tú elijas.", muted, 14f)
        report.days.forEach { day ->
            y += 6f
            line(day.label, heading, 6f)
            day.items.forEach { item ->
                line("${item.time}  ${item.headline}", body)
                if (item.reasons.isNotBlank()) line("Motivos: ${item.reasons}", muted)
                if (item.note.isNotBlank()) line("Nota: ${item.note}", muted)
                y += 6f
            }
        }
        page?.let(doc::finishPage)
        // Un nombre nuevo por exportación: un permiso de lectura previo no da acceso al nuevo PDF.
        val dir = File(context.cacheDir, "exports").apply { mkdirs() }
        val cutoff = System.currentTimeMillis() - 24 * 60 * 60 * 1000L
        dir.listFiles()?.filter { it.lastModified() < cutoff }?.forEach { it.delete() }
        File(dir, "mi-diario-estoy-contigo-${System.currentTimeMillis()}.pdf").also { f -> f.outputStream().use(doc::writeTo); doc.close() }
    }.getOrNull()

    private fun wrap(text: String, paint: Paint, maxWidth: Float): List<String> {
        val lines = mutableListOf<String>()
        text.split('\n').forEach { paragraph ->
            var current = ""
            paragraph.split(' ').forEach { word ->
                val candidate = if (current.isEmpty()) word else "$current $word"
                if (paint.measureText(candidate) <= maxWidth) current = candidate
                else { if (current.isNotEmpty()) lines += current; current = word }
            }
            lines += current
        }
        return lines
    }
}

class AndroidAmbientSound(private val context: Context) : AmbientSound {
    private var player: MediaPlayer? = null

    override fun play(name: String, bytes: ByteArray) {
        stop()
        val file = File(context.cacheDir, "sounds/$name").apply { parentFile?.mkdirs() }
        if (!file.exists() || file.length() != bytes.size.toLong()) file.writeBytes(bytes)
        player = runCatching {
            MediaPlayer().apply {
                setDataSource(file.absolutePath)
                isLooping = true
                setVolume(0.3f, 0.3f)
                prepare()
                start()
            }
        }.getOrNull()
    }

    override fun stop() {
        player?.runCatching { stop(); release() }
        player = null
    }
}
