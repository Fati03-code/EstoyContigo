package mx.ipn.upiicsa.estoycontigo

import android.app.Application
import androidx.work.Configuration
import mx.ipn.upiicsa.estoycontigo.di.initKoin
import mx.ipn.upiicsa.estoycontigo.platform.SyncScheduler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import mx.ipn.upiicsa.estoycontigo.data.prefs.PreferencesStore
import mx.ipn.upiicsa.estoycontigo.platform.ReminderScheduler
import mx.ipn.upiicsa.estoycontigo.work.Notifications
import mx.ipn.upiicsa.estoycontigo.work.ReminderAlarms
import org.koin.android.ext.android.get
import org.koin.android.ext.koin.androidContext
import org.koin.androidx.workmanager.factory.KoinWorkerFactory
import org.koin.androidx.workmanager.koin.workManagerFactory

private val ProcessScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

class EstoyContigoApp : Application(), Configuration.Provider {

    override fun onCreate() {
        super.onCreate()
        initKoin(androidModule(this)) {
            androidContext(this@EstoyContigoApp)
            workManagerFactory()
        }
        Notifications.createChannels(this)
        get<ReminderScheduler>()
        ProcessScope.launch { ReminderAlarms.rescheduleAll(this@EstoyContigoApp, get<PreferencesStore>()) }
        get<SyncScheduler>().apply {
            schedulePeriodic()
            requestSync()
        }
    }

    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder().setWorkerFactory(KoinWorkerFactory()).build()
}
