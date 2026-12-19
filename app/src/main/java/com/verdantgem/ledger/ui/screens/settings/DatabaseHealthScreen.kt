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
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Warning
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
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
import com.verdantgem.ledger.ui.components.miuix.LedgerMiuixAlertDialog as AlertDialog
import com.verdantgem.ledger.ui.components.miuix.LedgerMiuixButton as Button
import com.verdantgem.ledger.ui.components.miuix.LedgerMiuixCard as Card
import com.verdantgem.ledger.ui.components.miuix.LedgerMiuixCircularProgressIndicator as CircularProgressIndicator
import com.verdantgem.ledger.ui.components.miuix.LedgerMiuixHorizontalDivider as HorizontalDivider
import com.verdantgem.ledger.ui.components.miuix.LedgerMiuixIconButton as IconButton
import com.verdantgem.ledger.ui.components.miuix.LedgerMiuixScaffold as Scaffold
import com.verdantgem.ledger.ui.components.miuix.LedgerMiuixTextButton as TextButton
import com.verdantgem.ledger.ui.components.miuix.LedgerMiuixTopAppBar as TopAppBar
import com.verdantgem.ledger.ui.theme.LedgerUiTheme
import com.verdantgem.ledger.ui.theme.tabularNumbers
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.symbol.Back
import top.yukonga.miuix.kmp.icon.symbol.Refresh
import top.yukonga.miuix.kmp.symbol.rememberSymbolPainter
import top.yukonga.miuix.kmp.theme.MiuixTheme
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun DatabaseHealthScreen(
    onBack: () -> Unit,
    viewModel: DatabaseHealthViewModel = hiltViewModel(),
) {
    val report = viewModel.report
    val isChecking = viewModel.isChecking
    val isRepairing = viewModel.isRepairing
    val message = viewModel.message
    val messageIsError = viewModel.messageIsError
    var showRepairConfirm by remember { mutableStateOf(false) }
    val dateFormat = remember { SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()) }
    val listState = rememberLazyListState()
    val isListScrolled by remember {
        derivedStateOf { listState.canScrollBackward }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("数据库检查") },
                titleText = "数据库检查",
                isContentScrolled = isListScrolled,
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            painter = rememberSymbolPainter(MiuixIcons.Symbol.Back),
                            contentDescription = "返回",
                        )
                    }
                },
                actions = {
                    IconButton(onClick = { viewModel.inspect() }, enabled = !isChecking && !isRepairing) {
                        Icon(
                            painter = rememberSymbolPainter(MiuixIcons.Symbol.Refresh),
                            contentDescription = "重新检查",
                        )
                    }
                },
            )
        },
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
    ) { padding ->
        AlertDialog(
            show = showRepairConfirm && report != null,
            onDismissRequest = { if (!isRepairing) showRepairConfirm = false },
            title = { Text("修复重复记录？") },
            text = {
                Text(
                    "每组重复记录保留最早创建的一条，其余 ${report?.duplicateRecordCount ?: 0} 条将标记为已删除。" +
                        "数据不会立即物理清除，修复结果会写入同步日志。建议先完成一次数据库备份。",
                )
            },
            confirmText = "确认修复",
            onConfirm = {
                showRepairConfirm = false
                viewModel.repairDuplicates()
            },
            dismissText = "取消",
            onDismissClick = { showRepairConfirm = false },
            confirmEnabled = !isRepairing,
            confirmDestructive = true,
        )

        AlertDialog(
            show = message != null,
            onDismissRequest = { viewModel.clearMessage() },
            title = { Text(if (messageIsError) "数据库检查失败" else "数据库检查") },
            text = { Text(message ?: "") },
            confirmText = "确定",
            onConfirm = { viewModel.clearMessage() },
            dismissText = null,
        )

        when {
            isChecking && report == null -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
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
                    verticalArrangement = Arrangement.Center,
                ) {
                    Text("暂无检查结果")
                    Spacer(Modifier.height(12.dp))
                    Button(onClick = { viewModel.inspect() }) { Text("开始检查") }
                }
            }

            else -> {
                val currentReport = report
                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(
                        start = 16.dp,
                        end = 16.dp,
                        top = padding.calculateTopPadding() + 16.dp,
                        bottom = padding.calculateBottomPadding() + 16.dp,
                    ),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    item {
                        Text(
                            "检查数据库中的可见记账条目，找出内容完全相同的重复记录。",
                            style = MiuixTheme.textStyles.body1,
                            color = LedgerUiTheme.colorScheme.onSurfaceVariant,
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            "金额、分类、备注、账单时间和地址等内容字段参与匹配；本地 ID、同步标识和系统时间不参与判断。",
                            style = MiuixTheme.textStyles.body2,
                            color = LedgerUiTheme.colorScheme.outline,
                        )
                    }

                    item {
                        HealthSummaryCard(currentReport)
                    }

                    if (currentReport.duplicateGroups.isNotEmpty()) {
                        item {
                            Card(cornerRadius = 20.dp) {
                                Column(Modifier.padding(16.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            Icons.Default.Warning,
                                            contentDescription = null,
                                            tint = LedgerUiTheme.colorScheme.error,
                                        )
                                        Spacer(Modifier.size(8.dp))
                                        Text(
                                            "发现 ${currentReport.duplicateGroups.size} 组重复记录",
                                            fontWeight = FontWeight.Bold,
                                        )
                                    }
                                    Spacer(Modifier.height(8.dp))
                                    Text("可以清理 ${currentReport.duplicateRecordCount} 条多余记录。")
                                    Spacer(Modifier.height(12.dp))
                                    Button(
                                        onClick = { showRepairConfirm = true },
                                        enabled = !isChecking && !isRepairing,
                                        modifier = Modifier.fillMaxWidth(),
                                    ) {
                                        if (isRepairing) {
                                            CircularProgressIndicator(
                                                modifier = Modifier.size(18.dp),
                                                strokeWidth = 2.dp,
                                                color = LedgerUiTheme.colorScheme.onPrimary,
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
                                style = MiuixTheme.textStyles.title4,
                                fontWeight = FontWeight.Bold,
                            )
                        }

                        items(
                            items = currentReport.duplicateGroups,
                            key = { it.keptRecord.id },
                        ) { group ->
                            DuplicateGroupCard(group, dateFormat)
                        }
                    } else {
                        item {
                            Card(cornerRadius = 20.dp) {
                                Row(
                                    modifier = Modifier.padding(16.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Icon(
                                        Icons.Default.CheckCircle,
                                        contentDescription = null,
                                        tint = LedgerUiTheme.colorScheme.primary,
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
                    tint = LedgerUiTheme.colorScheme.primary,
                )
                Spacer(Modifier.size(8.dp))
                Text(
                    "数据库概况",
                    style = MiuixTheme.textStyles.title4,
                    fontWeight = FontWeight.Bold,
                )
            }
            Spacer(Modifier.height(12.dp))
            Text("记录总数（含已删除）：${report.totalRecords}")
            Text("当前可见记录：${report.activeRecords}")
            if (report.duplicateRecordCount > 0) {
                Text(
                    "可清理重复记录：${report.duplicateRecordCount}",
                    color = LedgerUiTheme.colorScheme.error,
                    fontWeight = FontWeight.Bold,
                )
            }
        }
    }
}

@Composable
private fun DuplicateGroupCard(
    group: DuplicateRecordGroup,
    dateFormat: SimpleDateFormat,
) {
    val kept = group.keptRecord
    Card {
        Column(Modifier.padding(16.dp)) {
            Text(
                "¥${String.format(Locale.US, "%.2f", kept.amount)} · ${kept.categoryName}",
                style = MiuixTheme.textStyles.title4.tabularNumbers(),
                fontWeight = FontWeight.Bold,
            )
            Spacer(Modifier.height(4.dp))
            Text(kept.note.ifBlank { "无备注" })
            Text(
                "账单时间：${dateFormat.format(Date(kept.date))}",
                style = MiuixTheme.textStyles.body2,
                color = LedgerUiTheme.colorScheme.onSurfaceVariant,
            )
            if (kept.address.isNotBlank()) {
                Text(
                    "地址：${kept.address}",
                    style = MiuixTheme.textStyles.body2,
                    color = LedgerUiTheme.colorScheme.onSurfaceVariant,
                )
            }
            Spacer(Modifier.height(8.dp))
            HorizontalDivider()
            Spacer(Modifier.height(8.dp))
            Text(
                "共 ${group.records.size} 条相同记录，保留最早创建的 #${kept.id}，可清理 ${group.duplicateRecords.size} 条。",
                style = MiuixTheme.textStyles.body2,
                color = LedgerUiTheme.colorScheme.error,
            )
        }
    }
}
