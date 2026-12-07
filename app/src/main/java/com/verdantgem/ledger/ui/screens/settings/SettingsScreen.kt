package com.verdantgem.ledger.ui.screens.settings

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Build
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.verdantgem.ledger.ui.components.miuix.LedgerMiuixCard as Card
import com.verdantgem.ledger.ui.components.miuix.LedgerMiuixHorizontalDivider as HorizontalDivider
import com.verdantgem.ledger.ui.components.miuix.LedgerMiuixIconButton as IconButton
import com.verdantgem.ledger.ui.components.miuix.LedgerMiuixScaffold as Scaffold
import com.verdantgem.ledger.ui.components.miuix.LedgerMiuixTopAppBar as TopAppBar
import com.verdantgem.ledger.ui.theme.HyperOs4Tokens
import com.verdantgem.ledger.ui.theme.LedgerUiTheme
import com.verdantgem.ledger.ui.theme.ThemeMode
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.symbol.Back
import top.yukonga.miuix.kmp.icon.symbol.Import
import top.yukonga.miuix.kmp.icon.symbol.Theme
import top.yukonga.miuix.kmp.icon.symbol.UploadCloud
import top.yukonga.miuix.kmp.preference.ArrowPreference
import top.yukonga.miuix.kmp.symbol.rememberSymbolPainter

@Composable
fun SettingsScreen(
    onBack: () -> Unit,
    onNavigateToWebDav: () -> Unit,
    onNavigateToTheme: () -> Unit,
    onNavigateToImportExport: () -> Unit,
    onNavigateToDatabaseHealth: () -> Unit,
    themeMode: ThemeMode,
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("设置") },
                titleText = "设置",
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
                .padding(padding)
                .fillMaxSize()
                .padding(horizontal = HyperOs4Tokens.Spacing.pageHorizontal, vertical = 8.dp),
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = HyperOs4Tokens.Shape.card,
            ) {
                ArrowPreference(
                    title = "主题设置",
                    summary = when (themeMode) {
                        ThemeMode.LIGHT -> "浅色"
                        ThemeMode.DARK -> "深色"
                        ThemeMode.SYSTEM -> "跟随系统"
                    },
                    startAction = {
                        Icon(
                            painter = rememberSymbolPainter(MiuixIcons.Symbol.Theme),
                            contentDescription = null,
                            tint = LedgerUiTheme.colorScheme.primary,
                        )
                    },
                    onClick = onNavigateToTheme,
                )

                HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), thickness = 0.5.dp)

                ArrowPreference(
                    title = "导入导出",
                    summary = "从文件导入账单数据",
                    startAction = {
                        Icon(
                            painter = rememberSymbolPainter(MiuixIcons.Symbol.Import),
                            contentDescription = null,
                            tint = LedgerUiTheme.colorScheme.primary,
                        )
                    },
                    onClick = onNavigateToImportExport,
                )

                HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), thickness = 0.5.dp)

                ArrowPreference(
                    title = "数据库检查",
                    summary = "查找并修复重复记账条目",
                    startAction = {
                        Icon(
                            Icons.Outlined.Build,
                            contentDescription = null,
                            tint = LedgerUiTheme.colorScheme.primary,
                        )
                    },
                    onClick = onNavigateToDatabaseHealth,
                )

                HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), thickness = 0.5.dp)

                ArrowPreference(
                    title = "数据同步设置",
                    summary = "配置 WebDAV 参数和自动同步",
                    startAction = {
                        Icon(
                            painter = rememberSymbolPainter(MiuixIcons.Symbol.UploadCloud),
                            contentDescription = null,
                            tint = LedgerUiTheme.colorScheme.primary,
                        )
                    },
                    onClick = onNavigateToWebDav,
                )
            }
        }
    }
}
