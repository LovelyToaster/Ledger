package com.verdantgem.ledger

import android.app.Application
import android.util.Log
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.ProcessLifecycleOwner
import com.amap.api.location.AMapLocationClient
import com.verdantgem.ledger.data.repository.LedgerRepository
import com.verdantgem.ledger.data.remote.LedgerUpdateManager
import com.verdantgem.ledger.data.remote.SyncManager
import com.verdantgem.ledger.data.remote.SyncResult
import com.verdantgem.ledger.data.remote.SyncUploadScheduler
import dagger.hilt.android.HiltAndroidApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltAndroidApp
class LedgerApplication : Application() {

    @Inject lateinit var repository: LedgerRepository
    @Inject lateinit var syncManager: SyncManager
    @Inject lateinit var uploadScheduler: SyncUploadScheduler
    @Inject internal lateinit var updateManager: LedgerUpdateManager

    override fun onCreate() {
        super.onCreate()
        AMapLocationClient.updatePrivacyShow(this, true, true)
        AMapLocationClient.updatePrivacyAgree(this, true)

        val appScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
        val initialization = appScope.launch(Dispatchers.IO) { repository.seedDefaultCategories() }
        uploadScheduler.start(appScope)
        val syncRequests = Channel<Unit>(Channel.CONFLATED)
        var foreground = false

        appScope.launch {
            initialization.join()
            for (request in syncRequests) {
                if (!foreground) continue
                val result = syncManager.syncIfConfigured()
                if (result is SyncResult.Error) Log.w("LedgerSync", result.message)
            }
        }

        ProcessLifecycleOwner.get().lifecycle.addObserver(object : DefaultLifecycleObserver {
            override fun onStart(owner: LifecycleOwner) {
                foreground = true
                syncRequests.trySend(Unit)
                updateManager.check()
            }
            override fun onStop(owner: LifecycleOwner) {
                foreground = false
                appScope.launch { uploadScheduler.schedulePending() }
                appScope.launch { syncManager.backupIfConfigured() }
            }
        })
    }
}
