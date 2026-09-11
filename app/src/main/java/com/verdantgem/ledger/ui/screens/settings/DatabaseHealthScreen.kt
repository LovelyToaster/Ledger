package com.verdantgem.ledger.ui.screens.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.verdantgem.ledger.data.repository.DatabaseHealthReport
import com.verdantgem.ledger.data.repository.DuplicateRecordGroup
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
fun DatabaseHealthScreen(
    onBack: () -> Unit,
    viewModel: DatabaseHealthViewModel = hiltViewModel()
) {
    val report = viewModel.report
    val isChecking = viewModel.isChecking
    val isRepairing = viewModel.isRepairing
    val message = viewModel.message
    val messageIsError = viewModel.messageIsError
    var showRepairConfirm by remember { mutableStateOf(false) }
    val dateFormat = remember { SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()) }

    if (showRepairConfirm && report != null) {
        AlertDialog(
            onDismissRequest = { if (!isRepairing) showRepairConfirm = false },
            title = { Text("修复重复记录？") },
            text = {
                Text(
                    "每组重复记录保留最早创建的一条，其余 ${report.duplicateRecordCount} 条将标记为已删除。" +
                        "数据不会立即物理清除，修复结果会写入同步日志。建议先完成一次数据库备份。"
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showRepairConfirm = false
                        viewModel.repairDuplicates()
                    },
                    enabled = !isRepairing
                ) { Text("确认修复") }
            },
            dismissButton = {
                TextButton(
                    onClick = { showRepairConfirm = false },
                    enabled = !isRepairing
                ) { Text("取消") }
            }
        )
    }

    if (message != null) {
        AlertDialog(
            onDismissRequest = { viewModel.clearMessage() },
            title = { Text(if (messageIsError) "数据库检查失败" else "数据库检查") },
            text = { Text(message) },
            confirmButton = {
                TextButton(onClick = { viewModel.clearMessage() }) { Text("确定") }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("数据库检查") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "返回")
                    }
                },
                actions = {
                    IconButton(onClick = { viewModel.inspect() }, enabled = !isChecking && !isRepairing) {
                        Icon(Icons.Default.Refresh, contentDescription = "重新检查")
                    }
                }
            )
        },
        contentWindowInsets = WindowInsets(0, 0, 0, 0)
    ) { padding ->
        when {
            isChecking && report == null -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    CircularProgressIndicator()
                    Spacer(Modifier.height(12.dp))
                    Text("正在检查数据库…")
                }
            }

            report == null -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text("暂无检查结果")
                    Spacer(Modifier.height(12.dp))
                    Button(onClick = { viewModel.inspect() }) { Text("开始检查") }
                }
            }

            else -> {
                val currentReport = report
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        Text(
                            "检查数据库中的可见记账条目，找出内容完全相同的重复记录。",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            "金额、分类、备注、账单时间和地址等内容字段参与匹配；本地 ID、同步标识和系统时间不参与判断。",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.outline
                        )
                    }

                    item {
                        HealthSummaryCard(currentReport)
                    }

                    if (currentReport.duplicateGroups.isNotEmpty()) {
                        item {
                            Card(
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.errorContainer
                                )
                            ) {
                                Column(Modifier.padding(16.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            Icons.Default.Warning,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.error
                                        )
                                        Spacer(Modifier.size(8.dp))
                                        Text(
                                            "发现 ${currentReport.duplicateGroups.size} 组重复记录",
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    Spacer(Modifier.height(8.dp))
                                    Text("可以清理 ${currentReport.duplicateRecordCount} 条多余记录。")
                                    Spacer(Modifier.height(12.dp))
                                    Button(
                                        onClick = { showRepairConfirm = true },
                                        enabled = !isChecking && !isRepairing,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        if (isRepairing) {
                                            CircularProgressIndicator(
                                                modifier = Modifier.size(18.dp),
                                                strokeWidth = 2.dp,
                                                color = MaterialTheme.colorScheme.onPrimary
                                            )
                                            Spacer(Modifier.size(8.dp))
                                        }
                                        Text(if (isRepairing) "修复中…" else "修复重复记录")
                                    }
                                }
                            }
                        }

                        item {
                            Text(
                                "重复记录明细",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        items(
                            items = currentReport.duplicateGroups,
                            key = { it.keptRecord.id }
                        ) { group ->
                            DuplicateGroupCard(group, dateFormat)
                        }
                    } else {
                        item {
                            Card(
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.primaryContainer
                                )
                            ) {
                                Row(
                                    modifier = Modifier.padding(16.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        Icons.Default.CheckCircle,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary
                                    )
                                    Spacer(Modifier.size(10.dp))
                                    Text("未发现内容完全相同的重复记账条目。")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HealthSummaryCard(report: DatabaseHealthReport) {
    Card {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Default.Build,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Spacer(Modifier.size(8.dp))
                Text("数据库概况", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(12.dp))
            Text("记录总数（含已删除）：${report.totalRecords}")
            Text("当前可见记录：${report.activeRecords}")
            if (report.duplicateRecordCount > 0) {
                Text(
                    "可清理重复记录：${report.duplicateRecordCount}",
                    color = MaterialTheme.colorScheme.error,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun DuplicateGroupCard(
    group: DuplicateRecordGroup,
    dateFormat: SimpleDateFormat
) {
    val kept = group.keptRecord
    Card {
        Column(Modifier.padding(16.dp)) {
            Text(
                "¥${String.format(Locale.getDefault(), "%.2f", kept.amount)} · ${kept.categoryName}",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(4.dp))
            Text(kept.note.ifBlank { "无备注" })
            Text(
                "账单时间：${dateFormat.format(Date(kept.date))}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (kept.address.isNotBlank()) {
                Text(
                    "地址：${kept.address}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(Modifier.height(8.dp))
            HorizontalDivider()
            Spacer(Modifier.height(8.dp))
            Text(
                "共 ${group.records.size} 条相同记录，保留最早创建的 #${kept.id}，可清理 ${group.duplicateRecords.size} 条。",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error
            )
        }
    }
}
