package mx.ipn.upiicsa.estoycontigo.ui.util

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.datetime.LocalDate
import mx.ipn.upiicsa.estoycontigo.domain.model.Emotion
import mx.ipn.upiicsa.estoycontigo.platform.nowMillis

/** Día elegido en el Calendario para ver solo sus registros en Mi diario. */
class DiaryDateFilter {
    val date = MutableStateFlow<LocalDate?>(null)
}

/** La app inicia bloqueada y vuelve a bloquearse tras [GRACE_MS] en segundo plano. */
class AppLockState {
    val locked = MutableStateFlow(true)
    var authenticating = false
    private var backgroundSince = 0L

    fun onBackground() { if (!authenticating) backgroundSince = nowMillis() }

    fun onForeground() {
        if (!authenticating && backgroundSince > 0 && nowMillis() - backgroundSince > GRACE_MS) locked.value = true
        backgroundSince = 0L
    }

    private companion object { const val GRACE_MS = 30_000L }
}

/** Emoción elegida desde el widget; el registro la toma al abrirse. */
class QuickMood {
    val emotion = MutableStateFlow<Emotion?>(null)
}
