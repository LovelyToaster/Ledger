package com.verdantgem.ledger.data.remote

import android.content.Context
import android.net.Uri
import android.util.Log
import com.verdantgem.ledger.data.local.SyncChangeLog
import com.verdantgem.ledger.data.local.SyncChangeLogDao
import com.verdantgem.ledger.data.model.Budget
import com.verdantgem.ledger.data.model.Category
import com.verdantgem.ledger.data.model.Record
import com.verdantgem.ledger.data.repository.LedgerRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.Base64
import java.util.Date
import java.util.Locale
import java.util.UUID
import java.util.zip.GZIPInputStream
import java.util.zip.GZIPOutputStream
import javax.inject.Inject
import javax.inject.Singleton
import javax.net.ssl.SSLHandshakeException

sealed class SyncResult {
    data object Success : SyncResult()
    data class Error(val message: String, val retryable: Boolean = false) : SyncResult()
}

@Singleton
class SyncManager @Inject constructor(
    @ApplicationContext private val context: Context,
    private val webDavClient: WebDavClient,
    private val cryptoManager: CryptoManager,
    private val repository: LedgerRepository,
    private val syncChangeLogDao: SyncChangeLogDao
) {
    private val mutex = Mutex()
    private val json = Json { ignoreUnknownKeys = true; encodeDefaults = true }
    private val prefs = context.getSharedPreferences("ledger_settings", Context.MODE_PRIVATE)
    private val _isSyncing = MutableStateFlow(false)
    val isSyncing: StateFlow<Boolean> = _isSyncing.asStateFlow()
    private val backupMutex = Mutex()

    suspend fun backupIfConfigured() {
        val config = readConfig() ?: return
        if (config.autoBackup) backupMutex.withLock { backupDatabase(config) }
    }

    suspend fun syncIfConfigured(ignoreAutoSync: Boolean = false): SyncResult? = runSync {
        val config = readConfig()
        if (config == null || (!ignoreAutoSync && !config.autoSync)) {
            return@runSync if (ignoreAutoSync) SyncResult.Error("请先配置 WebDAV 和同步身份") else null
        }
        sync(config)
    }

    internal suspend fun uploadPendingChanges(): SyncResult? = runSync {
        val config = readConfig()?.takeIf { it.autoSync } ?: return@runSync null
        val result = try {
            if (syncChangeLogDao.getUnsyncedCount() == 0) return@runSync null
            ensureSyncDirectory(config.baseDir, config.user, config.pass)
            pushChanges(config.baseDir, config.user, config.pass, config.cryptoPw)
        } catch (e: Exception) {
            syncFailure("后台同步准备", e)
        }
        result.also {
            prefs.edit().putString("last_background_sync_error", (result as? SyncResult.Error)?.message).apply()
            if (result == SyncResult.Success) markSyncTime()
        }
    }

    private suspend fun <T> runSync(block: suspend () -> T): T = withContext(Dispatchers.IO) {
        mutex.withLock {
            _isSyncing.value = true
            try {
                block()
            } finally {
                _isSyncing.value = false
            }
        }
    }

    private suspend fun backupDatabase(config: SyncConfig): SyncResult = withContext(Dispatchers.IO) {
        val tempFile = File(context.cacheDir, "backup_upload_temp")
        try {
            val dbFile = context.getDatabasePath("ledger_db")
            if (!dbFile.exists()) return@withContext SyncResult.Error("Database not found")

            // Gzip 压缩数据库文件
            GZIPOutputStream(tempFile.outputStream()).use { gzip ->
                dbFile.inputStream().use { input -> input.copyTo(gzip) }
                gzip.finish()
            }

            val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
            val backupFilename = "ledger_backup_$timestamp.db.gz"
            val baseUrl = config.baseDir
            val remoteUrl = baseUrl + backupFilename
            val user = config.user
            val pass = config.pass

            ensureSyncDirectory(baseUrl, user, pass)
            val result = webDavClient.backup(remoteUrl, user, pass, tempFile)
            if (result.isFailure) {
                return@withContext SyncResult.Error(result.exceptionOrNull()?.message ?: "Backup upload failed")
            }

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
            syncFailure("数据库备份", e)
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
            baseDir = ensureSubPath(url, syncUsername), user = user, pass = pass,
            autoSync = prefs.getBoolean("webdav_auto_sync", false),
            autoBackup = prefs.getBoolean("webdav_auto_backup", false),
            cryptoPw = prefs.getString("webdav_crypto_password", null)
        )
    }

    private data class SyncConfig(
        val baseDir: String, val user: String, val pass: String, val cryptoPw: String?,
        val autoSync: Boolean, val autoBackup: Boolean
    )

    private fun ensureSubPath(url: String, username: String): String {
        val base = if (url.endsWith("/")) url else "$url/"
        return "$base${Uri.encode("简记账")}/${Uri.encode(username)}/"
    }

    private suspend fun sync(config: SyncConfig): SyncResult {
        val (baseDir, user, pass, cryptoPassword) = config
        return try {
            ensureSyncDirectory(baseDir, user, pass)
            migrateCategoryBudgetSyncOnce()
            val remoteIdentity = "$baseDir\n$user"
            val previousIdentity = prefs.getString("last_pull_target", null)
            if (previousIdentity != null && previousIdentity != remoteIdentity) clearPullCursors().apply()
            prefs.edit().putString("last_pull_target", remoteIdentity).apply()
            enqueueLocalState()
            val pullResult = pullChanges(baseDir, user, pass, cryptoPassword)
            val repairError = try {
                repository.repairCategoryBudgetTargets()
                null
            } catch (e: Exception) {
                syncFailure("修复分类预算同步项", e)
            }
            val pushResult = pushChanges(baseDir, user, pass, cryptoPassword)
            val errors = listOfNotNull(pullResult as? SyncResult.Error, repairError, pushResult as? SyncResult.Error)
            if (errors.isEmpty()) {
                prefs.edit().remove("last_background_sync_error").apply()
                markSyncTime()
                SyncResult.Success
            } else {
                SyncResult.Error(errors.joinToString("。") { it.message }, errors.all { it.retryable })
            }
        } catch (e: Exception) {
            syncFailure("同步准备", e)
        }
    }

    private suspend fun ensureSyncDirectory(baseDir: String, user: String, pass: String) {
        val creation = webDavClient.mkdir(baseDir, user, pass)
        if (creation.isSuccess) return
        val error = creation.exceptionOrNull()
        if (error is WebDavHttpException && error.code == 409) {
            val appDir = baseDir.trimEnd('/').substringBeforeLast('/') + "/"
            ensureCollection(appDir, user, pass)
            ensureCollection(baseDir, user, pass)
        } else {
            webDavClient.listResources(baseDir, user, pass).getOrThrow()
        }
    }

    private suspend fun ensureCollection(url: String, user: String, pass: String) {
        if (webDavClient.mkdir(url, user, pass).isFailure) {
            webDavClient.listResources(url, user, pass).getOrThrow()
        }
    }

    private fun markSyncTime() {
        prefs.edit().putLong("last_sync_time", System.currentTimeMillis()).apply()
    }

    private fun syncFailure(stage: String, error: Exception): SyncResult.Error {
        if (error is CancellationException) throw error
        val (reason, retryable) = when (error) {
            is WebDavHttpException -> error.message.orEmpty() to
                (error.code in 500..599 || error.code in listOf(404, 408, 409, 412, 423, 425, 429))
            is SSLHandshakeException -> "HTTPS 证书或握手异常" to false
            is IOException -> "网络或文件读取异常" to true
            else -> "数据或同步配置异常" to false
        }
        return SyncResult.Error("$stage：$reason", retryable)
    }

    private fun migrateCategoryBudgetSyncOnce() {
        if (prefs.getBoolean(KEY_CATEGORY_BUDGET_SYNC_V1, false)) return
        val edit = clearPullCursors()
        edit.putBoolean(KEY_CATEGORY_BUDGET_SYNC_V1, true)
        edit.apply()
    }

    private suspend fun enqueueLocalState(force: Boolean = false) = repository.withSyncTransaction {
        if (!force && syncChangeLogDao.getTotalCount() > 0) return@withSyncTransaction
        val deviceId = repository.deviceId
        val entries = buildList {
            for (record in repository.getAllRecordsForSync()) {
                add(SyncChangeLog(
                    seq = 0, entity = "record", uuid = record.syncUuid, operation = "upsert",
                    data = json.encodeToString(SyncRecord.serializer(), record.toSync()),
                    changedAt = record.updatedAt, deviceId = deviceId
                ))
            }
            for (category in repository.getAllCategoriesForSync()) {
                add(SyncChangeLog(
                    seq = 0, entity = "category", uuid = category.syncUuid, operation = "upsert",
                    data = json.encodeToString(SyncCategory.serializer(), category.toSync()),
                    changedAt = category.updatedAt, deviceId = deviceId
                ))
            }
            for (budget in repository.getAllBudgetsForSync()) {
                add(SyncChangeLog(
                    seq = 0, entity = if (budget.categorySyncUuid == Budget.ALL_EXPENSES_CATEGORY_KEY) "budget" else "category_budget",
                    uuid = budget.syncUuid, operation = "upsert",
                    data = json.encodeToString(SyncBudget.serializer(), budget.toSync()),
                    changedAt = budget.updatedAt, deviceId = deviceId
                ))
            }
        }
        syncChangeLogDao.appendAll(entries)
    }

    private suspend fun pushChanges(
        baseDir: String, user: String, pass: String, cryptoPassword: String?
    ): SyncResult {
        return try {
            val unsynced = syncChangeLogDao.getUnsyncedChanges()
            if (unsynced.isEmpty()) return SyncResult.Success

            val deviceId = repository.deviceId
            val changesDir = deviceChangesUrl(baseDir, deviceId)
            // 确保 changes/{deviceId}/ 目录存在
            ensureCollection(baseDir + "changes/", user, pass)
            ensureCollection(changesDir, user, pass)

            val maxBatch = listBatches(changesDir, user, pass).keys.maxOrNull() ?: 0
            val nextBatch = Math.addExact(maxBatch, 1)
            val maxSeq = unsynced.maxOf { it.seq }

            // 从变更日志反序列化实体
            val records = mutableListOf<SyncRecord>()
            val categories = mutableListOf<SyncCategory>()
            val budgets = mutableListOf<SyncBudget>()
            val categoryBudgets = mutableListOf<SyncBudget>()
            for (entry in unsynced) {
                when (entry.entity) {
                    "record" -> records.add(json.decodeFromString<SyncRecord>(entry.data))
                    "category" -> categories.add(json.decodeFromString<SyncCategory>(entry.data))
                    "budget" -> budgets.add(json.decodeFromString<SyncBudget>(entry.data))
                    "category_budget" -> categoryBudgets.add(json.decodeFromString<SyncBudget>(entry.data))
                    else -> error("未识别的同步变更类型")
                }
            }

            val batch = SyncChangeBatch(
                deviceId = deviceId,
                batchNum = nextBatch,
                records = records,
                categories = categories,
                budgets = budgets,
                categoryBudgets = categoryBudgets
            )

            val batchJsonStr = json.encodeToString(SyncChangeBatch.serializer(), batch)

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
                val batchUrl = batchFileUrl(baseDir, deviceId, nextBatch)
                webDavClient.backup(batchUrl, user, pass, tempFile, createOnly = true).getOrThrow()
            } finally {
                if (tempFile.exists()) tempFile.delete()
            }

            // 标记已推送
            syncChangeLogDao.markSynced(maxSeq)

            Log.d(TAG, "发送提交，批次=$nextBatch，日志行数=${unsynced.size}")
            SyncResult.Success
        } catch (e: Exception) {
            syncFailure("推送本地变更", e)
        }
    }

    private suspend fun pullChanges(
        baseDir: String, user: String, pass: String, cryptoPassword: String?
    ): SyncResult {
        val myDeviceId = repository.deviceId
        val pendingRecords = mutableListOf<SyncRecord>()
        val pendingCategories = mutableListOf<SyncCategory>()
        val pendingBudgets = mutableListOf<SyncBudget>()
        val pendingCategoryBudgets = mutableListOf<SyncBudget>()
        val cursorUpdates = prefs.edit()
        var firstError: SyncResult.Error? = null
        var received = false

        fun recordFailure(stage: String, error: Exception) {
            val result = syncFailure(stage, error)
            Log.w(TAG, result.message)
            if (firstError == null) firstError = result
        }

        val snapshotName = try {
            val files = webDavClient.listResources(baseDir, user, pass).getOrThrow()
            applyLatestSnapshot(files, baseDir, user, pass, cryptoPassword) {
                pendingRecords.addAll(it.records)
                pendingCategories.addAll(it.categories)
                pendingBudgets.addAll(it.budgets)
                pendingCategoryBudgets.addAll(it.categoryBudgets)
            }
        } catch (e: Exception) {
            recordFailure("拉取快照", e)
            null
        }
        if (snapshotName != null) {
            received = true
            cursorUpdates.putString("last_snapshot_file", snapshotName.href.extractName())
            cursorUpdates.putString("last_snapshot_version", snapshotName.version)
            for (key in prefs.all.keys) {
                if (key.startsWith("known_batch_") || key.startsWith("known_batch_version_")) {
                    cursorUpdates.remove(key)
                }
            }
        }

        val changesDir = baseDir + "changes/"
        val deviceDirs = try {
            webDavClient.listResources(changesDir, user, pass).getOrThrow()
        } catch (e: Exception) {
            if (e !is WebDavHttpException || e.code != 404 ||
                prefs.all.keys.any { it.startsWith("known_batch_") }
            ) recordFailure("发现远端设备", e)
            emptyList()
        }
        for (dir in deviceDirs) {
            val deviceId = dir.href.extractName()
            if (deviceId == myDeviceId || !dir.isCollection && !DEVICE_ID.matches(deviceId)) continue
            try {
                val batchDir = deviceChangesUrl(baseDir, deviceId)
                val batches = listBatches(batchDir, user, pass)
                val cursorKey = "known_batch_$deviceId"
                val versionKey = "known_batch_version_$deviceId"
                val savedBatch = if (snapshotName == null) prefs.getInt(cursorKey, 0) else 0
                val savedVersion = if (savedBatch > 0) prefs.getString(versionKey, null) else null
                val currentVersion = batches[savedBatch]?.version
                val maxBatch = batches.keys.maxOrNull() ?: continue
                var applied = when {
                    maxBatch < savedBatch -> 0
                    savedVersion != null && currentVersion != null && currentVersion != savedVersion -> 0
                    savedBatch > 0 && savedVersion == null && currentVersion != null -> savedBatch - 1
                    else -> savedBatch
                }
                if (applied >= maxBatch) continue
                for (batchNum in (applied + 1)..maxBatch) {
                    try {
                        val url = batches[batchNum]?.let { batchDir + it.href.extractName() }
                            ?: batchFileUrl(baseDir, deviceId, batchNum)
                        val batch = readBatch(url, user, pass, cryptoPassword)
                        check(batch.batchNum == batchNum && batch.deviceId == deviceId) {
                            "批次标识与文件路径不符"
                        }
                        pendingRecords.addAll(batch.records)
                        pendingCategories.addAll(batch.categories)
                        pendingBudgets.addAll(batch.budgets)
                        pendingCategoryBudgets.addAll(batch.categoryBudgets)
                        received = true
                        applied = batchNum
                        cursorUpdates.putInt(cursorKey, applied)
                        cursorUpdates.putString(versionKey, batches[applied]?.version)
                    } catch (e: Exception) {
                        recordFailure("拉取批次 ${deviceId.take(8)}/$batchNum", e)
                        break
                    }
                }
            } catch (e: Exception) {
                recordFailure("发现批次 ${deviceId.take(8)}", e)
            }
        }

        if (received) {
            try {
                mergePendingChanges(pendingRecords, pendingCategories, pendingBudgets, pendingCategoryBudgets)
                cursorUpdates.apply()
                Log.d(TAG, "接收提交，账单变更数=${pendingRecords.size}")
            } catch (e: Exception) {
                return syncFailure("合并远端变更", e)
            }
        }
        return firstError ?: SyncResult.Success
    }

    private suspend fun applyLatestSnapshot(
        files: List<WebDavResource>,
        baseDir: String,
        user: String,
        pass: String,
        cryptoPassword: String?,
        apply: (SyncSnapshot) -> Unit
    ): WebDavResource? {
        val latest = files
            .mapNotNull { file ->
                val name = file.href.extractName()
                if (!name.startsWith(SNAPSHOT_PREFIX) || !name.endsWith(SNAPSHOT_SUFFIX)) return@mapNotNull null
                val seq = name.removePrefix(SNAPSHOT_PREFIX).removeSuffix(SNAPSHOT_SUFFIX).toIntOrNull()
                seq?.takeIf { it > 0 }?.let { it to file }
            }
            .maxByOrNull { it.first }?.second
            ?: files.firstOrNull { it.href.extractName() == "snapshot.json.gz" }
            ?: return null
        val name = latest.href.extractName()
        if (name == prefs.getString("last_snapshot_file", null) &&
            latest.version == prefs.getString("last_snapshot_version", null)
        ) return null
        val snapshot = readRemoteJson(baseDir + name, user, pass) { source ->
            val wrapper = json.decodeFromString<SyncFile>(source)
            if (wrapper.encrypted) {
                val password = requireNotNull(cryptoPassword?.takeIf { it.isNotBlank() }) { "需要同步加密密码" }
                val text = cryptoManager.decrypt(wrapper.ciphertext, password)
                json.decodeFromString<SyncSnapshot>(
                    if (wrapper.compressed) decompress(Base64.getDecoder().decode(text)) else text
                )
            } else checkNotNull(wrapper.data) { "快照内容为空" }
        }
        apply(snapshot)
        return latest
    }

    private suspend fun readBatch(
        url: String, user: String, pass: String, cryptoPassword: String?
    ): SyncChangeBatch = readRemoteJson(url, user, pass) { source ->
        val wrapper = json.decodeFromString<BatchFile>(source)
        val data = if (wrapper.encrypted) {
            val password = requireNotNull(cryptoPassword?.takeIf { it.isNotBlank() }) { "需要同步加密密码" }
            val decrypted = cryptoManager.decrypt(wrapper.ciphertext, password)
            decompress(Base64.getDecoder().decode(decrypted))
        } else checkNotNull(wrapper.data) { "批次内容为空" }
        json.decodeFromString<SyncChangeBatch>(data)
    }

    private suspend fun <T> readRemoteJson(
        url: String, user: String, pass: String, decode: (String) -> T
    ): T {
        val tempFile = File.createTempFile("sync_pull_", ".gz", context.cacheDir)
        try {
            webDavClient.restore(url, user, pass, tempFile).getOrThrow()
            return decode(decompress(tempFile.readBytes()))
        } finally {
            tempFile.delete()
        }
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

    suspend fun resetSync(): SyncResult = runSync {
        val config = readConfig() ?: return@runSync SyncResult.Error("请先配置 WebDAV 和同步身份")
        try {
            enqueueLocalState(force = true)
            clearPullCursors().apply()
            sync(config)
        } catch (e: Exception) {
            syncFailure("重新同步", e)
        }
    }

    private fun clearPullCursors() = prefs.edit().also { edit ->
        for (key in prefs.all.keys) {
            if (key.startsWith("known_batch_") || key.startsWith("last_snapshot_")) edit.remove(key)
        }
    }

    private fun String.extractName(): String = trim('/').substringAfterLast('/')

    private fun deviceChangesUrl(baseDir: String, deviceId: String) =
        baseDir + "changes/" + deviceId + "/"

    private fun batchFileUrl(baseDir: String, deviceId: String, batchNum: Int) =
        deviceChangesUrl(baseDir, deviceId) + String.format(Locale.ROOT, "%06d", batchNum) + ".json.gz"

    private suspend fun listBatches(dirUrl: String, user: String, pass: String): Map<Int, WebDavResource> =
        webDavClient.listResources(dirUrl, user, pass).getOrThrow()
            .mapNotNull { resource ->
                val name = resource.href.extractName()
                if (!name.endsWith(".json.gz")) return@mapNotNull null
                val number = Uri.decode(name.removeSuffix(".json.gz")).toIntOrNull()
                number?.takeIf { it > 0 }?.let { it to resource }
            }.toMap()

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
        if (bytes.size < 2 || bytes[0] != 0x1f.toByte() || bytes[1] != 0x8b.toByte()) {
            return bytes.toString(Charsets.UTF_8)
        }
        return GZIPInputStream(ByteArrayInputStream(bytes)).bufferedReader().use { it.readText() }
    }

    companion object {
        private const val MAX_BACKUPS = 5
        private const val TAG = "LedgerSync"
        private val DEVICE_ID = Regex("[0-9a-fA-F-]{36}")
        private const val KEY_CATEGORY_BUDGET_SYNC_V1 = "category_budget_sync_v1"
        private const val SNAPSHOT_PREFIX = "snapshot_"
        private const val SNAPSHOT_SUFFIX = ".json.gz"
    }
}
