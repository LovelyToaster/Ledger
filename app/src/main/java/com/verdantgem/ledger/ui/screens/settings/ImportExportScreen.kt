package com.verdantgem.ledger.ui.screens.settings

import android.content.Intent
import android.net.Uri
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Restore
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.verdantgem.ledger.MainActivity
import com.verdantgem.ledger.ui.components.miuix.LedgerMiuixAlertDialog as AlertDialog
import com.verdantgem.ledger.ui.components.miuix.LedgerMiuixButton as Button
import com.verdantgem.ledger.ui.components.miuix.LedgerMiuixCard as MiuixCard
import com.verdantgem.ledger.ui.components.miuix.LedgerMiuixCircularProgressIndicator as CircularProgressIndicator
import com.verdantgem.ledger.ui.components.miuix.LedgerMiuixIconButton as IconButton
import com.verdantgem.ledger.ui.components.miuix.LedgerMiuixLinearProgressIndicator as LinearProgressIndicator
import com.verdantgem.ledger.ui.components.miuix.LedgerMiuixScaffold as Scaffold
import com.verdantgem.ledger.ui.components.miuix.LedgerMiuixTextButton as TextButton
import com.verdantgem.ledger.ui.components.miuix.LedgerMiuixTopAppBar as TopAppBar
import com.verdantgem.ledger.ui.theme.LedgerUiTheme
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.symbol.Back
import top.yukonga.miuix.kmp.icon.symbol.Import
import top.yukonga.miuix.kmp.icon.symbol.Info
import top.yukonga.miuix.kmp.symbol.rememberSymbolPainter
import top.yukonga.miuix.kmp.theme.MiuixTheme

