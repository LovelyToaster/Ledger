package com.verdantgem.ledger.data.remote

import android.content.Context
import android.content.SharedPreferences
import android.util.Log
import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.OutOfQuotaPolicy
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import androidx.work.await
import com.verdantgem.ledger.LedgerApplication
import com.verdantgem.ledger.data.local.SyncChangeLogDao
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

class SyncUploadWorker(context: Context, parameters: WorkerParameters) : CoroutineWorker(context, parameters) {
    override suspend fun doWork(): Result {
        val syncManager = (applicationContext as LedgerApplication).syncManager
        val result = syncManager.uploadPendingChanges()
        if (result is SyncResult.Error) {
            Log.w("LedgerSync", result.message)
            if (result.retryable) return Result.retry()
        }
        return Result.success()
    }
}

@Singleton
class SyncUploadScheduler @Inject constructor(
    @ApplicationContext private val context: Context,
    private val syncChangeLogDao: SyncChangeLogDao
) {
    private val prefs = context.getSharedPreferences("ledger_settings", Context.MODE_PRIVATE)
    private val mutex = Mutex()
    private var lastScheduledSeq: Int? = null
    private var configListener: SharedPreferences.OnSharedPreferenceChangeListener? = null

    @OptIn(FlowPreview::class)
    fun start(scope: CoroutineScope) {
        configListener = SharedPreferences.OnSharedPreferenceChangeListener { _, key ->
            if (key in SYNC_CONFIG_KEYS) scope.launch { schedulePending(configChanged = true) }
        }.also(prefs::registerOnSharedPreferenceChangeListener)
        scope.launch {
            syncChangeLogDao.observeLatestUnsyncedSeq().debounce(500L).collect { schedulePending() }
        }
    }

    suspend fun schedulePending(configChanged: Boolean = false) = mutex.withLock {
        if (configChanged) lastScheduledSeq = null
        if (!prefs.getBoolean("webdav_auto_sync", false)) return@withLock
        try {
            val latest = syncChangeLogDao.getLatestUnsyncedSeq()
            if (latest == null) {
                lastScheduledSeq = null
            } else if (latest != lastScheduledSeq) {
                val request = OneTimeWorkRequestBuilder<SyncUploadWorker>()
                    .setConstraints(Constraints.Builder().setRequiredNetworkType(NetworkType.CONNECTED).build())
                    .setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 15L, TimeUnit.SECONDS)
                    .setExpedited(OutOfQuotaPolicy.RUN_AS_NON_EXPEDITED_WORK_REQUEST)
                    .build()
                // 新变更可能在正在发送的任务读取队列之后提交，需给它保留一次后继执行。
                WorkManager.getInstance(context)
                    .enqueueUniqueWork(UPLOAD_WORK, ExistingWorkPolicy.APPEND_OR_REPLACE, request)
                    .await()
                lastScheduledSeq = latest
            }
        } catch (e: CancellationException) {
            throw e
        } catch (_: Exception) {
            Log.w("LedgerSync", "未能安排后台发送，待发送日志仍保留")
        }
    }

    private companion object {
        const val UPLOAD_WORK = "ledger-webdav-upload"
        val SYNC_CONFIG_KEYS = setOf(
            "webdav_url", "webdav_user", "webdav_pass", "sync_username",
            "webdav_crypto_password", "webdav_auto_sync"
        )
    }
}
