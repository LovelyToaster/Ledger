package com.verdantgem.ledger.data.repository

import android.content.Context
import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import androidx.room.withTransaction
import com.verdantgem.ledger.data.local.BrandMappingDao
import com.verdantgem.ledger.data.local.BudgetDao
import com.verdantgem.ledger.data.local.BudgetUsageRow
import com.verdantgem.ledger.data.local.CategoryDao
import com.verdantgem.ledger.data.local.LedgerDatabase
import com.verdantgem.ledger.data.local.RecordDao
import com.verdantgem.ledger.data.local.SyncChangeLog
import com.verdantgem.ledger.data.local.SyncChangeLogDao
import com.verdantgem.ledger.data.model.BrandMapping
import com.verdantgem.ledger.data.model.Budget
import com.verdantgem.ledger.data.model.Category
import com.verdantgem.ledger.data.model.Record
import com.verdantgem.ledger.data.DataChangeNotifier
import com.verdantgem.ledger.data.remote.AddressResult
import com.verdantgem.ledger.data.remote.SyncRecord
import com.verdantgem.ledger.data.remote.toSync
import com.verdantgem.ledger.domain.parser.SmartParser
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class LedgerRepository @Inject constructor(
    private val database: LedgerDatabase,
    private val recordDao: RecordDao,
    private val categoryDao: CategoryDao,
    private val budgetDao: BudgetDao,
    private val brandMappingDao: BrandMappingDao,
    private val changeNotifier: DataChangeNotifier,
    private val syncChangeLogDao: SyncChangeLogDao,
    @ApplicationContext private val context: Context
) {
    private val databaseRepairMutex = Mutex()
    private val prefs = context.getSharedPreferences("ledger_settings", Context.MODE_PRIVATE)
    private val deviceId: String by lazy {
        var id = prefs.getString("device_id", null)
        if (id == null) {
            id = UUID.randomUUID().toString()
            prefs.edit().putString("device_id", id).apply()
        }
        id
    }
    val allRecords: Flow<List<Record>> = recordDao.getAllRecords()
    val allCategories: Flow<List<Category>> = categoryDao.getAllCategories()
    val allBrandMappings: Flow<List<BrandMapping>> = brandMappingDao.getAllMappings()

    fun getNoteSuggestions(query: String, limit: Int = 6): Flow<List<String>> =
        recordDao.getNoteSuggestions(query.trim(), limit)

    val totalExpenseFlow: Flow<Double> = recordDao.getTotalExpenseFlow()
    val totalIncomeFlow: Flow<Double> = recordDao.getTotalIncomeFlow()

    private val syncJson = kotlinx.serialization.json.Json { ignoreUnknownKeys = true; encodeDefaults = true }

    private fun buildLogEntry(entity: String, uuid: String, operation: String, data: String, changedAt: Long): SyncChangeLog {
        return SyncChangeLog(
            seq = 0,
            entity = entity,
            uuid = uuid,
            operation = operation,
            data = data,
            changedAt = changedAt,
            deviceId = deviceId
        )
    }

    private suspend fun logRecordChange(record: com.verdantgem.ledger.data.model.Record, operation: String, strict: Boolean = false) {
        try {
            val syncRecord = record.toSync()
            val jsonStr = syncJson.encodeToString(
                com.verdantgem.ledger.data.remote.SyncRecord.serializer(),
                syncRecord
            )
            syncChangeLogDao.appendNext(
                buildLogEntry("record", record.syncUuid, operation, jsonStr, record.updatedAt)
            )
        } catch (e: Exception) {
            if (strict) throw e
            // 日志写入失败不阻断业务操作
        }
    }

    private suspend fun logCategoryChange(category: com.verdantgem.ledger.data.model.Category, operation: String) {
        try {
            val syncCat = category.toSync()
            val jsonStr = syncJson.encodeToString(
                com.verdantgem.ledger.data.remote.SyncCategory.serializer(),
                syncCat
            )
            syncChangeLogDao.appendNext(
                buildLogEntry("category", category.syncUuid, operation, jsonStr, category.updatedAt)
            )
        } catch (e: Exception) {
            // 日志写入失败不阻断业务操作
        }
    }

    private suspend fun logBudgetChange(budget: com.verdantgem.ledger.data.model.Budget, operation: String) {
        try {
            val syncBudget = budget.toSync()
            val jsonStr = syncJson.encodeToString(
                com.verdantgem.ledger.data.remote.SyncBudget.serializer(),
                syncBudget
            )
            syncChangeLogDao.appendNext(
                buildLogEntry(
                    if (budget.categorySyncUuid == Budget.ALL_EXPENSES_CATEGORY_KEY) "budget" else "category_budget",
                    budget.syncUuid,
                    operation,
                    jsonStr,
                    budget.updatedAt
                )
            )
        } catch (e: Exception) {
            // 日志写入失败不阻断业务操作
        }
    }

    fun getRecordsPaged(
        query: String = "",
        searchStartTime: Long? = null,
        searchEndTime: Long? = null,
        searchCategoryName: String? = null
    ): Flow<PagingData<Record>> {
        return Pager(
            config = PagingConfig(
                pageSize = 20,
                initialLoadSize = 20,
                enablePlaceholders = false
            ),
            pagingSourceFactory = {
                when {
                    query.isNotEmpty() && searchCategoryName != null && searchStartTime != null && searchEndTime != null ->
                        recordDao.getSearchWithCategoryAndDateRangePagingSource(query, searchCategoryName, searchStartTime, searchEndTime)
                    query.isNotEmpty() && searchStartTime != null && searchEndTime != null ->
                        recordDao.getSearchWithDateRangePagingSource(query, searchStartTime, searchEndTime)
                    searchCategoryName != null && searchStartTime != null && searchEndTime != null ->
                        recordDao.getRecordsByCategoryPagingSource(searchCategoryName, searchStartTime, searchEndTime)
                    query.isNotEmpty() && searchCategoryName != null ->
                        recordDao.getSearchWithCategoryOnlyPagingSource(query, searchCategoryName)
                    query.isNotEmpty() ->
                        recordDao.getSearchPagingSource(query)
                    searchCategoryName != null ->
                        recordDao.getRecordsByCategoryOnlyPagingSource(searchCategoryName)
                    searchStartTime != null && searchEndTime != null ->
                        recordDao.getRecordsInDateRange(searchStartTime, searchEndTime)
                    else ->
                        recordDao.getPagingSource()
                }
            }
        ).flow
    }

    fun getRecordsByCategoryPaged(categoryName: String, isParent: Boolean, isIncome: Boolean, startTime: Long, endTime: Long): Flow<PagingData<Record>> {
        return Pager(
            config = PagingConfig(pageSize = 20, initialLoadSize = 20, enablePlaceholders = false),
            pagingSourceFactory = {
                if (isParent) recordDao.getRecordsByParentCategoryPagingSource(categoryName, isIncome, startTime, endTime)
                else recordDao.getRecordsByCategoryPagingSource(categoryName, startTime, endTime)
            }
        ).flow
    }

    suspend fun getRecordById(id: Long): Record? = recordDao.getRecordById(id)

    suspend fun deleteRecordsByIds(ids: Set<Long>) {
        val now = System.currentTimeMillis()
        ids.forEach { id ->
            val entity = recordDao.getRecordById(id)
            if (entity != null) {
                logRecordChange(entity.copy(deleted = true, updatedAt = now), "delete")
            }
            recordDao.softDeleteRecord(id, now)
        }
        changeNotifier.notifyChange()
    }

    suspend fun quickRecord(input: String, categoryName: String? = null, isIncome: Boolean = false, addressResult: AddressResult? = null, billDate: Long = System.currentTimeMillis()): Boolean {
        val parseResult = SmartParser.parse(input) ?: return false
        return saveRecordWithFallback(parseResult.amount, parseResult.note, categoryName, isIncome, addressResult, billDate)
    }

    suspend fun saveRecordWithFallback(amount: Double, note: String, categoryNameInput: String?, isIncome: Boolean, addressResult: AddressResult? = null, billDate: Long = System.currentTimeMillis()): Boolean {
        val requestedCategory = categoryNameInput
            ?.takeIf { it.isNotBlank() }
            ?.let { categoryDao.getCategoryByName(it) }
            ?.takeIf { it.isIncome == isIncome }
        val compatibleCategories = categoryDao.getAllCategoriesList()
            .filter { it.isIncome == isIncome }
        val cat = requestedCategory
            ?: compatibleCategories.firstOrNull { !isIncome && it.name == "其他" && it.parentName == null }
            ?: compatibleCategories.firstOrNull { it.parentName == null }
            ?: compatibleCategories.firstOrNull()
            ?: return false
        val id = recordDao.insertRecord(Record(
            amount = amount,
            note = note,
            categoryId = cat.id,
            categoryName = cat.name,
            date = billDate,
            address = addressResult?.address ?: "",
            latitude = addressResult?.latitude,
            longitude = addressResult?.longitude
        ))
        val fullRecord = recordDao.getRecordById(id)
        if (fullRecord != null) {
            logRecordChange(fullRecord, "upsert")
        }
        changeNotifier.notifyChange()
        return true
    }

    suspend fun insertRecord(record: Record): Long {
        val id = recordDao.insertRecord(record)
        val fullRecord = recordDao.getRecordById(id)
        if (fullRecord != null) {
            logRecordChange(fullRecord, "upsert")
        }
        changeNotifier.notifyChange()
        return id
    }

    suspend fun softDeleteRecord(record: Record) {
        val entity = recordDao.getRecordById(record.id)
        if (entity != null) {
            logRecordChange(entity.copy(deleted = true, updatedAt = System.currentTimeMillis()), "delete")
        }
        recordDao.softDeleteRecord(record.id)
        changeNotifier.notifyChange()
    }

    suspend fun addCategory(category: Category) {
        val existed = categoryDao.getCategoryByName(category.name)
        categoryDao.insertCategories(listOf(category))
        val inserted = categoryDao.getCategoryByName(category.name)
        // 仅当分类此前不存在（即本次为真正新增）时才记录 upsert 日志
        // 若已存在，insertCategories 的 IGNORE 策略会静默跳过，不应产生虚假变更
        if (inserted != null && existed == null) {
            logCategoryChange(inserted, "upsert")
        }
        changeNotifier.notifyChange()
    }

    suspend fun softDeleteCategory(category: Category) {
        val entity = categoryDao.getCategoryById(category.id)
        val now = System.currentTimeMillis()
        if (entity != null) {
            logCategoryChange(entity.copy(deleted = true, updatedAt = now), "delete")
            if (entity.syncUuid.isNotBlank()) {
                budgetDao.getBudgetByCategorySyncUuid(entity.syncUuid)?.let { budget ->
                    if (!budget.deleted) {
                        val deletedBudget = budget.copy(deleted = true, updatedAt = now)
                        logBudgetChange(deletedBudget, "delete")
                        budgetDao.softDeleteBudget(budget.id, now)
                    }
                }
            }
        }
        categoryDao.softDeleteCategory(category.id, now)
        changeNotifier.notifyChange()
    }

    suspend fun updateCategory(category: Category) {
        categoryDao.updateCategory(category)
        val fullCat = categoryDao.getCategoryById(category.id)
        if (fullCat != null) {
            logCategoryChange(fullCat, "upsert")
        }
        changeNotifier.notifyChange()
    }

    val budgetsFlow: Flow<List<Budget>> = budgetDao.getBudgetsFlow()

    fun getCategoryBudgetUsageFlow(start: Long, end: Long): Flow<List<BudgetUsageRow>> =
        budgetDao.getCategoryBudgetUsageFlow(start, end)

    fun getMonthlyExpenseFlow(start: Long, end: Long): Flow<Double> =
        recordDao.getMonthlyExpenseFlow(start, end)

    fun getMonthlyIncomeFlow(start: Long, end: Long): Flow<Double> =
        recordDao.getMonthlyIncomeFlow(start, end)

    suspend fun updateRecordBillDate(id: Long, billDate: Long) {
        recordDao.updateBillDate(id, billDate)
        val fullRecord = recordDao.getRecordById(id)
        if (fullRecord != null) {
            logRecordChange(fullRecord, "upsert")
        }
        changeNotifier.notifyChange()
    }

    suspend fun updateRecordNote(id: Long, note: String) {
        recordDao.updateRecordNote(id, note)
        val fullRecord = recordDao.getRecordById(id)
        if (fullRecord != null) {
            logRecordChange(fullRecord, "upsert")
        }
        changeNotifier.notifyChange()
    }

    suspend fun updateRecordCategory(id: Long, categoryId: Long, categoryName: String) {
        recordDao.updateRecordCategory(id, categoryId, categoryName)
        val fullRecord = recordDao.getRecordById(id)
        if (fullRecord != null) {
            logRecordChange(fullRecord, "upsert")
        }
        changeNotifier.notifyChange()
    }

    suspend fun updateRecordAmount(id: Long, amount: Double) {
        recordDao.updateRecordAmount(id, amount)
        val fullRecord = recordDao.getRecordById(id)
        if (fullRecord != null) {
            logRecordChange(fullRecord, "upsert")
        }
        changeNotifier.notifyChange()
    }

    suspend fun saveOverallBudget(amount: Double) {
        saveBudgetInternal(
            category = null,
            amount = amount
        )
    }

    suspend fun saveCategoryBudget(category: Category, amount: Double) {
        require(!category.isIncome && category.parentName == null) { "分类预算只能设置在一级支出分类上" }
        require(category.syncUuid.isNotBlank()) { "分类缺少同步标识" }
        saveBudgetInternal(category, amount)
    }

    private suspend fun saveBudgetInternal(category: Category?, amount: Double) {
        require(amount > 0) { "预算金额必须大于 0" }
        val categorySyncUuid = category?.syncUuid ?: Budget.ALL_EXPENSES_CATEGORY_KEY
        val categoryName = category?.name ?: "总预算"
        val existing = budgetDao.getBudgetByCategorySyncUuid(categorySyncUuid)
        val budget = Budget(
            id = existing?.id ?: 0,
            syncUuid = existing?.syncUuid ?: UUID.randomUUID().toString(),
            categorySyncUuid = categorySyncUuid,
            categoryName = categoryName,
            monthlyAmount = amount,
            updatedAt = System.currentTimeMillis(),
            deleted = false
        )
        budgetDao.upsertBudget(budget)
        logBudgetChange(budget, "upsert")
        changeNotifier.notifyChange()
    }

    /** 兼容旧调用方，默认保存总预算。 */
    suspend fun saveBudget(amount: Double) = saveOverallBudget(amount)

    suspend fun clearBudget(budget: Budget) {
        val current = budgetDao.getBudgetBySyncUuid(budget.syncUuid) ?: budget
        val deletedBudget = current.copy(deleted = true, updatedAt = System.currentTimeMillis())
        logBudgetChange(deletedBudget, "delete")
        budgetDao.softDeleteBudget(current.id, deletedBudget.updatedAt)
        changeNotifier.notifyChange()
    }

    /** 兼容旧调用方，清除总预算。 */
    suspend fun clearBudget() {
        budgetDao.getBudgetByCategorySyncUuid(Budget.ALL_EXPENSES_CATEGORY_KEY)?.let { clearBudget(it) }
    }

    suspend fun getAllCategoriesList(): List<Category> = categoryDao.getAllCategoriesList()

    /**
     * 批量导入 Record，每条使用独立 id（自增），最后触发一次同步通知
     * @param onProgress 每 50 条回调一次进度，参数为当前已插入条数
     */
    suspend fun insertRecords(records: List<Record>, onProgress: (Int) -> Unit = {}): Int {
        var count = 0
        val total = records.size
        val logEntries = mutableListOf<SyncChangeLog>()
        for (record in records) {
            val id = recordDao.insertRecord(record)
            val fullRecord = record.copy(id = id)
            val jsonStr = syncJson.encodeToString(SyncRecord.serializer(), fullRecord.toSync())
            logEntries.add(buildLogEntry("record", fullRecord.syncUuid, "upsert", jsonStr, fullRecord.updatedAt))
            count++
            if (count % 50 == 0 || count == total) {
                onProgress(count)
            }
        }
        if (logEntries.isNotEmpty()) {
            try { syncChangeLogDao.appendAll(logEntries) } catch (_: Exception) {}
        }
        if (count > 0) changeNotifier.notifyChange()
        return count
    }

    /**
     * 检查可见账单中的完全重复项。
     *
     * 只把账单内容字段作为匹配条件，忽略本地 id、同步 UUID 和系统时间字段。
     * 这样既能发现重复点击/重复导入产生的行，也不会把仅金额或备注相同的正常账单混在一起。
     */
    suspend fun inspectDatabase(): DatabaseHealthReport = withContext(Dispatchers.IO) {
        buildDatabaseHealthReport(recordDao.getAllRecordsForSync())
    }

    /**
     * 每组重复记录保留最早创建的一条，其余记录软删除，并写入同步变更日志。
     * 软删除不会立即物理清除数据，便于同步到其他设备，也保留了恢复空间。
     */
    suspend fun repairDuplicateRecords(): DatabaseRepairResult = databaseRepairMutex.withLock {
        withContext(Dispatchers.IO) {
            val result = database.withTransaction {
                val before = buildDatabaseHealthReport(recordDao.getAllRecordsForSync())
                val duplicateRecords = before.duplicateGroups
                    .flatMap { it.duplicateRecords }
                    .distinctBy { it.id }

                if (duplicateRecords.isEmpty()) {
                    return@withTransaction DatabaseRepairResult(0, 0)
                }

                val now = maxOf(System.currentTimeMillis(), duplicateRecords.maxOf { it.updatedAt })
                // 先写变更日志，再软删除，确保自动同步能传播修复结果。
                duplicateRecords.forEach { record ->
                    logRecordChange(record.copy(deleted = true, updatedAt = now), "delete", strict = true)
                }
                // 分批执行，避免重复记录很多时超过 SQLite 的绑定参数上限。
                duplicateRecords
                    .map { it.id }
                    .chunked(500)
                    .forEach { ids -> recordDao.softDeleteRecords(ids, now) }
                val after = buildDatabaseHealthReport(recordDao.getAllRecordsForSync())
                DatabaseRepairResult(
                    deletedDuplicateCount = duplicateRecords.size,
                    remainingDuplicateCount = after.duplicateRecordCount
                )
            }
            if (result.deletedDuplicateCount > 0) changeNotifier.notifyChange()
            result
        }
    }

    internal suspend fun <T> withSyncTransaction(block: suspend () -> T): T =
        database.withTransaction { block() }

    private fun buildDatabaseHealthReport(records: List<Record>): DatabaseHealthReport {
        val activeRecords = records.filter { !it.deleted }
        val duplicateGroups = activeRecords
            .groupBy { record ->
                RecordDuplicateKey(
                    amount = record.amount,
                    categoryName = record.categoryName.trim(),
                    note = record.note.trim(),
                    date = record.date,
                    address = record.address.trim(),
                    latitude = record.latitude,
                    longitude = record.longitude
                )
            }
            .values
            .filter { it.size > 1 }
            .map { group ->
                DuplicateRecordGroup(
                    records = group.sortedWith(compareBy<Record> { it.createdAt }.thenBy { it.id })
                )
            }
            .sortedWith(
                compareBy<DuplicateRecordGroup> { it.keptRecord.date }
                    .thenBy { it.keptRecord.id }
            )

        return DatabaseHealthReport(
            totalRecords = records.size,
            activeRecords = activeRecords.size,
            duplicateGroups = duplicateGroups
        )
    }

    private data class RecordDuplicateKey(
        val amount: Double,
        val categoryName: String,
        val note: String,
        val date: Long,
        val address: String,
        val latitude: Double?,
        val longitude: Double?
    )

    suspend fun seedDefaultCategories() {
        if (categoryDao.getCategoryCount() > 0) {
            seedBrandMappings()
            return
        }
        categoryDao.insertCategories(DefaultCategories.getAll())
        seedBrandMappings()
    }

    /**
     * 种子品牌映射数据（仅当 brand_mappings 表为空时执行）
     * 根据 BrandSeedData 中的分类名查找 ID 后写入
     */
    suspend fun seedBrandMappings() {
        if (brandMappingDao.getCount() > 0) return
        val categories = categoryDao.getAllCategoriesList()
        val mappings = BrandSeedData.getAll().mapNotNull { (brandName, categoryName) ->
            val cat = categories.firstOrNull { it.name == categoryName }
            if (cat != null) {
                BrandMapping(
                    brandName = brandName,
                    categoryId = cat.id,
                    source = "default",
                    confirmCount = 3
                )
            } else null
        }
        if (mappings.isNotEmpty()) {
            brandMappingDao.insertAll(mappings)
        }
    }

    /**
     * 用户选择记录：处理品牌映射学习 + miss 衰减
     *
     * - 无已有映射 → 创建新映射，confirmCount=1（需多次确认才生效）
     * - 已有映射且类别相同 → confirmCount++（上限 3），missCount 归零
     * - 已有映射但用户选了不同类别 → missCount++；missCount >= 3 则自动删除
     */
    suspend fun recordUserChoice(brandName: String, chosenCategoryId: Long) {
        val existing = brandMappingDao.getByBrandName(brandName)
        if (existing != null) {
            if (existing.categoryId == chosenCategoryId) {
                brandMappingDao.upsert(existing.copy(
                    confirmCount = minOf(existing.confirmCount + 1, 3),
                    missCount = 0,
                    hitCount = existing.hitCount + 1,
                    updatedAt = System.currentTimeMillis()
                ))
            } else {
                val newMissCount = existing.missCount + 1
                if (newMissCount >= 3) {
                    brandMappingDao.deleteById(existing.id)
                } else {
                    brandMappingDao.upsert(existing.copy(
                        missCount = newMissCount,
                        updatedAt = System.currentTimeMillis()
                    ))
                }
            }
        } else {
            brandMappingDao.upsert(BrandMapping(
                brandName = brandName,
                categoryId = chosenCategoryId,
                source = "user",
                confirmCount = 1
            ))
        }
    }

    /**
     * 获取指定分类下的所有品牌映射
     */
    suspend fun getBrandMappingsByCategory(categoryId: Long): List<BrandMapping> =
        brandMappingDao.getByCategoryId(categoryId)

    /**
     * 删除指定品牌映射
     */
    suspend fun deleteBrandMapping(id: Long) {
        brandMappingDao.deleteById(id)
        changeNotifier.notifyChange()
    }

    /**
     * 手动添加品牌映射（管理界面使用），确认次数满 3 立即生效
     */
    suspend fun addBrandMapping(brandName: String, categoryId: Long) {
        val existing = brandMappingDao.getByBrandName(brandName)
        if (existing == null) {
            brandMappingDao.upsert(BrandMapping(
                brandName = brandName,
                categoryId = categoryId,
                source = "user",
                confirmCount = 3
            ))
            changeNotifier.notifyChange()
        }
    }

    suspend fun resetToDefaultCategories() {
        val now = System.currentTimeMillis()
        getAllBudgetsForSync()
            .filter { it.categorySyncUuid != Budget.ALL_EXPENSES_CATEGORY_KEY && !it.deleted }
            .forEach { budget ->
                val deletedBudget = budget.copy(deleted = true, updatedAt = now)
                logBudgetChange(deletedBudget, "delete")
                budgetDao.softDeleteBudget(budget.id, now)
            }
        categoryDao.deleteAll()
        categoryDao.insertCategories(DefaultCategories.getAll())
        brandMappingDao.deleteAll()
        seedBrandMappings()
        changeNotifier.notifyChange()
    }

    suspend fun getAllRecordsForSync(): List<Record> = recordDao.getAllRecordsForSync()
    suspend fun getAllCategoriesForSync(): List<Category> = categoryDao.getAllCategoriesForSync()
    /** 兼容旧同步调用方，只返回总预算；新同步应使用 getAllBudgetsForSync。 */
    suspend fun getBudgetForSync(): Budget? =
        budgetDao.getBudgetByCategorySyncUuid(Budget.ALL_EXPENSES_CATEGORY_KEY)
    suspend fun getAllBudgetsForSync(): List<Budget> = budgetDao.getAllBudgetsForSync()
    suspend fun getDeletedRecords(): List<Record> = recordDao.getDeletedRecords()

    /**
     * 修复历史同步中因设备分类 UUID 不同而产生的孤立分类预算。
     * 分类预算的业务归属是一级支出分类名称，UUID 只负责跨设备稳定关联；
     * 如果本地已经存在同名分类，则将预算重新绑定到本地分类 UUID。
     */
    suspend fun repairCategoryBudgetTargets(): Int {
        val categories = categoryDao.getAllCategoriesList()
        val categoriesByUuid = categories.associateBy { it.syncUuid }
        val categoriesByName = categories
            .filter { !it.isIncome && it.parentName == null }
            .associateBy { it.name }
        val budgets = getAllBudgetsForSync()
        val now = System.currentTimeMillis()
        val repairs = budgets.mapNotNull { budget ->
            if (budget.deleted || budget.categorySyncUuid == Budget.ALL_EXPENSES_CATEGORY_KEY) {
                return@mapNotNull null
            }
            val category = categoriesByUuid[budget.categorySyncUuid]
                ?: categoriesByName[budget.categoryName]
                ?: return@mapNotNull null
            if (budget.categorySyncUuid == category.syncUuid && budget.categoryName == category.name) {
                null
            } else {
                budget.copy(
                    categorySyncUuid = category.syncUuid,
                    categoryName = category.name,
                    updatedAt = now
                )
            }
        }
        if (repairs.isEmpty()) return 0

        database.withTransaction {
            repairs.forEach { budget ->
                budgetDao.upsertBudget(budget)
                logBudgetChange(budget, "upsert")
            }
        }
        changeNotifier.notifyChange()
        return repairs.size
    }

    /**
     * 将一次拉取中解析出的所有变更在同一个 Room 事务内批量落库。
     * 远程合并不会写入本地变更日志，避免把拉取结果再次推送回远端。
     */
    suspend fun applySyncChanges(
        records: List<Record>,
        categories: List<Category>,
        budgets: List<Budget>
    ) {
        if (records.isEmpty() && categories.isEmpty() && budgets.isEmpty()) return

        database.withTransaction {
            if (records.isNotEmpty()) {
                recordDao.insertRecords(records)
            }
            if (categories.isNotEmpty()) {
                categoryDao.upsertCategories(categories)
            }
            if (budgets.isNotEmpty()) {
                budgets.forEach { budgetDao.upsertBudget(it) }
            }
        }
    }

    suspend fun insertRecordForSync(record: Record) {
        val effectiveSyncUuid = record.syncUuid.ifBlank { java.util.UUID.randomUUID().toString() }
        var existing = recordDao.getRecordBySyncUuid(effectiveSyncUuid)
        // 回退：如果 UUID 找不到但 id 有效，按 id 查找（仅限本地 syncUuid 为空或与目标一致的旧格式记录）
        if (existing == null && record.id > 0) {
            val byId = recordDao.getRecordById(record.id)
            if (byId != null && (byId.syncUuid.isBlank() || byId.syncUuid == effectiveSyncUuid)) {
                existing = byId
            }
        }
        if (existing != null) {
            // 本地已有记录，用远程数据覆盖但保留本地 id，收敛 UUID 为远程值
            recordDao.insertRecord(record.copy(id = existing.id, syncUuid = effectiveSyncUuid))
        } else {
            // 新记录，让 Room 自增 id
            recordDao.insertRecord(record.copy(id = 0, syncUuid = effectiveSyncUuid))
        }
    }

    suspend fun upsertCategoryForSync(category: Category) {
        val effectiveSyncUuid = category.syncUuid.ifBlank { java.util.UUID.randomUUID().toString() }
        var existing = categoryDao.getCategoryBySyncUuid(effectiveSyncUuid)
        // 回退：如果 UUID 找不到但 id 有效，按 id 查找（仅限本地 syncUuid 为空或与目标一致的旧格式记录）
        if (existing == null && category.id > 0) {
            val byId = categoryDao.getCategoryById(category.id)
            if (byId != null && (byId.syncUuid.isBlank() || byId.syncUuid == effectiveSyncUuid)) {
                existing = byId
            }
        }
        // 第三回退：按 (name, parentName, isIncome) 语义匹配（处理重置类别后 ID 漂移）
        if (existing == null) {
            existing = categoryDao.getCategoryByNameAndParent(category.name, category.parentName, category.isIncome)
        }
        if (existing != null) {
            // 更新已有记录，收敛 UUID 为远程值
            categoryDao.upsertCategory(category.copy(id = existing.id, syncUuid = effectiveSyncUuid))
        } else {
            categoryDao.upsertCategory(category.copy(id = 0, syncUuid = effectiveSyncUuid))
        }
    }

    suspend fun upsertBudgetForSync(budget: Budget) {
        val effectiveSyncUuid = budget.syncUuid.ifBlank { java.util.UUID.randomUUID().toString() }
        val existing = budgetDao.getBudgetBySyncUuid(effectiveSyncUuid)
            ?: budgetDao.getBudgetByCategorySyncUuid(budget.categorySyncUuid)
        budgetDao.upsertBudget(
            budget.copy(
                id = existing?.id ?: 0,
                syncUuid = effectiveSyncUuid,
                categorySyncUuid = budget.categorySyncUuid.ifBlank { Budget.ALL_EXPENSES_CATEGORY_KEY },
                categoryName = budget.categoryName.ifBlank { "总预算" }
            )
        )
    }

    suspend fun purgeDeletedRecords() {
        recordDao.purgeDeletedRecords()
        categoryDao.purgeDeletedCategories()
        budgetDao.purgeDeletedBudgets(System.currentTimeMillis() - 7L * 24 * 60 * 60 * 1000)
    }
}
