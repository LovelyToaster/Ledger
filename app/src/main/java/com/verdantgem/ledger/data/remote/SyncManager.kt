package com.verdantgem.ledger.data.remote

import android.content.Context
import android.net.Uri
import com.verdantgem.ledger.data.DataChangeNotifier
import com.verdantgem.ledger.data.local.SyncChangeLog
import com.verdantgem.ledger.data.local.SyncChangeLogDao
import com.verdantgem.ledger.data.model.Budget
import com.verdantgem.ledger.data.model.Category
import com.verdantgem.ledger.data.model.Record
import com.verdantgem.ledger.data.repository.LedgerRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.File
import java.text.SimpleDateFormat
import java.util.Base64
import java.util.Date
import java.util.Locale
import java.util.UUID
import java.util.concurrent.atomic.AtomicBoolean
import java.util.zip.GZIPInputStream
import java.util.zip.GZIPOutputStream
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.CoroutineContext

sealed class SyncResult {
    data object Success : SyncResult()
    data class Error(val message: String) : SyncResult()
}

@Singleton
class SyncManager @Inject constructor(
    @ApplicationContext private val context: Context,
    private val webDavClient: WebDavClient,
    private val cryptoManager: CryptoManager,
    private val repository: LedgerRepository,
    private val changeNotifier: DataChangeNotifier,
    private val syncChangeLogDao: SyncChangeLogDao
) {
    private val mutex = Mutex()
    private val json = Json { ignoreUnknownKeys = true; encodeDefaults = true }
    private val prefs = context.getSharedPreferences("ledger_settings", Context.MODE_PRIVATE)
    private val syncFile = "ledger_sync.json"
    private var debounceJob: Job? = null
    private var dirty: Boolean
        get() = _dirty.get()
        set(value) {
            _dirty.set(value)
            prefs.edit().putBoolean(KEY_SYNC_DIRTY, value).apply()
        }
    private val _dirty = AtomicBoolean(prefs.getBoolean(KEY_SYNC_DIRTY, false))

    private val _isSyncing = MutableStateFlow(false)
    val isSyncing: StateFlow<Boolean> = _isSyncing.asStateFlow()

    private var backgroundedAt = 0L

    fun markDirty() { dirty = true }

    fun startObserving(scope: CoroutineScope) {
        scope.launch {
            changeNotifier.changes.collect {
                dirty = true
                debounceJob?.cancel()
                debounceJob = scope.launch {
                    delay(5_000L)
                    val cfg = readConfig() ?: return@launch
                    fullSync(cfg.url, cfg.user, cfg.pass, cfg.cryptoPw)
                }
            }
        }
    }

    suspend fun onAppBackgrounded() {
        backgroundedAt = System.currentTimeMillis()
        val cfg = readConfig()
        if (cfg != null) {
            if (dirty) {
                if (cfg.autoSync) {
                    debounceJob?.cancel()
                    fullSync(cfg.url, cfg.user, cfg.pass, cfg.cryptoPw)
                }
            }
            if (cfg.autoBackup) {
                backupDatabase(cfg.url, cfg.user, cfg.pass)
            }
        }
    }

    suspend fun onAppForegrounded() {
        if (backgroundedAt == 0L) return
        val elapsed = System.currentTimeMillis() - backgroundedAt
        backgroundedAt = 0L
        if (elapsed < 30_000L) return
        val cfg = readConfig() ?: return
        if (!cfg.autoSync) return
        fullSync(cfg.url, cfg.user, cfg.pass, cfg.cryptoPw)
    }

    suspend fun syncIfConfigured(ignoreAutoSync: Boolean = false): SyncResult? {
        val cfg = readConfig() ?: return null
        if (!ignoreAutoSync && !cfg.autoSync) return null
        return fullSync(cfg.url, cfg.user, cfg.pass, cfg.cryptoPw)
    }

    suspend fun backupDatabase(
        url: String,
        user: String,
        pass: String
    ): SyncResult = withContext(Dispatchers.IO) {
        val tempFile = File(context.cacheDir, "backup_upload_temp")
        try {
            val username = prefs.getString("sync_username", "") ?: ""
            if (username.isBlank()) return@withContext SyncResult.Error("Sync username not configured")

            val dbFile = context.getDatabasePath("ledger_db")
            if (!dbFile.exists()) return@withContext SyncResult.Error("Database not found")

            // Gzip 压缩数据库文件
            GZIPOutputStream(tempFile.outputStream()).use { gzip ->
                dbFile.inputStream().use { input -> input.copyTo(gzip) }
                gzip.finish()
            }

            val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
            val backupFilename = "ledger_backup_$timestamp.db.gz"
            val remoteDir = ensureSubPath(url, username)
            val remoteUrl = remoteDir + backupFilename

            webDavClient.mkdir(remoteDir, user, pass)
            val result = webDavClient.backup(remoteUrl, user, pass, tempFile)
            if (result.isFailure) {
                return@withContext SyncResult.Error(result.exceptionOrNull()?.message ?: "Backup upload failed")
            }

            val baseUrl = ensureSubPath(url, username)
            val listResult = webDavClient.listFiles(baseUrl, user, pass)
            if (listResult.isSuccess) {
                val backups = listResult.getOrThrow()
                    .map { it.extractName() }
                    .filter { it.startsWith("ledger_backup_") && it.endsWith(".db.gz") }
                    .sorted()
                if (backups.size > MAX_BACKUPS) {
                    backups.take(backups.size - MAX_BACKUPS).forEach { old ->
                        webDavClient.deleteFile("$baseUrl$old", user, pass)
                    }
                }
            }
            SyncResult.Success
        } catch (e: Exception) {
            SyncResult.Error(e.message ?: "Backup failed")
        } finally {
            if (tempFile.exists()) tempFile.delete()
        }
    }

    private fun readConfig(): SyncConfig? {
        val url = prefs.getString("webdav_url", "") ?: ""
        val user = prefs.getString("webdav_user", "") ?: ""
        val pass = prefs.getString("webdav_pass", "") ?: ""
        val syncUsername = prefs.getString("sync_username", "") ?: ""
        if (url.isBlank() || user.isBlank() || pass.isBlank() || syncUsername.isBlank()) return null
        return SyncConfig(
            url = url, user = user, pass = pass,
            syncUsername = syncUsername,
            autoSync = prefs.getBoolean("webdav_auto_sync", false),
            autoBackup = prefs.getBoolean("webdav_auto_backup", false),
            cryptoPw = prefs.getString("webdav_crypto_password", null)
        )
    }

    private data class SyncConfig(
        val url: String, val user: String, val pass: String,
        val syncUsername: String,
        val autoSync: Boolean, val autoBackup: Boolean, val cryptoPw: String?
    )

    private suspend fun ensureDir(url: String, user: String, pass: String, username: String) {
        val dirUrl = ensureSubPath(url, username)
        webDavClient.mkdir(dirUrl, user, pass)
    }

    private fun ensureSubPath(url: String, username: String): String {
        val base = if (url.endsWith("/")) url else "$url/"
        return "$base${Uri.encode("简记账")}/${Uri.encode(username)}/"
    }

    fun getDeviceId(): String {
        var id = prefs.getString("device_id", null)
        if (id == null) {
            id = UUID.randomUUID().toString()
            prefs.edit().putString("device_id", id).apply()
        }
        return id
    }

    suspend fun fullSync(
        url: String,
        user: String,
        pass: String,
        cryptoPassword: String?,
        dispatcher: CoroutineContext = Dispatchers.IO
    ): SyncResult {
        _isSyncing.value = true
        return try {
            mutex.withLock {
                val syncUsername = prefs.getString("sync_username", "") ?: ""
                if (syncUsername.isBlank()) {
                    return@withLock SyncResult.Error("Sync username not configured")
                }
                withContext(dispatcher) {
                    try {
                        ensureDir(url, user, pass, syncUsername)

                        // 1. 断裂升级：清理旧 v2 残留（manifest.json → 已废弃）
                        migrateFromV2(url, user, pass, cryptoPassword, syncUsername, dispatcher)

                        // 2. 分类预算格式升级：重置游标，确保已读过的旧批次也会重新解析
                        migrateCategoryBudgetSyncOnce()

                        // 3. 新设备加入：变更日志为空时，从本地数据种子初始变更
                        seedChangeLogFromLocalData()

                        // 4. 拉取远程变更
                        pullChanges(url, user, pass, cryptoPassword, syncUsername, dispatcher)

                        // 5. 将旧批次产生的孤立分类预算绑定到本地分类，再推送修复后的数据
                        repository.repairCategoryBudgetTargets()

                        // 6. 推送本地变更
                        val pushResult = pushChanges(url, user, pass, cryptoPassword, syncUsername, dispatcher)

                        // 7. 压缩检查
                        compactCheck(url, user, pass, cryptoPassword, syncUsername, dispatcher)

                        if (pushResult is SyncResult.Error) pushResult else SyncResult.Success
                    } catch (e: Exception) {
                        SyncResult.Error(e.message ?: "Unknown sync error")
                    }
                }
            }
        } finally {
            _isSyncing.value = false
        }
    }

    /**
     * 断裂升级：删除旧 v2 的 manifest.json 和旧格式 snapshot.json.gz，
     * 并将旧 snapshot 重命名为新命名格式。清除本地旧的 manifest 相关偏好。
     * 仅执行一次。
     */
    private suspend fun migrateFromV2(
        url: String, user: String, pass: String,
        cryptoPassword: String?, username: String, dispatcher: CoroutineContext
    ) {
        if (prefs.getBoolean("migrated_to_v3", false)) return
        val baseDir = ensureSubPath(url, username)
        // 删除旧 manifest.json（v2 残留）
        try { webDavClient.deleteFile(baseDir + "manifest.json", user, pass) } catch (_: Exception) {}
        // 重命名旧 snapshot.json.gz → snapshot_1.json.gz
        try {
            val oldSnapshotUrl = baseDir + "snapshot.json.gz"
            val headResult = webDavClient.head(oldSnapshotUrl, user, pass)
            if (headResult.isSuccess) {
                // 下载旧快照 → 上传为新文件名 → 删除旧文件
                val tempFile = File(context.cacheDir, "snapshot_migrate_temp")
                try {
                    val dl = webDavClient.restore(oldSnapshotUrl, user, pass, tempFile)
                    if (dl.isSuccess) {
                        webDavClient.backup(baseDir + "snapshot_1.json.gz", user, pass, tempFile)
                    }
                } catch (_: Exception) {} finally {
                    if (tempFile.exists()) tempFile.delete()
                }
                try { webDavClient.deleteFile(oldSnapshotUrl, user, pass) } catch (_: Exception) {}
            }
        } catch (_: Exception) {}
        // 清除/迁移本地旧的 manifest 相关偏好
        val edit = prefs.edit()
        for (key in prefs.all.keys) {
            when {
                // 迁移 remote_known_batch_* → known_batch_*
                key.startsWith("remote_known_batch_") -> {
                    val deviceId = key.removePrefix("remote_known_batch_")
                    val value = prefs.getInt(key, 0)
                    edit.putInt("known_batch_$deviceId", value)
                    edit.remove(key)
                }
                // 删除不再需要的旧键
                key.startsWith("remote_known_seq_") ||
                key == "my_last_seq" ||
                key == "last_compaction_time" ||
                key == "manifest_etag" ||
                key == "last_remote_etag" -> edit.remove(key)
            }
        }
        // 重置 last_snapshot_seq（旧值可能大于新命名快照的 seq）
        edit.putInt("last_snapshot_seq", 0)
        edit.putBoolean("migrated_to_v3", true)
        edit.apply()
    }

    /**
     * 分类预算首次上线时，旧客户端可能已经推进了 known_batch_* 游标，
     * 导致升级后跳过包含 categoryBudgets 的历史批次。重置一次游标，
     * 由快照或批次的 LWW 合并重新建立本地状态。
     */
    private fun migrateCategoryBudgetSyncOnce() {
        if (prefs.getBoolean(KEY_CATEGORY_BUDGET_SYNC_V1, false)) return
        val edit = prefs.edit()
        for (key in prefs.all.keys) {
            if (key.startsWith("known_batch_")) {
                edit.putInt(key, 0)
            }
        }
        edit.putInt("last_snapshot_seq", 0)
        edit.putBoolean(KEY_CATEGORY_BUDGET_SYNC_V1, true)
        edit.apply()
    }

    /**
     * 新设备加入已有同步组时，将本地全部数据写入变更日志，确保被 pushChanges 推送
     */
    private suspend fun seedChangeLogFromLocalData() {
        // 仅在变更日志为空时写入（避免与正常操作产生的条目重复）
        val totalCount = syncChangeLogDao.getTotalCount()
        if (totalCount > 0) return
        val deviceId = getDeviceId()
        // Records
        val records = repository.getAllRecordsForSync()
        for (record in records) {
            try {
                val jsonStr = json.encodeToString(SyncRecord.serializer(), record.toSync())
                syncChangeLogDao.appendNext(
                    SyncChangeLog(
                        seq = 0, entity = "record", uuid = record.syncUuid,
                        operation = "upsert", data = jsonStr,
                        changedAt = record.updatedAt, deviceId = deviceId
                    )
                )
            } catch (_: Exception) {}
        }
        // Categories
        val categories = repository.getAllCategoriesForSync()
        for (cat in categories) {
            try {
                val jsonStr = json.encodeToString(SyncCategory.serializer(), cat.toSync())
                syncChangeLogDao.appendNext(
                    SyncChangeLog(
                        seq = 0, entity = "category", uuid = cat.syncUuid,
                        operation = "upsert", data = jsonStr,
                        changedAt = cat.updatedAt, deviceId = deviceId
                    )
                )
            } catch (_: Exception) {}
        }
        // Budgets
        val budgets = repository.getAllBudgetsForSync()
        for (budget in budgets) {
            try {
                val jsonStr = json.encodeToString(SyncBudget.serializer(), budget.toSync())
                syncChangeLogDao.appendNext(
                    SyncChangeLog(
                        seq = 0,
                        entity = if (budget.categorySyncUuid == Budget.ALL_EXPENSES_CATEGORY_KEY) "budget" else "category_budget",
                        uuid = budget.syncUuid,
                        operation = "upsert", data = jsonStr,
                        changedAt = budget.updatedAt, deviceId = deviceId
                    )
                )
            } catch (_: Exception) {}
        }
    }

    private suspend fun pushChanges(
        url: String, user: String, pass: String,
        cryptoPassword: String?, username: String, dispatcher: CoroutineContext
    ): SyncResult = withContext(dispatcher) {
        // Clear before reading: a concurrent local change sets it again and
        // must not be erased when this upload finishes.
        dirty = false
        val unsynced = try {
            syncChangeLogDao.getUnsyncedChanges()
        } catch (e: Exception) {
            dirty = true
            throw e
        }
        if (unsynced.isEmpty()) return@withContext SyncResult.Success

        val baseDir = ensureSubPath(url, username)
        val changesDir = deviceChangesUrl(baseDir, getDeviceId())

        try {
            // 确保 changes/{deviceId}/ 目录存在
            webDavClient.mkdir(baseDir + "changes/", user, pass)
            webDavClient.mkdir(changesDir, user, pass)

            // PROPFIND 当前目录，取最大批次号
            val maxBatch = discoverMaxBatch(changesDir, user, pass)
            val nextBatch = maxBatch + 1
            val maxSeq = unsynced.maxOf { it.seq }

            // 从变更日志反序列化实体
            val records = mutableListOf<SyncRecord>()
            val categories = mutableListOf<SyncCategory>()
            val budgets = mutableListOf<SyncBudget>()
            val categoryBudgets = mutableListOf<SyncBudget>()
            val batchJson = Json { ignoreUnknownKeys = true; encodeDefaults = true }
            for (entry in unsynced) {
                when (entry.entity) {
                    "record" -> records.add(batchJson.decodeFromString<SyncRecord>(entry.data))
                    "category" -> categories.add(batchJson.decodeFromString<SyncCategory>(entry.data))
                    "budget" -> budgets.add(batchJson.decodeFromString<SyncBudget>(entry.data))
                    "category_budget" -> categoryBudgets.add(batchJson.decodeFromString<SyncBudget>(entry.data))
                }
            }

            val batch = SyncChangeBatch(
                deviceId = getDeviceId(),
                batchNum = nextBatch,
                records = records,
                categories = categories,
                budgets = budgets,
                categoryBudgets = categoryBudgets
            )

            val batchJsonStr = batchJson.encodeToString(SyncChangeBatch.serializer(), batch)

            // 批次加密/压缩包装
            val batchFile = if (!cryptoPassword.isNullOrBlank()) {
                val compressedInner = compress(batchJsonStr)
                val compressedBase64 = Base64.getEncoder().encodeToString(compressedInner)
                val ciphertext = cryptoManager.encrypt(compressedBase64, cryptoPassword)
                BatchFile(encrypted = true, ciphertext = ciphertext)
            } else {
                BatchFile(data = batchJsonStr)
            }
            val outputJson = json.encodeToString(BatchFile.serializer(), batchFile)
            val compressed = compress(outputJson)

            val tempFile = File(context.cacheDir, "sync_batch_temp")
            try {
                tempFile.writeBytes(compressed)
                // 上传批次文件
                val batchUrl = batchFileUrl(baseDir, getDeviceId(), nextBatch)
                val uploadResult = webDavClient.backup(batchUrl, user, pass, tempFile)
                if (uploadResult.isFailure) {
                    dirty = true
                    return@withContext SyncResult.Error(uploadResult.exceptionOrNull()?.message ?: "Batch upload failed")
                }
            } finally {
                if (tempFile.exists()) tempFile.delete()
            }

            // 标记已推送
            syncChangeLogDao.markSynced(maxSeq)

            prefs.edit().putLong("last_sync_time", System.currentTimeMillis()).apply()
            SyncResult.Success
        } catch (e: Exception) {
            dirty = true
            SyncResult.Error(e.message ?: "Push changes failed")
        }
    }

    private suspend fun pullChanges(
        url: String, user: String, pass: String,
        cryptoPassword: String?, username: String, dispatcher: CoroutineContext
    ): SyncResult = withContext(dispatcher) {
        val baseDir = ensureSubPath(url, username)
        val myDeviceId = getDeviceId()
        val pendingRecords = mutableListOf<SyncRecord>()
        val pendingCategories = mutableListOf<SyncCategory>()
        val pendingBudgets = mutableListOf<SyncBudget>()
        val pendingCategoryBudgets = mutableListOf<SyncBudget>()
        val appliedBatches = mutableMapOf<String, Int>()
        val resetDevices = mutableSetOf<String>()

        // 1. 先发现远程设备，后续只下载缺失批次，不在下载过程中写库
        val remoteDevices = discoverRemoteDevices(baseDir, user, pass)

        // 2. 检查是否有新快照。快照与批次统一收集，最后一次性合并
        val snapshotSeq = discoverSnapshotSeq(baseDir, user, pass)
        val lastSnapshotSeq = prefs.getInt("last_snapshot_seq", 0)
        var snapshotApplied = false
        if (snapshotSeq > lastSnapshotSeq) {
            val snapshotUrl = baseDir + SNAPSHOT_PREFIX + snapshotSeq + SNAPSHOT_SUFFIX
            val tempFile = File(context.cacheDir, "sync_snapshot_pull_temp")
            try {
                val downloadResult = webDavClient.restore(snapshotUrl, user, pass, tempFile)
                if (downloadResult.isSuccess) {
                    val rawBytes = tempFile.readBytes()
                    val rawJson = decompress(rawBytes)
                    val syncFileWrapper = json.decodeFromString<SyncFile>(rawJson)
                    val snapshot: SyncSnapshot? = if (syncFileWrapper.encrypted) {
                        if (!cryptoPassword.isNullOrBlank()) {
                            val decrypted = cryptoManager.decrypt(syncFileWrapper.ciphertext, cryptoPassword)
                            val snapshotJson = if (syncFileWrapper.compressed) {
                                val compressed2 = Base64.getDecoder().decode(decrypted)
                                decompress(compressed2)
                            } else decrypted
                            json.decodeFromString<SyncSnapshot>(snapshotJson)
                        } else null
                    } else syncFileWrapper.data
                    if (snapshot != null) {
                        pendingRecords.addAll(snapshot.records)
                        pendingCategories.addAll(snapshot.categories)
                        pendingBudgets.addAll(snapshot.budgets)
                        pendingCategoryBudgets.addAll(snapshot.categoryBudgets)
                        snapshotApplied = true
                    }
                }
            } catch (_: Exception) {
                // 快照下载失败不阻断
            } finally {
                if (tempFile.exists()) tempFile.delete()
            }
        }

        // 3. 拉取各设备的新批次。每个批次只负责下载和解码，禁止在这里写数据库
        for ((deviceId, maxBatch) in remoteDevices) {
            if (deviceId == myDeviceId) continue

            val storedKnownBatch = prefs.getInt("known_batch_$deviceId", 0)
            var knownBatch = if (snapshotApplied) 0 else storedKnownBatch

            // 仅在 PROPFIND 确实看到批次文件时才触发重置检测（maxBatch=0 可能是网络失败）
            if (!snapshotApplied && maxBatch > 0 && maxBatch < knownBatch) {
                knownBatch = 0
                resetDevices.add(deviceId)
            }

            if (maxBatch <= knownBatch) continue

            val batchJson = Json { ignoreUnknownKeys = true }
            var appliedMaxBatch = knownBatch

            for (batchNum in (knownBatch + 1)..maxBatch) {
                val batchUrl = batchFileUrl(baseDir, deviceId, batchNum)
                val tempFile = File(context.cacheDir, "sync_pull_batch_temp")
                try {
                    val downloadResult = webDavClient.restore(batchUrl, user, pass, tempFile)
                    if (downloadResult.isFailure) break
                    val compressed = tempFile.readBytes()
                    val rawJson = decompress(compressed)
                    val batchFile = batchJson.decodeFromString<BatchFile>(rawJson)
                    val batchJsonStr = if (batchFile.encrypted) {
                        if (cryptoPassword.isNullOrBlank()) break
                        val decrypted = cryptoManager.decrypt(batchFile.ciphertext, cryptoPassword)
                        val compressedInner = Base64.getDecoder().decode(decrypted)
                        decompress(compressedInner)
                    } else {
                        batchFile.data ?: break
                    }
                    val batch = batchJson.decodeFromString<SyncChangeBatch>(batchJsonStr)
                    pendingRecords.addAll(batch.records)
                    pendingCategories.addAll(batch.categories)
                    pendingBudgets.addAll(batch.budgets)
                    pendingCategoryBudgets.addAll(batch.categoryBudgets)
                    appliedMaxBatch = batchNum
                } catch (e: Exception) {
                    break
                } finally {
                    if (tempFile.exists()) tempFile.delete()
                }
            }

            if (appliedMaxBatch > knownBatch) {
                appliedBatches[deviceId] = appliedMaxBatch
            }
        }

        // 4. 全部远程内容收集完成后，只做一次内存 LWW 合并和一次 Room 事务写入
        val hasRemoteState = snapshotApplied || appliedBatches.isNotEmpty()
        if (hasRemoteState || resetDevices.isNotEmpty()) {
            if (hasRemoteState) {
                mergePendingChanges(
                    pendingRecords,
                    pendingCategories,
                    pendingBudgets,
                    pendingCategoryBudgets
                )
            }

            val edit = prefs.edit()
            if (snapshotApplied) {
                // 快照覆盖全量历史，快照成功落库后才重置所有设备的批次游标
                edit.putInt("last_snapshot_seq", snapshotSeq)
                for ((deviceId, _) in remoteDevices) {
                    if (deviceId != myDeviceId) {
                        edit.putInt("known_batch_$deviceId", appliedBatches[deviceId] ?: 0)
                    }
                }
            } else {
                for ((deviceId, batchNum) in appliedBatches) {
                    edit.putInt("known_batch_$deviceId", batchNum)
                }
                for (deviceId in resetDevices) {
                    if (deviceId !in appliedBatches) {
                        edit.putInt("known_batch_$deviceId", 0)
                    }
                }
                if (resetDevices.isNotEmpty()) {
                    edit.putInt("last_snapshot_seq", 0)
                }
            }
            if (hasRemoteState) {
                edit.putLong("last_sync_time", System.currentTimeMillis())
            }
            edit.apply()
        }
        SyncResult.Success
    }

    /**
     * 在内存中完成一次拉取涉及的所有实体的 LWW 合并，随后交给 Repository 单事务批量写入。
     * 这里的 effective map 会随着待写数据更新，确保同一实体跨多个批次时只保留最终版本。
     */
    private suspend fun mergePendingChanges(
        remoteRecords: List<SyncRecord>,
        remoteCategories: List<SyncCategory>,
        remoteBudgets: List<SyncBudget>,
        remoteCategoryBudgets: List<SyncBudget>
    ) = repository.withSyncTransaction {
        val localRecords = repository.getAllRecordsForSync()
        val recordsByUuid = localRecords
            .filter { it.syncUuid.isNotBlank() }
            .associateBy { it.syncUuid }
            .toMutableMap()
        val recordsById = localRecords.associateBy { it.id }.toMutableMap()
        val recordsToWrite = linkedMapOf<String, Record>()

        for (remote in remoteRecords) {
            var local = if (remote.syncUuid.isNotBlank()) recordsByUuid[remote.syncUuid] else null
            if (local == null) {
                val byId = recordsById[remote.id]
                if (byId != null && (byId.syncUuid.isBlank() || byId.syncUuid == remote.syncUuid)) {
                    local = byId
                }
            }

            if (shouldApplyRemoteRecord(local?.updatedAt, local?.deleted, remote.updatedAt, remote.deleted)) {
                val record = remote.toRecord().copy(updatedAt = remote.updatedAt)
                val syncUuid = when {
                    record.syncUuid.isNotBlank() -> record.syncUuid
                    local != null && local.syncUuid.isNotBlank() -> local.syncUuid
                    else -> UUID.randomUUID().toString()
                }
                val finalId = local?.id ?: 0L
                val merged = record.copy(id = finalId, syncUuid = syncUuid)

                if (local != null && local.syncUuid.isNotBlank() && local.syncUuid != syncUuid) {
                    recordsByUuid.remove(local.syncUuid)
                    recordsToWrite.remove(local.syncUuid)
                }
                recordsByUuid[syncUuid] = merged
                if (finalId > 0) recordsById[finalId] = merged
                recordsToWrite[syncUuid] = merged
            }
        }

        val localCategories = repository.getAllCategoriesForSync()
        val categoriesByUuid = localCategories
            .filter { it.syncUuid.isNotBlank() }
            .associateBy { it.syncUuid }
            .toMutableMap()
        val categoriesById = localCategories.associateBy { it.id }.toMutableMap()
        val categoriesByKey = mutableMapOf<Triple<String, String?, Boolean>, Category>()
        for (category in localCategories) {
            val key = Triple(category.name, category.parentName, category.isIncome)
            val existing = categoriesByKey[key]
            if (existing == null || (existing.deleted && !category.deleted)) {
                categoriesByKey[key] = category
            }
        }
        val categoriesToWrite = linkedMapOf<String, Category>()

        for (remote in remoteCategories) {
            var local = if (remote.syncUuid.isNotBlank()) categoriesByUuid[remote.syncUuid] else null
            if (local == null) {
                val byId = categoriesById[remote.id]
                if (byId != null && (byId.syncUuid.isBlank() || byId.syncUuid == remote.syncUuid)) {
                    local = byId
                }
            }
            if (local == null) {
                local = categoriesByKey[Triple(remote.name, remote.parentName, remote.isIncome)]
            }

            if (local == null || remote.updatedAt > local.updatedAt || (local.deleted && !remote.deleted)) {
                val category = remote.toCategory().copy(updatedAt = remote.updatedAt)
                val syncUuid = when {
                    category.syncUuid.isNotBlank() -> category.syncUuid
                    local != null && local.syncUuid.isNotBlank() -> local.syncUuid
                    else -> UUID.randomUUID().toString()
                }
                val finalId = local?.id ?: 0L
                val merged = category.copy(id = finalId, syncUuid = syncUuid)
                val newKey = Triple(merged.name, merged.parentName, merged.isIncome)

                if (local != null) {
                    val oldKey = Triple(local.name, local.parentName, local.isIncome)
                    if (oldKey != newKey && categoriesByKey[oldKey]?.id == local.id) {
                        categoriesByKey.remove(oldKey)
                    }
                    if (local.syncUuid.isNotBlank() && local.syncUuid != syncUuid) {
                        categoriesByUuid.remove(local.syncUuid)
                        categoriesToWrite.remove(local.syncUuid)
                    }
                }
                categoriesByUuid[syncUuid] = merged
                if (finalId > 0) categoriesById[finalId] = merged
                categoriesByKey[newKey] = merged
                categoriesToWrite[syncUuid] = merged
            }
        }

        val localBudgets = repository.getAllBudgetsForSync()
        val budgetsByUuid = localBudgets
            .filter { it.syncUuid.isNotBlank() }
            .associateBy { it.syncUuid }
            .toMutableMap()
        val budgetsByCategory = localBudgets
            .associateBy { it.categorySyncUuid.ifBlank { Budget.ALL_EXPENSES_CATEGORY_KEY } }
            .toMutableMap()
        val budgetsToWrite = linkedMapOf<String, Budget>()

        for (remote in remoteBudgets + remoteCategoryBudgets) {
            val rawCategorySyncUuid = remote.categorySyncUuid.ifBlank { Budget.ALL_EXPENSES_CATEGORY_KEY }
            val targetCategory = if (rawCategorySyncUuid == Budget.ALL_EXPENSES_CATEGORY_KEY) {
                null
            } else {
                categoriesByUuid[rawCategorySyncUuid]
                    ?: categoriesByKey.values.firstOrNull { category ->
                        !category.isIncome &&
                            category.parentName == null &&
                            category.name == remote.categoryName
                    }
            }
            val categorySyncUuid = targetCategory?.syncUuid ?: rawCategorySyncUuid
            var local = if (remote.syncUuid.isNotBlank()) budgetsByUuid[remote.syncUuid] else null
            if (local == null) {
                local = budgetsByCategory[categorySyncUuid]
            }
            if (local == null && categorySyncUuid != rawCategorySyncUuid) {
                local = budgetsByCategory[rawCategorySyncUuid]
            }
            if (local == null && categorySyncUuid != Budget.ALL_EXPENSES_CATEGORY_KEY && remote.categoryName.isNotBlank()) {
                local = localBudgets.firstOrNull { !it.deleted && it.categoryName == remote.categoryName }
            }

            if (local == null || remote.updatedAt > local.updatedAt) {
                val budget = remote.toBudget()
                val syncUuid = when {
                    local != null && local.syncUuid.isNotBlank() -> local.syncUuid
                    budget.syncUuid.isNotBlank() -> budget.syncUuid
                    else -> UUID.randomUUID().toString()
                }
                val merged = budget.copy(
                    id = local?.id ?: 0,
                    syncUuid = syncUuid,
                    categorySyncUuid = categorySyncUuid,
                    categoryName = targetCategory?.name
                        ?: budget.categoryName.ifBlank { local?.categoryName ?: "总预算" },
                    updatedAt = remote.updatedAt
                )
                if (local != null) {
                    val oldCategoryKey = local.categorySyncUuid.ifBlank { Budget.ALL_EXPENSES_CATEGORY_KEY }
                    if (budgetsByCategory[oldCategoryKey]?.syncUuid == local.syncUuid) {
                        budgetsByCategory.remove(oldCategoryKey)
                    }
                }
                if (local != null && local.syncUuid.isNotBlank() && local.syncUuid != syncUuid) {
                    budgetsByUuid.remove(local.syncUuid)
                    budgetsToWrite.remove(local.syncUuid)
                }
                budgetsByUuid[syncUuid] = merged
                budgetsByCategory[categorySyncUuid] = merged
                budgetsToWrite[syncUuid] = merged
            }
        }

        repository.applySyncChanges(
            records = recordsToWrite.values.toList(),
            categories = categoriesToWrite.values.toList(),
            budgets = budgetsToWrite.values.toList()
        )
    }

    private suspend fun compactCheck(
        url: String, user: String, pass: String,
        cryptoPassword: String?, username: String, dispatcher: CoroutineContext
    ) {
        val totalChanges = syncChangeLogDao.getTotalCount()
        if (totalChanges > COMPACTION_THRESHOLD) {
            compact(url, user, pass, cryptoPassword, username, dispatcher)
        }
    }

    private suspend fun compact(
        url: String, user: String, pass: String,
        cryptoPassword: String?, username: String, dispatcher: CoroutineContext
    ) = withContext(dispatcher) {
        val baseDir = ensureSubPath(url, username)

        try {
            // 1. 构建并上传全量快照（seq 递增）
            val records = repository.getAllRecordsForSync().map { it.toSync() }
            val categories = repository.getAllCategoriesForSync().map { it.toSync() }
            val allBudgets = repository.getAllBudgetsForSync()
            val budgets = allBudgets
                .filter { it.categorySyncUuid == Budget.ALL_EXPENSES_CATEGORY_KEY }
                .map { it.toSync() }
            val categoryBudgets = allBudgets
                .filter { it.categorySyncUuid != Budget.ALL_EXPENSES_CATEGORY_KEY }
                .map { it.toSync() }

            val newSeq = (prefs.getInt("last_snapshot_seq", 0)) + 1
            val snapshot = SyncSnapshot(
                deviceId = getDeviceId(),
                syncTimestamp = System.currentTimeMillis(),
                records = records,
                categories = categories,
                budgets = budgets,
                categoryBudgets = categoryBudgets
            )
            uploadSnapshot(snapshot, cryptoPassword, baseDir, user, pass, newSeq)

            // 2. 只删除自己的批次文件（不影响其他设备）
            val myDir = deviceChangesUrl(baseDir, getDeviceId())
            val batchFiles = webDavClient.listFiles(myDir, user, pass).getOrNull()
            if (batchFiles != null) {
                for (path in batchFiles) {
                    val name = path.extractName()
                    if (name.endsWith(".json.gz")) {
                        try { webDavClient.deleteFile(myDir + name, user, pass) } catch (_: Exception) {}
                    }
                }
            }

            // 3. 清理本地变更日志 + 更新快照序号
            syncChangeLogDao.deleteAll()
            prefs.edit().putInt("last_snapshot_seq", newSeq).apply()
        } catch (e: Exception) {
            // 压缩失败不应阻断正常同步
        }
    }

    /**
     * 重置同步：清除本设备在远程的批次文件，从本机全量重新上传。
     * 不影响其他设备的数据（快照基线和其他设备的批次文件均保留）。
     * 用于修复本设备同步异常状态，或在新设备上初始化同步组。
     */
    suspend fun resetSync(
        url: String, user: String, pass: String,
        cryptoPassword: String?, username: String,
        dispatcher: CoroutineContext = Dispatchers.IO
    ): SyncResult = withContext(dispatcher) {
        try {
            _isSyncing.value = true
            mutex.withLock {
                val baseDir = ensureSubPath(url, username)

                // 1. 删除旧格式残留文件（v1/v2 遗留，不影响其他设备）
                try { webDavClient.deleteFile(baseDir + "manifest.json", user, pass) } catch (_: Exception) {}
                try { webDavClient.deleteFile(baseDir + syncFile, user, pass) } catch (_: Exception) {}
                // 注意：不删除快照文件（snapshot_*.json.gz），它们属于所有设备共享的基线

                // 2. 只删除自己的批次文件（不影响其他设备）
                val myDir = deviceChangesUrl(baseDir, getDeviceId())
                try {
                    val batchFiles = webDavClient.listFiles(myDir, user, pass).getOrNull()
                    if (batchFiles != null) {
                        for (path in batchFiles) {
                            val name = path.extractName()
                            if (name.endsWith(".json.gz")) {
                                try { webDavClient.deleteFile(myDir + name, user, pass) } catch (_: Exception) {}
                            }
                        }
                    }
                } catch (_: Exception) {}

                // 3. 清空本地变更日志
                syncChangeLogDao.deleteAll()

                // 4. 清除所有同步状态
                val edit = prefs.edit()
                for (key in prefs.all.keys) {
                    if (key.startsWith("known_batch_") || key.startsWith("remote_known_") ||
                        key == "last_snapshot_seq" || key == "my_last_seq" ||
                        key == "last_compaction_time" || key == "manifest_etag" ||
                        key == "last_remote_etag"
                    ) {
                        edit.remove(key)
                    }
                }
                edit.apply()
                dirty = false

                // 5. 种子全量本地数据 → pushChanges 自动推送
                seedChangeLogFromLocalData()
                val pushResult = pushChanges(url, user, pass, cryptoPassword, username, dispatcher)
                if (pushResult is SyncResult.Error) return@withLock pushResult

                prefs.edit().putLong("last_sync_time", System.currentTimeMillis()).apply()
                SyncResult.Success
            }
        } catch (e: Exception) {
            SyncResult.Error(e.message ?: "Reset sync failed")
        } finally {
            _isSyncing.value = false
        }
    }

    // ---- PROPFIND 辅助方法 ----

    /** 从 PROPFIND href 提取最后一段文件名/目录名，兼容带/不带尾随 / */
    private fun String.extractName(): String = this.trim('/').substringAfterLast('/')

    /** 构建设备批次目录的绝对 URL */
    private fun deviceChangesUrl(baseDir: String, deviceId: String) =
        baseDir + "changes/" + deviceId + "/"

    /** 构建批次文件的绝对 URL */
    private fun batchFileUrl(baseDir: String, deviceId: String, batchNum: Int) =
        deviceChangesUrl(baseDir, deviceId) + String.format("%06d", batchNum) + ".json.gz"

    /** PROPFIND changes/ 目录，返回 Map<deviceId, maxBatchNum> */
    private suspend fun discoverRemoteDevices(baseDir: String, user: String, pass: String): Map<String, Int> {
        val result = mutableMapOf<String, Int>()
        val changesBase = baseDir + "changes/"
        val deviceDirs = webDavClient.listFiles(changesBase, user, pass).getOrNull() ?: return result
        for (dirPath in deviceDirs) {
            val deviceId = dirPath.extractName()
            if (deviceId.isBlank() || deviceId == "changes") continue
            val maxBatch = discoverMaxBatch(deviceChangesUrl(baseDir, deviceId), user, pass)
            result[deviceId] = maxBatch
        }
        return result
    }

    /** PROPFIND 根目录，匹配 snapshot_{seq}.json.gz，返回最大 seq */
    private suspend fun discoverSnapshotSeq(baseDir: String, user: String, pass: String): Int {
        val files = webDavClient.listFiles(baseDir, user, pass).getOrNull() ?: return 0
        var maxSeq = 0
        for (path in files) {
            val name = path.extractName()
            if (name.startsWith(SNAPSHOT_PREFIX) && name.endsWith(SNAPSHOT_SUFFIX)) {
                val seqStr = name.removePrefix(SNAPSHOT_PREFIX).removeSuffix(SNAPSHOT_SUFFIX)
                val seq = seqStr.toIntOrNull() ?: continue
                if (seq > maxSeq) maxSeq = seq
            }
        }
        return maxSeq
    }

    /** PROPFIND 指定目录，返回最大批次号（从文件名 000xxx.json.gz 提取） */
    private suspend fun discoverMaxBatch(dirUrl: String, user: String, pass: String): Int {
        val files = webDavClient.listFiles(dirUrl, user, pass).getOrNull() ?: return 0
        var maxBatch = 0
        for (path in files) {
            val name = path.extractName()
            if (name.endsWith(".json.gz")) {
                val numStr = name.removeSuffix(".json.gz")
                val num = numStr.toIntOrNull() ?: continue
                if (num > maxBatch) maxBatch = num
            }
        }
        return maxBatch
    }

    // ---- 文件上传/下载 ----

    private suspend fun uploadSnapshot(
        snapshot: SyncSnapshot, cryptoPassword: String?,
        baseDir: String, user: String, pass: String,
        seq: Int = 1
    ): Boolean {
        val tempFile = File(context.cacheDir, "snapshot_upload_temp")
        try {
            val syncFileWrapper = if (!cryptoPassword.isNullOrBlank()) {
                val snapshotJson = json.encodeToString(SyncSnapshot.serializer(), snapshot)
                val compressed = compress(snapshotJson)
                val compressedBase64 = Base64.getEncoder().encodeToString(compressed)
                val ciphertext = cryptoManager.encrypt(compressedBase64, cryptoPassword)
                SyncFile(encrypted = true, compressed = true, ciphertext = ciphertext)
            } else {
                SyncFile(data = snapshot)
            }
            val outputJson = json.encodeToString(SyncFile.serializer(), syncFileWrapper)
            val compressed = compress(outputJson)
            tempFile.writeBytes(compressed)
            val snapshotUrl = baseDir + SNAPSHOT_PREFIX + seq + SNAPSHOT_SUFFIX
            val result = webDavClient.backup(snapshotUrl, user, pass, tempFile)
            return result.isSuccess
        } catch (_: Exception) {
            return false
        } finally {
            if (tempFile.exists()) tempFile.delete()
        }
    }

    /**
     * Gzip 压缩
     */
    private fun compress(text: String): ByteArray {
        val bos = ByteArrayOutputStream()
        GZIPOutputStream(bos).use { gzip ->
            gzip.write(text.toByteArray(Charsets.UTF_8))
            gzip.finish()
        }
        return bos.toByteArray()
    }

    /**
     * Gzip 解压
     */
    private fun decompress(bytes: ByteArray): String {
        return GZIPInputStream(ByteArrayInputStream(bytes)).bufferedReader().use { it.readText() }
    }

    companion object {
        private const val MAX_BACKUPS = 5
        private const val COMPACTION_THRESHOLD = 200
        private const val KEY_SYNC_DIRTY = "sync_dirty"
        private const val KEY_CATEGORY_BUDGET_SYNC_V1 = "category_budget_sync_v1"
        private const val SNAPSHOT_PREFIX = "snapshot_"
        private const val SNAPSHOT_SUFFIX = ".json.gz"
    }
}
