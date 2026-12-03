package mx.ipn.upiicsa.estoycontigo

import android.os.Build
import android.view.WindowManager
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import mx.ipn.upiicsa.estoycontigo.data.prefs.PreferencesStore
import android.content.Intent
import android.os.Bundle
import androidx.fragment.app.FragmentActivity
import mx.ipn.upiicsa.estoycontigo.platform.CurrentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import kotlinx.coroutines.flow.MutableStateFlow
import mx.ipn.upiicsa.estoycontigo.ui.App
import mx.ipn.upiicsa.estoycontigo.work.Notifications

class MainActivity : FragmentActivity() {
    private val deepLink = MutableStateFlow<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        if (savedInstanceState == null) deepLink.value = intent?.getStringExtra(Notifications.EXTRA_DESTINATION)
        val prefs = org.koin.java.KoinJavaComponent.get<PreferencesStore>(PreferencesStore::class.java)
        lifecycleScope.launch {
            prefs.settings.map { it.appLock }.distinctUntilChanged().collect { hide -> hideFromRecents(hide) }
        }
        setContent {
            App(deepLink = deepLink, onDeepLinkHandled = { deepLink.value = null })
        }
    }

    /** Con el bloqueo activo, la vista de apps recientes no muestra el diario. */
    private fun hideFromRecents(hide: Boolean) {
        if (Build.VERSION.SDK_INT >= 33) setRecentsScreenshotEnabled(!hide)
        else if (hide) window.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
        else window.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
    }

    override fun onResume() {
        super.onResume()
        CurrentActivity.activity = this
    }

    override fun onPause() {
        if (CurrentActivity.activity === this) CurrentActivity.activity = null
        super.onPause()
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        deepLink.value = intent.getStringExtra(Notifications.EXTRA_DESTINATION)
    }
}
