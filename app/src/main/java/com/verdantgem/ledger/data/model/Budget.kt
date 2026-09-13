package com.verdantgem.ledger.data.model

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import java.util.UUID

@Entity(
    tableName = "budgets",
    indices = [
        Index(value = ["syncUuid"], unique = true),
        Index(value = ["categorySyncUuid"], unique = true)
    ]
)
data class Budget(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val syncUuid: String = UUID.randomUUID().toString(),
    /** 预算所属分类的同步 UUID；ALL_EXPENSES_CATEGORY_KEY 表示总预算。 */
    val categorySyncUuid: String = ALL_EXPENSES_CATEGORY_KEY,
    /** 分类名称快照，用于显示和兼容旧同步数据。 */
    val categoryName: String = "总预算",
    val monthlyAmount: Double,
    val updatedAt: Long = System.currentTimeMillis(),
    val deleted: Boolean = false
) {
    companion object {
        const val ALL_EXPENSES_CATEGORY_KEY = "__all_expenses__"
    }
}
