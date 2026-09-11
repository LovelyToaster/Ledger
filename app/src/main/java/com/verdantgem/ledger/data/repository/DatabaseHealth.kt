package com.verdantgem.ledger.data.repository

import com.verdantgem.ledger.data.model.Record

/**
 * 一组内容完全相同的可见账单。
 *
 * id、syncUuid、createdAt 和 updatedAt 不参与匹配，因为重复插入时这些字段
 * 本来就会不同；其余字段仍然保留在匹配键中，尽量避免把正常的相似账单误判为重复。
 */
data class DuplicateRecordGroup(
    val records: List<Record>
) {
    val keptRecord: Record
        get() = records.minWith(compareBy<Record> { it.createdAt }.thenBy { it.id })

    val duplicateRecords: List<Record>
        get() = records.filter { it.id != keptRecord.id }
}

data class DatabaseHealthReport(
    val totalRecords: Int,
    val activeRecords: Int,
    val duplicateGroups: List<DuplicateRecordGroup>
) {
    /** 可清理的重复行数（每组保留一条）。 */
    val duplicateRecordCount: Int
        get() = duplicateGroups.sumOf { it.duplicateRecords.size }

    val hasProblems: Boolean
        get() = duplicateGroups.isNotEmpty()
}

data class DatabaseRepairResult(
    val deletedDuplicateCount: Int,
    val remainingDuplicateCount: Int
)