@Composable
fun ImportExportScreen(
    onBack: () -> Unit,
    viewModel: ImportExportViewModel = hiltViewModel(),
) {
    val context = LocalContext.current

    val isParsing by viewModel::isParsing
    val isImporting by viewModel::isImporting
    val importProgress by viewModel::importProgress
    val preview by viewModel::preview
    val result by viewModel::result
    val error by viewModel::error
    val isRestoring by viewModel::isRestoring
    val restoreSuccess by viewModel::restoreSuccess

    // 导入文件选择器（XLS）
    val filePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri: Uri? ->
        if (uri != null) {
            viewModel.parseFile(context.contentResolver, uri)
        }
    }

    // 备份还原文件选择器（DB）
    val restorePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
    ) { uri: Uri? ->
        if (uri != null) {
            viewModel.restoreDatabase(context.contentResolver, uri)
        }
    }

    // 导入结果弹窗
    AlertDialog(
        show = result != null,
        onDismissRequest = { viewModel.reset() },
        title = { Text("导入完成") },
        text = {
            Text(
                "成功导入 ${result?.successCount ?: 0} 条记录" +
                    if ((result?.skippedCount ?: 0) > 0) "\n跳过 ${result?.skippedCount ?: 0} 条（分类不匹配）" else "",
            )
        },
        confirmButton = {
            TextButton(onClick = { viewModel.reset() }) {
                Text("确定")
            }
        },
    )

    // 错误弹窗
    AlertDialog(
        show = error != null,
        onDismissRequest = { viewModel.reset() },
        title = { Text(if (restoreSuccess) "还原完成" else "操作失败") },
        text = { Text(error ?: "") },
        confirmButton = {
            TextButton(onClick = { viewModel.reset() }) {
                Text("确定")
            }
        },
    )

    // 还原成功弹窗（需重启）
    AlertDialog(
        show = restoreSuccess,
        onDismissRequest = { },
        title = { Text("还原完成") },
        text = {
            Text("数据库已成功替换，应用需要重启以加载新数据。")
        },
        confirmButton = {
            TextButton(onClick = {
                viewModel.reset()
                val intent = Intent(context, MainActivity::class.java)
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK)
                context.startActivity(intent)
                (context as? ComponentActivity)?.finishAffinity()
                android.os.Process.killProcess(android.os.Process.myPid())
            }) {
                Text("重启应用")
            }
        },
    )

    // 解析预览弹窗
    AlertDialog(
        show = preview != null,
        onDismissRequest = { if (!isImporting) viewModel.reset() },
        title = { Text(if (isImporting) "导入中" else "导入预览") },
        text = {
            Column {
                if (isImporting && importProgress != null) {
                    Text(
                        "导入中 ${importProgress!!.current} / ${importProgress!!.total}",
                        style = MiuixTheme.textStyles.title4,
                    )
                    Spacer(Modifier.height(12.dp))
                    LinearProgressIndicator(
                        progress = {
                            val p = importProgress
                            if (p != null) p.current.toFloat() / p.total.toFloat() else 0f
                        },
                        modifier = Modifier.fillMaxWidth(),
                    )
                } else {
                    Text("文件中共 ${preview?.totalRows ?: 0} 条记录")
                    Spacer(Modifier.height(8.dp))
                    Text("支出: ${preview?.expenseCount ?: 0} 条")
                    Text("收入: ${preview?.incomeCount ?: 0} 条")
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "分类匹配成功: ${preview?.matchedRows ?: 0} 条",
                        color = LedgerUiTheme.colorScheme.primary,
                    )
                    if ((preview?.unmatchedRows ?: 0) > 0) {
                        Text(
                            "无法匹配: ${preview?.unmatchedRows ?: 0} 条（将跳过）",
                            color = LedgerUiTheme.colorScheme.error,
                        )
                    }
                    Spacer(Modifier.height(12.dp))
                    Text(
                        "导入后数据将自动同步到 WebDAV（如已配置）",
                        style = MiuixTheme.textStyles.body2,
                        color = LedgerUiTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        },
        confirmButton = {
            if (!isImporting) {
                TextButton(onClick = { viewModel.confirmImport() }) {
                    Text("确认导入")
                }
            }
        },
        dismissButton = {
            if (!isImporting) {
                TextButton(onClick = { viewModel.reset() }) {
                    Text("取消")
                }
            }
        },
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("导入导出") },
                titleText = "导入导出",
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            painter = rememberSymbolPainter(MiuixIcons.Symbol.Back),
                            contentDescription = "返回",
                        )
                    }
                },
                windowInsets = WindowInsets.statusBars,
            )
        },
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // 导入卡片
            MiuixCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 20.dp,
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Icon(
                            painter = rememberSymbolPainter(MiuixIcons.Symbol.Import),
                            contentDescription = null,
                            tint = LedgerUiTheme.colorScheme.primary,
                            modifier = Modifier.size(28.dp),
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("从文件导入", style = MiuixTheme.textStyles.title4)
                            Text(
                                "支持 .xls 格式的账单文件",
                                style = MiuixTheme.textStyles.body2,
                                color = LedgerUiTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }

                    Spacer(Modifier.height(12.dp))

                    // 导入按钮
                    Button(
                        onClick = {
                            filePickerLauncher.launch(
                                arrayOf(
                                    "application/vnd.ms-excel",
                                    "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
                                ),
                            )
                        },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = !isParsing && !isImporting,
                    ) {
                        if (isParsing) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp,
                                color = LedgerUiTheme.colorScheme.onPrimary,
                            )
                            Spacer(Modifier.width(8.dp))
                            Text("解析中...")
                        } else {
                            Text("选择文件")
                        }
                    }
                }
            }

            // 还原备份卡片
            MiuixCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 20.dp,
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Icon(
                            Icons.Default.Restore,
                            contentDescription = null,
                            tint = LedgerUiTheme.colorScheme.tertiary,
                            modifier = Modifier.size(28.dp),
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("从备份恢复", style = MiuixTheme.textStyles.title4)
                            Text(
                                "选择 SQLite 数据库文件 (.db) 替换当前数据",
                                style = MiuixTheme.textStyles.body2,
                                color = LedgerUiTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }

                    Spacer(Modifier.height(12.dp))

                    Button(
                        onClick = {
                            restorePickerLauncher.launch(
                                arrayOf("application/octet-stream", "application/x-sqlite3"),
                            )
                        },
                        modifier = Modifier.fillMaxWidth(),
                        enabled = !isParsing && !isImporting && !isRestoring,
                    ) {
                        if (isRestoring) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp,
                                color = LedgerUiTheme.colorScheme.onPrimary,
                            )
                            Spacer(Modifier.width(8.dp))
                            Text("恢复中...")
                        } else {
                            Text("选择备份文件")
                        }
                    }
                }
            }

            // 导出卡片（禁用）
            MiuixCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 20.dp,
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        painter = rememberSymbolPainter(MiuixIcons.Symbol.Info),
                        contentDescription = null,
                        tint = LedgerUiTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                        modifier = Modifier.size(28.dp),
                    )
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(
                            "导出数据",
                            style = MiuixTheme.textStyles.title4,
                            color = LedgerUiTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                        )
                        Text(
                            "开发中...",
                            style = MiuixTheme.textStyles.body2,
                            color = LedgerUiTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
                        )
                    }
                }
            }

            // 说明文字
            Text(
                "导入的账单数据将根据分类名称自动匹配已有分类。\n" +
                    "若分类不匹配，该条记录将被跳过。\n" +
                    "导入完成后数据会自动同步至 WebDAV（如已配置）。",
                style = MiuixTheme.textStyles.body2,
                color = LedgerUiTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 4.dp),
            )
        }
    }
}
