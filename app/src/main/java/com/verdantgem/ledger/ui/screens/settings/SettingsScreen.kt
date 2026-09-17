package com.verdantgem.ledger.ui.screens.settings
import com.verdantgem.ledger.ui.theme.LedgerUiTheme

import com.verdantgem.ledger.ui.components.miuix.LedgerMiuixScaffold as Scaffold
import com.verdantgem.ledger.ui.components.miuix.LedgerMiuixTopAppBar as TopAppBar
import com.verdantgem.ledger.ui.components.miuix.LedgerMiuixIconButton as IconButton
import com.verdantgem.ledger.ui.components.miuix.LedgerMiuixListItem as ListItem
import com.verdantgem.ledger.ui.components.miuix.LedgerMiuixCard as Card
import com.verdantgem.ledger.ui.components.miuix.LedgerMiuixHorizontalDivider as HorizontalDivider
import com.verdantgem.ledger.ui.theme.HyperOs4Tokens
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.FileUpload
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material3.MaterialTheme
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun SettingsScreen(
    onBack: () -> Unit,
    onNavigateToWebDav: () -> Unit,
    onNavigateToTheme: () -> Unit,
    onNavigateToImportExport: () -> Unit,
    onNavigateToDatabaseHealth: () -> Unit,
    themeMode: com.verdantgem.ledger.ui.theme.ThemeMode
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("设置") },
                titleText = "设置",
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "返回")
                    }
                },
                windowInsets = WindowInsets.statusBars
            )
        },
        contentWindowInsets = WindowInsets(0, 0, 0, 0)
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
                val groupSurface = LedgerUiTheme.colorScheme.surface
                ListItem(
                    headlineContent = { Text("主题设置") },
                    supportingContent = {
                        Text(when(themeMode) {
                            com.verdantgem.ledger.ui.theme.ThemeMode.LIGHT -> "浅色"
                            com.verdantgem.ledger.ui.theme.ThemeMode.DARK -> "深色"
                            com.verdantgem.ledger.ui.theme.ThemeMode.SYSTEM -> "跟随系统"
                        })
                    },
                    leadingContent = { Icon(Icons.Default.Palette, contentDescription = null, tint = LedgerUiTheme.colorScheme.primary) },
                    trailingContent = { Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null) },
                    onClick = onNavigateToTheme,
                    containerColor = groupSurface,
                )

                HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), thickness = 0.5.dp)

                ListItem(
                    headlineContent = { Text("导入导出") },
                    supportingContent = { Text("从文件导入账单数据") },
                    leadingContent = { Icon(Icons.Default.FileUpload, contentDescription = null, tint = LedgerUiTheme.colorScheme.primary) },
                    trailingContent = { Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null) },
                    onClick = onNavigateToImportExport,
                    containerColor = groupSurface,
                )

                HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), thickness = 0.5.dp)

                ListItem(
                    headlineContent = { Text("数据库检查") },
                    supportingContent = { Text("查找并修复重复记账条目") },
                    leadingContent = { Icon(Icons.Default.Build, contentDescription = null, tint = LedgerUiTheme.colorScheme.primary) },
                    trailingContent = { Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null) },
                    onClick = onNavigateToDatabaseHealth,
                    containerColor = groupSurface,
                )

                HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), thickness = 0.5.dp)

                ListItem(
                    headlineContent = { Text("数据同步设置") },
                    supportingContent = { Text("配置 WebDAV 参数和自动同步") },
                    leadingContent = { Icon(Icons.Default.CloudSync, contentDescription = null, tint = LedgerUiTheme.colorScheme.primary) },
                    trailingContent = { Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null) },
                    onClick = onNavigateToWebDav,
                    containerColor = groupSurface,
                )
            }
        }
    }
}
