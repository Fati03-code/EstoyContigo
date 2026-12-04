package mx.ipn.upiicsa.estoycontigo.platform

import kotlinx.cinterop.BetaInteropApi
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.cinterop.addressOf
import kotlinx.cinterop.usePinned
import kotlinx.coroutines.suspendCancellableCoroutine
import mx.ipn.upiicsa.estoycontigo.domain.usecase.DiaryReport
import platform.AVFAudio.AVAudioPlayer
import platform.Foundation.NSData
import platform.Foundation.create
import platform.LocalAuthentication.LAContext
import platform.LocalAuthentication.LAPolicyDeviceOwnerAuthentication
import kotlin.coroutines.resume

class IosAppLocker : AppLocker {
    @OptIn(ExperimentalForeignApi::class)
    override val isAvailable: Boolean
        get() = LAContext().canEvaluatePolicy(LAPolicyDeviceOwnerAuthentication, null)

    override suspend fun authenticate(): Boolean = suspendCancellableCoroutine { cont ->
        LAContext().evaluatePolicy(LAPolicyDeviceOwnerAuthentication, "Confirma que eres tú para abrir tu diario") { ok, _ ->
            if (cont.isActive) cont.resume(ok)
        }
    }
}

/** La exportación a PDF solo está disponible en Android por ahora. */
class IosDiaryExporter : DiaryExporter {
    override suspend fun share(report: DiaryReport): Boolean = false
}

class IosAmbientSound : AmbientSound {
    private var player: AVAudioPlayer? = null

    @OptIn(ExperimentalForeignApi::class, BetaInteropApi::class)
    override fun play(name: String, bytes: ByteArray) {
        stop()
        val data = bytes.usePinned { NSData.create(bytes = it.addressOf(0), length = bytes.size.toULong()) }
        player = AVAudioPlayer(data = data, error = null).apply {
            numberOfLoops = -1
            volume = 0.3f
            prepareToPlay()
            play()
        }
    }

    override fun stop() {
        player?.stop()
        player = null
    }
}
