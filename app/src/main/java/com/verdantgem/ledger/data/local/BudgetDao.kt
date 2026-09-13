package com.verdantgem.ledger.data.local

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.verdantgem.ledger.data.model.Budget
import kotlinx.coroutines.flow.Flow

data class BudgetUsageRow(
    val categorySyncUuid: String,
    val spent: Double
)

@Dao
interface BudgetDao {
    @Query("SELECT * FROM budgets WHERE deleted = 0 ORDER BY categoryName ASC")
    fun getBudgetsFlow(): Flow<List<Budget>>

    @Upsert
    suspend fun upsertBudget(budget: Budget)

    @Query("UPDATE budgets SET deleted = 1, updatedAt = :now WHERE id = :id")
    suspend fun softDeleteBudget(id: Int, now: Long = System.currentTimeMillis())

    @Query("UPDATE budgets SET deleted = 1, updatedAt = :now WHERE categorySyncUuid = :categorySyncUuid AND deleted = 0")
    suspend fun softDeleteBudgetByCategorySyncUuid(
        categorySyncUuid: String,
        now: Long = System.currentTimeMillis()
    )

    @Query("DELETE FROM budgets WHERE deleted = 1 AND updatedAt < :expireBefore")
    suspend fun purgeDeletedBudgets(expireBefore: Long)

    @Query("SELECT * FROM budgets WHERE categorySyncUuid = :categorySyncUuid LIMIT 1")
    suspend fun getBudgetByCategorySyncUuid(categorySyncUuid: String): Budget?

    @Query("SELECT * FROM budgets WHERE syncUuid = :syncUuid LIMIT 1")
    suspend fun getBudgetBySyncUuid(syncUuid: String): Budget?

    @Query("SELECT * FROM budgets ORDER BY updatedAt ASC")
    suspend fun getAllBudgetsForSync(): List<Budget>

    /**
     * 按预算所属的一级支出分类聚合当月支出。
     * 记录表保留本地 categoryId/categoryName，因此直接分类使用 categoryId，
     * 子分类使用 categories.parentName 汇总到父分类。
     */
    @Query("""
        SELECT b.categorySyncUuid AS categorySyncUuid,
               COALESCE(SUM(r.amount), 0) AS spent
        FROM budgets AS b
        LEFT JOIN categories AS target
            ON target.syncUuid = b.categorySyncUuid
        LEFT JOIN records AS r
            ON r.deleted = 0
           AND r.date >= :start
           AND r.date <= :end
           AND (
                r.categoryId = target.id
                OR r.categoryName IN (
                    SELECT child.name
                    FROM categories AS child
                    WHERE child.deleted = 0
                      AND child.isIncome = 0
                      AND child.parentName = target.name
                )
           )
        WHERE b.deleted = 0
          AND b.categorySyncUuid != :overallCategoryKey
        GROUP BY b.categorySyncUuid
    """)
    fun getCategoryBudgetUsageFlow(
        start: Long,
        end: Long,
        overallCategoryKey: String = Budget.ALL_EXPENSES_CATEGORY_KEY
    ): Flow<List<BudgetUsageRow>>
}
