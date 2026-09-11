package com.verdantgem.ledger.ui.screens.settings

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.verdantgem.ledger.data.repository.DatabaseHealthReport
import com.verdantgem.ledger.data.repository.LedgerRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class DatabaseHealthViewModel @Inject constructor(
    private val ledgerRepository: LedgerRepository
) : ViewModel() {
    var report by mutableStateOf<DatabaseHealthReport?>(null)
        private set
    var isChecking by mutableStateOf(false)
        private set
    var isRepairing by mutableStateOf(false)
        private set
    var message by mutableStateOf<String?>(null)
        private set
    var messageIsError by mutableStateOf(false)
        private set

    init {
        inspect()
    }

    fun inspect() {
        if (isChecking || isRepairing) return
        isChecking = true
        message = null
        viewModelScope.launch {
            try {
                report = ledgerRepository.inspectDatabase()
            } catch (e: Throwable) {
                messageIsError = true
                message = "检查失败：${e.localizedMessage ?: e.message ?: "未知错误"}"
            } finally {
                isChecking = false
            }
        }
    }

    fun repairDuplicates() {
        if (isChecking || isRepairing) return
        isRepairing = true
        message = null
        viewModelScope.launch {
            try {
                val result = ledgerRepository.repairDuplicateRecords()
                report = ledgerRepository.inspectDatabase()
                messageIsError = false
                message = if (result.deletedDuplicateCount == 0) {
                    "未发现需要修复的重复记录。"
                } else if (result.remainingDuplicateCount == 0) {
                    "修复完成：已将 ${result.deletedDuplicateCount} 条重复记录标记为已删除。"
                } else {
                    "已处理 ${result.deletedDuplicateCount} 条重复记录，仍有 ${result.remainingDuplicateCount} 条待检查。"
                }
            } catch (e: Throwable) {
                messageIsError = true
                message = "修复失败：${e.localizedMessage ?: e.message ?: "未知错误"}"
            } finally {
                isRepairing = false
            }
        }
    }

    fun clearMessage() {
        message = null
    }
}
