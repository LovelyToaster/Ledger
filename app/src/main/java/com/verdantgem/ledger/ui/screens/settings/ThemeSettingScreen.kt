package com.verdantgem.ledger.ui.screens.settings

import com.verdantgem.ledger.ui.components.miuix.LedgerMiuixScaffold as Scaffold
import com.verdantgem.ledger.ui.components.miuix.LedgerMiuixTopAppBar as TopAppBar
import com.verdantgem.ledger.ui.components.miuix.LedgerMiuixRadioButton as RadioButton
import com.verdantgem.ledger.ui.components.miuix.LedgerMiuixIconButton as IconButton
import com.verdantgem.ledger.ui.components.miuix.LedgerMiuixListItem as ListItem
import com.verdantgem.ledger.ui.components.miuix.LedgerMiuixCard as Card
import com.verdantgem.ledger.ui.components.miuix.LedgerMiuixHorizontalDivider as HorizontalDivider
import com.verdantgem.ledger.ui.theme.HyperOs4Tokens
import com.verdantgem.ledger.ui.theme.LedgerUiTheme
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.verdantgem.ledger.ui.theme.ThemeMode

@Composable
fun ThemeSettingScreen(
    onBack: () -> Unit,
    currentMode: ThemeMode,
    onModeChange: (ThemeMode) -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("主题设置") },
                titleText = "主题设置",
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "返回")
                    }
                }
            )
        }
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
                ThemeOptionItem("跟随系统", ThemeMode.SYSTEM, currentMode, onModeChange, groupSurface)
                HorizontalDivider(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    thickness = 1.dp,
                    color = LedgerUiTheme.colorScheme.outline.copy(alpha = 0.14f),
                )
                ThemeOptionItem("浅色模式", ThemeMode.LIGHT, currentMode, onModeChange, groupSurface)
                HorizontalDivider(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    thickness = 1.dp,
                    color = LedgerUiTheme.colorScheme.outline.copy(alpha = 0.14f),
                )
                ThemeOptionItem("深色模式", ThemeMode.DARK, currentMode, onModeChange, groupSurface)
            }
        }
    }
}

@Composable
fun ThemeOptionItem(
    label: String,
    mode: ThemeMode,
    currentMode: ThemeMode,
    onSelect: (ThemeMode) -> Unit,
    containerColor: androidx.compose.ui.graphics.Color
) {
    ListItem(
        headlineContent = { Text(label) },
        trailingContent = {
            RadioButton(
                selected = mode == currentMode,
                onClick = { onSelect(mode) },
            )
        },
        onClick = { onSelect(mode) },
        containerColor = containerColor,
    )
}
